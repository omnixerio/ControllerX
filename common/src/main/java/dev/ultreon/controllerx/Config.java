package dev.ultreon.controllerx;

import dev.ultreon.controllerx.api.input.keyboard.keyboard.KeyboardLayouts;

import java.io.IOException;
import java.nio.file.Files;

public class Config {
    private static Config instance;
    public float axisDeadZone = 0.3f;
    public boolean enableKeyboardHud = false;
    public boolean enableVirtualKeyboard = true;
    public String keyboardLayout = "QWERTY";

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
