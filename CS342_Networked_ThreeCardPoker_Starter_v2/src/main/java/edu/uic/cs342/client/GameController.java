package edu.uic.cs342.client;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

public class GameController implements ClientSession.ScreenListener {
    @FXML private Label connectionPill, serverLabel, playerTitle, cardsHint;
    @FXML private Label statusTitle, statusPhase, statusNext;
    @FXML private Label winningsValue, wagerValue, balanceValue, messageCaption, messageText;
    @FXML private VBox playerPanel, messagePanel, pairPlusBox, anteBox;
    @FXML private HBox cardRow;
    @FXML private ImageView dealerCard1, dealerCard2, dealerCard3;
    @FXML private ImageView playerCard1, playerCard2, playerCard3;
    @FXML private TextField pairPlusField, anteField;
    @FXML private Button playButton, foldButton, submitButton, clearButton;
    @FXML private Button reconnectButton, disconnectButton;

    private ImageView[] dealerCards;
    private ImageView[] playerCards;
    private boolean connectionLost;
    private boolean waiting;                 // a request was sent and the server has not answered yet
    private String message = "";
    private boolean messageIsError;
    private String lostMessage = "Connection lost. Reconnect to start a new session.";

    @FXML
    private void initialize() {
        ClientSession.setScreen(this);
        dealerCards = new ImageView[] {dealerCard1, dealerCard2, dealerCard3};
        playerCards = new ImageView[] {playerCard1, playerCard2, playerCard3};
        ClientGameState state = ClientSession.getState();

        for (ImageView view : dealerCards) {
            view.setImage(CardImages.back());
        }
        serverLabel.setText("Server " + state.getServerAddress());
        connectionLost = !state.isConnected();
        if (state.getPhase().equals("BETTING")) {
            message = "Welcome, " + state.getPlayerName() + ". Place your wager.";
        }
        refresh();
    }

    @FXML
    private void handleSubmit() {
        int ante;
        int pairPlus;
        try {
            ante = Integer.parseInt(anteField.getText().trim());
            String text = pairPlusField.getText().trim();
            pairPlus = text.isEmpty() ? 0 : Integer.parseInt(text);
        } catch (NumberFormatException e) {
            message = "Enter whole numbers for the Ante and Pair Plus.";
            messageIsError = true;
            refresh();
            return;
        }
        ClientSession.getState().setBets(ante, pairPlus);
        sendRequest("BET|" + ante + "|" + pairPlus, "Wager sent. Waiting for the server...");
    }

    @FXML
    private void handleClear() {
        anteField.setText("5");
        pairPlusField.setText("0");
        message = "";
        messageIsError = false;
        refresh();
    }

    @FXML private void handlePlay() { sendRequest("PLAY", "Play sent. Waiting for the server..."); }
    @FXML private void handleFold() { sendRequest("FOLD", "Fold sent. Waiting for the server..."); }

    private void sendRequest(String command, String text) {
        waiting = true;
        message = text;
        messageIsError = false;
        ClientSession.send(command);
        refresh();
    }

    @FXML
    private void handleDisconnect() {
        ClientSession.disconnect();
        showScreen("connection.fxml", "Three Card Poker — Connect");
    }

    @FXML
    private void handleReconnect() {
        ClientGameState state = ClientSession.getState();
        String address = state.getServerAddress();
        int colon = address.lastIndexOf(':');
        String host = address.substring(0, colon);
        int port = Integer.parseInt(address.substring(colon + 1));
        String name = state.getPlayerName();

        reconnectButton.setDisable(true);
        lostMessage = "Reconnecting...";
        refresh();
        ServerConnection connection = ClientSession.getConnection();
        Thread worker = new Thread(() -> {
            try {
                connection.connect(host, port);
                connection.send("JOIN|" + name);
            } catch (IOException e) {
                Platform.runLater(() -> {
                    lostMessage = "Could not reach " + address + ". Check the server, then try again.";
                    reconnectButton.setDisable(false);
                    refresh();
                });
            }
        }, "client-reconnect");
        worker.setDaemon(true);
        worker.start();
    }


    @Override
    public void onUpdate(String messageType) {
        ClientGameState state = ClientSession.getState();
        waiting = false;
        switch (messageType) {
            case "WELCOME" -> {
                connectionLost = false;
                message = "Connected. Place your wager.";
                messageIsError = false;
            }
            case "CARDS" -> {
                message = "Hand dealt. " + state.getPlayerName() + ": choose Play or Fold.";
                messageIsError = false;
            }
            case "ERROR" -> {
                message = state.getLastError();
                messageIsError = true;
            }
            case "RESULT" -> {
                showScreen("results.fxml", "Three Card Poker — Results");
                return;
            }
            default -> { }
        }
        refresh();
    }

    @Override
    public void onConnectionLost() {
        connectionLost = true;
        waiting = false;
        lostMessage = "Connection lost. Reconnect to start a new session.";
        refresh();
    }


    private void refresh() {
        ClientGameState state = ClientSession.getState();
        boolean betting = state.getPhase().equals("BETTING");
        boolean deciding = state.getPhase().equals("PLAY_FOLD");
        boolean idle = connectionLost || waiting;
        String name = state.getPlayerName();
        boolean errorInBetting = messageIsError && betting && !connectionLost;

        connectionPill.setText(connectionLost ? "Connection lost" : "Connected · " + name);
        toggleClass(connectionPill, "pill-alert", connectionLost);
        playerTitle.setText(name + " · You");
        toggleClass(playerPanel, "active-player", true);

        //hidden until the server accepts the wager
        show(cardRow, !betting);
        show(cardsHint, betting);
        List<String> mine = state.getPlayerCards();
        for (int i = 0; i < 3; i++) {
            playerCards[i].setImage(i < mine.size() ? CardImages.forCode(mine.get(i)) : null);
        }

        //which actions are available in this phase
        show(playButton, !betting);
        show(foldButton, !betting);
        show(submitButton, betting);
        show(clearButton, betting);
        playButton.setDisable(!deciding || idle);
        foldButton.setDisable(!deciding || idle);
        submitButton.setDisable(!betting || idle);
        clearButton.setDisable(!betting || idle);
        anteField.setDisable(!betting || idle);
        pairPlusField.setDisable(!betting || idle);
        if (!betting) {
            anteField.setText(String.valueOf(state.getAnte()));
            pairPlusField.setText(String.valueOf(state.getPairPlus()));
        } else if (state.getCarriedAnte() > 0) {          // an Ante carried over from the last round
            anteField.setText(String.valueOf(state.getCarriedAnte()));
            anteField.setDisable(true);
        }

        // status panel
        if (connectionLost) {
            statusTitle.setText("Game paused");
            statusPhase.setText("Last phase · " + (betting ? "Wagering" : "Play / Fold"));
            statusNext.setText("Reconnect to start a new session.");
        } else if (betting) {
            statusTitle.setText(errorInBetting ? "Invalid wager" : "Place your wager");
            statusPhase.setText("Phase · Wagering");
            statusNext.setText(errorInBetting
                    ? "Next: fix the amount, then submit again."
                    : "Next: enter an Ante and an optional Pair Plus, then Submit wager.");
        } else {
            statusTitle.setText(name + "'s turn");
            statusPhase.setText("Phase · Play / Fold");
            statusNext.setText("Next: choose Play or Fold.");
        }
        winningsValue.setText("$0");
        wagerValue.setText("$" + (state.getAnte() + state.getPairPlus()));
        balanceValue.setText(money(state.getTotalWinnings()));
        show(reconnectButton, connectionLost);

        //message panel
        messageCaption.setText(connectionLost ? "CONNECTION MESSAGE"
                : errorInBetting ? "SERVER MESSAGE · WAGER REJECTED" : "SERVER MESSAGE");
        messageText.setText(connectionLost ? lostMessage : message);
        toggleClass(messagePanel, "message-alert", connectionLost || messageIsError);
        toggleClass(anteBox, "bad-field", errorInBetting && message.startsWith("Ante"));
        toggleClass(pairPlusBox, "bad-field", errorInBetting && message.startsWith("Pair"));
    }

    private void showScreen(String file, String title) {
        try {
            ClientApp.showScreen(file, title);
        } catch (Exception e) {
            message = "Could not open the next screen.";
            messageIsError = true;
            refresh();
        }
    }

    private void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void toggleClass(Node node, String styleClass, boolean on) {
        node.getStyleClass().remove(styleClass);
        if (on) {
            node.getStyleClass().add(styleClass);
        }
    }

    private String money(int amount) {
        return amount < 0 ? "-$" + (-amount) : "$" + amount;
    }
}