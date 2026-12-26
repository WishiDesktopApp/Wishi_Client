/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.Notification;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ListCell;

/**
 *
 * @author mohme
 */
public class NotificationListCell extends ListCell<Notification> {
    
    private static final String CELL_VIEW = "/com/mycompany/wishiclient/view/notification_cell.fxml";

    private final Parent view;
    private final NotificationCellController controller;

    NotificationListCell(Consumer<Notification> onClick) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(CELL_VIEW));
            view = loader.load();
            controller = loader.getController();
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not load notification_cell.fxml", ex);
        }

        // Lets long messages wrap instead of widening the list.
        setPrefWidth(0);
        setOnMouseClicked(event -> {
            if (getItem() != null) {
                onClick.accept(getItem());
            }
        });
    }

    @Override
    protected void updateItem(Notification notification, boolean empty) {
        super.updateItem(notification, empty);

        if (empty || notification == null) {
            setGraphic(null);
            return;
        }

        controller.setData(notification);
        setGraphic(view);
    }
    
}
