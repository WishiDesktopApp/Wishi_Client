package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.App;
import com.mycompany.wishiclient.model.User;
import java.io.IOException;
import java.time.LocalDate;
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
    private TextField passwordVisibleField;
    @FXML
    private Button togglePasswordButton;
    @FXML
    private Label errorLabel;
    @FXML
    private Button registerButton;

    @FXML
    private void initialize() {
        LoginController.refreshServerLabels(connectionStatusLabel, serverIpButton);
        LoginController.configureBirthDatePicker(birthDatePicker);
        LoginController.bindPasswordToggle(passwordField, passwordVisibleField);
    }

    @FXML
    private void handleTogglePassword(ActionEvent event) {
        LoginController.togglePasswordVisibility(passwordField, passwordVisibleField, togglePasswordButton);
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        LocalDate birthDate = birthDatePicker.getValue();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (name.isEmpty()) {
            LoginController.showError(errorLabel, "Please enter your name.");
            return;
        }
        if (password.length() < 8) {
            LoginController.showError(errorLabel, "Password must be at least 8 characters.");
            return;
        }

        User newUser = new User();
        newUser.setName(name);
        newUser.setBirthDate(birthDate);
        newUser.setPassword(password);

        LoginController.sendAuthRequest("REGISTER", newUser, registerButton, errorLabel, "Could not create account.");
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
