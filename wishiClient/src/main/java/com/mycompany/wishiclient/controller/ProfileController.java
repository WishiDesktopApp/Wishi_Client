package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.Session;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

        // TODO: send update profile request (name, birthDate) to server
        updateSummary(name, birthDate);
        showStatus("Profile changes updated locally (server sync not connected yet).", true);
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
