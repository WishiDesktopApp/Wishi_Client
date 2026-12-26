package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.ChatMessageData;
import com.mycompany.wishiclient.model.ChatRequestData;
import com.mycompany.wishiclient.model.ChatRoomSummary;
import com.mycompany.wishiclient.model.ChatTargetsData;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import com.mycompany.wishiclient.network.Session;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Controller for the Chats & Secret Groups view (SCR-07 & SCR-08),
 * connected to live server requests and real-time NEW_CHAT_MESSAGE pushes.
 */
public class ChatsController {

    private static final String ROOM_DIRECT = "DIRECT";
    private static final String ROOM_WISH_GROUP = "WISH_GROUP";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private Button newChatButton;
    @FXML
    private VBox conversationsListBox;
    @FXML
    private Label chatHeaderTitleLabel;
    @FXML
    private Label chatParticipantsLabel;
    @FXML
    private HBox secretModeBanner;
    @FXML
    private Label secretBannerTextLabel;
    @FXML
    private ScrollPane messagesScrollPane;
    @FXML
    private VBox messagesContainer;
    @FXML
    private TextField messageInputField;
    @FXML
    private Button sendMessageButton;

    private final List<ChatRoomSummary> rooms = new ArrayList<>();
    private ChatRoomSummary activeRoom;
    private Integer preferredRoomId;

    @FXML
    private void initialize() {
        setComposerEnabled(false);
        loadRoomsAsync(true);
    }

    public void openRoomDirectly(ChatRoomSummary room) {
        if (room == null) {
            return;
        }
        preferredRoomId = room.getRoomId();
        upsertRoom(room);
        selectRoom(room);
    }

    @FXML
    private void handleNewChat() {
        newChatButton.setDisable(true);
        runAsync("chat-targets-thread", () -> {
            try {
                Response response = ClientConnection.sendRequest(Actions.GET_CHAT_TARGETS, null);
                Platform.runLater(() -> {
                    newChatButton.setDisable(false);
                    if (response == null || !response.isSuccess()) {
                        showError(response != null ? response.getMessage() : "Failed to load chat targets.");
                        return;
                    }
                    ChatTargetsData targets = ClientConnection.fromJson(response.getData(), ChatTargetsData.class);
                    showNewChatPicker(targets);
                });
            } catch (IOException ex) {
                Platform.runLater(() -> {
                    newChatButton.setDisable(false);
                    showError("Could not reach server: " + ex.getMessage());
                });
            }
        });
    }

    @FXML
    private void handleSendMessage() {
        if (activeRoom == null) {
            return;
        }
        String text = messageInputField.getText() == null ? "" : messageInputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }

        int targetRoomId = activeRoom.getRoomId();
        sendMessageButton.setDisable(true);
        messageInputField.clear();

        runAsync("send-chat-thread", () -> {
            try {
                ChatRequestData payload = new ChatRequestData(0, 0, targetRoomId, text);
                Response response = ClientConnection.sendRequest(Actions.SEND_CHAT_MESSAGE, payload);
                Platform.runLater(() -> {
                    sendMessageButton.setDisable(false);
                    if (response == null || !response.isSuccess()) {
                        messageInputField.setText(text);
                        showError(response != null ? response.getMessage() : "Could not send message.");
                        return;
                    }
                    ChatMessageData sentMsg = ClientConnection.fromJson(response.getData(), ChatMessageData.class);
                    if (sentMsg != null && activeRoom != null && activeRoom.getRoomId() == sentMsg.getRoomId()) {
                        appendMessageBubble(sentMsg);
                        activeRoom.setLastMessage(sentMsg.getContent());
                        renderRoomList(rooms);
                    }
                });
            } catch (IOException ex) {
                Platform.runLater(() -> {
                    sendMessageButton.setDisable(false);
                    messageInputField.setText(text);
                    showError("Failed to send message: " + ex.getMessage());
                });
            }
        });
    }

    public void onIncomingPushMessage(ChatMessageData message) {
        if (message == null) {
            return;
        }
        if (activeRoom != null && activeRoom.getRoomId() == message.getRoomId()) {
            appendMessageBubble(message);
            activeRoom.setLastMessage(message.getContent());
            activeRoom.setUnreadCount(0);
            renderRoomList(rooms);
            markRoomAsReadAsync(message.getRoomId());
        } else {
            loadRoomsAsync(false);
        }
    }

    private void loadRoomsAsync(boolean selectFirstIfNone) {
        runAsync("load-rooms-thread", () -> {
            try {
                Response response = ClientConnection.sendRequest(Actions.GET_MY_CHAT_ROOMS, null);
                Platform.runLater(() -> {
                    if (response == null || !response.isSuccess()) {
                        showError(response != null ? response.getMessage() : "Could not load conversations.");
                        return;
                    }
                    ChatRoomSummary[] array = ClientConnection.fromJson(response.getData(), ChatRoomSummary[].class);
                    rooms.clear();
                    if (array != null) {
                        rooms.addAll(Arrays.asList(array));
                    }

                    int targetId = preferredRoomId != null
                            ? preferredRoomId
                            : (activeRoom != null ? activeRoom.getRoomId() : -1);
                    if (targetId > 0) {
                        activeRoom = findRoomById(targetId);
                    }

                    renderRoomList(rooms);

                    if (selectFirstIfNone && activeRoom == null && !rooms.isEmpty()) {
                        selectRoom(rooms.get(0));
                    } else if (rooms.isEmpty()) {
                        showEmptyConversationsState();
                    }
                });
            } catch (IOException ex) {
                Platform.runLater(() -> showError("Could not load conversations: " + ex.getMessage()));
            }
        });
    }

    private void showNewChatPicker(ChatTargetsData targets) {
        List<ChatTargetOption> options = new ArrayList<>();
        if (targets != null && targets.getFriends() != null) {
            for (User friend : targets.getFriends()) {
                options.add(new ChatTargetOption(
                        true,
                        friend.getUserId(),
                        0,
                        "Private Chat • " + friend.getName()));
            }
        }
        if (targets != null && targets.getContributedWishes() != null) {
            for (ChatRoomSummary wish : targets.getContributedWishes()) {
                int wishId = wish.getWishId() != null ? wish.getWishId() : 0;
                options.add(new ChatTargetOption(
                        false,
                        0,
                        wishId,
                        "Secret Gift • Gift for " + wish.getOwnerName() + ": " + wish.getTitle()));
            }
        }

        if (options.isEmpty()) {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("No Chat Targets");
            info.setHeaderText("Nothing available to open yet");
            info.setContentText("Accept a friend request for private chat, or contribute to a friend's wish for a secret gift group.");
            info.showAndWait();
            return;
        }

        ChoiceDialog<ChatTargetOption> dialog = new ChoiceDialog<>(options.get(0), options);
        dialog.setTitle("New Conversation");
        dialog.setHeaderText("Choose a friend or a contributed wish gift group");
        dialog.setContentText("Chat with:");
        dialog.showAndWait().ifPresent(this::openTargetChat);
    }

    private void openTargetChat(ChatTargetOption option) {
        String action = option.isDirect ? Actions.OPEN_DIRECT_CHAT : Actions.OPEN_WISH_CHAT;
        ChatRequestData payload = option.isDirect
                ? new ChatRequestData(option.targetUserId, 0, 0, null)
                : new ChatRequestData(0, option.wishId, 0, null);

        runAsync("open-chat-thread", () -> {
            try {
                Response response = ClientConnection.sendRequest(action, payload);
                Platform.runLater(() -> {
                    if (response == null || !response.isSuccess()) {
                        showError(response != null ? response.getMessage() : "Could not open chat.");
                        return;
                    }
                    ChatRoomSummary openedRoom = ClientConnection.fromJson(response.getData(), ChatRoomSummary.class);
                    if (openedRoom != null) {
                        upsertRoom(openedRoom);
                        selectRoom(openedRoom);
                    }
                });
            } catch (IOException ex) {
                Platform.runLater(() -> showError("Could not open chat: " + ex.getMessage()));
            }
        });
    }

    public void renderRoomList(List<ChatRoomSummary> roomList) {
        conversationsListBox.getChildren().clear();
        for (ChatRoomSummary room : roomList) {
            conversationsListBox.getChildren().add(createRoomCard(room));
        }
        updateSidebarUnreadBadge();
    }

    private VBox createRoomCard(ChatRoomSummary room) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(12, 14, 12, 14));
        boolean isSelected = activeRoom != null && activeRoom.getRoomId() == room.getRoomId();
        card.getStyleClass().add(isSelected ? "chat-room-card-active" : "chat-room-card");

        boolean isSecret = ROOM_WISH_GROUP.equals(room.getRoomType());

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label typeBadge = new Label(isSecret ? "Secret Gift" : "Private");
        typeBadge.getStyleClass().add(isSecret ? "chat-badge-secret" : "chat-badge-private");
        topRow.getChildren().add(typeBadge);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topRow.getChildren().add(spacer);

        if (room.getUnreadCount() > 0) {
            Label unreadBadge = new Label(String.valueOf(room.getUnreadCount()));
            unreadBadge.getStyleClass().add("badge-yellow");
            topRow.getChildren().add(unreadBadge);
        }

        String displayTitle = isSecret && room.getOwnerName() != null
                ? "Gift for " + room.getOwnerName() + ": " + room.getTitle()
                : room.getTitle();
        Label titleLabel = new Label(displayTitle);
        titleLabel.getStyleClass().add("chat-room-title");
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        String preview = room.getLastMessage() != null && !room.getLastMessage().isBlank()
                ? room.getLastMessage()
                : "No messages yet";
        Label previewLabel = new Label(preview);
        previewLabel.getStyleClass().add("chat-room-preview");
        previewLabel.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(topRow, titleLabel, previewLabel);
        card.setOnMouseClicked(event -> selectRoom(room));
        return card;
    }

    public void selectRoom(ChatRoomSummary room) {
        this.activeRoom = room;
        room.setUnreadCount(0);
        setComposerEnabled(true);

        boolean isSecret = ROOM_WISH_GROUP.equals(room.getRoomType());
        chatHeaderTitleLabel.setText(isSecret
                ? "Secret Gift Group: " + room.getTitle()
                : room.getTitle());
        chatParticipantsLabel.setText(room.getParticipantsText() != null && !room.getParticipantsText().isBlank()
                ? "Participants: " + room.getParticipantsText()
                : "");

        if (isSecret) {
            String owner = room.getOwnerName() != null ? room.getOwnerName() : "The wish owner";
            secretBannerTextLabel.setText("Owner Strictly Excluded: " + owner
                    + " cannot view, join, or be invited to this secret coordination chat.");
            secretModeBanner.setVisible(true);
            secretModeBanner.setManaged(true);
        } else {
            secretModeBanner.setVisible(false);
            secretModeBanner.setManaged(false);
        }

        renderRoomList(rooms);
        loadMessagesAsync(room.getRoomId());
    }

    private void loadMessagesAsync(int roomId) {
        messagesContainer.getChildren().clear();
        runAsync("load-messages-thread", () -> {
            try {
                ChatRequestData payload = new ChatRequestData(0, 0, roomId, null);
                Response response = ClientConnection.sendRequest(Actions.GET_CHAT_MESSAGES, payload);
                Platform.runLater(() -> {
                    if (activeRoom == null || activeRoom.getRoomId() != roomId) {
                        return;
                    }
                    if (response == null || !response.isSuccess()) {
                        showError(response != null ? response.getMessage() : "Could not load chat history.");
                        return;
                    }
                    ChatMessageData[] array = ClientConnection.fromJson(response.getData(), ChatMessageData[].class);
                    List<ChatMessageData> loaded = array != null ? Arrays.asList(array) : List.of();
                    renderMessages(loaded);
                });
            } catch (IOException ex) {
                Platform.runLater(() -> showError("Could not load messages: " + ex.getMessage()));
            }
        });
    }

    private void markRoomAsReadAsync(int roomId) {
        runAsync("mark-read-thread", () -> {
            try {
                ClientConnection.sendRequest(Actions.MARK_CHAT_READ, new ChatRequestData(0, 0, roomId, null));
            } catch (IOException ignored) {
            }
        });
    }

    public void renderMessages(List<ChatMessageData> messages) {
        messagesContainer.getChildren().clear();
        for (ChatMessageData message : messages) {
            appendMessageBubble(message);
        }
    }

    public void appendMessageBubble(ChatMessageData message) {
        boolean isMine = message.getSenderId() == resolveCurrentUserId();

        VBox rowWrapper = new VBox(4);
        rowWrapper.setFillWidth(false);
        rowWrapper.setMaxWidth(Double.MAX_VALUE);
        rowWrapper.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        String timeText = message.getSentAt() != null ? message.getSentAt().format(TIME_FORMAT) : "";
        String senderLabelText = (message.getSenderName() != null ? message.getSenderName() : "User")
                + (timeText.isEmpty() ? "" : " • " + timeText);
        Label metaLabel = new Label(senderLabelText);
        metaLabel.getStyleClass().add("chat-msg-meta");

        Label bubbleLabel = new Label(message.getContent());
        bubbleLabel.setWrapText(true);
        bubbleLabel.setMaxWidth(460);
        bubbleLabel.getStyleClass().add(isMine ? "chat-bubble-sent" : "chat-bubble-received");

        rowWrapper.getChildren().addAll(metaLabel, bubbleLabel);
        messagesContainer.getChildren().add(rowWrapper);

        Platform.runLater(() -> messagesScrollPane.setVvalue(1.0));
    }

    private void upsertRoom(ChatRoomSummary updatedRoom) {
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).getRoomId() == updatedRoom.getRoomId()) {
                rooms.set(i, updatedRoom);
                return;
            }
        }
        rooms.add(0, updatedRoom);
    }

    private ChatRoomSummary findRoomById(int roomId) {
        for (ChatRoomSummary room : rooms) {
            if (room.getRoomId() == roomId) {
                return room;
            }
        }
        return null;
    }

    private void showEmptyConversationsState() {
        conversationsListBox.getChildren().clear();
        Label emptyHint = new Label("No conversations yet.\nClick \"+ New Chat\" above to start.");
        emptyHint.getStyleClass().add("chat-room-preview");
        emptyHint.setWrapText(true);
        emptyHint.setPadding(new Insets(12, 6, 12, 6));
        conversationsListBox.getChildren().add(emptyHint);

        setComposerEnabled(false);
        chatHeaderTitleLabel.setText("No conversations yet");
        chatParticipantsLabel.setText("Click \"+ New Chat\" to message a friend or join a secret gift group.");
        secretModeBanner.setVisible(false);
        secretModeBanner.setManaged(false);
        messagesContainer.getChildren().clear();
    }

    private void setComposerEnabled(boolean enabled) {
        messageInputField.setDisable(!enabled);
        sendMessageButton.setDisable(!enabled);
    }

    private void updateSidebarUnreadBadge() {
        int unreadRooms = 0;
        for (ChatRoomSummary room : rooms) {
            if (room.getUnreadCount() > 0) {
                unreadRooms++;
            }
        }
        MainController.refreshChatsBadge(unreadRooms);
    }

    private int resolveCurrentUserId() {
        User currentUser = Session.getCurrentUser();
        return currentUser != null ? currentUser.getUserId() : -1;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Chat Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void runAsync(String threadName, Runnable task) {
        Thread thread = new Thread(task, threadName);
        thread.setDaemon(true);
        thread.start();
    }

    private static final class ChatTargetOption {
        private final boolean isDirect;
        private final int targetUserId;
        private final int wishId;
        private final String label;

        private ChatTargetOption(boolean isDirect, int targetUserId, int wishId, String label) {
            this.isDirect = isDirect;
            this.targetUserId = targetUserId;
            this.wishId = wishId;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
