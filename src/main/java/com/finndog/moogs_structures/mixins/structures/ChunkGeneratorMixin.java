package com.finndog.moogs_structures.mixins.structures;

import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import com.finndog.moogs_structures.replacement.ReplacementAliases;
import com.finndog.moogs_structures.world.structures.placements.AdvancedRandomSpread;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.resources.ResourceKey;
//? if <1.21.11 {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.level.ServerLevel;
//? if <1.21.5 {
import net.minecraft.util.random.WeightedRandomList;
//?} else {
/*import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
*///?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
//? if >=26.3 {
/*import net.minecraft.world.level.Level;
*///?}
import net.minecraft.world.level.StructureManager;
//? if <26.3 {
import net.minecraft.world.level.biome.Biome;
//?}
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Lets a replacement structure spawn what the vanilla structure it stands in for would have spawned,
 * and points structure searches (/locate, explorer maps, dolphins, eyes of ender) at the replacement.
 * Those searches also skip MSL sets that are turned off.
 */
@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {

    @Inject(
            //? if <1.21.5 {
            method = "getMobsAt(Lnet/minecraft/core/Holder;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/random/WeightedRandomList;",
            //?}
            //? if >=1.21.5 <26.3 {
            /*method = "getMobsAt(Lnet/minecraft/core/Holder;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/random/WeightedList;",
            *///?}
            //? if >=26.3 {
            /*method = "getMobsAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/random/WeightedList;",
            *///?}
            at = @At("HEAD"),
            cancellable = true
    )
    //? if <26.3 {
    private void moogs_structures_inheritSpawnOverrides(Holder<Biome> biome, StructureManager structureManager, MobCategory mobCategory, BlockPos blockPos,
    //?} else {
    /*private void moogs_structures_inheritSpawnOverrides(Level level, StructureManager structureManager, MobCategory mobCategory, BlockPos blockPos,
    *///?}
                                                        //? if <1.21.5 {
                                                        CallbackInfoReturnable<WeightedRandomList<MobSpawnSettings.SpawnerData>> cir) {
                                                        //?} else {
                                                        /*CallbackInfoReturnable<WeightedList<MobSpawnSettings.SpawnerData>> cir) {
                                                        *///?}
        if (!ReplacementAliases.hasAny()) return;

        Map<Structure, LongSet> structuresAt = structureManager.getAllStructuresAt(blockPos);
        if (structuresAt.isEmpty()) return;

        ReplacementAliases.Snapshot aliases = ReplacementAliases.snapshot();
        //? if <1.21.2 {
        Registry<Structure> registry = structureManager.registryAccess().registryOrThrow(Registries.STRUCTURE);
        //?} else {
        /*Registry<Structure> registry = structureManager.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        *///?}

        for (Map.Entry<Structure, LongSet> entry : structuresAt.entrySet()) {
            Structure structure = entry.getKey();
            ResourceLocation id = registry.getKey(structure);
            if (id == null) continue;

            StructureSpawnOverride vanillaOverride = moogs_structures_inheritedOverride(
                    registry, aliases, id, structureManager, structure, entry.getValue(), blockPos, mobCategory);
            if (vanillaOverride == null) continue;

            StructureSpawnOverride ownOverride = structure.spawnOverrides().get(mobCategory);
            boolean ownApplies = ownOverride != null
                    && (ownOverride.boundingBox() == vanillaOverride.boundingBox()
                        || moogs_structures_insideStart(structureManager, structure, entry.getValue(), blockPos, ownOverride.boundingBox()));
            if (!ownApplies) {
                cir.setReturnValue(vanillaOverride.spawns());
                return;
            }

            //? if <1.21.5 {
            List<MobSpawnSettings.SpawnerData> merged = new ArrayList<>(ownOverride.spawns().unwrap());
            //?} else {
            /*List<Weighted<MobSpawnSettings.SpawnerData>> merged = new ArrayList<>(ownOverride.spawns().unwrap());
            *///?}
            Set<EntityType<?>> present = new HashSet<>();
            //? if <1.21.5 {
            for (MobSpawnSettings.SpawnerData data : merged) present.add(data.type);
            for (MobSpawnSettings.SpawnerData data : vanillaOverride.spawns().unwrap()) {
                if (present.add(data.type)) merged.add(data);
            //?} else {
            /*for (Weighted<MobSpawnSettings.SpawnerData> spawn : merged) present.add(spawn.value().type());
            for (Weighted<MobSpawnSettings.SpawnerData> spawn : vanillaOverride.spawns().unwrap()) {
                if (present.add(spawn.value().type())) merged.add(spawn);
            *///?}
            }
            //? if <1.21.5 {
            cir.setReturnValue(WeightedRandomList.create(merged));
            //?} else {
            /*cir.setReturnValue(WeightedList.of(merged));
            *///?}
            return;
        }
    }

    @Inject(
            method = "findNearestMapStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)Lcom/mojang/datafixers/util/Pair;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void moogs_structures_redirectStructureSearch(ServerLevel serverLevel, HolderSet<Structure> holderSet, BlockPos blockPos, int searchRadius, boolean skipKnownStructures,
                                                          CallbackInfoReturnable<Pair<BlockPos, Holder<Structure>>> cir) {
        if (!ReplacementAliases.hasAny()) return;

        ReplacementAliases.Snapshot aliases = ReplacementAliases.snapshot();
        //? if <1.21.2 {
        Registry<Structure> registry = serverLevel.registryAccess().registryOrThrow(Registries.STRUCTURE);
        //?} else {
        /*Registry<Structure> registry = serverLevel.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        *///?}
        Set<Holder<Structure>> redirected = new LinkedHashSet<>();
        boolean swapped = false;

        for (Holder<Structure> holder : holderSet) {
            //? if <1.21.11 {
            ResourceLocation id = holder.unwrapKey().map(ResourceKey::location).orElse(null);
            //?} else {
            /*ResourceLocation id = holder.unwrapKey().map(ResourceKey::identifier).orElse(null);
            *///?}
            // Every active replacement is searched in the vanilla structure's place, so the nearest one wins.
            List<Holder<Structure>> targets = new ArrayList<>();
            if (id != null) {
                for (ReplaceVanillaManager.Replacement replacement : aliases.forVanilla(id)) {
                    if (!replacement.options().redirectLocate()) continue;
                    registry
                            //? if <1.21.2 {
                            .getHolder(ResourceKey.create(Registries.STRUCTURE, replacement.replacementStructure()))
                            //?} else {
                            /*.get(ResourceKey.create(Registries.STRUCTURE, replacement.replacementStructure()))
                            *///?}
                            .ifPresent(targets::add);
                }
            }
            if (targets.isEmpty()) {
                redirected.add(holder);
            } else {
                redirected.addAll(targets);
                swapped = true;
            }
        }

        if (!swapped) return;

        // Safe to re-enter: the replacement ids have no alias of their own, so the second call runs vanilla.
        ChunkGenerator self = (ChunkGenerator) (Object) this;
        cir.setReturnValue(self.findNearestMapStructure(serverLevel, HolderSet.direct(List.copyOf(redirected)), blockPos, searchRadius, skipKnownStructures));
    }

    /**
     * A structure search (/locate, explorer maps, dolphins, eyes of ender) leaves out MSL's sets that are turned off
     * ({@link AdvancedRandomSpread#isDisabled()}), so with nothing else to search it finds nothing at once. Otherwise
     * vanilla reads every candidate chunk's saved structure data before the placement says no, tens of thousands of
     * them, which in land never visited makes an empty region file for each region in range. Other placements,
     * vanilla's and other mods', are searched as before.
     */
    @WrapOperation(
            method = "findNearestMapStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)Lcom/mojang/datafixers/util/Pair;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkGeneratorStructureState;getPlacementsForStructure(Lnet/minecraft/core/Holder;)Ljava/util/List;")
    )
    private List<StructurePlacement> moogs_structures_skipTurnedOffSets(ChunkGeneratorStructureState state, Holder<Structure> structure,
                                                                       Operation<List<StructurePlacement>> original) {
        List<StructurePlacement> placements = original.call(state, structure);
        if (placements.stream().noneMatch(ChunkGeneratorMixin::moogs_structures_turnedOff)) return placements;
        return placements.stream().filter(placement -> !moogs_structures_turnedOff(placement)).toList();
    }

    private static boolean moogs_structures_turnedOff(StructurePlacement placement) {
        return placement instanceof AdvancedRandomSpread spread && spread.isDisabled();
    }

    /**
     * The spawn override of the first vanilla structure this replacement stands in for that covers the
     * position, or null. A replacement can stand in for more than one vanilla structure.
     */
    private static StructureSpawnOverride moogs_structures_inheritedOverride(Registry<Structure> registry, ReplacementAliases.Snapshot aliases,
                                                                             ResourceLocation id, StructureManager structureManager, Structure structure,
                                                                             LongSet references, BlockPos blockPos, MobCategory mobCategory) {
        for (ReplaceVanillaManager.Replacement replacement : aliases.forReplacement(id)) {
            if (!replacement.options().inheritSpawnOverrides()) continue;
            //? if <1.21.2 {
            Structure vanilla = registry.get(replacement.vanillaStructure());
            //?} else {
            /*Structure vanilla = registry.getValue(replacement.vanillaStructure());
            *///?}
            if (vanilla == null) continue;
            StructureSpawnOverride override = vanilla.spawnOverrides().get(mobCategory);
            if (override != null && moogs_structures_insideStart(structureManager, structure, references, blockPos, override.boundingBox())) {
                return override;
            }
        }
        return null;
    }

    private static boolean moogs_structures_insideStart(StructureManager structureManager, Structure structure, LongSet references, BlockPos blockPos,
                                                        StructureSpawnOverride.BoundingBoxType boundingBox) {
        MutableBoolean inside = new MutableBoolean(false);
        Predicate<StructureStart> predicate = boundingBox == StructureSpawnOverride.BoundingBoxType.PIECE
                ? structureStart -> structureManager.structureHasPieceAt(blockPos, structureStart)
                : structureStart -> structureStart.getBoundingBox().isInside(blockPos);
        structureManager.fillStartsForStructure(structure, references, structureStart -> {
            if (inside.isFalse() && predicate.test(structureStart)) inside.setTrue();
        });
        return inside.isTrue();
    }
}
