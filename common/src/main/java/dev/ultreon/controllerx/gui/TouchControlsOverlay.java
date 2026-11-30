package dev.ultreon.controllerx.gui;

import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.api.input.InputType;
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
    private static final Identifier HOTBAR_OFFHAND_RIGHT = Identifier.withDefaultNamespace("hud/hotbar_offhand_right");
    private static final Identifier HOTBAR_INVENTORY_DOTS = ControllerX.res("hud/hotbar_inventory_dots");

    private static final int CLOSE_BUTTON_SIZE = 28;
    private static final int CLOSE_BUTTON_MARGIN = 8;

    private final TouchInput touch;

    public TouchControlsOverlay(TouchInput touch) {
        this.touch = touch;
    }

    public void extractRenderState(@NotNull GuiGraphicsExtractor gfx, float partialTicks) {
        Config config = Config.get();
        if (!config.enableTouchControls) return;
        if (!config.showTouchControls && !touch.isRecentlyActive()
                && ControllerX.get().getInputType() != InputType.TOUCHSCREEN) return;

        // The inventory button overlays the vanilla right offhand slot sprite.
        // It stays with the hotbar rather than the virtual action buttons so a
        // player can always reach their items while using touch controls.
        TouchInput.Bounds inventoryButton = TouchInput.inventoryButtonBounds(gfx.guiWidth(), gfx.guiHeight());
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_RIGHT,
                inventoryButton.x(), inventoryButton.y(), inventoryButton.width(), inventoryButton.height());
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_INVENTORY_DOTS,
                inventoryButton.x() + (inventoryButton.width() - 15) / 2 + 3,
                inventoryButton.y() + (inventoryButton.height() - 5) / 2 + 2, 15, 5);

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
                    Component.translatable(button.getTranslationKey()).withColor(pressed ? 0xffffffff : 0xff707485));
        }
    }

    /** Geometry of the screen close button, kept here so click handling and rendering agree. */
    public static TouchInput.Bounds closeButtonBounds(int guiWidth) {
        return new TouchInput.Bounds(guiWidth - CLOSE_BUTTON_MARGIN - CLOSE_BUTTON_SIZE,
                CLOSE_BUTTON_MARGIN, CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE);
    }

    /**
     * Draws the back button over open screens. Unlike the gameplay controls this
     * is only shown while the current input mode is touch, so keyboard and
     * controller users keep the vanilla screen layout.
     */
    public void extractScreenCloseButton(@NotNull GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        if (!Config.get().enableTouchControls) return;
        if (ControllerX.get().getInputType() != InputType.TOUCHSCREEN) return;

        TouchInput.Bounds bounds = closeButtonBounds(gfx.guiWidth());
        boolean pressed = ControllerX.get().touchInput.isAnyDown(bounds);
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, pressed ? BUTTON_PRESSED : BUTTON,
                bounds.x(), bounds.y(), bounds.width(), bounds.height());
        gfx.textRenderer().accept(TextAlignment.CENTER,
                bounds.x() + bounds.width() / 2,
                bounds.y() + bounds.height() / 2 - 4,
                Component.literal("×").withColor(pressed ? 0xffffffff : 0xff707485));
    }
}
