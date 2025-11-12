package com.maximov;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    private int port;
    private List<ClientHandler> clients;
    private List<ClientHandler> admins;
    private AuthenticateProvider authenticateProvider;

    public Server(int port) {
        this.port = port;
        clients = new CopyOnWriteArrayList<>();
        admins = new CopyOnWriteArrayList<>();
        authenticateProvider = new InMemoryAuthenticateProvider(this);
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Сервер запустился на порту: " + port);
            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket, this);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void subscribe(ClientHandler clientHandler) {
        clients.add(clientHandler);
    }

    public void subscribeAdmin(ClientHandler clientHandler) {
        admins.add(clientHandler);
    }

    public void unSubscribe(ClientHandler clientHandler) {
        clients.remove(clientHandler);
    }

    public void broadcastMessage(String senderUsername, String message, boolean isAdmin) {
        String formattedMessage;

        if (isAdmin) {
            formattedMessage = ConsoleColors.RED_BOLD + "ADMIN " + ConsoleColors.RESET
                    + ConsoleColors.RED_BOLD + senderUsername + ": " + ConsoleColors.RESET + message;
        } else {
            formattedMessage = ConsoleColors.CYAN_BOLD + "USER " + ConsoleColors.RESET
                    + senderUsername + ": " + message;
        }

        for (ClientHandler client : clients) {
            client.sendMessage(formattedMessage);
        }
        for (ClientHandler admin : admins) {
            admin.sendMessage(formattedMessage);
        }
    }

    public boolean isAdmin(String username) {
        for (ClientHandler admin : admins) {
            if (admin.getUsername().equals(username)) {
                return true;
            }
        }
        return false;
    }

    public boolean isUsernameBusy(String username) {
        for (ClientHandler clientHandler : clients) {
            if (clientHandler.getUsername().equals(username)) {
                return true;
            }

        }
        return false;
    }

    public boolean isUsernameBusyAdmin(String username) {
        for (ClientHandler clientHandler : admins) {
            if (clientHandler.getUsername().equals(username)) {
                return true;
            }

        }
        return false;
    }

    public ClientHandler getClientByNick(String nick) {
        for (ClientHandler client : clients) {
            if (client.username.equals(nick)) {
                return client;
            }
        }
        return null;
    }

    public AuthenticateProvider getAuthenticateProvider() {
        return authenticateProvider;
    }

}
