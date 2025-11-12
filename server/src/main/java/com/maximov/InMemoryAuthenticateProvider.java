package com.maximov;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryAuthenticateProvider implements AuthenticateProvider {
    private class User {
        private String login;
        private String password;
        private String username;

        public User(String login, String password, String username) {
            this.login = login;
            this.password = password;
            this.username = username;
        }
    }

    private List<User> users;
    private List<User> admins;
    private Server server;
    private static final String ADMIN_PASSWORD = "1111";


    public InMemoryAuthenticateProvider(Server server) {
        this.server = server;
        this.users = new CopyOnWriteArrayList<>();
        this.admins = new CopyOnWriteArrayList<>();
        admins.add(new User("admin", "admin", "admin"));
        users.add(new User("qwe", "qwe", "qwe"));
    }

    private String getUsernameByLoginAndPassword(String login, String password) {
        for (User user : users) {
            if (user.login.equalsIgnoreCase(login) && user.password.equalsIgnoreCase(password)) {
                return user.username;
            }
        }
        return null;
    }

    private String getUsernameByLoginAndPasswordAdmin(String login, String password) {
        for (User admin : admins) {
            if (admin.login.equalsIgnoreCase(login) && admin.password.equalsIgnoreCase(password)) {
                return admin.username;
            }
        }
        return null;
    }

    private boolean isLoginAlreadyExist(String login) {
        for (User user : users) {
            if (user.login.equalsIgnoreCase(login)) {
                return true;
            }
        }
        return false;
    }

    private boolean isUsernameAlreadyExist(String username) {
        for (User user : users) {
            if (user.username.equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    private boolean isLoginAlreadyExistAdmin(String login) {
        for (User admin : admins) {
            if (admin.login.equalsIgnoreCase(login)) {
                return true;
            }
        }
        return false;
    }

    private boolean isUsernameAlreadyExistAdmin(String username) {
        for (User admin : admins) {
            if (admin.username.equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void initialize() {
        System.out.println("Used InMemoryAuthenticateProvider");
    }

    @Override
    public boolean authenticate(ClientHandler clientHandler, String login, String password) {
        String authUsername = getUsernameByLoginAndPassword(login, password);
        if (authUsername == null) {
            clientHandler.sendMessage("Некорректный логин или пароль");
            return false;
        }
        if (server.isUsernameBusy(authUsername)) {
            clientHandler.sendMessage("Указанная учетная запись уже используется ");
            return false;
        }
        clientHandler.setUsername(authUsername);
        server.subscribe(clientHandler);
        clientHandler.sendMessage("/authok " + authUsername);
        return true;
    }

    @Override
    public boolean authenticateAdmin(ClientHandler clientHandler, String login, String password) {
        String authUsername = getUsernameByLoginAndPasswordAdmin(login, password);
        if (authUsername == null) {
            clientHandler.sendMessage("Некорректный логин или пароль");
            return false;
        }
        if (server.isUsernameBusyAdmin(authUsername)) {
            clientHandler.sendMessage("Указанная учетная запись уже используется ");
            return false;
        }
        clientHandler.setUsername(authUsername);
        server.subscribeAdmin(clientHandler);
        clientHandler.sendMessage("/authadmok " + authUsername);
        return true;
    }

    @Override
    public boolean register(ClientHandler clientHandler, String login, String password, String username) {
        if (login.length() < 3) {
            clientHandler.sendMessage("Низя так");
            return false;
        }
        if (login.toLowerCase().matches("[a-z][A-Z]")) {
            clientHandler.sendMessage("Логин должен состоять из латинских букв");
            return false;
        }
        if (password.length() < 3) {
            clientHandler.sendMessage("Пароль должен состоять из 3+ символов");
            return false;
        }
        if (isLoginAlreadyExist(login)) {
            clientHandler.sendMessage("Логин уже существует");
            return false;
        }
        if (isUsernameAlreadyExist(username)) {
            clientHandler.sendMessage("Username уже существует");
            return false;
        }
        users.add(new User(login, password, username));
        clientHandler.setUsername(username);
        server.subscribe(clientHandler);
        clientHandler.sendMessage("/regok " + username);
        return true;
    }

    @Override
    public boolean registerForAdmin(ClientHandler clientHandler, String login, String password, String username, String adminPassword) {
        if (login.length() < 3) {
            clientHandler.sendMessage("Низя так");
            return false;
        }
        if (login.toLowerCase().matches("[a-z][A-Z]")) {
            clientHandler.sendMessage("Логин должен состоять из латинских букв");
            return false;
        }
        if (password.length() < 3) {
            clientHandler.sendMessage("Пароль должен состоять из 3+ символов");
            return false;
        }
        if (isLoginAlreadyExistAdmin(login)) {
            clientHandler.sendMessage("Логин уже существует");
            return false;
        }
        if (isUsernameAlreadyExistAdmin(username)) {
            clientHandler.sendMessage("Username уже существует");
            return false;
        }
        if (!adminPassword.equals(ADMIN_PASSWORD)) {
            return false;
        }
        admins.add(new User(login, password, username));
        clientHandler.setUsername(username);
        server.subscribeAdmin(clientHandler);
        clientHandler.sendMessage("/admok " + username);
        return true;
    }

}
