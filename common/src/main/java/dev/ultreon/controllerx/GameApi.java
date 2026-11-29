package dev.ultreon.controllerx;

import dev.ultreon.controllerx.mixin.accessors.ChatComponentAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class GameApi {
    public static int getChatYOffset() {
        return ((ChatComponentAccessor)Minecraft.getInstance().gui.hud.getChat()).lineHeight();
    }

    public static void scrollHotbar(int delta) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        int newSelected = player.getInventory().getSelectedSlot() + delta;
        if (newSelected < 0) newSelected = 8;
        else if (newSelected > 8) newSelected = 0;

        player.getInventory().setSelectedSlot(newSelected);
    }
}
