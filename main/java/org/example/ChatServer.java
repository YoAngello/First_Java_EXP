package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static final ConfigReader configReader = ConfigReader.getInstance();

    static Set<ClientHandler> clientHandlers = new HashSet<>();

    private static final Logger logger = LoggerFactory.getLogger(ChatServer.class);

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(configReader.getPort())) {
            logger.info("Waiting for clients...");
            while (true) {
                Socket socket = serverSocket.accept();
                logger.info("Client connected");
                ClientHandler clientHandler = new ClientHandler(socket);
                clientHandlers.add(clientHandler);
                clientHandler.start();
            }
        } catch (IOException ex) {
            logger.error("Server error {}", ex.getMessage());
        }
    }

    static void broadcast(String message, ClientHandler excludeUser) {
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (client != excludeUser && client.getUsername() != null) {
                    client.sendMessage(message);
                }
            }
        }
    }

    static void sendMessageToUser(String message, String username) {
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (username.equals(client.getUsername())) {
                    client.sendMessage(message);
                    return;
                }
            }
        }
        logger.warn("Recipient {} not found", username);
    }
    static String getConnectedUsers(ClientHandler excludeUser) {
        List<String> users = new ArrayList<>();
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (client != excludeUser && client.getUsername() != null) {
                    users.add(client.getUsername());
                }
            }
        }
        return users.isEmpty() ? "No other users online" : String.join(", ", users);
    }
}

class ClientHandler extends Thread {
    private final Socket socket;
    private PrintWriter writer;
    private String username;

    private static final Logger logger = LoggerFactory.getLogger(ClientHandler.class);

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try (InputStream input = socket.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(input));
             OutputStream output = socket.getOutputStream();
             PrintWriter writer = new PrintWriter(output, true)) {

            this.writer = writer;
            writer.println("Enter your username:");
            this.username = reader.readLine();

            if (this.username == null || this.username.isBlank()) {
                logger.warn("Client disconnected without username");
                return;
            }

            logger.info("Client connected with username {}", username);
            ChatServer.broadcast("[" + username + " -> ALL]: joined the chat", this);

            String text;
            do {
                text = reader.readLine();
                if (text == null || text.equalsIgnoreCase("exit")) {
                    break;
                }

                if (text.equalsIgnoreCase("@list")) {
                    sendMessage("Online users: " + ChatServer.getConnectedUsers(this));
                } else if (text.startsWith("@")) {
                    // processing direct message: формат "@получатель текст"
                    String[] parts = text.substring(1).split(" ", 2);
                    if (parts.length == 2 && !parts[0].isBlank()) {
                        String recipient = parts[0];
                        String body = parts[1];

                        logger.info("Direct message from {} to {}: {}", username, recipient, body);
                        String formatted = "[" + username + " -> " + recipient + "]: " + body;

                        ChatServer.sendMessageToUser(formatted, recipient);
                        sendMessage(formatted);
                    } else {
                        logger.warn("Invalid direct message format from {}: {}", username, text);
                        sendMessage("Invalid format. Use: @username message");
                    }
                } else {
                    logger.info("Broadcast message from {} to ALL: {}", username, text);

                    // processing broadcast message
                    String formatted = "[" + username + " -> ALL]: " + text;
                    ChatServer.broadcast(formatted, null);
                }
            } while (true);

            socket.close();
        } catch (IOException ex) {
            logger.error("Server exception for user {}: {}", username, ex.getMessage());
        } finally {
            // client disconnected
            ChatServer.clientHandlers.remove(this);
            if (username != null) {
                logger.info("Client {} disconnected", username);
                ChatServer.broadcast("[" + username + " -> ALL]: left the chat", this);
            }
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException ex) {
                logger.error("Error closing socket: {}", ex.getMessage());
            }
        }
    }

    void sendMessage(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    String getUsername() {
        return username;
    }
}