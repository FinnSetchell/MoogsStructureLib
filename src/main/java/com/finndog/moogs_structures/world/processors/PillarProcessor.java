package com.finndog.moogs_structures.world.processors;

//? if <26.2 {
import com.finndog.moogs_structures.modinit.MoogsStructuresProcessors;
//?}
import com.finndog.moogs_structures.utils.GeneralUtils;
import com.finndog.moogs_structures.world.randomize.BlockStateRandomizer;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
//? if >=1.20.6 {
import com.mojang.serialization.MapCodec;
//?} else {
/*import com.mojang.serialization.Codec;
*///?}
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.2 {
/*import net.minecraft.core.Holder;
*///?}
import net.minecraft.core.registries.Registries;
//? if >=1.21.2 {
/*import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
//? if >=1.21.5 {
/*import net.minecraft.world.level.block.Block;
*///?}
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
//? if <26.2 {
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
//?}
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Extends a pillar downward (default) from a trigger marker block, replacing any non-occluding
 * blocks (air, lava/water, plants, etc.) until it hits solid ground, bedrock or a block with a block entity.
 * Ported from RepurposedStructures' PillarProcessor (TelepathicGrunt) to MSL.
 */
//? if <26.2 {
public class PillarProcessor extends StructureProcessor {
//?} else {
/*public class PillarProcessor implements StructureProcessor {
*///?}
    //? if >=1.21.1 {
    private static final ResourceLocation EMPTY_RL = ResourceLocation.fromNamespaceAndPath("minecraft", "empty");
    //?} else {
    /*private static final ResourceLocation EMPTY_RL = new ResourceLocation("minecraft", "empty");
    *///?}

    // Wrap vanilla BlockState codec so datapacks authored against legacy block names
    // (e.g. minecraft:chain) still resolve on a newer MC where the block was renamed
    // (e.g. minecraft:iron_chain starting around MC 1.21.9). Runtime-aware: no-op when
    // the modern alias isn't registered on this MC version.
    private static final Codec<BlockState> BLOCK_STATE_CODEC = BlockAliasCompatCodec.wrap(BlockState.CODEC);

    //? if >=1.20.6 <26.2 {
    public static final MapCodec<PillarProcessor> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
    //?}
    //? if <1.20.6 {
    /*public static final Codec<PillarProcessor> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
    *///?}
    //? if >=26.2 {
    /*public static final MapCodec<PillarProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
    *///?}
            Codec.mapPair(BLOCK_STATE_CODEC.fieldOf("trigger"), BLOCK_STATE_CODEC.fieldOf("replacement"))
                    .codec().listOf()
                    .xmap((list) -> list.stream().collect(Collectors.toMap(Pair::getFirst, Pair::getSecond)),
                            (map) -> map.entrySet().stream().map((entry) -> Pair.of(entry.getKey(), entry.getValue())).collect(Collectors.toList()))
                    .fieldOf("pillar_trigger_and_replacements")
                    .forGetter((processor) -> processor.pillarTriggerAndReplacementBlocks),
            ResourceLocation.CODEC.optionalFieldOf("pillar_processor_list", EMPTY_RL).forGetter(processor -> processor.processorList),
            Direction.CODEC.optionalFieldOf("direction", Direction.DOWN).forGetter(processor -> processor.direction),
            BLOCK_STATE_CODEC.optionalFieldOf("original_replaced_block").forGetter(processor -> processor.originalReplacedBlock),
            Codec.INT.optionalFieldOf("pillar_length", 1000).forGetter(config -> config.pillarLength),
            Codec.BOOL.optionalFieldOf("forced_placement", false).forGetter(config -> config.forcePlacement),
            BlockStateRandomizer.CODEC.optionalFieldOf("pillar_state_randomizer").forGetter(config -> config.pillarRandomizer))
    .apply(instance, instance.stable(PillarProcessor::new)));

    public final Map<BlockState, BlockState> pillarTriggerAndReplacementBlocks;
    public final Optional<BlockState> originalReplacedBlock;
    public final ResourceLocation processorList;
    public final Direction direction;
    public final int pillarLength;
    public final boolean forcePlacement;
    public final Optional<BlockStateRandomizer> pillarRandomizer;

    private PillarProcessor(Map<BlockState, BlockState> pillarTriggerAndReplacementBlocks,
                            ResourceLocation processorList,
                            Direction direction,
                            Optional<BlockState> originalReplacedBlock,
                            int pillarLength,
                            boolean forcePlacement,
                            Optional<BlockStateRandomizer> pillarRandomizer)
    {
        this.pillarTriggerAndReplacementBlocks = pillarTriggerAndReplacementBlocks;
        this.processorList = processorList;
        this.direction = direction;
        this.originalReplacedBlock = originalReplacedBlock;
        this.pillarLength = pillarLength;
        this.forcePlacement = forcePlacement;
        this.pillarRandomizer = pillarRandomizer;
    }

    @Override
    //? if <26.2 {
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader levelReader, BlockPos templateOffset, BlockPos worldOffset, StructureTemplate.StructureBlockInfo structureBlockInfoLocal, StructureTemplate.StructureBlockInfo structureBlockInfoWorld, StructurePlaceSettings structurePlacementData) {
    //?} else {
    /*public StructureTemplate.StructureBlockInfo processBlock(LevelReader levelReader, BlockPos targetPosition, BlockPos referencePos, BlockPos templateRelativePos, StructureTemplate.StructureBlockInfo processedBlockInfo, StructurePlaceSettings structurePlacementData) {
    *///?}

        //? if <26.2 {
        BlockState blockState = structureBlockInfoWorld.state();
        //?} else {
        /*BlockState blockState = processedBlockInfo.state();
        *///?}
        if (pillarTriggerAndReplacementBlocks.containsKey(blockState)) {
            //? if <26.2 {
            BlockPos worldPos = structureBlockInfoWorld.pos();
            //?} else {
            /*BlockPos worldPos = processedBlockInfo.pos();
            *///?}

            BlockState replacementState = pillarTriggerAndReplacementBlocks.get(blockState);
            BlockState originalReplacementState = originalReplacedBlock.orElse(replacementState);
            BlockPos.MutableBlockPos currentPos = new BlockPos.MutableBlockPos().set(worldPos);
            StructureProcessorList structureProcessorList = null;
            if(processorList != null && !processorList.equals(EMPTY_RL)) {
                //? if <1.21.2 {
                structureProcessorList = levelReader.registryAccess().registry(Registries.PROCESSOR_LIST).get().get(processorList);
                //?} else {
                /*structureProcessorList = levelReader.registryAccess()
                        .lookupOrThrow(Registries.PROCESSOR_LIST)
                        .get(ResourceKey.create(Registries.PROCESSOR_LIST, processorList))
                        .map(Holder::value)
                        .orElse(null);
                *///?}
            }

            //? if <26.1.2 {
            if(levelReader instanceof WorldGenRegion worldGenRegion && !worldGenRegion.getCenter().equals(new ChunkPos(currentPos))) {
            //?} else {
            /*if(levelReader instanceof WorldGenRegion worldGenRegion && !worldGenRegion.getCenter().equals(new ChunkPos(currentPos.getX() >> 4, currentPos.getZ() >> 4))) {
            *///?}
                return getReturnBlock(worldPos, originalReplacementState);
            }

            int terrainY = Integer.MIN_VALUE;
            if(direction == Direction.DOWN && !forcePlacement) {
                terrainY = GeneralUtils.getFirstLandYFromPos(levelReader, worldPos);
                //? if <1.21.2 {
                if(terrainY <= levelReader.getMinBuildHeight() && pillarLength + 2 >= worldPos.getY() - levelReader.getMinBuildHeight()) {
                //?} else {
                /*if(terrainY <= levelReader.getMinY() && pillarLength + 2 >= worldPos.getY() - levelReader.getMinY()) {
                *///?}
                    // Replaces the data block itself
                    return getReturnBlock(worldPos, originalReplacementState);
                }
            }

            // Creates the pillars in the world that replaces air and liquids.
            // Start checking from the block in the pillar's own direction (below for DOWN, above for UP).
            // A block with a block entity (a brewing stand, a skull, a chest another piece placed) stops the
            // pillar: it is written straight into the chunk, which would leave that block entity behind.
            BlockState currentBlock = levelReader.getBlockState(worldPos.relative(direction));
            while(((forcePlacement && currentBlock.getBlock().defaultDestroyTime() >= 0) || !currentBlock.canOcclude()) &&
                !currentBlock.hasBlockEntity() &&
                (forcePlacement || currentPos.getY() >= terrainY) &&
                !levelReader.isOutsideBuildHeight(currentPos.getY()) &&
                currentPos.closerThan(worldPos, pillarLength)
            ) {
                BlockState fillState = pillarRandomizer.isPresent()
                        ? pillarRandomizer.get().get(structurePlacementData.getRandom(currentPos), currentPos.getY())
                        : replacementState;
                //? if <26.2 {
                StructureTemplate.StructureBlockInfo newPillarState1 = new StructureTemplate.StructureBlockInfo(currentPos.subtract(worldPos).offset(templateOffset), fillState, null);
                StructureTemplate.StructureBlockInfo newPillarState2 = new StructureTemplate.StructureBlockInfo(currentPos.immutable(), fillState, null);
                //?} else {
                /*BlockPos pillarTemplateRelativePos = currentPos.subtract(worldPos).offset(targetPosition);
                StructureTemplate.StructureBlockInfo newPillarState = new StructureTemplate.StructureBlockInfo(currentPos.immutable(), fillState, null);
                *///?}

                if(structureProcessorList != null) {
                    for(StructureProcessor processor : structureProcessorList.list()) {
                        //? if <26.2 {
                        if(newPillarState2 == null) {
                        //?} else {
                        /*if(newPillarState == null) {
                        *///?}
                            break;
                        }
                        //? if <26.2 {
                        newPillarState2 = processor.processBlock(levelReader, newPillarState1.pos(), newPillarState2.pos(), newPillarState1, newPillarState2, structurePlacementData);
                        //?} else {
                        /*newPillarState = processor.processBlock(levelReader, targetPosition, referencePos, pillarTemplateRelativePos, newPillarState, structurePlacementData);
                        *///?}
                    }
                }

                //? if <26.2 {
                if(newPillarState2 != null) {
                //?}
                    //? if <1.21.5 {
                    levelReader.getChunk(currentPos).setBlockState(currentPos, newPillarState2.state(), false);
                    //?}
                    //? if >=1.21.5 <26.2 {
                    /*levelReader.getChunk(currentPos).setBlockState(currentPos, newPillarState2.state(), Block.UPDATE_CLIENTS);
                    *///?}
                //? if >=26.2 {
                /*if(newPillarState != null) {
                    levelReader.getChunk(currentPos).setBlockState(currentPos, newPillarState.state(), Block.UPDATE_CLIENTS);
                *///?}
                }

                currentPos.move(direction);
                currentBlock = levelReader.getBlockState(currentPos);
            }

            // Replaces the data block itself
            return getReturnBlock(worldPos, originalReplacementState);
        }

        //? if <26.2 {
        return structureBlockInfoWorld;
        //?} else {
        /*return processedBlockInfo;
        *///?}
    }

    private static StructureTemplate.StructureBlockInfo getReturnBlock(BlockPos worldPos, BlockState originalReplacementState) {
        return originalReplacementState == null || originalReplacementState.is(Blocks.STRUCTURE_VOID) ?
                null : new StructureTemplate.StructureBlockInfo(worldPos, originalReplacementState, null);
    }

    @Override
    //? if <26.2 {
    protected StructureProcessorType<?> getType() {
        return MoogsStructuresProcessors.PILLAR_PROCESSOR.get();
    //?} else {
    /*public MapCodec<PillarProcessor> codec() {
        return MAP_CODEC;
    *///?}
    }
}
