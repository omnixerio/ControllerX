package dev.ultreon.controllerx.gui.screen;

import dev.ultreon.controllerx.*;
import dev.ultreon.controllerx.api.VirtualKeyboardEditCallback;
import dev.ultreon.controllerx.api.input.keyboard.keyboard.KeyboardLayout;
import dev.ultreon.controllerx.gui.widget.Keycap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class TextInputScreen extends Screen {
    private KeyboardLayout layout;
    private final VirtualKeyboard virtualKeyboard;
    private String input;
    private boolean shift;
    private boolean caps;
    private boolean altGr;
    private boolean ctrl;
    private boolean alt;
    private VirtualKeyboardSubmitCallback submitCallback = () -> {};
    private VirtualKeyboardEditCallback editCallback = _ -> {};
    private final List<Keycap> buttons = new ArrayList<>();

    private static final int KEY_GAP = 2;
    /** Keycap adds this much padding around the value returned by {@link Keycap#width(char)}. */
    private static final int KEYCAP_PADDING = 4;

    public TextInputScreen(VirtualKeyboard virtualKeyboard) {
        super(Component.literal("Text Input"));
        this.virtualKeyboard = virtualKeyboard;
    }

    public void setSubmitCallback(VirtualKeyboardSubmitCallback callback) {
        submitCallback = callback;
    }

    public void setEditCallback(VirtualKeyboardEditCallback callback) {
        editCallback = callback;
    }

    public void setResizeSupported(boolean ignoredResizeSupported) {
    }

    @Override
    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
        init();
    }

    @Override
    protected void init() {
        setInput(ControllerX.get().input.getVirtualKeyboardValue());
        clearOneShotModifiers();

        reloadButtons();

        super.init();
    }

    private void reloadButtons() {
        Keycap focused = getFocused() instanceof Keycap keycap ? keycap : null;
        reloadButtons(focused != null ? focused.row() : -1, focused != null ? focused.column() : -1);
    }

    private void reloadButtons(int row, int column) {
        layout = ControllerX.get().input.getLayout();

        removeButtons();
        addButtons();

        if (row >= 0 && column >= 0) {
            for (Keycap button : buttons) {
                if (button.row() == row && button.column() == column) {
                    setFocused(button);
                    return;
                }
            }
        }

        if (!buttons.isEmpty()) {
            setFocused(buttons.get(0));
        }
    }

    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {

    }

    private void addButtons() {
        char[][] layoutLayout = layout.getLayout(shift, caps, altGr);
        for (int rowIdx = 0, layoutLayoutLength = layoutLayout.length; rowIdx < layoutLayoutLength; rowIdx++) {
            char[] row = layoutLayout[rowIdx];

            int keyboardWidth = 0;
            for (char c : row) {
                if (isRenderable(c)) {
                    keyboardWidth += buttonWidth(c) + KEY_GAP;
                }
            }
            addButton(keyboardWidth - KEY_GAP, row, rowIdx);
        }
    }

    private void addButton(int keyboardWidth, char[] row, int rowIdx) {
        int x = width / 2 - keyboardWidth / 2;
        int column = 0;
        for (char c : row) {
            if (!isRenderable(c)) continue;

            addButton(c, x, rowIdx, column);

            x += buttonWidth(c) + KEY_GAP;
            column++;
        }
    }

    private static int buttonWidth(char c) {
        return Keycap.width(c) + KEYCAP_PADDING;
    }

    private static boolean isRenderable(char c) {
        if (c == '\0') return false;
        return Keycap.Key.byChar(c) != null || !Character.isISOControl(c);
    }

    private void removeButtons() {
        for (Keycap button : buttons) {
            removeWidget(button);
        }

        buttons.clear();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {

    }

    private void addButton(char c, int x, int rowIdx, int column) {
        Keycap imageButton = addRenderableWidget(new Keycap(x, rowIdx * 18 + height - 101 - getYOffset(),
                rowIdx, column, c, _ -> onKey(c, rowIdx, column)));
        imageButton.setModifierActive(isActiveModifier(Keycap.Key.byChar(c)));
        buttons.add(imageButton);
    }

    private boolean isActiveModifier(Keycap.Key key) {
        if (key == null) return false;

        return switch (key) {
            case CAPS_LOCK -> caps;
            case LEFT_SHIFT, RIGHT_SHIFT -> shift;
            case LEFT_CONTROL -> ctrl;
            case LEFT_ALT -> alt;
            case ALT_GR, RIGHT_ALT -> altGr;
            default -> false;
        };
    }

    private void onKey(char c, int row, int column) {
        Keycap.Key key = Keycap.Key.byChar(c);

        if (isModifier(key)) {
            handleModifier(key, row, column);
            return;
        }

        if (key == null) {
            if (!Character.isISOControl(c)) {
                setInput(getInput() + c);
            }
        } else {
            switch (key) {
                case ENTER -> {
                    submit();
                    return;
                }
                case BACKSPACE -> backspace();
                case SPACE -> setInput(getInput() + " ");
                case TAB -> {
                }
                default -> {
                    if (!Character.isISOControl(c)) {
                        setInput(getInput() + c);
                    }
                }
            }
        }

        clearOneShotModifiers();
        reloadButtons(row, column);
    }

    private static boolean isModifier(Keycap.Key key) {
        if (key == null) return false;

        return switch (key) {
            case LEFT_SHIFT, RIGHT_SHIFT, CAPS_LOCK, LEFT_CONTROL, RIGHT_CONTROL, LEFT_ALT, RIGHT_ALT,
                 ALT_GR, LEFT_META, RIGHT_META -> true;
            default -> false;
        };
    }

    private void handleModifier(Keycap.Key key, int row, int column) {
        switch (key) {
            case CAPS_LOCK -> caps = !caps;
            case LEFT_SHIFT, RIGHT_SHIFT -> shift = !shift;
            case ALT_GR, RIGHT_ALT -> {
                altGr = !altGr;
                if (altGr) {
                    ctrl = false;
                    alt = false;
                }
            }
            case LEFT_CONTROL -> {
                ctrl = !ctrl;
                if (!ctrl) alt = false;
                if (ctrl && alt) enableAltGr();
            }
            case LEFT_ALT -> {
                alt = !alt;
                if (!alt) ctrl = false;
                if (ctrl && alt) enableAltGr();
            }
            default -> {
            }
        }

        reloadButtons(row, column);
    }

    private void enableAltGr() {
        ctrl = false;
        alt = false;
        altGr = true;
    }

    private void clearOneShotModifiers() {
        shift = false;
        altGr = false;
        ctrl = false;
        alt = false;
    }

    private int getYOffset() {
        if (minecraft != null) {
            return minecraft.gui.screen() instanceof ChatScreen ? 32 : 0;
        }

        return 0;
    }

    private void submit() {
        virtualKeyboard.close();
        submitCallback.onSubmit();
    }

    private void backspace() {
        if (!getInput().isEmpty()) {
            setInput(getInput().substring(0, getInput().length() - 1));
        }
    }

    public void close() {

    }

    @Override
    protected boolean shouldNarrateNavigation() {
        return false;
    }

    @Override
    public void onClose() {
        virtualKeyboard.close();

        submitCallback = () -> {};
    }

    public String getInput() {
        return input;
    }

    private void setInput(String input) {
        this.input = input;
        editCallback.onInput(input);
    }
}
