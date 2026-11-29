package dev.ultreon.controllerx.impl.contexts;

import dev.ultreon.controllerx.ControllerX;
import net.minecraft.resources.Identifier;

public class VirtKeyboardControllerContext extends MenuControllerContext {
    public static final VirtKeyboardControllerContext INSTANCE = new VirtKeyboardControllerContext(ControllerX.res("virtual_keyboard"));

    public VirtKeyboardControllerContext(Identifier id) {
        super(id);
    }
}
