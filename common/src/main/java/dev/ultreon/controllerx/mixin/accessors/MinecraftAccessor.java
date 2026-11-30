package dev.ultreon.controllerx.mixin.accessors;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Accessor("hitResult")
    void controllerX$setHitResult(HitResult hitResult);

    @Accessor("crosshairPickEntity")
    void controllerX$setCrosshairPickEntity(Entity entity);
}
