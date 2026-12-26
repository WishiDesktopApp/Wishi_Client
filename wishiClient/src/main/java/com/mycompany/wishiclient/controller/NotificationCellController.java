/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.Notification;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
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
    
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy • HH:mm", Locale.ENGLISH);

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
    private void initialize() {
        
        notificationIconView.setVisible(false);
        notificationIconView.setManaged(false);
    }
    
    public void setData(Notification notification) {
        showType(notification.getType());
        notificationMessageLabel.setText(notification.getMessage());
        notificationTimeLabel.setText(notification.getCreatedAt() != null
                ? notification.getCreatedAt().format(TIME_FORMAT)
                : "");

        boolean unread = !notification.isIsRead();
        unreadIndicatorLabel.setVisible(unread);
        unreadIndicatorLabel.setManaged(unread);
    }

    @FXML
    private void handleOpenGiftVideo(ActionEvent event) {
    }

    @FXML
    private void handleGoToConfirmPurchase(ActionEvent event) {
    }

    
    
    
    private void showType(String type) {
        switch (type != null ? type : "") {
            case "WISH_COMPLETED":
                setHeading("Your wish is complete", "Wish complete");
                break;
            case "FRIEND_CONTRIBUTION":
                setHeading("New contribution", "Friend activity");
                break;
            case "CONTRIBUTION_COMPLETED":
                setHeading("A gift you joined is complete", "Gift ready");
                break;
            default:
                setHeading("Notification", "Info");
        }
    }
    
    private void setHeading(String title, String badge) {
        notificationTitleLabel.setText(title);
        notificationTypeLabel.setText(badge);
    }
    
}
