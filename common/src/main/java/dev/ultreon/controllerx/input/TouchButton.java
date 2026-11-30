package dev.ultreon.controllerx.input;

/**
 * Actions exposed by the on-screen touch controls. These are deliberately kept
 * separate from {@link dev.ultreon.controllerx.api.input.ControllerBoolean}:
 * gamepad bindings stay untouched, and touch input is applied directly to the
 * Minecraft input state.
 */
public enum TouchButton {
    JUMP("controllerx.touch.button.jump"),
    SNEAK("controllerx.touch.button.sneak"),
    SPRINT("controllerx.touch.button.sprint"),
    ATTACK("controllerx.touch.button.attack"),
    USE("controllerx.touch.button.use"),
    INVENTORY("controllerx.touch.button.inventory");

    private final String translationKey;

    TouchButton(String translationKey) {
        this.translationKey = translationKey;
    }

    public String getTranslationKey() {
        return translationKey;
    }
}
