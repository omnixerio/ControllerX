package dev.ultreon.controllerx.gui.screen;

import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.api.input.keyboard.keyboard.KeyboardLayouts;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class GenericConfigScreen extends Screen {
    private final Screen back;

    public GenericConfigScreen(Screen back) {
        super(Component.translatable("controllerx.screen.config.generic.title"));
        this.back = back;
    }

    @Override
    protected void init() {
        clearWidgets();
        super.init();

        addRenderableWidget(booleanToggle("controllerx.config.generic.touch_controls",
                () -> Config.get().enableTouchControls,
                value -> Config.get().enableTouchControls = value,
                height / 2 - 70));

        addRenderableWidget(booleanToggle("controllerx.config.generic.show_touch_controls",
                () -> Config.get().showTouchControls,
                value -> Config.get().showTouchControls = value,
                height / 2 - 45));

        CycleButton<String> layoutButton = CycleButton.<String>builder(
                        name -> Component.translatable("controllerx.config.keyboard_layout." + name.toLowerCase(Locale.ROOT)),
                        () -> Config.get().keyboardLayout)
                .withValues(KeyboardLayouts.names())
                .create(width / 2 - 100, height / 2 - 20, 200, 20,
                        Component.translatable("controllerx.config.generic.keyboard_layout"),
                        (button, value) -> {
                            Config config = Config.get();
                            config.keyboardLayout = value;
                            config.save();
                            ControllerX.get().input.setLayout(KeyboardLayouts.byName(value));
                        });
        addRenderableWidget(layoutButton);

        Button doneButton = addRenderableWidget(Button.builder(
                Component.translatable("gui.done"), this::back
        ).bounds(width / 2 - 100, height / 2 + 10, 200, 20).build());

        setInitialFocus(layoutButton);
    }

    private CycleButton<Boolean> booleanToggle(String translationKey, BooleanSupplier getter,
                                               Consumer<Boolean> setter, int y) {
        return CycleButton.<Boolean>builder(
                        value -> Component.translatable(value ? "controllerx.config.on" : "controllerx.config.off"),
                        getter::getAsBoolean)
                .withValues(List.of(false, true))
                .create(width / 2 - 100, y, 200, 20,
                        Component.translatable(translationKey),
                        (button, value) -> {
                            setter.accept(value);
                            Config.get().save();
                        });
    }

    private void back(Button button) {
        back();
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);

        graphics.textRenderer().accept(TextAlignment.CENTER, width / 2, 10, getTitle());
    }

    @Override
    public void onClose() {
        back();
    }

    public void back() {
        assert minecraft != null;
        minecraft.gui.setScreen(back);
    }
}
