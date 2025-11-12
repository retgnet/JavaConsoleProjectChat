package com.maximov;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;


public class ClientHandler {
    private Socket socket;
    private Server server;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;
    String username;
    private boolean authenticated;

    public ClientHandler(Socket socket, Server server) throws IOException {
        this.socket = socket;
        this.server = server;
        this.dataInputStream = new DataInputStream(socket.getInputStream());
        this.dataOutputStream = new DataOutputStream(socket.getOutputStream());

        new Thread(() -> {
            System.out.println("Клиент подключился: " + socket.getPort());
            try {
                while (true) {
                    sendMessage("Перед началом использования необходимо выполнить вход: Формат ввода + " +
                            ConsoleColors.GREEN_BOLD + " /auth login password" + ConsoleColors.RESET
                            + ConsoleColors.GREEN_BOLD + " или зарегистрироваться /reg login password username"
                            + ConsoleColors.RESET);
                    String message = dataInputStream.readUTF();
                    if (message.startsWith("/")) {
                        if (message.equals("/exit")) {
                            sendMessage("/exitok");
                            break;
                        }
                        if (message.startsWith("/auth ")) {
                            String[] token = message.split(" ");
                            if (token.length != 3) {
                                sendMessage("Неверный формат команды /auth");
                                continue;
                            }
                            if (server.getAuthenticateProvider()
                                    .authenticate(this, token[1], token[2])) {
                                authenticated = true;
                                sendMessage("Вы подключились с ником " + username);
                                break;
                            }
                            continue;
                        }

                        if (message.startsWith("/authadm ")) {
                            String[] token = message.split(" ");
                            if (token.length != 3) {
                                sendMessage("Неверный формат команды /authadm");
                                continue;
                            }
                            if (server.getAuthenticateProvider()
                                    .authenticateAdmin(this, token[1], token[2])) {
                                authenticated = true;
                                sendMessage("Вы подключились с ником " + username);
                                break;
                            }
                            continue;
                        }

                        if (message.startsWith("/reg ")) {
                            String[] token = message.split(" ");
                            if (token.length != 4) {
                                sendMessage("Неверный формат команды /reg");
                                continue;
                            }
                            if (server.getAuthenticateProvider().register(this, token[1], token[2], token[3])) {
                                authenticated = true;
                                sendMessage("Вы подключились с ником " + username);
                                break;
                            }
                        }
                        if (message.startsWith("/adm ")) {
                            String[] token = message.split(" ");
                            if (token.length != 5) {
                                sendMessage("Введите пароль администратора");
                                continue;
                            }
                            if (server.getAuthenticateProvider().registerForAdmin(this, token[1], token[2], token[3], token[4])) {
                                authenticated = true;
                                sendMessage("Вы подключились как администратор с ником " + username);
                                break;
                            }
                        }

                    }

                }

                while (authenticated) {
                    String message = dataInputStream.readUTF();

                    if (message.startsWith("/w") && !message.equals("/w")) {
                        handleWhisper(message);
                    }
                    if (message.equals("/exit")) {
                        sendMessage("/exitok");
                        break;
                    }
                    if (message.startsWith("/kick ") && server.isAdmin(username)) {
                        String[] parts = message.split(" ", 2);
                        if (parts.length == 2) {
                            String targetUsername = parts[1];
                            server.kickUser(targetUsername, username);  // username — кто выполнил кик
                        } else {
                            sendMessage("Используйте: /kick <ник>");
                        }
                        continue;
                    }

                    boolean isAdmin = server.isAdmin(username);
                    server.broadcastMessage(username, message, isAdmin);

                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                disconnect();
            }
        }).start();
    }


    private void handleWhisper(String message) {
        String[] parts = message.split(" ", 3);
        if (parts.length < 2) {
            sendMessage("Неверный формат команды! Используйте: /w [ник] [сообщение]");
            return;
        }
        String targetNick = parts[1].split(" ")[0];
        String whisperMessage = parts[1].substring(targetNick.length() + 1);
        ClientHandler targetClient = server.getClientByNick(targetNick);
        if (targetClient == null) {
            sendMessage("Пользователь " + targetNick + " не найден.");
        } else {
            targetClient.sendMessage(username + " " + whisperMessage);
        }
    }

    public void sendMessage(String message) {
        try {
            dataOutputStream.writeUTF(message);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void disconnect() {
        System.out.println("Клиент отключился: " + socket.getPort());
        server.unSubscribe(this);
        try {
            if (dataInputStream != null) {
                dataInputStream.close();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            if (dataOutputStream != null) {
                dataOutputStream.close();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}