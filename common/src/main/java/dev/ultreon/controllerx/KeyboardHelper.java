package dev.ultreon.controllerx;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.sdl.SDLKeycode;

public class KeyboardHelper {
    public static boolean isAltDown() {
        return InputConstants.isKeyDown(SDLKeycode.SDLK_LALT) || InputConstants.isKeyDown(SDLKeycode.SDLK_RALT);
    }

    public static boolean isCtrlDown() {
        return InputConstants.isKeyDown(SDLKeycode.SDLK_LCTRL) || InputConstants.isKeyDown(SDLKeycode.SDLK_RCTRL);
    }

    public static boolean isShiftDown() {
        return InputConstants.isKeyDown(SDLKeycode.SDLK_LSHIFT) || InputConstants.isKeyDown(SDLKeycode.SDLK_RSHIFT);
    }
}
