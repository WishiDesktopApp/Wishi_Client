package com.mycompany.wishiclient.service;

import com.mycompany.wishiclient.model.Friendship;
import com.mycompany.wishiclient.model.User;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import com.mycompany.wishiclient.network.Session;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FriendService {

    public void sendFriendRequest(int receiverId) throws IOException {
        Map<String, Object> payload = new HashMap<>();
        payload.put("requesterId", currentUserId());
        payload.put("receiverId", receiverId);
        sendAction(Actions.SEND_FRIEND_REQUEST, payload);
    }

    public List<Friendship> getReceivedRequests() throws IOException {
        return sendListRequest(
                Actions.GET_RECEIVED_REQUESTS, "userId", currentUserId(), Friendship[].class);
    }

    public List<Friendship> getSentRequests() throws IOException {
        return sendListRequest(
                Actions.GET_SENT_REQUESTS, "userId", currentUserId(), Friendship[].class);
    }

    public void acceptFriendRequest(int requesterId) throws IOException {
        respondToRequest(Actions.ACCEPT_FRIEND_REQUEST, requesterId);
    }

    public void declineFriendRequest(int requesterId) throws IOException {
        respondToRequest(Actions.DECLINE_FRIEND_REQUEST, requesterId);
    }

    public List<User> getFriends() throws IOException {
        return sendListRequest(Actions.GET_FRIENDS, "userId", currentUserId(), User[].class);
    }

    public void removeFriend(int friendId) throws IOException {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", currentUserId());
        payload.put("friendId", friendId);
        sendAction(Actions.REMOVE_FRIEND, payload);
    }

    public List<User> searchUsers(String name) throws IOException {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", currentUserId());
        payload.put("name", name == null ? "" : name.trim());
        Response response = sendAction(Actions.SEARCH_USERS, payload);
        User[] users = ClientConnection.fromJson(response.getData(), User[].class);
        return users == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(users));
    }

    private void respondToRequest(String action, int requesterId) throws IOException {
        Map<String, Object> payload = new HashMap<>();
        payload.put("requesterId", requesterId);
        payload.put("receiverId", currentUserId());
        sendAction(action, payload);
    }

    private <T> List<T> sendListRequest(String action, String userIdField, int userId, Class<T[]> responseType)
            throws IOException {
        Map<String, Object> payload = new HashMap<>();
        payload.put(userIdField, userId);
        Response response = sendAction(action, payload);
        T[] results = ClientConnection.fromJson(response.getData(), responseType);
        return results == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(results));
    }

    private Response sendAction(String action, Object payload) throws IOException {
        Response response = ClientConnection.sendRequest(action, payload);
        if (response == null) {
            throw new IOException("Server returned no response for " + action + ".");
        }
        if (!response.isSuccess()) {
            String message = response.getMessage();
            throw new IOException(message == null || message.isBlank()
                    ? "Server rejected " + action + "."
                    : message);
        }
        return response;
    }

    private int currentUserId() throws IOException {
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) {
            throw new IOException("A signed-in user is required for friend operations.");
        }
        return currentUser.getUserId();
    }
}
