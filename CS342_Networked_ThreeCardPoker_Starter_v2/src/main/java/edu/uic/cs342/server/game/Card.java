package edu.uic.cs342.server.game;

public class Card {
    private final char suit;
    private final int value;

    public char getSuit()
    {
        return suit;
    }
    public int getValue()
    {
        return value;
    }

    public Card(char suit, int value)
    {
        this.suit = suit;
        this.value = value;
    }

    @Override
    public String toString()
    {
        return value + "" + suit;
    }
}
