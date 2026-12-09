package com.finndog.moogs_structures.mixins.structures;

import com.finndog.moogs_structures.world.structures.CarverGuard;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
//? if <26.3 {
import net.minecraft.world.level.StructureManager;
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.spongepowered.asm.mixin.injection.At;
*///?}
//? if <1.21.2 {
import net.minecraft.world.level.levelgen.GenerationStep;
//?}
import org.spongepowered.asm.mixin.Mixin;

/**
 * Carves each chunk with the {@link CarverGuard} of the MSL structures that reach into it, so the carvers leave the
 * ground those structures keep. A chunk no such structure reaches into carves exactly as before.
 * Up to 26.2 the carvers ask the guard themselves ({@code WorldCarverGuardMixin}); from 26.3 they write into a
 * carving record, and the blocks the guard keeps are left out of it here.
 */
@Mixin(NoiseBasedChunkGenerator.class)
public class CarverGuardMixin {

    //? if <1.21.2 {
    @WrapMethod(method = "applyCarvers")
    private void moogs_structures_guardCarving(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager,
                                                   StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step,
                                                   Operation<Void> original) {
        CarverGuard.startCarving(CarverGuard.of(structureManager, chunk.getPos()));
        try {
            original.call(region, seed, randomState, biomeManager, structureManager, chunk, step);
        } finally {
            CarverGuard.stopCarving();
        }
    }
    //?}
    //? if >=1.21.2 <26.3 {
    /*@WrapMethod(method = "applyCarvers")
    private void moogs_structures_guardCarving(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager,
                                                   StructureManager structureManager, ChunkAccess chunk, Operation<Void> original) {
        CarverGuard.startCarving(CarverGuard.of(structureManager, chunk.getPos()));
        try {
            original.call(region, seed, randomState, biomeManager, structureManager, chunk);
        } finally {
            CarverGuard.stopCarving();
        }
    }
    *///?}
    //? if >=26.3 <26.4 {
    /*@WrapMethod(method = "generateCarvers")
    private void moogs_structures_guardCarving(ChunkAccess chunk, Blender blender, NoiseChunk noiseChunk, RandomState randomState,
                                                   BiomeManager biomeManager, WorldGenRegion region, MaterialRule materialRule,
                                                   Operation<Void> original) {
        CarverGuard.startCarving(CarverGuard.of(region, chunk));
        try {
            original.call(chunk, blender, noiseChunk, randomState, biomeManager, region, materialRule);
        } finally {
            CarverGuard.stopCarving();
        }
    }

    @WrapOperation(
            method = "generateCarvers",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/carver/WorldCarver;carve(Lnet/minecraft/world/level/levelgen/WorldGenerationContext;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/chunk/CarverOutput;)Z")
    )
    private boolean moogs_structures_carveAroundKeptBlocks(WorldCarver carver, WorldGenerationContext context, RandomSource random,
                                                            ChunkPos pos, ChunkPos source, CarverOutput output, Operation<Boolean> original) {
        CarverGuard guard = CarverGuard.carving();
        return original.call(carver, context, random, pos, source, guard == null ? output : guard.guarding(output));
    }
    *///?}
    //? if >=26.4 {
    /*// 26.4 renamed generateCarvers to generateCarvingMask and hands the carvers vertical anchors instead.
    @WrapMethod(method = "generateCarvingMask")
    private net.minecraft.world.level.chunk.CarvingMask moogs_structures_guardCarving(
            ChunkAccess chunk, Blender blender, RandomState randomState, WorldGenRegion region,
            net.minecraft.world.level.biome.NoiseBiomeResolver biomes, net.minecraft.world.level.LevelHeightAccessor heightAccessor,
            net.minecraft.world.level.levelgen.VerticalAnchor.Context anchors, Operation<net.minecraft.world.level.chunk.CarvingMask> original) {
        CarverGuard.startCarving(CarverGuard.of(region, chunk));
        try {
            return original.call(chunk, blender, randomState, region, biomes, heightAccessor, anchors);
        } finally {
            CarverGuard.stopCarving();
        }
    }

    @WrapOperation(
            method = "generateCarvingMask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/carver/WorldCarver;carve(Lnet/minecraft/world/level/levelgen/VerticalAnchor$Context;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/chunk/CarverOutput;)Z")
    )
    private boolean moogs_structures_carveAroundKeptBlocks(WorldCarver carver, net.minecraft.world.level.levelgen.VerticalAnchor.Context anchors, RandomSource random,
                                                            ChunkPos pos, ChunkPos source, CarverOutput output, Operation<Boolean> original) {
        CarverGuard guard = CarverGuard.carving();
        return original.call(carver, anchors, random, pos, source, guard == null ? output : guard.guarding(output));
    }
    *///?}
}
