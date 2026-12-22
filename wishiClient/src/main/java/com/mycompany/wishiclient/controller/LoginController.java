package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import com.mycompany.wishiclient.network.ServerConfig;
import com.mycompany.wishiclient.network.Session;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import java.time.LocalDate;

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
    private TextField passwordVisibleField;
    @FXML
    private Button togglePasswordButton;
    @FXML
    private Label errorLabel;
    @FXML
    private Button loginButton;

    @FXML
    private void initialize() {
        refreshServerLabels(connectionStatusLabel, serverIpButton);
        bindPasswordToggle(passwordField, passwordVisibleField);
    }

    @FXML
    private void handleTogglePassword(ActionEvent event) {
        togglePasswordVisibility(passwordField, passwordVisibleField, togglePasswordButton);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (name.isEmpty() || password.isEmpty()) {
            showError(errorLabel, "Please enter both username and password.");
            return;
        }

        User loginUser = new User();
        loginUser.setName(name);
        loginUser.setPassword(password);

        sendAuthRequest("LOGIN", loginUser, loginButton, errorLabel, "Invalid username or password.");
    }

    static void sendAuthRequest(String action, User payload, Button submitButton, Label errorLabel, String defaultError) {
        hideError(errorLabel);
        submitButton.setDisable(true);

        Thread requestThread = new Thread(() -> {
            try {
                Response response = ClientConnection.sendRequest(action, payload);
                Platform.runLater(() -> {
                    submitButton.setDisable(false);
                    if (response != null && response.isSuccess()) {
                        User authenticatedUser = ClientConnection.fromJson(response.getData(), User.class);
                        if (authenticatedUser == null) {
                            showError(errorLabel, "Server returned an empty user profile.");
                            return;
                        }
                        Session.setCurrentUser(authenticatedUser);
                        try {
                            App.setRoot("main_layout");
                        } catch (IOException ex) {
                            showError(errorLabel, "Could not open main screen: " + ex.getMessage());
                        }
                    } else {
                        String msg = response != null && response.getMessage() != null
                                ? response.getMessage()
                                : defaultError;
                        showError(errorLabel, msg);
                    }
                });
            } catch (IOException ex) {
                Platform.runLater(() -> {
                    submitButton.setDisable(false);
                    showError(errorLabel, "Cannot reach server at " + ServerConfig.getEndpoint() + ".");
                });
            }
        }, action.toLowerCase() + "-request-thread");
        requestThread.setDaemon(true);
        requestThread.start();
    }

    static void showError(Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    static void hideError(Label errorLabel) {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    static void bindPasswordToggle(PasswordField passwordField, TextField visibleField) {
        visibleField.textProperty().bindBidirectional(passwordField.textProperty());
    }

    static void togglePasswordVisibility(PasswordField passwordField, TextField visibleField, Button toggleButton) {
        boolean show = !visibleField.isVisible();
        visibleField.setVisible(show);
        visibleField.setManaged(show);
        passwordField.setVisible(!show);
        passwordField.setManaged(!show);

        TextField activeField = show ? visibleField : passwordField;
        if (show) {
            toggleButton.getStyleClass().add("password-eye-button-active");
        } else {
            toggleButton.getStyleClass().remove("password-eye-button-active");
        }
        activeField.requestFocus();
        activeField.positionCaret(activeField.getText() != null ? activeField.getText().length() : 0);
    }

    static void configureBirthDatePicker(DatePicker picker) {
        picker.setEditable(false);
        picker.getEditor().setOnMouseClicked(e -> picker.show());
        picker.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isAfter(LocalDate.now())) {
                    setDisable(true);
                }
            }
        });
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
