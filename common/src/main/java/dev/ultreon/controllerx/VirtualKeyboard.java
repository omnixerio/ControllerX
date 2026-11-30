package dev.ultreon.controllerx;

import dev.ultreon.controllerx.api.VirtualKeyboardEditCallback;
import dev.ultreon.controllerx.gui.screen.TextInputScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Overlay;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public class VirtualKeyboard extends Overlay {
    private final TextInputScreen screen;

    VirtualKeyboard() {
        screen = new TextInputScreen(this);
    }

    public void open(VirtualKeyboardEditCallback callback, VirtualKeyboardSubmitCallback submitCallback) {
        screen.setSubmitCallback(submitCallback);
        screen.setEditCallback(callback);
        screen.init(Minecraft.getInstance().getWindow().getGuiScaledWidth(), Minecraft.getInstance().getWindow().getGuiScaledHeight());
    }

    public void close() {
        screen.close();
        screen.setSubmitCallback(() -> {});
        screen.setEditCallback(_ -> {});
        ControllerX.get().input.handleVirtualKeyboardClosed(screen.getInput());
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor GuiGraphicsExtractor, int mouseX, int mouseY, float partialTick) {
        GuiGraphicsExtractor.pose().pushMatrix();
        GuiGraphicsExtractor.pose().translate(0, 0);
        GuiGraphicsExtractor.fill(0, 0, Minecraft.getInstance().getWindow().getGuiScaledWidth(), Minecraft.getInstance().getWindow().getGuiScaledHeight(), 0x80000000);
        Renderable focused = ControllerX.get().input.getFocused();
        if (focused != null) {
            focused.extractRenderState(GuiGraphicsExtractor, mouseX, mouseY, partialTick);
        }
        screen.extractRenderState(GuiGraphicsExtractor, mouseX, mouseY, partialTick);
        GuiGraphicsExtractor.pose().popMatrix();
    }

    public TextInputScreen getScreen() {
        return screen;
    }
}
