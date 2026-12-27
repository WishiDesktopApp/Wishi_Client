/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.Notification;
import com.mycompany.wishiclient.utils.DialogUtils;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Pattern;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 *
 * @author mohme
 */
public class NotificationCellController {

    private static final DateTimeFormatter TIME_FORMAT
            = DateTimeFormatter.ofPattern("MMM d, yyyy • HH:mm", Locale.ENGLISH);

    private static final String BOLD_MARKER = "**";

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
    private Label notificationTimeLabel;
    @FXML
    private StackPane notificationActionPane;
    @FXML
    private Button openGiftVideoButton;

    @FXML
    private TextFlow notificationMessageFlow;

    private void initialize() {

        notificationIconView.setVisible(false);
        notificationIconView.setManaged(false);
    }

    public void setData(Notification notification) {
        showType(notification.getType());
        showGiftVideoButton(isGiftCompleted(notification.getType()));
        showMessage(notification.getMessage());
        notificationTimeLabel.setText(notification.getCreatedAt() != null
                ? notification.getCreatedAt().format(TIME_FORMAT)
                : "");

        boolean unread = !notification.isIsRead();
        unreadIndicatorLabel.setVisible(unread);
        unreadIndicatorLabel.setManaged(unread);
    }

    @FXML
    private void handleOpenGiftVideo(ActionEvent event) {

        try {
            GiftVideoController.show(notificationRoot.getScene().getWindow());
        } catch (IOException ex) {
            DialogUtils.showError("Gift Video", "Could not open the gift video: " + ex.getMessage());
        }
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

    private void showMessage(String message) {
        String[] parts = (message != null ? message : "").split(Pattern.quote(BOLD_MARKER), -1);

        notificationMessageFlow.getChildren().clear();
        for (int i = 0; i < parts.length; i++) {
            Text text = new Text(parts[i]);
            // Every second part was between two markers
            text.getStyleClass().add(i % 2 == 1 ? "notification-owner" : "notification-message");
            notificationMessageFlow.getChildren().add(text);
        }
    }

    private boolean isGiftCompleted(String type) {
        return "WISH_COMPLETED".equals(type);
    }

    private void showGiftVideoButton(boolean shown) {
        openGiftVideoButton.setVisible(shown);
        openGiftVideoButton.setManaged(shown);
    }
}
