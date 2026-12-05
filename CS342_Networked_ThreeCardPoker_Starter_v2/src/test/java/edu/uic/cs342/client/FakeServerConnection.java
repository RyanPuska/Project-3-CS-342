package edu.uic.cs342.client;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class FakeServerConnection implements ServerConnection {
    public final List<String> sent = new CopyOnWriteArrayList<>();   // everything the client sent
    public volatile boolean failConnect;                              // simulate "server unavailable"
    private ServerListener listener;

    @Override
    public void connect(String host, int port) throws IOException {
        if (failConnect) {
            throw new IOException("Server unavailable");
        }
    }

    @Override
    public void send(String message) {
        sent.add(message);
    }

    @Override
    public void close() { }

    @Override
    public void setListener(ServerListener listener) {
        this.listener = listener;
    }

    // The test pretends the server sent this message
    public void receive(String message) {
        listener.onMessage(message);
    }

    public void loseConnection() {
        listener.onConnectionLost();
    }
}