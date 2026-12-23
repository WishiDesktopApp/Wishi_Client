package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.ChatMessageData;
import com.mycompany.wishiclient.model.ChatRoomSummary;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.Session;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Controller for the Chats & Secret Groups view (SCR-07 & SCR-08).
 * Currently initialized with GUI preview conversations until Step 3 wires live socket sync.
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
    private final Map<Integer, List<ChatMessageData>> previewMessages = new LinkedHashMap<>();
    private ChatRoomSummary activeRoom;

    @FXML
    private void initialize() {
        loadPreviewConversations();
    }

    @FXML
    private void handleNewChat() {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("New Conversation");
        info.setHeaderText("Start a Private or Secret Wish Chat");
        info.setContentText("Friend and contributed-wish target selection will connect to the server in Step 3.");
        info.showAndWait();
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

        ChatMessageData newMsg = new ChatMessageData(
                activeRoom.getRoomId(),
                previewMessages.getOrDefault(activeRoom.getRoomId(), List.of()).size() + 1,
                resolveCurrentUserId(),
                resolveCurrentUserName(),
                text,
                LocalDateTime.now()
        );

        previewMessages.computeIfAbsent(activeRoom.getRoomId(), k -> new ArrayList<>()).add(newMsg);
        activeRoom.setLastMessage(text);
        messageInputField.clear();

        appendMessageBubble(newMsg);
        renderRoomList(rooms);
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
        renderMessages(previewMessages.getOrDefault(room.getRoomId(), List.of()));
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
        return currentUser != null && currentUser.getUserId() > 0 ? currentUser.getUserId() : 1;
    }

    private String resolveCurrentUserName() {
        User currentUser = Session.getCurrentUser();
        return currentUser != null && currentUser.getName() != null && !currentUser.getName().isBlank()
                ? currentUser.getName()
                : "Nour El-Din";
    }

    // GUI preview data matching the mockup until Step 3 connects live server chat loading.
    private void loadPreviewConversations() {
        int myId = resolveCurrentUserId();
        String myName = resolveCurrentUserName();

        ChatRoomSummary keyboardGroup = new ChatRoomSummary(
                1,
                ROOM_WISH_GROUP,
                101,
                "Keychron K2 Mechanical Keyboard (RGB)",
                "Omar Tarek",
                myName + ", Salma Hassan",
                "Count me in! I'll contribute the remaining 300 EGP right now so we hit 100%.",
                0
        );
        ChatRoomSummary coffeeGroup = new ChatRoomSummary(
                2,
                ROOM_WISH_GROUP,
                102,
                "Nespresso Vertuo Coffee Machine",
                "Omar Tarek",
                myName + ", Salma Hassan, Karim Adel",
                "We reached 900 EGP! Ready to contribute?",
                1
        );
        ChatRoomSummary privateOmar = new ChatRoomSummary(
                3,
                ROOM_DIRECT,
                null,
                "Omar Tarek",
                null,
                myName + ", Omar Tarek",
                "Yes! See you there at 4:30 PM.",
                0
        );

        rooms.clear();
        rooms.addAll(List.of(keyboardGroup, coffeeGroup, privateOmar));

        previewMessages.clear();
        previewMessages.put(1, new ArrayList<>(List.of(
                new ChatMessageData(1, 1, myId + 1, "Salma Hassan",
                        "Hey! I just contributed 450 EGP toward Omar's Keychron keyboard. Want to split the rest?",
                        LocalDateTime.of(2026, 12, 23, 14, 12)),
                new ChatMessageData(1, 2, myId, myName,
                        "Count me in! I'll contribute the remaining 300 EGP right now so we hit 100%.",
                        LocalDateTime.of(2026, 12, 23, 14, 15))
        )));
        previewMessages.put(2, new ArrayList<>(List.of(
                new ChatMessageData(2, 1, myId + 2, "Karim Adel",
                        "We reached 900 EGP! Ready to contribute the last 100 EGP?",
                        LocalDateTime.of(2026, 12, 23, 13, 40))
        )));
        previewMessages.put(3, new ArrayList<>(List.of(
                new ChatMessageData(3, 1, myId + 3, "Omar Tarek",
                        "Are we meeting at the café later today?",
                        LocalDateTime.of(2026, 12, 23, 16, 10)),
                new ChatMessageData(3, 2, myId, myName,
                        "Yes! See you there at 4:30 PM.",
                        LocalDateTime.of(2026, 12, 23, 16, 12))
        )));

        selectRoom(keyboardGroup);
    }
}
