package edu.uic.cs342.client;

import javafx.application.Platform;

public class ClientSession {

    public interface ScreenListener {
        void onUpdate(String messageType);
        void onConnectionLost();
    }

    private static ClientGameState state = new ClientGameState();
    private static ServerConnection connection;
    private static ScreenListener screen;

    static {
        setConnection(new TcpClient());
    }

    public static void setConnection(ServerConnection newConnection) {
        connection = newConnection;
        connection.setListener(new ServerListener() {
            @Override
            public void onMessage(String message) {
                Platform.runLater(() -> {
                    String type = state.apply(message);
                    if (screen != null) {
                        screen.onUpdate(type);
                    }
                });
            }

            @Override
            public void onConnectionLost() {
                Platform.runLater(() -> {
                    state.setConnected(false);
                    if (screen != null) {
                        screen.onConnectionLost();
                    }
                });
            }
        });
    }

    public static ServerConnection getConnection() { return connection; }
    public static ClientGameState getState() { return state; }
    public static void setScreen(ScreenListener newScreen) { screen = newScreen; }
    public static void send(String message) { connection.send(message); }

    public static void disconnect() {
        connection.send("QUIT");
        connection.close();
        state.setConnected(false);
    }

    public static void reset() {
        state = new ClientGameState();
        screen = null;
    }
}