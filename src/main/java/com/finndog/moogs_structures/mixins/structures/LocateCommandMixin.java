package com.finndog.moogs_structures.mixins.structures;

import com.finndog.moogs_structures.config.MslConfig;
import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import com.finndog.moogs_structures.modinit.MoogsStructuresTags;
import com.finndog.moogs_structures.replacement.ReplacementAliases;
import com.finndog.moogs_structures.utils.VersionResolver;
import com.finndog.moogs_structures.world.structures.GenericJigsawStructure;
import com.finndog.moogs_structures.world.structures.placements.AdvancedRandomSpread;
import com.google.common.base.Stopwatch;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Pair;
//? if <1.21.11 {
import net.minecraft.Util;
//?} else {
/*import net.minecraft.util.Util;
*///?}
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.core.BlockPos;
//? if >=26.2 {
/*import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//? if <26.2 {
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.commands.LocateCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Mixin(LocateCommand.class)
public class LocateCommandMixin {

    @Final
    @Shadow
    private static DynamicCommandExceptionType ERROR_STRUCTURE_NOT_FOUND;

    /**
     * When a structure has been replaced, turned off by another mod's "disables" list or disabled via the Moogs
     * Structures config, doesn't generate
     * on this Minecraft version (mc_versions), or every set holding it is kept off by its replacement
     * preset's current state (generates), tell the player instead of running the vanilla
     * search (which has nothing left to find, and would run the full - up to 2000 chunk - radius
     * fruitlessly).
     */
    @Inject(
            method = "locateStructure(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/commands/arguments/ResourceOrTagKeyArgument$Result;)I",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void moogs_structures_interceptReplacedLocate(CommandSourceStack source,
                                                                ResourceOrTagKeyArgument.Result<Structure> result,
                                                                CallbackInfoReturnable<Integer> cir) {
        //? if <26.4 {
        result.unwrap().ifLeft(key -> {
        //?} else {
        /*// 26.4 hands over the holder instead of the key.
        result.unwrap().ifLeft(holder -> {
            ResourceKey<Structure> key = holder.key();
        *///?}
            //? if <1.21.11 {
            ResourceLocation id = key.location();
            //?} else {
            /*ResourceLocation id = key.identifier();
            *///?}
            var turnedOff = ReplaceVanillaManager.disabledBy(id);
            if (turnedOff.isPresent()) {
                String modName = turnedOff.get().modName();
                source.sendSuccess(() -> Component.literal(id + " is turned off by " + modName + "."), false);
                cir.setReturnValue(1);
                return;
            }
            if (MslConfig.get().isStructureDisabled(id)) {
                source.sendSuccess(() -> Component.literal(
                        id + " is disabled in the Moogs Structures config (config/moogs_structures.json)."), false);
                cir.setReturnValue(1);
                return;
            }
            //? if <1.21.2 {
            Structure structure = source.registryAccess().registryOrThrow(Registries.STRUCTURE).get(key);
            //?}
            //? if >=1.21.2 <26.4 {
            /*Structure structure = source.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(key);
            *///?}
            //? if >=26.4 {
            /*Structure structure = source.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(key);
            *///?}
            if (structure instanceof GenericJigsawStructure gated && !gated.generatesOnThisVersion()) {
                source.sendSuccess(() -> Component.literal(
                        id + " doesn't generate on Minecraft " + VersionResolver.getCurrentVersionString()
                                + " (only on " + gated.mcVersions.map(Object::toString).orElse("other versions") + ")."), false);
                cir.setReturnValue(1);
                return;
            }
            String offForReplacement = moogs_structures_offForReplacement(source, key);
            if (offForReplacement != null) {
                source.sendSuccess(() -> Component.literal(id + offForReplacement
                        + " in the Moogs Structures config (config/moogs_structures.json)."), false);
                cir.setReturnValue(1);
                return;
            }
            List<ReplaceVanillaManager.Replacement> active = ReplaceVanillaManager.getActiveReplacements(id);
            if (active.isEmpty()) return;
            // The generator redirects the search to the replacement, so vanilla finds something.
            if (ReplacementAliases.forVanilla(id).stream().anyMatch(r -> r.options().redirectLocate())) return;
            String replacementText = active.stream()
                    .map(ReplaceVanillaManager.Replacement::replacementStructure)
                    .filter(Objects::nonNull)
                    .map(ResourceLocation::toString)
                    .distinct()
                    .collect(Collectors.joining(" and "));
            String shown = replacementText.isEmpty() ? "a Moogs structure" : replacementText;
            source.sendSuccess(() -> Component.literal(
                    id + " has been replaced with " + shown +
                    ". You can change this in the Moogs Structures config (config/moogs_structures.json)."), false);
            cir.setReturnValue(1);
        });
    }

    /**
     * Why the structure can't generate now, when every set holding it is kept off by generates for the current state
     * of its replacement's preset; null when a set could still place it.
     */
    @Unique
    private static String moogs_structures_offForReplacement(CommandSourceStack source, ResourceKey<Structure> key) {
        //? if <1.21.2 {
        Registry<StructureSet> sets = source.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        //?}
        //? if >=1.21.2 <26.4 {
        /*Registry<StructureSet> sets = source.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
        *///?}
        //? if >=26.4 {
        /*Registry<StructureSet> sets = source.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
        *///?}
        AdvancedRandomSpread first = null;
        for (StructureSet set : sets) {
            if (set.structures().stream().noneMatch(entry -> entry.structure().is(key))) continue;
            if (!(set.placement() instanceof AdvancedRandomSpread spread) || !spread.isOffForReplacement()) return null;
            if (first == null) first = spread;
        }
        if (first == null || first.whenReplacing().isEmpty()) return null;
        AdvancedRandomSpread.ReplacementSpacing replacement = first.whenReplacing().get();
        String preset = ReplaceVanillaManager.presetName(replacement.modid(), replacement.vanillaKey())
                .orElse(replacement.modid() + "/" + replacement.vanillaKey());
        return first.generates() == AdvancedRandomSpread.Generates.WHEN_REPLACING
                ? " only generates while " + preset + " is on"
                : " doesn't generate while " + preset + " is on";
    }

    /**
     * Increases the radius that locate command works with
     * @author - TelepathicGrunt
     */
    @Inject(
            method = "locateStructure(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/commands/arguments/ResourceOrTagKeyArgument$Result;)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;findNearestMapStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)Lcom/mojang/datafixers/util/Pair;", ordinal = 0),
            locals = LocalCapture.CAPTURE_FAILSOFT,
            cancellable = true,
            require = 0
    )
    private static void moogs_structures_increaseLocateRadius(CommandSourceStack commandSourceStack,
                                                                  ResourceOrTagKeyArgument.Result<Structure> result,
                                                                  CallbackInfoReturnable<Integer> cir,
                                                                  Registry<Structure> registry,
                                                                  HolderSet<Structure> holderSet,
                                                                  BlockPos blockPos,
                                                                  ServerLevel serverLevel) throws CommandSyntaxException {
        if(holderSet.stream().anyMatch(configuredStructureFeatureHolder -> configuredStructureFeatureHolder.is(MoogsStructuresTags.LARGER_LOCATE_SEARCH))) {
            int increasedSearchRadius = 2000;
            Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
            Pair<BlockPos, Holder<Structure>> pair = serverLevel.getChunkSource().getGenerator().findNearestMapStructure(serverLevel, holderSet, blockPos, increasedSearchRadius, false);
            stopwatch.stop();
            if (pair == null) {
                throw ERROR_STRUCTURE_NOT_FOUND.create(result.asPrintable());
            }
            else {
                cir.setReturnValue(LocateCommand.showLocateResult(commandSourceStack, result, blockPos, pair, "commands.locate.structure.success", false, stopwatch.elapsed()));
            }
        }
    }
}