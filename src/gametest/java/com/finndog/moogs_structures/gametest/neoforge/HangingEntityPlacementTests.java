//? if >=1.20.6 {
package com.finndog.moogs_structures.gametest.neoforge;

import com.finndog.moogs_structures.gametest.HangingEntityCheck;
import com.mojang.serialization.MapCodec;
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
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
//? if <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

import java.util.List;

/**
 * Paintings, item frames and a chest minecart in a placed template, at every rotation and mirror, end up where their
 * blocks do ({@link HangingEntityCheck}, shared with the Fabric game tests).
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
public class HangingEntityPlacementTests {
    /** An empty 24 x 16 x 24 arena of air. */
    private static final String ARENA = "msl_arena";

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        // Only in a game test run: a registered test instance has to sync to joining clients (1.21.5+).
        if (System.getProperty("neoforge.enabledGameTestNamespaces") == null) {
            return;
        }
        //? if <1.21.5 {
        event.register(HangingEntityPlacementTests.class);
        //?} else {
        /*var env = event.registerEnvironment(id("hanging_entity_tests"), new TestEnvironmentDefinition.AllOf());
        event.registerTest(id("hanging_entities_keep_their_place"), new GameTestInstance(new TestData<>(env, id(ARENA), 100, 0, true)) {
            @Override
            public void run(GameTestHelper helper) {
                hangingEntitiesKeepTheirPlace(helper);
            }

            @Override
            public MapCodec<? extends GameTestInstance> codec() {
                throw new UnsupportedOperationException();
            }

            @Override
            protected MutableComponent typeDescription() {
                return Component.literal("HangingEntityPlacementTests");
            }
        });
        *///?}
    }

    //? if >=1.21.5 {
    /*private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("moogs_structures", path);
    }

    *///?}
    //? if <1.21.5 {
    @GameTest(templateNamespace = "moogs_structures", template = ARENA)
    //?}
    public static void hangingEntitiesKeepTheirPlace(GameTestHelper helper) {
        List<String> wrong = HangingEntityCheck.run(helper);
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
//?}
