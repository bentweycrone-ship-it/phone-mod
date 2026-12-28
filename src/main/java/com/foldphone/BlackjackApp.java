package com.foldphone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class BlackjackApp extends App {
    private static int chips = 100;
    private final List<Integer> deck = new ArrayList<>();
    private final List<Integer> player = new ArrayList<>();
    private final List<Integer> dealer = new ArrayList<>();
    private int bet = 10;
    private boolean playing;
    private String message = "Pick a bet, then Deal";

    private static int value(List<Integer> hand) {
        int total = 0;
        int aces = 0;
        for (int card : hand) {
            int rank = card % 13;
            total += rank == 0 ? 11 : Math.min(rank + 1, 10);
            if (rank == 0) aces++;
        }
        while (total > 21 && aces-- > 0) total -= 10;
        return total;
    }

    private int take() {
        return deck.remove(deck.size() - 1);
    }

    private void deal() {
        if (chips <= 0) chips = 100;
        bet = Math.min(bet, chips);
        deck.clear();
        for (int i = 0; i < 52; i++) deck.add(i);
        Collections.shuffle(deck);
        player.clear();
        dealer.clear();
        player.add(take());
        dealer.add(take());
        player.add(take());
        dealer.add(take());
        playing = true;
        message = "Hit or Stand?";
        if (value(player) == 21 || value(dealer) == 21) finish();
    }

    private void hit() {
        player.add(take());
        if (value(player) >= 21) finish();
    }

    private void finish() {
        playing = false;
        int p = value(player);
        boolean natural = p == 21 && player.size() == 2;
        boolean dealerNatural = value(dealer) == 21 && dealer.size() == 2;
        if (p <= 21 && !natural && !dealerNatural) {
            while (value(dealer) < 17) dealer.add(take());
        }
        int d = value(dealer);
        if (p > 21) end(-bet, "Bust!");
        else if (natural && !dealerNatural) end(bet * 3 / 2, "Blackjack!");
        else if (dealerNatural && !natural) end(-bet, "Dealer blackjack");
        else if (d > 21 || p > d) end(bet, "You win!");
        else if (p < d) end(-bet, "Dealer wins");
        else end(0, "Push (tie)");
    }

    private void end(int change, String text) {
        chips += change;
        message = chips <= 0 ? text + " Out of chips" : text;
    }

    private void hand(List<Integer> cards, int top, boolean hideSecond) {
        String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        String[] suits = {"\u2660", "\u2665", "\u2666", "\u2663"};
        int step = cards.size() > 1 ? Math.min(24, (w - 30) / (cards.size() - 1)) : 24;
        for (int i = 0; i < cards.size(); i++) {
            int cx = x + 4 + i * step;
            boolean hidden = hideSecond && i == 1;
            g.fill(cx, top, cx + 22, top + 30, hidden ? 0xFF8B2635 : 0xFFF5F5F5);
            g.fill(cx, top, cx + 1, top + 30, 0xFF333333);
            if (hidden) continue;
            int card = cards.get(i);
            int suit = card / 13;
            int color = suit == 1 || suit == 2 ? 0xFFC0182B : 0xFF111111;
            g.drawString(font, ranks[card % 13], cx + 3, top + 3, color, false);
            g.drawString(font, suits[suit], cx + 8, top + 17, color, false);
        }
    }

    @Override
    protected void render() {
        g.fill(x, y, x + w, y + h, 0xFF0F5132);
        title("Chips: " + chips);
        g.drawString(font, "Dealer" + (playing || dealer.isEmpty() ? "" : " " + value(dealer)), x + 4, y + 20, 0xFFCFE8D8, false);
        hand(dealer, y + 30, playing);
        g.drawString(font, "You" + (player.isEmpty() ? "" : " " + value(player)), x + 4, y + 66, 0xFFCFE8D8, false);
        hand(player, y + 76, false);
        g.drawCenteredString(font, message, x + w / 2, y + 114, 0xFFFFD866);
        if (playing) {
            button(x + 12, y + 132, 50, 18, "Hit", 0xFF2D5FA8, this::hit);
            button(x + w - 62, y + 132, 50, 18, "Stand", 0xFF8B2635, this::finish);
        } else {
            button(x + 12, y + 132, 20, 18, "-", 0xFF4A4A55, () -> bet = Math.max(5, bet - 5));
            g.drawCenteredString(font, "Bet " + bet, x + w / 2, y + 137, 0xFFFFFFFF);
            button(x + w - 32, y + 132, 20, 18, "+", 0xFF4A4A55, () -> bet = Math.min(Math.max(5, chips), bet + 5));
            button(x + w / 2 - 30, y + 154, 60, 16, "Deal", 0xFFB8860B, this::deal);
        }
    }
}
