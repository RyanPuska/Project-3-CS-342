package edu.uic.cs342.client;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

import java.util.List;

public class ResultsController implements ClientSession.ScreenListener {
    @FXML private Label connectionPill, serverLabel, dealerInfoLabel, playerTitle, handLabel, headlineLabel;
    @FXML private Label winningsTotal, pairPlusNetLabel, anteNetLabel, balanceValue, wagerValue, noteLabel;
    @FXML private ImageView dealerCard1, dealerCard2, dealerCard3;
    @FXML private ImageView playerCard1, playerCard2, playerCard3;
    @FXML private Button newRoundButton;

    @FXML
    private void initialize() {
        ClientSession.setScreen(this);
        ClientGameState state = ClientSession.getState();
        String name = state.getPlayerName();

        showCards(new ImageView[] {dealerCard1, dealerCard2, dealerCard3}, state.getDealerCards());
        showCards(new ImageView[] {playerCard1, playerCard2, playerCard3}, state.getPlayerCards());

        dealerInfoLabel.setText("DEALER · " + state.getDealerHandName()
                + (state.isDealerQualified() ? " · Qualifies" : " · Does not qualify"));
        playerTitle.setText(name + " · You");
        handLabel.setText(state.getPlayerHandName());
        headlineLabel.setText(headline(state.getOutcome(), state.isDealerQualified(), name));

        boolean folded = state.getOutcome().equals("FOLD");
        int wager = state.getAnte() + state.getPairPlus() + (folded ? 0 : state.getAnte());
        winningsTotal.setText(signed(state.getNet()));
        pairPlusNetLabel.setText(signed(state.getPairPlusNet()));
        anteNetLabel.setText(signed(state.getAnteNet()));
        balanceValue.setText(money(state.getTotalWinnings()));
        wagerValue.setText("$" + wager);

        serverLabel.setText("Server " + state.getServerAddress());
        showConnection(state.isConnected());
    }

    @FXML
    private void handleNewRound() {
        ClientSession.getState().startNewRound();
        ClientSession.send("NEW_ROUND");
        showScreen("game.fxml", "Three Card Poker — Game");
    }

    @FXML
    private void handleDisconnect() {
        ClientSession.disconnect();
        showScreen("connection.fxml", "Three Card Poker — Connect");
    }

    @Override
    public void onUpdate(String messageType) {
        // nothing to refresh: the round result is already showing
    }

    @Override
    public void onConnectionLost() {
        showConnection(false);
    }

    private void showConnection(boolean connected) {
        connectionPill.setText(connected ? "Connected · " + ClientSession.getState().getPlayerName()
                : "Connection lost");
        toggleClass(connectionPill, "pill-alert", !connected);
        newRoundButton.setDisable(!connected);
        noteLabel.setText(connected ? "Session stays connected between rounds."
                : "Connection lost. Press Disconnect to return to the connection screen.");
    }

    private String headline(String outcome, boolean dealerQualified, String name) {
        return switch (outcome) {
            case "WIN" -> "Victory " + name + "!";
            case "LOSE" -> "Dealer wins";
            case "FOLD" -> name + " folded";
            default -> dealerQualified ? "Push: no money won or lost" : "Dealer did not qualify";
        };
    }

    private void showCards(ImageView[] views, List<String> cards) {
        for (int i = 0; i < views.length; i++) {
            views[i].setImage(i < cards.size() ? CardImages.forCode(cards.get(i)) : null);
        }
    }

    private void showScreen(String file, String title) {
        try {
            ClientApp.showScreen(file, title);
        } catch (Exception e) {
            noteLabel.setText("Could not open the next screen.");
        }
    }

    private void toggleClass(Node node, String styleClass, boolean on) {
        node.getStyleClass().remove(styleClass);
        if (on) {
            node.getStyleClass().add(styleClass);
        }
    }

    private String signed(int amount) {
        if (amount > 0) return "+$" + amount;
        if (amount < 0) return "-$" + (-amount);
        return "$0";
    }

    private String money(int amount) {
        return amount < 0 ? "-$" + (-amount) : "$" + amount;
    }
}