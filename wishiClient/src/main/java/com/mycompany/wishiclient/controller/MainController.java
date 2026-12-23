
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Session;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainController implements Initializable {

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

    @Override
    public void initialize(URL url, ResourceBundle rb) {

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
        if (currentUser != null && currentUser.getName() != null && !currentUser.getName().isBlank()) {
            String name = currentUser.getName().trim();
            userNameLabel.setText(name);
            userInitialsLabel.setText(ProfileController.buildInitials(name));
            userEmailLabel.setText(currentUser.getBirthDate() != null
                    ? currentUser.getBirthDate().toString()
                    : "Active member");
        }

        showPage("my_wish_list", navMyWishListButton);
    }

    // Load page inside contentPane
    public void showPage(String page, Button activeButton) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/mycompany/wishiclient/view/"
                                    + page + ".fxml"));

            Parent view = loader.load();

            contentPane.getChildren().setAll(view);

            setActiveButton(activeButton);

        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }

    // Update selected navigation button
    private void setActiveButton(Button activeButton) {

        for (Button button : navButtons) {
            button.getStyleClass().remove("active");
        }

        if (!activeButton.getStyleClass().contains("active")) {
            activeButton.getStyleClass().add("active");
        }
    }

    @FXML
    private void handleShowMyWishList() {
        showPage("my_wish_list", navMyWishListButton);
    }

    @FXML
    public void handleShowProductCatalog() {
        showPage("product_category", navProductCatalogButton);
    }

    @FXML
    private void handleShowFriends() {
        showPage("friends_and_requests", navFriendsButton);
    }

    public static void openProductCatalog() { // this for add product in my wish list screen
        if (instance != null) {
            instance.showPage("product_category", instance.navProductCatalogButton);
        }
    }

    @FXML
    private void handleShowFriendsWishLists() {
        showPage("friends_wish_lists", navFriendsWishListsButton);
    }

    @FXML
    private void handleShowChats() {
        showPage("chats", navChatsButton);
    }

    public void updateChatsBadge(int unreadCount) {
        if (chatsBadgeLabel == null) {
            return;
        }
        if (unreadCount > 0) {
            chatsBadgeLabel.setText(String.valueOf(unreadCount));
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

    @FXML
    private void handleShowNotifications() {
        showPage("notification" , navNotificationsButton);
    }

    @FXML
    private void handleShowMyProfile() {
        showPage("profile", navMyProfileButton);
    }

    @FXML
    private void handleSignOut() {
        Session.clear();
        ClientConnection.close();
        try {
            App.setRoot("login");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
