package com.maximov;

public interface AuthenticateProvider {
    void initialize();

    boolean authenticate(ClientHandler clientHandler, String login, String password);

    boolean register(ClientHandler clientHandler, String login, String password, String username);

    boolean registerForAdmin(ClientHandler clientHandler, String login, String password, String username, String adminPassword);

    boolean authenticateAdmin(ClientHandler clientHandler, String login, String password);


}
