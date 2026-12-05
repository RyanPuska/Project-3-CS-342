package edu.uic.cs342.server.game;
import java.util.ArrayList;
import java.util.Collections;


public class Deck {

    private final ArrayList<Card> cards = new ArrayList<>();

    public Deck()
    {
        reset();
    }

    //rebuilds a full card deck
    public void reset()
    {
        cards.clear();
        char[] suits = {'D', 'H', 'S', 'C'};
        for(char suit : suits)
        {
            for(int value = 2; value <= 14; value++)
            {
                cards.add(new Card(suit, value));
            }
        }
    }

    public void shuffle()
    {

        Collections.shuffle(cards);
    }

    public Card deal()
    {

        return cards.removeLast();
    }

    public int size()
    {

        return cards.size();
    }
}
