package com.mycompany.wishiclient.network;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Manages the client TCP socket connection and JSON-B request/response
 * exchange.
 */
public final class ClientConnection {

    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final Jsonb JSONB = JsonbBuilder.create();

    private static Socket socket;
    private static BufferedReader in;
    private static PrintWriter out;
    private static String connectedEndpoint;

    private ClientConnection() {
    }

    public static synchronized void connect() throws IOException {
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
        } catch (IOException ex) {
            try {
                newSocket.close();
            } catch (IOException ignored) {
            }
            close();
            throw ex;
        }
    }

    public static synchronized Response sendRequest(String action, Object payload) throws IOException {
        String payloadJson = payload != null ? JSONB.toJson(payload) : null;
        String requestJson = JSONB.toJson(new Request(action, payloadJson));
        String safePayloadJson = redactSensitiveFields(payloadJson);
        System.out.println("Outgoing request: " + JSONB.toJson(new Request(action, safePayloadJson)));

        try {
            return sendRaw(requestJson);
        } catch (IOException firstFailure) {
            // Reconnect once in case the server restarted or the previous socket dropped
            close();
            return sendRaw(requestJson);
        }
    }

    private static Response sendRaw(String requestJson) throws IOException {
        connect();
        out.println(requestJson);
        if (out.checkError()) {
            throw new IOException("Failed to send request to server.");
        }

        String responseLine = in.readLine();
        if (responseLine == null) {
            throw new IOException("Server closed the connection.");
        }
        Response response = JSONB.fromJson(responseLine, Response.class);
        if (response == null) {
            System.out.println("Incoming response: " + responseLine);
        } else {
            String safeData = redactSensitiveFields(response.getData());
            System.out.println("Incoming response: success=" + response.isSuccess()
                    + ", message=" + response.getMessage()
                    + ", data=" + safeData);
        }
        return response;
    }

    private static String redactSensitiveFields(String json) {
        return json == null ? null : json.replaceAll(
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

    public static synchronized boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public static synchronized void close() {
        connectedEndpoint = null;
        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException ignored) {
        }
        in = null;
        if (out != null) {
            out.close();
        }
        out = null;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        socket = null;
    }
}
