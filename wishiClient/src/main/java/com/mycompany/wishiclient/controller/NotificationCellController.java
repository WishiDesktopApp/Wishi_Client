/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

/**
 *
 * @author mohme
 */
public class NotificationCellController {

    @FXML
    private HBox notificationRoot;
    @FXML
    private ImageView notificationIconView;
    @FXML
    private Label notificationTitleLabel;
    @FXML
    private Label notificationTypeLabel;
    @FXML
    private Label unreadIndicatorLabel;
    @FXML
    private Label notificationMessageLabel;
    @FXML
    private Label notificationTimeLabel;
    @FXML
    private StackPane notificationActionPane;
    @FXML
    private Button openGiftVideoButton;
    @FXML
    private Button goToConfirmPurchaseButton;
    @FXML
    private HBox friendRequestActionsBox;
    @FXML
    private Button confirmFriendRequestButton;
    @FXML
    private Button refuseFriendRequestButton;

    @FXML
    private void handleOpenGiftVideo(ActionEvent event) {
    }

    @FXML
    private void handleGoToConfirmPurchase(ActionEvent event) {
    }

    @FXML
    private void handleConfirmFriendRequest(ActionEvent event) {
    }

    @FXML
    private void handleRefuseFriendRequest(ActionEvent event) {
    }
    
}
