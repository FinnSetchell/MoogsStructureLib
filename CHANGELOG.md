# Changelog

---

## [4.1.3] - <release date>

### Fixed
- The world no longer sometimes freezes while it's being created or while you explore new areas

---

## [4.1.2] - 2026-12-20

### Added
- Now works on Minecraft 26.4.1 with Forge and NeoForge

---

## [4.1.1] - 2026-12-09

### Added
- Now works on Minecraft 26.4, with Fabric, NeoForge and Forge

---

## [4.1.0] - 2026-12-04

### Added
- Structures can now hang from the ceilings of Nether caves
  - Caves no longer cut away the rock a hanging structure hangs from
- Nether structures can ask for lava or water under them
- Structures can now follow uneven ground in the Nether, in caves, and under lava instead of flattening it
  - Ones that would be mostly missing their floor, over a cave, a cliff, or open air, are left out
- Structures can now shape the ground around just their main part, such as a house or a tree's trunk, so the ground under gardens, paths, and treetops stays natural, and loose parts around a building can follow the slope
- Rails in structures can now slope up and down with the ground
- Sea structures can now be kept fully underwater, so they never stick out
- Mods can give their strongholds a different spacing while they replace the vanilla ones
- Now works on Minecraft 1.21.9, with Fabric, Forge, and NeoForge
- Mods can now keep a structure to the Minecraft versions that have its blocks, so it simply doesn't appear on older ones
- Mods can now keep buildings from standing half over a lake or the sea
- Structure mods can write a spawner's mob once, and its armour, weapons, name and health now carry over to every Minecraft version
- Mods can now have some structures appear only while they replace a vanilla structure, or only while they don't
- Nether structures can sit on the lowest of their corners, like Overworld ones
- Mods can now keep caves from cutting away the ground under their structures, so buildings no longer float over a cave
- Mods built on Moog's Structure Lib can now turn off each other's structures for good, so the two never generate in the same world

### Fixed
- The Forge version now loads on Minecraft 1.21.5 to 1.21.8 and 26.1
- Servers on NeoForge 1.20.5 no longer crash on startup
- Armour stands, item frames, and minecart chests in structures now come out right with Fabric on Minecraft 1.21.6 to 1.21.8
- Opening this mod's settings screen no longer crashes the game on Minecraft 1.21.6 to 1.21.8, with Fabric or NeoForge
- Nether structures set to stay out of liquid no longer generate out on the lava lake, so there are fewer of them in big lava areas.
- Flat rails in structures using this library no longer lie across the track when the structure spawns turned around (Minecraft 1.21.5 and older)
- Ships and other structures in the sea no longer sometimes fail to generate or get swapped for a different one (Minecraft 1.21 to 1.21.3 and 1.21.5 to 1.21.11)
- The world no longer freezes while generating some small structures
- When two mods replace the same vanilla structure, /locate, eyes of ender, explorer maps, advancements, and mob spawns now lead to a replacement that actually generates, whatever order the mods load in
- Eyes of ender now lead to the nearest stronghold when Integrated Stronghold is installed, even while Moog's Temples Reimagined isn't replacing the vanilla strongholds
- Structures that are meant to stay dry no longer fill with waterlogged stairs, slabs, and walls where they meet water on Minecraft 1.20 to 1.20.6, such as the stronghold from Moog's Temples Reimagined
- Underground structures that ask to be sealed off from the terrain now are on Minecraft 1.20 to 1.20.4 too, so they no longer fill with water from nearby caves, such as the stronghold from Moog's Temples Reimagined
- Basalt deltas and basalt columns next to Nether structures that keep them out no longer eat into the structure's edges with lava, magma, or basalt
- Armour and weapons on mobs from structure spawners now drop as rarely as the structure says on Minecraft 1.20 to 1.21.4, instead of 8.5% of the time
- A settings file with a mistake in it is no longer replaced with the default settings; it's left alone and a copy is kept beside it
- The settings file can no longer be left empty or cut short if the game closes while saving it
- Leaving a world no longer keeps that world's data in memory for the rest of the game
- Small structures that stay out of water now check the ground under their middle, so they no longer skip dry spots beside water or end up standing in it (in newly generated chunks)
- Explorer maps, eyes of ender, dolphins, and /locate no longer hang while searching for structures turned off in the settings
- Parts that sit on top of or hang under another part, such as roofs, upper floors, and the mobs placed in structures, now turn every way again on Minecraft 26.1 and 26.2 instead of always facing the same way
- Structures from datapacks that must include certain rooms now get up to 100 tries on every version, and the start room they place is the one their other rooms join onto, sitting on the ground beneath it
- Mirrored structure pieces no longer have other pieces attached to them backwards
- Structures that need the right biome all around them now check it at the height of the ground under the structure, the same on every Minecraft version, so a few near biome edges come out differently on 1.21 to 1.21.3 and 1.21.5 to 1.21.11
- Tooltips on this mod's settings screen are now shorter and no longer stretch across the whole screen
- The datapack list no longer shows this mod's datapack as incompatible on Minecraft 1.20.2 and newer
- The Structures tab of this mod's settings now says when changes take effect with Forge and NeoForge too, as it already did with Fabric
- Paintings in structures no longer end up one block too high or one block to the side, where they could overlap the painting next to them
- Armour stands and mobs in turned parts of structures now face the right way with Fabric, instead of the opposite way
- Tall Nether structures no longer break through the bedrock roof
- Structures that carve out the ground around them no longer leave holes in the Nether's bedrock roof
- Worlds can be created and opened again on Minecraft 26.3 alongside mods that still ship older loot tables, such as Alloyed
- A structure that another mod replaces no longer keeps other structures away from where it would have generated
- Support pillars under structures now only fill open space
- Replace presets you turned off no longer turn back on after their mod is left out for a launch
- The ground shaped around structures no longer stops in a sheer flat wall at chunk borders

---

## [3.4.2] - 2026-10-03

### Fixed
- Fixed the game crashing on startup with Forge on Minecraft 1.20 to 1.20.4
- Structures now blend into the terrain properly when YUNG's API is installed. Before, either this mod's or YUNG's terrain blending was switched off
- Fixed parts of structures ignoring their own terrain blending settings on Minecraft 1.20 to 1.20.6, such as mineshaft entrances getting boxed in

### Changed
- Fabric on Minecraft 1.20 to 1.20.4 now needs Fabric Loader 0.14.25 or newer

---

## [3.4.1] - 2026-10-02

### Fixed
- Eyes of ender and explorer maps now find Moog's structures even when another mod, like Integrated Stronghold, changes where they point
- Fixed the Forge version not loading on Minecraft 1.21

---

## [3.4.0] - 2026-09-28

### Added
- Regular jigsaw structures can now use enhanced terrain adaptation, not only Nether ones

### Changed
- The structure sliders now say how common structures are: 2x means about twice as many, 0.5x about half as many. Your existing settings carry over unchanged
- The Preview button now works on config rows that group several structures, opening a page with a tab for each one

### Fixed
- Fixed a crash when another mod, such as Lithostitched, wraps Moog's structures
- Spawners and other blocks in flooded structures, like the ocean temple, are no longer replaced by cracked stone bricks
- Chest minecarts now switch to the vanilla loot table too while a structure is standing in for a vanilla one
- Structures with deep tunnels no longer leave floating lumps of ground on the surface above them

---

## [3.3.1] - 2026-09-15

### Fixed
- The server no longer freezes when a structure places a wandering trader or villager whose trades include an explorer map, such as Moog's Voyager Structures' carts alongside Repurposed Structures. Trades are now rolled when the trader is first used instead of during world generation.

---

## [3.3.0] - 2026-09-14

### Added
- **Replacement fidelity**: a replaced vanilla structure's stand-in now counts as that structure wherever the game or other mods look for it, so a player loses nothing by turning a preset on. Each replacement in `replace_vanilla.json` can carry an optional `options` block; every option defaults to on.
  - `alias_lookups` - structure lookups for the vanilla id also match the replacement. Vanilla advancements (such as "A Terrible Fortress"), the nether-brick fortress spawn rule, and any mod asking "is this position inside a fortress?" keep working inside the replacement.
  - `inherit_spawn_overrides` - mobs that other mods add to the vanilla structure's spawn list also spawn in the replacement.
  - `redirect_locate` - `/locate`, explorer maps, dolphins, eyes of ender, and mod compasses searching for the vanilla structure find the replacement.
  - `mirror_tags` - structure tags that list the vanilla structure also include the replacement. Applies on the next `/reload` or world load after a preset changes.
- `advanced_random_spread` accepts an optional `when_replacing` block (`modid`, `vanilla_key`, `spacing`, `separation`) so a structure set can match the vanilla structure's density while its preset is on. Rarity multipliers still apply on top.

### Changed
- `/locate` on a replaced vanilla structure now finds the replacement when `redirect_locate` is on, instead of printing a message.

---

## [3.1.3] - 2026-09-03

### Fixed
- Fixed a world generation crash when a structure sets `burying_type` alongside only one of
  `min_y_allowed` / `max_y_allowed`. The absent bound is now ignored rather than throwing,
  matching how the surrounding y-allowance checks already behave. Packs that set both bounds
  are unaffected.

---

## [3.1.2] - 2026-08-19

### Fixed
- Fixed a possible crash during world generation or `/reload` when a structure with piece-count limits was being placed on several threads at once.
- Armour stands and other structure entity processors now generate correctly on every loader, not only Fabric.
- Structures containing item frames, glow item frames, paintings, or leash knots no
  longer spam "invalid position" errors into the log.
  - Applied automatically to any piece placed through one of MSL's pool element types
    (`versioned_single_pool_element`, `mirroring_single_pool_element`,
    `legacy_ocean_bottom_single_pool_element`).
  - Pieces that still use vanilla's `minecraft:single_pool_element` are unaffected and
    will keep logging. Moog's structures are moving onto the MSL element types over
    time, so these errors will thin out release by release.
  - A pack can opt a piece in early by adding
    `moogs_structures:hanging_entity_anchor_processor` to its processor list. This also
    covers modded entities that store a `TileX` anchor, not just the vanilla four.

---

## [3.1.1] - 2026-08-18

### Fixed
- The mod-list config button did nothing when Cloth Config was not installed. It now opens a short screen telling the player the in-game config screen requires Cloth Config.

---

## [3.1.0] - 2026-08-13

### Added
- **Replace-vanilla presets**: consumer mods declare replacement presets in `data/<namespace>/moogs_structures/replace_vanilla.json`; MSL aggregates them from every loaded mod into `config/moogs_structures.json` as per-preset on/off toggles, so adding a new replacement needs no lib update. The config re-reads on world load.
  - `vanilla_loot_swap_processor` - rewrites a container's loot table to a vanilla equivalent while its preset is enabled, so mods that inject into the vanilla loot table still fill the replacing structure's chests. No-op when the preset is off.
  - `DisableVanillaStructureMixin` - cancels generation of a replaced vanilla structure while its preset is enabled.
  - `/locate` on a replaced vanilla structure now reports which structure replaced it and points at the config instead of running the vanilla search.
  - `conditional_concentric_rings` structure placement - a concentric-rings placement whose ring count switches on a replacement preset (e.g. full density when replacing, a reduced density when coexisting). Extends the vanilla type so the special ring handling still applies.
- **In-game config screen**: an optional Cloth Config screen listing every mod's replacement presets as toggles, reached from Mod Menu on Fabric and the mod-list config button on Forge. Cloth Config (and Mod Menu on Fabric) are soft dependencies - absent them, the mod still runs without a screen.
- **Structure controls in the config screen** (a "Structures" tab): every loaded mod and datapack that ships structures placed by an MSL placement type (`advanced_random_spread` / `conditional_concentric_rings`) is listed automatically, grouped by mod, with no opt-in file required (rescanned on datapack reload). Each structure gets:
  - **Spacing multipliers** - a universal rarity slider plus per-mod and per-structure sliders that scale a structure's spacing/separation (effective = universal x per_mod x per_structure), applied by `advanced_random_spread` and read once per world load. The owning structure_set id is stamped onto each placement at world load, so a set needs no `spacing_key`/`structure_id` in its JSON for the slider and disable toggle to work.
  - **Disable** - a per-structure toggle that stops a structure from generating, enforced both by structure id at `tryGenerateStructure` and at the placement, so a disabled structure also stops reporting placement positions (no longer influencing neighbours' exclusion zones or computing concentric rings). `/locate` on a disabled structure reports it instead of searching.
  - **Preview** - a per-structure button opening the online structure preview via the vanilla confirm-link screen. The URL is built from an optional per-mod `mod_slug` and the running game version, so the link tracks whatever Minecraft version the pack is played on. A mod that sets no `mod_slug` shows the button disabled with a note.
- **Config auto-derivation**: a mod exposes its structures to these controls by declaring a single `mod_slug` line in its `structures` block (or nothing at all, for spacing and disable without previews) rather than hand-listing every structure. Display names, spacing keys, and preview paths are derived from each structure_set; an explicit `entries` array still overrides the derived rows.
- Config changes now also re-read on `/reload`, not only on world load (they still affect newly generated chunks only).
- **Config screen support links**: Discord and Ko-fi icon buttons in the top-right of the config screen, each with a close (×) that hides it for good.

### Fixed
- `msl_pieces_spawn_counts` per-piece spawn counts never applied: the reload listener was never registered, so the data was never loaded. It is now registered, and the per-piece max-count cache is cleared on reload so `/reload` updates it.
- `advanced_random_spread` could compute torn spacing/separation values under concurrent chunk generation (e.g. with C2ME), risking a divide-by-zero during worldgen or misplaced structures; the effective values are now read from a single immutable snapshot.
- `always_false` json condition returned true instead of false.

![structure_settings](https://pub-24a4e0e7ea8544a5b6f73c3a23512589.r2.dev/images/1e6791907ddb4befa6891dcf9e335ae5.png)

![replace_vanilla_config](https://pub-24a4e0e7ea8544a5b6f73c3a23512589.r2.dev/images/b3ae11317f2b45819bf8b002be2e4ff0.png)

---

## [3.0.3] - 2026-07-19

### Fixed
- worldgen crash on chunk generation when another mod's beardifier / density function mixin invalidates the enhanced-beardifier iterator between hasNext() and next(). fastutil returns a null slot instead of throwing, and computeDensity NPE'd on the next line. reported on 26.2 fabric with terralith installed (issue #12).

---

## [3.0.2] - 2026-07-12

### Fixed
- version-mapping fallback warnings are now silent by default; enable with `/moogs_structures debug on` to see them (issue #10).

## [3.0.1] - 2026-07-09

### Fixed
- worldgen hang from beardifier mixin method names colliding with yung's api. renamed the methods so both mods coexist.

## [3.0.0] - 2026-06-20

### Added
- **Structure processors:**
  - `pillar_processor` - extends a pillar up or down from a trigger block until it reaches solid ground, with an optional altitude-aware block-state randomizer. Recognises legacy vanilla block ids (e.g. `minecraft:chain` from before the 1.21.9 rename) and rewrites them to their renamed modern equivalents so older authored structures keep generating correctly.
  - `spawner_randomizing_processor` - sets a mob spawner's mob from an inline weighted entity list (no external dependency). Each weighted entry may carry an optional `nbt` field so spawners can ship pre-equipped or otherwise pre-configured mobs without an extra processor.
  - `trial_spawner_randomizing_processor` - writes a chosen trial-spawner configuration into placed trial spawners, with an optional ominous variant. Uses inline configs on MC 1.21 - 1.21.4 and references the vanilla `minecraft:trial_spawner` registry on 1.21.5+.
  - `vault_randomizing_processor` - assigns a loot table and key item to a placed vault, automatically picking the ominous variant for blocks with the ominous blockstate set.
  - `equip_armor_stand_processor` - equips armor stands from a weighted-random list of armor sets, with per-item enchantments and trims expressed in the vanilla item-component format.
  - `close_off_fluid_sources_processor`, `remove_floating_blocks_processor`, `random_replace_with_properties_processor`, `super_gravity_processor`, `flood_with_water_processor`.
- **Per-piece spawn counts** (`data/<namespace>/msl_pieces_spawn_counts/` and `..._additions/`): a datapack-driven cap on how many times each jigsaw piece may appear in a generated structure, so rare pieces stay rare without rebuilding the pool. The `_additions` variant lets downstream datapacks extend or override another mod's counts without forking the source file.
- **Entity processor framework** (`StructureEntityProcessor`): lets processors modify or equip entities as a structure is placed. On Fabric a mixin runs the entity processors during `StructureTemplate.placeEntities` (which vanilla never invokes the entity hook for); Forge/NeoForge use their native entity processing.
- **Enhanced terrain adaptation** (beardifier): carves or buries terrain around pieces, with a configurable vertical `band` to confine carving to matching-height rows.
- **Basalt & delta suppression**: prevents basalt columns and basalt deltas from generating within structure piece bounds (structure tags `no_basalt`, `no_delta`).
- **Nether jigsaw structures**: raised size cap to 128 pieces, added a `FIXED_HEIGHT` land search direction for structures that must place at a specific Y, and stricter `y_allowance` enforcement on final placement.
- **Debug command**: `/moogs_structures debug keepjigsaws on|off|status` keeps jigsaw blocks in placed structures so their name/target/pool can be inspected in-world.

### Fixed
- dependent mods (e.g. Moog's Nether Structures) failing to recognise this build as version 3.0.0.
- structures with enchanted armor on armor stands failing to load.

---

## 2.0.1 (2026-04-13)
- Updated to mc 26.1.2
- Ported build system from Architectury to Jared's MultiLoader template
