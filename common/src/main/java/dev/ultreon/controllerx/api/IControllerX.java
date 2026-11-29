package dev.ultreon.controllerx.api;

import dev.ultreon.controllerx.api.config.IConfig;
import dev.ultreon.controllerx.api.input.IControllerInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

public interface IControllerX {
    String MOD_ID = "controllerx";

    static IControllerX get() {
        return ModGetter.getControllerX();
    }

    static Identifier res(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    double getEntityReach(LocalPlayer player);
    double getBlockReach(LocalPlayer player);

    IControllerMappings createMappings();

    IControllerInput getInput();

    IConfig createConfig(Identifier id, ControllerContext controllerContext);

    @ApiStatus.Internal
    ICxInternals getInternals();
}
