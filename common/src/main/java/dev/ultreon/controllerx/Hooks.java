package dev.ultreon.controllerx;

import dev.architectury.hooks.client.screen.ScreenAccess;
import dev.ultreon.controllerx.api.ControllerContext;
import dev.ultreon.controllerx.gui.widget.ItemSlot;
import dev.ultreon.controllerx.input.ControllerInput;
import dev.ultreon.controllerx.api.input.InputType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import java.util.Optional;

public class Hooks {
    public static Optional<Boolean> hookControllerInput(KeyMapping mapping, boolean isKeyDown) {
        Minecraft mc = Minecraft.getInstance();
        ControllerInput input = ControllerX.get().input;
        if (isKeyDown) {
            ControllerX.get().setInputType(InputType.KEYBOARD_AND_MOUSE);
            return Optional.empty();
        } else if (!input.isConnected()) {
            ControllerX.get().setInputType(InputType.KEYBOARD_AND_MOUSE);
            return Optional.empty();
        }

        if (ControllerX.get().getInputType() != InputType.KEYBOARD_AND_MOUSE) {
            return Optional.of(ControllerX.get().input.isDown(mc, mapping));
        }

        return Optional.empty();
    }

    public static <T extends AbstractContainerMenu> void hookContainerSlots(AbstractContainerScreen<T> containerScreen, ScreenAccess screenAccess) {
        T menu = containerScreen.getMenu();

        for (Slot slot : menu.slots) {
            screenAccess.addRenderableWidget(ItemSlot.getSlot(containerScreen, slot));
        }
    }

    public static boolean isOnSlot(AbstractContainerScreen<?> screen) {
        InputType type = ControllerX.get().getInputType();
        if (type != InputType.CONTROLLER && type != InputType.TOUCHSCREEN) return false;
        return screen.getFocused() instanceof ItemSlot;
    }

    public static void hookReleaseAll() {
        ControllerContext.getContexts().forEach(ControllerContext::releaseAll);
    }
}
