package com.finndog.moogs_structures.config.forge;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.finndog.moogs_structures.config.PlatformConfig;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModInfo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class PlatformConfigImpl implements PlatformConfig {

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public Map<String, String> getOptionalPackManifests() {
        Map<String, String> out = new LinkedHashMap<>();
        //? if <26.1.2 {
        for (IModInfo mod : ModList.get().getMods()) {
        //?} else {
        /*for (IModInfo mod : ModList.getMods()) {
        *///?}
            String modid = mod.getModId();
            Path path = mod.getOwningFile().getFile().findResource("data", modid, "moogs_structures", "replace_vanilla.json");
            if (path == null || !Files.exists(path)) continue;
            try {
                out.put(modid, Files.readString(path));
            } catch (Exception e) {
                MoogsStructuresCommon.LOGGER.warn("Moogs Structures: could not read optional_packs.json for '{}' ({})", modid, e.getMessage());
            }
        }
        return out;
    }

    @Override
    public Map<String, String> getStructureSetJsons(String modid) {
        Map<String, String> out = new LinkedHashMap<>();
        //? if <26.1.2 {
        for (IModInfo mod : ModList.get().getMods()) {
        //?} else {
        /*for (IModInfo mod : ModList.getMods()) {
        *///?}
            if (!mod.getModId().equals(modid)) continue;
            Path dir = mod.getOwningFile().getFile().findResource("data", modid, "worldgen", "structure_set");
            if (dir == null || !Files.exists(dir)) return out;
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.filter(p -> p.toString().endsWith(".json")).forEach(p -> {
                    String rel = dir.relativize(p).toString().replace('\\', '/');
                    String name = rel.substring(0, rel.length() - ".json".length());
                    try {
                        out.put(modid + ":" + name, Files.readString(p));
                    } catch (Exception e) {
                        MoogsStructuresCommon.LOGGER.warn("Moogs Structures: could not read structure_set '{}:{}' ({})", modid, name, e.getMessage());
                    }
                });
            } catch (Exception e) {
                MoogsStructuresCommon.LOGGER.warn("Moogs Structures: could not scan structure_sets for '{}' ({})", modid, e.getMessage());
            }
            return out;
        }
        return out;
    }

    @Override
    public List<String> getAllModIds() {
        List<String> out = new ArrayList<>();
        //? if <26.1.2 {
        for (IModInfo mod : ModList.get().getMods()) {
        //?} else {
        /*for (IModInfo mod : ModList.getMods()) {
        *///?}
            out.add(mod.getModId());
        }
        return out;
    }

    @Override
    public String getModName(String modid) {
        //? if <26.1.2 {
        return ModList.get().getModContainerById(modid)
        //?} else {
        /*return ModList.getModContainerById(modid)
        *///?}
                .map(c -> c.getModInfo().getDisplayName())
                .orElse(null);
    }

    // Forge names a mod file's pack "mod:" + the id of the file's first mod.
    @Override
    public List<String> getPackModIds(String packId) {
        if (!packId.startsWith("mod:")) return List.of();
        String id = packId.substring("mod:".length());
        //? if <26.1.2 {
        return ModList.get().isLoaded(id) ? List.of(id) : List.of();
        //?} else {
        /*return ModList.isLoaded(id) ? List.of(id) : List.of();
        *///?}
    }

    @Override
    public boolean dependsOn(String modid, String dependency) {
        //? if <26.1.2 {
        return ModList.get().getModContainerById(modid)
        //?} else {
        /*return ModList.getModContainerById(modid)
        *///?}
                .map(c -> c.getModInfo().getDependencies().stream().anyMatch(d -> d.getModId().equals(dependency)))
                .orElse(false);
    }
}
