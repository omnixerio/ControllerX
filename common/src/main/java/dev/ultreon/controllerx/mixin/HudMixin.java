package dev.ultreon.controllerx.mixin;

import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.api.input.InputType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {
    /** Touch actions target the finger position unless crosshair targeting is enabled. */
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void controllerX$hideCrosshairInTouchMode(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        ControllerX mod = ControllerX.get();
        if (mod == null || mod.getInputType() != InputType.TOUCHSCREEN) return;
        if (Config.get().shouldUseCrosshairInTouchMode()) return;

        ci.cancel();
    }
}
