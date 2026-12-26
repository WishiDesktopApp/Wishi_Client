/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.Item;
import java.io.ByteArrayInputStream;
import java.util.function.Consumer;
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
    
    private Consumer<Item> onAddToWishList;
     private Item item;

    @FXML
    private void handleAddToWishList(ActionEvent event) {
         addToWishListButton.setDisable(true); 
        onAddToWishList.accept(item);
    }
    
    public void setData(Item item, String categoryName , Consumer<Item> onAddToWishList) {
        this.item = item;
        this.onAddToWishList = onAddToWishList;
        categoryLabel.setText(categoryName);
        priceLabel.setText(item.getPrice() + " EGP");
        productNameLabel.setText(item.getName());
        productDescriptionLabel.setText(item.getDescription());
        showImage(item.getImageData());
        showAsAdded(false);
        setAddEnabled(true);
    }
    
    private void showImage(byte[] imageData) {
        productImageView.setImage(null);
        if (imageData == null || imageData.length == 0) {
            return;
        }
        try {
            productImageView.setImage(new Image(new ByteArrayInputStream(imageData)));
        } catch (IllegalArgumentException ex) {
            // invalid image data: the card is shown without an image
        }
    }

    private void showAsAdded(boolean added) {
        addToWishListButton.setVisible(!added);
        addToWishListButton.setManaged(!added);
        addedToWishListButton.setVisible(added);
        addedToWishListButton.setManaged(added);
    }
     public void setAddEnabled(boolean enabled) {
        addToWishListButton.setDisable(!enabled);
    }
}
