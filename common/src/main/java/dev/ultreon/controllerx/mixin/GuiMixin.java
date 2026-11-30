package dev.ultreon.controllerx.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ultreon.controllerx.ControllerX;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public class GuiMixin {

    @WrapOperation(method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
                    ordinal = 0))
    private void extractRenderStateWithTooltipAndSubtitles(Screen instance, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, Operation<Void> original) {
        ControllerX self = ControllerX.get();

        if (self.input.isVirtualKeyboardOpen()) {
            self.virtualKeyboard.extractRenderState(graphics, mouseX, mouseY, a);
            original.call(instance, graphics, Integer.MIN_VALUE, Integer.MIN_VALUE, a);
            return;
        }
        self.controllerHud.extractRenderState(graphics, a);
        original.call(instance, graphics, mouseX, mouseY, a);
    }
}
