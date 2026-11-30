package dev.ultreon.controllerx.api.input.keyboard.keyboard;

public class KeyboardLayout {
    private static final char EMPTY = '\0';

    private final char[][] lower;
    private final char[][] upper;
    private final char[][] alt;
    private final char[][] altUpper;

    public KeyboardLayout(char[][] lower, char[][] upper) {
        this(lower, upper, null, null);
    }

    public KeyboardLayout(char[][] lower, char[][] upper, char[][] alt, char[][] altUpper) {
        this.lower = lower;
        this.upper = upper;
        this.alt = alt;
        this.altUpper = altUpper;
    }

    public char getChar(int x, int y, boolean shift, boolean caps, boolean altGr) {
        char base = at(lower, x, y);
        if (base == EMPTY) return EMPTY;

        if (altGr) {
            if (shift) {
                char altShiftChar = at(altUpper, x, y);
                if (altShiftChar != EMPTY) return altShiftChar;
            }

            char altChar = at(alt, x, y);
            if (altChar != EMPTY) return altChar;
        }

        if (shift) {
            char shifted = at(upper, x, y);
            if (caps && Character.isLetter(base)) {
                return Character.toLowerCase(shifted == EMPTY ? base : shifted);
            }
            return shifted == EMPTY ? base : shifted;
        }

        if (caps && Character.isLetter(base)) {
            return Character.toUpperCase(base);
        }

        return base;
    }

    public char getChar(int x, int y, boolean shift) {
        return getChar(x, y, shift, false, false);
    }

    public char getChar(int x, int y) {
        return getChar(x, y, false, false, false);
    }

    public char[][] getLayout(boolean shift, boolean caps, boolean altGr) {
        char[][] layout = new char[lower.length][];

        for (int row = 0; row < lower.length; row++) {
            int length = Math.max(length(lower, row), Math.max(length(upper, row),
                    Math.max(length(alt, row), length(altUpper, row))));
            layout[row] = new char[length];

            for (int col = 0; col < length; col++) {
                layout[row][col] = getChar(row, col, shift, caps, altGr);
            }
        }

        return layout;
    }

    public char[][] getLayout(boolean shift) {
        return getLayout(shift, false, false);
    }

    private static char at(char[][] layer, int row, int col) {
        if (layer == null || row < 0 || row >= layer.length || layer[row] == null
                || col < 0 || col >= layer[row].length) return EMPTY;

        return layer[row][col];
    }

    private static int length(char[][] layer, int row) {
        if (layer == null || row < 0 || row >= layer.length || layer[row] == null) return 0;
        return layer[row].length;
    }
}
