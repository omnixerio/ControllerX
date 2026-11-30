package dev.ultreon.controllerx.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.KeyboardHelper;
import dev.ultreon.controllerx.api.input.keyboard.keyboard.KeyboardLayouts;
import dev.ultreon.controllerx.config.gui.KeyboardLayoutList;
import dev.ultreon.controllerx.config.gui.ValueSliderButton;
import dev.ultreon.controllerx.config.gui.tabs.Tab;
import dev.ultreon.controllerx.config.gui.tabs.Tabs;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Function;

public class GenericConfigScreen extends Screen {
    private final Screen back;
    private Tabs tabs;

    public GenericConfigScreen(Screen back) {
        super(Component.translatable("controllerx.screen.config.generic.title"));
        this.back = back;
    }

    @Override
    protected void init() {
        clearWidgets();
        super.init();

        if (tabs != null) {
            tabs.resize(width, height - 70);
            addRenderableWidget(tabs);
        } else {
            tabs = new Tabs(0, 20, width, height - 70, this::setFocus);
            tabs.addTab(new GeneralTab(tabs.getX(), tabs.getY() + tabs.getHeaderHeight(),
                    tabs.getWidth(), tabs.getHeight()));
            tabs.addTab(new KeyboardLayoutTab(tabs.getX(), tabs.getY() + tabs.getHeaderHeight(),
                    tabs.getWidth(), tabs.getHeight()));
            tabs.addTab(new TouchTab(tabs.getX(), tabs.getY() + tabs.getHeaderHeight(),
                    tabs.getWidth(), tabs.getHeight()));
            tabs.addTab(new ControllerTab(tabs.getX(), tabs.getY() + tabs.getHeaderHeight(),
                    tabs.getWidth(), tabs.getHeight()));
            addRenderableWidget(tabs);
            setInitialFocus(tabs);
        }

        setFocused(tabs);

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> back())
                .bounds(width / 2 - 100, height - 6 - 20, 200, 20)
                .build());
    }

    private void setFocus(Tabs tabs) {
        ComponentPath componentPath = ComponentPath.path(this, tabs.focusTab());
        if (componentPath != null) {
            changeFocus(componentPath);
            changeFocus(componentPath);
            return;
        }
        changeFocus(ComponentPath.path(this, ComponentPath.leaf(tabs)));
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        super.extractRenderState(gfx, mouseX, mouseY, a);

        gfx.textRenderer().accept(TextAlignment.CENTER, width / 2, 12 - font.lineHeight / 2, getTitle());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_TAB
                && (Util.getPlatform() == Util.OS.OSX ? KeyboardHelper.isAltDown() : KeyboardHelper.isCtrlDown())) {
            if (KeyboardHelper.isShiftDown()) tabs.previousTab();
            else tabs.nextTab();
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        back();
    }

    public void back() {
        assert minecraft != null;
        minecraft.gui.setScreen(back);
    }

    private abstract static class SettingsTab extends Tab {
        private final List<AbstractWidget> controls = new ArrayList<>();

        SettingsTab(Component title) {
            super(title);
        }

        protected void addToggle(String translationKey, BooleanSupplier getter, Consumer<Boolean> setter) {
            CycleButton<Boolean> toggle = CycleButton.<Boolean>builder(
                            value -> Component.translatable(value ? "controllerx.config.on" : "controllerx.config.off"),
                            getter::getAsBoolean)
                    .withValues(List.of(false, true))
                    .create(0, 0, 200, 20, Component.translatable(translationKey),
                            (button, value) -> {
                                setter.accept(value);
                                Config.get().save();
                            });
            controls.add(toggle);
            addRenderableWidget(toggle);
        }

        protected void addSlider(String translationKey, double min, double max, double initial,
                                 DoubleConsumer setter, Function<Double, String> formatter) {
            ValueSliderButton slider = new ValueSliderButton(0, 0, 200, 20,
                    Component.translatable(translationKey), initial, min, max) {
                {
                    updateMessage();
                }

                @Override
                protected void updateMessage() {
                    setMessage(Component.translatable(translationKey, formatter.apply(getValue())));
                }

                @Override
                protected void applyValue() {
                    setter.accept(getValue());
                    Config.get().save();
                }
            };
            controls.add(slider);
            addRenderableWidget(slider);
        }

        @Override
        public void resize(int width, int height) {
            super.resize(width, height);

            for (int i = 0; i < controls.size(); i++) {
                controls.get(i).setX(width / 2 - 100);
                controls.get(i).setY(getY() + 10 + i * 25);
            }
        }

        protected static double percent(double value) {
            return Math.round(value * 100.0) / 100.0;
        }

        protected static String asPercent(double value) {
            return String.format(Locale.ROOT, "%.0f%%", value * 100.0);
        }
    }

    private static class GeneralTab extends SettingsTab {
        GeneralTab(int x, int y, int width, int height) {
            super(Component.translatable("controllerx.config.generic.tab.general"));
            setPosition(x, y);

            addToggle("controllerx.config.generic.enable_keyboard_hud",
                    () -> Config.get().enableKeyboardHud,
                    value -> Config.get().enableKeyboardHud = value);
            addToggle("controllerx.config.generic.enable_virtual_keyboard",
                    () -> Config.get().enableVirtualKeyboard,
                    value -> Config.get().enableVirtualKeyboard = value);

            resize(width, height);
        }
    }

    private static class TouchTab extends SettingsTab {
        TouchTab(int x, int y, int width, int height) {
            super(Component.translatable("controllerx.config.generic.tab.touch"));
            setPosition(x, y);

            addToggle("controllerx.config.generic.touch_controls",
                    () -> Config.get().enableTouchControls,
                    value -> Config.get().enableTouchControls = value);
            addToggle("controllerx.config.generic.show_touch_controls",
                    () -> Config.get().showTouchControls,
                    value -> Config.get().showTouchControls = value);
            addSlider("controllerx.config.generic.touch_deadzone", 0, 64,
                    Config.get().touchDeadzone,
                    value -> Config.get().touchDeadzone = (float) Math.round(value),
                    value -> String.format(Locale.ROOT, "%.0f px", value));
            addSlider("controllerx.config.generic.touch_stick_deadzone", 0, 0.9,
                    Config.get().touchJoystickDeadZone,
                    value -> Config.get().touchJoystickDeadZone = (float) percent(value),
                    TouchTab::asPercent);
            addSlider("controllerx.config.generic.touch_look_sensitivity", 0.1, 4,
                    Config.get().touchLookSensitivity,
                    value -> Config.get().touchLookSensitivity = (float) percent(value),
                    value -> String.format(Locale.ROOT, "%.2fx", value));

            resize(width, height);
        }
    }

    private static class ControllerTab extends SettingsTab {
        ControllerTab(int x, int y, int width, int height) {
            super(Component.translatable("controllerx.config.generic.tab.controller"));
            setPosition(x, y);

            addSlider("controllerx.config.generic.controller_joystick_deadzone", 0, 0.9,
                    Config.get().axisDeadZone,
                    value -> Config.get().axisDeadZone = (float) percent(value),
                    ControllerTab::asPercent);

            resize(width, height);
        }
    }

    private static class KeyboardLayoutTab extends Tab {
        private final KeyboardLayoutList list;

        KeyboardLayoutTab(int x, int y, int width, int height) {
            super(Component.translatable("controllerx.config.generic.tab.keyboard_layouts"));
            setPosition(x, y);

            list = new KeyboardLayoutList(minecraft, width, height, y, y + height,
                    Config.get().keyboardLayout, this::applyLayout, () -> Config.get().touchDeadzone);
            addRenderableWidget(list);

            resize(width, height);
        }

        @Override
        public void resize(int width, int height) {
            super.resize(width, height);
            list.updateSizeAndPosition(width, height, getX(), getY());
        }

        private void applyLayout(String name) {
            Config config = Config.get();
            if (config.keyboardLayout.equals(name)) return;

            config.keyboardLayout = name;
            config.save();
            ControllerX.get().input.setLayout(KeyboardLayouts.byName(name));
        }
    }
}
