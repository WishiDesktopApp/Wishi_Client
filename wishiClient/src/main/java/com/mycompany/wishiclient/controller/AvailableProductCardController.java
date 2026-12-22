/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.Item;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

/**
 *
 * @author mohme
 */
public class AvailableProductCardController {

    @FXML
    private VBox productCardRoot;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private ImageView productImageView;
    @FXML
    private Label productNameLabel;
    @FXML
    private Label productDescriptionLabel;
    @FXML
    private Button addToWishListButton;
    @FXML
    private Button addedToWishListButton;

    @FXML
    private void handleAddToWishList(ActionEvent event) {
    }
    
    public void setData(Item item, String categoryName) {
        categoryLabel.setText(categoryName);
        priceLabel.setText(item.getPrice() + " EGP");
        productNameLabel.setText(item.getName());
        productDescriptionLabel.setText(item.getDescription());
        showImage(item.getImageUrl());
        showAsAdded(false);
    }
    
    private void showImage(String url) {
        if (url == null || url.isBlank()) {
            return;
        }
        try {
            productImageView.setImage(new Image(url, true));
        } catch (IllegalArgumentException ex) {
            // invalid image url: the card is shown without an image
        }
    }

    private void showAsAdded(boolean added) {
        addToWishListButton.setVisible(!added);
        addToWishListButton.setManaged(!added);
        addedToWishListButton.setVisible(added);
        addedToWishListButton.setManaged(added);
    }
}
