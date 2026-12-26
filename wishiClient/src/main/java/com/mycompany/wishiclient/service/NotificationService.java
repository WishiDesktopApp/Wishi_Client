/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.service;

import com.mycompany.wishiclient.model.Notification;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author mohme
 */
public class NotificationService {
    
    public List<Notification> getNotifications() throws IOException {
        Response response = send(Actions.GET_NOTIFICATIONS, null);
        Notification[] notifications = ClientConnection.fromJson(response.getData(), Notification[].class);
        return notifications != null ? List.of(notifications) : List.of();
    }

    public int getUnreadCount() throws IOException {
        Response response = send(Actions.GET_UNREAD_NOTIFICATION_COUNT, null);
        Integer count = ClientConnection.fromJson(response.getData(), Integer.class);
        return count != null ? count : 0;
    }

    public void markAsRead(int notificationId) throws IOException {
        send(Actions.MARK_NOTIFICATION_READ, notificationId);
    }

    public void markAllAsRead() throws IOException {
        send(Actions.MARK_ALL_NOTIFICATIONS_READ, null);
    }

    private Response send(String action, Object payload) throws IOException {
        Response response = ClientConnection.sendRequest(action, payload);
        if (response == null || !response.isSuccess()) {
            throw new IOException(response != null ? response.getMessage() : "No response from server.");
        }
        return response;
    }
    
}
