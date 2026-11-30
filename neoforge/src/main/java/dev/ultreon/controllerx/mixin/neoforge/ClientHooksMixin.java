package dev.ultreon.controllerx.mixin.neoforge;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ultreon.controllerx.ControllerX;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientHooks.class)
public class ClientHooksMixin {
    /**
     * NeoForge routes screen extraction through ClientHooks instead of calling
     * Screen directly from Gui, so the common GuiMixin has no target here.
     * Ordinal 1 is the active screen; ordinal 0 is a stacked background layer.
     */
    @WrapOperation(method = "extractScreen",
            at = @At(value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/client/ClientHooks;extractScreenInternal(Lnet/minecraft/client/gui/screens/Screen;Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
                    ordinal = 1))
    private static void extractRenderStateWithTooltipAndSubtitles(Screen instance, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, Operation<Void> original) {
        ControllerX self = ControllerX.get();

        if (self.input.isVirtualKeyboardOpen()) {
            self.virtualKeyboard.extractRenderState(graphics, mouseX, mouseY, partialTick);
            original.call(instance, graphics, Integer.MIN_VALUE, Integer.MIN_VALUE, partialTick);
            return;
        }

        self.controllerHud.extractRenderState(graphics, partialTick);
        original.call(instance, graphics, mouseX, mouseY, partialTick);
    }
}
