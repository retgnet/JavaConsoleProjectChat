package com.maximov;

import java.io.Console;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private Socket socket;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;


    public Client() {
        Scanner scanner = new Scanner(System.in);
        try {
            socket = new Socket("localhost", 8189);
            dataInputStream = new DataInputStream(socket.getInputStream());
            dataOutputStream = new DataOutputStream(socket.getOutputStream());
            new Thread(() -> {
                try {
                    while (true) {
                        String message = dataInputStream.readUTF();
                        if (message.startsWith("/")) {
                            if (message.startsWith("/exitok")) {
                                break;
                            }
                            if (message.startsWith("/authok")) {
                                System.out.println("Удалось успешно войти в чат под именем пользователя " +
                                        message.split(" ")[1]);
                            }
                            if (message.startsWith("/regok ")) {
                                System.out.println("Удалось успешно пройти регистрацию под ником " +
                                        message.split(" ")[1]);
                            }
                            if (message.startsWith("/admok")) {
                                System.out.println("Удалось успешно войти как администратор " + message.split(" ")[1]);
                            }

                        } else {
                            System.out.println(message);
                        }

                    }
                } catch (IOException e) {
                    //throw new RuntimeException(e);
                    e.printStackTrace();
                } finally {
                    disconnect();
                }
            }
            ).start();

            while (true) {
                String message = scanner.nextLine();
                dataOutputStream.writeUTF(message);
                if (message.equals("/exit")) {
                    break;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void disconnect() {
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
