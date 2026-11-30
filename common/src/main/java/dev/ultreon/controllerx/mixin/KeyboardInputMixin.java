package dev.ultreon.controllerx.mixin;

import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.input.ControllerInput;
import dev.ultreon.controllerx.api.input.InputType;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
    @Unique
    private boolean controllerX$wasJumpByController = false;

    @Inject(method = "tick", at = @At("RETURN"))
    private void onTick(CallbackInfo ci) {
        ControllerInput input = ControllerX.get().input;
        if (ControllerX.get().getInputType() == InputType.CONTROLLER
                || ControllerX.get().getInputType() == InputType.TOUCHSCREEN) {
            if (input.getMoveVector().x != 0f || input.getMoveVector().y != 0f) {
                moveVector = input.getMoveVector();
            }
            if (input.keyPresses.jump()) controllerX$wasJumpByController = true;
            if (controllerX$wasJumpByController) this.keyPresses = new Input(input.keyPresses.forward(), input.keyPresses.backward(), input.keyPresses.left(), input.keyPresses.right(), true, input.keyPresses.shift(), input.keyPresses.sprint());
            if (!input.keyPresses.jump()) controllerX$wasJumpByController = false;
        }
    }
}
