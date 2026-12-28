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
    private String message = "Pick a bet";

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
            int cx = x + (w - (step * (cards.size() - 1) + 22)) / 2 + i * step;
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
    int background() {
        return 0xFF0F5132;
    }

    @Override
    protected void render() {
        title("Chips: " + chips);
        int mid = x + w / 2;
        g.drawCenteredString(font, "Dealer" + (playing || dealer.isEmpty() ? "" : " " + value(dealer)), mid, y + 22, 0xFFCFE8D8);
        hand(dealer, y + 32, playing);
        g.drawCenteredString(font, "You" + (player.isEmpty() ? "" : " " + value(player)), mid, y + 68, 0xFFCFE8D8);
        hand(player, y + 78, false);
        g.drawCenteredString(font, message, mid, y + 114, 0xFFFFD866);
        if (playing) {
            button(mid - 50, y + 132, 46, 18, "Hit", 0xFF2D5FA8, this::hit);
            button(mid + 4, y + 132, 46, 18, "Stand", 0xFF8B2635, this::finish);
        } else {
            button(mid - 46, y + 132, 20, 18, "-", 0xFF4A4A55, () -> bet = Math.max(5, bet - 5));
            g.drawCenteredString(font, "Bet " + bet, mid, y + 137, 0xFFFFFFFF);
            button(mid + 26, y + 132, 20, 18, "+", 0xFF4A4A55, () -> bet = Math.min(Math.max(5, chips), bet + 5));
            button(mid - 30, y + 156, 60, 18, "Deal", 0xFFB8860B, this::deal);
        }
    }
}
