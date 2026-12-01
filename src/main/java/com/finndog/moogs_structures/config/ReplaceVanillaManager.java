package com.finndog.moogs_structures.config;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.finndog.moogs_structures.replacement.ReplacementAliases;
import com.finndog.moogs_structures.replacement.ReplacementOptions;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Aggregates the replacement presets declared by every consumer mod, resolves whether a preset
 * is currently enabled (via {@link MslConfig}), and answers the questions the processor, the
 * disable mixin, and the locate command need: is a (modid, vanilla_key) replacement active,
 * should a vanilla structure be cancelled, and what replaced it.
 *
 * A preset is a named bundle of replacements defined in
 * data/&lt;modid&gt;/moogs_structures/replace_vanilla.json. The same file can list structures under "disables",
 * outside any preset: structures of MSL or another mod that uses it, which this mod always turns off and no config
 * can turn back on.
 * Runs at mod init.
 */
public final class ReplaceVanillaManager {
    private ReplaceVanillaManager() {}

    public record Replacement(String modid, String presetId, boolean defaultEnabled,
                              ResourceLocation vanillaStructure, ResourceLocation replacementStructure,
                              ReplacementOptions options) {}

    /** A structure a mod always turns off, named by its "disables" list. */
    public record Disable(String modid, String modName, ResourceLocation structure) {}

    /** A preset as shown in the in-game config screen. */
    public record PresetInfo(String modid, String presetId, String name, String description, boolean defaultEnabled) {}

    // modid -> presetId -> default, handed to MslConfig so the file lists every known preset.
    private static final Map<String, Map<String, Boolean>> PRESET_DEFAULTS = new TreeMap<>();
    // Ordered list of every discovered preset, for the config screen.
    private static final List<PresetInfo> PRESETS = new ArrayList<>();
    // "modid/vanilla_key" -> owning presetId, so the loot processor can resolve enablement.
    private static final Map<String, Replacement> BY_VANILLA_KEY = new HashMap<>();
    // vanilla structure id -> every replacement aimed at it, for the disable mixin and locate command.
    // Two mods can replace the same vanilla structure (MNS and MFR both replace the fortress).
    private static final Map<ResourceLocation, List<Replacement>> BY_VANILLA_STRUCTURE = new HashMap<>();
    // structure id -> the mod that turns it off. When two mods list the same structure, the first mod id wins, so
    // every loader names the same mod.
    private static final Map<ResourceLocation, Disable> DISABLED = new TreeMap<>();
    // Mod list order differs between loaders and installs, so anything that has to pick between
    // replacements uses this order instead.
    private static final Comparator<Replacement> ORDER = Comparator.comparing(Replacement::modid)
            .thenComparing(Replacement::presetId)
            .thenComparing(r -> r.vanillaStructure().toString())
            .thenComparing(r -> String.valueOf(r.replacementStructure()));

    /** Scans mod manifests once at mod init, then does an initial config read. */
    public static void init() {
        PRESET_DEFAULTS.clear();
        PRESETS.clear();
        BY_VANILLA_KEY.clear();
        BY_VANILLA_STRUCTURE.clear();
        DISABLED.clear();

        Map<String, String> manifests = PlatformConfig.INSTANCE.getOptionalPackManifests();
        for (Map.Entry<String, String> entry : manifests.entrySet()) {
            try {
                parseManifest(entry.getKey(), entry.getValue());
            } catch (RuntimeException e) {
                MoogsStructuresCommon.LOGGER.warn("Moogs Structures: could not parse replace_vanilla.json for '{}' ({}: {})",
                        entry.getKey(), e.getClass().getSimpleName(), e.getMessage());
            }
        }

        reloadConfig();
    }

    /** Re-reads the config file. Called on every world load so edits apply without a full restart. */
    public static void reloadConfig() {
        MslConfig.get().loadAndSync(PlatformConfig.INSTANCE.getConfigDir(), PRESET_DEFAULTS);
        ReplacementAliases.rebuild();
    }

    private static void parseManifest(String modid, String json) {
        JsonElement rootEl = JsonParser.parseString(json);
        if (!rootEl.isJsonObject()) return;
        JsonObject root = rootEl.getAsJsonObject();
        parseDisables(modid, root);
        if (!root.has("presets") || !root.get("presets").isJsonArray()) return;

        for (JsonElement presetEl : root.getAsJsonArray("presets")) {
            if (!presetEl.isJsonObject()) continue;
            JsonObject preset = presetEl.getAsJsonObject();
            String presetId = preset.has("id") ? preset.get("id").getAsString() : null;
            if (presetId == null) {
                MoogsStructuresCommon.LOGGER.warn("Moogs Structures: skipping preset with no id in '{}' replace_vanilla.json", modid);
                continue;
            }
            boolean defaultEnabled = preset.has("default_enabled") && preset.get("default_enabled").getAsBoolean();
            PRESET_DEFAULTS.computeIfAbsent(modid, k -> new TreeMap<>()).put(presetId, defaultEnabled);

            String name = preset.has("name") ? preset.get("name").getAsString() : presetId;
            String description = preset.has("description") ? preset.get("description").getAsString() : "";
            PRESETS.add(new PresetInfo(modid, presetId, name, description, defaultEnabled));

            if (!preset.has("replacements") || !preset.get("replacements").isJsonArray()) continue;
            for (JsonElement el : preset.getAsJsonArray("replacements")) {
                if (!el.isJsonObject()) continue;
                JsonObject obj = el.getAsJsonObject();
                String vanillaKey = obj.has("vanilla_key") ? obj.get("vanilla_key").getAsString() : null;
                ResourceLocation vanillaStructure = obj.has("vanilla_structure") ? ResourceLocation.tryParse(obj.get("vanilla_structure").getAsString()) : null;
                ResourceLocation replacementStructure = obj.has("replacement_structure") ? ResourceLocation.tryParse(obj.get("replacement_structure").getAsString()) : null;
                if (vanillaKey == null || vanillaStructure == null) {
                    MoogsStructuresCommon.LOGGER.warn("Moogs Structures: skipping malformed replacement in preset '{}' of '{}'", presetId, modid);
                    continue;
                }
                JsonObject optionsObj = obj.has("options") && obj.get("options").isJsonObject() ? obj.getAsJsonObject("options") : null;
                ReplacementOptions options = ReplacementOptions.parse(optionsObj, modid, presetId);
                Replacement r = new Replacement(modid, presetId, defaultEnabled, vanillaStructure, replacementStructure, options);
                BY_VANILLA_KEY.put(modid + "/" + vanillaKey, r);
                List<Replacement> forVanilla = BY_VANILLA_STRUCTURE.computeIfAbsent(vanillaStructure, k -> new ArrayList<>());
                forVanilla.add(r);
                forVanilla.sort(ORDER);
            }
        }
    }

    /**
     * The "disables" list: structure ids this mod always turns off. Only structures of MSL and the mods that depend on
     * it can be turned off, as MSL never changes vanilla's or other mods' structures: an id from any other installed
     * mod, vanilla's included, is dropped with a warning. An id from a mod that isn't installed names nothing and is
     * dropped quietly, so a mod can list another mod's structure whether or not that mod is installed.
     */
    private static void parseDisables(String modid, JsonObject root) {
        if (!root.has("disables")) return;
        if (!root.get("disables").isJsonArray()) {
            MoogsStructuresCommon.LOGGER.warn("Moogs Structures: \"disables\" in '{}' replace_vanilla.json is not a list", modid);
            return;
        }
        String modName = modName(modid, root);
        for (JsonElement el : root.getAsJsonArray("disables")) {
            ResourceLocation id = el.isJsonPrimitive() ? ResourceLocation.tryParse(el.getAsString()) : null;
            if (id == null) {
                MoogsStructuresCommon.LOGGER.warn("Moogs Structures: skipping malformed entry {} in \"disables\" of '{}'", el, modid);
                continue;
            }
            String owner = id.getNamespace();
            if (!PlatformConfig.INSTANCE.isMslOrDependent(owner)) {
                if (PlatformConfig.INSTANCE.getAllModIds().contains(owner)) {
                    MoogsStructuresCommon.LOGGER.warn("Moogs Structures: '{}' lists {} under \"disables\", but only structures of mods that use Moog's Structure Lib can be turned off, so it stays on",
                            modid, id);
                }
                continue;
            }
            Disable existing = DISABLED.get(id);
            if (existing == null || modid.compareTo(existing.modid()) < 0) {
                DISABLED.put(id, new Disable(modid, modName, id));
            }
        }
    }

    /** The mod's name as players know it: the manifest's mod_name, else the loader's display name, else its id. */
    private static String modName(String modid, JsonObject root) {
        if (root.has("structures") && root.get("structures").isJsonObject()) {
            JsonObject structures = root.getAsJsonObject("structures");
            if (structures.has("mod_name") && structures.get("mod_name").isJsonPrimitive()) {
                return structures.get("mod_name").getAsString();
            }
        }
        String loaderName = PlatformConfig.INSTANCE.getModName(modid);
        return loaderName != null ? loaderName : modid;
    }

    /** Every structure some mod turns off for good. */
    public static java.util.Set<ResourceLocation> disabledStructures() {
        return java.util.Set.copyOf(DISABLED.keySet());
    }

    /** The mod that always turns this structure off, if one lists it under "disables". */
    public static Optional<Disable> disabledBy(ResourceLocation structure) {
        return Optional.ofNullable(DISABLED.get(structure));
    }

    public static boolean isEnabled(String modid, String vanillaKey) {
        Replacement r = BY_VANILLA_KEY.get(modid + "/" + vanillaKey);
        return r != null && MslConfig.get().presetEnabled(r.modid(), r.presetId(), r.defaultEnabled());
    }

    /** The name of the preset holding this replacement, as the config screen shows it, if an installed mod declares it. */
    public static Optional<String> presetName(String modid, String vanillaKey) {
        Replacement r = BY_VANILLA_KEY.get(modid + "/" + vanillaKey);
        if (r == null) return Optional.empty();
        return PRESETS.stream()
                .filter(p -> p.modid().equals(r.modid()) && p.presetId().equals(r.presetId()))
                .map(PresetInfo::name)
                .findFirst();
    }

    /** True when a mod turns this structure off, or any replacement targeting it is currently enabled. */
    public static boolean shouldCancelVanilla(ResourceLocation vanillaStructure) {
        if (DISABLED.containsKey(vanillaStructure)) return true;
        List<Replacement> replacements = BY_VANILLA_STRUCTURE.get(vanillaStructure);
        if (replacements == null) return false;
        for (Replacement r : replacements) {
            if (isActive(r)) return true;
        }
        return false;
    }

    /** The replacements for this vanilla structure whose presets are currently enabled, in a fixed order. */
    public static List<Replacement> getActiveReplacements(ResourceLocation vanillaStructure) {
        List<Replacement> replacements = BY_VANILLA_STRUCTURE.get(vanillaStructure);
        return replacements == null ? List.of() : replacements.stream().filter(ReplaceVanillaManager::isActive).toList();
    }

    /**
     * On when its preset is, unless a mod turns its stand-in off. Then nothing could take the vanilla structure's
     * place, so the vanilla structure generates as before: with MFR's preset off, MNS's preset would otherwise
     * cancel the vanilla fortress for a mega fortress that MFR turns off, leaving no fortress at all.
     */
    public static boolean isActive(Replacement replacement) {
        return MslConfig.get().presetEnabled(replacement.modid(), replacement.presetId(), replacement.defaultEnabled())
                && standInTurnedOffBy(replacement).isEmpty();
    }

    /** The mod that turns this replacement's stand-in off, if one does. A replacement with no stand-in has none. */
    private static Optional<Disable> standInTurnedOffBy(Replacement replacement) {
        return replacement.replacementStructure() == null ? Optional.empty() : disabledBy(replacement.replacementStructure());
    }

    /**
     * The mod that turns off the stand-in of every replacement in this preset, when one does. Such a preset can do
     * nothing whether it is on or off, so the config screen shows it as turned off instead of offering a switch (with
     * MNS and MFR both installed, MNS's fortress preset). When the stand-ins are turned off by more than one mod, the
     * first in the fixed replacement order is named.
     */
    public static Optional<Disable> presetTurnedOffBy(PresetInfo preset) {
        Optional<Disable> first = Optional.empty();
        for (Replacement r : getReplacements()) {
            if (!r.modid().equals(preset.modid()) || !r.presetId().equals(preset.presetId())) continue;
            Optional<Disable> by = standInTurnedOffBy(r);
            if (by.isEmpty()) return Optional.empty();
            if (first.isEmpty()) first = by;
        }
        return first;
    }

    /** Every parsed replacement, enabled or not, in a fixed order, for the alias table to filter. */
    public static List<Replacement> getReplacements() {
        return BY_VANILLA_STRUCTURE.values().stream().flatMap(List::stream).sorted(ORDER).toList();
    }

    /** True when any replacement binding or disable exists, letting the mixin skip work entirely when unused. */
    public static boolean hasAnyBindings() {
        return !BY_VANILLA_STRUCTURE.isEmpty() || !DISABLED.isEmpty();
    }

    /** Every discovered preset, for the in-game config screen. */
    public static List<PresetInfo> getPresets() {
        return List.copyOf(PRESETS);
    }

    public static boolean isPresetEnabled(PresetInfo preset) {
        return MslConfig.get().presetEnabled(preset.modid(), preset.presetId(), preset.defaultEnabled());
    }

    public static void setPresetEnabled(PresetInfo preset, boolean value) {
        MslConfig.get().setAndSave(preset.modid(), preset.presetId(), value);
        ReplacementAliases.rebuild();
    }
}
