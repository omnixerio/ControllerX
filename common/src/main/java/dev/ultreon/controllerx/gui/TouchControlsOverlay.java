package dev.ultreon.controllerx.gui;

import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.input.TouchButton;
import dev.ultreon.controllerx.input.TouchInput;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/** Draws the textured virtual joystick and the on-screen action buttons. */
public final class TouchControlsOverlay {
    private static final Identifier JOYSTICK_FIELD = ControllerX.res("touch/joystick_field");
    private static final Identifier JOYSTICK_THUMB = ControllerX.res("touch/joystick_thumb");
    private static final Identifier BUTTON = ControllerX.res("touch/button");
    private static final Identifier BUTTON_PRESSED = ControllerX.res("touch/button_pressed");

    private final TouchInput touch;

    public TouchControlsOverlay(TouchInput touch) {
        this.touch = touch;
    }

    public void extractRenderState(@NotNull GuiGraphicsExtractor gfx, float partialTicks) {
        Config config = Config.get();
        if (!config.enableTouchControls) return;
        if (!config.showTouchControls && !touch.isRecentlyActive()) return;

        var center = touch.getJoystickCenter();
        var thumb = touch.getThumbPosition();
        int radius = TouchInput.JOYSTICK_RADIUS;

        // The field is a dedicated texture, the thumb is a separate sprite that
        // slides across it to show the current touch position.
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, JOYSTICK_FIELD,
                (int) center.x - radius, (int) center.y - radius, radius * 2, radius * 2);
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, JOYSTICK_THUMB,
                (int) thumb.x - TouchInput.THUMB_SIZE / 2,
                (int) thumb.y - TouchInput.THUMB_SIZE / 2,
                TouchInput.THUMB_SIZE, TouchInput.THUMB_SIZE);

        for (TouchButton button : TouchButton.values()) {
            TouchInput.Bounds bounds = touch.bounds(button);
            boolean pressed = touch.isPressed(button);

            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, pressed ? BUTTON_PRESSED : BUTTON,
                    bounds.x(), bounds.y(), bounds.width(), bounds.height());
            gfx.textRenderer().accept(TextAlignment.CENTER,
                    bounds.x() + bounds.width() / 2,
                    bounds.y() + bounds.height() / 2 - 4,
                    Component.translatable(button.getTranslationKey()));
        }
    }
}
