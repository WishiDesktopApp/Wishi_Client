package com.mycompany.wishiclient.network;

import com.mycompany.wishiclient.model.ChatMessageData;
import com.mycompany.wishiclient.model.Notification;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import jakarta.json.bind.config.BinaryDataStrategy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

/**
 * Manages the single client TCP socket connection, async response matching by
 * Response.action,
 * and live server push delivery.
 */
public final class ClientConnection {

    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int REQUEST_TIMEOUT_SECONDS = 15;
    // private static final Jsonb JSONB = JsonbBuilder.create();
    private static final Object WRITE_LOCK = new Object();
    private static final Jsonb JSONB = JsonbBuilder.create(
            new JsonbConfig().withBinaryDataStrategy(BinaryDataStrategy.BASE_64));

    private static final Map<String, ConcurrentLinkedQueue<CompletableFuture<Response>>> pendingRequests = new ConcurrentHashMap<>();

    private static volatile Socket socket;
    private static BufferedReader in;
    private static PrintWriter out;
    private static String connectedEndpoint;
    private static volatile Consumer<ChatMessageData> chatMessageListener;
    private static volatile Consumer<Response> friendRequestListener;
    private static volatile Consumer<Response> friendAcceptedListener;
    private static volatile Consumer<Response> friendRemovedListener;
    private static volatile Consumer<Notification> notificationListener;
    private static volatile Runnable connectionLostListener;

    private ClientConnection() {
    }

    public static void setConnectionLostListener(Runnable listener) {
        connectionLostListener = listener;
    }

    public static void setChatMessageListener(Consumer<ChatMessageData> listener) {
        chatMessageListener = listener;
    }

    public static void setFriendRequestListener(
            Consumer<Response> listener) {
        friendRequestListener = listener;
    }

    public static void setFriendAcceptedListener(
            Consumer<Response> listener) {
        friendAcceptedListener = listener;
    }

    public static void setFriendRemovedListener(
            Consumer<Response> listener) {
        friendRemovedListener = listener;
    }
    
    public static void setNotificationListener(Consumer<Notification> listener) {
        notificationListener = listener;
    }

    public static void connect() throws IOException {
        synchronized (WRITE_LOCK) {
            String targetEndpoint = ServerConfig.getEndpoint();
            if (isConnected() && targetEndpoint.equals(connectedEndpoint)) {
                return;
            }

            close();
            Socket newSocket = new Socket();
            try {
                newSocket.connect(
                        new InetSocketAddress(ServerConfig.getServerIp(), ServerConfig.getServerPort()),
                        CONNECT_TIMEOUT_MS);
                out = new PrintWriter(
                        new OutputStreamWriter(newSocket.getOutputStream(), StandardCharsets.UTF_8),
                        true);
                in = new BufferedReader(
                        new InputStreamReader(newSocket.getInputStream(), StandardCharsets.UTF_8));
                socket = newSocket;
                connectedEndpoint = targetEndpoint;
                startReaderThread(newSocket, in);
            } catch (IOException ex) {
                try {
                    newSocket.close();
                } catch (IOException ignored) {
                }
                close();
                throw ex;
            }
        }
    }

    public static Response sendRequest(String action, Object payload) throws IOException {
        String normalizedAction = action != null ? action.trim().toUpperCase() : "";
        String payloadJson = payload != null ? JSONB.toJson(payload) : null;
        String requestJson = JSONB.toJson(new Request(normalizedAction, payloadJson));
        String safePayloadJson = redactSensitiveFields(payloadJson);
        System.out.println("Outgoing request: " + JSONB.toJson(new Request(normalizedAction, safePayloadJson)));

        try {
            return sendRaw(normalizedAction, requestJson);
        } catch (IOException firstFailure) {
            // Reconnect once in case the server restarted or the previous socket dropped
            close();
            return sendRaw(normalizedAction, requestJson);
        }
    }

    private static Response sendRaw(String normalizedAction, String requestJson) throws IOException {
        CompletableFuture<Response> future = new CompletableFuture<>();
        synchronized (WRITE_LOCK) {
            connect();
            pendingRequests
                    .computeIfAbsent(normalizedAction, k -> new ConcurrentLinkedQueue<>())
                    .add(future);

            out.println(requestJson);
            if (out.checkError()) {
                removePendingFuture(normalizedAction, future);
                throw new IOException("Failed to send request to server.");
            }
        }

        try {
            return future.get(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            removePendingFuture(normalizedAction, future);
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while waiting for server response.", ex);
        } catch (TimeoutException ex) {
            removePendingFuture(normalizedAction, future);
            throw new IOException("Timed out waiting for server response to " + normalizedAction, ex);
        } catch (ExecutionException ex) {
            removePendingFuture(normalizedAction, future);
            if (ex.getCause() instanceof IOException) {
                throw (IOException) ex.getCause();
            }
            throw new IOException("Request failed: " + ex.getMessage(), ex.getCause());
        }
    }

    private static void startReaderThread(Socket targetSocket, BufferedReader targetIn) {
        Thread readerThread = new Thread(() -> {
            try {
                String responseLine;
                while ((responseLine = targetIn.readLine()) != null) {
                    try {
                        Response response = JSONB.fromJson(responseLine, Response.class);
                        if (response == null) {
                            System.out.println("Incoming response: " + responseLine);
                        } else {
                            String safeData = redactSensitiveFields(response.getData());
                            System.out.println("Incoming response: action=" + response.getAction()
                                    + ", success=" + response.isSuccess()
                                    + ", message=" + response.getMessage()
                                    + ", data=" + safeData);
                        }
                        dispatchServerResponse(response);
                    } catch (RuntimeException ex) {
                        System.err.println("Failed to parse server response: " + ex.getMessage());
                    }
                }
                handleUnexpectedDisconnect(
                        targetSocket,
                        new IOException("Server closed the connection."));
            } catch (IOException ex) {
                handleUnexpectedDisconnect(
                        targetSocket,
                        new IOException("Connection to server lost.", ex));
            } finally {
                try {
                    targetIn.close();
                } catch (IOException ignored) {
                }
            }
        }, "client-socket-reader");
        readerThread.setDaemon(true);
        readerThread.start();
    }

    private static void handleUnexpectedDisconnect(Socket targetSocket, IOException cause) {
        boolean shouldNotify = false;
        synchronized (WRITE_LOCK) {
            if (socket == targetSocket) {
                connectedEndpoint = null;
                socket = null;
                in = null;
                PrintWriter writerToClose = out;
                out = null;
                try {
                    if (targetSocket != null && !targetSocket.isClosed()) {
                        targetSocket.close();
                    }
                } catch (IOException ignored) {
                }
                if (writerToClose != null) {
                    writerToClose.close();
                }
                failAllPending(cause);
                shouldNotify = true;
            }
        }
        if (shouldNotify) {
            Runnable listener = connectionLostListener;
            if (listener != null) {
                listener.run();
            }
        }
    }

    private static void dispatchServerResponse(Response response) {
        if (response == null) {
            return;
        }

        String respAction = response.getAction() != null
                ? response.getAction().trim().toUpperCase()
                : null;

        // Handle incoming chat push.
        if (Actions.NEW_CHAT_MESSAGE.equals(respAction)) {
            ChatMessageData pushedMsg = fromJson(response.getData(), ChatMessageData.class);

            Consumer<ChatMessageData> listener = chatMessageListener;

            if (pushedMsg != null && listener != null) {
                listener.accept(pushedMsg);
            }
            return;
        }

        // Handle incoming friend request push.
        if (Actions.FRIEND_REQUEST_RECEIVED.equals(respAction)) {
            Consumer<Response> listener = friendRequestListener;

            if (listener != null) {
                listener.accept(response);
            }
            return;
        }

        // Handle accepted friend request push.
        if (Actions.FRIEND_REQUEST_ACCEPTED.equals(respAction)) {
            Consumer<Response> listener = friendAcceptedListener;

            if (listener != null) {
                listener.accept(response);
            }
            return;
        }

        // Handle removed friend push.
        if (Actions.FRIEND_REMOVED.equals(respAction)) {
            Consumer<Response> listener = friendRemovedListener;

            if (listener != null) {
                listener.accept(response);
            }
            return;
        }
        
        // Handle incoming notification push.
        if (Actions.NEW_NOTIFICATION.equals(respAction)) {
            Notification notification = fromJson(response.getData(), Notification.class);
            Consumer<Notification> listener = notificationListener;

            if (notification != null && listener != null) {
                listener.accept(notification);
            }
            return;
        }

        // Handle normal request responses.
        CompletableFuture<Response> pending = null;

        if (respAction != null) {
            ConcurrentLinkedQueue<CompletableFuture<Response>> queue = pendingRequests.get(respAction);

            if (queue != null) {
                pending = queue.poll();
            }
        }

        if (pending == null) {
            pending = pollFirstAnyPending();
        }

        if (pending != null) {
            pending.complete(response);
        }
    }

    private static CompletableFuture<Response> pollFirstAnyPending() {
        for (ConcurrentLinkedQueue<CompletableFuture<Response>> queue : pendingRequests.values()) {
            CompletableFuture<Response> future = queue.poll();
            if (future != null) {
                return future;
            }
        }
        return null;
    }

    private static void removePendingFuture(String action, CompletableFuture<Response> future) {
        ConcurrentLinkedQueue<CompletableFuture<Response>> queue = pendingRequests.get(action);
        if (queue != null) {
            queue.remove(future);
        }
    }

    private static void failAllPending(Throwable cause) {
        for (ConcurrentLinkedQueue<CompletableFuture<Response>> queue : pendingRequests.values()) {
            CompletableFuture<Response> future;
            while ((future = queue.poll()) != null) {
                future.completeExceptionally(cause);
            }
        }
    }

    private static String redactSensitiveFields(String json) {
        return json == null ? null
                : json.replaceAll(
                        "(?i)(\"(?:password|token|secret)\"\\s*:\\s*\")(?:\\\\.|[^\"\\\\])*(\")",
                        "$1[REDACTED]$2");
    }

    public static <T> T fromJson(String json, Class<T> type) {
        if (json == null || json.isBlank()) {
            return null;
        }
        return JSONB.fromJson(json, type);
    }

    public static <T> T fromJson(String json, Type type) {
        if (json == null || json.isBlank()) {
            return null;
        }
        return JSONB.fromJson(json, type);
    }

    public static boolean isConnected() {
        Socket current = socket;
        return current != null && current.isConnected() && !current.isClosed();
    }

    public static void close() {
        synchronized (WRITE_LOCK) {
            connectedEndpoint = null;
            failAllPending(new IOException("Client connection closed."));
            Socket toClose = socket;
            socket = null;
            in = null;
            PrintWriter writerToClose = out;
            out = null;
            // Close the socket first so the reader thread unblocks from readLine() cleanly.
            try {
                if (toClose != null && !toClose.isClosed()) {
                    toClose.close();
                }
            } catch (IOException ignored) {
            }
            if (writerToClose != null) {
                writerToClose.close();
            }
        }
    }
}
