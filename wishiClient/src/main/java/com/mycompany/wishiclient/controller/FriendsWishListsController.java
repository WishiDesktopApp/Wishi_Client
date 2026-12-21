/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
/**
 * FXML Controller class
 *
 * @author Abo Alkhair
 */
public class FriendsWishListsController implements Initializable {


    @FXML
    private Label wishListTitleLabel;
    @FXML
    private Label wishListDescriptionLabel;
    @FXML
    private ComboBox<String> friendSelectorComboBox;
    @FXML
    private FlowPane friendWishItemsPane;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        friendSelectorComboBox.getItems().setAll("Omar Tarek", "Salma Hassan");
        friendSelectorComboBox.getSelectionModel().selectFirst();
    }    
    
    @FXML
    private void handleFriendChanged(ActionEvent event) {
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
