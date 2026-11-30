package dev.ultreon.controllerx.neoforge;

import dev.architectury.platform.hooks.EventBusesHooks;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import dev.ultreon.controllerx.ControllerX;
import net.neoforged.fml.common.Mod;

@Mod(ControllerX.MOD_ID)
public class ControllerXNeoForge {
    public ControllerXNeoForge() {
        // Submit our event bus to let architectury register our content on the right time
        EnvExecutor.runInEnv(Env.CLIENT, () -> ControllerXNeoForgeClient::init);
    }
}