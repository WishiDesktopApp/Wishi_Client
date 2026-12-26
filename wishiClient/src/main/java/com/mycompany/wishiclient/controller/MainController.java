
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.model.ChatMessageData;
import com.mycompany.wishiclient.model.ChatRoomSummary;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import com.mycompany.wishiclient.network.Session;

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
import javafx.scene.control.Button;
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

        User currentUser = Session.getCurrentUser();

        if (currentUser != null
                && currentUser.getName() != null
                && !currentUser.getName().isBlank()) {

            String name = currentUser.getName().trim();

            userNameLabel.setText(name);

            userInitialsLabel.setText(
                    ProfileController.buildInitials(name));

            userEmailLabel.setText(
                    currentUser.getBirthDate() != null
                            ? currentUser.getBirthDate().toString()
                            : "Active member");
        }

        showPage("my_wish_list", navMyWishListButton);

        ClientConnection.setChatMessageListener(
                message -> Platform.runLater(
                        () -> handleIncomingChatPush(message)));

        refreshUnreadChatsCountAsync();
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

        ClientConnection.setChatMessageListener(null);

        activeChatsController = null;

        Session.clear();

        ClientConnection.close();

        try {

            App.setRoot("login");

        } catch (IOException ex) {

            ex.printStackTrace();
        }
    }
}
