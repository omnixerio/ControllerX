package dev.ultreon.controllerx.gui.widget;

import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.api.input.InputType;
import net.minecraft.client.gui.Font;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public class Keycap extends Button {

    public static final int KC_LMETA = 0xff1e;
    public static final int KC_LALT = 0xff1c;
    public static final int KC_LSHIFT = 0xff1d;
    public static final int KC_LCTRL = 0xff1b;
    public static final int KC_ESC = 0x001b;
    public static final int KC_RCTRL = 0xff1f;
    public static final int KC_RSHIFT = 0xff20;
    public static final int KC_ALT_GR = 0xff21;
    public static final int KC_RMETA = 0xff22;
    public static final int KC_LEFT = 0x0003;
    public static final int KC_RIGHT = 0x0004;
    public static final int KC_UP = 0x0005;
    public static final int KC_DOWN = 0x0006;
    public static final int KC_SCROLLOCK = 0x0002;
    public static final int KC_NUMLOCK = 0x0001;
    public static final char KC_CAPSLOCK = '\f';
    public static final char KC_TAB = '\t';
    public static final char KC_BACKSPACE = '\b';
    public static final int KC_F1 = 0xff23;
    public static final int KC_F2 = 0xff24;
    public static final int KC_F24 = 0xff3a;
    public static final int KC_F23 = 0xff39;
    public static final int KC_F22 = 0xff38;
    public static final int KC_F3 = 0xff25;
    public static final int KC_F4 = 0xff26;
    public static final int KC_F5 = 0xff27;
    public static final int KC_F6 = 0xff28;
    public static final int KC_F7 = 0xff29;
    public static final int KC_F8 = 0xff2a;
    public static final int KC_F9 = 0xff2b;
    public static final int KC_F10 = 0xff2c;
    public static final int KC_F11 = 0xff2d;
    public static final int KC_F12 = 0xff2e;
    public static final int KC_F13 = 0xff2f;
    public static final int KC_F14 = 0xff30;
    public static final int KC_F15 = 0xff31;
    public static final int KC_F16 = 0xff32;
    public static final int KC_F17 = 0xff33;
    public static final int KC_F18 = 0xff34;
    public static final int KC_F19 = 0xff35;
    public static final int KC_F20 = 0xff36;
    public static final int KC_F21 = 0xff37;

    private static final Identifier TEXTURE = ControllerX.res("keycap");
    private static final Identifier TEXTURE_SEL = ControllerX.res("keycap_sel");

    private Key key;
    private char character;
    private final int row;
    private final int column;
    private boolean modifierActive;
    private boolean pressed;

    public Keycap(int x, int y, Key key, Button.OnPress onPress) {
        this(x, y, -1, -1, '\0', key, key.toString(), onPress);
    }

    public Keycap(int x, int y, int row, int column, char character, Button.OnPress onPress) {
        this(x, y, row, column, character, Key.byChar(character), label(character), onPress);
    }

    private Keycap(int x, int y, int row, int column, char character, Key key, String label, Button.OnPress onPress) {
        super(x, y, Math.max(Keycap.width(character) + 4, key != null ? Keycap.width(character) : 16),
                key != null ? key.height() : 16, Component.literal(label).withoutShadow(), onPress, _ -> Component.empty());

        this.key = key;
        this.character = character;
        this.row = row;
        this.column = column;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {

        if (this.isValidClickButton(event.buttonInfo())) {
            boolean isMouseOver = this.isMouseOver(event.x(), event.y());
            if (isMouseOver) {
                pressed = true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        pressed = false;

        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isSelection()) {
            pressed = true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        pressed = false;

        return super.keyReleased(event);
    }

    public boolean isPressed() {
        return pressed;
    }

    public void setPressed(boolean pressed) {
        this.pressed = pressed;
    }

    public Key key() {
        return key;
    }

    public char character() {
        return character;
    }

    public int row() {
        return row;
    }

    public int column() {
        return column;
    }

    public boolean isModifierActive() {
        return modifierActive;
    }

    public void setModifierActive(boolean modifierActive) {
        this.modifierActive = modifierActive;
    }

    /**
     * Updates the key this cap represents without replacing the widget.
     */
    public void setCharacter(char character) {
        this.character = character;
        this.key = Key.byChar(character);

        this.setMessage(Component.literal(label(character)).withoutShadow());
        this.setWidth(Math.max(Keycap.width(character) + 4, key != null ? Keycap.width(character) : 16));
        this.setHeight(key != null ? key.height() : 16);
    }

    private static String label(char c) {
        if (c == '\0') return "";

        Key key = Key.byChar(c);
        return key != null && key.toString().length() != 1 ? key.toString() : String.valueOf(c);
    }

    public static int width(char c) {
        if (c == KC_LSHIFT) return 44;
        if (c == KC_RSHIFT) return 44;
        if (c == KC_TAB) return 28;
        if (c == KC_CAPSLOCK) return 34;
        if (c == KC_BACKSPACE) return 28;
        if (c == KC_LMETA) return 28;
        if (c == KC_RMETA) return 28;
        if (c == KC_LCTRL) return 28;
        if (c == KC_RCTRL) return 28;
        if (c == KC_LALT) return 28;
        if (c == KC_ALT_GR) return 28;
        if (c == ' ') return 110;

        return Math.max(Minecraft.getInstance().font.width(label(c)) + 4, 16);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        boolean state = ControllerX.get().getInputType() == InputType.TOUCHSCREEN
                ? pressed
                : isFocused();
        boolean sel = state || modifierActive;
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, sel ? TEXTURE_SEL : TEXTURE, getX(), getY(), getWidth(), getHeight(), alpha);

        Font font = Minecraft.getInstance().font;
        FormattedCharSequence label = FormattedCharSequence.forward(label(character), Style.EMPTY);
        int textColor = sel ? 0xff707485 : 0xffffffff;
        gfx.text(font, label, getX() + getWidth() / 2 - font.width(label) / 2, getY() + 3, textColor, false);
    }

    public enum Key {
        A, B, C, D, E, F, G, H, I, J, K, L, M, N, O, P, Q, R, S, T, U, V, W, X, Y, Z,
        COMMA, PERIOD, MINUS, EQUALS, COLON, SEMI, TILDE, QUESTION, EXCLAMATION, AT, HASH, UNDERSCORE,
        QUOTE, APOSTROPHE, BACKSLASH, PIPE, EURO, POUND, YEN, TIMES, DIVIDE,
        AMPER, DOLLAR, PERCENT, CIRCUMFLEX, CARET, LEFT_ARROW, RIGHT_ARROW, UP_ARROW, DOWN_ARROW,
        F1, F2, F3, F4, F5, F6, F7, F8, F9, F10, F11, F12,
        F13, F14, F15, F16, F17, F18, F19, F20, F21, F22, F23, F24,
        KEY_1, KEY_2, KEY_3, KEY_4, KEY_5, KEY_6, KEY_7, KEY_8, KEY_9, KEY_0,
        LEFT_PAREN, RIGHT_PAREN, LEFT_BRACKET, RIGHT_BRACKET, LEFT_BRACE, RIGHT_BRACE,
        LEFT_SHIFT, RIGHT_SHIFT, LEFT_CONTROL, RIGHT_CONTROL, LEFT_ALT, RIGHT_ALT, ALT_GR, LEFT_META, RIGHT_META,
        SPACE, BACKSPACE, CAPS_LOCK, ESCAPE, NUM_LOCK, SCROLL_LOCK, TAB, ENTER;

        public static Key byChar(char c) {
            switch (c) {
                case 'a' -> {
                    return A;
                }
                case 'b' -> {
                    return B;
                }
                case 'c' -> {
                    return C;
                }
                case 'd' -> {
                    return D;
                }
                case 'e' -> {
                    return E;
                }
                case 'f' -> {
                    return F;
                }
                case 'g' -> {
                    return G;
                }
                case 'h' -> {
                    return H;
                }
                case 'i' -> {
                    return I;
                }
                case 'j' -> {
                    return J;
                }
                case 'k' -> {
                    return K;
                }
                case 'l' -> {
                    return L;
                }
                case 'm' -> {
                    return M;
                }
                case 'n' -> {
                    return N;
                }
                case 'o' -> {
                    return O;
                }
                case 'p' -> {
                    return P;
                }
                case 'q' -> {
                    return Q;
                }
                case 'r' -> {
                    return R;
                }
                case 's' -> {
                    return S;
                }
                case 't' -> {
                    return T;
                }
                case 'u' -> {
                    return U;
                }
                case 'v' -> {
                    return V;
                }
                case 'w' -> {
                    return W;
                }
                case 'x' -> {
                    return X;
                }
                case 'y' -> {
                    return Y;
                }
                case 'z' -> {
                    return Z;
                }
                case ',' -> {
                    return COMMA;
                }
                case '.' -> {
                    return PERIOD;
                }
                case '-' -> {
                    return MINUS;
                }
                case '=' -> {
                    return EQUALS;
                }
                case ':' -> {
                    return COLON;
                }
                case ';' -> {
                    return SEMI;
                }
                case '~' -> {
                    return TILDE;
                }
                case '?' -> {
                    return QUESTION;
                }
                case '!' -> {
                    return EXCLAMATION;
                }
                case '@' -> {
                    return AT;
                }
                case '#' -> {
                    return HASH;
                }
                case '_' -> {
                    return UNDERSCORE;
                }
                case '\'' -> {
                    return APOSTROPHE;
                }
                case '\\' -> {
                    return BACKSLASH;
                }
                case '|' -> {
                    return PIPE;
                }
                case '€' -> {
                    return EURO;
                }
                case '£' -> {
                    return POUND;
                }
                case '¥' -> {
                    return YEN;
                }
                case '×' -> {
                    return TIMES;
                }
                case '÷' -> {
                    return DIVIDE;
                }
                case '&' -> {
                    return AMPER;
                }
                case '$' -> {
                    return DOLLAR;
                }
                case '%' -> {
                    return PERCENT;
                }
                case '^' -> {
                    return CIRCUMFLEX;
                }
                case '1' -> {
                    return KEY_1;
                }
                case '2' -> {
                    return KEY_2;
                }
                case '3' -> {
                    return KEY_3;
                }
                case '4' -> {
                    return KEY_4;
                }
                case '5' -> {
                    return KEY_5;
                }
                case '6' -> {
                    return KEY_6;
                }
                case '7' -> {
                    return KEY_7;
                }
                case '8' -> {
                    return KEY_8;
                }
                case '9' -> {
                    return KEY_9;
                }
                case '0' -> {
                    return KEY_0;
                }
                case '(' -> {
                    return LEFT_PAREN;
                }
                case ')' -> {
                    return RIGHT_PAREN;
                }
                case '[' -> {
                    return LEFT_BRACKET;
                }
                case ']' -> {
                    return RIGHT_BRACKET;
                }
                case '{' -> {
                    return LEFT_BRACE;
                }
                case '}' -> {
                    return RIGHT_BRACE;
                }
                case ' ' -> {
                    return SPACE;
                }
                case KC_BACKSPACE -> {
                    return BACKSPACE;
                }
                case KC_TAB -> {
                    return TAB;
                }
                case '\n', '\r' -> {
                    return ENTER;
                }

                // Lock keys
                case KC_CAPSLOCK -> {
                    return CAPS_LOCK;
                }
                case KC_SCROLLOCK -> {
                    return SCROLL_LOCK;
                }
                case KC_NUMLOCK -> {
                    return NUM_LOCK;
                }

                // Navigation keys
                case KC_LEFT -> {
                    return LEFT_ARROW;
                }
                case KC_RIGHT -> {
                    return RIGHT_ARROW;
                }
                case KC_UP -> {
                    return UP_ARROW;
                }
                case KC_DOWN -> {
                    return DOWN_ARROW;
                }

                // Modifier keys
                case KC_ESC -> {
                    return ESCAPE;
                }
                case KC_LCTRL -> {
                    return LEFT_CONTROL;
                }
                case KC_LSHIFT -> {
                    return LEFT_SHIFT;
                }
                case KC_LALT -> {
                    return LEFT_ALT;
                }
                case KC_LMETA -> {
                    return LEFT_META;
                }
                case KC_RCTRL -> {
                    return RIGHT_CONTROL;
                }
                case KC_RSHIFT -> {
                    return RIGHT_SHIFT;
                }
                case KC_ALT_GR -> {
                    return ALT_GR;
                }
                case KC_RMETA -> {
                    return RIGHT_META;
                }

                // Function keys
                case KC_F1 -> {
                    return F1;
                }
                case KC_F2 -> {
                    return F2;
                }
                case KC_F3 -> {
                    return F3;
                }
                case KC_F4 -> {
                    return F4;
                }
                case KC_F5 -> {
                    return F5;
                }
                case KC_F6 -> {
                    return F6;
                }
                case KC_F7 -> {
                    return F7;
                }
                case KC_F8 -> {
                    return F8;
                }
                case KC_F9 -> {
                    return F9;
                }
                case KC_F10 -> {
                    return F10;
                }
                case KC_F11 -> {
                    return F11;
                }
                case KC_F12 -> {
                    return F12;
                }
                case KC_F13 -> {
                    return F13;
                }
                case KC_F14 -> {
                    return F14;
                }
                case KC_F15 -> {
                    return F15;
                }
                case KC_F16 -> {
                    return F16;
                }
                case KC_F17 -> {
                    return F17;
                }
                case KC_F18 -> {
                    return F18;
                }
                case KC_F19 -> {
                    return F19;
                }
                case KC_F20 -> {
                    return F20;
                }
                case KC_F21 -> {
                    return F21;
                }
                case KC_F22 -> {
                    return F22;
                }
                case KC_F23 -> {
                    return F23;
                }
                case KC_F24 -> {
                    return F24;
                }
                default -> {
                    return null;
                }
            }
        }

        @Override
        public String toString() {
            return switch (this) {
                case LEFT_SHIFT, RIGHT_SHIFT -> Util.getPlatform() == Util.OS.OSX ? "⇧" : " Shift ";
                case LEFT_CONTROL, RIGHT_CONTROL -> Util.getPlatform() == Util.OS.OSX ? "⌃" : "Ctrl";
                case LEFT_ALT, RIGHT_ALT -> Util.getPlatform() == Util.OS.OSX ? "⌥" : "Alt";
                case ALT_GR -> "AltGr";
                case LEFT_META, RIGHT_META -> switch (Util.getPlatform()) {
                    case WINDOWS -> "Win";
                    case OSX -> "⌘";
                    default -> "Super";
                };
                case LEFT_ARROW -> "←";
                case RIGHT_ARROW -> "→";
                case UP_ARROW -> "↑";
                case DOWN_ARROW -> "↓";
                case LEFT_PAREN -> "(";
                case RIGHT_PAREN -> ")";
                case LEFT_BRACKET -> "[";
                case RIGHT_BRACKET -> "]";
                case LEFT_BRACE -> "{";
                case RIGHT_BRACE -> "}";
                case COMMA -> ",";
                case PERIOD -> ".";
                case MINUS -> "-";
                case EQUALS -> "=";
                case COLON -> ":";
                case SEMI -> ";";
                case TILDE -> "~";
                case EXCLAMATION -> "!";
                case AMPER -> "&";
                case DOLLAR -> "$";
                case PERCENT -> "%";
                case CIRCUMFLEX -> "^";
                case CARET -> "^";
                case KEY_1 -> "1";
                case KEY_2 -> "2";
                case KEY_3 -> "3";
                case KEY_4 -> "4";
                case KEY_5 -> "5";
                case KEY_6 -> "6";
                case KEY_7 -> "7";
                case KEY_8 -> "8";
                case KEY_9 -> "9";
                case KEY_0 -> "0";
                case SPACE -> " ";
                case BACKSPACE -> " <- ";
                case TAB -> Util.getPlatform() == Util.OS.OSX ? "⇥" : "Tab";
                case CAPS_LOCK -> Util.getPlatform() == Util.OS.OSX ? "⇪" : "Caps";
                case ENTER -> Util.getPlatform() == Util.OS.OSX ? "↩" : "Enter";
                case AT -> "@";
                case HASH -> "#";
                case UNDERSCORE -> "_";
                case QUOTE -> "'";
                case APOSTROPHE -> "'";
                case BACKSLASH -> "\\";
                case PIPE -> "|";
                case EURO -> "€";
                case POUND -> "£";
                case YEN -> "¥";
                case TIMES -> "*";
                case DIVIDE -> "/";
                case F1 -> "F1";
                case F2 -> "F2";
                case F3 -> "F3";
                case F4 -> "F4";
                case F5 -> "F5";
                case F6 -> "F6";
                case F7 -> "F7";
                case F8 -> "F8";
                case F9 -> "F9";
                case F10 -> "F10";
                case F11 -> "F11";
                case F12 -> "F12";
                case F13 -> "F13";
                case F14 -> "F14";
                case F15 -> "F15";
                case F16 -> "F16";
                case F17 -> "F17";
                case F18 -> "F18";
                case F19 -> "F19";
                case F20 -> "F20";
                case F21 -> "F21";
                case F22 -> "F22";
                case F23 -> "F23";
                case F24 -> "F24";
                case ESCAPE -> Util.getPlatform() == Util.OS.OSX ? "esc" : "Esc";
                case NUM_LOCK -> "Num";
                case QUESTION -> "?";
                case SCROLL_LOCK -> "ScrLck";
                default -> super.toString();
            };
        }

        public int width() {
            int w = Minecraft.getInstance().font.width(toString()) + 4;
            return Math.max(w, 16);
        }

        public int height() {
            return 16;
        }
    }

}
