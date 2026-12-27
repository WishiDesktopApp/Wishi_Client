package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.model.GiftState;
import com.mycompany.wishiclient.model.WishCardData;
import com.mycompany.wishiclient.utils.DialogUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ItemCardController {

    @FXML
    private VBox wishCardRoot;
    @FXML
    private ImageView wishImageView;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label giftRevealedLabel;
    @FXML
    private Label itemNameLabel;
    @FXML
    private Label itemPriceLabel;
    @FXML
    private Label wishStatusLabel;
    @FXML
    private Label itemDescriptionLabel;
    @FXML
    private HBox openWishFooterBox;
    @FXML
    private Button removeItemButton;
    @FXML
    private HBox revealedWishFooterBox;
    @FXML
    private Label giftedByLabel;
    @FXML
    private Button watchRevealButton;
    @FXML
    private Label giftStatusLabel;

    private static final String PREPARING_STYLE = "gift-badge-preparing";
    private static final String READY_STYLE = "gift-badge-ready";

    private WishCardData wish;
    private Consumer<WishCardData> onRemove;

    public void setData(WishCardData wish, Consumer<WishCardData> onRemove) {
        this.wish = wish;
        this.onRemove = onRemove;
        categoryLabel.setText(wish.getCategoryName());
        itemNameLabel.setText(wish.getItemName());
        itemPriceLabel.setText(wish.getPrice() + " EGP");
        wishStatusLabel.setText(wish.getStatus());
        itemDescriptionLabel.setText(wish.getDescription());
        showImage(wish.getImageData());
        showGiftState(wish.giftState());

    }

    public void setReadOnly(boolean readOnly) {
        if (readOnly) {
            setShown(openWishFooterBox, false);
            setShown(revealedWishFooterBox, false);
        }
    }

    private void showImage(byte[] imageData) {
        wishImageView.setImage(null);
        if (imageData != null && imageData.length > 0) {
            try {
                wishImageView.setImage(new Image(new ByteArrayInputStream(imageData)));
            } catch (IllegalArgumentException ex) {
                // invalid image data: the card is shown without an image
            }
        }
    }

    // visible + managed together, so a hidden node takes no space
    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    @FXML
    private void handleRemoveItem() {
        onRemove.accept(wish);
    }

    @FXML
    private void handleWatchReveal() {
        try {
            GiftVideoController.show(wishCardRoot.getScene().getWindow());
        } catch (IOException ex) {
            DialogUtils.showError("Gift Video", "Could not open the gift video: " + ex.getMessage());
        }
    }

    private void showGiftState(GiftState state) {
        boolean ready = state == GiftState.READY;

        setShown(giftStatusLabel, state != GiftState.NOT_STARTED);
        giftStatusLabel.setText(ready ? "Your gift is ready now" : "Your gift is being prepared");
        giftStatusLabel.getStyleClass().removeAll(PREPARING_STYLE, READY_STYLE);
        giftStatusLabel.getStyleClass().add(ready ? READY_STYLE : PREPARING_STYLE);

        setShown(openWishFooterBox, !ready);
        setShown(revealedWishFooterBox, ready);
        removeItemButton.setDisable(state != GiftState.NOT_STARTED);
        if (ready) {
            giftedByLabel.setText(wish.getGiftedBy());
        }
    }
}
