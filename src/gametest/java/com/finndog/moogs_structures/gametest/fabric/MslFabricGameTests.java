package com.finndog.moogs_structures.gametest.fabric;

import com.finndog.moogs_structures.gametest.EntityFacingCheck;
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

import java.util.List;
//? if >=26.3 {
/*import com.finndog.moogs_structures.compat.LegacyDataUpgrader;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import java.util.ArrayList;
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
