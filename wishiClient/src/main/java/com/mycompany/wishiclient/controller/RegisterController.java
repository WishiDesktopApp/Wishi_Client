package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML
    private Label connectionStatusLabel;
    @FXML
    private Button settingsButton;
    @FXML
    private Button serverIpButton;
    @FXML
    private TextField nameField;
    @FXML
    private DatePicker birthDatePicker;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button registerButton;

    @FXML
    private void initialize() {
        LoginController.refreshServerLabels(connectionStatusLabel, serverIpButton);
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        // TODO: send register request (name, birthDate, password) to server
    }

    @FXML
    private void handleGoToLogin(ActionEvent event) {
        try {
            App.setRoot("login");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleServerSettings(ActionEvent event) {
        LoginController.openServerSettings(connectionStatusLabel, serverIpButton);
    }
}
