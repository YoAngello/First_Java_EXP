package org.example;

import java.io.*;
import java.net.*;

public class ChatClient {
    private static final ConfigReader reader = ConfigReader.getInstance();

    public static void main(String[] args) {
        try (Socket socket = new Socket(reader.getHost(), reader.getPort());
             BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader serverReader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println("Connected to the chat server");

            System.out.print(serverReader.readLine() + " ");
            String username = consoleReader.readLine();
            writer.println(username);

            new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = serverReader.readLine()) != null) {
                        System.out.println("\n" + serverMessage);
                    }
                } catch (IOException ex) {
                    System.out.println("Connection to server closed.");
                }
            }).start();

            String userInput;
            while (true) {
                System.out.println("\nSelect message type: [1] Broadcast (ALL) | [2] Direct message | [exit] Quit");
                userInput = consoleReader.readLine();

                if (userInput == null || userInput.equalsIgnoreCase("exit")) {
                    writer.println("exit");
                    System.out.println("Disconnecting...");
                    break;
                } else if (userInput.equals("1")) {
                    System.out.print("Enter message for ALL: ");
                    String message = consoleReader.readLine();
                    if (message != null && !message.isBlank()) {
                        writer.println(message);
                    }
                } else if (userInput.equals("2")) {
                    // Просим список пользователей у сервера
                    writer.println("@list");
                    Thread.sleep(150); // Ждем для вывода списка

                    System.out.print("Enter recipient username: ");
                    String recipient = consoleReader.readLine();
                    if (recipient != null && !recipient.isBlank()) {
                        System.out.print("Enter message for " + recipient + ": ");
                        String message = consoleReader.readLine();
                        if (message != null && !message.isBlank()) {
                            writer.println("@" + recipient.trim() + " " + message);
                        }
                    }
                } else {
                    System.out.println("Unknown command. Please enter 1, 2 or exit.");
                }
            }

        } catch (UnknownHostException ex) {
            System.out.println("Server not found: " + ex.getMessage());
        } catch (IOException ex) {
            System.out.println("I/O error: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}