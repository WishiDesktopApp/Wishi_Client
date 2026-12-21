package com.mycompany.wishiclient.network;

import com.mycompany.wishiclient.model.User;

/**
 * Stores the currently logged-in user for the active client session.
 */
public final class Session {

    private static User currentUser;

    private Session() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void clear() {
        currentUser = null;
    }
}
