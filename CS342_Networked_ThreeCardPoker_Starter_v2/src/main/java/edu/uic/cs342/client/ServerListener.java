package edu.uic.cs342.client;

public interface ServerListener {
    void onMessage(String message);
    void onConnectionLost();
}