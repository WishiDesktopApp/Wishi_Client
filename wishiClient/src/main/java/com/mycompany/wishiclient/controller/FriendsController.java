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
        // TODO
    }    
    
    @FXML
    private void handleShowAcceptedTab(ActionEvent event) {
    }

    @FXML
    private void handleShowIncomingTab(ActionEvent event) {
    }

    @FXML
    private void handleShowFindUsersTab(ActionEvent event) {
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
