# Decisions: Mobs (brief 4)

Format and rules: `RULES.md`, "Decision log".

### MOBS-001: Mob fire is stopped where a fire block enters the world
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: While a mob, or something it fired or made, has its turn, no fire block is placed. Damage, burning creatures and all effects stay. Players, their pets and summons, dispensers, thunderstorms, lava and a fire that already burns are as before.
- Why: Fire is lit in at least ten places in six mods and the game itself (Cataclysm, Iron's Spells, ntgl, Ars Nouveau, Legendary Monsters, ghast and blaze). One question at the one door covers them all, and new mods too. `Blame` already knows whose turn it is.
- Instead of: `mobGriefing false` (also stops villagers, sheep, creepers and door breaking), `doFireTick false` (also stops real fires), a patch for each mod.
- Where: `worldrules/MobFire`, `MobFireMixin`; test `Mobs`, part `fire`
- To change it: `mob_fire.mobsIgniteBlocks = true` in `worldrules-common.toml`

### MOBS-002: Who counts as boss and who as miniboss
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: 42 bosses and 17 minibosses by entity tag, and every elite of World Tiers as a miniboss. Not in the lists: the dead clogger (comes out of the clogger), the body of the hellmuncher, guards and called helpers.
- Why: The starting point is what drops a boss bag or carries `c:bosses`. Creatures that stand several to a ruin or have no arena of their own are minibosses.
- Instead of: All mobs above some health: that also takes in ravagers and tamed animals.
- Where: `heralds/res/data/heralds/tags/entity_type/bosses.json`, `minibosses.json`
- To change it: the tags in a data pack, or `moreBosses`, `moreMinibosses`, `never` in `heralds-common.toml`

### MOBS-003: One message in a creature's life
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: What comes into the world is told of at once to everybody within 192 (boss) or 128 blocks (miniboss) in the same dimension. What waits in a ruin is told of when a player comes within 40 or 28 blocks. The word that it was told of is in the creature's own data. Several of a kind within 64 blocks and a minute are one message. Commands, spawn eggs, summons of a player and whatever a boss calls in its fight are silent.
- Why: Arena bosses are created with the land, long before anybody is near; a message then would be about something out of reach. The data survives a restart.
- Instead of: A message to the whole server: it would be noise for all others.
- Where: `heralds/Watch`
- To change it: `heralds-common.toml`, `announcements`

### MOBS-004: The message is a plate below the boss bars
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: One at a time, below Jade's box and the boss bars. A boss has a wide plate and large letters, a miniboss a small one. Compass point and distance follow the player, and an arrow shows where to turn.
- Why: Corners belong to the minimap, the info cards and the effects; the middle belongs to the fight.
- Instead of: A plate in a corner or in the middle of the screen, for the reasons above.
- Where: `heralds/client/Banner`
- To change it: `heralds-client.toml` or Mods, Heralds, Config

### MOBS-005: Marks on the map by shape as well as colour
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: A miniboss has four gold corners, a boss a full orange frame with a crown; both are larger and lie on top. A boss just outside the small map sits at its edge.
- Why: Diorama shows a boss that is no `Enemy` as a green, harmless animal. Its other colours (passive, neutral, hostile) are kept.
- Instead of: Colour alone, which Diorama already uses for passive, neutral and hostile.
- Where: `heralds/mixin/RadarMixin`
- To change it: `map` in `heralds-client.toml`

### MOBS-006: Bear armor in four tiers, wears out
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Hide 4, Iron 7, Steel 10, Netherite 13 armor. It wears by a quarter of each blow, is mended with its own material on the bear or an anvil, comes off with shears, is replaced by a click and drops on death. Only grown, tamed bears of one's own.
- Why: Between horse armor of the same metal and a full set of a player's. A bear fights in the first row, so armor without wear would be too good. The steps follow the pack's ages: plates, then Alloyed's forging as for steel horse armor, then the smithing template.
- Instead of: Polar bears too: they cannot be tamed in this pack. An `ArmorItem`: dispensers would put it on players.
- Where: `beararmor`
- To change it: numbers in `beararmor/BearArmor.java`, recipes in `beararmor/res/data/beararmor/recipe`

### MOBS-007: The lantern on the belt is Immersive Lanterns, the light is ours
- Date, status: 2026-12-30, Active
- Decided by: lead (try the mod first), this agent (the rest)
- Choice: Immersive Lanterns 2.0.3 with TxniLib 2.1.0, unchanged. It hangs the lantern on the belt slot the pack already has. Its light goes through the list that Thaumaturge keeps for a Nitor in the hand. With a shader the player's own vanilla lantern is lit by the shader alone.
- Why: The mod gives light only through a dynamic light mod, and the pack has none. Thaumaturge's way works with and without a shader and never reaches the server, so monsters spawn as before and torches keep their use.
- Instead of: Another dynamic light mod (a download, and a second system beside Thaumaturge's); a light block that follows the player (changes the world and spawning).
- Where: `worldrules/client/LanternLight`, `LanternLightMixin`
- To change it: `lanterns.light` in `worldrules-client.toml`

### MOBS-008: Mobs without a face are photographed for the map
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: A mob that has neither one of Diorama's icons nor a model Diorama can cut a face from is drawn once, off screen, when it first comes on the map: head and shoulders in 16 by 16 pixels. One a tick, about a thousandth of a second each. What shows nothing keeps its dot.
- Why: 96 of 428 mobs were bare dots, among them most of the bosses made with GeckoLib. A photograph looks like the mob does in the player's own resource packs and needs no art for each.
- Instead of: 96 drawn icons: they would have to be redrawn with each mod and pack. Other authors' textures cut up and shipped: their licences.
- Where: `heralds/client/Portraits`
- To change it: `portraits` in `heralds-client.toml`

### MOBS-009: Which lanterns of other mods go on the belt
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: By tag `curios:belt`: Amber Lamp, Spirit Lantern, Subterrous' Redstone Lantern and the 17 paper lanterns of Nature's Spirit. The light on the belt is that of the block.
- Why: They are lantern blocks and hang from their top as the mod draws them.
- Instead of: FramedBlocks' lantern: its look sits in data that is lost on the belt.
- Where: `worldrules/res/data/curios/tags/item/belt.json`
- To change it: the same file

### MOBS-010: World Rules starts without TreeChop
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: The part for bare branches is only loaded when TreeChop is there.
- Why: Without the mod the game stopped at the start. Nothing changes in the pack; only small test sets were hit.
- Instead of: TreeChop as a required mod: World Rules needs it for this one part only.
- Where: `worldrules/WorldRules.java`
- To change it: the check for `treechop` in `WorldRules.java`

### MOBS-011: With a shader, lanterns on the belt are passed off as lanterns it knows
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Eclipse lights what is near from a list of block and item names and hardly looks at the game's own light. A worn lantern of another mod is told to it as the game's lantern (light 12 and up) or soul lantern (below). A lantern on another player's hip is told to it as a shining thing.
- Why: Without it a modded lantern left the screen as dark as none (2.6 against 2.5 of 255 on the ground), though the game's light had risen.
- Instead of: Lines in the shader pack's own files: they would be lost with each update of the shader.
- Where: `worldrules/client/LanternLight`, `LanternHeldMixin`, `LanternDrawnMixin`
- To change it: `lanterns.light` in `worldrules-client.toml`

### MOBS-012: The colour of a neutral mob follows what it does
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: On the map a neutral mob that attacks is shown as hostile, a tamed one as harmless.
- Why: Diorama goes by the class only: a wolf of one's own and one that bites looked alike.
- Instead of: The colour by class alone, as Diorama does it.
- Where: `heralds/mixin/RadarMixin`
- To change it: `map` in `heralds-client.toml`
