/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.Friendship;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.service.FriendService;
import com.mycompany.wishiclient.utils.DialogUtils;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.animation.PauseTransition;

public class FriendsController implements Initializable {

    @FXML
    private Button acceptedTabButton;
    @FXML
    private Button incomingTabButton;
    @FXML
    private Button findUsersTabButton;
    @FXML
    private FlowPane acceptedFriendsPane;
    @FXML
    private VBox incomingRequestsPane;
    @FXML
    private VBox findUsersPane;
    @FXML
    private TextField searchUsersField;
    @FXML
    private VBox discoverUsersListBox;

    private final FriendService friendService = new FriendService();
    private final ExecutorService networkExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "friends-network-thread");
        thread.setDaemon(true);
        return thread;
    });
    private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(300));
    private final Set<Integer> friendIds = new HashSet<>();
    private final Set<Integer> incomingRequestIds = new HashSet<>();
    private final Set<Integer> sentRequestIds = new HashSet<>();
    private List<User> friends = new ArrayList<>();
    private List<Friendship> incomingRequests = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        acceptedFriendsPane.getChildren().clear();
        incomingRequestsPane.getChildren().clear();
        discoverUsersListBox.getChildren().clear();
        searchDebounce.setOnFinished(event -> searchUsers(searchUsersField.getText()));
        showAcceptedTab();
        loadFriends();
        loadIncomingRequests();
        loadSentRequests();
    }

    @FXML
    private void handleShowAcceptedTab(ActionEvent event) {
        showAcceptedTab();
    }

    @FXML
    private void handleShowIncomingTab(ActionEvent event) {
        showIncomingTab();
    }

    @FXML
    private void handleShowFindUsersTab(ActionEvent event) {
        showFindUsersTab();
    }

    private void showAcceptedTab() {
        setTabVisible(acceptedFriendsPane, true);
        setTabVisible(incomingRequestsPane, false);
        setTabVisible(findUsersPane, false);
        setActiveTab(acceptedTabButton);
    }

    private void showIncomingTab() {
        setTabVisible(acceptedFriendsPane, false);
        setTabVisible(incomingRequestsPane, true);
        setTabVisible(findUsersPane, false);
        setActiveTab(incomingTabButton);
    }

    private void showFindUsersTab() {
        setTabVisible(acceptedFriendsPane, false);
        setTabVisible(incomingRequestsPane, false);
        setTabVisible(findUsersPane, true);
        setActiveTab(findUsersTabButton);
        searchUsers(searchUsersField.getText());
    }

    private void setTabVisible(Node pane, boolean visible) {
        pane.setVisible(visible);
        pane.setManaged(visible);
    }

    private void setActiveTab(Button activeButton) {
        setTabButtonState(acceptedTabButton, activeButton == acceptedTabButton);
        setTabButtonState(incomingTabButton, activeButton == incomingTabButton);
        setTabButtonState(findUsersTabButton, activeButton == findUsersTabButton);
    }

    private void setTabButtonState(Button button, boolean active) {
        button.getStyleClass().removeAll("tab-button", "tab-button-active");
        button.getStyleClass().add(active ? "tab-button-active" : "tab-button");
    }

    @FXML
    private void handleAcceptRequest(ActionEvent event) {
        int requesterId = (Integer) ((Node) event.getSource()).getUserData();
        Button button = (Button) event.getSource();
        button.setDisable(true);
        runRequest("Accept friend request", () -> {
            friendService.acceptFriendRequest(requesterId);
            return null;
        }, ignored -> {
            loadFriends();
            loadIncomingRequests();
            loadSentRequests();
            MainController.refreshFriendRequestsBadge();
        }, () -> button.setDisable(false));
    }

    @FXML
    private void handleDeclineRequest(ActionEvent event) {
        int requesterId = (Integer) ((Node) event.getSource()).getUserData();
        Button button = (Button) event.getSource();
        button.setDisable(true);
        runRequest("Decline friend request", () -> {
            friendService.declineFriendRequest(requesterId);
            return null;
        }, ignored -> {
            loadIncomingRequests();
            loadSentRequests();
            MainController.refreshFriendRequestsBadge();
        }, () -> button.setDisable(false));
    }

    @FXML
    private void handleSearchUsers(KeyEvent event) {
        searchDebounce.playFromStart();
    }

    @FXML
    private void handleAddFriend(ActionEvent event) {
        Button button = (Button) event.getSource();
        User user = (User) button.getUserData();
        button.setDisable(true);
        runRequest("Send friend request", () -> {
            friendService.sendFriendRequest(user.getUserId());
            return null;
        }, ignored -> {
            sentRequestIds.add(user.getUserId());
            searchUsers(searchUsersField.getText());
        }, () -> button.setDisable(false));
    }

    @FXML
    private void handleRemoveFriend(ActionEvent event) {
        Button button = (Button) event.getSource();
        int friendId = (Integer) button.getUserData();
        button.setDisable(true);
        runRequest("Remove friend", () -> {
            friendService.removeFriend(friendId);
            return null;
        }, ignored -> loadFriends(), () -> button.setDisable(false));
    }

    private void loadFriends() {
        runRequest("Load friends", friendService::getFriends, result -> {
            friends = result;
            friendIds.clear();
            for (User friend : friends) {
                friendIds.add(friend.getUserId());
            }
            renderFriends();
        });
    }

    private void loadIncomingRequests() {
        runRequest("Load incoming requests", friendService::getReceivedRequests, result -> {
            incomingRequests = result;
            incomingRequestIds.clear();
            for (Friendship request : incomingRequests) {
                incomingRequestIds.add(request.getRequesterId());
            }
            renderIncomingRequests();
        });
    }

    private void loadSentRequests() {
        runRequest("Load sent requests", friendService::getSentRequests, result -> {
            sentRequestIds.clear();
            for (Friendship request : result) {
                sentRequestIds.add(request.getReceiverId());
            }
            if (!searchUsersField.getText().isBlank()) {
                searchUsers(searchUsersField.getText());
            }
        });
    }

    public void refreshIncomingRequests() {
        loadIncomingRequests();
    }

    public void refreshAcceptedFriends() {
        loadFriends();
    }

    private void searchUsers(String searchText) {
        String query = searchText == null ? "" : searchText.trim();
        runRequest("Search users", () -> friendService.searchUsers(query), users -> {
            if (query.equals(searchUsersField.getText().trim())) {
                renderSearchResults(query, users);
            }
        });
    }

    private void renderFriends() {
        acceptedFriendsPane.getChildren().clear();
        acceptedTabButton.setText("Accepted (" + friends.size() + ")");
        if (friends.isEmpty()) {
            acceptedFriendsPane.getChildren().add(emptyMessage("You don't have any friends yet."));
            return;
        }

        for (User friend : friends) {
            HBox row = new HBox(14);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.getStyleClass().add("card");
            row.setPrefWidth(440);
            row.setPadding(new Insets(16, 18, 16, 18));

            Label avatar = avatarLabel(friend.getName(), "avatar-teal", 44);
            VBox details = new VBox(2);
            details.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(details, javafx.scene.layout.Priority.ALWAYS);
            Label name = new Label(displayName(friend));
            name.getStyleClass().add("friend-name");
            Label status = new Label(friend.isOnline() ? "Online" : "Offline");
            status.getStyleClass().add("friend-email");
            details.getChildren().addAll(name, status);

            Button removeButton = new Button("Remove");
            removeButton.getStyleClass().add("btn-outline");
            removeButton.setUserData(friend.getUserId());
            removeButton.setOnAction(this::handleRemoveFriend);
            row.getChildren().addAll(avatar, details, removeButton);
            acceptedFriendsPane.getChildren().add(row);
        }
    }

    private void renderIncomingRequests() {
        incomingRequestsPane.getChildren().clear();
        incomingTabButton.setText("Incoming (" + incomingRequests.size() + ")");
        if (incomingRequests.isEmpty()) {
            incomingRequestsPane.getChildren().add(emptyMessage("You have no incoming friend requests."));
            return;
        }

        for (Friendship request : incomingRequests) {
            HBox row = new HBox(14);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.getStyleClass().add("card-highlight-yellow");
            row.setPadding(new Insets(16, 20, 16, 20));

            Label avatar = avatarLabel(
                    displayName(request.getRequesterName(), request.getRequesterId()),
                    "avatar-yellow", 44);
            VBox details = new VBox(2);
            details.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(details, javafx.scene.layout.Priority.ALWAYS);
            Label name = new Label(displayName(request.getRequesterName(), request.getRequesterId()));
            name.getStyleClass().add("friend-name");
            Label context = new Label(request.getRequestedAt() == null
                    ? "Wants to connect"
                    : "Requested " + request.getRequestedAt().toString().replace('T', ' '));
            context.getStyleClass().add("friend-email");
            details.getChildren().addAll(name, context);

            Button acceptButton = new Button("Accept");
            acceptButton.getStyleClass().add("btn-primary");
            acceptButton.setUserData(request.getRequesterId());
            acceptButton.setOnAction(this::handleAcceptRequest);
            Button declineButton = new Button("Decline");
            declineButton.getStyleClass().add("btn-outline");
            declineButton.setUserData(request.getRequesterId());
            declineButton.setOnAction(this::handleDeclineRequest);
            HBox actions = new HBox(8, acceptButton, declineButton);
            actions.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

            row.getChildren().addAll(avatar, details, actions);
            incomingRequestsPane.getChildren().add(row);
        }
    }

    private void renderSearchResults(String query, List<User> users) {
        if (!query.equals(searchUsersField.getText().trim())) {
            return;
        }
        discoverUsersListBox.getChildren().clear();

        boolean foundResult = false;
        for (User user : users) {
            if (user.getUserId() == com.mycompany.wishiclient.network.Session.getCurrentUser().getUserId()) {
                continue;
            }
            foundResult = true;
            HBox row = new HBox(14);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.getStyleClass().add("user-row");
            row.setPadding(new Insets(12, 14, 12, 14));

            Label avatar = avatarLabel(user.getName(), "avatar-yellow", 38);
            VBox details = new VBox(2);
            details.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(details, javafx.scene.layout.Priority.ALWAYS);
            Label name = new Label(displayName(user));
            name.getStyleClass().add("friend-name");
            Label status = new Label(user.isOnline() ? "Online" : "Offline");
            status.getStyleClass().add("friend-email");
            details.getChildren().addAll(name, status);

            Node action;
            if (friendIds.contains(user.getUserId())) {
                action = statusLabel("Already friends", "status-accepted-text");
            } else if (incomingRequestIds.contains(user.getUserId())) {
                action = statusLabel("Incoming request", "status-accepted-text");
            } else if (sentRequestIds.contains(user.getUserId())) {
                action = statusLabel("Request sent", "status-accepted-text");
            } else {
                Button addButton = new Button("+ Add Friend");
                addButton.getStyleClass().add("btn-primary");
                addButton.setUserData(user);
                addButton.setOnAction(this::handleAddFriend);
                action = addButton;
            }
            row.getChildren().addAll(avatar, details, action);
            discoverUsersListBox.getChildren().add(row);
        }

        if (!foundResult) {
            discoverUsersListBox.getChildren().add(emptyMessage("No users found."));
        }
    }

    private Label avatarLabel(String name, String styleClass, double size) {
        Label avatar = new Label(initials(name));
        avatar.setAlignment(javafx.geometry.Pos.CENTER);
        avatar.setMinSize(size, size);
        avatar.setMaxSize(size, size);
        avatar.getStyleClass().add(styleClass);
        return avatar;
    }

    private Label statusLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private Label emptyMessage(String message) {
        Label label = new Label(message);
        label.getStyleClass().add("friend-email");
        return label;
    }

    private String displayName(User user) {
        return displayName(user.getName(), user.getUserId());
    }

    private String displayName(String name, int userId) {
        return name == null || name.isBlank()
                ? "User #" + userId
                : name;
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private <T> void runRequest(String title, IoSupplier<T> request, Consumer<T> onSuccess) {
        runRequest(title, request, onSuccess, () -> {
        });
    }

    private <T> void runRequest(String title, IoSupplier<T> request, Consumer<T> onSuccess, Runnable onFailure) {
        networkExecutor.execute(() -> {
            try {
                T result = request.get();
                Platform.runLater(() -> onSuccess.accept(result));
            } catch (IOException | RuntimeException ex) {
                Platform.runLater(() -> {
                    onFailure.run();
                    DialogUtils.showError(title, ex.getMessage() == null ? title + " failed." : ex.getMessage());
                });
            }
        });
    }

    @FunctionalInterface
    private interface IoSupplier<T> {

        T get() throws IOException;
    }
}
