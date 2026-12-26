package com.finndog.moogs_structures.mixins.structures;

import com.finndog.moogs_structures.utils.TemplateLoadThreads;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Optional;

/**
 * Loads structure files on {@link TemplateLoadThreads}, so upgrading files from an older Minecraft can't freeze world
 * generation. This wraps the load itself and not the map lookup around it, which other mods such as ModernFix replace.
 */
@Mixin(StructureTemplateManager.class)
public class StructureTemplateManagerMixin {

    @WrapMethod(method = "tryLoad")
    private Optional<StructureTemplate> moogs_structures$loadOffWorldgenThread(ResourceLocation id, Operation<Optional<StructureTemplate>> original) {
        return TemplateLoadThreads.call(() -> original.call(id));
    }
}
