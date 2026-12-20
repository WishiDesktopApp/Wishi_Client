
package com.mycompany.wishiclient.controller;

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

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        navButtons = List.of(
                navMyWishListButton,
                navProductCatalogButton,
                navFriendsButton,
                navFriendsWishListsButton,
                navChatsButton,
                navNotificationsButton,
                navMyProfileButton);

        showPage("my_wish_list", navMyWishListButton);
    }

    // Load page inside contentPane
    private void showPage(String page, Button activeButton) {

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
    private void handleShowProductCatalog() {
    }

    @FXML
    private void handleShowFriends() {
        showPage("friends_and_requests", navFriendsButton);
    }

    @FXML
    private void handleShowFriendsWishLists() {
    }

    @FXML
    private void handleShowChats() {
    }

    @FXML
    private void handleShowNotifications() {
    }

    @FXML
    private void handleShowMyProfile() {
    }

    @FXML
    private void handleSignOut() {
        // Implement sign out navigation here
    }
}
