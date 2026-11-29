package dev.ultreon.controllerx.gui;

import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.KeyMappingIcon;
import dev.ultreon.controllerx.api.input.InputType;
import dev.ultreon.controllerx.mixin.accessors.KeyMappingAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

public class KeyboardHud {
    private static final List<KeyMapping> VISIBLE_MAPPINGS = new ArrayList<>();

    public static void addMapping(KeyMapping mapping) {
        VISIBLE_MAPPINGS.add(mapping);
    }

    public void extractRenderState(GuiGraphicsExtractor gfx, float ignoredPartialTicks) {
        if (ControllerX.get().getInputType() != InputType.KEYBOARD_AND_MOUSE) return;
        if (!Config.get().enableKeyboardHud) return;

        int leftY = 20;
        int rightY = 20;
        
        enum Side {
            LEFT,
            RIGHT
        }
        
        var side = Side.LEFT;

        for (KeyMapping mapping : VISIBLE_MAPPINGS) {
            KeyMappingIcon icon = KeyMappingIcon.byKey(((KeyMappingAccessor)mapping).getKey());
            if (icon == null || mapping.isUnbound()) continue;

            int x = side == Side.LEFT ? 4 : width() - 12 - icon.width;
            int y = height() - (side == Side.LEFT ? leftY : rightY);

            icon.extractRenderState(gfx, x, y);

            MutableComponent name = Component.translatable(mapping.getName());
            if (side == Side.LEFT) {
                gfx.textRenderer().accept(TextAlignment.LEFT, 12 + icon.width, height() - leftY - 3 + icon.height / 2, name);

                leftY += 4 + icon.height;
                side = Side.RIGHT;
            } else {
                gfx.textRenderer().accept(TextAlignment.RIGHT, width() - 20, height() - rightY - 3 + icon.height / 2, name);

                rightY += 4 + icon.height;
                side = Side.LEFT;
            }
        }
    }

    private int width() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    private int height() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }
}
