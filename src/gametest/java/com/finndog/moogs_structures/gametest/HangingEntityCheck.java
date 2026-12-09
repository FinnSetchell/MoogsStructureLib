//? if >=1.20.6 {
package com.finndog.moogs_structures.gametest;

import com.finndog.moogs_structures.world.processors.HangingEntityAnchorProcessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Paintings, item frames and a chest minecart in a placed template, at every rotation and mirror, end up where their
 * blocks do: a template is saved from real entities, placed with MSL's anchor processor, and each placed entity is
 * compared with its original moved the way the template's blocks move. The paintings cover odd and even widths and
 * heights (an even one is centred on the line between blocks); the minecart keeps what its chest holds. On Fabric the
 * anchor processor makes MSL place the entities itself. Shared by the Fabric and NeoForge game tests, in the
 * 24 x 16 x 24 {@code msl_arena}.
 */
public final class HangingEntityCheck {
    private HangingEntityCheck() { }

    /** What came out wrong, empty when everything matched. */
    public static List<String> run(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // The originals hang in the top of the arena, in a 10 x 6 x 10 box, with no wall needed: nothing ticks
        // long enough for a painting to check what it hangs on, or for the minecart to fall.
        BlockPos source = helper.absolutePos(new BlockPos(7, 9, 7));
        Vec3i size = new Vec3i(10, 6, 10);
        painting(helper, "kebab", 9, 10, 9, Direction.SOUTH);      // 1 x 1
        painting(helper, "sunset", 13, 10, 9, Direction.EAST);     // 2 wide
        painting(helper, "graham", 9, 10, 13, Direction.NORTH);    // 2 tall
        painting(helper, "bust", 13, 10, 13, Direction.WEST);      // 2 x 2
        painting(helper, "skeleton", 10, 12, 11, Direction.SOUTH); // 4 wide, 3 tall
        painting(helper, "pointer", 11, 11, 15, Direction.NORTH);  // 4 x 4
        itemFrame(helper, 8, 10, 11, Direction.EAST);
        itemFrame(helper, 15, 9, 11, Direction.UP);
        summon(helper, "chest_minecart", 15, 13, 8, "{Items:[{Slot:0b,id:\"minecraft:diamond\",count:3}]}");
        AABB sourceArea = AABB.encapsulatingFullBlocks(source, source.offset(size).offset(-1, -1, -1));
        List<Entity> originals = new ArrayList<>(level.getEntitiesOfClass(HangingEntity.class, sourceArea));
        originals.addAll(level.getEntitiesOfClass(Entity.class, sourceArea, e -> isChestMinecart(e)));
        List<String> wrong = new ArrayList<>();
        if (originals.size() != 9) {
            wrong.add("summoned 8 paintings and item frames and a chest minecart but found " + originals.size());
        }

        //? if >=26.4 {
        /*StructureTemplate template = StructureTemplate.createFromWorld(level, source, size, "", true, List.of(Blocks.STRUCTURE_VOID));
        *///?} else {
        StructureTemplate template = new StructureTemplate();
        //?}
        //? if >=1.21.6 <26.4 {
        /*template.fillFromWorld(level, source, size, true, List.of(Blocks.STRUCTURE_VOID));
        *///?}
        //? if <1.21.6 {
        template.fillFromWorld(level, source, size, true, Blocks.STRUCTURE_VOID);
        //?}

        // Placed in the bottom of the arena, turned and mirrored about the template's corner.
        BlockPos target = helper.absolutePos(new BlockPos(12, 1, 12));
        AABB placedArea = AABB.encapsulatingFullBlocks(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(23, 7, 23)));
        for (Mirror mirror : Mirror.values()) {
            for (Rotation rotation : Rotation.values()) {
                StructurePlaceSettings settings = new StructurePlaceSettings()
                        .setMirror(mirror)
                        .setRotation(rotation)
                        .addProcessor(HangingEntityAnchorProcessor.INSTANCE);
                template.placeInWorld(level, target, target, settings, RandomSource.create(1), Block.UPDATE_CLIENTS);
                List<Entity> placed = level.getEntitiesOfClass(Entity.class, placedArea,
                        e -> e instanceof HangingEntity || isChestMinecart(e));
                for (Entity original : originals) {
                    Vec3 expected = StructureTemplate.transform(original.position().subtract(Vec3.atLowerCornerOf(source)), mirror, rotation, BlockPos.ZERO)
                            .add(Vec3.atLowerCornerOf(target));
                    boolean hanging = original instanceof HangingEntity;
                    Direction facing = hanging ? rotation.rotate(mirror.mirror(original.getDirection())) : null;
                    List<Entity> sameType = placed.stream().filter(e -> e.getType() == original.getType()).toList();
                    if (sameType.stream().noneMatch(e -> (!hanging || e.getDirection() == facing) && e.position().distanceTo(expected) < 1.0E-3)) {
                        String found = sameType.stream()
                                .min(Comparator.comparingDouble(e -> e.position().distanceTo(expected)))
                                .map(e -> "found " + describe(e.position(), hanging ? e.getDirection() : null, target))
                                .orElse("found none");
                        wrong.add(mirror + " " + rotation + ": " + EntityType.getKey(original.getType()).getPath()
                                + " from " + original.position().subtract(Vec3.atLowerCornerOf(source)).toString()
                                + " should be " + describe(expected, facing, target) + ", " + found);
                    }
                }
                for (Entity cart : placed) {
                    if (isChestMinecart(cart) && cart instanceof Container chest
                            && (!chest.getItem(0).is(Items.DIAMOND) || chest.getItem(0).getCount() != 3)) {
                        wrong.add(mirror + " " + rotation + ": the chest minecart holds " + chest.getItem(0) + ", not 3 diamonds");
                    }
                }
                placed.forEach(Entity::discard);
            }
        }
        originals.forEach(Entity::discard);
        return wrong;
    }

    /** By id: the entity type's field name differs between versions. */
    private static boolean isChestMinecart(Entity entity) {
        return EntityType.getKey(entity.getType()).getPath().equals("chest_minecart");
    }

    private static void painting(GameTestHelper helper, String variant, int x, int y, int z, Direction facing) {
        summon(helper, "painting", x, y, z, "{facing:" + facing.get2DDataValue() + "b,variant:\"minecraft:" + variant + "\"}");
    }

    private static void itemFrame(GameTestHelper helper, int x, int y, int z, Direction facing) {
        summon(helper, "item_frame", x, y, z, "{Facing:" + facing.get3DDataValue() + "b}");
    }

    /** Summoned at the centre of the block it is in, so a hanging entity's anchor is that block. */
    private static void summon(GameTestHelper helper, String type, int x, int y, int z, String nbt) {
        Vec3 at = Vec3.atCenterOf(helper.absolutePos(new BlockPos(x, y, z)));
        ServerLevel level = helper.getLevel();
        level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withSuppressedOutput(),
                String.format(Locale.ROOT, "summon minecraft:%s %.1f %.1f %.1f %s", type, at.x, at.y, at.z, nbt));
    }

    private static String describe(Vec3 pos, Direction facing, BlockPos target) {
        Vec3 local = pos.subtract(Vec3.atLowerCornerOf(target));
        return String.format(Locale.ROOT, "(%.3f, %.3f, %.3f)", local.x, local.y, local.z) + (facing == null ? "" : " facing " + facing.getName());
    }
}
//?}
