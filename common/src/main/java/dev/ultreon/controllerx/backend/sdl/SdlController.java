package dev.ultreon.controllerx.backend.sdl;

import dev.ultreon.controllerx.api.input.IController;

public record SdlController(long sdlController, int deviceIndex, int instanceId, short productId, short vendorId,
                            String name, String mapping) implements IController {
}
