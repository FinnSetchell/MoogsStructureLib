//? if <1.21.6 {
package com.finndog.moogs_structures.mixins.structures;

import com.finndog.moogs_structures.world.structures.PlacingStructure;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Notes which structure is placing its pieces ({@link PlacingStructure}), so MSL's placement fixes only ever
 * touch MSL structures. Only on versions that need one: rails the game turns the wrong way, and liquid
 * settings before 1.21. The note is cleared however placing ends, so a failed placement leaves nothing behind
 * for the next template placed on the thread.
 */
@Mixin(StructureStart.class)
public abstract class StructureStartMixin {

    @Shadow
    public abstract Structure getStructure();

    @WrapMethod(method = "placeInChunk")
    private void moogs_structures$notePlacing(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                              RandomSource random, BoundingBox box, ChunkPos chunkPos, Operation<Void> original) {
        PlacingStructure.start(this.getStructure());
        try {
            original.call(level, structureManager, generator, random, box, chunkPos);
        } finally {
            PlacingStructure.stop();
        }
    }
}
//?}
