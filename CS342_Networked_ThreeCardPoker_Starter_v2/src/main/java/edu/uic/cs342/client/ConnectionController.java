package edu.uic.cs342.client;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

public class ConnectionController implements ClientSession.ScreenListener {
    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private TextField playerNameField;
    @FXML private Label statusLabel;
    @FXML private Label errorLabel;
    @FXML private Button connectButton;

    private final BooleanProperty connecting = new SimpleBooleanProperty(false);

    @FXML
    private void initialize() {
        ClientSession.setScreen(this);
        connectButton.disableProperty().bind(
                hostField.textProperty().isEmpty()
                        .or(portField.textProperty().isEmpty())
                        .or(playerNameField.textProperty().isEmpty())
                        .or(connecting));
    }

    @FXML
    private void handleConnect() {
        String host = hostField.getText().trim();
        String name = playerNameField.getText().trim();
        int parsedPort;
        try {
            parsedPort = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            parsedPort = -1;
        }
        final int port = parsedPort;

        if (host.isEmpty() || name.isEmpty() || name.contains("|") || port < 1 || port > 65535) {
            errorLabel.setText("Enter a host, a name (no | character), and a port from 1 to 65535.");
            return;
        }

        errorLabel.setText("");
        statusLabel.setText("Connecting...");
        connecting.set(true);
        ClientSession.getState().setPlayerName(name);
        ClientSession.getState().setServerAddress(host + ":" + port);

        ServerConnection connection = ClientSession.getConnection();
        Thread worker = new Thread(() -> {
            try {
                connection.connect(host, port);
                connection.send("JOIN|" + name);
            } catch (IOException e) {
                Platform.runLater(() -> connectionFailed(host, port));
            }
        }, "client-connect");
        worker.setDaemon(true);
        worker.start();
    }

    private void connectionFailed(String host, int port) {
        connecting.set(false);
        statusLabel.setText("Not connected · Server unavailable");
        errorLabel.setText("Could not reach " + host + ":" + port + ". Check the server and port, then try again.");
        connectButton.setText("Retry connection");
    }

    @Override
    public void onUpdate(String messageType) {
        switch (messageType) {
            case "WELCOME" -> {
                statusLabel.setText("Connected");
                connecting.set(false);
                showGame();
            }
            case "ERROR" -> {
                connecting.set(false);
                statusLabel.setText("Not connected");
                errorLabel.setText(ClientSession.getState().getLastError());
            }
            default -> { }
        }
    }

    @Override
    public void onConnectionLost() {
        connecting.set(false);
        statusLabel.setText("Not connected");
        errorLabel.setText("Connection lost. Check the server, then connect again.");
    }

    private void showGame() {
        try {
            ClientApp.showScreen("game.fxml", "Three Card Poker — Game");
        } catch (Exception e) {
            errorLabel.setText("Could not open the game screen.");
        }
    }
}