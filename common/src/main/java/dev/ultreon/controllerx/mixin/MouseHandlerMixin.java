package dev.ultreon.controllerx.mixin;

import dev.ultreon.controllerx.ControllerX;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    /**
     * SDL delivers finger presses as mouse buttons too. Their event arrives
     * before TouchInput's next frame update, and vanilla would consume it as an
     * attack through the crosshair. Drop it while the finger is active (and on
     * the matching release) so only the projected touch gesture acts.
     */
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void controllerX$ignoreSyntheticTouchButtons(long handle, MouseButtonInfo info, int action, CallbackInfo ci) {
        ControllerX mod = ControllerX.get();
        if (mod == null || mod.touchInput == null || mod.input == null) return;
        if (Minecraft.getInstance().gui.screen() != null) return;
        if (mod.input.isVirtualKeyboardOpen()) return;
        if (mod.touchInput.shouldIgnoreSyntheticMouseButton()) ci.cancel();
    }
}
