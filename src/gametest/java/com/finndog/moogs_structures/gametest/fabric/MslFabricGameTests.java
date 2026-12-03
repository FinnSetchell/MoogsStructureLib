package com.finndog.moogs_structures.gametest.fabric;

import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import com.finndog.moogs_structures.gametest.EntityFacingCheck;
//? if >=1.20.6 {
import com.finndog.moogs_structures.gametest.HangingEntityCheck;
//?}
import com.finndog.moogs_structures.gametest.SpawnerMobNbtCheck;
//? if <1.21.6 {
import com.finndog.moogs_structures.gametest.PlacingNoteCheck;
//?}
//? if <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?} else {
/*import net.fabricmc.fabric.api.gametest.v1.GameTest;
*///?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.5 <1.21.11 {
/*import net.minecraft.network.chat.Component;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
//? if >=26.3 {
/*import com.finndog.moogs_structures.compat.LegacyDataUpgrader;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
*///?}

/**
 * MSL's game tests on Fabric, registered by this dev-only mod's {@code fabric-gametest} entrypoint and run with
 * {@code ./gradlew :<node>:runGametest}. On Fabric MSL places a template's entities itself whenever one of its entity
 * processors is in the placement, so this is where that code is checked against the game's.
 */
public class MslFabricGameTests {
    //? if <1.21.5 {
    @GameTest(template = "moogs_structures:msl_arena")
    //?} else {
    /*@GameTest(structure = "moogs_structures:msl_arena", maxTicks = 100)
    *///?}
    public void entitiesFaceAsTheGamePlacesThem(GameTestHelper helper) {
        finish(helper, EntityFacingCheck.run(helper));
    }

    //? if <1.21.5 {
    @GameTest(template = "moogs_structures:msl_arena")
    //?} else {
    /*@GameTest(structure = "moogs_structures:msl_arena", maxTicks = 100)
    *///?}
    public void spawnerMobsKeepTheirNbt(GameTestHelper helper) {
        finish(helper, SpawnerMobNbtCheck.run(helper));
    }

    //? if <1.21.6 {
    //? if <1.21.5 {
    @GameTest(template = "moogs_structures:msl_arena")
    //?} else {
    /*@GameTest(structure = "moogs_structures:msl_arena", maxTicks = 100)
    *///?}
    public void placingNoteClearedOnFailure(GameTestHelper helper) {
        finish(helper, PlacingNoteCheck.run(helper));
    }
    //?}

    //? if >=1.20.6 {
    //? if <1.21.5 {
    @GameTest(template = "moogs_structures:msl_arena")
    //?} else {
    /*@GameTest(structure = "moogs_structures:msl_arena", maxTicks = 100)
    *///?}
    public void hangingEntitiesKeepTheirPlace(GameTestHelper helper) {
        finish(helper, HangingEntityCheck.run(helper));
    }
    //?}

    /**
     * Two mods that use MSL can each turn the other's structures off. This test mod's own replace_vanilla.json turns
     * one of MSL's off through the loader's real scan of mod manifests; then MSL's list and this mod's are read in both
     * orders. Each turns the other's structure off, and one both list is put down to the same mod (the first by id)
     * whichever is read first.
     */
    //? if <1.21.5 {
    @GameTest(template = "moogs_structures:msl_arena")
    //?} else {
    /*@GameTest(structure = "moogs_structures:msl_arena", maxTicks = 100)
    *///?}
    public void modsTurnEachOthersStructuresOff(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        String msl = "moogs_structures";
        String mine = "moogs_structures_gametest";
        ResourceLocation mslStructure = ResourceLocation.tryParse(msl + ":msl_gametest_off_by_tests");
        ResourceLocation myStructure = ResourceLocation.tryParse(mine + ":tower");
        ResourceLocation shared = ResourceLocation.tryParse(mine + ":shared");
        expectDisabledBy(mslStructure, mine, "from the mod scan", wrong);
        String mslList = "{\"disables\":[\"" + myStructure + "\",\"" + shared + "\"]}";
        String myList = "{\"disables\":[\"" + mslStructure + "\",\"" + shared + "\"]}";
        try {
            java.lang.reflect.Method parse = ReplaceVanillaManager.class.getDeclaredMethod("parseManifest", String.class, String.class);
            parse.setAccessible(true);
            java.lang.reflect.Field disabled = ReplaceVanillaManager.class.getDeclaredField("DISABLED");
            disabled.setAccessible(true);
            for (boolean mslFirst : new boolean[]{true, false}) {
                String when = mslFirst ? "MSL's list read first" : "this mod's list read first";
                ((Map<?, ?>) disabled.get(null)).clear();
                parse.invoke(null, mslFirst ? msl : mine, mslFirst ? mslList : myList);
                parse.invoke(null, mslFirst ? mine : msl, mslFirst ? myList : mslList);
                expectDisabledBy(myStructure, msl, when, wrong);
                expectDisabledBy(mslStructure, mine, when, wrong);
                expectDisabledBy(shared, msl, when, wrong);
            }
        } catch (ReflectiveOperationException e) {
            wrong.add("couldn't read the lists: " + e);
        } finally {
            ReplaceVanillaManager.init();
        }
        finish(helper, wrong);
    }

    private static void expectDisabledBy(ResourceLocation structure, String modid, String when, List<String> wrong) {
        Optional<ReplaceVanillaManager.Disable> by = ReplaceVanillaManager.disabledBy(structure);
        if (by.isEmpty() || !by.get().modid().equals(modid)) {
            wrong.add(when + ": " + structure + " turned off by " + by.map(ReplaceVanillaManager.Disable::modid).orElse("no mod") + ", not " + modid);
        }
    }

    // 26.3 rewrites pre-26.3 data on the fly only for MSL and the mods that depend on it. The same old loot table from
    // any other pack (vanilla, another mod, a world datapack) must come back exactly as written.
    //? if >=26.3 {
    /*@GameTest(structure = "moogs_structures:msl_arena", maxTicks = 100)
    public void onlyMoogDataIsUpgraded(GameTestHelper helper) {
        String old = "{\"pools\":[{\"rolls\":1,\"entries\":[{\"type\":\"minecraft:item\",\"name\":\"minecraft:stone\","
                + "\"functions\":[{\"function\":\"minecraft:set_count\",\"count\":{\"min\":1,\"max\":3}}]}],"
                + "\"conditions\":[{\"condition\":\"minecraft:block_state_property\",\"block\":\"minecraft:oak_door\","
                + "\"properties\":{\"half\":\"lower\"}}]}]}";
        ResourceKey<?> key = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("other_mod", "blocks/door"));
        List<String> wrong = new ArrayList<>();
        // fabric-api and minecraft are mods that don't depend on MSL; the rest are not mod packs at all.
        for (String pack : List.of("vanilla", "fabric-api", "minecraft", "file/old_pack.zip", "server", "no_such_mod")) {
            JsonElement json = JsonParser.parseString(old);
            JsonElement out = LegacyDataUpgrader.upgrade(key, json, pack);
            if (LegacyDataUpgrader.isMoogPack(pack)) wrong.add("'" + pack + "' counted as a Moog pack");
            if (!out.equals(JsonParser.parseString(old))) wrong.add("'" + pack + "' was rewritten: " + out);
        }
        for (String pack : List.of("moogs_structures", "moogs_structures_gametest")) {
            JsonElement out = LegacyDataUpgrader.upgrade(key, JsonParser.parseString(old), pack);
            if (!LegacyDataUpgrader.isMoogPack(pack)) wrong.add("'" + pack + "' not counted as a Moog pack");
            if (out.equals(JsonParser.parseString(old))) wrong.add("'" + pack + "' was not upgraded");
        }
        finish(helper, wrong);
    }
    *///?}

    private static void finish(GameTestHelper helper, List<String> wrong) {
        if (wrong.isEmpty()) {
            helper.succeed();
            return;
        }
        String message = wrong.size() + " wrong: " + String.join("; ", wrong.subList(0, Math.min(8, wrong.size())));
        //? if >=1.21.5 <1.21.11 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }
}
