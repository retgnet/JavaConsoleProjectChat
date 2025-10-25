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
    private boolean isNicknameSet = false;

    public ClientHandler(Socket socket, Server server) throws IOException {
        this.socket = socket;
        this.server = server;
        this.dataInputStream = new DataInputStream(socket.getInputStream());
        this.dataOutputStream = new DataOutputStream(socket.getOutputStream());
        username = "user" + socket.getPort();

        new Thread(() -> {
            System.out.println("Клиент подключился: " + socket.getPort());
            sendMessage("Добро пожаловать! Введите ваш ник командой /nick [имя]");
            try {
                while (true) {
                    String message = dataInputStream.readUTF();

                    if (!isNicknameSet) {
                        if (message.startsWith("/nick")) {
                            handleNicknameChange(message);
                            continue;
                        } else {
                            sendMessage("Сначала установите ник командой /nick [имя]");
                            continue;
                        }
                    }

                    if (message.startsWith("/w") && !message.equals("/w")) {
                        handleWhisper(message);
                    } else if (message.equals("/exit")) {
                        sendMessage("/exit ok");
                        break;
                    } else if (message.startsWith("/nick")) {
                        handleNicknameChange(message);
                    } else {
                        server.broadcastMessage(username + ": " + message);
                    }

                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                disconnect();
            }
        }).start();
    }

    private void handleNicknameChange(String message) {

        String[] parts = message.split(" ", 2);

        if (parts.length < 2) {
            sendMessage("Неверный формат команды. Используйте: /nick [имя]");
            return;
        }

        String newNick = parts[1].trim();

        if (newNick.isEmpty()) {
            sendMessage("Ник не может быть пустым");
            return;
        }

        if (server.isNicknameExists(newNick)) {
            sendMessage("Ник уже занят. Выберите другой");
            return;
        }

        String oldUsername = username;
        username = newNick;
        isNicknameSet = true;

        sendMessage("Ваш ник успешно изменен на: " + username);
        server.broadcastMessage("** " + oldUsername + " сменил ник на " + username + " **");
    }

    private void handleWhisper(String message) {
        String[] parts = message.split(" ", 2);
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
