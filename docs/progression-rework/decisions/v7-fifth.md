# Decisions: the fifth brief

### FIFTH-001: Six augments get a new job, fourteen stay
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Giant becomes Ballast, Savestate Wellspring, Wastebin Cinderbin; Switchup, Farmhand and Gutquench do more. The ids stay, so augments that are already picked carry over.
- Why: Giant only made the picture bigger. Graves keep the experience already, so Savestate saved nothing. Wastebin threw things on the ground, where Funnelling picked them up again. The other three did a bit of what a second tool, a sickle or a full belly does.
- Instead of: all new augments, or recipes for them: they are picked in bays, nothing in Backpacked reads a recipe.
- Where: `packpolish`: `MoreAugments.java`, `mixin/augmented`, `mixin/backpacked`, `res/assets/augmented/lang`, `res/assets/backpacked/lang`
- To change it: the numbers at the top of `MoreAugments.java`; the texts name the same numbers

### FIFTH-002: What an augment gives grows with the open bays
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Ballast and Wellspring count the open augment bays of the backpack: 10% knockback resistance, 0.5 toughness and -2% speed each; 50 mana each.
- Why: Bays are opened bit by bit, so an early backpack gives little and a late one much, without a second kind of progress.
- Instead of: one fixed number from the start.
- Where: `MoreAugments.java`
- To change it: the same place

### FIFTH-003: The chain is only a picture
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: A locked slot or bay wears a chain. When it opens, the chain shakes, breaks and falls, while the slot can already be used.
- Why: The brief wants no wait. It is drawn in the player's game from the slot's own state, so the server knows nothing of it.
- Instead of: a lock that opens after the animation.
- Where: `nexus`: `client/Chains.java`, `mixin/PackLocksMixin`, `mixin/PackBayLocksMixin`; pictures from `tools/lock_art.py`
- To change it: `Chains.java`

### FIFTH-004: Iron's bar follows Jade's box
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: The bar of summons and recasts stands under the box Jade is drawing in this moment; without a box where Iron puts it, below a boss bar.
- Why: Both are at the top in the middle, and the box changes its height with what it shows.
- Instead of: a fixed distance.
- Where: `heralds`: `client/SummonBar.java`, `mixin/RecastOverlayMixin`
- To change it: the setting in Mods > Heralds

### FIFTH-005: Workstations are painted, not rebuilt
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Nexus paints its panel, slots and buttons over the background of the screens in `stationScreens`. Slots, buttons and progress stay the mod's own.
- Why: Then nothing can break in how a station works, and a screen that does not fit is taken off the list with one line.
- Instead of: new screens for each station.
- Where: `nexus`: `client/Stations.java`, `mixin/StationGraphicsMixin`, `mixin/StationScreenMixin`
- To change it: `stationScreens` in the settings of Nexus

### FIFTH-006: The transmogrification table keeps its own look
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Not in the list of painted stations.
- Why: Its window has a shape of its own; painted over it looked worse.
- Instead of: a special case for one block.
- Where: `ClientConfig.java` in `nexus`
- To change it: add it to `stationScreens`

### FIFTH-007: Pets are spared by spells only
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: A spell, its projectile, its field and its blast do not hurt an animal or summon that belongs to the caster. A sword or an arrow does.
- Why: That is what was asked for. Friendly fire with weapons is how somebody gets rid of an animal.
- Instead of: no damage from the owner at all.
- Where: `worldrules`: `OwnSpells.java`, tag `worldrules:damage_type/spells`
- To change it: the tag

### FIFTH-008: Cloggers dig themselves in
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: About once in 60 minutes of play, for the whole world and not for each player, one hidden Clogger appears in the Overworld: 40 to 96 blocks from a player, on natural ground without lamps, not beside chests, machines, beds or in a village, not within 160 blocks of another, and only while the game's limit for monsters has room.
- Why: Undead Revamped places it in new land only, one in 700 chunks. Voxy World Gen makes the land early, so an explored world had none left.
- Instead of: natural spawning by biome: it would fill the monster cap and appear beside houses.
- Where: `worldtiers`: `Mounds.java`
- To change it: `clogger_minutes` in the settings of World Tiers

### FIFTH-009: Boss waypoints are kept by the server
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: The server keeps the list of bosses that are about in the world's data. Each player who was told has a waypoint; it goes when the boss is dead or gone. Diorama does not save it.
- Why: Then a restart, a change of dimension or a second player cannot leave a dead waypoint behind.
- Instead of: writing it into Diorama's own waypoints.
- Where: `heralds`: `Hunt.java`, `client/Spots.java`
- To change it: `Config.java` there

### FIFTH-010: Wolfram mines mithril by one block tag
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: `worldrules:wolfram_mines_too` names mithril ore and its deepslate form. The tier of wolfram stays.
- Why: A higher tier would open everything else that needs netherite.
- Instead of: tier netherite; a tag change in Iron's Spells.
- Where: `worldrules`: `MiningPower.java`, `data/worldrules/tags/block`
- To change it: the tag

### FIFTH-011: Mining power is a number from 1 to 5
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Wood 1, stone 2, iron 3, diamond 4, netherite 5, read from the tags that say which tool gets nothing.
- Why: No list to keep: a new mod's tools and ores are right by themselves.
- Instead of: the names of the tiers alone; a list.
- Where: `MiningPower.java`, `compat/JadeMining.java`
- To change it: there

### FIFTH-012: Alloying is a mixing recipe the Basin does alone
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Six recipes in `convergence:alloying`. A heated Basin does them without a Mixer when all their inputs are in `firebox:molten_metals`; Create's own code does the step.
- Why: Create stops at the first recipe that fits what was poured first. Using its own matching keeps heat, filter, amounts and room for the result.
- Instead of: a recipe type of our own; a hidden mixer.
- Where: `firebox`: `Alloying.java`, `mixin/BasinAlloyMixin`; `gen/modules/85h_alloying.py`
- To change it: the recipes there; the tag decides which metals count

### FIFTH-013: Food is a few plain boxes
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: A bowl, plate, bottle, cup, lump or loaf is made of up to six boxes, covered with pieces of the food's own picture. In slots food is flat unless a player wants it otherwise.
- Why: The bodies turned from the picture had hundreds of faces and looked torn. A flat picture is easier to read in a slot.
- Instead of: hand-made models: more than 900 foods, and the pictures may not be shipped.
- Where: `mealtime`: `Boxes.java`, `Forms.java`, `food_forms.json`
- To change it: `food_forms.json`; the setting food_models

### FIFTH-014: The 3D pack is made with the same boxes
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Convergence Voxel Items gives ingots, gems, buckets, books and bottles a form and everything else one even thickness. Tools and Utilities was only looked at in its pictures on Modrinth.
- Why: No picture or model of others is used, and it fits Ashen and any other pack.
- Instead of: hand-made models after its example.
- Where: `minecraft/resourcepacks/Convergence Voxel Items`, `mealtime`: `Boxes.java`
- To change it: `voxel_items.json` in the pack

### FIFTH-015: Weather with other shader packs is drawn over the finished picture
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: For every shader pack but Eclipse Convergence, `shaderfixes` draws the haze of Atmospherics and the dusk of an eclipse after the pack, and sky events last onto the sky. The dark moon comes last of all, wherever its ring of light is.
- Why: Complementary makes its own sky and fog and drops what others drew before. It may only be shipped unchanged.
- Instead of: a changed Complementary; events off.
- Where: `shaderfixes`: `LateHaze.java`, `LateDraws.java`, `mixin/AtmosphericsLateSkyMixin`
- To change it: Mods > Shader Fixes

### FIFTH-016: Voxy SeedGen draws only what lies beyond
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Voxy World Gen V2 stays as it is, 64 chunks wide. SeedGen draws from there to 256 chunks and leaves out every chunk that exists. `realChunks` is off.
- Why: Diorama reads chunks. Those come from Voxy World Gen; SeedGen writes pictures for Voxy only.
- Instead of: SeedGen alone: then Diorama and the server's sharing would get nothing. `realChunks` on: two mods would make the same chunks.
- Where: `minecraft/config/voxyseedgen.json`, `mods.lock.json`
- To change it: `fillRadius` there

### FIFTH-017: The server keeps its seed to itself
- Date, status: 2026-12-31, Replaced by FIFTH-019
- Decided by: this agent
- Choice: `shareSeedWithClients` stays false, so SeedGen draws nothing on the server.
- Why: Whoever has the seed can find every ore and structure.
- Instead of: sharing it.
- Where: SeedGen's default, nothing of ours
- To change it: `config/voxyseedgen-server.json` on the server

### FIFTH-018: Missing blast pictures are drawn by us
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: `annihilation_geyser_0` to `6`, `black_hole_5`, `citrine_glow` and the smoke of Archie's Dinos are named by their mods and not in their jars. Our own pictures are in the pack Convergence Fixes.
- Why: Without them the game shows purple and black squares.
- Instead of: leaving the particles out.
- Where: `tools/boom_art.py`, `minecraft/resourcepacks/Convergence Fixes`
- To change it: `boom_art.py`

### FIFTH-019: The server shares its seed for the far land
- Date, status: 2026-12-31, Active
- Decided by: Christopher
- Choice: `shareSeedWithClients` is on. `worldrules` lets SeedGen accept that the ground rules differ, and only the Overworld is drawn on a server.
- Why: Christopher does not mind that players' PCs get the seed. SeedGen refused this pack, because Lithostitched, Blueprint and WorldWeaver add ground rules while a server starts; shape and biomes are the same.
- Instead of: far land only in single player. A hook in SeedGen's `SeedSharing` on the server: it stopped the server when a player left.
- Where: `minecraft/config/voxyseedgen-server.json`; `worldrules`: `SeedPrint.java`, `mixin/SeedPrintMixin`, `mixin/client/SeedWorldMixin`
- To change it: `shareSeedWithClients` in that file on the server

### FIFTH-020: StructBlend as the Fabric file, for all structures
- Date, status: 2026-12-31, Active
- Decided by: agent
- Choice: StructBlend 1.1.1 for Fabric runs through Connector, with no structure left out. `worldrules` mends the one thing that breaks.
- Why: No NeoForge file for 1.21.1 was found. Structures keep their places, and the ground fits them better.
- Instead of: leaving it out, or writing our own.
- Where: `mods.lock.json`, `minecraft/config/structblend-common.toml`, `worldrules`: `mixin/StructBlendNamesMixin`
- To change it: `excludedStructures` in `structblend-common.toml`, on the server
