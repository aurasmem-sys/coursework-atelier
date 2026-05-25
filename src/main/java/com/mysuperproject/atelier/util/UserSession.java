package com.mysuperproject.atelier.util;

import com.mysuperproject.atelier.entity.Client;
import com.mysuperproject.atelier.entity.User;

public class UserSession {
    private static User currentUser;
    private static Client currentClient;

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static Client getCurrentClient() {
        return currentClient;
    }

    public static void setCurrentClient(Client client) {
        currentClient = client;
    }
}
