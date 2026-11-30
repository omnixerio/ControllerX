package dev.ultreon.controllerx.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.Hooks;
import dev.ultreon.controllerx.api.input.InputType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {
    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @WrapMethod(method = "extractFloatingItem")
    private void onExtractFloatingItem(GuiGraphicsExtractor gfx, ItemStack carried, int x, int y, String itemCount, Operation<Void> original) {
        InputType type = ControllerX.get().getInputType();
        if (type != InputType.CONTROLLER && type != InputType.TOUCHSCREEN) {
            original.call(gfx, carried, x, y, itemCount);
            return;
        }

        final float scale = 1.5f;
        GuiEventListener focused = getFocused();
        gfx.pose().scale(scale, scale);

        if (focused instanceof LayoutElement widget) {
            x = widget.getX() + widget.getWidth() / 2 - 12;
            y = widget.getY() + widget.getHeight() / 2 - 12;
        }

        try {
            original.call(gfx, carried, (int) (x / 1.5f), (int) (y / 1.5f), itemCount);
        } finally {
            gfx.pose().scale(1 / scale, 1 / scale);
        }
    }
}
