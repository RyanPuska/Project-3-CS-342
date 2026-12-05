package edu.uic.cs342.client;

import javafx.scene.image.Image;

import java.io.InputStream;

public class CardImages {
    private static final String FOLDER = "/edu/uic/cs342/client/images/PNG-cards-1.3/";
    private static final String BACK = "/edu/uic/cs342/client/images/card_back.png";

    // code looks like "14S" or "5H" (value then suit letter)
    public static Image forCode(String code) {
        try {
            int value = Integer.parseInt(code.substring(0, code.length() - 1));
            char suit = code.charAt(code.length() - 1);
            return load(FOLDER + valueName(value) + "_of_" + suitName(suit) + ".png");
        } catch (RuntimeException e) {
            return back();              // malformed card text: show a card back
        }
    }

    public static Image back() {
        return load(BACK);
    }

    private static Image load(String path) {
        InputStream stream = CardImages.class.getResourceAsStream(path);
        if (stream == null) {
            throw new IllegalStateException("Missing image: " + path);
        }
        return new Image(stream);
    }

    private static String valueName(int value) {
        if (value == 11) return "jack";
        if (value == 12) return "queen";
        if (value == 13) return "king";
        if (value == 14) return "ace";
        return String.valueOf(value);
    }

    private static String suitName(char suit) {
        if (suit == 'C') return "clubs";
        if (suit == 'D') return "diamonds";
        if (suit == 'H') return "hearts";
        return "spades";
    }
}