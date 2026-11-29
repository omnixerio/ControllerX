package dev.ultreon.controllerx;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public enum KeyMappingIcon {
    ESC(0, 0),
    F1(16, 0),
    F2(32, 0),
    F3(48, 0),
    F4(64, 0),
    F5(80, 0),
    F6(96, 0),
    F7(112, 0),
    F8(128, 0),
    F9(144, 0),
    F10(160, 0),
    F11(176, 0),
    F12(192, 0),
    TILDE(208, 0),
    EXCLAMATION(224, 0),
    AT(240, 0),
    HASH(256, 0),
    KEY_1(0, 16),
    KEY_2(16, 16),
    KEY_3(32, 16),
    KEY_4(48, 16),
    KEY_5(64, 16),
    KEY_6(80, 16),
    KEY_7(96, 16),
    KEY_8(112, 16),
    KEY_9(128, 16),
    KEY_0(144, 16),
    MINUS(160, 16),
    PLUS(176, 16),
    EQUALS(192, 16),
    UNDERSCORE(208, 16),
    BROKEN_BAR(224, 16),
    BACKSPACE(240, 16, 32, 16),
    Q(0, 32),
    W(16, 32),
    E(32, 32),
    R(48, 32),
    T(64, 32),
    Y(80, 32),
    U(96, 32),
    I(112, 32),
    O(128, 32),
    P(144, 32),
    LEFT_BRACKET(160, 32),
    RIGHT_BRACKET(176, 32),
    LEFT_CURLY(192, 32),
    RIGHT_CURLY(208, 32),
    BACKSLASH(224, 32),
    ENTER(240, 32, 32, 32),
    A(16, 48),
    S(32, 48),
    D(48, 48),
    F(64, 48),
    G(80, 48),
    H(96, 48),
    J(112, 48),
    K(128, 48),
    L(144, 48),
    QUOTE(160, 48),
    DOUBLE_QUOTE(176, 48),
    COLON(192, 48),
    SEMICOLON(208, 48),
    ASTERISK(224, 48),
    SPACE_SMALL(0, 64),
    WINDOWS(16, 64),
    Z(32, 64),
    X(48, 64),
    C(64, 64),
    V(80, 64),
    B(96, 64),
    N(112, 64),
    M(128, 64),
    LESS(144, 64),
    GREATER(160, 64),
    QUESTION(176, 64),
    SLASH(192, 64),
    UP(208, 64),
    RIGHT(224, 64),
    DOWN(240, 64),
    LEFT(256, 64),
    ALT(0, 80, 23, 16),
    TAB(32, 80, 23, 16),
    DELETE(64, 80, 23, 16),
    END(96, 80, 23, 16),
    NUM_LOCK(128, 80, 23, 16),
    PERIOD(160, 80),
    DOLLAR(176, 80),
    PERCENT(192, 80),
    CIRCUMFLEX(208, 80),
    CENT(224, 80),
    LEFT_PARENTHESIS(240, 80),
    RIGHT_PARENTHESIS(256, 80),
    CTRL(0, 96, 27, 16),
    CAPS(32, 96, 27, 16),
    HOME(64, 96, 27, 16),
    PAGE_UP(96, 96, 27, 16),
    PAGE_DOWN(128, 96, 27, 16),
    COMMA(160, 96),
    ENLARGE(176, 96),
    EMPTY(192, 96),
    RECORD(208, 96),
    SPACE_BIG(224, 96, 48, 16),
    SHIFT(0, 112, 33, 16),
    INSERT(32, 112, 33, 16),
    PRINT(64, 112, 33, 16),
    SCROLL_LOCK(96, 112, 33, 16),
    PAUSE_BREAK(128, 112, 3, 16),
    PLAY(160, 112),
    PAUSE(176, 112),
    STOP(192, 112),
    FAST_BACKWARD(208, 112),
    FAST_FORWARD(224, 112),
    PREVIOUS(240, 112),
    NEXT(256, 112),
    MOUSE(0, 128),
    MOUSE_LEFT(16, -1),
    MOUSE_RIGHT(32, -1),
    MOUSE_MIDDLE(48, -1),
    MOUSE_SCROLL_UP(64, -1),
    MOUSE_SCROLL_DOWN(80, -1),
    MOUSE_SCROLL(96, -1),
    POWER;

    private static final Identifier TEXTURE = ControllerX.res("textures/gui/icons.png");
    public final int u;
    public final int v;
    public final int width;
    public final int height;

    KeyMappingIcon() {
        this(0, 0);
    }

    KeyMappingIcon(int u, int v) {
        this(u, v, 16, 16);
    }

    KeyMappingIcon(int u, int v, int width, int height) {
        this.u = u + 272;
        this.v = v + 128;
        this.width = width;
        this.height = height;
    }

    public static KeyMappingIcon byChar(char c) {
        return switch (c) {
            case '0' -> KEY_0;
            case '1' -> KEY_1;
            case '2' -> KEY_2;
            case '3' -> KEY_3;
            case '4' -> KEY_4;
            case '5' -> KEY_5;
            case '6' -> KEY_6;
            case '7' -> KEY_7;
            case '8' -> KEY_8;
            case '9' -> KEY_9;
            case 'a' -> A;
            case 'b' -> B;
            case 'c' -> C;
            case 'd' -> D;
            case 'e' -> E;
            case 'f' -> F;
            case 'g' -> G;
            case 'h' -> H;
            case 'i' -> I;
            case 'j' -> J;
            case 'k' -> K;
            case 'l' -> L;
            case 'm' -> M;
            case 'n' -> N;
            case 'o' -> O;
            case 'p' -> P;
            case 'q' -> Q;
            case 'r' -> R;
            case 's' -> S;
            case 't' -> T;
            case 'u' -> U;
            case 'v' -> V;
            case 'w' -> W;
            case 'x' -> X;
            case 'y' -> Y;
            case 'z' -> Z;
            case '~' -> TILDE;
            case '-' -> MINUS;
            case '=' -> EQUALS;
            case '[' -> LEFT_BRACKET;
            case ']' -> RIGHT_BRACKET;
            case '\\' -> BACKSLASH;
            case ':' -> COLON;
            case ';' -> SEMICOLON;
            case '\'' -> QUOTE;
            case '"' -> DOUBLE_QUOTE;
            case ',' -> COMMA;
            case '.' -> PERIOD;
            case '<' -> LESS;
            case '>' -> GREATER;
            case '/' -> SLASH;
            case '?' -> QUESTION;
            case ' ' -> SPACE_BIG;
            case '\0' -> CTRL;
            case '\3' -> CAPS;
            case '\4' -> EMPTY;
            case '\5', '\6' -> SHIFT;
            case '\7' -> ENLARGE;
            case '\b' -> BACKSPACE;
            case '\t' -> TAB;
            case '\n', '\r' -> ENTER;
            default -> EMPTY;
        };
    }

    public void extractRenderState(GuiGraphicsExtractor gfx, int x, int y) {
        if (this == POWER) {
            gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 16, 16, 240, 336, 16, 16, 544, 384);
            return;
        }

        if (v == 127) {
            gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 16, 16, u - 272 + 128, 48, width, height, 544, 384);
            return;
        }

        gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, width, height, u, v, width, height, 544, 384);
    }

    public static KeyMappingIcon byKey(InputConstants.Key key) {
        if (key.getType() == InputConstants.Type.MOUSE) {
            return switch (key.getValue()) {
                case InputConstants.MOUSE_BUTTON_LEFT -> MOUSE_LEFT;
                case InputConstants.MOUSE_BUTTON_RIGHT -> MOUSE_RIGHT;
                case InputConstants.MOUSE_BUTTON_MIDDLE -> MOUSE_MIDDLE;
                default -> MOUSE;
            };
        }
        if (key.getType() != InputConstants.Type.KEYBOARD) {
            return null;
        }

        return switch (key.getValue()) {
            case InputConstants.KEY_ESCAPE -> ESC;
            case InputConstants.KEY_F1 -> F1;
            case InputConstants.KEY_F2 -> F2;
            case InputConstants.KEY_F3 -> F3;
            case InputConstants.KEY_F4 -> F4;
            case InputConstants.KEY_F5 -> F5;
            case InputConstants.KEY_F6 -> F6;
            case InputConstants.KEY_F7 -> F7;
            case InputConstants.KEY_F8 -> F8;
            case InputConstants.KEY_F9 -> F9;
            case InputConstants.KEY_F10 -> F10;
            case InputConstants.KEY_F11 -> F11;
            case InputConstants.KEY_F12 -> F12;
            case InputConstants.KEY_GRAVE -> TILDE;
            case InputConstants.KEY_1 -> KEY_1;
            case InputConstants.KEY_2 -> KEY_2;
            case InputConstants.KEY_3 -> KEY_3;
            case InputConstants.KEY_4 -> KEY_4;
            case InputConstants.KEY_5 -> KEY_5;
            case InputConstants.KEY_6 -> KEY_6;
            case InputConstants.KEY_7 -> KEY_7;
            case InputConstants.KEY_8 -> KEY_8;
            case InputConstants.KEY_9 -> KEY_9;
            case InputConstants.KEY_0 -> KEY_0;
            case InputConstants.KEY_MINUS -> MINUS;
            case InputConstants.KEY_EQUALS -> EQUALS;
            case InputConstants.KEY_BACKSPACE -> BACKSPACE;
            case InputConstants.KEY_TAB -> TAB;
            case InputConstants.KEY_INSERT -> INSERT;
            case InputConstants.KEY_DELETE -> DELETE;
            case InputConstants.KEY_RIGHT -> RIGHT;
            case InputConstants.KEY_LEFT -> LEFT;
            case InputConstants.KEY_DOWN -> DOWN;
            case InputConstants.KEY_UP -> UP;
            case InputConstants.KEY_PAGEUP -> PAGE_UP;
            case InputConstants.KEY_PAGEDOWN -> PAGE_DOWN;
            case InputConstants.KEY_HOME -> HOME;
            case InputConstants.KEY_END -> END;
            case InputConstants.KEY_CAPSLOCK -> CAPS;
            case InputConstants.KEY_SCROLLLOCK -> SCROLL_LOCK;
            case InputConstants.KEY_NUMLOCK -> NUM_LOCK;
            case InputConstants.KEY_PRINTSCREEN -> PRINT;
            case InputConstants.KEY_PAUSE -> PAUSE;
            case InputConstants.KEY_BACKSLASH -> BACKSLASH;
            case InputConstants.KEY_LBRACKET -> LEFT_BRACKET;
            case InputConstants.KEY_RBRACKET -> RIGHT_BRACKET;
            case InputConstants.KEY_SEMICOLON -> SEMICOLON;
            case InputConstants.KEY_COMMA -> COMMA;
            case InputConstants.KEY_PERIOD -> PERIOD;
            case InputConstants.KEY_SLASH -> SLASH;
            case InputConstants.KEY_SPACE -> SPACE_SMALL;
            case InputConstants.KEY_LSHIFT, InputConstants.KEY_RSHIFT -> SHIFT;
            case InputConstants.KEY_LCONTROL, InputConstants.KEY_RCONTROL -> CTRL;
            case InputConstants.KEY_LALT, InputConstants.KEY_RALT -> ALT;
            case InputConstants.KEY_LGUI, InputConstants.KEY_RGUI -> WINDOWS;
            case InputConstants.KEY_A -> A;
            case InputConstants.KEY_B -> B;
            case InputConstants.KEY_C -> C;
            case InputConstants.KEY_D -> D;
            case InputConstants.KEY_E -> E;
            case InputConstants.KEY_F -> F;
            case InputConstants.KEY_G -> G;
            case InputConstants.KEY_H -> H;
            case InputConstants.KEY_I -> I;
            case InputConstants.KEY_J -> J;
            case InputConstants.KEY_K -> K;
            case InputConstants.KEY_L -> L;
            case InputConstants.KEY_M -> M;
            case InputConstants.KEY_N -> N;
            case InputConstants.KEY_O -> O;
            case InputConstants.KEY_P -> P;
            case InputConstants.KEY_Q -> Q;
            case InputConstants.KEY_R -> R;
            case InputConstants.KEY_S -> S;
            case InputConstants.KEY_T -> T;
            case InputConstants.KEY_U -> U;
            case InputConstants.KEY_V -> V;
            case InputConstants.KEY_W -> W;
            case InputConstants.KEY_X -> X;
            case InputConstants.KEY_Y -> Y;
            case InputConstants.KEY_Z -> Z;
            case InputConstants.KEY_RETURN -> ENTER;
            default -> EMPTY;
        };
    }

    public Identifier getTexture() {
        return ControllerX.res("textures/gui/icons.png");
    }
}
