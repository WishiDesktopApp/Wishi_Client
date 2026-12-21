package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.network.ServerConfig;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class LoginController {

    @FXML
    private Label connectionStatusLabel;
    @FXML
    private Button settingsButton;
    @FXML
    private Button serverIpButton;
    @FXML
    private TextField nameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button loginButton;

    @FXML
    private void initialize() {
        refreshServerLabels(connectionStatusLabel, serverIpButton);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        // TODO: send login request (name, password) to server
    }

    @FXML
    private void handleGoToRegister(ActionEvent event) {
        try {
            App.setRoot("register");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleServerSettings(ActionEvent event) {
        openServerSettings(connectionStatusLabel, serverIpButton);
    }

    static void refreshServerLabels(Label statusLabel, Button ipButton) {
        statusLabel.setText("Server: " + ServerConfig.getEndpoint());
        ipButton.setText("⚙  Server IP: " + ServerConfig.getServerIp());
    }

    static void openServerSettings(Label statusLabel, Button ipButton) {
        TextField ipField = new TextField(ServerConfig.getServerIp());
        ipField.setPromptText("e.g., 127.0.0.1 or 192.168.1.10");

        TextField portField = new TextField(String.valueOf(ServerConfig.getServerPort()));
        portField.setPromptText("e.g., 5005");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        grid.add(new Label("Server IP:"), 0, 0);
        grid.add(ipField, 1, 0);
        grid.add(new Label("Port:"), 0, 1);
        grid.add(portField, 1, 1);

        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Server Settings");
        alert.setHeaderText("Configure Server Connection");
        alert.getDialogPane().setContent(grid);

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(saveButtonType, ButtonType.CANCEL);

        Button saveButton = (Button) alert.getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(ActionEvent.ACTION, saveEvent -> {
            try {
                String ip = ipField.getText();
                int port = Integer.parseInt(portField.getText().trim());
                ServerConfig.setServer(ip, port);
                refreshServerLabels(statusLabel, ipButton);
            } catch (IllegalArgumentException ex) {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Invalid Server Settings");
                error.setHeaderText("Please enter a valid IP and port (1–65535).");
                error.setContentText(ex.getMessage());
                error.showAndWait();
                saveEvent.consume();
            }
        });

        alert.showAndWait();
    }
}
