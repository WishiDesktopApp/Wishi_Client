/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.service;

import com.mycompany.wishiclient.model.Item;
import com.mycompany.wishiclient.model.WishCardData;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Request;
import com.mycompany.wishiclient.network.Response;
import java.io.IOException;
import java.util.List;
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
    
    
    public CompletableFuture<List<WishCardData>> loadMyWishesAsync() {
        return CompletableFuture.supplyAsync(() -> {
            Response response = send(Actions.GET_MY_WISH, null);
            WishCardData[] wishes = ClientConnection.fromJson(response.getData(), WishCardData[].class);
            return wishes == null ? List.<WishCardData>of() : List.of(wishes);
        }, NETWORK_EXECUTOR);
    }
    public CompletableFuture<String> addWishAsync(int itemId) {
        return CompletableFuture.supplyAsync(
                () -> send(Actions.ADD_WISH, itemId).getMessage(), NETWORK_EXECUTOR);
    }

    private Response send(String action, Object payload) {
        try {
            Response response = ClientConnection.sendRequest(action, payload);
            if (!response.isSuccess()) {
                throw new IOException(response.getMessage());
            }
            return response;
        } catch (IOException ex) {
            throw new CompletionException(ex);
        }
    }

    public CompletableFuture<List<WishCardData>> loadFriendWishesAsync(int friendId) {

    return CompletableFuture.supplyAsync(() -> {

        Response response = send(Actions.GET_FRIEND_WISHES, friendId);

        WishCardData[] wishes = ClientConnection.fromJson(
                response.getData(),
                WishCardData[].class
        );

        return wishes == null ? List.<WishCardData>of() : List.of(wishes);

    }, NETWORK_EXECUTOR);
}
    
    public CompletableFuture<String> removeWishAsync(int wishId) {
        return CompletableFuture.supplyAsync(
                () -> send(Actions.REMOVE_WISH, wishId).getMessage(), NETWORK_EXECUTOR);
    }
}
