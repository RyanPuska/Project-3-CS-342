package edu.uic.cs342.server;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class ServerController {
    @FXML private TextField portField;
    @FXML private Label statusLabel;
    @FXML private Label clientCountLabel;
    @FXML private ListView<String> clientsList;
    @FXML private TextArea activityArea;
    private PokerServer server;

    @FXML
    private void handleStartServer() {
        // TODO: Validate the port and start the TCP server on a background thread.
        if(server!=null){
            statusLabel.setText("Server is already running");
            return;
        }

        int port = Integer.parseInt(portField.getText());
        if(port < 1 || port > 65535) {
            statusLabel.setText("Invalid port");
            return;
        }
        server = new PokerServer(port, this::log,this::showClients);
        Thread t = new Thread(server::start);
        t.setDaemon(true);
        t.start();
        statusLabel.setText("Server running on port " + port);
        log("Server start requested.");
    }

    @FXML
    private void handleStopServer() {
        // TODO: Stop accepting connections and close connected client sockets.
        if(server==null){
            statusLabel.setText("Server is already stopped");
            return;
        }
        try {
            server.stop();
            server = null;
            statusLabel.setText("Stopped server");

        }catch(Exception e) {
            e.printStackTrace();
        }
        log("Server stop requested.");
    }

    /** Call this from any thread when adding a message to the server activity view. */
    public void log(String message) {
        Platform.runLater(() -> activityArea.appendText(message + System.lineSeparator()));
    }

    /** Update the connected-client display from networking threads safely. */
    public void showClients(java.util.List<String> clientNames) {
        Platform.runLater(() -> {
            clientsList.getItems().setAll(clientNames);
            clientCountLabel.setText("Connected clients: " + clientNames.size());
        });
    }
}
