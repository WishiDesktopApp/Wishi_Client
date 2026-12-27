
package com.mycompany.wishiclient.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;

public class DialogUtils {

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(message);

        alert.getDialogPane().setGraphic(
                createIcon("×", "#D9534F", "#FCEBEA"));

        applyDialogStyle(alert);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(message);

        alert.getDialogPane().setGraphic(
                createIcon("✓", "#00A1A9", "#E5F6F6"));

        applyDialogStyle(alert);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle(title);
        alert.setHeaderText(message);

        alert.getDialogPane().setGraphic(
                createIcon("?", "#00A1A9", "#E5F6F6"));

        applyDialogStyle(alert);

        return alert.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .isPresent();
    }

    public static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Notifications Error");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.getDialogPane().setGraphic(
                createIcon("×", "#D9534F", "#FCEBEA"));

        applyDialogStyle(alert);
        alert.showAndWait();
    }

    // Reusable custom dialog icon
    private static Label createIcon(
            String symbol,
            String textColor,
            String backgroundColor) {

        Label icon = new Label(symbol);

        icon.setStyle(
                "-fx-background-color: " + backgroundColor + ";" +
                        "-fx-text-fill: " + textColor + ";" +
                        "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 50%;" +
                        "-fx-min-width: 46px;" +
                        "-fx-min-height: 46px;" +
                        "-fx-max-width: 46px;" +
                        "-fx-max-height: 46px;" +
                        "-fx-alignment: center;");

        return icon;
    }

    public static void applyDialogStyle(Dialog<?> dialog) {
        var css = DialogUtils.class.getResource(
                "/com/mycompany/wishiclient/css/dialogs.css");

        if (css == null) {
            System.out.println("ERROR: dialogs.css not found!");
            return;
        }

        dialog.getDialogPane()
                .getStylesheets()
                .add(css.toExternalForm());
    }
}
