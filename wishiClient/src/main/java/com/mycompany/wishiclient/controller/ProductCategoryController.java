/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.Category;
import com.mycompany.wishiclient.model.Item;
import com.mycompany.wishiclient.model.ItemFilter;
import com.mycompany.wishiclient.model.ItemListData;
import com.mycompany.wishiclient.service.ProductService;
import com.mycompany.wishiclient.service.WishService;
import com.mycompany.wishiclient.utils.DialogUtils;
import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.Objects;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;

/**
 *
 * @author mohme
 */
public class ProductCategoryController {

    private static final String CARD_FXML = "/com/mycompany/wishiclient/view/available_products_card.fxml";

    @FXML
    private TextField searchProductField;
    @FXML
    private ComboBox<Category> categoryFilterComboBox;
    @FXML
    private FlowPane productCardsFlowPane;

    private final ProductService productService = new ProductService();
    private ItemListData catalog = new ItemListData();
    private final WishService wishService = new WishService();

    @FXML
    private void initialize() {
        loadCatalog();
    }

    @FXML
    private void handleSearchProduct(KeyEvent event) {
        showFilteredProducts();
    }

    @FXML
    private void handleFilterCategory(ActionEvent event) {
        showFilteredProducts();
    }

    private void showCatalog(ItemListData loaded) {
        catalog = loaded;
        Category allCategories = new Category(ItemFilter.ALL_CATEGORIES_ID, "All Categories");
        categoryFilterComboBox.getItems().setAll(allCategories);
        categoryFilterComboBox.getItems().addAll(loaded.getCategories());
        categoryFilterComboBox.setValue(allCategories);
        showFilteredProducts();
    }

    private void showFilteredProducts() {
        Category selected = categoryFilterComboBox.getValue();
        int categoryId = selected == null ? ItemFilter.ALL_CATEGORIES_ID : selected.getCategoryId();
        ItemFilter filter = new ItemFilter(categoryId, searchProductField.getText());
        Map<Integer, String> categoryNames = catalog.getCategoryNames();

        productCardsFlowPane.getChildren().clear();
        for (Item item : catalog.getItems()) {
            if (filter.matches(item)) {
                productCardsFlowPane.getChildren()
                        .add(createCard(item, categoryNames.get(item.getCategoryId())));
            }
        }
    }

    private Node createCard(Item item, String categoryName) {
        URL url = Objects.requireNonNull(
                ProductCategoryController.class.getResource(CARD_FXML),
                "Card FXML not found: " + CARD_FXML);
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Node card = loader.load();
            AvailableProductCardController controller = loader.getController();
            controller.setData(item, categoryName, this::addToWishList);
           
            return card;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not load the product card.", ex);
        }
    }

    private void addToWishList(Item item) {
        wishService.addWishAsync(item.getItemId())
                .whenComplete((message, error) -> Platform.runLater(() -> {
                    if (error != null) {
                        error.printStackTrace();
                        showFilteredProducts(); // re-enables the button
                        DialogUtils.showError("Couldn't add product", error.getCause().getMessage());
                    } else {
                        catalog.getItems().remove(item);
                        showFilteredProducts();
                        DialogUtils.showInfo("Wish list", message);
                    }
                }));
    }

    private void loadCatalog() {
        productService.loadCatalogAsync()
                .whenComplete((loaded, error) -> Platform.runLater(() -> {
                    if (error != null) {
                        error.printStackTrace();
                        DialogUtils.showError("Couldn't load products", "Please check your connection to the server and try again.");
                    } else {
                        showCatalog(loaded);
                    }
                }));
    }

}
