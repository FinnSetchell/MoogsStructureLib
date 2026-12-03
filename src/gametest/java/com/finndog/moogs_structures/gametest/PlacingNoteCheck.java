package com.finndog.moogs_structures.gametest;

//? if <1.21.6 {
import com.finndog.moogs_structures.world.structures.GenericJigsawStructure;
import com.finndog.moogs_structures.world.structures.PlacingStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryOps;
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

    /** An MSL structure; its piece is never laid out, so the template needn't exist. */
    private static final String STRUCTURE = "{\"type\":\"moogs_structures:moogs_structures_generic_jigsaw_structure\","
            + "\"start_pool\":{\"fallback\":\"minecraft:empty\",\"elements\":[{\"weight\":1,\"element\":{\"element_type\":\"minecraft:single_pool_element\","
            + "\"location\":\"moogs_structures:msl_test_piece\",\"processors\":\"minecraft:empty\",\"projection\":\"rigid\"}}]},"
            + "\"size\":1,\"start_height\":{\"absolute\":64},\"biomes\":\"#minecraft:is_overworld\",\"step\":\"surface_structures\",\"spawn_overrides\":{}}";

    public static List<String> run(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        // Its own MSL structure, decoded here: the test data's structures aren't registered on every version.
        Structure decoded = Structure.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, level.registryAccess()), JsonParser.parseString(STRUCTURE))
                .result().orElse(null);
        if (!(decoded instanceof GenericJigsawStructure structure)) {
            wrong.add("the test structure didn't decode as an MSL structure: " + decoded);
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
