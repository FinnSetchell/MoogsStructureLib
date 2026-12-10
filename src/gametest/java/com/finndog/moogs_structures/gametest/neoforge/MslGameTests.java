//? if >=1.21.1 {
package com.finndog.moogs_structures.gametest.neoforge;

import com.finndog.moogs_structures.mixins.structures.SinglePoolElementAccessor;
import com.finndog.moogs_structures.utils.BoxOctree;
import com.finndog.moogs_structures.config.MslConfig;
import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import com.finndog.moogs_structures.gametest.SpawnerMobNbtCheck;
//? if <1.21.6 {
import com.finndog.moogs_structures.gametest.PlacingNoteCheck;
//?}
import com.finndog.moogs_structures.utils.GeneralUtils;
import com.finndog.moogs_structures.utils.VersionResolver;
import com.finndog.moogs_structures.world.processors.RailRotationProcessor;
import com.finndog.moogs_structures.world.structures.pieces.PieceLimitedJigsawManager;
import com.finndog.moogs_structures.world.structures.CarverGuard;
import com.finndog.moogs_structures.world.structures.GenericJigsawStructure;
import com.finndog.moogs_structures.world.structures.GenericNetherJigsawStructure;
import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.finndog.moogs_structures.world.structures.placements.AdvancedRandomSpread;
import com.finndog.moogs_structures.world.structures.pieces.LiquidBelow;
import com.finndog.moogs_structures.world.structures.pieces.VersionAwareSinglePoolElement;
import com.finndog.moogs_structures.world.structures.terrainadaptation.AdaptationArea;
import com.finndog.moogs_structures.world.structures.terrainadaptation.EnhancedTerrainAdaptation;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.IntBinaryOperator;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
//? if <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.5 {
/*import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
*///?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.entity.Entity;
//? if >=1.21.2 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
//? if >=26.3 {
/*import net.minecraft.world.level.biome.BiomeResolver;
*///?}
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkAccess;
//? if <26.3 {
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.DensityFunction;
//?}
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
//? if <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

/**
 * MSL's deterministic checks, on a headless game test server: what its codecs refuse (and the message),
 * what its version ranges pick, and what its terrain-reading processors do to a template placed over
 * ground built in the test's own arena.
 *
 * <p>Each test is one static method; below 1.21.5 the annotations register them, from 1.21.5 the event
 * registers the same methods as test instances. Run with {@code ./gradlew :<node>:runGameTestServer}.
 */
//? if <1.21.5 {
@GameTestHolder("moogs_structures")
@PrefixGameTestTemplate(false)
//?}
//? if <1.21.10 {
@EventBusSubscriber(modid = "moogs_structures", bus = EventBusSubscriber.Bus.MOD)
//?} else {
/*@EventBusSubscriber(modid = "moogs_structures")
*///?}
public class MslGameTests {
    /** An empty 24 x 16 x 24 arena of air, so each test starts on nothing it didn't build. */
    private static final String ARENA = "msl_arena";

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        // Only in a game test run: a registered test instance has to sync to joining clients (1.21.5+).
        if (System.getProperty("neoforge.enabledGameTestNamespaces") == null) {
            return;
        }
        //? if <1.21.5 {
        event.register(MslGameTests.class);
        //?} else {
        /*var env = event.registerEnvironment(id("msl_tests"), new TestEnvironmentDefinition.AllOf());
        for (Map.Entry<String, Consumer<GameTestHelper>> test : tests().entrySet()) {
            String name = test.getKey();
            event.registerTest(id(name), new GameTestInstance(new TestData<>(env, id(ARENA), 100, 0, true)) {
                @Override
                public void run(GameTestHelper helper) {
                    test.getValue().accept(helper);
                }

                @Override
                public MapCodec<? extends GameTestInstance> codec() {
                    throw new UnsupportedOperationException();
                }

                @Override
                protected MutableComponent typeDescription() {
                    return Component.literal("MslGameTests " + name);
                }
            });
        }
        *///?}
    }

    /** Every test by its name, for the 1.21.5+ registration. */
    static Map<String, Consumer<GameTestHelper>> tests() {
        Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("follow_floor_search_range", MslGameTests::followFloorSearchRange);
        tests.put("adaptation_area_refusals", MslGameTests::adaptationAreaRefusals);
        tests.put("footprint_follows_a_reloaded_template", MslGameTests::footprintFollowsAReloadedTemplate);
        tests.put("terrain_adaptation_values", MslGameTests::terrainAdaptationValues);
        tests.put("versioned_element_needs_a_template", MslGameTests::versionedElementNeedsATemplate);
        tests.put("version_ranges", MslGameTests::versionRanges);
        tests.put("spread_spacing_above_separation", MslGameTests::spreadSpacingAboveSeparation);
        tests.put("spread_generates_values", MslGameTests::spreadGeneratesValues);
        tests.put("nether_y_allowance_order", MslGameTests::netherYAllowanceOrder);
        tests.put("rail_rotation_every_shape", MslGameTests::railRotationEveryShape);
        tests.put("follow_floor_onto_a_step", MslGameTests::followFloorOntoAStep);
        tests.put("pillar_down_to_ground", MslGameTests::pillarDownToGround);
        tests.put("pillar_fills_only_replaceable_space", MslGameTests::pillarFillsOnlyReplaceableSpace);
        tests.put("pillar_forced_replaces_cleanly", MslGameTests::pillarForcedReplacesCleanly);
        tests.put("rail_slope_towards_higher_ground", MslGameTests::railSlopeTowardsHigherGround);
        tests.put("jigsaw_joint_rules", MslGameTests::jigsawJointRules);
        tests.put("box_octree_matches_every_box", MslGameTests::boxOctreeMatchesEveryBox);
        tests.put("start_reroll_places_the_new_piece", MslGameTests::startRerollPlacesTheNewPiece);
        tests.put("start_reroll_frees_the_old_room", MslGameTests::startRerollFreesTheOldRoom);
        tests.put("start_reroll_tries_100_times", MslGameTests::startRerollTries100Times);
        tests.put("start_reroll_grounds_the_new_piece", MslGameTests::startRerollGroundsTheNewPiece);
        tests.put("jigsaw_junction_projections", MslGameTests::jigsawJunctionProjections);
        tests.put("mirrored_jigsaws_face_out", MslGameTests::mirroredJigsawsFaceOut);
        tests.put("placement_field_values", MslGameTests::placementFieldValues);
        tests.put("mc_versions_gate_biomes", MslGameTests::mcVersionsGateBiomes);
        tests.put("version_gated_set_turned_off", MslGameTests::versionGatedSetTurnedOff);
        tests.put("liquid_check_at_start_piece_centre", MslGameTests::liquidCheckAtStartPieceCentre);
        tests.put("nether_structures_stay_under_the_roof", MslGameTests::netherStructuresStayUnderTheRoof);
        tests.put("nether_lowest_corner", MslGameTests::netherLowestCorner);
        tests.put("hanging_structure_placement", MslGameTests::hangingStructurePlacement);
        tests.put("carvers_leave_protected_ground", MslGameTests::carversLeaveProtectedGround);
        tests.put("footprint_in_liquid_share", MslGameTests::footprintInLiquidShare);
        tests.put("nether_footprint_in_liquid", MslGameTests::netherFootprintInLiquid);
        tests.put("biome_radius_reads_the_corner_height", MslGameTests::biomeRadiusReadsTheCornerHeight);
        tests.put("disabled_set_skipped_by_searches", MslGameTests::disabledSetSkippedBySearches);
        tests.put("sets_follow_their_replacement", MslGameTests::setsFollowTheirReplacement);
        tests.put("set_off_for_its_replacement_pushes_nothing_away", MslGameTests::setOffForItsReplacementPushesNothingAway);
        tests.put("super_exclusion_zone_avoids_several_sets", MslGameTests::superExclusionZoneAvoidsSeveralSets);
        tests.put("replaced_set_pushes_nothing_away", MslGameTests::replacedSetPushesNothingAway);
        tests.put("disabled_structure_is_turned_off", MslGameTests::disabledStructureIsTurnedOff);
        tests.put("presets_of_absent_mods_are_kept", MslGameTests::presetsOfAbsentModsAreKept);
        tests.put("disables_reach_only_msl_structures", MslGameTests::disablesReachOnlyMslStructures);
        tests.put("disabled_id_matching_nothing_is_harmless", MslGameTests::disabledIdMatchingNothingIsHarmless);
        tests.put("locate_names_the_mod_that_turned_it_off", MslGameTests::locateNamesTheModThatTurnedItOff);
        tests.put("cached_height_matches_the_generator", MslGameTests::cachedHeightMatchesTheGenerator);
        tests.put("height_cache_lets_go_of_a_closed_world", MslGameTests::heightCacheLetsGoOfAClosedWorld);
        tests.put("spawner_mobs_keep_their_nbt", MslGameTests::spawnerMobsKeepTheirNbt);
        tests.put("turned_off_search_looks_at_no_chunk", MslGameTests::turnedOffSearchLooksAtNoChunk);
        //? if <1.21.6 {
        tests.put("placing_note_cleared_on_failure", MslGameTests::placingNoteClearedOnFailure);
        //?}
        tests.put("mostly_floorless_piece_left_out", MslGameTests::mostlyFloorlessPieceLeftOut);
        tests.put("adaptation_area_shapes_only_its_columns", MslGameTests::adaptationAreaShapesOnlyItsColumns);
        tests.put("adaptation_area_rows_follow_a_slope", MslGameTests::adaptationAreaRowsFollowASlope);
        tests.put("liquid_below_values", MslGameTests::liquidBelowValues);
        tests.put("liquid_below_picks_pieces", MslGameTests::liquidBelowPicksPieces);
        tests.put("stronghold_rings_follow_the_preset", MslGameTests::strongholdRingsFollowThePreset);
        tests.put("settings_file_survives_a_failed_write", MslGameTests::settingsFileSurvivesAFailedWrite);
        return tests;
    }

    // ------------------------------------------------------------------ codecs

    /** follow_floor's search_range is 1 to 64: 0 and 65 are refused with the range, 16 is the default. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void followFloorSearchRange(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String type = "{\"processor_type\":\"moogs_structures:follow_floor_processor\"";
        refused(helper, StructureProcessorType.SINGLE_CODEC, type + ",\"search_range\":0}", "outside of range [1:64]", wrong);
        refused(helper, StructureProcessorType.SINGLE_CODEC, type + ",\"search_range\":65}", "outside of range [1:64]", wrong);
        accepted(helper, StructureProcessorType.SINGLE_CODEC, type + ",\"search_range\":64}", wrong);
        accepted(helper, StructureProcessorType.SINGLE_CODEC, type + "}", wrong);
        accepted(helper, StructureProcessorType.SINGLE_CODEC, type + ",\"offset\":-1}", wrong);
        finish(helper, wrong);
    }

    /**
     * An adaptation_area footprint follows its template: once /reload hands out a new template for the piece, the
     * footprint is read again from it. Here the template is a 3x3 block and then a 5x5 one under the same id.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void footprintFollowsAReloadedTemplate(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        StructureTemplateManager templates = templates(helper.getLevel());
        String path = "footprint_reload";
        try {
            buildPiece(helper, path, new Vec3i(3, 1, 3));
            StructurePoolElement decoded = decode(helper, StructurePoolElement.CODEC, versioned(
                    "\"location\":\"moogs_structures:" + path + "\",\"projection\":\"rigid\",\"adaptation_area\":{\"footprint\":{}}"));
            if (!(decoded instanceof VersionAwareSinglePoolElement element) || element.moogs_structures_getAdaptationArea().isEmpty()) {
                wrong.add("the element or its adaptation_area did not load");
                finish(helper, wrong);
                return;
            }
            AdaptationArea area = element.moogs_structures_getAdaptationArea().get();
            List<AdaptationArea.ColumnRect> before = area.localColumns(element, templates);
            // What /reload does to the piece's template: the old one is let go, and the next read makes a new one.
            templates.remove(id(path));
            buildPiece(helper, path, new Vec3i(5, 1, 5));
            List<AdaptationArea.ColumnRect> after = area.localColumns(element, templates);
            if (before == null || before.isEmpty()) {
                wrong.add("the 3x3 template's footprint is empty");
            } else if (after == null || after.equals(before)) {
                wrong.add("the footprint still has the old template's shape after it changed: " + after);
            }
        } finally {
            templates.remove(id(path));
        }
        finish(helper, wrong);
    }

    /** A broken adaptation_area is refused on every version, naming what's wrong; a good one loads. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void adaptationAreaRefusals(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        refused(helper, StructurePoolElement.CODEC, element("terrain_matching", "{\"columns\":[{\"x\":[0,2],\"z\":[0,2]}]}"),
                "adaptation_area needs \"projection\": \"rigid\"", wrong);
        refused(helper, StructurePoolElement.CODEC, element("rigid", "{\"columns\":[{\"x\":[5,2],\"z\":[0,2]}]}"), "min <= max", wrong);
        refused(helper, StructurePoolElement.CODEC, element("rigid", "{\"columns\":[]}"), "at least one rectangle", wrong);
        refused(helper, StructurePoolElement.CODEC, element("rigid", "{\"columns\":[{\"x\":[0,2],\"z\":[0,2]}],\"footprint\":{}}"),
                "exactly one of \"columns\" or \"footprint\"", wrong);
        refused(helper, StructurePoolElement.CODEC, element("rigid", "{}"), "exactly one of \"columns\" or \"footprint\"", wrong);
        refused(helper, StructurePoolElement.CODEC, element("rigid", "{\"footprint\":{\"layers\":0}}"), "outside of range [1:64]", wrong);
        refused(helper, StructurePoolElement.CODEC, element("rigid", "{\"footprint\":{\"margin\":17}}"), "outside of range [0:16]", wrong);
        accepted(helper, StructurePoolElement.CODEC, element("rigid", "{\"columns\":[{\"x\":[0,2],\"z\":[0,2]}],\"outside_follows_ground\":true}"), wrong);
        accepted(helper, StructurePoolElement.CODEC, element("rigid", "{\"footprint\":{\"layers\":2,\"margin\":1}}"), wrong);
        refused(helper, StructurePoolElement.CODEC, element("rigid", "{\"columns\":[{\"x\":[0,2],\"z\":[0,2],\"y\":[9,3]}]}"), "min <= max", wrong);
        refused(helper, StructurePoolElement.CODEC, element("rigid", "{\"columns\":[{\"x\":[0,2],\"z\":[0,2],\"y\":[3]}]}"), "min <= max", wrong);
        accepted(helper, StructurePoolElement.CODEC, element("rigid", "{\"columns\":[{\"x\":[0,2],\"z\":[0,2],\"y\":[-2,20]},{\"x\":[3,5],\"z\":[0,2]}]}"), wrong);
        finish(helper, wrong);
    }

    /** enhanced_terrain_adaptation is "none" or a settings object (with a band and piece heights); any other text is refused. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void terrainAdaptationValues(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        refused(helper, EnhancedTerrainAdaptation.CODEC, "\"flatten\"", "\"none\" or a settings object", wrong);
        accepted(helper, EnhancedTerrainAdaptation.CODEC, "\"none\"", wrong);
        accepted(helper, EnhancedTerrainAdaptation.CODEC, "{\"kernel_size\":12,\"kernel_distance\":6,\"top\":\"bury\",\"bottom\":\"carve\"}", wrong);
        accepted(helper, EnhancedTerrainAdaptation.CODEC,
                "{\"kernel_size\":12,\"kernel_distance\":6,\"top\":\"bury\",\"bottom\":\"none\",\"band\":{\"bottom\":-2,\"top\":3,\"piece_heights\":[5,7]}}", wrong);
        refused(helper, EnhancedTerrainAdaptation.CODEC, "{\"kernel_size\":12,\"kernel_distance\":6,\"top\":\"flatten\",\"bottom\":\"none\"}", "", wrong);
        // A piece's own value is read the same way, and "none" switches the structure's adaptation off for it.
        accepted(helper, StructurePoolElement.CODEC, versioned("\"location\":\"moogs_structures:msl_arena\",\"enhanced_terrain_adaptation\":\"none\""), wrong);
        refused(helper, StructurePoolElement.CODEC, versioned("\"location\":\"moogs_structures:msl_arena\",\"enhanced_terrain_adaptation\":\"flatten\""),
                "\"none\" or a settings object", wrong);
        finish(helper, wrong);
    }

    /** A versioned element with neither location nor locations has nothing to place, so it's refused. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void versionedElementNeedsATemplate(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        refused(helper, StructurePoolElement.CODEC, versioned(""), "", wrong);
        accepted(helper, StructurePoolElement.CODEC, versioned("\"locations\":{\"1.21-26.3\":\"moogs_structures:msl_arena\"}"), wrong);
        refused(helper, StructurePoolElement.CODEC, versioned("\"locations\":{\"1.21.4-1.21\":\"moogs_structures:msl_arena\"}"), "", wrong);
        finish(helper, wrong);
    }

    /**
     * Version ranges: an exact version or min-max, both ends included; a backwards or three-part range is
     * refused. Of a map, the first range holding the running version picks the template.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void versionRanges(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (String good : List.of("1.21", "1.21.4", "1.21-1.21.4", "26.1-26.3")) {
            if (VersionResolver.parseRange(good).error().isPresent()) {
                wrong.add("range \"" + good + "\" was refused: " + VersionResolver.parseRange(good).error().get().message());
            }
        }
        for (String bad : List.of("", "1.21.4-1.21", "1.21-1.21.4-1.21.5", "-1.21", "1.21-", "one")) {
            if (VersionResolver.parseRange(bad).result().isPresent()) {
                wrong.add("range \"" + bad + "\" was accepted");
            }
        }
        String current = VersionResolver.getCurrentVersionString();
        Map<String, ResourceLocation> map = new LinkedHashMap<>();
        map.put("1.19-1.20.6", id("old"));
        map.put(current, id("exact"));
        map.put("1.0-99", id("wide"));
        var entries = VersionResolver.parseVersionMap(map).result();
        if (entries.isEmpty()) {
            wrong.add("the version map " + map + " was refused");
        } else {
            var picked = VersionResolver.resolve(entries.get(), VersionResolver.getCurrentVersion());
            if (picked.isEmpty() || !picked.get().location().equals(id("exact"))) {
                wrong.add("on " + current + " the map picked " + picked.map(e -> e.location().toString()).orElse("nothing") + ", not the first range holding it (exact)");
            }
            Map<String, ResourceLocation> none = new LinkedHashMap<>();
            none.put("1.19-1.20.6", id("old"));
            if (VersionResolver.resolve(VersionResolver.parseVersionMap(none).result().orElseThrow(), VersionResolver.getCurrentVersion()).isPresent()) {
                wrong.add("a map with no range holding " + current + " still picked one");
            }
        }
        finish(helper, wrong);
    }

    /** advanced_random_spread needs its spacing above its separation, as vanilla's spread does. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void spreadSpacingAboveSeparation(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String spread = "{\"type\":\"moogs_structures:advanced_random_spread\",\"salt\":1,";
        refused(helper, StructurePlacement.CODEC, spread + "\"spacing\":5,\"separation\":5}", "", wrong);
        refused(helper, StructurePlacement.CODEC, spread + "\"spacing\":4,\"separation\":6}", "", wrong);
        accepted(helper, StructurePlacement.CODEC, spread + "\"spacing\":6,\"separation\":2}", wrong);
        accepted(helper, StructurePlacement.CODEC, spread + "\"spacing\":6,\"separation\":2,\"frequency\":0.5,"
                + "\"when_replacing\":{\"modid\":\"moogs_structures\",\"vanilla_key\":\"fortress\",\"spacing\":4,\"separation\":1}}", wrong);
        finish(helper, wrong);
    }

    /**
     * advanced_random_spread's generates is always (the default), when_replacing or unless_replacing; the last two
     * need a when_replacing naming the replacement they follow, whose spacing pair is then optional, both or neither.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void spreadGeneratesValues(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String spread = "{\"type\":\"moogs_structures:advanced_random_spread\",\"salt\":1,\"spacing\":6,\"separation\":2,";
        String follows = "\"when_replacing\":{\"modid\":\"moogs_structures\",\"vanilla_key\":\"msl_test\"";
        accepted(helper, StructurePlacement.CODEC, spread + "\"generates\":\"always\"}", wrong);
        accepted(helper, StructurePlacement.CODEC, spread + "\"generates\":\"when_replacing\"," + follows + "}}", wrong);
        accepted(helper, StructurePlacement.CODEC, spread + "\"generates\":\"unless_replacing\"," + follows + "}}", wrong);
        accepted(helper, StructurePlacement.CODEC, spread + "\"generates\":\"when_replacing\"," + follows + ",\"spacing\":4,\"separation\":1}}", wrong);
        accepted(helper, StructurePlacement.CODEC, spread + follows + "}}", wrong);
        refused(helper, StructurePlacement.CODEC, spread + "\"generates\":\"sometimes\"," + follows + "}}", "sometimes", wrong);
        refused(helper, StructurePlacement.CODEC, spread + "\"generates\":\"when_replacing\"}", "needs a when_replacing", wrong);
        refused(helper, StructurePlacement.CODEC, spread + "\"generates\":\"unless_replacing\"}", "needs a when_replacing", wrong);
        refused(helper, StructurePlacement.CODEC, spread + follows + ",\"spacing\":4}}", "both spacing and separation", wrong);
        refused(helper, StructurePlacement.CODEC, spread + follows + ",\"separation\":1}}", "both spacing and separation", wrong);
        finish(helper, wrong);
    }

    /** The Nether type refuses a y_allowance whose top is under its bottom. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void netherYAllowanceOrder(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String nether = "{\"type\":\"moogs_structures:moogs_structures_generic_nether_jigsaw_structure\",\"start_pool\":\"minecraft:empty\","
                + "\"size\":1,\"start_height\":{\"absolute\":0},\"land_search_direction\":\"HIGHEST_LAND\",\"biomes\":\"#minecraft:is_nether\","
                + "\"step\":\"surface_structures\",\"spawn_overrides\":{}";
        refused(helper, Structure.DIRECT_CODEC, nether + ",\"y_allowance\":{\"min_y_allowed\":80,\"max_y_allowed\":60}}", "", wrong);
        accepted(helper, Structure.DIRECT_CODEC, nether + ",\"y_allowance\":{\"min_y_allowed\":60,\"max_y_allowed\":80}}", wrong);
        refused(helper, Structure.DIRECT_CODEC, nether.replace("HIGHEST_LAND", "SIDEWAYS") + "}", "", wrong);
        finish(helper, wrong);
    }

    // ------------------------------------------------------------------ processors

    /**
     * MSL's rail rotation, for every rail shape, mirror and turn: the template state it picks, once the
     * game mirrors and turns it as placement does, joins the same two neighbours the template rail
     * joined, mirrored and turned (MC-196102 gets some of these wrong on its own).
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void railRotationEveryShape(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        BlockState rail = Blocks.RAIL.defaultBlockState();
        var shape = ((BaseRailBlock) Blocks.RAIL).getShapeProperty();
        for (RailShape s : shape.getPossibleValues()) {
            for (Mirror mirror : Mirror.values()) {
                for (Rotation rotation : Rotation.values()) {
                    BlockState template = RailRotationProcessor.placeCorrectly(rail.setValue(shape, s), shape, mirror, rotation);
                    RailShape placed = template.mirror(mirror).rotate(rotation).getValue(shape);
                    Set<String> want = new HashSet<>();
                    for (String end : joins(s)) {
                        boolean up = end.startsWith("up ");
                        Direction d = Direction.byName(up ? end.substring(3) : end);
                        want.add((up ? "up " : "") + rotation.rotate(mirror.mirror(d)).getName());
                    }
                    if (!joins(placed).equals(want)) {
                        wrong.add(s + " mirrored " + mirror + ", turned " + rotation + ": placed as " + placed + ", joining " + joins(placed) + ", not " + want);
                    }
                }
            }
        }
        finish(helper, wrong);
    }

    /**
     * follow_floor over a step: a 5x5 sheet of planks placed at y 2, its far corner over a 3x3 step two
     * high (y 2 and 3) on stone ground (y 1). Each column's bottom layer lands in its floor's top block:
     * over the step at y 3, elsewhere in the ground at y 1; none is left in between or lost.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void followFloorOntoAStep(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ground(helper, 1);
        fill(helper, new BlockPos(6, 2, 6), new BlockPos(8, 3, 8), Blocks.STONE);
        fill(helper, new BlockPos(1, 10, 1), new BlockPos(5, 10, 5), Blocks.OAK_PLANKS);
        StructureTemplate sheet = capture(helper, new BlockPos(1, 10, 1), new Vec3i(5, 1, 5));
        fill(helper, new BlockPos(1, 10, 1), new BlockPos(5, 10, 5), Blocks.AIR);
        StructureProcessor follow = processor(helper, "{\"processor_type\":\"moogs_structures:follow_floor_processor\"}");
        place(helper, sheet, new BlockPos(4, 2, 4), new StructurePlaceSettings().addProcessor(follow));
        // The bottom layer lands in the floor's top block: the step's at y 3, the ground's at y 1.
        int onTop = count(helper, new BlockPos(4, 3, 4), new BlockPos(8, 3, 8), Blocks.OAK_PLANKS);
        int onGround = count(helper, new BlockPos(4, 1, 4), new BlockPos(8, 1, 8), Blocks.OAK_PLANKS);
        int between = count(helper, new BlockPos(4, 2, 4), new BlockPos(8, 2, 8), Blocks.OAK_PLANKS)
                + count(helper, new BlockPos(4, 4, 4), new BlockPos(8, 6, 8), Blocks.OAK_PLANKS);
        if (onTop != 9 || onGround != 16 || between != 0) {
            wrong.add("planks in the step's top " + onTop + " (want 9), in the ground " + onGround + " (want 16), elsewhere " + between + " (want 0)");
        }
        finish(helper, wrong);
    }

    /** pillar_processor: a trigger block placed in the air becomes the replacement and runs down to the ground. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void pillarDownToGround(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ground(helper, 1);
        helper.setBlock(new BlockPos(1, 12, 1), Blocks.POLISHED_ANDESITE.defaultBlockState());
        StructureTemplate trigger = capture(helper, new BlockPos(1, 12, 1), new Vec3i(1, 1, 1));
        helper.setBlock(new BlockPos(1, 12, 1), Blocks.AIR.defaultBlockState());
        StructureProcessor pillar = processor(helper, "{\"processor_type\":\"moogs_structures:pillar_processor\",\"pillar_trigger_and_replacements\":"
                + "[{\"trigger\":" + state("minecraft:polished_andesite") + ",\"replacement\":" + state("minecraft:stone_bricks") + "}]}");
        place(helper, trigger, new BlockPos(10, 8, 10), new StructurePlaceSettings().addProcessor(pillar));
        int bricks = count(helper, new BlockPos(10, 2, 10), new BlockPos(10, 8, 10), Blocks.STONE_BRICKS);
        if (bricks != 7) {
            wrong.add(bricks + " stone bricks from the trigger down to the ground, not 7");
        }
        if (helper.getBlockState(new BlockPos(10, 8, 10)).is(Blocks.POLISHED_ANDESITE)) {
            wrong.add("the trigger block itself was left in place");
        }
        if (!helper.getBlockState(new BlockPos(10, 1, 10)).is(Blocks.STONE)) {
            wrong.add("the ground under the pillar was replaced");
        }
        finish(helper, wrong);
    }

    /**
     * pillar_processor: a pillar fills only space a block could be placed into. Running down it fills lava, air and
     * a fern down to the ground, and stops on a brewing stand, a glass pane, a chain or a poppy in its way; running up
     * it stops under a skull. Whatever stopped it is left as it was.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void pillarFillsOnlyReplaceableSpace(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ground(helper, 1);
        helper.setBlock(new BlockPos(1, 12, 1), Blocks.POLISHED_ANDESITE.defaultBlockState());
        helper.setBlock(new BlockPos(2, 12, 1), Blocks.POLISHED_DIORITE.defaultBlockState());
        StructureTemplate trigger = capture(helper, new BlockPos(1, 12, 1), new Vec3i(1, 1, 1));
        StructureTemplate upTrigger = capture(helper, new BlockPos(2, 12, 1), new Vec3i(1, 1, 1));
        helper.setBlock(new BlockPos(1, 12, 1), Blocks.AIR.defaultBlockState());
        helper.setBlock(new BlockPos(2, 12, 1), Blocks.AIR.defaultBlockState());
        StructureProcessor down = processor(helper, "{\"processor_type\":\"moogs_structures:pillar_processor\",\"pillar_trigger_and_replacements\":"
                + "[{\"trigger\":" + state("minecraft:polished_andesite") + ",\"replacement\":" + state("minecraft:stone_bricks") + "}]}");
        StructureProcessor up = processor(helper, "{\"processor_type\":\"moogs_structures:pillar_processor\",\"direction\":\"up\",\"pillar_length\":8,"
                + "\"pillar_trigger_and_replacements\":[{\"trigger\":" + state("minecraft:polished_diorite") + ",\"replacement\":" + state("minecraft:stone_bricks") + "}]}");

        // Down through two blocks of lava, then air, to the ground.
        helper.setBlock(new BlockPos(2, 2, 2), Blocks.LAVA.defaultBlockState());
        helper.setBlock(new BlockPos(2, 3, 2), Blocks.LAVA.defaultBlockState());
        place(helper, trigger, new BlockPos(2, 8, 2), new StructurePlaceSettings().addProcessor(down));
        int throughLava = count(helper, new BlockPos(2, 2, 2), new BlockPos(2, 8, 2), Blocks.STONE_BRICKS);
        if (throughLava != 7) {
            wrong.add(throughLava + " stone bricks from the trigger down through the lava to the ground, not 7");
        }

        // Down through a fern to the dirt it grows on.
        helper.setBlock(new BlockPos(6, 1, 2), Blocks.DIRT.defaultBlockState());
        helper.setBlock(new BlockPos(6, 2, 2), Blocks.FERN.defaultBlockState());
        place(helper, trigger, new BlockPos(6, 8, 2), new StructurePlaceSettings().addProcessor(down));
        int throughFern = count(helper, new BlockPos(6, 2, 2), new BlockPos(6, 8, 2), Blocks.STONE_BRICKS);
        if (throughFern != 7 || !helper.getBlockState(new BlockPos(6, 1, 2)).is(Blocks.DIRT)) {
            wrong.add(throughFern + " stone bricks from the trigger down through the fern to the dirt (want 7), and the dirt became "
                    + helper.getBlockState(new BlockPos(6, 1, 2)).getBlock());
        }

        // Down onto blocks it can't replace, each on dirt so the poppy stays put: the pillar ends just above each.
        //? if >=1.21.9 {
        /*Block chain = Blocks.IRON_CHAIN;
        *///?} else {
        Block chain = Blocks.CHAIN;
        //?}
        Block[] stops = {Blocks.BREWING_STAND, Blocks.GLASS_PANE, chain, Blocks.POPPY};
        for (int i = 0; i < stops.length; i++) {
            int x = 2 + 4 * i;
            helper.setBlock(new BlockPos(x, 1, 10), Blocks.DIRT.defaultBlockState());
            helper.setBlock(new BlockPos(x, 2, 10), stops[i].defaultBlockState());
            place(helper, trigger, new BlockPos(x, 8, 10), new StructurePlaceSettings().addProcessor(down));
            if (!helper.getBlockState(new BlockPos(x, 2, 10)).is(stops[i])) {
                wrong.add("the " + stops[i] + " under the pillar became " + helper.getBlockState(new BlockPos(x, 2, 10)).getBlock());
            }
            int over = count(helper, new BlockPos(x, 3, 10), new BlockPos(x, 8, 10), Blocks.STONE_BRICKS);
            if (over != 6) {
                wrong.add(over + " stone bricks from the trigger down to the " + stops[i] + ", not 6");
            }
        }
        if (helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(2, 2, 10))) == null) {
            wrong.add("the brewing stand under the pillar lost its block entity");
        }

        // Up onto a skull hanging from a ceiling.
        helper.setBlock(new BlockPos(18, 11, 18), Blocks.STONE.defaultBlockState());
        helper.setBlock(new BlockPos(18, 10, 18), Blocks.SKELETON_SKULL.defaultBlockState());
        place(helper, upTrigger, new BlockPos(18, 6, 18), new StructurePlaceSettings().addProcessor(up));
        if (!helper.getBlockState(new BlockPos(18, 10, 18)).is(Blocks.SKELETON_SKULL) || helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(18, 10, 18))) == null) {
            wrong.add("the skull over the pillar became " + helper.getBlockState(new BlockPos(18, 10, 18)).getBlock());
        }
        int underSkull = count(helper, new BlockPos(18, 6, 18), new BlockPos(18, 9, 18), Blocks.STONE_BRICKS);
        if (underSkull != 4) {
            wrong.add(underSkull + " stone bricks from the trigger up to the skull, not 4");
        }
        finish(helper, wrong);
    }

    /**
     * pillar_processor with forced_placement: a six-block pillar runs straight through a brewing stand in its way,
     * and the stand goes completely: no block entity is left behind, and a tick later it is no longer a villager's
     * job site either (that only clears when the pillar writes through the level rather than into the chunk).
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void pillarForcedReplacesCleanly(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ground(helper, 1);
        helper.setBlock(new BlockPos(1, 12, 1), Blocks.POLISHED_ANDESITE.defaultBlockState());
        StructureTemplate trigger = capture(helper, new BlockPos(1, 12, 1), new Vec3i(1, 1, 1));
        helper.setBlock(new BlockPos(1, 12, 1), Blocks.AIR.defaultBlockState());
        StructureProcessor forced = processor(helper, "{\"processor_type\":\"moogs_structures:pillar_processor\",\"forced_placement\":true,\"pillar_length\":6,"
                + "\"pillar_trigger_and_replacements\":[{\"trigger\":" + state("minecraft:polished_andesite") + ",\"replacement\":" + state("minecraft:stone_bricks") + "}]}");
        BlockPos stand = new BlockPos(6, 5, 6);
        helper.setBlock(stand, Blocks.BREWING_STAND.defaultBlockState());
        place(helper, trigger, new BlockPos(6, 8, 6), new StructurePlaceSettings().addProcessor(forced));
        int bricks = count(helper, new BlockPos(6, 3, 6), new BlockPos(6, 8, 6), Blocks.STONE_BRICKS);
        if (bricks != 6) {
            wrong.add(bricks + " stone bricks in the forced pillar, not 6");
        }
        if (helper.getLevel().getBlockEntity(helper.absolutePos(stand)) != null) {
            wrong.add("a block entity was left where the brewing stand was");
        }
        // The level hands job-site changes to the server's next task, so look a moment later.
        helper.runAfterDelay(2, () -> {
            if (helper.getLevel().getPoiManager().getType(helper.absolutePos(stand)).isPresent()) {
                wrong.add("the replaced brewing stand is still a job site");
            }
            finish(helper, wrong);
        });
    }

    /**
     * rail_slope_processor: a lone flat rail placed beside ground one block higher at one of its ends turns
     * to climb that way; one on level ground stays flat; a curve is left alone.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void railSlopeTowardsHigherGround(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ground(helper, 1);
        var shape = ((BaseRailBlock) Blocks.RAIL).getShapeProperty();
        StructureProcessor slope = processor(helper, "{\"processor_type\":\"moogs_structures:rail_slope_processor\"}");
        // The game test framework roofs the test area with barriers, which the surface heightmap reads;
        // open the sky over the columns the processor reads, so it reads the ground built here.
        for (int x = 2; x <= 18; x++) {
            for (int z = 2; z <= 18; z++) {
                for (int y = 16; y <= 24; y++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(Blocks.BARRIER)) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        // Higher ground east of the east-west rail, north of the north-south one; nothing round the others.
        helper.setBlock(new BlockPos(5, 2, 4), Blocks.STONE.defaultBlockState());
        helper.setBlock(new BlockPos(10, 2, 3), Blocks.STONE.defaultBlockState());
        Object[][] cases = {
                {new BlockPos(4, 2, 4), RailShape.EAST_WEST, RailShape.ASCENDING_EAST},
                {new BlockPos(10, 2, 4), RailShape.NORTH_SOUTH, RailShape.ASCENDING_NORTH},
                {new BlockPos(16, 2, 16), RailShape.EAST_WEST, RailShape.EAST_WEST},
                {new BlockPos(16, 2, 4), RailShape.NORTH_EAST, RailShape.NORTH_EAST},
        };
        for (Object[] c : cases) {
            // The processor's own answer, before placing: a rail's placement logic can reshape it after.
            BlockPos at = helper.absolutePos((BlockPos) c[0]);
            StructurePlaceSettings settings = new StructurePlaceSettings().addProcessor(slope);
            List<StructureTemplate.StructureBlockInfo> out = StructureTemplate.processBlockInfos(helper.getLevel(), at, at, settings,
                    List.of(new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, Blocks.RAIL.defaultBlockState().setValue(shape, (RailShape) c[1]), null)));
            BlockState got = out.isEmpty() ? Blocks.AIR.defaultBlockState() : out.get(0).state();
            if (!got.is(Blocks.RAIL) || got.getValue(shape) != c[2]) {
                var surface = net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE;
                wrong.add("a " + c[1] + " rail at " + c[0] + " came out " + (got.is(Blocks.RAIL) ? got.getValue(shape) : got) + ", not " + c[2]
                        + " (surface heights here " + helper.getLevel().getHeight(surface, at.getX(), at.getZ()) + ", east " + helper.getLevel().getHeight(surface, at.getX() + 1, at.getZ())
                        + ", north " + helper.getLevel().getHeight(surface, at.getX(), at.getZ() - 1) + ", at y " + at.getY() + ")");
            }
        }
        finish(helper, wrong);
    }

    // ------------------------------------------------------------------ jigsaw assembly

    /**
     * Whether two jigsaws join, asked the way this version's jigsaw assembler asks it. They join when they face each
     * other, the first's target is the second's name, and their tops line up or the first's joint rolls. A joint
     * written as "rollable" or "aligned" is used as written; any other value, or none, rolls when the jigsaw faces up
     * or down and stays aligned when it faces sideways (vanilla's rule).
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void jigsawJointRules(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        // The first jigsaw's facing, its joint (null: none written, 1: a number), the second's facing, whether they join.
        Object[][] cases = {
                {FrontAndTop.UP_NORTH, null, FrontAndTop.DOWN_EAST, true},
                {FrontAndTop.UP_NORTH, "", FrontAndTop.DOWN_EAST, true},
                {FrontAndTop.UP_NORTH, "rollable", FrontAndTop.DOWN_EAST, true},
                {FrontAndTop.UP_NORTH, "aligned", FrontAndTop.DOWN_EAST, false},
                {FrontAndTop.UP_NORTH, "aligned", FrontAndTop.DOWN_NORTH, true},
                {FrontAndTop.UP_NORTH, "Rollable", FrontAndTop.DOWN_EAST, true},
                {FrontAndTop.UP_NORTH, "sideways", FrontAndTop.DOWN_EAST, true},
                {FrontAndTop.UP_NORTH, 1, FrontAndTop.DOWN_EAST, true},
                {FrontAndTop.DOWN_SOUTH, null, FrontAndTop.UP_WEST, true},
                {FrontAndTop.DOWN_SOUTH, "sideways", FrontAndTop.UP_WEST, true},
                {FrontAndTop.DOWN_SOUTH, "aligned", FrontAndTop.UP_WEST, false},
                {FrontAndTop.EAST_UP, null, FrontAndTop.WEST_UP, true},
                {FrontAndTop.EAST_UP, "rollable", FrontAndTop.WEST_UP, true},
                {FrontAndTop.EAST_UP, "aligned", FrontAndTop.WEST_UP, true},
                {FrontAndTop.EAST_UP, "sideways", FrontAndTop.WEST_UP, true},
                {FrontAndTop.EAST_UP, null, FrontAndTop.EAST_UP, false},
                {FrontAndTop.EAST_UP, "rollable", FrontAndTop.NORTH_UP, false},
                {FrontAndTop.UP_NORTH, "rollable", FrontAndTop.UP_NORTH, false},
                {FrontAndTop.UP_NORTH, "rollable", FrontAndTop.WEST_UP, false},
        };
        for (Object[] c : cases) {
            for (boolean named : new boolean[]{true, false}) {
                StructureTemplate.StructureBlockInfo first = jigsawInfo((FrontAndTop) c[0], "moogs_structures:first", "moogs_structures:second", c[1]);
                StructureTemplate.StructureBlockInfo second = jigsawInfo((FrontAndTop) c[2], named ? "moogs_structures:second" : "moogs_structures:other", "moogs_structures:first", null);
                boolean want = named && (Boolean) c[3];
                String what = c[0] + " with joint " + (c[1] == null ? "none" : c[1] instanceof String ? "\"" + c[1] + "\"" : c[1]) + " to " + c[2]
                        + (named ? "" : " named something else");
                boolean msl = mslJigsawsAttach(first, second);
                if (msl != want) {
                    wrong.add("MSL: " + what + (msl ? " joins" : " doesn't join"));
                }
                //? if >=26.3 {
                /*// The 26.3 assembler asks vanilla, from the fields vanilla parses out of the jigsaw.
                boolean vanilla = JigsawBlock.canAttach(StructureTemplate.JigsawBlockInfo.parse(first), StructureTemplate.JigsawBlockInfo.parse(second));
                if (vanilla != want) {
                    wrong.add("vanilla: " + what + (vanilla ? " joins" : " doesn't join"));
                }
                *///?}
            }
        }
        finish(helper, wrong);
    }

    /**
     * The jigsaw assembler's octree of placed pieces says whether a box overlaps one of them exactly as checking every
     * placed piece does, for any box inside its bounds (the only boxes the assembler asks about: a pool that ignores
     * bounds skips the question, and its pieces are still added). Random layouts dense enough to split the tree to its
     * full depth, some with bounds off the block grid so its halves don't divide evenly.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void boxOctreeMatchesEveryBox(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        RandomSource random = RandomSource.create(538L);
        int asked = 0;
        int overlapping = 0;
        for (int layout = 0; layout < 400 && wrong.size() < 5; layout++) {
            int range = 4 + random.nextInt(60);
            int cx = random.nextInt(2001) - 1000;
            int cy = random.nextInt(321) - 64;
            int cz = random.nextInt(2001) - 1000;
            double off = layout % 10 == 0 ? random.nextDouble() : 0;
            BoxOctree octree = new BoxOctree(new AABB(cx - range + off, cy - 120, cz - range, cx + range + 1, cy + 181, cz + range + 1 - off));
            List<AABB> placed = new ArrayList<>();
            for (int step = 0; step < 150; step++) {
                int x = cx - range - 10 + random.nextInt(2 * range + 20);
                int y = cy - 20 + random.nextInt(60);
                int z = cz - range - 10 + random.nextInt(2 * range + 20);
                AABB box = new AABB(x, y, z, x + 1 + random.nextInt(16), y + 1 + random.nextInt(12), z + 1 + random.nextInt(16));
                if (random.nextInt(6) == 0) {
                    // A piece from a pool that ignores bounds: added without asking, and it may stick out.
                    octree.addBox(box);
                    placed.add(box);
                    continue;
                }
                AABB question = box.deflate(0.25D);
                if (!octree.boundaryContains(question)) {
                    continue;
                }
                asked++;
                boolean overlaps = false;
                for (AABB other : placed) {
                    overlaps |= other.intersects(question);
                }
                boolean said = octree.intersectsAnyBox(question);
                if (said != overlaps) {
                    wrong.add("layout " + layout + ", " + question + " among " + placed.size() + " pieces: the octree says " + (said ? "it overlaps" : "it's clear")
                            + ", checking every piece says " + (overlaps ? "it overlaps" : "it's clear"));
                }
                if (overlaps) {
                    overlapping++;
                } else {
                    octree.addBox(box);
                    placed.add(box);
                }
            }
        }
        if (asked < 10000 || overlapping < 1000) {
            wrong.add("only " + asked + " questions, " + overlapping + " of them overlapping: too few to show anything");
        }
        finish(helper, wrong);
    }

    /**
     * A structure with a required piece whose first start can't reach it is laid out again from a fresh pick of its
     * start pool, and the start placed is that new one, with the required piece on one of its jigsaws. The start pool
     * holds a lone stone block and a start whose jigsaw leads to the required piece; the structure starts in the first
     * chunk where the stone block is picked first.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void startRerollPlacesTheNewPiece(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        buildRerollPieces(helper);
        checkReroll(helper, "start_small", "small", 1, 39, wrong);
        finish(helper, wrong);
    }

    /**
     * As above, with a first pick big enough to cover the spot where the required piece goes: the room the first pick
     * took is free again for the new start's pieces.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void startRerollFreesTheOldRoom(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        buildRerollPieces(helper);
        checkReroll(helper, "start_big", "big", 1, 39, wrong);
        finish(helper, wrong);
    }

    /**
     * A structure gets 100 tries at its required pieces: with the dead end 30 times likelier than the good start, in
     * the chosen chunk the good start first comes up on a try between the 41st and the 100th, and it still generates.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void startRerollTries100Times(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        buildRerollPieces(helper);
        checkReroll(helper, "start_rare", "rare", 40, 99, wrong);
        finish(helper, wrong);
    }

    /**
     * A start picked again sits on the ground under its own middle, as the first pick does under its own. The reroll
     * test's big dead end is picked first and the small good start after it, over ground that steps up along x and z,
     * so the ground under the two middles differs whichever way the structure is turned.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void startRerollGroundsTheNewPiece(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        buildRerollPieces(helper);
        ServerLevel level = helper.getLevel();
        Holder<StructureTemplatePool> startPool = pool(level, REROLL + "start_big");
        int chunkX = rerollChunk(startPool, 1, 39);
        if (chunkX < 0) {
            wrong.add("no chunk where the good start first comes up on try 1 to 39");
            finish(helper, wrong);
            return;
        }
        IntBinaryOperator ground = (x, z) -> 40 + Math.floorMod(x, 16) + 2 * Math.floorMod(z, 16);
        BlockPos startPos = new BlockPos(chunkX * 16, 0, 0);
        List<StructurePiece> pieces = assemble(helper, sloped(helper, ground), Optional.of(Heightmap.Types.WORLD_SURFACE_WG), startPos,
                startPool, id(REROLL + "big"));
        if (pieces.isEmpty() || !(pieces.get(0) instanceof PoolElementStructurePiece start) || !id(REROLL + "start").equals(templateId(start.getElement()))) {
            wrong.add("the good start isn't the start piece placed (pieces " + pieces + ")");
            finish(helper, wrong);
            return;
        }
        //? if <26.4 {
        BoundingBox firstPick = templates(level).getOrCreate(id(REROLL + "dead_end_big"))
        //?} else {
        /*BoundingBox firstPick = templates(level).getOrEmpty(id(REROLL + "dead_end_big"))
        *///?}
                .getBoundingBox(new StructurePlaceSettings().setRotation(start.getRotation()), startPos);
        int underFirstPick = ground.applyAsInt(middleX(firstPick), middleZ(firstPick));
        int underItself = ground.applyAsInt(middleX(start.getBoundingBox()), middleZ(start.getBoundingBox()));
        int groundLevel = start.getBoundingBox().minY() + start.getGroundLevelDelta();
        if (underFirstPick == underItself) {
            wrong.add("the ground under both middles is at y " + underItself + ", so this can't tell them apart");
        } else if (groundLevel != underItself) {
            wrong.add("the new start's ground level is y " + groundLevel + ", not y " + underItself + " under its own middle"
                    + (groundLevel == underFirstPick ? " (it is the ground under the first pick's middle)" : ""));
        }
        finish(helper, wrong);
    }

    /**
     * Each jigsaw join records a junction on both pieces, naming the projection of the piece at the other end, as
     * vanilla does: a rigid start with a terrain-matching piece on its jigsaw, over flat ground at y 64.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void jigsawJunctionProjections(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String link = "moogs_structures:" + JUNCTION + "link";
        buildPiece(helper, JUNCTION + "start", new Vec3i(3, 1, 3),
                new TestJigsaw(new BlockPos(2, 0, 1), FrontAndTop.EAST_UP, "minecraft:empty", link, "moogs_structures:" + JUNCTION + "children"));
        buildPiece(helper, JUNCTION + "child", new Vec3i(3, 1, 3),
                new TestJigsaw(new BlockPos(0, 0, 1), FrontAndTop.WEST_UP, link, "minecraft:empty", "minecraft:empty"));
        List<StructurePiece> pieces = assemble(helper, sloped(helper, (x, z) -> 64), Optional.empty(), new BlockPos(0, 100, 0),
                pool(helper.getLevel(), JUNCTION + "start"), id(JUNCTION + "pair"));
        if (pieces.size() != 2) {
            wrong.add(pieces.size() + " pieces laid out, not the start and the piece on its jigsaw (pieces " + pieces + ")");
        } else {
            expectJunction("the rigid start", (PoolElementStructurePiece) pieces.get(0), StructureTemplatePool.Projection.TERRAIN_MATCHING, wrong);
            expectJunction("the terrain-matching piece", (PoolElementStructurePiece) pieces.get(1), StructureTemplatePool.Projection.RIGID, wrong);
        }
        finish(helper, wrong);
    }

    private static void expectJunction(String whose, PoolElementStructurePiece piece, StructureTemplatePool.Projection other, List<String> wrong) {
        List<StructureTemplatePool.Projection> named = piece.getJunctions().stream().map(JigsawJunction::getDestProjection).toList();
        if (!named.equals(List.of(other))) {
            wrong.add(whose + "'s junctions name " + named + ", not [" + other + "], the piece at the other end");
        }
    }

    /**
     * A mirroring piece, for every mirror and turn: each jigsaw it offers to the assembler is the jigsaw the piece
     * places at that spot, facing the same way, and it faces out of the piece, so pieces attach to its outside. Placed
     * with its jigsaws kept, as the keepjigsaws debug option does.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void mirroredJigsawsFaceOut(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        StructureTemplateManager templates = templates(level);
        // An uneven 5 x 3 x 4 block with a jigsaw out of each side, its top and its bottom; the top and bottom ones
        // have their tops along an axis, so a mirror shows on them too.
        String path = "gametest/mirror/piece";
        buildPiece(helper, path, new Vec3i(5, 3, 4),
                new TestJigsaw(new BlockPos(4, 1, 1), FrontAndTop.EAST_UP),
                new TestJigsaw(new BlockPos(0, 1, 2), FrontAndTop.WEST_UP),
                new TestJigsaw(new BlockPos(2, 1, 3), FrontAndTop.SOUTH_UP),
                new TestJigsaw(new BlockPos(1, 1, 0), FrontAndTop.NORTH_UP),
                new TestJigsaw(new BlockPos(3, 2, 2), FrontAndTop.UP_EAST),
                new TestJigsaw(new BlockPos(1, 0, 1), FrontAndTop.DOWN_SOUTH));
        BlockPos origin = helper.absolutePos(new BlockPos(12, 5, 12));
        for (Mirror mirror : Mirror.values()) {
            StructurePoolElement element = decode(helper, StructurePoolElement.CODEC, "{\"element_type\":\"moogs_structures:mirroring_single_pool_element\","
                    + "\"location\":\"moogs_structures:" + path + "\",\"processors\":\"minecraft:empty\",\"projection\":\"rigid\",\"mirror\":\"" + mirror.name() + "\"}");
            for (Rotation rotation : Rotation.values()) {
                String where = "mirrored " + mirror + ", turned " + rotation + ": ";
                BoundingBox box = element.getBoundingBox(templates, origin, rotation);
                List<StructureTemplate.StructureBlockInfo> offered = jigsaws(element, templates, origin, rotation);
                element.place(templates, level, level.structureManager(), level.getChunkSource().getGenerator(), origin, origin, rotation, box,
                        RandomSource.create(0), LiquidSettings.IGNORE_WATERLOGGING, true);
                int placed = 0;
                for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                    placed += level.getBlockState(p).is(Blocks.JIGSAW) ? 1 : 0;
                }
                if (offered.size() != 6 || placed != 6) {
                    wrong.add(where + offered.size() + " jigsaws offered and " + placed + " placed, not 6");
                }
                for (StructureTemplate.StructureBlockInfo jigsaw : offered) {
                    BlockPos at = jigsaw.pos();
                    FrontAndTop said = jigsaw.state().getValue(JigsawBlock.ORIENTATION);
                    BlockState there = level.getBlockState(at);
                    if (!there.is(Blocks.JIGSAW) || there.getValue(JigsawBlock.ORIENTATION) != said) {
                        wrong.add(where + "offered a jigsaw at " + at.subtract(origin) + " facing " + said + ", where the piece placed "
                                + (there.is(Blocks.JIGSAW) ? "one facing " + there.getValue(JigsawBlock.ORIENTATION) : there));
                    }
                    if (!box.isInside(at) || box.isInside(at.relative(JigsawBlock.getFrontFacing(jigsaw.state())))) {
                        wrong.add(where + "the jigsaw offered at " + at.subtract(origin) + " faces " + said + ", into the piece");
                    }
                }
                for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        finish(helper, wrong);
    }

    // ------------------------------------------------------------------ jigsaw helpers

    private static final String REROLL = "gametest/reroll/";
    private static final String JUNCTION = "gametest/junction/";
    private static final long REROLL_SEED = 5381L;

    /** A jigsaw for {@link #buildPiece}, at a spot in the piece, with what it calls itself, joins to and draws from. */
    private record TestJigsaw(BlockPos at, FrontAndTop facing, String name, String target, String pool) {
        TestJigsaw(BlockPos at, FrontAndTop facing) {
            this(at, facing, "minecraft:empty", "minecraft:empty", "minecraft:empty");
        }
    }

    /** The reroll tests' pieces, stored as the templates their pools (in this source set's data) name. */
    private static void buildRerollPieces(GameTestHelper helper) {
        String link = "moogs_structures:" + REROLL + "link";
        buildPiece(helper, REROLL + "dead_end_small", new Vec3i(1, 1, 1));
        buildPiece(helper, REROLL + "dead_end_big", new Vec3i(9, 1, 9));
        buildPiece(helper, REROLL + "start", new Vec3i(3, 1, 3),
                new TestJigsaw(new BlockPos(2, 0, 1), FrontAndTop.EAST_UP, "minecraft:empty", link, "moogs_structures:" + REROLL + "children"));
        buildPiece(helper, REROLL + "required", new Vec3i(3, 1, 3),
                new TestJigsaw(new BlockPos(0, 0, 1), FrontAndTop.WEST_UP, link, "minecraft:empty", "minecraft:empty"));
    }

    /** A stone block of this size with these jigsaws, built in the arena, stored as the template of this id, and cleared again. */
    private static void buildPiece(GameTestHelper helper, String path, Vec3i size, TestJigsaw... jigsaws) {
        BlockPos corner = new BlockPos(1, 2, 1);
        BlockPos far = corner.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        fill(helper, corner, far, Blocks.STONE);
        for (TestJigsaw jigsaw : jigsaws) {
            BlockPos at = corner.offset(jigsaw.at());
            helper.setBlock(at, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, jigsaw.facing()));
            JigsawBlockEntity entity = (JigsawBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
            entity.setName(ResourceLocation.parse(jigsaw.name()));
            entity.setTarget(ResourceLocation.parse(jigsaw.target()));
            entity.setPool(ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.parse(jigsaw.pool())));
            entity.setFinalState("minecraft:stone");
            entity.setJoint(JigsawBlockEntity.JointType.ALIGNED);
        }
        //? if <26.4 {
        fillFromWorld(templates(helper.getLevel()).getOrCreate(id(path)), helper, corner, size);
        //?} else {
        /*templates(helper.getLevel()).store(id(path), capture(helper, corner, size));
        *///?}
        fill(helper, corner, far, Blocks.AIR);
    }

    /**
     * Lays out a reroll test structure in the first chunk (along x) where the start pool's own draws, as the assembler
     * makes them, first give the good start on a try from {@code from} to {@code to} (0 is the first pick), and checks
     * the start placed is the good start, carrying the required piece on one of its jigsaws, on its ground level.
     */
    private static void checkReroll(GameTestHelper helper, String pool, String structure, int from, int to, List<String> wrong) {
        ServerLevel level = helper.getLevel();
        StructureTemplateManager templates = templates(level);
        Holder<StructureTemplatePool> startPool = pool(level, REROLL + pool);
        ResourceLocation start = id(REROLL + "start");
        int chunkX = rerollChunk(startPool, from, to);
        if (chunkX < 0) {
            wrong.add(structure + ": no chunk where the good start first comes up on try " + from + " to " + to);
            return;
        }
        List<StructurePiece> pieces = assemble(helper, startPool, id(REROLL + structure), chunkX);
        if (pieces.isEmpty()) {
            wrong.add(structure + ": nothing generated in chunk " + chunkX);
            return;
        }
        List<ResourceLocation> names = new ArrayList<>();
        PoolElementStructurePiece required = null;
        for (StructurePiece piece : pieces) {
            ResourceLocation name = piece instanceof PoolElementStructurePiece p ? templateId(p.getElement()) : null;
            names.add(name);
            if (id(REROLL + "required").equals(name)) {
                required = (PoolElementStructurePiece) piece;
            }
        }
        PoolElementStructurePiece first = (PoolElementStructurePiece) pieces.get(0);
        if (!start.equals(names.get(0))) {
            wrong.add(structure + ": the start piece placed is " + names.get(0) + ", not the good start the structure was laid out from (pieces " + names + ")");
        }
        if (required == null) {
            wrong.add(structure + ": no required piece (pieces " + names + ")");
        } else if (!joined(templates, first, required)) {
            wrong.add(structure + ": the required piece hangs on no jigsaw of the start piece placed (pieces " + names + ")");
        }
        if (first.getBoundingBox().minY() != 99) {
            wrong.add(structure + ": the start piece's bottom is at y " + first.getBoundingBox().minY() + ", not 99 (ground level 100, ground level delta 1)");
        }
    }

    /**
     * The first chunk (along x) where the start pool's own draws, as the assembler makes them, first give the reroll
     * tests' good start on a try from {@code from} to {@code to} (0 is the first pick), or -1.
     */
    private static int rerollChunk(Holder<StructureTemplatePool> startPool, int from, int to) {
        ResourceLocation start = id(REROLL + "start");
        for (int x = 0; x < 5000; x++) {
            WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
            random.setLargeFeatureSeed(REROLL_SEED, x, 0);
            Rotation.getRandom(random);
            int firstGood = -1;
            for (int pick = 0; pick < 100 && firstGood < 0; pick++) {
                if (start.equals(templateId(startPool.value().getRandomTemplate(random)))) {
                    firstGood = pick;
                }
            }
            if (firstGood >= from && firstGood <= to) {
                return x;
            }
        }
        return -1;
    }

    private static Holder<StructureTemplatePool> pool(ServerLevel level, String path) {
        return level.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL).getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL, id(path)));
    }

    /** The structure's pieces as PieceLimitedJigsawManager lays them out from this start pool, size 2, at y 100 in this chunk. */
    private static List<StructurePiece> assemble(GameTestHelper helper, Holder<StructureTemplatePool> startPool, ResourceLocation structure, int chunkX) {
        ServerLevel level = helper.getLevel();
        return assemble(helper, level.getChunkSource().getGenerator(), level.getChunkSource().randomState(), Optional.empty(),
                new BlockPos(chunkX * 16, 100, 0), startPool, structure);
    }

    /**
     * As above over this terrain, starting from this spot, with the start set on the ground this heightmap finds under
     * its middle if one is given. Heights are cached per random state, so the terrain gets one of its own.
     */
    private static List<StructurePiece> assemble(GameTestHelper helper, ChunkGenerator generator, Optional<Heightmap.Types> heightmap, BlockPos startPos,
                                                 Holder<StructureTemplatePool> startPool, ResourceLocation structure) {
        return assemble(helper, generator, randomState(helper.getLevel(), REROLL_SEED), heightmap, startPos, startPool, structure);
    }

    private static List<StructurePiece> assemble(GameTestHelper helper, ChunkGenerator generator, RandomState randomState, Optional<Heightmap.Types> heightmap,
                                                 BlockPos startPos, Holder<StructureTemplatePool> startPool, ResourceLocation structure) {
        ServerLevel level = helper.getLevel();
        ChunkPos chunk = new ChunkPos(startPos.getX() >> 4, startPos.getZ() >> 4);
        //? if <26.3 {
        Structure.GenerationContext context = new Structure.GenerationContext(level.registryAccess(), generator, generator.getBiomeSource(),
                randomState, templates(level), REROLL_SEED, chunk, level, biome -> true);
        //?} else {
        /*Structure.GenerationContext context = new Structure.GenerationContext(level.registryAccess(), generator, generator.getBiomeSource(),
                randomState.createClimateSampler(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.builder().build()), randomState,
                templates(level), REROLL_SEED, chunk, level, biome -> true);
        *///?}
        return PieceLimitedJigsawManager.assembleJigsawStructure(context, startPool, 2, structure, startPos, false,
                        heightmap, 1000, -1000, Set.of(), Optional.empty(), Optional.empty(), LiquidSettings.IGNORE_WATERLOGGING, (builder, laidOut) -> { })
                .map(stub -> stub.getPiecesBuilder().build().pieces())
                .orElse(List.of());
    }

    private static int middleX(BoundingBox box) {
        return (box.minX() + box.maxX()) / 2;
    }

    private static int middleZ(BoundingBox box) {
        return (box.minZ() + box.maxZ()) / 2;
    }

    /** Whether a jigsaw of the child sits right in front of a jigsaw of the parent, facing back at it. */
    private static boolean joined(StructureTemplateManager templates, PoolElementStructurePiece parent, PoolElementStructurePiece child) {
        for (StructureTemplate.StructureBlockInfo p : jigsaws(parent.getElement(), templates, parent.getPosition(), parent.getRotation())) {
            Direction facing = JigsawBlock.getFrontFacing(p.state());
            for (StructureTemplate.StructureBlockInfo c : jigsaws(child.getElement(), templates, child.getPosition(), child.getRotation())) {
                if (p.pos().relative(facing).equals(c.pos()) && JigsawBlock.getFrontFacing(c.state()) == facing.getOpposite()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The jigsaws an element offers the assembler, as plain block infos on every version. */
    private static List<StructureTemplate.StructureBlockInfo> jigsaws(StructurePoolElement element, StructureTemplateManager templates, BlockPos at, Rotation rotation) {
        List<StructureTemplate.StructureBlockInfo> infos = new ArrayList<>();
        //? if <1.21.2 {
        infos.addAll(element.getShuffledJigsawBlocks(templates, at, rotation, RandomSource.create(0)));
        //?}
        //? if >=1.21.2 <26.3 {
        /*element.getShuffledJigsawBlocks(templates, at, rotation, RandomSource.create(0)).forEach(jigsaw -> infos.add(jigsaw.info()));
        *///?}
        //? if >=26.3 {
        /*element.getShuffledJigsawBlocks(templates, at, rotation, RandomSource.create(0)).forEach(jigsaw -> infos.add(new StructureTemplate.StructureBlockInfo(jigsaw.pos(), jigsaw.state(), null)));
        *///?}
        return infos;
    }

    /** GeneralUtils.canJigsawsAttach, passed jigsaws the way this version's assembler passes them. */
    private static boolean mslJigsawsAttach(StructureTemplate.StructureBlockInfo first, StructureTemplate.StructureBlockInfo second) {
        //? if >=1.21.2 <1.21.5 {
        /*return GeneralUtils.canJigsawsAttach(StructureTemplate.JigsawBlockInfo.of(first), StructureTemplate.JigsawBlockInfo.of(second));
        *///?} else {
        return GeneralUtils.canJigsawsAttach(first, second);
        //?}
    }

    private static StructureTemplate.StructureBlockInfo jigsawInfo(FrontAndTop facing, String name, String target, Object joint) {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("name", name);
        nbt.putString("target", target);
        nbt.putString("pool", "minecraft:empty");
        nbt.putString("final_state", "minecraft:air");
        if (joint instanceof String text) {
            nbt.putString("joint", text);
        } else if (joint instanceof Integer number) {
            nbt.putInt("joint", number);
        }
        return new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, facing), nbt);
    }

    private static ResourceLocation templateId(StructurePoolElement element) {
        return element instanceof SinglePoolElement ? ((SinglePoolElementAccessor) element).moogs_structures_getTemplate().left().orElse(null) : null;
    }

    private static StructureTemplateManager templates(ServerLevel level) {
        //? if <26.3 {
        return level.getStructureManager();
        //?} else {
        /*return level.getStructureTemplateManager();
        *///?}
    }

    // ------------------------------------------------------------------ placement checks

    /**
     * max_footprint_in_liquid is a number from 0 to 1, and mc_versions one version range, on both structure types
     * that read them; anything else is refused. Both share a codec slot with older fields, and still write as plain
     * top-level keys.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void placementFieldValues(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (String good : List.of("0", "0.25", "1")) {
            accepted(helper, Structure.DIRECT_CODEC, generic("\"max_footprint_in_liquid\":" + good), wrong);
        }
        refused(helper, Structure.DIRECT_CODEC, generic("\"max_footprint_in_liquid\":1.5"), "outside of range", wrong);
        refused(helper, Structure.DIRECT_CODEC, generic("\"max_footprint_in_liquid\":-0.1"), "outside of range", wrong);
        refused(helper, Structure.DIRECT_CODEC, generic("\"max_footprint_in_liquid\":\"half\""), "", wrong);
        accepted(helper, Structure.DIRECT_CODEC, generic("\"cannot_spawn_in_liquid\":true,\"fully_submerged\":true,\"max_footprint_in_liquid\":0.5"), wrong);
        refused(helper, Structure.DIRECT_CODEC, generic("\"fully_submerged\":\"yes\""), "", wrong);

        for (String good : List.of("1.21.4-26.3", "1.21.1", "1.0-99")) {
            accepted(helper, Structure.DIRECT_CODEC, generic("\"mc_versions\":\"" + good + "\""), wrong);
            accepted(helper, Structure.DIRECT_CODEC, nether("\"mc_versions\":\"" + good + "\""), wrong);
        }
        refused(helper, Structure.DIRECT_CODEC, generic("\"mc_versions\":\"1.21.4-\""), "must specify both", wrong);
        refused(helper, Structure.DIRECT_CODEC, generic("\"mc_versions\":\"1.21.4-1.21\""), "minimum greater than its maximum", wrong);
        refused(helper, Structure.DIRECT_CODEC, generic("\"mc_versions\":\"latest\""), "non-numeric", wrong);
        refused(helper, Structure.DIRECT_CODEC, generic("\"mc_versions\":1.21"), "", wrong);
        refused(helper, Structure.DIRECT_CODEC, nether("\"mc_versions\":\"1.21.4-\""), "must specify both", wrong);

        // Written back, both are top-level keys beside the fields they share a slot with.
        Structure both = decode(helper, generic("\"max_footprint_in_liquid\":0.25,\"mc_versions\":\"1.21-99\""));
        JsonElement written = Structure.DIRECT_CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess()), both)
                .result().orElse(null);
        if (written == null || !written.isJsonObject()
                || !written.getAsJsonObject().has("max_footprint_in_liquid") || !written.getAsJsonObject().has("mc_versions")
                || !written.getAsJsonObject().has("start_pool") || !written.getAsJsonObject().has("cannot_spawn_in_liquid")) {
            wrong.add("written back as " + written + ", not with max_footprint_in_liquid, mc_versions, start_pool and cannot_spawn_in_liquid at the top");
        }
        finish(helper, wrong);
    }

    /**
     * Outside mc_versions a structure has no biome, so the game gives it no placement, and it turns down every spot;
     * inside, or without the field, it has its biomes as usual. On both structure types.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void mcVersionsGateBiomes(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        testPiece(helper);
        String current = VersionResolver.getCurrentVersionString();
        Set<?> everyVersion = Set.copyOf(decode(helper, generic("")).biomes().stream().toList());
        if (everyVersion.isEmpty()) {
            wrong.add("the test structure has no biomes without mc_versions");
        }
        Map<String, Boolean> ranges = new LinkedHashMap<>();
        ranges.put("1.0-1.20.6", false);
        ranges.put("100-200", false);
        ranges.put(current, true);
        ranges.put("1.21-99", true);
        for (Map.Entry<String, Boolean> range : ranges.entrySet()) {
            for (String json : List.of(generic("\"mc_versions\":\"" + range.getKey() + "\""), nether("\"mc_versions\":\"" + range.getKey() + "\""))) {
                GenericJigsawStructure structure = (GenericJigsawStructure) decode(helper, json);
                Set<?> biomes = Set.copyOf(structure.biomes().stream().toList());
                String type = structure instanceof GenericNetherJigsawStructure ? "nether" : "generic";
                if (structure.generatesOnThisVersion() != range.getValue()) {
                    wrong.add(type + " mc_versions " + range.getKey() + " on " + current + ": generates " + structure.generatesOnThisVersion());
                }
                if (range.getValue() ? !biomes.equals(everyVersion) : !biomes.isEmpty()) {
                    wrong.add(type + " mc_versions " + range.getKey() + " on " + current + ": " + biomes.size() + " biomes, not " + (range.getValue() ? everyVersion.size() : 0));
                }
            }
        }
        // Even handed every biome, a structure outside its range turns the spot down before reading any terrain.
        ChunkPos chunk = new ChunkPos(100, 100);
        ChunkGenerator dry = puddles(helper, (x, z) -> false);
        if (decode(helper, generic("\"mc_versions\":\"1.0-1.20.6\"")).findValidGenerationPoint(context(helper, dry, chunk)).isPresent()) {
            wrong.add("a structure outside its mc_versions still found a spot");
        }
        if (decode(helper, generic("\"mc_versions\":\"1.21-99\"")).findValidGenerationPoint(context(helper, dry, chunk)).isEmpty()) {
            wrong.add("a structure inside its mc_versions found no spot on dry ground");
        }
        finish(helper, wrong);
    }

    /**
     * The test pack's msl_test_gated set holds one structure outside its mc_versions, so at world load MSL marks the
     * set as starting nothing, and it stops pushing other sets away; msl_test_shared also holds a structure that
     * generates, so it stays on.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void versionGatedSetTurnedOff(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        //? if <1.21.2 {
        var sets = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        var structures = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        StructureSet gated = sets.get(id("msl_test_gated"));
        StructureSet shared = sets.get(id("msl_test_shared"));
        Structure gatedStructure = structures.get(id("msl_test_gated"));
        //?} else {
        /*var sets = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
        var structures = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);
        StructureSet gated = sets.getValue(id("msl_test_gated"));
        StructureSet shared = sets.getValue(id("msl_test_shared"));
        Structure gatedStructure = structures.getValue(id("msl_test_gated"));
        *///?}
        if (gated == null || shared == null || !(gatedStructure instanceof GenericJigsawStructure gatedJigsaw)) {
            wrong.add("the test pack's gated sets or structure did not load");
        } else {
            if (gatedJigsaw.generatesOnThisVersion() || gatedJigsaw.biomes().size() != 0) {
                wrong.add("msl_test_gated generates here, or has " + gatedJigsaw.biomes().size() + " biomes");
            }
            if (!(gated.placement() instanceof AdvancedRandomSpread gatedSpread) || !gatedSpread.isDisabled()) {
                wrong.add("the set holding only a structure outside its mc_versions is still on");
            }
            if (!(shared.placement() instanceof AdvancedRandomSpread sharedSpread) || sharedSpread.isDisabled()) {
                wrong.add("the set that also holds a structure that generates was turned off");
            }
        }
        finish(helper, wrong);
    }

    /**
     * cannot_spawn_in_liquid reads the column at the middle of the start piece, which MSL centres on the start chunk's
     * corner. A 5x5 start piece over dry land in a sea spawns, though the chunk's middle (7 blocks off in x and z,
     * where the check used to read) is water; the same piece over a pond in dry land doesn't. The piece lands with
     * its middle on the corner.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void liquidCheckAtStartPieceCentre(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        testPiece(helper);
        ChunkPos chunk = new ChunkPos(100, 100);
        int cx = chunk.getMinBlockX();
        int cz = chunk.getMinBlockZ();
        BiPredicate<Integer, Integer> underPiece = (x, z) -> Math.abs(x - cx) <= 2 && Math.abs(z - cz) <= 2;
        ChunkGenerator islandInSea = puddles(helper, (x, z) -> !underPiece.test(x, z));
        ChunkGenerator pondInLand = puddles(helper, underPiece);
        Structure checked = decode(helper, generic("\"cannot_spawn_in_liquid\":true"));
        Structure unchecked = decode(helper, generic(""));

        Optional<Structure.GenerationStub> onIsland = checked.findValidGenerationPoint(context(helper, islandInSea, chunk));
        if (onIsland.isEmpty()) {
            wrong.add("turned down dry land under the start piece (water 7 blocks off, at the chunk's middle)");
        } else {
            BoundingBox start = onIsland.get().getPiecesBuilder().build().pieces().get(0).getBoundingBox();
            if (start.minX() != cx - 2 || start.maxX() != cx + 2 || start.minZ() != cz - 2 || start.maxZ() != cz + 2) {
                wrong.add("the start piece landed at " + start + ", not centred on the chunk corner " + cx + ", " + cz);
            }
        }
        if (checked.findValidGenerationPoint(context(helper, pondInLand, chunk)).isPresent()) {
            wrong.add("spawned with water under the start piece (dry land at the chunk's middle)");
        }
        if (unchecked.findValidGenerationPoint(context(helper, pondInLand, chunk)).isEmpty()) {
            wrong.add("without cannot_spawn_in_liquid, water under the piece still turned the spot down");
        }
        if (!GenericJigsawStructure.isColumnInLiquid(context(helper, pondInLand, chunk), cx, cz)
                || GenericJigsawStructure.isColumnInLiquid(context(helper, pondInLand, chunk), cx + 7, cz + 7)) {
            wrong.add("the test terrain's columns read wrong");
        }
        finish(helper, wrong);
    }

    /**
     * A Nether structure's top stays at y 122 or under, out of the bedrock roof (y 123 to 127), over terrain shaped like
     * the Nether's: rock to y 60, a ledge from y 71 to 85, open air to y 117 and the roof from y 118. Each structure is
     * 14 rows tall: one piece, or a 7-row start with a 7-row piece on its jigsaw. HIGHEST_LAND 30 over the land would
     * put it on the ledge with its top at y 128, so it goes on the lower land at y 60 instead. Ones that already stay
     * under the roof don't move: with no offset it fits on the ledge, and with max_y_allowed 110 it is lowered to
     * that, as before. LOWEST_LAND 50 over the land has nowhere it fits, so it is lowered until its top is at y 122, as
     * is a FIXED_HEIGHT start at y 115. The same start stays at y 115 where the terrain is open at the top, and one set
     * at y 130, on top of the roof, stays too.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void netherStructuresStayUnderTheRoof(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        buildPiece(helper, ROOF + "column", new Vec3i(1, 14, 1));
        buildPiece(helper, ROOF + "base", new Vec3i(1, 7, 1),
                new TestJigsaw(new BlockPos(0, 6, 0), FrontAndTop.UP_NORTH, "minecraft:empty", "moogs_structures:" + ROOF + "link", "moogs_structures:" + ROOF + "tops"));
        buildPiece(helper, ROOF + "top", new Vec3i(1, 7, 1),
                new TestJigsaw(new BlockPos(0, 0, 0), FrontAndTop.DOWN_NORTH, "moogs_structures:" + ROOF + "link", "minecraft:empty", "minecraft:empty"));
        ChunkGenerator roofed = netherTerrain(helper, true);
        ChunkGenerator open = netherTerrain(helper, false);

        for (String start : List.of("column", "base")) {
            roofStart(helper, roofed, start, "\"land_search_direction\":\"HIGHEST_LAND\",\"start_height\":{\"absolute\":30}", 90, "on a high ledge", wrong);
            roofStart(helper, roofed, start, "\"land_search_direction\":\"HIGHEST_LAND\",\"start_height\":{\"absolute\":0}", 85, "fitting on the ledge", wrong);
            roofStart(helper, roofed, start, "\"land_search_direction\":\"HIGHEST_LAND\",\"start_height\":{\"absolute\":30},\"y_allowance\":{\"max_y_allowed\":110}", 97, "under max_y_allowed", wrong);
            roofStart(helper, roofed, start, "\"land_search_direction\":\"LOWEST_LAND\",\"start_height\":{\"absolute\":50}", 109, "with no land low enough", wrong);
            roofStart(helper, roofed, start, "\"land_search_direction\":\"FIXED_HEIGHT\",\"start_height\":{\"absolute\":115}", 109, "at a fixed height", wrong);
            roofStart(helper, open, start, "\"land_search_direction\":\"FIXED_HEIGHT\",\"start_height\":{\"absolute\":115}", 115, "with no roof", wrong);
            roofStart(helper, roofed, start, "\"land_search_direction\":\"FIXED_HEIGHT\",\"start_height\":{\"absolute\":130}", 130, "on top of the roof", wrong);
        }
        finish(helper, wrong);
    }

    /**
     * burying_type LOWEST_CORNER on the Nether type: the land is searched for under each corner of the 5x5 start piece
     * and the lowest is used. The ground is at y 60, and at y 55 under the piece's east side (from x 2 east of the chunk
     * corner, the piece's middle). HIGHEST_LAND puts the base on the ground at 60 (55 with LOWEST_CORNER); LOWEST_LAND
     * one above it, at 61 (56). The type refuses the other burying types, and LOWEST_CORNER with FIXED_HEIGHT.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void netherLowestCorner(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        buildPiece(helper, ROOF + "wide", new Vec3i(5, 3, 5));
        int stepX = new ChunkPos(100, 100).getMinBlockX() + 2;
        ChunkGenerator stepped = netherTerrain(helper, (x, y, z) -> y <= (x >= stepX ? 55 : 60) || y >= 118);
        String bury = ",\"burying_type\":\"LOWEST_CORNER\"";
        String highest = "\"land_search_direction\":\"HIGHEST_LAND\",\"start_height\":{\"absolute\":0}";
        String lowest = "\"land_search_direction\":\"LOWEST_LAND\",\"start_height\":{\"absolute\":0}";
        netherStart(helper, stepped, "wide", highest, 60, 2, "HIGHEST_LAND", wrong);
        netherStart(helper, stepped, "wide", highest + bury, 55, 2, "HIGHEST_LAND with LOWEST_CORNER", wrong);
        netherStart(helper, stepped, "wide", lowest, 61, 2, "LOWEST_LAND", wrong);
        netherStart(helper, stepped, "wide", lowest + bury, 56, 2, "LOWEST_LAND with LOWEST_CORNER", wrong);
        refused(helper, Structure.DIRECT_CODEC, netherJson("wide", highest + ",\"burying_type\":\"AVERAGE_LAND\""), "only take burying_type LOWEST_CORNER", wrong);
        refused(helper, Structure.DIRECT_CODEC, netherJson("wide", "\"land_search_direction\":\"FIXED_HEIGHT\",\"start_height\":{\"absolute\":40}" + bury), "needs a land search", wrong);
        refused(helper, Structure.DIRECT_CODEC, netherJson("wide", highest + ",\"burying_type\":\"SIDEWAYS\""), "", wrong);
        finish(helper, wrong);
    }

    /**
     * land_search_direction CEILING on the Nether type: a 3x4x3 piece hangs with its top right under the highest
     * ceiling it fits under, read from the terrain before caves. The test terrain has ground to y 60, a ledge of rock
     * from 71 to 85 and the roof's rock from 118. Under the roof the piece hangs from 114 to 117; ledge_offset_y 2 sets
     * its top 2 rows into the rock. Its top stays at y 122 or lower, the roof margin: a roof from y 123 lets it hang up
     * to 122, one from 124 is passed by for the ledge's ceiling (top at 70). Lava under the roof is passed by too. With
     * no ceiling at all it isn't placed. Over a lava sea it hangs, unless cannot_spawn_in_liquid wants rock under it.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void hangingStructurePlacement(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        buildPiece(helper, ROOF + "hang", new Vec3i(3, 4, 3));
        String ceiling = "\"land_search_direction\":\"CEILING\",\"start_height\":{\"absolute\":0}";
        ChunkGenerator roofed = netherTerrain(helper, true);
        hangs(helper, roofed, ceiling, 114, "under the roof", wrong);
        hangs(helper, roofed, ceiling + ",\"ledge_offset_y\":2", 116, "with ledge_offset_y 2", wrong);
        hangs(helper, netherTerrain(helper, (x, y, z) -> y <= 60 || (y >= 71 && y <= 85) || y >= 123), ceiling, 119, "under a roof from y 123", wrong);
        hangs(helper, netherTerrain(helper, (x, y, z) -> y <= 60 || (y >= 71 && y <= 85) || y >= 124), ceiling, 67, "under a roof from y 124, above the margin", wrong);
        hangs(helper, netherTerrain(helper, (x, y, z) -> y <= 60 || (y >= 71 && y <= 85) || y >= 118, (x, y, z) -> y >= 112), ceiling, 67, "with lava under the roof", wrong);
        hangs(helper, netherTerrain(helper, (x, y, z) -> y <= 60), ceiling, null, "with no ceiling", wrong);
        ChunkGenerator lavaSea = netherTerrain(helper, (x, y, z) -> y >= 118, (x, y, z) -> y <= 32);
        hangs(helper, lavaSea, ceiling, 114, "over the lava sea", wrong);
        hangs(helper, lavaSea, ceiling + ",\"cannot_spawn_in_liquid\":true", null, "over the lava sea with cannot_spawn_in_liquid", wrong);
        finish(helper, wrong);
    }

    /** Lays out the hanging test piece with these placement fields and checks its base (its top 3 rows up), or that it isn't placed when {@code wantBase} is null. */
    private static void hangs(GameTestHelper helper, ChunkGenerator terrain, String placement, Integer wantBase, String what, List<String> wrong) {
        Structure structure = decode(helper, netherJson("hang", placement));
        Optional<Structure.GenerationStub> stub = structure.findValidGenerationPoint(context(helper, terrain, new ChunkPos(100, 100)));
        List<StructurePiece> pieces = stub.isEmpty() ? List.of() : stub.get().getPiecesBuilder().build().pieces();
        if (pieces.isEmpty()) {
            if (wantBase != null) {
                wrong.add("hanging " + what + ": not placed, not from y " + wantBase);
            }
            return;
        }
        BoundingBox box = pieces.get(0).getBoundingBox();
        if (wantBase == null) {
            wrong.add("hanging " + what + ": placed from y " + box.minY() + " to " + box.maxY());
        } else if (box.minY() != wantBase || box.maxY() != wantBase + 3) {
            wrong.add("hanging " + what + ": from y " + box.minY() + " to " + box.maxY() + ", not " + wantBase + " to " + (wantBase + 3));
        }
    }

    /**
     * protect_from_carvers: the carvers leave each piece's box alone, with a skirt round its bottom and a plug under it
     * that narrows with depth to at most that many rows, and cut everything else as before. Here a 5x3x5 piece is set on
     * the ground at y 60 with 6 rows kept: its whole footprint is kept up to its top at 62 and not a row over, the column
     * beside its bottom corner is kept (the skirt), its middle is kept a row under it but not 7 rows under, its corner is
     * not kept 6 rows under (the plug narrows), and nothing 6 columns out. A structure without the field keeps nothing,
     * so its chunks get no guard. A piece hanging from the ceiling keeps the rows of rock right over it, exactly within its
     * footprint, without the field. Both MSL types take it, from 0 to 64 rows.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void carversLeaveProtectedGround(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        buildPiece(helper, ROOF + "guarded", new Vec3i(5, 3, 5));
        ChunkGenerator flat = netherTerrain(helper, (x, y, z) -> y <= 60 || y >= 118);
        String land = "\"land_search_direction\":\"HIGHEST_LAND\",\"start_height\":{\"absolute\":0}";
        ChunkPos chunk = new ChunkPos(100, 100);

        StructureStart kept = laidOutStart(helper, flat, netherJson("guarded", land + ",\"protect_from_carvers\":6"), chunk, wrong);
        StructureStart plain = laidOutStart(helper, flat, netherJson("guarded", land), chunk, wrong);
        if (kept != null && plain != null) {
            BoundingBox box = kept.getPieces().get(0).getBoundingBox();
            if (box.minY() != 60 || box.maxY() != 62) {
                wrong.add("the piece stands from y " + box.minY() + " to " + box.maxY() + ", not 60 to 62");
            }
            // Each block asked of the guard of the chunk it is in.
            int mx = box.minX() + 2;
            int mz = box.minZ() + 2;
            expectKept(kept, box.minX(), box.maxY(), box.minZ(), true, "the piece's top corner", wrong);
            expectKept(kept, box.minX(), box.minY(), box.minZ(), true, "the piece's bottom corner", wrong);
            expectKept(kept, box.minX() - 1, box.minY(), box.minZ(), true, "the column west of the piece's bottom corner", wrong);
            expectKept(kept, mx, box.minY() - 1, mz, true, "a row under the piece's middle", wrong);
            expectKept(kept, mx, box.minY() - 7, mz, false, "7 rows under the piece's middle", wrong);
            expectKept(kept, box.minX(), box.minY() - 6, box.minZ(), false, "6 rows under the piece's corner", wrong);
            expectKept(kept, mx, box.maxY() + 1, mz, false, "the row over the piece", wrong);
            expectKept(kept, box.minX() - 6, box.minY(), mz, false, "6 columns west of the piece", wrong);
            if (CarverGuard.from(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), List.of(kept)) == null) {
                wrong.add("no guard for the chunk under a protected piece");
            }
            if (CarverGuard.from(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), List.of(plain)) != null) {
                wrong.add("a guard for a structure without protect_from_carvers");
            }
            // A chunk finds structures only through the start's box, so the box reaches as far as the skirt does.
            // Without that a skirt crossing into a chunk past the pieces' box stops there in a flat wall.
            BoundingBox start = kept.getBoundingBox();
            BoundingBox pieces = kept.getPieces().get(0).getBoundingBox();
            if (start.minX() > pieces.minX() - CarverGuard.REACH || start.maxZ() < pieces.maxZ() + CarverGuard.REACH) {
                wrong.add("the start's box " + start + " doesn't reach the skirt " + CarverGuard.REACH + " blocks past " + pieces);
            }
            if (!plain.getBoundingBox().equals(plain.getPieces().get(0).getBoundingBox())) {
                wrong.add("a structure without protect_from_carvers or terrain adaptation has a wider box than its piece");
            }
        }
        // The same for the enhanced terrain adaptation, which reaches its kernel's radius past the pieces grown by
        // their x/z padding: the structure's own, and a piece's own override that reaches further than the
        // structure's. Padding turns with the piece, so the larger of x and z counts on every side.
        String kernel = "{\"kernel_size\":46,\"kernel_distance\":6,\"top\":\"bury\",\"bottom\":\"carve\"}";
        String padded = "{\"kernel_size\":46,\"kernel_distance\":6,\"top\":\"bury\",\"bottom\":\"carve\",\"padding\":{\"x\":3,\"z\":1,\"top\":4,\"bottom\":0}}";
        String small = "{\"kernel_size\":12,\"kernel_distance\":6,\"top\":\"bury\",\"bottom\":\"carve\"}";
        // A structure with the small kernel whose one piece has this adaptation of its own.
        java.util.function.Function<String, String> pieceOwn = adaptation -> netherJson("guarded", land + ",\"enhanced_terrain_adaptation\":" + small).replace(
                "\"element_type\":\"minecraft:single_pool_element\"",
                "\"element_type\":\"moogs_structures:mirroring_single_pool_element\",\"mirror\":\"NONE\",\"enhanced_terrain_adaptation\":" + adaptation);
        record Reach(StructureStart start, int blocks, String what) {}
        List<Reach> reaches = Arrays.asList(
                new Reach(laidOutStart(helper, flat, netherJson("guarded", land + ",\"protect_from_carvers\":6,\"enhanced_terrain_adaptation\":" + kernel), chunk, wrong), 23, "the structure's kernel"),
                new Reach(laidOutStart(helper, flat, pieceOwn.apply(kernel), chunk, wrong), 23, "a piece's own kernel"),
                new Reach(laidOutStart(helper, flat, netherJson("guarded", land + ",\"enhanced_terrain_adaptation\":" + padded), chunk, wrong), 26, "the structure's padded kernel"),
                new Reach(laidOutStart(helper, flat, pieceOwn.apply(padded), chunk, wrong), 26, "a piece's own padded kernel"));
        for (Reach reach : reaches) {
            if (reach.start() == null) {
                continue;
            }
            BoundingBox box = reach.start().getBoundingBox();
            BoundingBox piece = reach.start().getPieces().get(0).getBoundingBox();
            if (!box.equals(piece.inflatedBy(reach.blocks()))) {
                wrong.add("the start's box " + box + " isn't " + reach.blocks() + " blocks past " + piece + " for " + reach.what());
            }
        }
        // A hanging piece keeps the rock right over it exactly, its footprint only, even without the field.
        StructureStart hanging = laidOutStart(helper, flat, netherJson("guarded", "\"land_search_direction\":\"CEILING\",\"start_height\":{\"absolute\":0}"), chunk, wrong);
        if (hanging != null) {
            BoundingBox box = hanging.getPieces().get(0).getBoundingBox();
            int rock = GenericNetherJigsawStructure.HANGING_ROCK_ROWS;
            expectKept(hanging, box.minX(), box.maxY() + 1, box.minZ(), true, "the rock over a hanging piece's corner", wrong);
            expectKept(hanging, box.maxX(), box.maxY() + rock, box.maxZ(), true, "the top row of rock over a hanging piece", wrong);
            expectKept(hanging, box.minX(), box.maxY() + rock + 1, box.minZ(), false, "the row over a hanging piece's rock", wrong);
            expectKept(hanging, box.minX() - 1, box.maxY() + 1, box.minZ(), false, "the rock beside a hanging piece", wrong);
            expectKept(hanging, box.minX(), box.minY() - 1, box.minZ(), false, "the row under a hanging piece", wrong);
            // The carvers only ask for a guard where the structure says it keeps something, a step expectKept skips.
            if (!((GenericJigsawStructure) hanging.getStructure()).keepsAnythingFromCarvers()) {
                wrong.add("a hanging structure without protect_from_carvers says it keeps nothing, so its chunks get no guard");
            }
        }
        if (!((GenericJigsawStructure) decode(helper, generic("\"protect_from_carvers\":0"))).keepsAnythingFromCarvers()) {
            wrong.add("the overworld type with protect_from_carvers 0 keeps nothing");
        }
        if (((GenericJigsawStructure) decode(helper, generic(""))).keepsAnythingFromCarvers()) {
            wrong.add("the overworld type without protect_from_carvers keeps something");
        }
        refused(helper, Structure.DIRECT_CODEC, netherJson("guarded", land + ",\"protect_from_carvers\":-1"), "", wrong);
        refused(helper, Structure.DIRECT_CODEC, netherJson("guarded", land + ",\"protect_from_carvers\":65"), "", wrong);
        refused(helper, Structure.DIRECT_CODEC, generic("\"protect_from_carvers\":\"deep\""), "", wrong);
        finish(helper, wrong);
    }

    /** The start this structure lays out at {@code chunk}, or null (and a line in {@code wrong}) when it doesn't spawn. */
    private static StructureStart laidOutStart(GameTestHelper helper, ChunkGenerator terrain, String json, ChunkPos chunk, List<String> wrong) {
        Structure structure = decode(helper, json);
        Optional<Structure.GenerationStub> stub = structure.findValidGenerationPoint(context(helper, terrain, chunk));
        if (stub.isEmpty()) {
            wrong.add("didn't spawn: " + json);
            return null;
        }
        return new StructureStart(structure, chunk, 0, stub.get().getPiecesBuilder().build());
    }

    private static void expectKept(StructureStart start, int x, int y, int z, boolean want, String what, List<String> wrong) {
        CarverGuard guard = CarverGuard.from(new ChunkPos(x >> 4, z >> 4), List.of(start));
        if ((guard != null && guard.keeps(x & 15, y, z & 15)) != want) {
            wrong.add(what + (want ? " is carved" : " is kept from the carvers"));
        }
    }

    private static final String ROOF = "gametest/roof/";

    /** Lays out a 14-row Nether structure from this start piece with these placement fields, and checks where it lands. */
    private static void roofStart(GameTestHelper helper, ChunkGenerator terrain, String start, String placement, int wantBase, String what, List<String> wrong) {
        netherStart(helper, terrain, start, placement, wantBase, 13, what, wrong);
    }

    /** Lays out a Nether structure from this start piece with these placement fields, and checks its base and its top, {@code height} rows above. */
    private static void netherStart(GameTestHelper helper, ChunkGenerator terrain, String start, String placement, int wantBase, int height, String what, List<String> wrong) {
        Structure structure = decode(helper, netherJson(start, placement));
        Optional<Structure.GenerationStub> stub = structure.findValidGenerationPoint(context(helper, terrain, new ChunkPos(100, 100)));
        if (stub.isEmpty()) {
            wrong.add(start + " " + what + ": didn't spawn");
            return;
        }
        List<StructurePiece> pieces = stub.get().getPiecesBuilder().build().pieces();
        int base = pieces.get(0).getBoundingBox().minY();
        int top = pieces.stream().mapToInt(piece -> piece.getBoundingBox().maxY()).max().orElseThrow();
        if (base != wantBase || top != wantBase + height) {
            wrong.add(start + " " + what + ": from y " + base + " to " + top + " in " + pieces.size() + " pieces, not " + wantBase + " to " + (wantBase + height));
        }
    }

    /** A Nether structure whose start pool is this test piece alone, size 1, with these placement fields. */
    private static String netherJson(String start, String placement) {
        return "{\"type\":\"moogs_structures:moogs_structures_generic_nether_jigsaw_structure\",\"start_pool\":{\"fallback\":\"minecraft:empty\",\"elements\":[{\"weight\":1,\"element\":"
                + "{\"element_type\":\"minecraft:single_pool_element\",\"location\":\"moogs_structures:" + ROOF + start + "\",\"processors\":\"minecraft:empty\",\"projection\":\"rigid\"}}]},"
                + "\"size\":1,\"biomes\":\"#minecraft:is_nether\",\"step\":\"surface_structures\",\"spawn_overrides\":{}," + placement + "}";
    }

    /**
     * max_footprint_in_liquid reads an even grid over the start piece, edges and corners included, at most five
     * columns a side, and turns the spot down when more than that share is over liquid. Here two of the 5x5 piece's
     * five columns of samples are in water: a share of 0.4.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void footprintInLiquidShare(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Map<String, int[]> grids = new LinkedHashMap<>();
        grids.put("0-0", new int[]{0});
        grids.put("0-1", new int[]{0, 1});
        grids.put("0-4", new int[]{0, 1, 2, 3, 4});
        grids.put("0-5", new int[]{0, 1, 3, 4, 5});
        grids.put("0-8", new int[]{0, 2, 4, 6, 8});
        grids.put("-10-89", new int[]{-10, 15, 40, 64, 89});
        for (Map.Entry<String, int[]> grid : grids.entrySet()) {
            String[] ends = grid.getKey().split("(?<=\\d)-");
            int[] got = GenericJigsawStructure.footprintSamples(Integer.parseInt(ends[0]), Integer.parseInt(ends[1]));
            if (!java.util.Arrays.equals(got, grid.getValue())) {
                wrong.add("columns " + grid.getKey() + " sampled at " + java.util.Arrays.toString(got) + ", not " + java.util.Arrays.toString(grid.getValue()));
            }
        }

        testPiece(helper);
        ChunkPos chunk = new ChunkPos(100, 100);
        int cx = chunk.getMinBlockX();
        int cz = chunk.getMinBlockZ();
        ChunkGenerator westWet = puddles(helper, (x, z) -> x <= cx - 1);
        double share = GenericJigsawStructure.footprintInLiquid(context(helper, westWet, chunk), new BoundingBox(cx - 2, 60, cz - 2, cx + 2, 70, cz + 2));
        if (share != 0.4) {
            wrong.add("a 5x5 box with two of its five columns in water read " + share + " in liquid, not 0.4");
        }
        Map<String, Boolean> spawns = new LinkedHashMap<>();
        spawns.put("", true);
        spawns.put("\"max_footprint_in_liquid\":0.4", true);
        spawns.put("\"max_footprint_in_liquid\":1", true);
        spawns.put("\"max_footprint_in_liquid\":0.39", false);
        spawns.put("\"max_footprint_in_liquid\":0", false);
        for (Map.Entry<String, Boolean> spawn : spawns.entrySet()) {
            boolean found = decode(helper, generic(spawn.getKey())).findValidGenerationPoint(context(helper, westWet, chunk)).isPresent();
            if (found != spawn.getValue()) {
                wrong.add("with {" + spawn.getKey() + "} over a footprint 0.4 in water it " + (found ? "spawned" : "was turned down"));
            }
        }
        finish(helper, wrong);
    }

    /**
     * The Nether type's min_footprint_in_liquid and max_footprint_in_liquid read the liquid in the start piece's bottom
     * row or the row under it, on the same grid, not the top of each column (the Nether's roof). The 5x5 piece starts
     * at y 30 in rock to y 40, with a lava lake from y 20 to 31 under the west two of its five columns of samples: a
     * share of 0.4. At y 32 the row under the piece is the top of the lake, and at y 45, in the air over the
     * rock, nothing is under it. The two fields are numbers from 0 to 1, the minimum no more than the maximum.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void netherFootprintInLiquid(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        testPiece(helper);
        ChunkPos chunk = new ChunkPos(100, 100);
        int cx = chunk.getMinBlockX();
        int cz = chunk.getMinBlockZ();
        ChunkGenerator westLake = netherTerrain(helper, (x, y, z) -> y <= 40 && !(x <= cx - 1 && y >= 20 && y <= 31), (x, y, z) -> x <= cx - 1 && y >= 20 && y <= 31);
        Map<Integer, Double> shares = new LinkedHashMap<>();
        shares.put(30, 0.4);
        shares.put(32, 0.4);
        shares.put(45, 0.0);
        for (Map.Entry<Integer, Double> share : shares.entrySet()) {
            int y = share.getKey();
            double got = GenericNetherJigsawStructure.footprintInLiquidAtBase(context(helper, westLake, chunk), new BoundingBox(cx - 2, y, cz - 2, cx + 2, y, cz + 2));
            if (got != share.getValue()) {
                wrong.add("a 5x5 piece at y " + y + " read " + got + " in liquid, not " + share.getValue());
            }
        }

        Map<String, Boolean> spawns = new LinkedHashMap<>();
        spawns.put("", true);
        spawns.put("\"min_footprint_in_liquid\":0.4", true);
        spawns.put("\"min_footprint_in_liquid\":0", true);
        spawns.put("\"min_footprint_in_liquid\":0.41", false);
        spawns.put("\"min_footprint_in_liquid\":1", false);
        spawns.put("\"max_footprint_in_liquid\":0.4", true);
        spawns.put("\"max_footprint_in_liquid\":0.39", false);
        spawns.put("\"min_footprint_in_liquid\":0.2,\"max_footprint_in_liquid\":0.6", true);
        spawns.put("\"cannot_spawn_in_liquid\":true,\"min_footprint_in_liquid\":0.4", true);
        for (Map.Entry<String, Boolean> spawn : spawns.entrySet()) {
            String fields = "\"land_search_direction\":\"FIXED_HEIGHT\",\"start_height\":{\"absolute\":30}" + (spawn.getKey().isEmpty() ? "" : "," + spawn.getKey());
            Optional<Structure.GenerationStub> stub = decode(helper, netherTestPiece(fields)).findValidGenerationPoint(context(helper, westLake, chunk));
            if (stub.isPresent() != spawn.getValue()) {
                wrong.add("with {" + spawn.getKey() + "} at y 30, 0.4 in lava, it " + (stub.isPresent() ? "spawned" : "was turned down"));
            } else if (stub.isPresent() && stub.get().getPiecesBuilder().build().pieces().get(0).getBoundingBox().minY() != 30) {
                wrong.add("with {" + spawn.getKey() + "} the piece didn't stay at y 30");
            }
        }

        for (String good : List.of("0", "0.75", "1")) {
            accepted(helper, Structure.DIRECT_CODEC, nether("\"min_footprint_in_liquid\":" + good), wrong);
            accepted(helper, Structure.DIRECT_CODEC, nether("\"max_footprint_in_liquid\":" + good), wrong);
        }
        refused(helper, Structure.DIRECT_CODEC, nether("\"min_footprint_in_liquid\":1.5"), "outside of range", wrong);
        refused(helper, Structure.DIRECT_CODEC, nether("\"min_footprint_in_liquid\":-0.1"), "outside of range", wrong);
        refused(helper, Structure.DIRECT_CODEC, nether("\"min_footprint_in_liquid\":\"most\""), "", wrong);
        refused(helper, Structure.DIRECT_CODEC, nether("\"min_footprint_in_liquid\":0.8,\"max_footprint_in_liquid\":0.5"), "is more than max_footprint_in_liquid", wrong);

        // Written back, both are top-level keys beside cannot_spawn_in_liquid, which they share a slot with.
        Structure both = decode(helper, nether("\"cannot_spawn_in_liquid\":true,\"min_footprint_in_liquid\":0.25,\"max_footprint_in_liquid\":0.75"));
        JsonElement written = Structure.DIRECT_CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess()), both)
                .result().orElse(null);
        if (written == null || !written.isJsonObject()
                || !written.getAsJsonObject().has("min_footprint_in_liquid") || !written.getAsJsonObject().has("max_footprint_in_liquid")
                || !written.getAsJsonObject().has("cannot_spawn_in_liquid")) {
            wrong.add("written back as " + written + ", not with min_footprint_in_liquid, max_footprint_in_liquid and cannot_spawn_in_liquid at the top");
        }
        finish(helper, wrong);
    }

    /**
     * requires_liquid_below on a versioned element: fluid is a liquid (any when left out), min_fraction 0 to 1, depth 0
     * to 64. Over a 5x5 piece at y 30, a lava lake from y 20 to 27 is in reach from depth 3 (row 27), not depth 2, and
     * only counts as lava, not water. With the lake under the west two of the five columns of samples, the share is 0.4.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void liquidBelowValues(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String at = "\"location\":\"moogs_structures:msl_arena\",\"requires_liquid_below\":";
        refused(helper, StructurePoolElement.CODEC, versioned(at + "{\"min_fraction\":1.5}"), "outside of range", wrong);
        refused(helper, StructurePoolElement.CODEC, versioned(at + "{\"depth\":-1}"), "outside of range [0:64]", wrong);
        refused(helper, StructurePoolElement.CODEC, versioned(at + "{\"depth\":65}"), "outside of range [0:64]", wrong);
        refused(helper, StructurePoolElement.CODEC, versioned(at + "{\"fluid\":\"minecraft:empty\"}"), "not minecraft:empty", wrong);
        refused(helper, StructurePoolElement.CODEC, versioned(at + "{\"fluid\":\"minecraft:not_a_fluid\"}"), "", wrong);
        refused(helper, StructurePoolElement.CODEC, versioned(at + "\"lava\""), "", wrong);
        accepted(helper, StructurePoolElement.CODEC, versioned(at + "{}"), wrong);
        accepted(helper, StructurePoolElement.CODEC, versioned(at + "{\"fluid\":\"minecraft:lava\",\"min_fraction\":0.6,\"depth\":3}"), wrong);
        StructurePoolElement plain = decode(helper, StructurePoolElement.CODEC, versioned(at + "{}"));
        if (!(plain instanceof VersionAwareSinglePoolElement versioned) || !versioned.liquidBelow().equals(Optional.of(new LiquidBelow(Optional.empty(), 0.5, 1)))) {
            wrong.add("{} didn't load as any liquid, half the columns, one row down: " + plain);
        }

        ChunkPos chunk = new ChunkPos(100, 100);
        int cx = chunk.getMinBlockX();
        int cz = chunk.getMinBlockZ();
        ChunkGenerator lake = netherTerrain(helper, (x, y, z) -> y < 20, (x, y, z) -> y >= 20 && y <= 27);
        ChunkGenerator westLake = netherTerrain(helper, (x, y, z) -> y < 20, (x, y, z) -> x <= cx - 1 && y >= 20 && y <= 27);
        BoundingBox box = new BoundingBox(cx - 2, 30, cz - 2, cx + 2, 32, cz + 2);
        RandomState random = helper.getLevel().getChunkSource().randomState();
        Map<String, Double> shares = new LinkedHashMap<>();
        shares.put("lava,2,lake", 0.0);
        shares.put("lava,3,lake", 1.0);
        shares.put("any,3,lake", 1.0);
        shares.put("water,3,lake", 0.0);
        shares.put("lava,3,west", 0.4);
        for (Map.Entry<String, Double> share : shares.entrySet()) {
            String[] parts = share.getKey().split(",");
            Optional<net.minecraft.world.level.material.Fluid> fluid = switch (parts[0]) {
                case "lava" -> Optional.of(net.minecraft.world.level.material.Fluids.LAVA);
                case "water" -> Optional.of(net.minecraft.world.level.material.Fluids.WATER);
                default -> Optional.empty();
            };
            ChunkGenerator terrain = parts[2].equals("lake") ? lake : westLake;
            double got = new LiquidBelow(fluid, 0.5, Integer.parseInt(parts[1])).share(box, (x, z) -> terrain.getBaseColumn(x, z, helper.getLevel(), random));
            if (got != share.getValue()) {
                wrong.add(parts[0] + " to depth " + parts[1] + " over the " + parts[2] + " read " + got + ", not " + share.getValue());
            }
        }
        LiquidBelow most = new LiquidBelow(Optional.empty(), 0.41, 3);
        LiquidBelow some = new LiquidBelow(Optional.empty(), 0.4, 3);
        LiquidBelow.Columns west = (x, z) -> westLake.getBaseColumn(x, z, helper.getLevel(), random);
        if (most.holds(box, west) || !some.holds(box, west)) {
            wrong.add("a share of 0.4 held for min_fraction 0.41 (" + most.holds(box, west) + ") or not for 0.4 (" + some.holds(box, west) + ")");
        }
        finish(helper, wrong);
    }

    /**
     * A piece with requires_liquid_below is laid out only where it ends up over that liquid, and otherwise the assembler
     * goes on as for a piece that doesn't fit. A 3x1x3 start at a fixed height of 30, with a jigsaw to a pool holding
     * one piece that needs lava in its own lowest row (depth 0). The Nether type lays the structure out one row lower
     * and raises it after, so the piece is judged at row 30, where it ends up: with lava there it is placed beside the
     * start, with rock there it isn't. A structure that finds its height after the layout can't judge it, and places it.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void liquidBelowPicksPieces(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String dir = "gametest/liquid_below/";
        String link = "moogs_structures:" + dir + "link";
        buildPiece(helper, dir + "start", new Vec3i(3, 1, 3),
                new TestJigsaw(new BlockPos(2, 0, 1), FrontAndTop.EAST_UP, "minecraft:empty", link, "moogs_structures:" + dir + "children"));
        buildPiece(helper, dir + "child", new Vec3i(3, 1, 3),
                new TestJigsaw(new BlockPos(0, 0, 1), FrontAndTop.WEST_UP, link, "minecraft:empty", "minecraft:empty"));
        ChunkGenerator lavaRow = netherTerrain(helper, (x, y, z) -> y <= 29, (x, y, z) -> y == 30);
        ChunkGenerator rock = netherTerrain(helper, (x, y, z) -> y <= 30);
        String fixed = "\"land_search_direction\":\"FIXED_HEIGHT\",\"start_height\":{\"absolute\":30}";
        expectLiquidBelowPieces(helper, lavaRow, dir, fixed, 2, "at a fixed height with lava in row 30", wrong);
        expectLiquidBelowPieces(helper, rock, dir, fixed, 1, "at a fixed height with rock in row 30", wrong);
        expectLiquidBelowPieces(helper, rock, dir, "\"land_search_direction\":\"HIGHEST_LAND\",\"start_height\":{\"absolute\":0}", 2, "found on land after the layout", wrong);
        finish(helper, wrong);
    }

    private static void expectLiquidBelowPieces(GameTestHelper helper, ChunkGenerator terrain, String dir, String placement, int want, String what, List<String> wrong) {
        String json = "{\"type\":\"moogs_structures:moogs_structures_generic_nether_jigsaw_structure\",\"start_pool\":{\"fallback\":\"minecraft:empty\",\"elements\":[{\"weight\":1,\"element\":"
                + "{\"element_type\":\"minecraft:single_pool_element\",\"location\":\"moogs_structures:" + dir + "start\",\"processors\":\"minecraft:empty\",\"projection\":\"rigid\"}}]},"
                + "\"size\":1,\"biomes\":\"#minecraft:is_nether\",\"step\":\"surface_structures\",\"spawn_overrides\":{}," + placement + "}";
        Optional<Structure.GenerationStub> stub = decode(helper, json).findValidGenerationPoint(context(helper, terrain, new ChunkPos(100, 100)));
        if (stub.isEmpty()) {
            wrong.add(what + ": didn't spawn");
            return;
        }
        List<StructurePiece> pieces = stub.get().getPiecesBuilder().build().pieces();
        if (pieces.size() != want) {
            wrong.add(what + ": " + pieces.size() + " pieces, not " + want);
        } else if (want == 2 && placement.contains("FIXED_HEIGHT") && pieces.get(1).getBoundingBox().minY() != 30) {
            wrong.add(what + ": the piece needing lava ended up at y " + pieces.get(1).getBoundingBox().minY() + ", not 30");
        }
    }

    /**
     * valid_biome_radius_check reads the biomes at the ground's height under the start piece, whose middle MSL puts
     * on the start chunk's corner, on every version. Biomes here change with height (desert from y 120 up), the
     * ground is 13 blocks lower under a pond than on dry land, and start_height 64 sits on top of the ground. With
     * the pond at the corner the check finds no desert and the structure spawns; with the pond 7 blocks off in x and
     * z (at the chunk's middle, where some versions used to read) it finds desert and is turned down.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void biomeRadiusReadsTheCornerHeight(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        testPiece(helper);
        Structure checked = decode(helper, generic("\"project_start_to_heightmap\":\"OCEAN_FLOOR_WG\",\"valid_biome_radius_check\":1"));
        Structure unchecked = decode(helper, generic("\"project_start_to_heightmap\":\"OCEAN_FLOOR_WG\""));
        var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        BiomeSource layered = new LayeredBiomes(biomes.getOrThrow(Biomes.PLAINS), biomes.getOrThrow(Biomes.DESERT), 120);
        Predicate<Holder<Biome>> notDesert = biome -> !biome.is(Biomes.DESERT);

        // Chunks of their own, so no other test's terrain is in the height cache at these columns.
        ChunkPos pondAtCorner = new ChunkPos(-300, 200);
        if (checked.findValidGenerationPoint(context(helper, pond(helper, pondAtCorner, 0), layered, pondAtCorner, notDesert)).isEmpty()) {
            wrong.add("turned down with the ground under the start piece below the desert (the chunk's middle is in it)");
        }
        ChunkPos pondAtMiddle = new ChunkPos(-310, 200);
        if (checked.findValidGenerationPoint(context(helper, pond(helper, pondAtMiddle, 7), layered, pondAtMiddle, notDesert)).isPresent()) {
            wrong.add("spawned with the ground under the start piece in the desert (the chunk's middle is below it)");
        }
        ChunkPos control = new ChunkPos(-320, 200);
        if (unchecked.findValidGenerationPoint(context(helper, pond(helper, control, 0), layered, control, notDesert)).isEmpty()) {
            wrong.add("without valid_biome_radius_check, the pond at the corner was still turned down");
        }
        finish(helper, wrong);
    }

    /** The flat test terrain with a 7x7 pond whose middle is {@code offset} blocks into the chunk in x and z. */
    private static ChunkGenerator pond(GameTestHelper helper, ChunkPos chunk, int offset) {
        int x = chunk.getMinBlockX() + offset;
        int z = chunk.getMinBlockZ() + offset;
        return puddles(helper, (px, pz) -> Math.abs(px - x) <= 3 && Math.abs(pz - z) <= 3);
    }

    /**
     * A set turned off in the config tells a structure search there is no start in its chunks before the structure is
     * asked or the chunk loaded (vanilla's StructureCheck, as /locate, maps, dolphins and eyes use it), and isn't
     * generated there; turned back on, both find the chunk again. The answer isn't cached.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void disabledSetSkippedBySearches(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        testPiece(helper);
        ServerLevel level = helper.getLevel();
        String off = "moogs_structures:msl_test_off";
        AdvancedRandomSpread spread = (AdvancedRandomSpread) StructurePlacement.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, level.registryAccess()),
                JsonParser.parseString("{\"type\":\"moogs_structures:advanced_random_spread\",\"salt\":7,\"spacing\":6,\"separation\":2,\"structure_id\":\"" + off + "\"}"))
                .getOrThrow();
        Structure structure = decode(helper, generic(""));
        var state = level.getChunkSource().getGeneratorState();
        // A chunk this set tries, far from anything generated.
        ChunkPos chunk = spread.getPotentialStructureChunk(state.getLevelSeed(), 3000, 3000);
        int[] xz = xz(chunk);
        try {
            setDisabled(off, true);
            expectSearch(level, spread, structure, chunk, state, false, "turned off", wrong);
            setDisabled(off, false);
            expectSearch(level, spread, structure, chunk, state, true, "turned on", wrong);
            setDisabled(off, true);
            expectSearch(level, spread, structure, chunk, state, false, "turned off again", wrong);
        } finally {
            setDisabled(off, false);
        }
        if (wrong.isEmpty() && !spread.applyAdditionalChunkRestrictions(xz[0], xz[1], state.getLevelSeed())) {
            wrong.add("turned back on, the set still refuses its chunk");
        }
        finish(helper, wrong);
    }

    /**
     * A set that generates only when replacing, or only unless replacing, starts nothing while the preset holding its
     * replacement is in the other state: generation skips its chunks, and a search is told there's no start there
     * before the structure is asked or the chunk loaded. A set without generates is on either way. Switching the
     * preset applies at once, both ways.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void setsFollowTheirReplacement(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Optional<ReplaceVanillaManager.PresetInfo> preset = testPreset();
        if (preset.isEmpty()) {
            wrong.add("the test preset did not load");
            finish(helper, wrong);
            return;
        }
        testPiece(helper);
        ServerLevel level = helper.getLevel();
        var state = level.getChunkSource().getGeneratorState();
        String follows = "\"when_replacing\":{\"modid\":\"moogs_structures\",\"vanilla_key\":\"msl_test\",\"spacing\":6,\"separation\":2}";
        AdvancedRandomSpread whileReplacing = spread(level, 21, "\"generates\":\"when_replacing\"," + follows);
        AdvancedRandomSpread unlessReplacing = spread(level, 22, "\"generates\":\"unless_replacing\"," + follows);
        AdvancedRandomSpread always = spread(level, 23, follows);
        Structure structure = decode(helper, generic(""));
        boolean was = ReplaceVanillaManager.isPresetEnabled(preset.get());
        try {
            for (boolean replacing : new boolean[]{false, true, false}) {
                ReplaceVanillaManager.setPresetEnabled(preset.get(), replacing);
                String when = replacing ? "replacing" : "not replacing";
                expectSearch(level, whileReplacing, structure, farChunk(whileReplacing, state), state, replacing, "when_replacing set, " + when, wrong);
                expectSearch(level, unlessReplacing, structure, farChunk(unlessReplacing, state), state, !replacing, "unless_replacing set, " + when, wrong);
                expectSearch(level, always, structure, farChunk(always, state), state, true, "set without generates, " + when, wrong);
            }
        } finally {
            ReplaceVanillaManager.setPresetEnabled(preset.get(), was);
        }
        finish(helper, wrong);
    }

    /**
     * A set kept off by generates pushes no other set away: a set whose exclusion_zone or super_exclusion_zone names
     * msl_test_while_replacing (a chunk every 3 a side while on) keeps its chunk while not replacing, and loses it
     * once the preset is on.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void setOffForItsReplacementPushesNothingAway(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Optional<ReplaceVanillaManager.PresetInfo> preset = testPreset();
        if (preset.isEmpty()) {
            wrong.add("the test preset did not load");
            finish(helper, wrong);
            return;
        }
        ServerLevel level = helper.getLevel();
        var state = level.getChunkSource().getGeneratorState();
        String named = "\"moogs_structures:msl_test_while_replacing\"";
        Map<String, AdvancedRandomSpread> neighbours = new LinkedHashMap<>();
        neighbours.put("exclusion_zone", spread(level, 31, "\"exclusion_zone\":{\"other_set\":" + named + ",\"chunk_count\":4}"));
        neighbours.put("super_exclusion_zone", spread(level, 32, "\"super_exclusion_zone\":{\"other_set\":[" + named + "],\"chunk_count\":4}"));
        boolean was = ReplaceVanillaManager.isPresetEnabled(preset.get());
        try {
            for (boolean replacing : new boolean[]{false, true, false}) {
                ReplaceVanillaManager.setPresetEnabled(preset.get(), replacing);
                String when = replacing ? "replacing" : "not replacing";
                for (Map.Entry<String, AdvancedRandomSpread> neighbour : neighbours.entrySet()) {
                    int[] xz = xz(farChunk(neighbour.getValue(), state));
                    if (neighbour.getValue().isStructureChunk(state, xz[0], xz[1]) == replacing) {
                        wrong.add(when + ": the set with an " + neighbour.getKey() + " naming the when_replacing set "
                                + (replacing ? "kept" : "lost") + " its chunk");
                    }
                }
            }
        } finally {
            ReplaceVanillaManager.setPresetEnabled(preset.get(), was);
        }
        finish(helper, wrong);
    }

    /**
     * super_exclusion_zone avoids one set, a list of sets or a tag of them. The test pack's msl_test_avoid tag holds
     * msl_test_avoided_a and _b, and an optional set no mod adds, which loads as left out. Around chunk 3000, 3000 a
     * set loses exactly the chunks within its chunk_count of a chunk of a set it names, and keeps the rest.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void superExclusionZoneAvoidsSeveralSets(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        var state = level.getChunkSource().getGeneratorState();
        TagKey<StructureSet> avoid = TagKey.create(Registries.STRUCTURE_SET, id("msl_test_avoid"));
        //? if <1.21.2 {
        var sets = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        StructureSet a = sets.get(id("msl_test_avoided_a"));
        StructureSet b = sets.get(id("msl_test_avoided_b"));
        int tagSize = sets.getTag(avoid).map(HolderSet::size).orElse(-1);
        //?} else {
        /*var sets = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
        StructureSet a = sets.getValue(id("msl_test_avoided_a"));
        StructureSet b = sets.getValue(id("msl_test_avoided_b"));
        int tagSize = sets.get(avoid).map(HolderSet::size).orElse(-1);
        *///?}
        if (a == null || b == null) {
            wrong.add("the test pack's avoided sets did not load");
            finish(helper, wrong);
            return;
        }
        if (tagSize != 2) {
            wrong.add("msl_test_avoid holds " + tagSize + " sets, not the 2 the pack adds");
        }
        int k = 2;
        String setA = "\"moogs_structures:msl_test_avoided_a\"";
        String setB = "\"moogs_structures:msl_test_avoided_b\"";
        AdvancedRandomSpread free = spread(level, 41, "\"spread_type\":\"linear\"");
        Map<String, AdvancedRandomSpread> avoiders = new LinkedHashMap<>();
        avoiders.put("one set", spread(level, 41, zone(setA, k)));
        avoiders.put("a list", spread(level, 41, zone("[" + setA + "," + setB + "]", k)));
        avoiders.put("a tag", spread(level, 41, zone("\"#moogs_structures:msl_test_avoid\"", k)));
        int nearOnlyB = 0;
        int kept = 0;
        for (int x = 2950; x <= 3050; x++) {
            for (int z = 2950; z <= 3050; z++) {
                if (!free.isStructureChunk(state, x, z)) {
                    continue;
                }
                boolean nearA = hasChunkWithin(a, state, x, z, k);
                boolean nearB = hasChunkWithin(b, state, x, z, k);
                if (nearB && !nearA) nearOnlyB++;
                if (!nearA && !nearB) kept++;
                for (Map.Entry<String, AdvancedRandomSpread> avoider : avoiders.entrySet()) {
                    boolean want = avoider.getKey().equals("one set") ? !nearA : !nearA && !nearB;
                    if (avoider.getValue().isStructureChunk(state, x, z) != want) {
                        wrong.add("avoiding " + avoider.getKey() + ", chunk " + x + ", " + z + (want ? " was lost" : " was kept")
                                + " (near a: " + nearA + ", near b: " + nearB + ")");
                    }
                }
            }
        }
        if (nearOnlyB == 0 || kept == 0) {
            wrong.add("the area has " + nearOnlyB + " chunks near msl_test_avoided_b alone and " + kept + " near neither, so it tells nothing");
        }
        finish(helper, wrong);
    }

    /**
     * A set every structure of which a preset that is on replaces starts nothing, as one mod's preset can replace
     * another mod's structure: it reads as off and pushes no other set away. A set that also holds a structure the
     * preset leaves alone stays on. msl_test_replacing_preset replaces msl_test_replaced.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void replacedSetPushesNothingAway(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Optional<ReplaceVanillaManager.PresetInfo> preset = ReplaceVanillaManager.getPresets().stream()
                .filter(p -> p.modid().equals("moogs_structures") && p.presetId().equals("msl_test_replacing_preset"))
                .findFirst();
        ServerLevel level = helper.getLevel();
        var state = level.getChunkSource().getGeneratorState();
        //? if <1.21.2 {
        var sets = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        StructureSet replaced = sets.get(id("msl_test_replaced"));
        StructureSet partly = sets.get(id("msl_test_partly_replaced"));
        //?} else {
        /*var sets = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
        StructureSet replaced = sets.getValue(id("msl_test_replaced"));
        StructureSet partly = sets.getValue(id("msl_test_partly_replaced"));
        *///?}
        if (preset.isEmpty() || replaced == null || partly == null
                || !(replaced.placement() instanceof AdvancedRandomSpread replacedSpread)
                || !(partly.placement() instanceof AdvancedRandomSpread partlySpread)) {
            wrong.add("the replacing preset or its test sets did not load");
            finish(helper, wrong);
            return;
        }
        AdvancedRandomSpread free = spread(level, 71, "\"spread_type\":\"linear\"");
        AdvancedRandomSpread neighbour = spread(level, 71, zone("[\"moogs_structures:msl_test_replaced\"]", 2));
        boolean was = ReplaceVanillaManager.isPresetEnabled(preset.get());
        try {
            // A chunk of the neighbour's with a chunk of msl_test_replaced within 2 of it, while nothing replaces it.
            ReplaceVanillaManager.setPresetEnabled(preset.get(), false);
            int[] near = null;
            for (int x = 2950; x <= 3050 && near == null; x++) {
                for (int z = 2950; z <= 3050 && near == null; z++) {
                    if (free.isStructureChunk(state, x, z) && hasChunkWithin(replaced, state, x, z, 2)) {
                        near = new int[]{x, z};
                    }
                }
            }
            if (near == null) {
                wrong.add("no chunk of the neighbour's lies near msl_test_replaced");
            } else {
                for (boolean replacing : new boolean[]{false, true, false}) {
                    ReplaceVanillaManager.setPresetEnabled(preset.get(), replacing);
                    String when = replacing ? "replaced" : "not replaced";
                    if (replacedSpread.isDisabled() != replacing) {
                        wrong.add(when + ": msl_test_replaced reads as " + (replacing ? "on" : "off"));
                    }
                    if (partlySpread.isDisabled()) {
                        wrong.add(when + ": the set also holding a structure nothing replaces reads as off");
                    }
                    if (neighbour.isStructureChunk(state, near[0], near[1]) != replacing) {
                        wrong.add(when + ": the set avoiding msl_test_replaced " + (replacing ? "lost" : "kept")
                                + " its chunk " + near[0] + ", " + near[1]);
                    }
                }
            }
        } finally {
            ReplaceVanillaManager.setPresetEnabled(preset.get(), was);
        }
        finish(helper, wrong);
    }

    /**
     * A search for a structure whose only set is turned off ends at once with nothing, looking at no chunk: from land
     * nobody has been to, at /locate's radius, it takes under a second and leaves no region file behind (the game
     * makes an empty one for every region whose saved chunks it reads). The test manifest turns msl_test_off_search off.
     * The flat test world searches only the sets its preset lists, so the set is added to the world's for the search.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void turnedOffSearchLooksAtNoChunk(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        Holder<Structure> structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, id("msl_test_off_search")));
        StructurePlacement placement = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE_SET, id("msl_test_off_search"))).value().placement();
        if (!(placement instanceof AdvancedRandomSpread spread) || !spread.isDisabled()) {
            wrong.add("the test set isn't an MSL set turned off: " + placement);
            finish(helper, wrong);
            return;
        }
        var state = level.getChunkSource().getGeneratorState();
        Map<Structure, List<StructurePlacement>> placements = placementsForStructure(state);
        // Somewhere new each run, millions of blocks out, where no chunk has been saved.
        int far = -1_000_000 * (2 + (int) (System.nanoTime() % 20 + 20) % 20);
        BlockPos from = new BlockPos(far, 64, -far);
        java.nio.file.Path world = level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
        long regionsBefore = regionFiles(world);
        long start = System.nanoTime();
        Pair<BlockPos, Holder<Structure>> found;
        placements.put(structure.value(), List.of(placement));
        try {
            found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure), from, 100, false);
        } finally {
            placements.remove(structure.value());
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        long made = regionFiles(world) - regionsBefore;
        MoogsStructuresCommon.LOGGER.info("MSL game test: the turned-off search took {} ms and made {} region files", millis, made);
        if (found != null) {
            wrong.add("found one at " + found.getFirst());
        }
        if (millis >= 1000) {
            wrong.add("the search took " + millis + " ms");
        }
        if (made != 0) {
            wrong.add("the search made " + made + " region files");
        }
        finish(helper, wrong);
    }

    /** The world's structures and the sets that place them, filled once the world's sets are worked out. */
    @SuppressWarnings("unchecked")
    private static Map<Structure, List<StructurePlacement>> placementsForStructure(net.minecraft.world.level.chunk.ChunkGeneratorStructureState state) {
        state.ensureStructuresGenerated();
        try {
            java.lang.reflect.Field field = state.getClass().getDeclaredField("placementsForStructure");
            field.setAccessible(true);
            return (Map<Structure, List<StructurePlacement>>) field.get(state);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("can't reach the world's structure placements", e);
        }
    }

    private static long regionFiles(java.nio.file.Path world) {
        try (Stream<java.nio.file.Path> files = java.nio.file.Files.walk(world)) {
            return files.filter(f -> f.toString().endsWith(".mca")).count();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /**
     * A structure a mod lists under "disables" never starts, and no config turns it back on: generation cancels it,
     * the set holding only it reads as off, searches skip it and no other set's zone is pushed by it. Structures the
     * list doesn't name are left alone. The test manifest lists msl_test_disabled.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void disabledStructureIsTurnedOff(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        var state = level.getChunkSource().getGeneratorState();
        //? if <1.21.2 {
        StructureSet set = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(id("msl_test_disabled"));
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id("msl_test_disabled"));
        //?} else {
        /*StructureSet set = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET).getValue(id("msl_test_disabled"));
        Structure structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(id("msl_test_disabled"));
        *///?}
        if (set == null || structure == null || !(set.placement() instanceof AdvancedRandomSpread spread)) {
            wrong.add("msl_test_disabled or its set did not load");
            finish(helper, wrong);
            return;
        }
        var by = ReplaceVanillaManager.disabledBy(id("msl_test_disabled"));
        if (by.isEmpty() || by.get().modName().isBlank()) {
            wrong.add("msl_test_disabled is not listed as turned off by a mod with a name");
        }
        if (!ReplaceVanillaManager.shouldCancelVanilla(id("msl_test_disabled"))) {
            wrong.add("generation would still start msl_test_disabled");
        }
        // The same placement with nothing turned off, for where the set would have started.
        AdvancedRandomSpread twin = spread(level, 91, "\"spread_type\":\"linear\"");
        expectSearch(level, spread, structure, farChunk(twin, state), state, false, "turned off", wrong);

        AdvancedRandomSpread free = spread(level, 71, "\"spread_type\":\"linear\"");
        AdvancedRandomSpread neighbour = spread(level, 71, zone("[\"moogs_structures:msl_test_disabled\"]", 2));
        int[] near = null;
        for (int x = 2950; x <= 3050 && near == null; x++) {
            for (int z = 2950; z <= 3050 && near == null; z++) {
                if (free.isStructureChunk(state, x, z) && twinWithin(twin, state, x, z, 2)) {
                    near = new int[]{x, z};
                }
            }
        }
        if (near == null) {
            wrong.add("no chunk of the neighbour's lies near where msl_test_disabled would start");
        } else if (!neighbour.isStructureChunk(state, near[0], near[1])) {
            wrong.add("the set avoiding msl_test_disabled lost its chunk " + near[0] + ", " + near[1]);
        }

        // A preset's stand-in that a mod turns off is no stand-in: the structure it would replace generates as before,
        // and nothing leads to the stand-in. msl_test_replacing_preset replaces msl_test_kept with msl_test_disabled,
        // and msl_test_replaced with nothing named.
        Optional<ReplaceVanillaManager.PresetInfo> replacing = ReplaceVanillaManager.getPresets().stream()
                .filter(p -> p.modid().equals("moogs_structures") && p.presetId().equals("msl_test_replacing_preset"))
                .findFirst();
        if (replacing.isEmpty()) {
            wrong.add("msl_test_replacing_preset did not load");
        } else {
            boolean was = ReplaceVanillaManager.isPresetEnabled(replacing.get());
            try {
                ReplaceVanillaManager.setPresetEnabled(replacing.get(), true);
                if (ReplaceVanillaManager.shouldCancelVanilla(id("msl_test_kept"))
                        || !ReplaceVanillaManager.getActiveReplacements(id("msl_test_kept")).isEmpty()) {
                    wrong.add("msl_test_kept is still replaced by msl_test_disabled, which never starts, so neither generates");
                }
                if (!com.finndog.moogs_structures.replacement.ReplacementAliases.forVanilla(id("msl_test_kept")).isEmpty()) {
                    wrong.add("searches, tags and spawns for msl_test_kept lead to msl_test_disabled, which never starts");
                }
                if (!ReplaceVanillaManager.shouldCancelVanilla(id("msl_test_replaced"))) {
                    wrong.add("the same preset no longer replaces msl_test_replaced");
                }
            } finally {
                ReplaceVanillaManager.setPresetEnabled(replacing.get(), was);
            }
            // It still replaces msl_test_replaced, so the config screen keeps its switch.
            if (ReplaceVanillaManager.presetTurnedOffBy(replacing.get()).isPresent()) {
                wrong.add("msl_test_replacing_preset shows as turned off though one of its replacements still works");
            }
        }

        // A preset whose every stand-in is turned off can do nothing, so the config screen names the mod instead of a
        // switch. A preset with no stand-in at all only cancels, which still works.
        Optional<ReplaceVanillaManager.PresetInfo> dead = ReplaceVanillaManager.getPresets().stream()
                .filter(p -> p.modid().equals("moogs_structures") && p.presetId().equals("msl_test_dead_preset"))
                .findFirst();
        if (dead.isEmpty()) {
            wrong.add("msl_test_dead_preset did not load");
        } else if (!ReplaceVanillaManager.presetTurnedOffBy(dead.get()).map(d -> d.modid().equals("moogs_structures")).orElse(false)) {
            wrong.add("msl_test_dead_preset does not show as turned off by MSL's test manifest, though its only stand-in is off");
        }
        if (testPreset().flatMap(ReplaceVanillaManager::presetTurnedOffBy).isPresent()) {
            wrong.add("msl_test_preset shows as turned off though it names no stand-in");
        }

        for (ResourceLocation other : List.of(id("msl_test_gated"), id("msl_test_avoided_a"), id("msl_test_partly_replaced"))) {
            if (ReplaceVanillaManager.disabledBy(other).isPresent()) {
                wrong.add(other + " is turned off though no list names it");
            }
        }
        finish(helper, wrong);
    }

    /**
     * A preset choice for a mod that isn't installed this launch stays in the config file, so it still holds when the mod
     * comes back. The config is loaded once from a scratch folder and then reloaded from the real one.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void presetsOfAbsentModsAreKept(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        try {
            java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("msl-config-test");
            java.nio.file.Path file = dir.resolve("moogs_structures.json");
            java.nio.file.Files.writeString(file, "{\"presets\":{\"msl_test_absent_mod\":{\"replace_it\":false},"
                    + "\"moogs_structures\":{\"msl_test_preset\":true}}}");
            MslConfig.get().loadAndSync(dir, Map.of("moogs_structures", Map.of("msl_test_preset", false)));
            if (MslConfig.get().presetEnabled("msl_test_absent_mod", "replace_it", true)) {
                wrong.add("the absent mod's preset choice was forgotten on load");
            }
            if (!MslConfig.get().presetEnabled("moogs_structures", "msl_test_preset", false)) {
                wrong.add("an installed mod's stored choice was not read");
            }
            String written = java.nio.file.Files.readString(file);
            if (!written.contains("msl_test_absent_mod")) {
                wrong.add("the absent mod's preset choice was dropped from the file");
            }
        } catch (java.io.IOException e) {
            wrong.add("couldn't use a scratch config folder: " + e);
        } finally {
            ReplaceVanillaManager.reloadConfig();
        }
        finish(helper, wrong);
    }

    /**
     * "disables" reaches only structures of MSL and the mods that depend on it. The test manifest also lists
     * minecraft:igloo, which keeps generating; msl_test_disabled, MSL's own, stays off.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void disablesReachOnlyMslStructures(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ResourceLocation igloo = ResourceLocation.fromNamespaceAndPath("minecraft", "igloo");
        if (ReplaceVanillaManager.disabledBy(igloo).isPresent() || ReplaceVanillaManager.shouldCancelVanilla(igloo)) {
            wrong.add("a mod's list turns off the vanilla igloo");
        }
        if (ReplaceVanillaManager.disabledStructures().contains(igloo)) {
            wrong.add("the vanilla igloo is still in the list searches, tags and the config screen read");
        }
        if (!ReplaceVanillaManager.shouldCancelVanilla(id("msl_test_disabled"))) {
            wrong.add("msl_test_disabled, an MSL structure, is no longer turned off");
        }
        finish(helper, wrong);
    }

    /**
     * An id under "disables" from a namespace no installed mod has (another mod that isn't installed) is dropped and
     * does nothing: the world loads, and the sets that do exist are unchanged.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void disabledIdMatchingNothingIsHarmless(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        ResourceLocation missing = ResourceLocation.fromNamespaceAndPath("msl_test_missing", "fortress");
        //? if <1.21.2 {
        boolean exists = level.registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(missing)
                || level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).containsKey(missing);
        StructureSet partly = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(id("msl_test_partly_replaced"));
        //?} else {
        /*boolean exists = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).containsKey(missing)
                || level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET).containsKey(missing);
        StructureSet partly = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET).getValue(id("msl_test_partly_replaced"));
        *///?}
        if (exists) {
            wrong.add(missing + " exists, so this test proves nothing");
        }
        if (ReplaceVanillaManager.disabledBy(missing).isPresent()) {
            wrong.add(missing + " was kept though no installed mod that depends on MSL owns it");
        }
        if (partly == null || !(partly.placement() instanceof AdvancedRandomSpread partlySpread) || partlySpread.isDisabled()) {
            wrong.add("a set holding nothing that is listed reads as off");
        }
        finish(helper, wrong);
    }

    /** /locate of a structure a mod turns off answers at once, naming the mod, instead of searching. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void locateNamesTheModThatTurnedItOff(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        List<String> said = new ArrayList<>();
        net.minecraft.commands.CommandSource collect = new net.minecraft.commands.CommandSource() {
            @Override
            public void sendSystemMessage(net.minecraft.network.chat.Component message) {
                said.add(message.getString());
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        };
        level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withSource(collect),
                "locate structure moogs_structures:msl_test_disabled");
        String name = ReplaceVanillaManager.disabledBy(id("msl_test_disabled")).map(ReplaceVanillaManager.Disable::modName).orElse("?");
        if (said.stream().noneMatch(line -> line.contains("is turned off by " + name))) {
            wrong.add("/locate said " + said + ", not that " + name + " turns it off");
        }
        finish(helper, wrong);
    }

    private static boolean twinWithin(AdvancedRandomSpread twin, net.minecraft.world.level.chunk.ChunkGeneratorStructureState state, int x, int z, int range) {
        for (int i = x - range; i <= x + range; i++) {
            for (int j = z - range; j <= z + range; j++) {
                if (twin.isStructureChunk(state, i, j)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String zone(String otherSet, int chunkCount) {
        return "\"super_exclusion_zone\":{\"other_set\":" + otherSet + ",\"chunk_count\":" + chunkCount + "}";
    }

    private static boolean hasChunkWithin(StructureSet set, net.minecraft.world.level.chunk.ChunkGeneratorStructureState state, int x, int z, int range) {
        for (int i = x - range; i <= x + range; i++) {
            for (int j = z - range; j <= z + range; j++) {
                if (set.placement().isStructureChunk(state, i, j)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Optional<ReplaceVanillaManager.PresetInfo> testPreset() {
        return ReplaceVanillaManager.getPresets().stream()
                .filter(p -> p.modid().equals("moogs_structures") && p.presetId().equals("msl_test_preset"))
                .findFirst();
    }

    /** An advanced_random_spread with spacing 6 and separation 2, this salt and these fields. */
    private static AdvancedRandomSpread spread(ServerLevel level, int salt, String fields) {
        return (AdvancedRandomSpread) StructurePlacement.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, level.registryAccess()),
                JsonParser.parseString("{\"type\":\"moogs_structures:advanced_random_spread\",\"salt\":" + salt
                        + ",\"spacing\":6,\"separation\":2," + fields + "}"))
                .getOrThrow();
    }

    /** The chunk this set tries nearest chunk 3000, 3000, far from anything generated. */
    private static ChunkPos farChunk(AdvancedRandomSpread spread, net.minecraft.world.level.chunk.ChunkGeneratorStructureState state) {
        return spread.getPotentialStructureChunk(state.getLevelSeed(), 3000, 3000);
    }

    private static void expectSearch(ServerLevel level, AdvancedRandomSpread spread, Structure structure, ChunkPos chunk,
                                     net.minecraft.world.level.chunk.ChunkGeneratorStructureState state, boolean on, String when, List<String> wrong) {
        int[] xz = xz(chunk);
        if (spread.isDisabled() == on) {
            wrong.add(when + ": the set reads as " + (on ? "off" : "on"));
        }
        if (spread.isStructureChunk(state, xz[0], xz[1]) != on) {
            wrong.add(when + ": generation " + (on ? "skips" : "still tries") + " the set's chunk");
        }
        StructureCheckResult result = level.structureManager().checkStructurePresence(chunk, structure, spread, false);
        StructureCheckResult want = on ? StructureCheckResult.CHUNK_LOAD_NEEDED : StructureCheckResult.START_NOT_PRESENT;
        if (result != want) {
            wrong.add(when + ": a search got " + result + ", not " + want);
        }
    }

    private static void setDisabled(String id, boolean disabled) {
        MslConfig.get().setStructureDisabledAndSave(id, disabled);
        // As /reload does: the worldgen side reads the config's snapshot, rebuilt on load.
        ReplaceVanillaManager.reloadConfig();
    }

    /** A generic jigsaw structure whose start pool is msl_test_piece alone, in every overworld biome, with these fields. */
    private static String generic(String fields) {
        return structureJson("moogs_structures:moogs_structures_generic_jigsaw_structure", "", fields);
    }

    private static String nether(String fields) {
        return structureJson("moogs_structures:moogs_structures_generic_nether_jigsaw_structure", "\"land_search_direction\":\"HIGHEST_LAND\",", fields);
    }

    /** A Nether structure whose start pool is msl_test_piece alone, with these placement fields (land search and start height included). */
    private static String netherTestPiece(String placement) {
        return "{\"type\":\"moogs_structures:moogs_structures_generic_nether_jigsaw_structure\",\"start_pool\":{\"fallback\":\"minecraft:empty\",\"elements\":[{\"weight\":1,\"element\":"
                + "{\"element_type\":\"minecraft:single_pool_element\",\"location\":\"moogs_structures:msl_test_piece\",\"processors\":\"minecraft:empty\",\"projection\":\"rigid\"}}]},"
                + "\"size\":1,\"biomes\":\"#minecraft:is_nether\",\"step\":\"surface_structures\",\"spawn_overrides\":{}," + placement + "}";
    }

    private static String structureJson(String type, String extra, String fields) {
        return structureJson(type, extra, "{\"element_type\":\"minecraft:single_pool_element\",\"location\":\"moogs_structures:msl_test_piece\","
                + "\"processors\":\"minecraft:empty\",\"projection\":\"rigid\"}", fields);
    }

    /** A generic jigsaw structure whose start pool is this element alone, in every overworld biome, with these fields. */
    private static String genericStartingWith(String element, String fields) {
        return structureJson("moogs_structures:moogs_structures_generic_jigsaw_structure", "", element, fields);
    }

    private static String structureJson(String type, String extra, String element, String fields) {
        return "{\"type\":\"" + type + "\",\"start_pool\":{\"fallback\":\"minecraft:empty\",\"elements\":[{\"weight\":1,\"element\":"
                + element + "}]},"
                + "\"size\":1,\"start_height\":{\"absolute\":64},\"biomes\":\"#minecraft:is_overworld\",\"step\":\"surface_structures\",\"spawn_overrides\":{},"
                + extra + "\"use_bounding_box_hack\":false" + (fields.isEmpty() ? "" : "," + fields) + "}";
    }

    private static Structure decode(GameTestHelper helper, String json) {
        return Structure.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess()), JsonParser.parseString(json)).getOrThrow();
    }

    /** msl_test_piece: a 5x1x5 slab of stone, the start piece the liquid tests lay out. */
    private static void testPiece(GameTestHelper helper) {
        fill(helper, new BlockPos(1, 10, 1), new BlockPos(5, 10, 5), Blocks.STONE);
        //? if <26.4 {
        fillFromWorld(templates(helper).getOrCreate(id("msl_test_piece")), helper, new BlockPos(1, 10, 1), new Vec3i(5, 1, 5));
        //?} else {
        /*templates(helper).store(id("msl_test_piece"), capture(helper, new BlockPos(1, 10, 1), new Vec3i(5, 1, 5)));
        *///?}
        fill(helper, new BlockPos(1, 10, 1), new BlockPos(5, 10, 5), Blocks.AIR);
    }

    private static StructureTemplateManager templates(GameTestHelper helper) {
        //? if <26.3 {
        return helper.getLevel().getServer().getStructureManager();
        //?} else {
        /*return helper.getLevel().getServer().getStructureTemplateManager();
        *///?}
    }

    /** The test world's flat generator, its terrain stone to y 63 except where {@code wet} puts water over y 50. */
    private static ChunkGenerator puddles(GameTestHelper helper, BiPredicate<Integer, Integer> wet) {
        if (!(helper.getLevel().getChunkSource().getGenerator() instanceof FlatLevelSource flat)) {
            throw new IllegalStateException("the game test world isn't flat");
        }
        return new PuddleGenerator(flat.settings(), wet);
    }

    /**
     * The test world's flat generator made 128 tall like the Nether, lava sea at 32, the same column everywhere: rock
     * to y 60, air to 70, a ledge of rock to 85, then air, and from y 118 the roof's rock (air when not {@code roofed}).
     */
    private static ChunkGenerator netherTerrain(GameTestHelper helper, boolean roofed) {
        return netherTerrain(helper, (x, y, z) -> y <= 60 || (y >= 71 && y <= 85) || (roofed && y >= 118));
    }

    /** The same, with rock wherever {@code rock} says. */
    private static ChunkGenerator netherTerrain(GameTestHelper helper, Rock rock) {
        return netherTerrain(helper, rock, (x, y, z) -> false);
    }

    /** The same, with lava wherever {@code lava} says and there's no rock. */
    private static ChunkGenerator netherTerrain(GameTestHelper helper, Rock rock, Rock lava) {
        if (!(helper.getLevel().getChunkSource().getGenerator() instanceof FlatLevelSource flat)) {
            throw new IllegalStateException("the game test world isn't flat");
        }
        return new NetherTerrainGenerator(flat.settings(), rock, lava);
    }

    /** Whether the test terrain has rock at a spot. */
    private interface Rock {
        boolean at(int x, int y, int z);
    }

    /** Terrain y 0 to 127 like the Nether, lava sea at 32, netherrack where {@code rock} says, lava where {@code lava} says and air elsewhere. */
    private static final class NetherTerrainGenerator extends FlatLevelSource {
        private final Rock rock;
        private final Rock lava;

        private NetherTerrainGenerator(FlatLevelGeneratorSettings settings, Rock rock, Rock lava) {
            super(settings);
            this.rock = rock;
            this.lava = lava;
        }

        @Override
        public int getMinY() {
            return 0;
        }

        @Override
        public int getGenDepth() {
            return 128;
        }

        @Override
        public int getSeaLevel() {
            return 32;
        }

        @Override
        public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
            //? if <26.4 {
            BlockState[] states = new BlockState[128];
            for (int y = 0; y < 128; y++) {
                states[y] = this.rock.at(x, y, z) ? Blocks.NETHERRACK.defaultBlockState()
                        : this.lava.at(x, y, z) ? Blocks.LAVA.defaultBlockState() : Blocks.AIR.defaultBlockState();
            }
            return new NoiseColumn(0, states);
            //?} else {
            /*NoiseColumn column = new NoiseColumn(0, 128);
            for (int y = 0; y < 128; y++) {
                if (this.rock.at(x, y, z)) column.setSolid(y);
                else if (this.lava.at(x, y, z)) column.setFluid(y, Blocks.LAVA.defaultBlockState());
            }
            return column;
            *///?}
        }
    }

    /** What structures are told about a chunk while they choose a spot, here over the given terrain, in any biome. */
    private static Structure.GenerationContext context(GameTestHelper helper, ChunkGenerator generator, ChunkPos chunk) {
        return context(helper, generator, generator.getBiomeSource(), chunk, biome -> true);
    }

    /** The same, with these biomes and only the biomes {@code valid} lets through. */
    private static Structure.GenerationContext context(GameTestHelper helper, ChunkGenerator generator, BiomeSource biomes, ChunkPos chunk,
                                                       Predicate<Holder<Biome>> valid) {
        ServerLevel level = helper.getLevel();
        RandomState random = level.getChunkSource().randomState();
        //? if <26.3 {
        return new Structure.GenerationContext(level.registryAccess(), generator, biomes, random, templates(helper),
                level.getSeed(), chunk, level, valid);
        //?} else {
        /*// As the game's own StructureCheck makes its climate sampler.
        var climate = random.createClimateSampler(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.builder().enableCaches().build());
        return new Structure.GenerationContext(level.registryAccess(), generator, biomes, climate, random, templates(helper),
                level.getSeed(), chunk, level, valid);
        *///?}
    }

    /** A chunk's x and z: fields before 26.1.2, record components from it. */
    private static int[] xz(ChunkPos chunk) {
        //? if <26.1.2 {
        return new int[]{chunk.x, chunk.z};
        //?} else {
        /*return new int[]{chunk.x(), chunk.z()};
        *///?}
    }

    /** Flat-world terrain the liquid checks can read: stone to y 63, or water from y 51 up where {@code wet} says. */
    private static final class PuddleGenerator extends FlatLevelSource {
        private static final int TOP = 63;
        private static final int FLOOR = 50;
        private final BiPredicate<Integer, Integer> wet;

        private PuddleGenerator(FlatLevelGeneratorSettings settings, BiPredicate<Integer, Integer> wet) {
            super(settings);
            this.wet = wet;
        }

        //? if <26.4 {
        @Override
        public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
            // Water fills the surface heightmaps, not the ocean floor ones.
            boolean water = this.wet.test(x, z) && !type.isOpaque().test(Blocks.WATER.defaultBlockState());
            return (water ? FLOOR : TOP) + 1;
        }
        //?}

        @Override
        public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
            //? if <1.21.2 {
            int minY = level.getMinBuildHeight();
            //?} else {
            /*int minY = level.getMinY();
            *///?}
            boolean water = this.wet.test(x, z);
            //? if <26.4 {
            BlockState[] states = new BlockState[TOP - minY + 1];
            for (int y = minY; y <= TOP; y++) {
                states[y - minY] = water && y > FLOOR ? Blocks.WATER.defaultBlockState() : Blocks.STONE.defaultBlockState();
            }
            return new NoiseColumn(minY, states);
            //?} else {
            /*NoiseColumn column = new NoiseColumn(minY, TOP - minY + 1);
            for (int y = minY; y <= TOP; y++) {
                if (water && y > FLOOR) column.setFluid(y, Blocks.WATER.defaultBlockState());
                else column.setSolid(y);
            }
            return column;
            *///?}
        }
    }

    /** One biome below a height and another from it up, the same in every column. */
    private static final class LayeredBiomes extends BiomeSource {
        private final Holder<Biome> below;
        private final Holder<Biome> above;
        private final int fromQuart;

        private LayeredBiomes(Holder<Biome> below, Holder<Biome> above, int fromY) {
            this.below = below;
            this.above = above;
            this.fromQuart = QuartPos.fromBlock(fromY);
        }

        @Override
        protected MapCodec<? extends BiomeSource> codec() {
            throw new UnsupportedOperationException("only built in game tests");
        }

        @Override
        protected Stream<Holder<Biome>> collectPossibleBiomes() {
            return Stream.of(this.below, this.above);
        }

        //? if <26.3 {
        @Override
        public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
            return y >= this.fromQuart ? this.above : this.below;
        }
        //?} else if <26.4 {
        /*@Override
        public BiomeResolver createResolver(Climate.Sampler sampler) {
            return (x, y, z) -> y >= this.fromQuart ? this.above : this.below;
        }
        *///?} else {
        /*@Override
        public net.minecraft.world.level.biome.NoiseBiomeResolver createResolver(Climate.Sampler sampler) {
            return (x, y, z) -> y >= this.fromQuart ? this.above : this.below;
        }
        *///?}
    }

    /** The test world's flat generator with its ground, as heightmaps see it, at the height {@code ground} gives each column. */
    private static ChunkGenerator sloped(GameTestHelper helper, IntBinaryOperator ground) {
        if (!(helper.getLevel().getChunkSource().getGenerator() instanceof FlatLevelSource flat)) {
            throw new IllegalStateException("the game test world isn't flat");
        }
        return new SlopedGenerator(flat.settings(), ground);
    }

    /** Flat-world terrain whose surface height changes from column to column. */
    private static final class SlopedGenerator extends FlatLevelSource {
        private final IntBinaryOperator ground;

        private SlopedGenerator(FlatLevelGeneratorSettings settings, IntBinaryOperator ground) {
            super(settings);
            this.ground = ground;
        }

        //? if <26.4 {
        @Override
        public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
            return this.ground.applyAsInt(x, z);
        }
        //?} else {
        /*@Override
        public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
            int minY = level.getMinY();
            int ground = this.ground.applyAsInt(x, z);
            NoiseColumn column = new NoiseColumn(minY, Math.max(ground - minY, 1));
            for (int y = minY; y < ground; y++) column.setSolid(y);
            return column;
        }
        *///?}
    }

    // ------------------------------------------------------------------ spawners

    /** Mob NBT written once for an old version, with nbt_version, comes out whole on this one. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void spawnerMobsKeepTheirNbt(GameTestHelper helper) {
        finish(helper, SpawnerMobNbtCheck.run(helper));
    }

    //? if <1.21.6 {
    /** A structure that fails while placing leaves no placing note behind for the next template on the thread. */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void placingNoteClearedOnFailure(GameTestHelper helper) {
        finish(helper, PlacingNoteCheck.run(helper));
    }
    //?}

    /**
     * follow_floor leaves a piece out whole when most of it would have no floor within reach of the ground as the world
     * generates it: a 5x5 sheet of planks ten rows over the world's ground (reach 6) is left out, even though a strip of
     * stone built in the arena under two of its rows would hold them, while the same sheet three rows over the world's
     * ground is kept, every column on its floor.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void mostlyFloorlessPieceLeftOut(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        // The top rock of the world's own generated ground under the arena, which the floor judge reads.
        NoiseColumn column = level.getChunkSource().getGenerator().getBaseColumn(origin.getX(), origin.getZ(), level, level.getChunkSource().randomState());
        int top = Integer.MIN_VALUE;
        for (int y = origin.getY() + 15; y >= origin.getY() - 64 && top == Integer.MIN_VALUE; y--) {
            if (GeneralUtils.isRock(GeneralUtils.blockIn(column, y))) {
                top = y;
            }
        }
        // The kept sheet's floor: the arena row just over the world's ground, or the arena's bottom row where the arena
        // stands higher. Its sheet two rows up has the world's ground in reach; the left-out sheet, nine rows up, doesn't.
        int floor = Math.max(0, top + 1 - origin.getY());
        if (top == Integer.MIN_VALUE || origin.getY() + floor + 2 - top > 6 || floor + 9 > 15) {
            wrong.add("the arena isn't just over the world's ground (its top rock at " + top + ", the arena from " + origin.getY() + ")");
            finish(helper, wrong);
            return;
        }
        ServerLevelAccessor generating = generating(helper, wrong);
        if (generating == null) {
            finish(helper, wrong);
            return;
        }
        fill(helper, new BlockPos(1, 15, 1), new BlockPos(5, 15, 5), Blocks.OAK_PLANKS);
        StructureTemplate sheet = capture(helper, new BlockPos(1, 15, 1), new Vec3i(5, 1, 5));
        fill(helper, new BlockPos(1, 15, 1), new BlockPos(5, 15, 5), Blocks.AIR);
        StructureProcessor follow = processor(helper, "{\"processor_type\":\"moogs_structures:follow_floor_processor\",\"search_range\":6}");

        // Kept: a stone floor, the sheet two rows over it; each column's bottom lands in the stone.
        fill(helper, new BlockPos(0, floor, 0), new BlockPos(6, floor, 6), Blocks.STONE);
        placeAsGenerated(helper, generating, sheet, new BlockPos(1, floor + 2, 1), follow);
        int kept = count(helper, new BlockPos(1, floor, 1), new BlockPos(5, floor, 5), Blocks.OAK_PLANKS);
        if (kept != 25) {
            wrong.add(kept + " columns of the sheet over the ground landed on it, not 25");
        }

        // Left out: out of the world's ground's reach, though two of its rows are over stone in reach.
        fill(helper, new BlockPos(12, floor + 7, 12), new BlockPos(13, floor + 7, 16), Blocks.STONE);
        placeAsGenerated(helper, generating, sheet, new BlockPos(12, floor + 9, 12), follow);
        int leftOut = count(helper, new BlockPos(12, 0, 12), new BlockPos(16, 15, 16), Blocks.OAK_PLANKS);
        if (leftOut != 0) {
            wrong.add(leftOut + " planks of the sheet with no ground in reach were placed, not none");
        }
        finish(helper, wrong);
    }

    /**
     * The level as world generation hands it to a piece. Below 26.3 the floor judge reads the carving of a chunk only
     * while the chunk is still generating, so every chunk asked for by position is one far off that is still
     * generating (nothing is carved in it); everything else is the level's own.
     */
    private static ServerLevelAccessor generating(GameTestHelper helper, List<String> wrong) {
        ServerLevel level = helper.getLevel();
        //? if <26.3 {
        int far = 20000 + (int) (System.nanoTime() & 1023);
        ChunkAccess chunk = level.getChunkSource().getChunk(far, far, ChunkStatus.STRUCTURE_STARTS, true);
        if (!(chunk instanceof ProtoChunk) || chunk instanceof ImposterProtoChunk) {
            wrong.add("couldn't get a chunk that is still generating: " + chunk);
            return null;
        }
        return (ServerLevelAccessor) java.lang.reflect.Proxy.newProxyInstance(MslGameTests.class.getClassLoader(),
                new Class<?>[]{ServerLevelAccessor.class}, (proxy, method, args) -> {
                    if (method.getName().equals("getChunk") && args != null && args.length == 2 && args[0] instanceof Integer) {
                        return chunk;
                    }
                    try {
                        return method.invoke(level, args);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
        //?} else {
        /*return level;
        *///?}
    }

    /** Places a 5x5 template with this processor as a chunk holding all of it places it during world generation. */
    private static void placeAsGenerated(GameTestHelper helper, ServerLevelAccessor level, StructureTemplate template, BlockPos at, StructureProcessor processor) {
        BlockPos where = helper.absolutePos(at);
        BlockPos far = helper.absolutePos(at.offset(4, 0, 4));
        BoundingBox chunkBox = BoundingBox.fromCorners(where.below(32), far.above(32));
        template.placeInWorld(level, where, where, new StructurePlaceSettings().addProcessor(processor).setBoundingBox(chunkBox),
                RandomSource.create(1), Block.UPDATE_CLIENTS);
    }

    /**
     * An adaptation_area narrows a piece's ground shaping to its own columns. A 21x2x21 piece whose area is its middle
     * three columns a side, in a structure that buries under its pieces with a kernel of 12, adds ground under its middle
     * and none under its corner, nine columns from the area. The same piece without the area adds ground under both.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void adaptationAreaShapesOnlyItsColumns(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String path = "gametest/adaptation_area/slab";
        buildPiece(helper, path, new Vec3i(21, 2, 21));
        String adaptation = "\"enhanced_terrain_adaptation\":{\"kernel_size\":12,\"kernel_distance\":6,\"top\":\"carve\",\"bottom\":\"bury\"}";
        String location = "\"location\":\"moogs_structures:" + path + "\"";
        double[] withArea = buriedUnder(helper, genericStartingWith(versioned(location
                + ",\"adaptation_area\":{\"columns\":[{\"x\":[9,11],\"z\":[9,11]}]}"), adaptation), "with the area", wrong);
        double[] without = buriedUnder(helper, genericStartingWith(versioned(location), adaptation), "without the area", wrong);
        if (withArea != null && without != null) {
            if (!(withArea[0] > 0)) {
                wrong.add("no ground added under the area, in the piece's middle (" + withArea[0] + ")");
            }
            if (withArea[1] != 0) {
                wrong.add("ground added under the piece's corner, outside the area: " + withArea[1]);
            }
            if (!(without[1] > 0)) {
                wrong.add("without the area, no ground added under the piece's corner either (" + without[1] + ")");
            }
        }
        finish(helper, wrong);
    }

    /**
     * Lays this structure out in the arena's chunk and lets the chunk hold its start just long enough to read what the
     * ground shaping adds two rows under the start piece: under its middle column, then under its corner.
     */
    private static double[] buriedUnder(GameTestHelper helper, String json, String what, List<String> wrong) {
        return beardAt(helper, json, what, wrong, new BlockPos(10, -2, 10), new BlockPos(0, -2, 0));
    }

    /**
     * Lays this one-piece structure out in the arena's chunk and lets the chunk hold its start just long enough to read
     * what the ground shaping adds at these spots, given in the piece's template coordinates (turned with the piece).
     */
    private static double[] beardAt(GameTestHelper helper, String json, String what, List<String> wrong, BlockPos... spots) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        ChunkPos chunk = new ChunkPos(origin.getX() >> 4, origin.getZ() >> 4);
        StructureStart start = laidOutStart(helper, level.getChunkSource().getGenerator(), json, chunk, wrong);
        if (start == null) {
            return null;
        }
        if (start.getPieces().size() != 1 || !(start.getPieces().get(0) instanceof PoolElementStructurePiece piece)) {
            wrong.add(what + ": " + start.getPieces().size() + " pieces laid out, not 1");
            return null;
        }
        int[] xz = xz(chunk);
        ChunkAccess holder = level.getChunk(xz[0], xz[1]);
        Map<Structure, StructureStart> starts = new HashMap<>(holder.getAllStarts());
        Map<Structure, LongSet> references = new HashMap<>(holder.getAllReferences());
        try {
            holder.setStartForStructure(start.getStructure(), start);
            //? if <26.1.2 {
            holder.addReferenceForStructure(start.getStructure(), chunk.toLong());
            //?} else {
            /*holder.addReferenceForStructure(start.getStructure(), chunk.pack());
            *///?}
            Beardifier beard = Beardifier.forStructuresInChunk(level.structureManager(), chunk);
            double[] densities = new double[spots.length];
            for (int i = 0; i < spots.length; i++) {
                BlockPos at = StructureTemplate.transform(spots[i], Mirror.NONE, piece.getRotation(), BlockPos.ZERO).offset(piece.getPosition());
                densities[i] = density(beard, at.getX(), at.getY(), at.getZ());
            }
            return densities;
        } finally {
            holder.setAllStarts(starts);
            holder.setAllReferences(references);
        }
    }

    /**
     * An adaptation_area rectangle with rows of its own ("y") is shaped from those rows only, like a band of its own, so
     * a ramp can be carved in steps. A 20x16x3 piece that carves above it with a kernel of 12 (reaching 6 rows), its
     * area two halves: rows 0 to 3 over the low half and 0 to 15 over the high half. Ten rows up, over the low half and
     * 6 columns from the high half, nothing is carved; over the high half it is. Without rows, both halves are carved
     * there. Rows from the floor to the top of the piece, and no rows, carve as the piece's box does.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void adaptationAreaRowsFollowASlope(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String path = "gametest/adaptation_area/ramp";
        buildPiece(helper, path, new Vec3i(20, 16, 3));
        String adaptation = "\"enhanced_terrain_adaptation\":{\"kernel_size\":12,\"kernel_distance\":6,\"top\":\"carve\",\"bottom\":\"none\"}";
        String location = "\"location\":\"moogs_structures:" + path + "\"";
        BlockPos low = new BlockPos(4, 10, 1);
        BlockPos high = new BlockPos(15, 10, 1);
        double[] stepped = beardAt(helper, genericStartingWith(versioned(location + ",\"adaptation_area\":{\"columns\":["
                + "{\"x\":[0,9],\"z\":[0,2],\"y\":[0,3]},{\"x\":[10,19],\"z\":[0,2],\"y\":[0,15]}]}"), adaptation), "stepped", wrong, low, high);
        double[] flat = beardAt(helper, genericStartingWith(versioned(location + ",\"adaptation_area\":{\"columns\":["
                + "{\"x\":[0,9],\"z\":[0,2]},{\"x\":[10,19],\"z\":[0,2]}]}"), adaptation), "without rows", wrong, low, high);
        if (stepped != null && flat != null) {
            if (stepped[0] != 0) {
                wrong.add("carved ten rows up over the low step, whose rows end at 3: " + stepped[0]);
            }
            if (!(stepped[1] < 0)) {
                wrong.add("not carved ten rows up over the high step, whose rows reach 15: " + stepped[1]);
            }
            if (!(flat[0] < 0) || !(flat[1] < 0)) {
                wrong.add("without rows, not carved ten rows up over both halves: " + Arrays.toString(flat));
            }
        }

        // The whole piece as one rectangle, with and without its own rows, against no area: the same ground everywhere.
        BlockPos[] spots = {new BlockPos(4, 10, 1), new BlockPos(15, 18, 1), new BlockPos(-3, 17, 4), new BlockPos(22, 5, -2), new BlockPos(9, -2, 1)};
        double[] box = beardAt(helper, genericStartingWith(versioned(location), adaptation), "no area", wrong, spots);
        double[] whole = beardAt(helper, genericStartingWith(versioned(location + ",\"adaptation_area\":{\"columns\":[{\"x\":[0,19],\"z\":[0,2]}]}"),
                adaptation), "one rectangle", wrong, spots);
        double[] wholeRows = beardAt(helper, genericStartingWith(versioned(location + ",\"adaptation_area\":{\"columns\":[{\"x\":[0,19],\"z\":[0,2],\"y\":[0,15]}]}"),
                adaptation), "one rectangle with the piece's rows", wrong, spots);
        if (box != null && whole != null && wholeRows != null) {
            if (!Arrays.equals(box, whole)) {
                wrong.add("one rectangle over the whole piece shapes " + Arrays.toString(whole) + ", the piece's box " + Arrays.toString(box));
            }
            if (!Arrays.equals(box, wholeRows)) {
                wrong.add("one rectangle with rows 0 to 15 shapes " + Arrays.toString(wholeRows) + ", the piece's box " + Arrays.toString(box));
            }
        }
        finish(helper, wrong);
    }

    private static double density(Beardifier beard, int x, int y, int z) {
        //? if <26.3 {
        return beard.compute(new DensityFunction.SinglePointContext(x, y, z));
        //?} else {
        /*return beard.sampleValue(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.EMPTY_UNCACHED, x, y, z);
        *///?}
    }

    /**
     * conditional_concentric_rings lays its rings out at enabled_distance while the preset holding its replacement is
     * on, and at distance while it's off; without enabled_distance it keeps distance either way. Three rings, distance
     * 10 against 40: the first ring lies four distances out, give or take 1.25, and up to 7 chunks more for the biome.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void strongholdRingsFollowThePreset(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        Optional<ReplaceVanillaManager.PresetInfo> preset = testPreset();
        if (preset.isEmpty()) {
            wrong.add("the test preset did not load");
            finish(helper, wrong);
            return;
        }
        testPiece(helper);
        boolean was = ReplaceVanillaManager.isPresetEnabled(preset.get());
        try {
            for (boolean on : new boolean[]{false, true, false}) {
                ReplaceVanillaManager.setPresetEnabled(preset.get(), on);
                String when = on ? "preset on" : "preset off";
                expectRings(helper, ",\"enabled_distance\":40", on ? 103 : 20, on ? 217 : 60, "with enabled_distance, " + when, wrong);
                expectRings(helper, "", 20, 60, "without enabled_distance, " + when, wrong);
            }
        } finally {
            ReplaceVanillaManager.setPresetEnabled(preset.get(), was);
        }
        finish(helper, wrong);
    }

    /** Lays out a three-ring set following the test preset (distance 10, these fields) and checks its rings' distances in chunks. */
    private static void expectRings(GameTestHelper helper, String fields, int from, int to, String when, List<String> wrong) {
        ServerLevel level = helper.getLevel();
        StructurePlacement placement = decode(helper, StructurePlacement.CODEC, "{\"type\":\"moogs_structures:conditional_concentric_rings\","
                + "\"salt\":0,\"distance\":10,\"spread\":3,\"preferred_biomes\":\"#minecraft:is_overworld\",\"modid\":\"moogs_structures\","
                + "\"vanilla_key\":\"msl_test\",\"enabled_count\":3,\"disabled_count\":3" + fields + "}");
        if (!(placement instanceof ConcentricRingsStructurePlacement rings)) {
            wrong.add(when + ": the placement didn't decode as rings: " + placement);
            return;
        }
        StructureSet set = new StructureSet(Holder.direct(decode(helper, generic(""))), rings);
        BiomeSource biomes = level.getChunkSource().getGenerator().getBiomeSource();
        //? if <26.3 {
        var state = net.minecraft.world.level.chunk.ChunkGeneratorStructureState.createForFlat(level.getChunkSource().randomState(),
                level.getSeed(), biomes, Stream.of(Holder.direct(set)));
        //?} else {
        /*var state = net.minecraft.world.level.chunk.ChunkGeneratorStructureState.createForFlat(level.getChunkSource().randomState(),
                level.getSeed(), new ChunkPos(0, 0), biomes, Stream.of(Holder.direct(set)));
        *///?}
        state.ensureStructuresGenerated();
        List<ChunkPos> positions = state.getRingPositionsFor(rings);
        if (positions == null || positions.size() != 3) {
            wrong.add(when + ": ring positions " + positions + ", not 3");
            return;
        }
        for (ChunkPos position : positions) {
            int[] xz = xz(position);
            long out = Math.round(Math.sqrt((double) xz[0] * xz[0] + (double) xz[1] * xz[1]));
            if (out < from || out > to) {
                wrong.add(when + ": a ring " + out + " chunks out, not " + from + " to " + to);
            }
        }
    }

    /**
     * The settings file is written beside itself and then moved over in one step, so a save that can't write (here a
     * folder stands where its temporary file goes) leaves the file as it was, whole. Once the way is clear the same save
     * goes through and leaves no temporary file behind.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void settingsFileSurvivesAFailedWrite(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String button = "msl_test_button";
        try {
            java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("msl-config-write-test");
            java.nio.file.Path file = dir.resolve("moogs_structures.json");
            java.nio.file.Path temp = dir.resolve("moogs_structures.json.tmp");
            java.nio.file.Files.writeString(file, "{\"presets\":{\"moogs_structures\":{\"msl_test_preset\":false}}}");
            MslConfig.get().loadAndSync(dir, Map.of("moogs_structures", Map.of("msl_test_preset", false)));
            String before = java.nio.file.Files.readString(file);
            java.nio.file.Files.createDirectories(temp);
            java.nio.file.Files.writeString(temp.resolve("in_the_way"), "a folder where the temporary file goes");
            MslConfig.get().setButtonHiddenAndSave(button, true);
            if (!java.nio.file.Files.readString(file).equals(before)) {
                wrong.add("a save that couldn't write its temporary file changed the settings file anyway");
            }
            java.nio.file.Files.delete(temp.resolve("in_the_way"));
            java.nio.file.Files.delete(temp);
            MslConfig.get().setButtonHiddenAndSave(button, true);
            if (!java.nio.file.Files.readString(file).contains(button)) {
                wrong.add("once the way was clear, the save still didn't reach the file");
            }
            if (java.nio.file.Files.exists(temp)) {
                wrong.add("the temporary file was left behind");
            }
        } catch (java.io.IOException e) {
            wrong.add("couldn't use a scratch config folder: " + e);
        } finally {
            ReplaceVanillaManager.reloadConfig();
        }
        finish(helper, wrong);
    }

    //? if <1.21.5 {
    /**
     * A trial spawner config's mob keeps the drop chances its JSON gives. Below 1.21.5 the game reads them
     * only as float lists, and JSON's 0.02 arrives as a double, so it fell back to its 8.5% default.
     */
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    public static void trialSpawnerDropChances(GameTestHelper helper) {
        StructureProcessor trial = processor(helper, "{\"processor_type\":\"moogs_structures:trial_spawner_randomizing_processor\","
                + "\"normal_config\":\"moogs_structures:gametest_drop_chances\"}");
        CompoundTag placed = processed(helper, trial, Blocks.TRIAL_SPAWNER.defaultBlockState());
        CompoundTag mob = placed == null ? null : placed.getCompound("normal_config").getList("spawn_potentials", Tag.TAG_COMPOUND)
                .getCompound(0).getCompound("data").getCompound("entity");
        finish(helper, dropChancesWrong(helper, mob));
    }

    /** The same mob, as a spawner_randomizing_processor's nbt, keeps its drop chances too. */
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    public static void spawnerDropChances(GameTestHelper helper) {
        StructureProcessor spawner = processor(helper, "{\"processor_type\":\"moogs_structures:spawner_randomizing_processor\","
                + "\"weighted_entities\":[{\"entity\":\"minecraft:wither_skeleton\",\"weight\":1,\"nbt\":{"
                + "\"ArmorDropChances\":[0.02,0.02,0.02,0.02],\"HandDropChances\":[0.05,0.0],"
                + "\"Passengers\":[{\"id\":\"minecraft:zombie\",\"ArmorDropChances\":[1.0,1.0,0.0,0.0],\"HandDropChances\":[0.5,0.25]}]}}]}");
        CompoundTag placed = processed(helper, spawner, Blocks.SPAWNER.defaultBlockState());
        CompoundTag mob = placed == null ? null : placed.getCompound("SpawnData").getCompound("entity");
        finish(helper, dropChancesWrong(helper, mob));
    }

    /** The block entity NBT a processor gives a block of this state. */
    private static CompoundTag processed(GameTestHelper helper, StructureProcessor processor, BlockState state) {
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        List<StructureTemplate.StructureBlockInfo> out = StructureTemplate.processBlockInfos(helper.getLevel(), at, at,
                new StructurePlaceSettings().addProcessor(processor), List.of(new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, state, null)));
        return out.isEmpty() ? null : out.get(0).nbt();
    }

    /**
     * Loads the mob the way its spawner does, saves it and its passenger, and compares the drop chances
     * they saved with the JSON's: armour [0.02 x4] (doubles in NBT), hand [0.05, 0.0] (a double and a byte),
     * and the passenger's armour [1, 1, 0, 0] (a byte array) and hand [0.5, 0.25] (floats, always read).
     */
    private static List<String> dropChancesWrong(GameTestHelper helper, CompoundTag mobNbt) {
        List<String> wrong = new ArrayList<>();
        if (mobNbt == null || mobNbt.isEmpty()) {
            wrong.add("the processor gave the spawner no mob");
            return wrong;
        }
        //? if <1.21.2 {
        Entity mob = EntityType.loadEntityRecursive(mobNbt.copy(), helper.getLevel(), entity -> entity);
        //?} else {
        /*Entity mob = EntityType.loadEntityRecursive(mobNbt.copy(), helper.getLevel(), EntitySpawnReason.SPAWNER, entity -> entity);
        *///?}
        if (mob == null || mob.getPassengers().isEmpty()) {
            wrong.add("the mob or its passenger didn't load from " + mobNbt);
            return wrong;
        }
        savedDropChances(mob, "the wither skeleton's", new float[]{0.02f, 0.02f, 0.02f, 0.02f}, new float[]{0.05f, 0f}, wrong);
        savedDropChances(mob.getPassengers().get(0), "its zombie passenger's", new float[]{1f, 1f, 0f, 0f}, new float[]{0.5f, 0.25f}, wrong);
        return wrong;
    }

    private static void savedDropChances(Entity mob, String whose, float[] armour, float[] hand, List<String> wrong) {
        CompoundTag saved = mob.saveWithoutId(new CompoundTag());
        compareFloats(whose + " armour", saved.getList("ArmorDropChances", Tag.TAG_FLOAT), armour, wrong);
        compareFloats(whose + " hand", saved.getList("HandDropChances", Tag.TAG_FLOAT), hand, wrong);
    }

    private static void compareFloats(String what, ListTag saved, float[] want, List<String> wrong) {
        float[] got = new float[saved.size()];
        for (int i = 0; i < got.length; i++) {
            got[i] = saved.getFloat(i);
        }
        if (!Arrays.equals(got, want)) {
            wrong.add(what + " drop chances saved as " + Arrays.toString(got) + ", not " + Arrays.toString(want));
        }
    }
    //?}

    // ------------------------------------------------------------------ heights

    /**
     * MSL's cached height is the generator's own on real overworld terrain: for every heightmap, it equals
     * the first free height and the base height and is one above the first occupied height, the same again
     * when read from the cache, and kept apart per seed, so a second seed on the same generator gets its
     * own terrain's heights rather than the first's.
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void cachedHeightMatchesTheGenerator(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        NoiseBasedChunkGenerator generator = overworldGenerator(level);
        Map<String, Integer> firstSeed = new HashMap<>();
        int differentAcrossSeeds = 0;
        for (long seed : new long[]{1L, 2L}) {
            RandomState random = randomState(level, seed);
            for (int i = 0; i < 64; i++) {
                int x = (i % 8 - 4) * 1031 + 7;
                int z = (i / 8 - 4) * 977;
                for (Heightmap.Types type : Heightmap.Types.values()) {
                    //? if <26.4 {
                    int base = generator.getBaseHeight(x, z, type, level, random);
                    //?} else {
                    /*int base = generator.getFirstFreeHeight(x, z, type, level, random);
                    *///?}
                    int cached = GeneralUtils.getCachedFreeHeight(generator, x, z, type, level, random);
                    int again = GeneralUtils.getCachedFreeHeight(generator, x, z, type, level, random);
                    int free = generator.getFirstFreeHeight(x, z, type, level, random);
                    int occupied = generator.getFirstOccupiedHeight(x, z, type, level, random);
                    if (cached != base || again != base || free != base || occupied != base - 1) {
                        wrong.add("seed " + seed + " " + type + " at " + x + ", " + z + ": base " + base + ", cached " + cached + " then " + again
                                + ", first free " + free + ", first occupied " + occupied);
                    }
                    String spot = type + " " + x + " " + z;
                    if (seed == 1L) {
                        firstSeed.put(spot, base);
                    } else if (firstSeed.get(spot) != base) {
                        differentAcrossSeeds++;
                    }
                }
            }
        }
        if (differentAcrossSeeds == 0) {
            wrong.add("the two seeds gave the same terrain everywhere, so the per-seed check proved nothing");
        }
        finish(helper, wrong);
    }

    /**
     * The height cache doesn't keep a world it read heights from once nothing else does (GitHub issue #30:
     * it kept every closed world's generator, and that world's registries, for the rest of the game).
     */
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void heightCacheLetsGoOfAClosedWorld(GameTestHelper helper) {
        List<WeakReference<Object>> closedWorld = readHeightsOfAThrowawayWorld(helper.getLevel());
        for (int i = 0; i < 20 && closedWorld.stream().anyMatch(ref -> ref.get() != null); i++) {
            System.gc();
        }
        List<String> wrong = new ArrayList<>();
        if (closedWorld.get(0).get() != null) {
            wrong.add("the height cache still holds a generator nothing else uses");
        }
        if (closedWorld.get(1).get() != null) {
            wrong.add("the height cache still holds a random state nothing else uses");
        }
        finish(helper, wrong);
    }

    /** Reads heights through the cache from a generator and random state made here, and hands back only weak references to them. */
    private static List<WeakReference<Object>> readHeightsOfAThrowawayWorld(ServerLevel level) {
        NoiseBasedChunkGenerator generator = overworldGenerator(level);
        RandomState random = randomState(level, 3L);
        for (int i = 0; i < 16; i++) {
            GeneralUtils.getCachedFreeHeight(generator, i * 64, 0, Heightmap.Types.WORLD_SURFACE_WG, level, random);
        }
        return List.of(new WeakReference<>(generator), new WeakReference<>(random));
    }

    /** A fresh overworld noise generator (plains everywhere: heights come from the noise, not the biomes). */
    private static NoiseBasedChunkGenerator overworldGenerator(ServerLevel level) {
        var access = level.registryAccess();
        return new NoiseBasedChunkGenerator(new FixedBiomeSource(access.lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS)),
                access.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD));
    }

    private static RandomState randomState(ServerLevel level, long seed) {
        var access = level.registryAccess();
        NoiseGeneratorSettings settings = access.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD).value();
        //? if <26.3 {
        return RandomState.create(settings, access.lookupOrThrow(Registries.NOISE), seed);
        //?} else if <26.4 {
        /*return RandomState.create(access.lookupOrThrow(Registries.NOISE), seed, settings);
        *///?} else {
        /*return RandomState.createForTesting(access.lookupOrThrow(Registries.NOISE), seed, settings);
        *///?}
    }

    // ------------------------------------------------------------------ helpers

    /** A block state as this version's codec reads it: 26.3 names the block "id" (MSL upgrades the older "Name" only in datapacks). */
    private static String state(String block) {
        //? if >=26.3 {
        /*return "{\"id\":\"" + block + "\"}";
        *///?} else {
        return "{\"Name\":\"" + block + "\"}";
        //?}
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("moogs_structures", path);
    }

    private static String element(String projection, String area) {
        return versioned("\"location\":\"moogs_structures:msl_arena\",\"projection\":\"" + projection + "\",\"adaptation_area\":" + area);
    }

    // A versioned element with these fields; processors and (unless given) projection filled in.
    private static String versioned(String fields) {
        String json = "{\"element_type\":\"moogs_structures:versioned_single_pool_element\",\"processors\":\"minecraft:empty\"";
        if (!fields.contains("\"projection\"")) {
            json += ",\"projection\":\"rigid\"";
        }
        return json + (fields.isEmpty() ? "" : "," + fields) + "}";
    }

    private static <T> String decodeProblem(GameTestHelper helper, Codec<T> codec, String json) {
        JsonElement parsed = JsonParser.parseString(json);
        try {
            DataResult<T> result = codec.parse(RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess()), parsed);
            return result.error().map(e -> e.message()).orElse(null);
        } catch (RuntimeException e) {
            return String.valueOf(e.getMessage());
        }
    }

    private static <T> void refused(GameTestHelper helper, Codec<T> codec, String json, String message, List<String> wrong) {
        String problem = decodeProblem(helper, codec, json);
        if (problem == null) {
            wrong.add("accepted " + json);
        } else if (!problem.contains(message)) {
            wrong.add("refused " + json + " saying \"" + problem + "\", without \"" + message + "\"");
        }
    }

    private static <T> void accepted(GameTestHelper helper, Codec<T> codec, String json, List<String> wrong) {
        String problem = decodeProblem(helper, codec, json);
        if (problem != null) {
            wrong.add("refused " + json + ": " + problem);
        }
    }

    private static StructureProcessor processor(GameTestHelper helper, String json) {
        return decode(helper, StructureProcessorType.SINGLE_CODEC, json);
    }

    private static <T> T decode(GameTestHelper helper, Codec<T> codec, String json) {
        return codec.parse(RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess()), JsonParser.parseString(json)).getOrThrow();
    }

    /** The ends a rail shape joins: two flat directions, and for a slope "up <direction>" for the end it climbs to. */
    private static Set<String> joins(RailShape shape) {
        return switch (shape) {
            case NORTH_SOUTH -> Set.of("north", "south");
            case EAST_WEST -> Set.of("east", "west");
            case ASCENDING_EAST -> Set.of("east", "west", "up east");
            case ASCENDING_WEST -> Set.of("east", "west", "up west");
            case ASCENDING_NORTH -> Set.of("north", "south", "up north");
            case ASCENDING_SOUTH -> Set.of("north", "south", "up south");
            case SOUTH_EAST -> Set.of("south", "east");
            case SOUTH_WEST -> Set.of("south", "west");
            case NORTH_WEST -> Set.of("north", "west");
            case NORTH_EAST -> Set.of("north", "east");
        };
    }

    private static void ground(GameTestHelper helper, int y) {
        fill(helper, new BlockPos(0, y, 0), new BlockPos(23, y, 23), Blocks.STONE);
    }

    private static void fill(GameTestHelper helper, BlockPos from, BlockPos to, Block block) {
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            helper.setBlock(p, block.defaultBlockState());
        }
    }

    private static int count(GameTestHelper helper, BlockPos from, BlockPos to, Block block) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            if (helper.getBlockState(p).is(block)) {
                n++;
            }
        }
        return n;
    }

    /** A template made from the arena's blocks, as a structure block saves one, air included. */
    private static StructureTemplate capture(GameTestHelper helper, BlockPos from, Vec3i size) {
        //? if <26.4 {
        return fillFromWorld(new StructureTemplate(), helper, from, size);
        //?} else {
        /*return StructureTemplate.createFromWorld(helper.getLevel(), helper.absolutePos(from), size, "", false, List.of(Blocks.STRUCTURE_VOID));
        *///?}
    }

    //? if <26.4 {

    private static StructureTemplate fillFromWorld(StructureTemplate template, GameTestHelper helper, BlockPos from, Vec3i size) {
        //? if >=1.21.6 {
        /*template.fillFromWorld(helper.getLevel(), helper.absolutePos(from), size, false, List.of(Blocks.STRUCTURE_VOID));
        *///?} else {
        template.fillFromWorld(helper.getLevel(), helper.absolutePos(from), size, false, Blocks.STRUCTURE_VOID);
        //?}
        return template;
    }
    //?}

    private static void place(GameTestHelper helper, StructureTemplate template, BlockPos at, StructurePlaceSettings settings) {
        BlockPos where = helper.absolutePos(at);
        template.placeInWorld(helper.getLevel(), where, where, settings, RandomSource.create(1), Block.UPDATE_CLIENTS);
    }

    private static void finish(GameTestHelper helper, List<String> wrong) {
        if (wrong.isEmpty()) {
            helper.succeed();
            return;
        }
        String message = String.join("; ", wrong);
        //? if >=1.21.5 <1.21.11 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }
}
//?}
