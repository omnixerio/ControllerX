package dev.ultreon.controllerx.gui.screen;

import dev.ultreon.controllerx.config.gui.BindingsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class ControllerXConfigScreen extends Screen {
    private final Screen backScreen;

    private Button bindingsButton;
    private Button genericButton;
    private Button backButton;

    public ControllerXConfigScreen(Screen screen) {
        super(Component.translatable("controllerx.config.title"));

        this.backScreen = screen;
    }

    @Override
    protected void init() {
        clearWidgets();

        super.init();

        this.bindingsButton = addRenderableWidget(Button.builder(
                Component.translatable("controllerx.screen.config.bindings"),
                this::openBindings
        ).bounds(width / 2 - 100, height / 2 - 30, 200, 20).build());
        this.genericButton = addRenderableWidget(Button.builder(
                Component.translatable("controllerx.screen.config.generic"),
                this::openGeneric
        ).bounds(width / 2 - 100, height / 2, 200, 20).build());
        this.backButton = addRenderableWidget(Button.builder(
                Component.translatable("gui.done"),
                this::back
        ).bounds(width / 2 - 100, height / 2 + 30, 200, 20).build());

        // Without an initial focus the menu context disables the activate action.
        setInitialFocus(bindingsButton);
    }

    private void back(Button button) {
        back();
    }

    private void openGeneric(Button button) {
        assert minecraft != null;
        minecraft.gui.setScreen(new GenericConfigScreen(this));
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);

        graphics.textRenderer().accept(TextAlignment.CENTER, width / 2, 10, Component.translatable("controllerx.config.title"));
    }

    private void openBindings(Button button) {
        new BindingsScreen(this).open();
    }

    @Override
    public void onClose() {
        back();
    }

    public void back() {
        this.minecraft.gui.setScreen(backScreen);
    }

    public Button getGenericButton() {
        return genericButton;
    }

    public Button getBindingsButton() {
        return bindingsButton;
    }

    public Button getBackButton() {
        return backButton;
    }
}
