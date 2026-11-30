package dev.ultreon.controllerx;

import dev.ultreon.controllerx.api.input.keyboard.keyboard.KeyboardLayouts;

import java.io.IOException;
import java.nio.file.Files;

public class Config {
    private static Config instance;
    public float axisDeadZone = 0.3f;
    public boolean enableKeyboardHud = false;
    public boolean enableControllerHud = true;
    public boolean enableVirtualKeyboard = true;
    public String keyboardLayout = "QWERTY";

    public boolean enableTouchControls = true;
    public boolean showTouchControls = false;
    public boolean useCrosshairInTouchMode = false;
    public boolean useWasdJoystick = false;
    public boolean fullMultiplayerSupport = false;
    public float touchDeadzone = 8.0f;
    public float touchJoystickDeadZone = 0.12f;
    public float touchLookSensitivity = 1.0f;

    /** Full multiplayer mode forces both multiplayer-friendly input options on. */
    public boolean shouldUseCrosshairInTouchMode() {
        return useCrosshairInTouchMode || fullMultiplayerSupport;
    }

    public boolean shouldUseWasdJoystick() {
        return useWasdJoystick || fullMultiplayerSupport;
    }

    public void save() {
        String json = ControllerX.GSON.toJson(this, Config.class);

        try {
            Files.write(ModPaths.CONFIG, json.getBytes());
        } catch (IOException e) {
            ControllerX.LOGGER.error("Failed to save config", e);
        }
    }

    public static Config get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        if (Files.exists(ModPaths.CONFIG)) {
            loadExisting();
        } else {
            firstLoad();
        }
    }

    private static void loadExisting() {
        try {
            instance = ControllerX.GSON.fromJson(Files.readString(ModPaths.CONFIG), Config.class);
            if (instance == null) instance = new Config();
            instance.normalize();
            instance.save();
        } catch (IOException e) {
            ControllerX.LOGGER.error("Failed to load config", e);
            instance = new Config();
        }
    }

    private void normalize() {
        if (keyboardLayout == null || !isValidLayout(keyboardLayout)) {
            keyboardLayout = "QWERTY";
        } else {
            keyboardLayout = keyboardLayout.toUpperCase(java.util.Locale.ROOT);
        }

        if (!Float.isFinite(axisDeadZone)) axisDeadZone = 0.3f;
        axisDeadZone = Math.max(0F, Math.min(0.9F, axisDeadZone));

        if (!Float.isFinite(touchDeadzone)) touchDeadzone = 8.0f;
        touchDeadzone = Math.max(0F, Math.min(64F, touchDeadzone));

        if (!Float.isFinite(touchJoystickDeadZone)) touchJoystickDeadZone = 0.12f;
        touchJoystickDeadZone = Math.max(0F, Math.min(0.9F, touchJoystickDeadZone));

        if (!Float.isFinite(touchLookSensitivity)) touchLookSensitivity = 1.0f;
        touchLookSensitivity = Math.max(0.1F, Math.min(4F, touchLookSensitivity));
    }

    private static boolean isValidLayout(String name) {
        for (String layout : KeyboardLayouts.names()) {
            if (layout.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public static void firstLoad() {
        instance = new Config();
        instance.save();
    }
}
