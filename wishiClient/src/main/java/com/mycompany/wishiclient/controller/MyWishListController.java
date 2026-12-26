package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.model.WishCardData;
import com.mycompany.wishiclient.network.Session;
import com.mycompany.wishiclient.service.WishService;
import com.mycompany.wishiclient.utils.DialogUtils;
import java.io.IOException;
import java.util.List;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

public class MyWishListController {

    private static final String CARD_FXML = "/com/mycompany/wishiclient/view/item_card.fxml";

    @FXML
    private Label wishListTitleLabel;
    @FXML
    private Label wishListDescriptionLabel;

    @FXML
    private Button addFromCatalogButton;
    @FXML
    private Label wishCountLabel;
    @FXML
    private FlowPane wishItemsFlowPane;

    private final WishService wishService = new WishService();

    @FXML
    private void initialize() {
        setupHeader();
        loadWishes();
    }

    public void showWishes(List<WishCardData> wishes) {
        wishItemsFlowPane.getChildren().clear();
        try {
            for (WishCardData wish : wishes) {
                wishItemsFlowPane.getChildren().add(createCard(wish));
            }
        } catch (Exception ex) {
            ex.printStackTrace();

            DialogUtils.showError(
                    "Card Loading Error",
                    ex.getClass().getSimpleName() + "\n" + ex.getMessage());
        }
        wishCountLabel.setText(wishes.size() + (wishes.size() == 1 ? " item" : " items"));
    }

    // Loads wish-item-card.fxml and fills it with the wish's data
    private Node createCard(WishCardData wish) throws IOException {
        FXMLLoader loader = new FXMLLoader(MyWishListController.class.getResource(CARD_FXML));
        Node card = loader.load();
        ItemCardController cardController = loader.getController();
        cardController.setData(wish, this::confirmAndRemove);
        return card;
    }

    @FXML
    private void handleAddFromCatalog(ActionEvent event) {
        MainController.openProductCatalog();

    }

    private void loadWishes() {
        wishService.loadMyWishesAsync()
                .whenComplete((wishes, error) -> Platform.runLater(() -> {
                    if (error != null) {
                        error.printStackTrace();
                        DialogUtils.showError("Couldn't load wishes",
                                "Please check your connection to the server and try again.");
                    } else {
                        showWishes(wishes);
                    }
                }));

    }

    private void confirmAndRemove(WishCardData wish) {
        boolean confirmed = DialogUtils.showConfirmation("Remove item",
                "Remove \"" + wish.getItemName() + "\" from your wish list?");
        if (confirmed) {
            removeWish(wish);
        }
    }

    private void removeWish(WishCardData wish) {
        wishService.removeWishAsync(wish.getWishId())
                .whenComplete((message, error) -> Platform.runLater(() -> {
                    loadWishes(); // shows the latest state, also when the server refused
                    if (error != null) {
                        error.printStackTrace();
                        DialogUtils.showError("Couldn't remove item", error.getCause().getMessage());
                    } else {
                        DialogUtils.showInfo("Wish list", message);
                    }
                }));
    }

    private void setupHeader() {
        User currentUser = Session.getCurrentUser();
        if (currentUser != null && currentUser.getName() != null && !currentUser.getName().isBlank()) {
            wishListTitleLabel.setText(currentUser.getName().trim() + " Birthday Wishes ✨");
        } else {
            wishListTitleLabel.setText("My Birthday Wishes ✨");
        }
    }

}
