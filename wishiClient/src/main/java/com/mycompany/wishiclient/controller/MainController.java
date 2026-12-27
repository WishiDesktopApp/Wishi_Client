package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.model.ChatMessageData;
import com.mycompany.wishiclient.model.ChatRoomSummary;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import com.mycompany.wishiclient.network.Session;
import com.mycompany.wishiclient.model.Friendship;
import com.mycompany.wishiclient.model.Notification;
import com.mycompany.wishiclient.service.FriendService;
import com.mycompany.wishiclient.service.NotificationService;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainController implements Initializable {

    @FXML
    private VBox sidebar;

    @FXML
    private ImageView brandLogoImageView;

    @FXML
    private Button navMyWishListButton;

    @FXML
    private Button navProductCatalogButton;

    @FXML
    private Button navFriendsButton;

    @FXML
    private Label friendRequestsBadgeLabel;

    @FXML
    private Button navFriendsWishListsButton;

    @FXML
    private Button navChatsButton;

    @FXML
    private Button navNotificationsButton;

    @FXML
    private Label notificationsBadgeLabel;

    @FXML
    private Label chatsBadgeLabel;

    @FXML
    private Button navMyProfileButton;

    @FXML
    private Button signOutButton;

    @FXML
    private Label userInitialsLabel;

    @FXML
    private Label userNameLabel;

    @FXML
    private Label userEmailLabel;

    @FXML
    private StackPane contentPane;

    private List<Button> navButtons;

    private static MainController instance;

    private ChatsController activeChatsController;
    private FriendsController activeFriendsController;
    private final FriendService friendService = new FriendService();
    private boolean serverDisconnectDialogShown = false;

    private NotificationController activeNotificationController;
    private final NotificationService notificationService = new NotificationService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        bindResponsiveLogo(brandLogoImageView, sidebar);

        instance = this;

        navButtons = List.of(
                navMyWishListButton,
                navProductCatalogButton,
                navFriendsButton,
                navFriendsWishListsButton,
                navChatsButton,
                navNotificationsButton,
                navMyProfileButton);

        refreshUserSidebarCard(Session.getCurrentUser());

        showPage("my_wish_list", navMyWishListButton);

        ClientConnection.setChatMessageListener(
                message -> Platform.runLater(
                        () -> handleIncomingChatPush(message)));
        ClientConnection.setFriendRequestListener(
                response -> Platform.runLater(
                        this::handleIncomingFriendRequestPush));
        ClientConnection.setFriendAcceptedListener(
                response -> Platform.runLater(
                        this::handleIncomingFriendAcceptedPush));
        ClientConnection.setFriendRemovedListener(
                response -> Platform.runLater(
                        this::handleIncomingFriendRemovedPush));
        ClientConnection.setNotificationListener(
                notification -> Platform.runLater(
                        () -> handleIncomingNotificationPush(notification)));
        ClientConnection.setConnectionLostListener(
                () -> Platform.runLater(this::handleServerDisconnected));
        refreshUnreadChatsCountAsync();
        refreshFriendRequestsBadgeAsync();
        refreshNotificationsBadgeAsync();
    }

    public static void refreshCurrentUserSummary() {
        if (instance != null) {
            instance.refreshUserSidebarCard(Session.getCurrentUser());
        }
    }

    private void refreshUserSidebarCard(User currentUser) {
        if (currentUser == null || currentUser.getName() == null || currentUser.getName().isBlank()) {
            return;
        }
        String name = currentUser.getName().trim();
        userNameLabel.setText(name);
        userInitialsLabel.setText(ProfileController.buildInitials(name));
        userEmailLabel.setText(
                currentUser.getBirthDate() != null
                        ? currentUser.getBirthDate().toString()
                        : "Active member");
    }

    private void bindResponsiveLogo(
            ImageView logo,
            VBox container) {

        var size = Bindings.max(
                56.0,
                Bindings.min(
                        112.0,
                        container.widthProperty().multiply(0.48)));

        logo.fitWidthProperty().bind(size);
        logo.fitHeightProperty().bind(size);
    }

    /**
     * Loads a page inside the contentPane.
     */
    public void showPage(String page, Button activeButton) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/mycompany/wishiclient/view/"
                            + page + ".fxml"));

            Parent view = loader.load();

            Object loadedController = loader.getController();
            activeFriendsController = loadedController instanceof FriendsController
                    ? (FriendsController) loadedController
                    : null;
            // Pass the logged-in user's ID to FriendsWishListsController.
            if (loadedController instanceof FriendsWishListsController) {

                User currentUser = Session.getCurrentUser();

                if (currentUser != null) {

                    FriendsWishListsController controller = (FriendsWishListsController) loadedController;

                    controller.setCurrentUserId(
                            currentUser.getUserId());

                    System.out.println(
                            "Friends Wish Lists - Current User ID: "
                            + currentUser.getUserId());

                } else {

                    System.out.println(
                            "Error: No logged-in user found in Session.");
                }
            }

            // Track active ChatsController.
            activeChatsController = loadedController instanceof ChatsController
                    ? (ChatsController) loadedController
                    : null;

            activeNotificationController = loadedController instanceof NotificationController
                    ? (NotificationController) loadedController
                    : null;

            contentPane.getChildren().setAll(view);

            setActiveButton(activeButton);

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();
        }
    }

    /**
     * Updates the selected navigation button.
     */
    private void setActiveButton(Button activeButton) {

        for (Button button : navButtons) {
            button.getStyleClass().removeAll(
                    "active",
                    "nav-button-active");
        }

        if (activeButton != null) {

            activeButton.getStyleClass().add(
                    "nav-button-active");

            Platform.runLater(activeButton::requestFocus);
        }
    }

    @FXML
    private void handleShowMyWishList() {

        showPage(
                "my_wish_list",
                navMyWishListButton);
    }

    @FXML
    public void handleShowProductCatalog() {

        showPage(
                "product_category",
                navProductCatalogButton);
    }

    @FXML
    private void handleShowFriends() {

        showPage(
                "friends_and_requests",
                navFriendsButton);
    }

    /**
     * Opens product catalog from another screen.
     */
    public static void openProductCatalog() {

        if (instance != null) {

            instance.showPage(
                    "product_category",
                    instance.navProductCatalogButton);
        }
    }

    @FXML
    private void handleShowFriendsWishLists() {

        showPage(
                "friends_wish_lists",
                navFriendsWishListsButton);
    }

    @FXML
    private void handleShowChats() {

        showPage(
                "chats",
                navChatsButton);
    }

    /**
     * Opens the Chats screen and jumps straight to the given chat room.
     */
    public static void openChatRoom(ChatRoomSummary room) {

        if (instance == null || room == null) {
            return;
        }

        instance.showPage(
                "chats",
                instance.navChatsButton);

        if (instance.activeChatsController != null) {
            instance.activeChatsController.openRoomDirectly(room);
        }
    }

    public void updateChatsBadge(int unreadCount) {

        if (chatsBadgeLabel == null) {
            return;
        }

        if (unreadCount > 0) {

            chatsBadgeLabel.setText(
                    String.valueOf(unreadCount));

            chatsBadgeLabel.setVisible(true);
            chatsBadgeLabel.setManaged(true);

        } else {

            chatsBadgeLabel.setVisible(false);
            chatsBadgeLabel.setManaged(false);
        }
    }

    public static void refreshChatsBadge(int unreadCount) {

        if (instance != null) {
            instance.updateChatsBadge(unreadCount);
        }
    }

    private void handleIncomingChatPush(ChatMessageData message) {

        if (activeChatsController != null) {

            activeChatsController.onIncomingPushMessage(message);

        } else {

            refreshUnreadChatsCountAsync();
        }
    }

    public void refreshUnreadChatsCountAsync() {

        Thread thread = new Thread(() -> {

            try {

                Response response = ClientConnection.sendRequest(
                        Actions.GET_UNREAD_CHAT_COUNT,
                        null);

                if (response != null && response.isSuccess()) {

                    Integer count = ClientConnection.fromJson(
                            response.getData(),
                            Integer.class);

                    int unread = count != null ? count : 0;

                    Platform.runLater(
                            () -> updateChatsBadge(unread));
                }

            } catch (IOException ignored) {
                // Keep UI usable if server is temporarily unreachable.
            }

        }, "unread-chat-count-thread");

        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void handleShowNotifications() {

        showPage(
                "notification",
                navNotificationsButton);
    }

    @FXML
    private void handleShowMyProfile() {

        showPage(
                "profile",
                navMyProfileButton);
    }

    @FXML
    private void handleSignOut() {
        navigateToLogin();
    }

    private void handleServerDisconnected() {
        if (serverDisconnectDialogShown || !Session.isLoggedIn()) {
            return;
        }
        serverDisconnectDialogShown = true;

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Server Disconnected");
        alert.setHeaderText("Connection to the server was lost.");
        alert.setContentText("The server has shut down or closed the connection. Click \"Go to Login\" to return to the login screen.");

        ButtonType goToLoginButton = new ButtonType("Go to Login", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(goToLoginButton);

        alert.showAndWait();
        navigateToLogin();
    }

    private void navigateToLogin() {
        ClientConnection.setConnectionLostListener(null);
        ClientConnection.setChatMessageListener(null);

        activeChatsController = null;

        Session.clear();

        ClientConnection.close();
        ClientConnection.setFriendRequestListener(null);
        ClientConnection.setFriendAcceptedListener(null);
        ClientConnection.setFriendRemovedListener(null);
        ClientConnection.setNotificationListener(null);
        activeFriendsController = null;

        try {

            App.setRoot("login");

        } catch (IOException ex) {

            ex.printStackTrace();
        }
    }

    private void handleIncomingFriendRequestPush() {

        // Refresh the incoming requests list if Friends page is open.
        if (activeFriendsController != null) {
            activeFriendsController.refreshIncomingRequests();
        }

        // Refresh the badge count.
        refreshFriendRequestsBadgeAsync();
    }

    private void handleIncomingFriendAcceptedPush() {

        if (activeFriendsController != null) {
            activeFriendsController.refreshAcceptedFriends();
        }

        refreshFriendRequestsBadgeAsync();
    }

    private void handleIncomingFriendRemovedPush() {

        if (activeFriendsController != null) {
            activeFriendsController.refreshAcceptedFriends();
        }

        refreshFriendRequestsBadgeAsync();
    }

    public static void refreshFriendRequestsBadge() {

        if (instance != null) {
            instance.refreshFriendRequestsBadgeAsync();
        }
    }

    private void refreshFriendRequestsBadgeAsync() {

        Thread thread = new Thread(() -> {

            try {

                int count = friendService.getReceivedRequests().size();
                Platform.runLater(() -> updateFriendRequestsBadge(count));

            } catch (IOException ignored) {
                // Keep UI usable if server is temporarily unreachable.
            }

        }, "friend-requests-badge-thread");

        thread.setDaemon(true);
        thread.start();
    }

    private void updateFriendRequestsBadge(int requestCount) {

        if (friendRequestsBadgeLabel == null) {
            return;
        }

        if (requestCount > 0) {
            friendRequestsBadgeLabel.setText(String.valueOf(requestCount));
            friendRequestsBadgeLabel.setVisible(true);
            friendRequestsBadgeLabel.setManaged(true);
        } else {
            friendRequestsBadgeLabel.setVisible(false);
            friendRequestsBadgeLabel.setManaged(false);
        }
    }

    private void handleIncomingNotificationPush(Notification notification) {

        if (activeNotificationController != null) {
            activeNotificationController.onIncomingNotification(notification);
        }

        refreshNotificationsBadgeAsync();
    }

    public static void refreshNotificationsBadge() {

        if (instance != null) {
            instance.refreshNotificationsBadgeAsync();
        }
    }

    private void refreshNotificationsBadgeAsync() {

        Thread thread = new Thread(() -> {

            try {
                int count = notificationService.getUnreadCount(); // Keep UI usable if server is temporarily unreachable.
                Platform.runLater(() -> updateNotificationsBadge(count));
            } catch (IOException ex) {
                System.getLogger(MainController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }

        }, "notifications-badge-thread");

        thread.setDaemon(true);
        thread.start();
    }

    private void updateNotificationsBadge(int unreadCount) {

        if (notificationsBadgeLabel == null) {
            return;
        }

        boolean hasUnread = unreadCount > 0;
        notificationsBadgeLabel.setText(String.valueOf(unreadCount));
        notificationsBadgeLabel.setVisible(hasUnread);
        notificationsBadgeLabel.setManaged(hasUnread);
    }
    
  
}
