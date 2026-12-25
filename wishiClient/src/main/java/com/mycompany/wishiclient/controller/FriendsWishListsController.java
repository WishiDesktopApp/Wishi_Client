package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.model.WishCardData;
import com.mycompany.wishiclient.service.FriendService;
import com.mycompany.wishiclient.service.WishService;
import com.mycompany.wishiclient.utils.DialogUtils;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.util.StringConverter;

public class FriendsWishListsController implements Initializable {

    private static final String CARD_FXML = "/com/mycompany/wishiclient/view/friend_wish_card.fxml";

    @FXML
    private Label wishListTitleLabel;
    @FXML
    private Label wishListDescriptionLabel;
    @FXML
    private ComboBox<User> friendSelectorComboBox;
    @FXML
    private FlowPane friendWishItemsPane;

    private final FriendService friendService = new FriendService();
    private final WishService wishService = new WishService();
    private Integer loadingFriendId;
    private Integer displayedFriendId;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        friendSelectorComboBox.setConverter(new StringConverter<User>() {
            @Override
            public String toString(User friend) {
                return friend == null ? "" : friend.getName();
            }

            @Override
            public User fromString(String name) {
                return null;
            }
        });

        CompletableFuture.supplyAsync(() -> {
            try {
                return friendService.getFriends();
            } catch (IOException ex) {
                throw new CompletionException(ex);
            }
        }).whenComplete((friends, error) -> Platform.runLater(() -> {
            if (error != null) {
                showLoadError("Couldn't load friends", error);
                return;
            }

            friendSelectorComboBox.getItems().setAll(friends);
            if (friends.isEmpty()) {
                wishListTitleLabel.setText("Friend Wish Lists");
                wishListDescriptionLabel.setText("Add friends to see their wish lists.");
                return;
            }

            friendSelectorComboBox.getSelectionModel().selectFirst();
            loadSelectedFriendWishes();
        }));
    }

    @FXML
    private void handleFriendChanged(ActionEvent event) {
        loadSelectedFriendWishes();
    }

    private void loadSelectedFriendWishes() {
        User friend = friendSelectorComboBox.getValue();
        if (friend == null) {
            return;
        }

        int friendId = friend.getUserId();
        if (Integer.valueOf(friendId).equals(displayedFriendId)
                || Integer.valueOf(friendId).equals(loadingFriendId)) {
            return;
        }

        wishListTitleLabel.setText(friend.getName() + "'s Wish List");
        wishListDescriptionLabel.setText("Wishes shared by " + friend.getName() + ".");
        friendWishItemsPane.getChildren().clear();
        displayedFriendId = null;
        loadingFriendId = friendId;

        wishService.loadFriendWishesAsync(friendId).whenComplete((wishes, error) ->
                Platform.runLater(() -> {
                    if (Integer.valueOf(friendId).equals(loadingFriendId)) {
                        loadingFriendId = null;
                    }
                    User currentSelection = friendSelectorComboBox.getValue();
                    if (currentSelection == null || currentSelection.getUserId() != friendId) {
                        return;
                    }
                    if (error != null) {
                        showLoadError("Couldn't load wishes", error);
                        return;
                    }

                    showFriendWishes(wishes);
                    displayedFriendId = friendId;
                }));
    }

    private void showFriendWishes(List<WishCardData> wishes) {
        friendWishItemsPane.getChildren().clear();
        if (wishes.isEmpty()) {
            friendWishItemsPane.getChildren().add(new Label("This friend hasn't added any wishes yet."));
            return;
        }

        try {
            for (WishCardData wish : wishes) {
                FXMLLoader loader = new FXMLLoader(
                        FriendsWishListsController.class.getResource(CARD_FXML));
                Node card = loader.load();
                FriendWishCardController cardController = loader.getController();
                cardController.setData(wish);
                friendWishItemsPane.getChildren().add(card);
            }
        } catch (IOException ex) {
            friendWishItemsPane.getChildren().clear();
            DialogUtils.showError("Display Error", "Could not display this friend's wish items.");
        }
    }

    private void showLoadError(String title, Throwable error) {
        Throwable cause = error instanceof CompletionException && error.getCause() != null
                ? error.getCause() : error;
        String message = cause.getMessage();
        DialogUtils.showError(title, message == null || message.isBlank()
                ? "Please check your connection to the server and try again."
                : message);
    }

    @FXML
    private void handleContributeMoney(ActionEvent event) {
    }

    @FXML
    private void handleOpenSecretChat(ActionEvent event) {
    }

    @FXML
    private void handleConfirmPurchase(ActionEvent event) {
    }
}
