package edu.uic.cs342.client;

import java.io.IOException;

public interface ServerConnection {
    void connect(String host, int port) throws IOException;
    void send(String message);
    void close();
    void setListener(ServerListener listener);
}