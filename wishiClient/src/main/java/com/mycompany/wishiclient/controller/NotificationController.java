/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.Notification;
import com.mycompany.wishiclient.service.NotificationService;
import com.mycompany.wishiclient.utils.DialogUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import static java.util.concurrent.CompletableFuture.runAsync;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

/**
 *
 * @author mohme
 */
public class NotificationController {

    @FXML
    private Button markAllReadButton;
    @FXML
    private ListView<Notification> notificationsListView;

    private final NotificationService notificationService = new NotificationService();

    @FXML
    private void initialize() {
        notificationsListView.setPlaceholder(new Label("No notifications yet."));
        notificationsListView.setCellFactory(list -> new NotificationListCell(this::markAsRead));
        updateMarkAllButton();
        loadNotifications();
    }

    @FXML
    private void handleMarkAllRead(ActionEvent event) {

        markAllReadButton.setDisable(true);
        runAsync(() -> {
            notificationService.markAllAsRead();
            Platform.runLater(() -> {
                notificationsListView.getItems().forEach(item -> item.setIsRead(true));
                refreshAfterRead();
            });
        });
    }

    public void onIncomingNotification(Notification notification) {
        if (!contains(notificationsListView.getItems(), notification)) {
            notificationsListView.getItems().add(0, notification);
            updateMarkAllButton();
        }
    }

    private void markAsRead(Notification notification) {
        if (notification.isIsRead()) {
            return;
        }
        runAsync(() -> {
            notificationService.markAsRead(notification.getNotificationId());
            Platform.runLater(() -> {
                notification.setIsRead(true);
                refreshAfterRead();
            });
        });
    }

    private void loadNotifications() {
        runAsync(() -> {
            List<Notification> loaded = notificationService.getNotifications();
            Platform.runLater(() -> showLoaded(loaded));
        });
    }

    private void showLoaded(List<Notification> loaded) {
        // Keep anything that was pushed while the list was still loading.
        List<Notification> merged = new ArrayList<>(notificationsListView.getItems());
        merged.removeIf(pushed -> contains(loaded, pushed));
        merged.addAll(loaded);

        notificationsListView.getItems().setAll(merged);
        updateMarkAllButton();
    }

    private boolean contains(List<Notification> notifications, Notification target) {
        return notifications.stream()
                .anyMatch(item -> item.getNotificationId() == target.getNotificationId());
    }

    private void refreshAfterRead() {
        notificationsListView.refresh();
        updateMarkAllButton();
        MainController.refreshNotificationsBadge();
    }

    private void updateMarkAllButton() {
        markAllReadButton.setDisable(
                notificationsListView.getItems().stream().allMatch(Notification::isIsRead));
    }

    private void runAsync(ServerTask task) {
        Thread thread = new Thread(() -> {
            try {
                task.run();
            } catch (IOException ex) {
                updateMarkAllButton();
                Platform.runLater(() -> DialogUtils.showError(ex.getMessage()));
            }
        }, "notifications-thread");
        thread.setDaemon(true);
        thread.start();
    }

    @FunctionalInterface
    private interface ServerTask {

        void run() throws IOException;
    }

}
