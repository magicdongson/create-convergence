# Offgrid, Villages Unbound, Fight Club, Throwback and boss loot bags

The work of `BRIEF-2.md`. Owner: lead. Started 29 December 2026.

| Mod | File | Licence | Where it comes from | Decision |
|---|---|---|---|---|
| Offgrid | `offgrid-neoforge-2.0.0+1.21.1.jar` | all rights reserved | Modrinth | add, if the whole pack runs well with it |
| Fight Club | `fight_club-neoforge-1.21.1-1.1.2.jar` | all rights reserved | Modrinth | add |
| Villages Unbound | `villages-unbound-1.0.2.jar` | all rights reserved | Modrinth | add with changes, see below |
| Throwback | `throwback-beta1-neoforge-1.21.1.jar` (SHA-1 `b749e39d4a760911848d71df2bf40a3ddea1c96e`, 3142538 bytes) | not read yet | CurseForge, by hand only | add, after the audit of its file |

The jars are never committed. The first three go into `mods.lock.json`.
Throwback's author has switched off downloads outside CurseForge. The installer must not fetch it: it has to open or name the page, find the file the player saved, check the SHA-1 and move it in.

## Villages Unbound: what its files say

- 5 villages (cold ocean, old taiga, jungle, mushroom fields, Nether), 124 building parts, only vanilla blocks, own structure set with spacing 75 and separation 16.
- **Broken links:** 49 joints still point to `beyond_the_village:...`, the pack's old name, so those houses and streets never appear (39 of them in the jungle). `minecraft:village/jungle/villagers` does not exist either.
- **Too rich:** the Nether village holds a diamond block, 14 raw gold blocks and an enchanting table; chests use `stronghold_library`, `shipwreck_treasure` and one Nether fortress table.
- **To check in a world:** the Nether village starts at height 32, right above the lava sea; biomes of Tectonic and Nature's Spirit; distance to Nature's Spirit's own villages.

Decision: *integrate with modifications*. Our data pack adds the missing pools, swaps the rich blocks with a structure processor and gives the chests loot of the right age. The author's files stay as they are.

## Fight Club: what its files say

- New types longsword, spear and dagger, plus rules for sword, trident, mace and shield. Every number is a data file: `weapons/<material>/<type>.json`.
- Items of other mods join through `weapon_items/<mod>/*.json`, by item or tag. Farmer's Delight knives already count as daggers.
- It has its own support for Better Combat and Punchy. Each move can be switched off in its config.
- **To watch:** three systems now want to own a swing (Better Combat, Punchy with our `handfit`, Fight Club). It also changes vanilla rules: anvil limit, potion stacks and cooldown, zombies and skeletons with new weapons.
- It has no type for glaive, katana or hammer. Those three get their own moves from us; the mace can use its charge and hit streak.

## Offgrid: what its files say

- About 100 mixins into blocks, light, chunks, pistons, Create contraptions, Sable, Sodium and Flywheel. It names Create, Sable, Sodium and Iris as supported.
- Settings: `offsetting`, `detection`, `overlaying`, `max_overlays` (12), `blocklogging`, `layering`, `surface_attaching`, `any_face_paintings`.
- **To watch:** Terrain Slabs, FramedBlocks, Copycats and our `builderlinks`, `wrenchmore` and `shaderfixes` touch the same places.
- No gate in the progression: building stays free.

## Boss loot bags: design

A mod of our own, for every boss of every mod.

1. **Which bosses:** a data tag of entity types, with one optional file per boss for name, colour and extra rules. A new boss mod needs data only, no code.
2. **Who gets one:** every player who damaged the boss, also through pets, spells and projectiles. The record is saved with the boss, so it survives a restart.
3. **What is inside:** the killer's bag holds the boss's own drops as the game made them, after all other mods have changed them. Every other player in the fight gets their own roll of the same loot table.
4. **Protection:** only the owner can pick up and open it. It does not burn, explode, fall into the void or disappear with time.
5. **Player away or dead:** the bag waits in the world's save and is handed over at the next login.
6. **Drops that are not from loot tables** (dropped by code at death, or left as a chest or block) are found boss by boss and get a rule each. A drop we cannot catch stays as it is; nothing is ever deleted silently.

## Throwback: what its file says

The user brought the file on 29 December; SHA-1 as above. `throwback` 1.0.0, made with MCreator, licence "Not specified", so nothing of it may be copied into this repository. Needs Curios.

- **Size:** 119 blocks, about 290 items, 26 mobs, 3 bosses, 4 biomes (one only for tests), 45 accessories in 6 slots, 14 effects, 159 recipes.
- **Three classes, without a menu:** a class is what a player wears and wields. Fighter: melee. Mage: 17 wands, staffs and tomes that use its own mana. Ranger: slingshots, bows and guns with several kinds of ammunition. The numbers are attributes: `magic_damage`, `ranged_damage`, `max_mana`, `mana_cost`, `mana_regeneration_speed`, `use_time`, `critical_strike_chance`, `critical_strike_multiplier`, `lifesteal`.
- **Bosses:** Redstone Golem (also joins raids), Frightener (called with the Suspicious Looking Lamp), Hellmuncher (a worm). Health grows with the number of players and on hard; the same code changes the Wither and the Ender Dragon. Each already drops treasure bags, one per player within 128 blocks, whether they fought or not.
- **Gates:** `Portals` stops the Nether until the Frightener is dead, `EndPortalProgressionBlock` stops the End until the Hellmuncher is dead.
- **Far too common:** life crystal blocks grow in every Overworld biome (one chunk in three, two tries on every cave floor); a surface chest in one chunk of 25, an underground cabin in one of six, each with a sure accessory or weapon.
- **Reaches outside itself:** 15% of all zombies carry a Polish Handshake, 10% of skeletons a Sandman; changes to netherite armor; critical hits and armor shred on every hit; the time a mob cannot be hurt after a hit (`ImmunityFrameHandlerMixin`); surface rules of the Overworld (`NoiseGeneratorSettingsMixin`); the upper limit of health; every seventh or so event runs for every entity each tick.

## Throwback: the lead's decisions

1. **No locked portals.** Age I needs a trip to the Nether for its first blaze burner, and the pack leaves places open (`COMBAT.md` 3.6). Both gates go. The bosses become steps: Redstone Golem in Age II, Frightener in Age III (which has no real boss of its own), Hellmuncher in Age IV, before the End. Each gives something later work can use, never the only way.
2. **Classes for the whole game, no lock and no menu.** Every weapon of the pack counts as melee, ranged or magic, by tags. Throwback's ranged numbers then also count for the pack's bows, crossbows and guns, its magic numbers for Iron's Spells, Ars Nouveau and Thaumaturge, and its melee numbers for all melee weapons. Each class gets a line of armor or accessories in each age, from what is there already where possible. Anybody may mix.
3. **One mana.** Throwback's wands draw on the mana the other three magic mods share. Its own bar goes.
4. **Accessories:** six more slots on top of Curios, rings, belts and tool slots is too much power. Fewer slots, or slots that open with the ages; the strongest accessories late.
5. **Materials:** ruby becomes `betternether:nether_ruby`, ore, block, tools and armor go with it. Mahogany: Nature's Spirit's. Limestone: Create's, where the look allows. Bandage: Legendary Survival Overhaul's. Every other material gets a row in a table with a reason. Blood gold and fossils stay if they earn a place through Create machines.
6. **Life crystals are rare** and count against the same health limit as Legendary Survival Overhaul's hearts. The item shows that mod's heart container by pointing to its model.
7. **Chests are rare finds.** A few accessories move into fitting chests of other structures, by age, without making more loot in total.
8. **Bags:** our boss bags replace its three treasure bags; same contents, but only for those who fought.
9. **Vanilla mobs** keep their hands free, apart from a rare one.
10. **Install:** the file comes by hand for everybody. The installer explains it, opens the page, finds the file in Downloads, checks it, moves it in. The pack must refuse to start half-installed with a clear sentence, not a crash.

## First whole-pack game with Throwback (29 December)
Together with Fight Club, Offgrid and Villages Unbound: World2 82 of 82 checks, no crash. Models of the Eviscerator and Revolver fail to load and three more have warnings: with tbclass. Bats in two of its cave biomes sit in the wrong spawn list: with tbworld.

Seen on the way, older than this update: `dioramaframed` 0.1.0 (the map mod's add-on by another author) was made for an older Diorama, so its automatic choice of map layer indoors does not load. Its mixins are optional and nothing crashes. Look for a newer version at the next mod update.
