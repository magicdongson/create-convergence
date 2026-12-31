# Finding things: item search, drops in EMI, mob spawns

Sections 3, 4 and 28 of brief 4. Decisions: `decisions/v6-find.md`.

## 1. Categories and search
A client mod of ours, `finder`, adds what a word means to EMI's search box; a word with a meaning finds what it means and
names with a word that begins so ("ore" no longer finds "core"), any other word goes the way EMI always took. Text with EMI's signs
(`@mod`, `#tag`, `-not`, `|`, quotes) goes to EMI untouched. The words are matched longest first, so "armor ingredients" is not "armor".

**How an item gets its categories** (`convergence-src/finder/categories.py`, one rule list per category; an item may be in many):
1. item tags (`#c:`, `#minecraft:`, `#curios:` and the mods' own);
2. the class of the item or block, its food component, its equipment slot, light, whether it fills its place;
3. Better Combat's kind for weapons: the pack gives every weapon one, so types are right without reading names;
4. EMI Loot's pages for "Mob drops" and "Boss drops", the quest book for "Quest items";
5. an id pattern, only for items a mod marks in no other way;
6. "Miscellaneous" is what no other rule takes.
A datapack corrects single items with the tags `convergence:finder/<group>` and `convergence:finder/not_<group>`.
Bosses are the tag `convergence:bosses` (the bosses with a treasure bag). What makes its target bleed is
`convergence:mechanic/bleeding`: a mod with such a weapon adds it there.

**Words that work:** the 26 categories and their synonyms; weapon and armor types; materials ("brass" is ingot, plate, tools of it and
the Create parts made with it); "X ingredients", "made with X"; a mob or boss ("the leviathan", "leviathan drops", "dropped by blaze");
mod names; purposes (light, fuel, transport, dye, explosives); "bleeding".
A place in a recipe that takes more than six things ("any glass") counts as its first one for "X ingredients".

Inventory of every item: `v6-find-categories.tsv` (id, name, categories, types). Counts per category are at the end of this file.

## 2. Drops in EMI
EMI Loot 0.7.10 reads loot tables only. It cannot see NeoForge's loot modifiers, drops made in code, or the elites of World Tiers.
`gen/modules/99zzz_find.py` writes those as `direct_drops` tables, which EMI Loot shows and the game never rolls. Sources: the installed
loot modifiers, and the list `CODE` read from the mods' classes. EMI Loot ships such files for 15 vanilla mobs; ours keep their lines.
Extra pages: the nine elites, the ominous Dead King and Tyros, the Hierophant's Reliquary, the four Sachels of Throwback. They are loot tables
`chests/<name>` that nothing in the game rolls; as `direct_drops` EMI Loot would list everything on them twice.
The 13 empty "block drops" pages EMI Loot makes for blocks that drop nothing are filtered out.


## 3. Where else things come from
Each EMI entry was compared with the recipes the game knows and with the items that have no page (part `sources` of the test):
- Recipes: every kind that makes an item has a tab in EMI, except the 39 trades of **Archie** (Eternal Creations): they had none. The
  finder now shows them, with the advancement that opens a trade. Kinds without a tab make no item (fuels, fertilizers, ore veins).
- **Notes** (EMI's information pages, `finder/info.py`): things caught in a net or a bucket, laid, brushed, sheared, brewed by mistake, traded or broken off a boss
  in the fight. Read from the mods' code.
- Ores, geodes, digging, fishing, villagers: EMI Ores, EMI Loot and Trading Floor have them already; nothing is doubled.

## 4. Mob spawns
`tools/spawn_audit.py` reads every spawn list, rule and loot source from the jars; the test part `spawns` builds dry, wet, lit and dark places in
four dimensions and asks the game's own spawner for each mob in a biome's list. Whatever waits for a world tier or a boss is opened first.

**Broken, and repaired** (`worldtiers`, `SpawnFix.java`; how often they come stays their mods' number):

| Mob | Cause | Correction |
|---|---|---|
| Bigsucker (`undead_revamp2:bigsucker`) | Its rule asks that the *surface* lies below y 5, which no Overworld place fulfils. | It spawns below y 5 at light 7 or less, in the Overworld, as the rule means. |
| Whale (`naturalist:whale`) | Wants three blocks of water above, and as a land animal also daylight where it stands. Below the third block of water it is too dark. | The light is no longer asked in water; its own rule and room for its body still count. |
| Giant Isopod (`naturalist:giant_isopod`) | Lives on the sea floor and wants daylight there, so never in deep oceans, which are its biomes. | The same. |
| Silk Moth (`betterend:silk_moth`) | Wants daylight as a land animal does; the End has none. BetterEnd excuses its dragonfly from this, not the moth. | The light is no longer asked. |
| Amethyst Crab (`cataclysm:amethyst_crab`) | May only appear in water, but refuses any place with a liquid, as every monster of the game does. | The liquid is no longer asked. Its one-in-20 roll, the light and its world tier stay. |

**Not in the wild on purpose** (left as they are):

| Mob | Why |
|---|---|
| Crimson and Warped Pigron, Piglin Savage | wait for the Hellmuncher's defeat (Throwback) |
| Coral Golem | waits for the Leviathan's first defeat, then one in 70 (Cataclysm) |
| Necromancer, Amethyst Crab, Deeplings and others | wait for their world tier (`96_spawns.py`) |
| Redstone Golem | fifth raid wave |
| Neocrorines | only near the Chiseled Dripstone Pillar of its dungeon |
| Taintacle | only on tainted ground |
| Tarpan, Giganteus and Przewalski horses | weight 0 in the mod's own breed files |
| Cataclysm's and Legendary Monsters' bosses | altars and structures |
| Crimson cult, Illificer, Fusilier, Commando, Bulwark | patrols and raids |
| Eldritch mobs of Thaumaturge | portals, labyrinth, warp |
| Wan's Ancient Beasts, Skeloraptor | eggs from archaeology |
| Ghosts of the graves, Foodgeist, Obliterator, zebras | their mods' own spawners |

**Never finished by their authors** (no rule, no biome, no loot; only an egg): The Lurker (`undead_revamp2:thelurker`), Nameless Sorcerer,
Octohost and Onyx (Cataclysm), Mossy Golem, Fatal Mortar and Spike Bug (Legendary Monsters). Not brought into the world.

## 5. Results in the whole pack
12289 items, every one in at least one category (an item may be in several). Of the 850 in "misc", 429 are spawn eggs.

| Category | Items |
|---|---|
| accessories | 130 |
| ammunition | 65 |
| armor | 408 |
| boss_drops | 249 |
| building_blocks | 3885 |
| consumables | 58 |
| cooking_ingredients | 304 |
| create_components | 378 |
| decoration | 1990 |
| farming | 116 |
| food | 966 |
| gems | 79 |
| machinery | 512 |
| magic | 1775 |
| mechanical_components | 421 |
| metals | 175 |
| misc | 956 |
| mob_drops | 647 |
| ores_raw | 120 |
| plants | 417 |
| quest_items | 857 |
| spellbooks | 50 |
| storage | 287 |
| tools | 542 |
| wands_staffs | 24 |
| weapons | 336 |

Searches: 43 words and phrases, all right, 16 to 63 ms each. "ore" 135 items (it was 1484), "spellbook" 50 (829), "seeds" 52, "bleeding" 6 without the claws of v6-blades.
Mobs: 195 in the spawn lists; each came or waits by design. 554 killed 40 times each; EMI hides something of 30:
28 of Icy's donkeys, mules and undead horses, which have no page at all (open: leather, bones or rotten flesh; the cause is not checked),
the target dummy, and Thaumaturge's golem, which gives back what the player built it from.
