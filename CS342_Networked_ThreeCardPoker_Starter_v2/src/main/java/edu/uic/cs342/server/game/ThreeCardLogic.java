package edu.uic.cs342.server.game;
import java.util.ArrayList;
import java.util.Arrays;

public class ThreeCardLogic {
    public static final int HIGH_CARD = 0;
    public static final int STRAIGHT_FLUSH = 1;
    public static final int THREE_OF_A_KIND = 2;
    public static final int STRAIGHT = 3;
    public static final int FLUSH = 4;
    public static final int PAIR = 5;

    public static int evalHand(ArrayList<Card> hand)
    {
        int[] v = sortedValues(hand);
        boolean flush = isFlush(hand);
        boolean straight = isStraight(v);

        if(straight && flush)
        {
            return STRAIGHT_FLUSH;
        }
        else if(v[0] == v[2])
        {
            return THREE_OF_A_KIND;
        }
        else if(straight)
        {
            return STRAIGHT;
        }
        else if(flush)
        {
            return FLUSH;
        }
        else if(v[0] == v[1] || v[1] == v[2])
        {
            return PAIR;
        }
        else
        {
            return HIGH_CARD;
        }
    }

    public static String handName(ArrayList<Card> hand)
    {
        int rank = evalHand(hand);
        if (rank == STRAIGHT_FLUSH) {
            return "Straight Flush";
        } else if (rank == THREE_OF_A_KIND) {
            return "Three of a Kind";
        } else if (rank == STRAIGHT) {
            return "Straight";
        } else if (rank == FLUSH) {
            return "Flush";
        } else if (rank == PAIR) {
            return "Pair";
        } else {
            return "High Card";
        }
    }

    //returns amount won on pair plus bet
    public static int evalPPWinnings(ArrayList<Card> hand, int bet)
    {
        int rank = evalHand(hand);
        if(rank == STRAIGHT_FLUSH)
        {
            return bet * 40;
        }else if(rank == THREE_OF_A_KIND)
        {
            return bet * 30;
        }
        else if(rank == STRAIGHT)
        {
            return bet * 6;
        }
        else if(rank == FLUSH)
        {
            return bet * 3;
        }
        else if(rank == PAIR)
        {
            return bet * 1;
        }
        else
        {
            return 0;
        }
    }

    public static int compareHands(ArrayList<Card> dealer, ArrayList<Card> player)
    {
        int dealerRank = evalHand(dealer);
        int playerRank = evalHand(player);

        //The better hand wins
        if(power(dealerRank) < power(playerRank))
        {
            return 1;
        }
        else if(power(dealerRank) > power(playerRank))
        {
            return 2;
        }

        int[] tieDeal = tieBreakValues(dealer, dealerRank);
        int[] tiePlay = tieBreakValues(player, playerRank);
        for(int i = 0; i < tieDeal.length; i++)
        {
            if(tieDeal[i] > tiePlay[i])
            {
                return 1;
            }
            else if (tieDeal[i] < tiePlay[i])
            {
                return 2;
            }
        }
        return 0;
    }

    //dealer needs a pair or better, or a queen high or better
    public static boolean dealerQualifies(ArrayList<Card> hand)
    {
        int[] v = sortedValues(hand);
        return evalHand(hand) != HIGH_CARD || v[2] >= 12;
    }

    //card values from lowest to highest
    private static int[] sortedValues(ArrayList<Card> hand)
    {
        int[] v = {hand.get(0).getValue(), hand.get(1).getValue(), hand.get(2).getValue()};
        Arrays.sort(v);
        return v;
    }

    private static boolean isFlush(ArrayList<Card> hand)
    {
        char suit = hand.get(0).getSuit();
        return hand.get(1).getSuit() == suit && hand.get(2).getSuit() == suit;
    }

    //v is sorted lowest to highest, A,2,3 also counts as straight
    private static boolean isStraight(int[] v)
    {
        boolean normal = (v[1] == v[0] + 1) && (v[2] == v[1] + 1);
        boolean aceLow = (v[0] == 2 && v[1] == 3 && v[2] == 14);
        return normal || aceLow;
    }

    private static int power(int rank)
    {
        if(rank == HIGH_CARD)
        {
            return 6;
        }
        return rank;
    }

    private static int[] tieBreakValues(ArrayList<Card> hand, int rank)
    {
        int[] v = sortedValues(hand);
        int low = v[0];
        int middle = v[1];
        int high = v[2];

        if(rank == PAIR)
        {
            if(low == middle)
            {
                return new int[] {low, high};
            }
            else
            {
                return new int[] {middle, low};
            }
        }
        if((rank == STRAIGHT || rank == STRAIGHT_FLUSH) && high == 14 && low == 2)
        {
            return new int[] {3};
        }
        return new int[] {high, middle, low};
    }
}
