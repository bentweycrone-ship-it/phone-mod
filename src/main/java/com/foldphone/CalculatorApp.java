package com.foldphone;

class CalculatorApp extends App {
    private static final String KEYS = "789/456*123-C0=+";
    private String entry = "0";
    private double total;
    private char op = ' ';
    private boolean fresh = true;

    private void type(char key) {
        if (Character.isDigit(key)) {
            entry = fresh || entry.equals("0") ? String.valueOf(key) : entry.length() < 10 ? entry + key : entry;
            fresh = false;
        } else if (key == 'C') {
            entry = "0";
            total = 0;
            op = ' ';
            fresh = true;
        } else {
            if (!fresh || op == ' ') apply();
            op = key == '=' ? ' ' : key;
            fresh = true;
        }
    }

    private void apply() {
        double value = entry.equals("Error") ? 0 : Double.parseDouble(entry);
        total = switch (op) {
            case '+' -> total + value;
            case '-' -> total - value;
            case '*' -> total * value;
            case '/' -> total / value;
            default -> value;
        };
        if (!Double.isFinite(total)) {
            entry = "Error";
            total = 0;
        } else if (total == Math.rint(total) && Math.abs(total) < 1e12) {
            entry = Long.toString((long) total);
        } else {
            entry = String.format(java.util.Locale.ROOT, "%.8g", total);
        }
    }

    @Override
    int columns() {
        return 4;
    }

    @Override
    protected void render() {
        title("Calculator");
        int first = x + (w - 102) / 2;
        card(first, y + 26, 102, 28);
        big(entry, first + 51, y + 34, 1.4f, 0xFFFFFFFF);
        for (int i = 0; i < KEYS.length(); i++) {
            char key = KEYS.charAt(i);
            String label = key == '*' ? "x" : String.valueOf(key);
            int color = Character.isDigit(key) ? 0xFF3A3F4D : key == 'C' ? 0xFF8B2635 : 0xFFF2922E;
            button(first + (i % 4) * 26, y + 60 + (i / 4) * 26, 24, 24, label, color, () -> type(key));
        }
    }
}
