package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.WishCardData;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.SVGPath;

public class FriendWishCardController {

    @FXML
    private ImageView wishImageView;
    @FXML
    private Label imagePlaceholderLabel;
    @FXML
    private Label itemNameLabel;
    @FXML
    private Label itemPriceLabel;
    @FXML
    private Label wishStatusLabel;
    @FXML
    private Button primaryActionButton;
    @FXML
    private Button secretChatButton;

    public void setData(WishCardData wish) {
        itemNameLabel.setText(wish.getItemName() == null ? "" : wish.getItemName());
        itemPriceLabel.setText(formatPrice(wish.getPrice()));

        boolean fullyFunded = isFullyFunded(wish.getStatus());
        String status = wish.getStatus();
        wishStatusLabel.setText(fullyFunded
                ? "Fully Funded" : status == null || status.isBlank() ? "Available" : status.replace('_', ' '));
        if (fullyFunded) {
            wishStatusLabel.getStyleClass().remove("badge-teal");
            wishStatusLabel.getStyleClass().add("badge-yellow");
        }

        primaryActionButton.setText(fullyFunded
                ? "Confirm Purchase & Upload Video"
                : "Contribute Money");
        primaryActionButton.setGraphic(createIcon(
                "M3 9H21V22H3Z M2 6H22V9H2Z M12 6V22 "
                + "M12 6H8.5A2.5 2.5 0 1 1 11 3.5C11 6 12 6 12 6 "
                + "M12 6H15.5A2.5 2.5 0 1 0 13 3.5C13 6 12 6 12 6",
                fullyFunded ? "#1E293B" : "#FFFFFF"));
        if (fullyFunded) {
            primaryActionButton.getStyleClass().remove("btn-teal-solid");
            primaryActionButton.getStyleClass().add("btn-yellow");
        }
        secretChatButton.setGraphic(createIcon(
                "M5 10H19V22H5Z M8 10V7A4 4 0 0 1 16 7V10 M12 14V18",
                "#B83272"));
        showImage(wish.getImageData());
    }

    private SVGPath createIcon(String path, String color) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.setStyle("-fx-fill: transparent; -fx-stroke: " + color
                + "; -fx-stroke-width: 1.8; -fx-stroke-line-cap: round; -fx-stroke-line-join: round;");
        icon.setScaleX(0.62);
        icon.setScaleY(0.62);
        return icon;
    }

    private String formatPrice(BigDecimal price) {
        return price == null ? "Price unavailable" : price.stripTrailingZeros().toPlainString() + " EGP";
    }

    private boolean isFullyFunded(String status) {
        if (status == null) {
            return false;
        }
        String normalized = status.trim().replace('-', '_').replace(' ', '_').toUpperCase(Locale.ROOT);
        return normalized.equals("FUNDED") || normalized.equals("FULLY_FUNDED");
    }

    private void showImage(byte[] imageData) {
        if (imageData == null || imageData.length == 0) {
            setShown(wishImageView, false);
            setShown(imagePlaceholderLabel, true);
            return;
        }

        try {
            wishImageView.setImage(new Image(new ByteArrayInputStream(imageData)));
            setShown(wishImageView, true);
            setShown(imagePlaceholderLabel, false);
        } catch (IllegalArgumentException ex) {
            setShown(wishImageView, false);
            setShown(imagePlaceholderLabel, true);
        }
    }

    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    @FXML
    private void handlePrimaryAction() {
    }

    @FXML
    private void handleOpenSecretChat() {
    }
}
