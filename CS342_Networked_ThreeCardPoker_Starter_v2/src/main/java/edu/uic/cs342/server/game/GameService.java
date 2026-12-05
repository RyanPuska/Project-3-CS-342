package edu.uic.cs342.server.game;

import java.util.ArrayList;

public class GameService {
    public static final int MAX_BET = 25;
    public static final int MIN_BET = 5;
    private final Dealer dealer;
    private final Player player;
    private boolean decided;
    private int carriedAnte;
    private int lastResult;
    private int lastPairPlusResult;
    private int lastAnteResult;
    private String lastOutcome = "";

    public enum Phase {BETTING, PLAY_FOLD, DEALER_REVEAL, ROUND_OVER}

    private Phase phase = Phase.BETTING;

    public GameService() {
        this.dealer = new Dealer();
        this.player = new Player();
    }

    public GameService(Dealer dealer, Player player) {
        this.dealer = dealer;
        this.player = player;
    }

    public Dealer getDealer() { return dealer; }
    public Player getPlayer() { return player; }
    public int getCarriedAnte() { return carriedAnte; }
    public Phase getPhase() { return phase; }

    public void placeWagers(int ante, int pairPlus) {
        if (phase != Phase.BETTING) {
            throw new IllegalStateException("Wagers can only be placed before the cards are dealt.");
        }
        int anteToUse = (carriedAnte > 0) ? carriedAnte : ante;
        if (anteToUse < MIN_BET || anteToUse > MAX_BET) {
            throw new IllegalArgumentException("Ante must be between " + MIN_BET + " and " + MAX_BET);
        }
        if (pairPlus != 0 && (pairPlus < MIN_BET || pairPlus > MAX_BET)) {
            throw new IllegalArgumentException("Pair Plus must be 0 or between " + MIN_BET + " and " + MAX_BET);
        }
        carriedAnte = 0;                 // only used up once the wager is accepted
        player.setPairPlusBet(pairPlus);
        player.setAnteBet(anteToUse);
    }

    public void deal() {
        if (phase != Phase.BETTING || player.getAnteBet() == 0) {
            throw new IllegalStateException("Place a wager before the cards are dealt.");
        }
        dealer.newDeck();
        player.setHand(dealer.dealHand());
        dealer.setHand(dealer.dealHand());
        phase = Phase.PLAY_FOLD;
    }

    public void storePlayerDecision(boolean play) {
        if (phase != Phase.PLAY_FOLD) {
            throw new IllegalStateException("Play or Fold is only allowed after the cards are dealt.");
        }
        player.setPlayBet(play ? player.getAnteBet() : 0);
        decided = true;
        phase = Phase.DEALER_REVEAL;
    }

    public boolean hasFolded() {
        return decided && player.getPlayBet() == 0;
    }

    public ArrayList<Card> showDealerHand() {
        return dealer.getHand();
    }

    // Works out the round once; adds the result to the player's winnings
    public int playerResult() {
        if (phase != Phase.DEALER_REVEAL) {
            throw new IllegalStateException("The round is not ready for results.");
        }
        lastResult = roundResult();
        player.addWinnings(lastResult);
        phase = Phase.ROUND_OVER;
        return lastResult;
    }

    private int roundResult() {
        int ante = player.getAnteBet();
        int pairPlus = player.getPairPlusBet();
        int play = player.getPlayBet();
        lastPairPlusResult = 0;
        lastAnteResult = 0;

        if (hasFolded()) {
            lastOutcome = "FOLD";
            lastPairPlusResult = -pairPlus;
            lastAnteResult = -ante;
            return lastPairPlusResult + lastAnteResult;
        }
        if (pairPlus > 0) {
            int playerWin = ThreeCardLogic.evalPPWinnings(player.getHand(), pairPlus);
            lastPairPlusResult = (playerWin > 0) ? playerWin : -pairPlus;
        }
        if (!ThreeCardLogic.dealerQualifies(dealer.getHand())) {
            carriedAnte = ante;
            lastOutcome = "PUSH";
        } else {
            int winner = ThreeCardLogic.compareHands(dealer.getHand(), player.getHand());
            if (winner == 2) {
                lastOutcome = "WIN";
                lastAnteResult = ante + play;
            } else if (winner == 1) {
                lastOutcome = "LOSE";
                lastAnteResult = -(ante + play);
            } else {
                lastOutcome = "PUSH";
            }
        }
        return lastPairPlusResult + lastAnteResult;
    }

    public void nextRound() {
        if (phase != Phase.ROUND_OVER) {
            throw new IllegalStateException("Finish the current round first.");
        }
        player.resetForNewRound();
        dealer.setHand(new ArrayList<>());
        decided = false;
        phase = Phase.BETTING;
    }

    public ArrayList<Card> getPlayerHand() { return player.getHand(); }
    public int getTotalWinnings() { return player.getTotalWinnings(); }
    public int getLastResult() { return lastResult; }
    public int getLastPairPlusResult() { return lastPairPlusResult; }
    public int getLastAnteResult() { return lastAnteResult; }
    public String getLastOutcome() { return lastOutcome; }
    public boolean dealerQualified() { return ThreeCardLogic.dealerQualifies(dealer.getHand()); }
    public String playerHandName() { return ThreeCardLogic.handName(player.getHand()); }
    public String dealerHandName() { return ThreeCardLogic.handName(dealer.getHand()); }
}