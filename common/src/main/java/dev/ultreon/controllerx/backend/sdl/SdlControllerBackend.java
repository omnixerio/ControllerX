package dev.ultreon.controllerx.backend.sdl;

import dev.ultreon.controllerx.Config;
import dev.ultreon.controllerx.ControllerX;
import dev.ultreon.controllerx.api.input.*;
import dev.ultreon.controllerx.input.ControllerInput;
import org.intellij.lang.annotations.MagicConstant;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLStdinc;

import java.nio.IntBuffer;
import java.util.BitSet;

import static org.lwjgl.sdl.SDLGamepad.*;
import static org.lwjgl.sdl.SDLInit.*;

public class SdlControllerBackend implements IControllerBackend {
    private static final int OWNED_SUBSYSTEMS = SDL_INIT_GAMEPAD | SDL_INIT_JOYSTICK;

    private long sdlController;
    private SdlController connected;
    private ControllerInput input;
    private boolean initialized;

    private final BitSet pressedButtons = new BitSet(SDL_GAMEPAD_BUTTON_COUNT);

    public @MagicConstant(valuesFromClass = SDLGamepad.class) int sdlAxis(ControllerSignedFloat axis) {
        return switch (axis) {
            case LeftTrigger -> SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
            case RightTrigger -> SDL_GAMEPAD_AXIS_RIGHT_TRIGGER;
            case LeftStickX -> SDL_GAMEPAD_AXIS_LEFTX;
            case LeftStickY -> SDL_GAMEPAD_AXIS_LEFTY;
            case RightStickX -> SDL_GAMEPAD_AXIS_RIGHTX;
            case RightStickY -> SDL_GAMEPAD_AXIS_RIGHTY;
            default -> SDL_GAMEPAD_AXIS_INVALID;
        };
    }

    public @MagicConstant(valuesFromClass = SDLGamepad.class) int sdlButton(ControllerBoolean button) {
        return switch (button) {
            case A -> SDL_GAMEPAD_BUTTON_SOUTH;
            case B -> SDL_GAMEPAD_BUTTON_EAST;
            case X -> SDL_GAMEPAD_BUTTON_WEST;
            case Y -> SDL_GAMEPAD_BUTTON_NORTH;
            case Back -> SDL_GAMEPAD_BUTTON_BACK;
            case Start -> SDL_GAMEPAD_BUTTON_START;
            case Guide -> SDL_GAMEPAD_BUTTON_GUIDE;
            case Touchpad -> SDL_GAMEPAD_BUTTON_TOUCHPAD;
            case DpadLeft -> SDL_GAMEPAD_BUTTON_DPAD_LEFT;
            case DpadRight -> SDL_GAMEPAD_BUTTON_DPAD_RIGHT;
            case DpadUp -> SDL_GAMEPAD_BUTTON_DPAD_UP;
            case DpadDown -> SDL_GAMEPAD_BUTTON_DPAD_DOWN;
            case LeftStickClick -> SDL_GAMEPAD_BUTTON_LEFT_STICK;
            case RightStickClick -> SDL_GAMEPAD_BUTTON_RIGHT_STICK;
            case LeftShoulder -> SDL_GAMEPAD_BUTTON_LEFT_SHOULDER;
            case RightShoulder -> SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER;
            default -> SDL_GAMEPAD_BUTTON_INVALID;
        };
    }

    @Override
    public void update() {
        if (!initialized) return;

        if (input == null) {
            input = ControllerX.get().input;
            if (input == null) return;
        }

        SDL_UpdateGamepads();

        if (ControllerX.get().input != null) {
            ControllerBoolean.pollAll();
        }

        if (connected == null) {
            input.setController(0);
            if (connected == null)
                return;
        }

        if (!SDL_GamepadConnected(sdlController)) {
            SDL_CloseGamepad(sdlController);
            sdlController = 0;
            connected = null;
            input.unsetController();
            return;
        }

        for (int idx = SDL_GAMEPAD_BUTTON_SOUTH; idx < SDL_GAMEPAD_BUTTON_COUNT; idx++) {
            boolean pressed = SDL_GetGamepadButton(connected.sdlController(), idx);
            pressedButtons.set(idx, pressed);

            if (pressed) {
                ControllerX.get().setInputType(InputType.CONTROLLER);
            }
        }
    }

    @Override
    public Float getAxis(ControllerSignedFloat controllerAxis) {
        @MagicConstant(valuesFromClass = SDLGamepad.class) int axis = sdlAxis(controllerAxis);
        if (!initialized || axis == SDL_GAMEPAD_AXIS_INVALID || sdlController == 0) return null;
        float v = SDL_GetGamepadAxis(sdlController, axis) / 32767f;

        float deadZone = Config.get().axisDeadZone;
        int sign = v > 0 ? 1 : -1;
        v = Math.abs(v);
        if (v < deadZone) {
            v = Math.max(0, (v - deadZone) / (1 - deadZone)) * sign;
        } else {
            v *= sign;
        }

        if (v == 0) return 0f;

        return v;
    }

    @Override
    public boolean getButton(ControllerBoolean button) {
        int idx = sdlButton(button);
        if (!initialized || idx < 0 || sdlController == 0) return false;
        boolean pressed = SDL_GetGamepadButton(sdlController, idx);

        if (ControllerX.get().getInputType() == InputType.CONTROLLER) return pressed;

        return false;
    }

    @Override
    public boolean isConnected() {
        return initialized && sdlController != 0 && SDL_GamepadConnected(sdlController);
    }

    @Override
    public IController getController(int deviceIndex) {
        if (!initialized) return null;

        IntBuffer gamepads = SDL_GetGamepads();
        if (gamepads == null) return null;

        try {
            if (deviceIndex < 0 || deviceIndex >= gamepads.remaining()) return null;

            int instanceId = gamepads.get(deviceIndex);
            sdlController = SDL_OpenGamepad(instanceId);
            if (sdlController == 0) return null;

            short productId = SDL_GetGamepadProduct(sdlController);
            short vendorId = SDL_GetGamepadVendor(sdlController);
            String name = SDL_GetGamepadName(sdlController);
            String mapping = SDL_GetGamepadMapping(sdlController);

            SdlController controller = new SdlController(sdlController, deviceIndex, instanceId, productId, vendorId, name, mapping);
            connected = controller;
            return controller;
        } finally {
            SDLStdinc.SDL_free(gamepads);
        }
    }

    @Override
    public boolean isAnyButtonPressed() {
        return !pressedButtons.isEmpty();
    }

    @Override
    public void init() {
        if (initialized) return;

        // Minecraft owns SDL's video and event subsystems. Only take ownership of
        // the gamepad subsystems; calling SDL_Quit() from the mod would tear down
        // SDL while Minecraft still uses it and can crash the JVM with 0xC0000005.
        if (SDL_InitSubSystem(OWNED_SUBSYSTEMS)) {
            initialized = true;
        }
    }

    @Override
    public void quit() {
        if (sdlController != 0) {
            SDL_CloseGamepad(sdlController);
            sdlController = 0;
        }
        connected = null;
        pressedButtons.clear();
        input = null;

        // Minecraft owns SDL's lifetime and will call SDL_Quit() itself. Don't
        // shut down SDL subsystems here: doing so can leave Minecraft calling
        // into a half-destroyed SDL and crash the JVM with 0xC0000005.
        initialized = false;
    }
}
