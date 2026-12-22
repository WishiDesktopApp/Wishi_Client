/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.service;

import com.mycompany.wishiclient.model.ItemListData;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 *
 * @author mohme
 */
public class ProductService {
    
     private static final ExecutorService NETWORK_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "product-network-thread");
        thread.setDaemon(true);
        return thread;
    });

    /** Loads the products and categories in the background. */
    public CompletableFuture<ItemListData> loadCatalogAsync() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return loadCatalog();
            } catch (IOException ex) {
                throw new CompletionException(ex);
            }
        }, NETWORK_EXECUTOR);
    }

    private ItemListData loadCatalog() throws IOException {
        Response response = ClientConnection.sendRequest(Actions.GET_CATALOG, null);
        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }
        ItemListData catalog = ClientConnection.fromJson(response.getData(), ItemListData.class);
        if (catalog == null) {
            throw new IOException("Server returned no products.");
        }
        return catalog;
    }
    
}
