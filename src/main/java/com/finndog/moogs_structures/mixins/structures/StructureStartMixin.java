package com.finndog.moogs_structures.mixins.structures;

//? if <1.21.6 {
import com.finndog.moogs_structures.world.structures.PlacingStructure;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
//?}
import com.finndog.moogs_structures.world.structures.terrainadaptation.EnhancedTerrainAdaptationStructure;
import com.finndog.moogs_structures.world.structures.terrainadaptation.beardifier.EnhancedBeardifierHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if <1.21.6 {
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
//?}
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(StructureStart.class)
public abstract class StructureStartMixin {

    @Shadow
    public abstract Structure getStructure();

    @Shadow
    public abstract List<StructurePiece> getPieces();

    /**
     * Widens the start's box to the reach of any piece's own terrain adaptation, which the structure's
     * adjustBoundingBox can't see as it only gets the box. The box decides the chunks that find the structure, so
     * without this the piece's shaped ground stops at the first chunk past the pieces in a flat wall.
     */
    @WrapOperation(method = "getBoundingBox", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/Structure;adjustBoundingBox(Lnet/minecraft/world/level/levelgen/structure/BoundingBox;)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"))
    private BoundingBox moogs_structures$reachPieceAdaptation(Structure structure, BoundingBox box, Operation<BoundingBox> original) {
        BoundingBox adjusted = original.call(structure, box);
        if (!(structure instanceof EnhancedTerrainAdaptationStructure)) {
            return adjusted;
        }
        int pieceReach = EnhancedBeardifierHelper.pieceOverrideReach(this.getPieces());
        if (pieceReach <= 0) {
            return adjusted;
        }
        BoundingBox reach = box.inflatedBy(pieceReach);
        return new BoundingBox(
                Math.min(adjusted.minX(), reach.minX()), Math.min(adjusted.minY(), reach.minY()), Math.min(adjusted.minZ(), reach.minZ()),
                Math.max(adjusted.maxX(), reach.maxX()), Math.max(adjusted.maxY(), reach.maxY()), Math.max(adjusted.maxZ(), reach.maxZ()));
    }

    //? if <1.21.6 {
    /**
     * Notes which structure is placing its pieces ({@link PlacingStructure}), so MSL's placement fixes only ever
     * touch MSL structures. Only on versions that need one: rails the game turns the wrong way, and liquid
     * settings before 1.21. The note is cleared however placing ends, so a failed placement leaves nothing behind
     * for the next template placed on the thread.
     */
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
    //?}
}
