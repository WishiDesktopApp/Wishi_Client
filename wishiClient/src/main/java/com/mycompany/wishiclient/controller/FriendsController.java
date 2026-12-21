/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
/**
 * FXML Controller class
 *
 * @author Abo Alkhair
 */
public class FriendsController implements Initializable {


    @FXML
    private Button acceptedTabButton;
    @FXML
    private Button incomingTabButton;
    @FXML
    private Button findUsersTabButton;
    @FXML
    private FlowPane acceptedFriendsPane;
    @FXML
    private VBox incomingRequestsPane;
    @FXML
    private VBox findUsersPane;
    @FXML
    private TextField searchUsersField;
    @FXML
    private VBox discoverUsersListBox;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showAcceptedTab();
    }    
    
    @FXML
    private void handleShowAcceptedTab(ActionEvent event) {
        showAcceptedTab();
    }

    @FXML
    private void handleShowIncomingTab(ActionEvent event) {
        showIncomingTab();
    }

    @FXML
    private void handleShowFindUsersTab(ActionEvent event) {
        showFindUsersTab();
    }

    private void showAcceptedTab() {
        setTabVisible(acceptedFriendsPane, true);
        setTabVisible(incomingRequestsPane, false);
        setTabVisible(findUsersPane, false);
        setActiveTab(acceptedTabButton);
    }

    private void showIncomingTab() {
        setTabVisible(acceptedFriendsPane, false);
        setTabVisible(incomingRequestsPane, true);
        setTabVisible(findUsersPane, false);
        setActiveTab(incomingTabButton);
    }

    private void showFindUsersTab() {
        setTabVisible(acceptedFriendsPane, false);
        setTabVisible(incomingRequestsPane, false);
        setTabVisible(findUsersPane, true);
        setActiveTab(findUsersTabButton);
    }

    private void setTabVisible(Node pane, boolean visible) {
        pane.setVisible(visible);
        pane.setManaged(visible);
    }

    private void setActiveTab(Button activeButton) {
        setTabButtonState(acceptedTabButton, activeButton == acceptedTabButton);
        setTabButtonState(incomingTabButton, activeButton == incomingTabButton);
        setTabButtonState(findUsersTabButton, activeButton == findUsersTabButton);
    }

    private void setTabButtonState(Button button, boolean active) {
        button.getStyleClass().removeAll("tab-button", "tab-button-active");
        button.getStyleClass().add(active ? "tab-button-active" : "tab-button");
    }

    @FXML
    private void handleOpenWishList(ActionEvent event) {
    }

    @FXML
    private void handleOpenChat(ActionEvent event) {
    }

    @FXML
    private void handleAcceptRequest(ActionEvent event) {
    }

    @FXML
    private void handleDeclineRequest(ActionEvent event) {
    }

    @FXML
    private void handleSearchUsers(KeyEvent event) {
    }

    @FXML
    private void handleAddFriend(ActionEvent event) {
    }

}
