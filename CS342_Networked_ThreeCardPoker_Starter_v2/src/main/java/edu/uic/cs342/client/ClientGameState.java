package edu.uic.cs342.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClientGameState {
    private boolean connected;
    private int clientId;
    private String playerName = "";
    private String phase = "Betting";
    private List<String> playerCards = new ArrayList<>();
    private List<String> dealerCards = new ArrayList<>();
    private String playerHandName = "";
    private String dealerHandName = "";
    private boolean dealerQualified;
    private String outcome = "";
    private int net;
    private int totalWinnings;
    private String lastError = "";
    private String serverAddress = "";
    private int ante;
    private int pairPlus;
    private int carriedAnte;
    private int pairPlusNet;
    private int anteNet;

    public String apply(String message) {
        String[] p = message.split("\\|", -1);
        String type = p[0];
        try {
            switch (type) {
                case "WELCOME" -> { clientId = Integer.parseInt(p[1]); connected = true; startNewRound(); totalWinnings = 0; net = 0; }
                case "CARDS" -> { playerCards = cards(p[1]); dealerCards = new ArrayList<>(); outcome = ""; }
                case "STATE" -> { phase = p[1]; totalWinnings = Integer.parseInt(p[2]); carriedAnte = (p.length > 3) ? Integer.parseInt(p[3]) : 0; }
                case "RESULT" -> {
                    dealerCards = cards(p[1]);
                    dealerHandName = p[2];
                    dealerQualified = Boolean.parseBoolean(p[3]);
                    playerHandName = p[4];
                    outcome = p[5];
                    net = Integer.parseInt(p[6]);
                    totalWinnings = Integer.parseInt(p[7]);
                    pairPlusNet = Integer.parseInt(p[8]);
                    anteNet = Integer.parseInt(p[9]);
                    phase = "ROUND_OVER";
                }
                case "ERROR" -> lastError = p.length > 1 ? p[1] : "Unknown error";
                case "GOODBYE" -> connected = false;
                default -> { }
            }
        } catch (RuntimeException e) {
            lastError = "Bad message from server";
            type = "ERROR";
        }
        return type;
    }

    private List<String> cards(String text) {
        List<String> list = new ArrayList<>();
        if (!text.isEmpty()) {
            list.addAll(Arrays.asList(text.split(",")));
        }
        return list;
    }

    public boolean isConnected() { return connected; }
    public void setConnected(boolean connected) { this.connected = connected; }
    public int getClientId() { return clientId; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }
    public String getPhase() { return phase; }
    public List<String> getPlayerCards() { return playerCards; }
    public List<String> getDealerCards() { return dealerCards; }
    public String getPlayerHandName() { return playerHandName; }
    public String getDealerHandName() { return dealerHandName; }
    public boolean isDealerQualified() { return dealerQualified; }
    public String getOutcome() { return outcome; }
    public int getNet() { return net; }
    public int getTotalWinnings() { return totalWinnings; }
    public String getLastError() { return lastError; }
    public String getServerAddress() { return serverAddress; }
    public void setServerAddress(String serverAddress) { this.serverAddress = serverAddress; }
    public int getAnte() { return ante; }
    public int getPairPlus() { return pairPlus; }
    public void setBets(int ante, int pairPlus) { this.ante = ante; this.pairPlus = pairPlus; }
    public int getCarriedAnte() { return carriedAnte; }
    public int getPairPlusNet() { return pairPlusNet; }
    public int getAnteNet() { return anteNet; }
    public void startNewRound() {
        phase = "BETTING";
        playerCards = new ArrayList<>();
        dealerCards = new ArrayList<>();
        outcome = "";
    }
}