package com.mycompany.batakgamebackk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Dealer {

    private final List<Card> deck = new ArrayList<>();
    private final List<Card> buriedCards = new ArrayList<>();
    private final List<Card> player1Hand = new ArrayList<>();
    private final List<Card> player2Hand = new ArrayList<>();
    private final List<Card> player3Hand = new ArrayList<>();

    private void initializeDeck() {
        deck.clear();
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                deck.add(new Card(suit, rank));
            }
        }
    }

    private void resetHands() {
        buriedCards.clear();
        player1Hand.clear();
        player2Hand.clear();
        player3Hand.clear();
    }

    public void shuffleDeck() {
        Collections.shuffle(deck);
    }

    public void dealCards() {
        resetHands();
        initializeDeck();
        shuffleDeck();

        for (int i = 0; i < 4; i++) buriedCards.add(deck.remove(0));

        int playerIndex = 0;
while (!deck.isEmpty()) {
    Card c = deck.remove(0);
    switch (playerIndex) {
        case 0:
            player1Hand.add(c);
            break;
        case 1:
            player2Hand.add(c);
            break;
        case 2:
            player3Hand.add(c);
            break;
        default:
            break;
    }
    playerIndex = (playerIndex + 1) % 3;
}

    }

    public List<Card> getBuriedCards() { return buriedCards; }
    public List<Card> getPlayer1Hand() { return player1Hand; }
    public List<Card> getPlayer2Hand() { return player2Hand; }
    public List<Card> getPlayer3Hand() { return player3Hand; }
}
