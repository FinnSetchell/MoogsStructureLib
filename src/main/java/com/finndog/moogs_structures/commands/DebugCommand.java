package com.finndog.moogs_structures.commands;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.finndog.moogs_structures.utils.DebugFlags;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.server.permissions.Permissions;
*///?}

public final class DebugCommand {

    private DebugCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal(MoogsStructuresCommon.MODID)
                        // Fabric API on 26.4 refuses permission checks that aren't vanilla's own.
                        //? if <1.21.11 {
                        .requires(source -> source.hasPermission(2))
                        //?} else if <26.4 {
                        /*.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        *///?} else {
                        /*.requires(Commands.hasPermission(new net.minecraft.server.permissions.PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                        *///?}
                        .then(
                                Commands.literal("debug")
                                        .executes(context -> toggle(context.getSource()))
                                        .then(Commands.literal("on")
                                                .executes(context -> set(context.getSource(), true)))
                                        .then(Commands.literal("off")
                                                .executes(context -> set(context.getSource(), false)))
                                        .then(Commands.literal("status")
                                                .executes(context -> report(context.getSource())))
                                        .then(Commands.literal("keepjigsaws")
                                                .executes(context -> toggleKeepJigsaws(context.getSource()))
                                                .then(Commands.literal("on")
                                                        .executes(context -> setKeepJigsaws(context.getSource(), true)))
                                                .then(Commands.literal("off")
                                                        .executes(context -> setKeepJigsaws(context.getSource(), false)))
                                                .then(Commands.literal("status")
                                                        .executes(context -> reportKeepJigsaws(context.getSource()))))
                        )
        );
    }

    private static int toggle(CommandSourceStack source) {
        boolean enabled = DebugFlags.toggle();
        return notify(source, "toggled", enabled);
    }

    private static int set(CommandSourceStack source, boolean value) {
        boolean enabled = DebugFlags.setEnabled(value);
        return notify(source, value ? "enabled" : "disabled", enabled);
    }

    private static int report(CommandSourceStack source) {
        boolean enabled = DebugFlags.isEnabled();
        source.sendSuccess(() ->
                Component.literal("Moog's Structure debug mode is " + (enabled ? "enabled" : "disabled")), false);
        return enabled ? 1 : 0;
    }

    private static int notify(CommandSourceStack source, String action, boolean enabled) {
        String message = "Moog's Structure debug mode " + action + " (" + (enabled ? "enabled" : "disabled") + ")";
        MoogsStructuresCommon.LOGGER.info(message);
        source.sendSuccess(() -> Component.literal(message), true);
        return enabled ? 1 : 0;
    }

    private static int toggleKeepJigsaws(CommandSourceStack source) {
        boolean enabled = DebugFlags.toggleKeepJigsawBlocks();
        return notifyKeepJigsaws(source, "toggled", enabled);
    }

    private static int setKeepJigsaws(CommandSourceStack source, boolean value) {
        boolean enabled = DebugFlags.setKeepJigsawBlocks(value);
        return notifyKeepJigsaws(source, value ? "enabled" : "disabled", enabled);
    }

    private static int reportKeepJigsaws(CommandSourceStack source) {
        boolean enabled = DebugFlags.isKeepJigsawBlocks();
        source.sendSuccess(() ->
                Component.literal("Moog's Structure keep-jigsaw-blocks mode is " + (enabled ? "enabled" : "disabled")), false);
        return enabled ? 1 : 0;
    }

    private static int notifyKeepJigsaws(CommandSourceStack source, String action, boolean enabled) {
        String message = "Moog's Structure keep-jigsaw-blocks mode " + action + " (" + (enabled ? "enabled" : "disabled")
                + "). Newly generated/placed structures will " + (enabled ? "retain" : "no longer retain") + " jigsaw blocks.";
        MoogsStructuresCommon.LOGGER.info(message);
        source.sendSuccess(() -> Component.literal(message), true);
        return enabled ? 1 : 0;
    }
}
