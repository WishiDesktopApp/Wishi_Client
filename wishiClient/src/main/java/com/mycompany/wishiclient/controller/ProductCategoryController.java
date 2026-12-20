/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;

/**
 *
 * @author mohme
 */
public class ProductCategoryController {

    @FXML
    private TextField searchProductField;
    @FXML
    private ComboBox<?> categoryFilterComboBox;
    @FXML
    private FlowPane productCardsFlowPane;

    @FXML
    private void handleSearchProduct(KeyEvent event) {
    }

    @FXML
    private void handleFilterCategory(ActionEvent event) {
    }
    
}
