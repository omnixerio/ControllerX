package dev.ultreon.controllerx.mixin.accessors;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(KeyMapping.Category.class)
public interface KeyMappingCategoryAccessor {
    @Accessor("SORT_ORDER")
    static List<String> getSortOrder() {
        throw new AssertionError("Accessor method getCategoryNames() is not implemented by mixin.");
    }
}
