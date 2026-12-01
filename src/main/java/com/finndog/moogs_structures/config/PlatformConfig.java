package com.finndog.moogs_structures.config;

import com.finndog.moogs_structures.MoogsStructuresCommon;
//? if <26.1.2 {
import com.finndog.moogs_structures.platform.Services;
//?}

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
//? if >=26.1.2 {
/*import java.util.ServiceLoader;
*///?}

/**
 * Loader-abstraction SPI for reading loader metadata and bundled data files. Each loader ships a
 * {@code config.<loader>.PlatformConfigImpl} registered via META-INF/services, loaded here through the
 * same ServiceLoader mechanism the rest of the mod uses (see {@link Services}).
 */
public interface PlatformConfig {

    //? if <26.1.2 {
    PlatformConfig INSTANCE = Services.load(PlatformConfig.class);
    //?} else {
    /*PlatformConfig INSTANCE = ServiceLoader.load(PlatformConfig.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Failed to load service for " + PlatformConfig.class.getName()));
    *///?}

    Path getConfigDir();

    /** modid -&gt; raw contents of that mod's data/&lt;modid&gt;/moogs_structures/optional_packs.json, for mods that ship one. */
    Map<String, String> getOptionalPackManifests();

    /**
     * structure_set id ("modid:name", including any subfolders) -&gt; raw JSON, for every
     * data/&lt;modid&gt;/worldgen/structure_set/*.json bundled in that mod's jar. Used to auto-derive the
     * config screen's structure list so a mod need not restate its structures in the manifest.
     */
    Map<String, String> getStructureSetJsons(String modid);

    /** Every loaded mod id, so the config screen can auto-discover which ones ship MSL structures. */
    List<String> getAllModIds();

    /** A mod's human-readable name from loader metadata, for the config screen group header. Null if unknown. */
    String getModName(String modid);

    /**
     * The mods whose jar a loaded pack comes from, read from the pack id each loader gives a mod's own
     * pack. Empty for anything else: vanilla, world datapacks, server packs.
     */
    default List<String> getPackModIds(String packId) {
        return List.of();
    }

    /** Whether a loaded mod's metadata lists {@code dependency} as a (required or optional) dependency. */
    default boolean dependsOn(String modid, String dependency) {
        return false;
    }

    /** Whether the mod is MSL or a loaded mod that depends on it: the mods whose structures and data MSL may change. */
    default boolean isMslOrDependent(String modid) {
        return modid.equals(MoogsStructuresCommon.MODID) || dependsOn(modid, MoogsStructuresCommon.MODID);
    }
}
