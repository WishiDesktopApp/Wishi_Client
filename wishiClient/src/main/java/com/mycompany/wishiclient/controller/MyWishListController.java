package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.model.WishCardData;
import java.io.IOException;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

public class MyWishListController {
    
    private static final String CARD_FXML = "/com/mycompany/wishiclient/view/wish-item-card.fxml";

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
    private Label userInitialsLabel;
    @FXML
    private Label userNameLabel;
    @FXML
    private Label userEmailLabel;
    @FXML
    private Button signOutButton;
    @FXML
    private Label wishListTitleLabel;
    @FXML
    private Label wishListDescriptionLabel;
    @FXML
    private Button editListButton;
    @FXML
    private Button addFromCatalogButton;
    @FXML
    private Label wishCountLabel;
    @FXML
    private FlowPane wishItemsFlowPane;
    
    

    private void switchToSecondary() throws IOException {
        App.setRoot("");
    }
    
    @FXML
    private void initialize() {
        // TODO
    }
    
    public void showWishes(List<WishCardData> wishes) {
        wishItemsFlowPane.getChildren().clear();
        try {
            for (WishCardData wish : wishes) {
                wishItemsFlowPane.getChildren().add(createCard(wish));
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            // TODO: show an error message to the user
        }
        wishCountLabel.setText(wishes.size() + (wishes.size() == 1 ? " item" : " items"));
    }

    // Loads wish-item-card.fxml and fills it with the wish's data
    private Node createCard(WishCardData wish) throws IOException {
        FXMLLoader loader = new FXMLLoader(MyWishListController.class.getResource(CARD_FXML));
        Node card = loader.load();
        ItemCardController cardController = loader.getController();
        cardController.setData(wish);
        return card;
    }

    @FXML
    private void handleShowMyWishList(ActionEvent event) {
    }

    @FXML
    private void handleShowProductCatalog(ActionEvent event) {
    }

    @FXML
    private void handleShowFriends(ActionEvent event) {
    }

    @FXML
    private void handleShowFriendsWishLists(ActionEvent event) {
    }

    @FXML
    private void handleShowChats(ActionEvent event) {
    }

    @FXML
    private void handleShowNotifications(ActionEvent event) {
    }

    @FXML
    private void handleShowMyProfile(ActionEvent event) {
    }

    @FXML
    private void handleSignOut(ActionEvent event) {
    }
}
