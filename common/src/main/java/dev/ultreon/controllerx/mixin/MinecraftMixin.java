package dev.ultreon.controllerx.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.input.TouchInput;
import dev.ultreon.controllerx.mixin.accessors.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "pick", at = @At("RETURN"))
    private void controllerX$useTouchTarget(float partialTicks, CallbackInfo ci) {
        controllerX$applyTouchTarget();
    }

    /**
     * Input is sampled from the HUD renderer, which runs after {@code pick} for
     * the frame, but key mappings are consumed by {@code handleKeybinds} on the
     * next game tick. Apply the projected target again here so a tap released
     * between two frames doesn't use the stale crosshair result.
     */
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void controllerX$useTouchTargetForKeybinds(CallbackInfo ci) {
        controllerX$applyTouchTarget();
    }

    private void controllerX$applyTouchTarget() {
        ControllerX mod = ControllerX.get();
        if (mod == null || mod.touchInput == null) return;

        HitResult hit = mod.touchInput.getWorldHitResult();
        if (hit == null) return;

        MinecraftAccessor accessor = (MinecraftAccessor) this;
        accessor.controllerX$setHitResult(hit);
        accessor.controllerX$setCrosshairPickEntity(hit instanceof EntityHitResult entityHit ? entityHit.getEntity() : null);
    }

    /**
     * Touch gestures don't go through MouseHandler's mouse-grab path (their
     * synthetic mouse buttons are deliberately ignored), so don't let the
     * missing grab prevent continuous breaking while a finger is held down.
     */
    @WrapOperation(method = "handleKeybinds",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MouseHandler;isMouseGrabbed()Z"))
    private boolean controllerX$allowTouchBreaking(MouseHandler instance, Operation<Boolean> original) {
        ControllerX mod = ControllerX.get();
        if (mod != null && mod.touchInput != null && Config.get().enableTouchControls
                && mod.touchInput.isFingerDown()) {
            return true;
        }
        return original.call(instance);
    }
}
