package edu.uic.cs342.server.game;
import java.util.ArrayList;

public class Dealer {
    private final Deck deck = new Deck();
    private ArrayList<Card> hand = new ArrayList<>();

    public ArrayList<Card> getHand()
    {
        return hand;
    }
    public void setHand(ArrayList<Card> hand)
    {
        this.hand = hand;
    }

    public Dealer()
    {
        deck.shuffle();
    }
    //deals three cards from the deck
    public ArrayList<Card> dealHand() {
        if(deck.size() < 3)
        {
            newDeck();
        }
        ArrayList<Card> newHand = new ArrayList<>();
        for(int i = 0; i < 3; i++)
        {
            newHand.add(deck.deal());
        }
        return newHand;
    }

    public void newDeck()
    {
        deck.reset();
        deck.shuffle();
    }

    public int cardsLeft()
    {
        return deck.size();
    }

}
