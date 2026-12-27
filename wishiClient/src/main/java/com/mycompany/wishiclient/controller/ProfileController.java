package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import com.mycompany.wishiclient.network.Session;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ProfileController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    private Label avatarInitialsLabel;
    @FXML
    private Label displayNameLabel;
    @FXML
    private Label birthDateLabel;
    @FXML
    private TextField nameField;
    @FXML
    private DatePicker birthDatePicker;
    @FXML
    private Label statusLabel;
    @FXML
    private Button saveProfileButton;

    @FXML
    private void initialize() {
        LoginController.configureBirthDatePicker(birthDatePicker);
        User currentUser = Session.getCurrentUser();
        if (currentUser != null) {
            setUserData(currentUser.getName(), currentUser.getBirthDate());
        } else {
            updateSummary("User Name", null);
            nameField.setText("");
        }
    }

    public void setUserData(String name, LocalDate birthDate) {
        nameField.setText(name != null ? name : "");
        birthDatePicker.setValue(birthDate);
        updateSummary(name, birthDate);
    }

    @FXML
    private void handleSaveProfile(ActionEvent event) {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        LocalDate birthDate = birthDatePicker.getValue();

        if (name.isEmpty()) {
            showStatus("Display name cannot be empty.", false);
            return;
        }
        if (name.length() > 100) {
            showStatus("Display name must be at most 100 characters.", false);
            return;
        }
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            showStatus("Birth date cannot be in the future.", false);
            return;
        }
        if (!Session.isLoggedIn()) {
            showStatus("Please log in again before updating your profile.", false);
            return;
        }

        User payload = new User();
        payload.setName(name);
        payload.setBirthDate(birthDate);

        saveProfileButton.setDisable(true);
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);

        Thread thread = new Thread(() -> {
            try {
                Response response = ClientConnection.sendRequest(Actions.UPDATE_PROFILE, payload);
                Platform.runLater(() -> {
                    saveProfileButton.setDisable(false);
                    if (response != null && response.isSuccess()) {
                        User updatedUser = ClientConnection.fromJson(response.getData(), User.class);
                        if (updatedUser != null) {
                            Session.setCurrentUser(updatedUser);
                            setUserData(updatedUser.getName(), updatedUser.getBirthDate());
                            MainController.refreshCurrentUserSummary();
                        } else {
                            updateSummary(name, birthDate);
                        }
                        String msg = response.getMessage() != null && !response.getMessage().isBlank()
                                ? response.getMessage()
                                : "Profile updated successfully.";
                        showStatus(msg, true);
                    } else {
                        String msg = response != null && response.getMessage() != null && !response.getMessage().isBlank()
                                ? response.getMessage()
                                : "Could not update profile.";
                        showStatus(msg, false);
                    }
                });
            } catch (IOException ex) {
                Platform.runLater(() -> {
                    saveProfileButton.setDisable(false);
                    showStatus("Could not reach server: " + ex.getMessage(), false);
                });
            }
        }, "update-profile-thread");
        thread.setDaemon(true);
        thread.start();
    }

    private void updateSummary(String name, LocalDate birthDate) {
        String safeName = (name == null || name.isBlank()) ? "User Name" : name.trim();
        displayNameLabel.setText(safeName);
        avatarInitialsLabel.setText(buildInitials(safeName));
        birthDateLabel.setText(birthDate != null
                ? "Birth date: " + birthDate.format(DATE_FORMAT)
                : "Birth date not set");
    }

    static String buildInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private void showStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("profile-status-success", "profile-status-error");
        statusLabel.getStyleClass().add(success ? "profile-status-success" : "profile-status-error");
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }
}
