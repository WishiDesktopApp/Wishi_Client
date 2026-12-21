/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.service;

import com.mycompany.wishiclient.model.WishCardData;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 *
 * @author mohme
 */
public class WishService {
    
    private static final ExecutorService NETWORK_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "wish-network-thread");
        thread.setDaemon(true);
        return thread;
    });
    
    public Optional<WishCardData> loadRandomWish() throws IOException {
        Response response = ClientConnection.sendRequest(Actions.GET_RANDOM_WISH, null);
        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }
        return Optional.ofNullable(ClientConnection.fromJson(response.getData(), WishCardData.class));
    }

    /**
     * Same as loadRandomWish() but in the background.
     */
    public CompletableFuture<Optional<WishCardData>> loadRandomWishAsync() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return loadRandomWish();
            } catch (IOException ex) {
                throw new CompletionException(ex);
            }
        }, NETWORK_EXECUTOR);
    }
    
}
