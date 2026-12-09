plugins {
    id("dev.kikugie.stonecutter")
}

// Must stay a string literal: Stonecutter rewrites this line when switching versions.
stonecutter active "1.21.1-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    // Lets `[fabric."1.21.1"]` tables in stonecutter.properties.toml resolve for this node.
    properties {
        tags(version, loader)
    }

    // `//? if fabric {` and friends, for the few places loader code shares a file with common code.
    constants {
        match(loader, "fabric", "forge", "neoforge")
    }

    replacements {
        // 1.21.11 renamed ResourceLocation to Identifier across the whole codebase.
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }
        // 26.4 moved or renamed these without changing how they're used. Code that uses them differently has its
        // own `//? if >=26.4` branch, written so none of these strings appear in it.
        string(current.parsed >= "26.4") {
            replace("import net.minecraft.world.level.NoiseColumn;", "import net.minecraft.world.level.levelgen.NoiseColumn;")
            replace("ResourceOrTagKeyArgument", "ResourceOrTagArgument")
            replace("import net.minecraft.world.level.levelgen.WorldGenerationContext;", "import net.minecraft.world.level.levelgen.VerticalAnchor;")
            replace("WorldGenerationContext", "VerticalAnchor.Context")
            replace("context.biomeResolver()", "context.noiseBiomeResolver()")
            replace("import net.minecraft.world.level.biome.BiomeResolver;", "import net.minecraft.world.level.biome.NoiseBiomeResolver;")
            replace("BiomeResolver biomes =", "NoiseBiomeResolver biomes =")
            replace("templateManager::getOrCreate", "templateManager::getOrEmpty")
        }
    }
}
