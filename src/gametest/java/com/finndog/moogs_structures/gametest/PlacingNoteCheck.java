package com.finndog.moogs_structures.gametest;

//? if <1.21.6 {
import com.finndog.moogs_structures.world.structures.GenericJigsawStructure;
import com.finndog.moogs_structures.world.structures.PlacingStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.ArrayList;
import java.util.List;

/**
 * An MSL structure whose piece throws while it places in a chunk must not leave its placing note behind on the
 * thread, or the next template placed there (vanilla's, another mod's) would get MSL's placement fixes. Below
 * 1.21.6, where the StructureStart mixin keeps that note. Shared by the Fabric and NeoForge game tests.
 */
public final class PlacingNoteCheck {
    private PlacingNoteCheck() { }

    public static List<String> run(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        //? if <1.21.2 {
        GenericJigsawStructure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).stream()
        //?} else {
        /*GenericJigsawStructure structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).stream()
        *///?}
                .filter(GenericJigsawStructure.class::isInstance).map(GenericJigsawStructure.class::cast)
                .findFirst().orElse(null);
        if (structure == null) {
            wrong.add("no MSL structure registered to place");
            return wrong;
        }

        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        ChunkPos chunk = new ChunkPos(origin);
        BoundingBox box = new BoundingBox(origin.getX(), origin.getY(), origin.getZ(), origin.getX() + 1, origin.getY() + 1, origin.getZ() + 1);
        Structure[] noteWhilePlacing = new Structure[1];
        boolean[] reached = new boolean[1];
        StructurePiece throwing = new StructurePiece(StructurePieceType.JIGSAW, 0, box) {
            @Override
            protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) { }

            @Override
            public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                    RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
                reached[0] = true;
                noteWhilePlacing[0] = PlacingStructure.get();
                throw new IllegalStateException("placing_note_cleared_on_failure: this piece fails on purpose");
            }
        };
        StructureStart start = new StructureStart(structure, chunk, 0, new PiecesContainer(List.of(throwing)));

        PlacingStructure.stop();
        boolean threw = false;
        try {
            start.placeInChunk(level, level.structureManager(), level.getChunkSource().getGenerator(), RandomSource.create(0), box, chunk);
        } catch (IllegalStateException expected) {
            threw = true;
        }
        GenericJigsawStructure left = PlacingStructure.get();
        PlacingStructure.stop();

        if (!reached[0]) wrong.add("the failing piece was never placed");
        if (!threw) wrong.add("the piece's failure didn't come out of placeInChunk");
        if (noteWhilePlacing[0] != structure) wrong.add("no placing note while the MSL structure placed (" + noteWhilePlacing[0] + ")");
        if (left != null) wrong.add("the placing note was left behind after the failed placement: " + left);
        return wrong;
    }
}
//?}
