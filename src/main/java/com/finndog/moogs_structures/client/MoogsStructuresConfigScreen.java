package com.finndog.moogs_structures.client;

import com.finndog.moogs_structures.config.MslConfig;
import com.finndog.moogs_structures.config.PlatformConfig;
import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import com.finndog.moogs_structures.config.StructureListManager;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the Cloth Config screen from the presets and structures discovered across all mods.
 * Shared by every loader. Each loader's client hook (Mod Menu on Fabric, the config-screen extension
 * point on Forge and NeoForge) opens it only when Cloth Config is present, so nothing loads this
 * class without Cloth. Client-only.
 */
public final class MoogsStructuresConfigScreen {
    private MoogsStructuresConfigScreen() {}

    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("moogs_structures.config.title"))
                .setAfterInitConsumer(SupportLinks::addTo);
        ConfigEntryBuilder eb = builder.entryBuilder();

        buildPresets(builder, eb);
        buildStructures(builder, eb);

        return builder.build();
    }

    private static void reloadNotice(ConfigCategory category, ConfigEntryBuilder eb) {
        category.addEntry(eb.startTextDescription(Component.translatable("moogs_structures.config.reload_notice")
                .withStyle(ChatFormatting.YELLOW)).build());
    }

    private static void buildPresets(ConfigBuilder builder, ConfigEntryBuilder eb) {
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable("moogs_structures.config.category.replace_vanilla"));
        reloadNotice(category, eb);
        for (ReplaceVanillaManager.PresetInfo preset : ReplaceVanillaManager.getPresets()) {
            String modName = PlatformConfig.INSTANCE.getModName(preset.modid());
            String tooltip = !preset.description().isEmpty() ? preset.description() : modName != null ? modName : preset.modid();
            // Every stand-in this preset uses is turned off by another mod, so the switch would do nothing: say why.
            // Its tooltip names the preset's mod above the switch's tooltip, since the mod turning it off often has a
            // preset of the same name.
            var turnedOff = ReplaceVanillaManager.presetTurnedOffBy(preset);
            if (turnedOff.isPresent()) {
                String owner = modName != null ? modName : preset.modid();
                List<Component> lines = new ArrayList<>(List.of(ConfigTooltips.wrap(Component.literal(owner))));
                if (!owner.equals(tooltip)) {
                    lines.addAll(List.of(ConfigTooltips.wrap(Component.literal(tooltip))));
                }
                category.addEntry(eb.startTextDescription(Component.translatable("moogs_structures.config.turned_off_by", preset.name(), turnedOff.get().modName())
                        .withStyle(ChatFormatting.GRAY))
                        .setTooltip(lines.toArray(Component[]::new))
                        .build());
                continue;
            }
            category.addEntry(eb.startBooleanToggle(Component.literal(preset.name()), ReplaceVanillaManager.isPresetEnabled(preset))
                    .setDefaultValue(preset.defaultEnabled())
                    .setTooltip(ConfigTooltips.wrap(Component.literal(tooltip)))
                    .setSaveConsumer(value -> ReplaceVanillaManager.setPresetEnabled(preset, value))
                    .build());
        }
    }

    private static void buildStructures(ConfigBuilder builder, ConfigEntryBuilder eb) {
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable("moogs_structures.config.category.structures"));
        reloadNotice(category, eb);
        category.addEntry(eb.startIntSlider(Component.translatable("moogs_structures.config.universal_frequency"), toPercent(MslConfig.get().getUniversalFrequency()), 25, 400)
                .setDefaultValue(100)
                .setTextGetter(MoogsStructuresConfigScreen::multiplierLabel)
                .setTooltip(ConfigTooltips.wrap(Component.translatable("moogs_structures.config.universal_frequency.tooltip")))
                .setSaveConsumer(v -> { if (v != toPercent(MslConfig.get().getUniversalFrequency())) MslConfig.get().setUniversalFrequencyAndSave(v / 100.0); })
                .build());

        for (StructureListManager.ModGroup group : StructureListManager.getGroups()) {
            List<AbstractConfigListEntry> entries = new ArrayList<>();
            entries.add(eb.startIntSlider(Component.translatable("moogs_structures.config.all_of_mod", group.modName()), toPercent(MslConfig.get().getModFrequency(group.modid())), 25, 400)
                    .setDefaultValue(100)
                    .setTextGetter(MoogsStructuresConfigScreen::multiplierLabel)
                    .setTooltip(ConfigTooltips.wrap(Component.translatable("moogs_structures.config.mod_frequency.tooltip")))
                    .setSaveConsumer(v -> { if (v != toPercent(MslConfig.get().getModFrequency(group.modid()))) MslConfig.get().setModFrequencyAndSave(group.modid(), v / 100.0); })
                    .build());
            for (StructureListManager.StructureEntry s : group.structures()) {
                entries.add(structureRow(eb, s));
            }
            category.addEntry(eb.startSubCategory(Component.literal(group.modName()), entries).setExpanded(false).build());
        }
    }

    private static AbstractConfigListEntry structureRow(ConfigEntryBuilder eb, StructureListManager.StructureEntry s) {
        // Another mod always turns this one off: say which, with nothing to toggle or tune.
        ResourceLocation id = ResourceLocation.tryParse(s.structureId());
        var turnedOff = id != null ? ReplaceVanillaManager.disabledBy(id) : java.util.Optional.<ReplaceVanillaManager.Disable>empty();
        if (turnedOff.isPresent()) {
            return eb.startTextDescription(Component.translatable("moogs_structures.config.turned_off_by", s.name(), turnedOff.get().modName())
                    .withStyle(ChatFormatting.GRAY)).build();
        }
        if (s.spacingKey() != null) {
            int value = toPercent(MslConfig.get().getStructureFrequency(s.spacingKey()));
            return new SpacingPreviewSliderEntry(Component.literal(s.name()), 25, 400, value, 100,
                    MoogsStructuresConfigScreen::multiplierLabel,
                    v -> { if (v != value) MslConfig.get().setStructureFrequencyAndSave(s.spacingKey(), v / 100.0); },
                    s.previewUrl(), s.structureId());
        }
        return new StructureActionsEntry(Component.literal(s.name()), s.previewUrl(), s.structureId());
    }

    private static int toPercent(double multiplier) {
        return Math.max(25, Math.min(400, (int) Math.round(multiplier * 100.0)));
    }

    private static Component multiplierLabel(int percent) {
        return Component.literal(String.format("%.2fx", percent / 100.0));
    }
}
