# Modpack audit, 23 December 2026

Checked for ways to get items, XP or currency from nothing, for skipped progression, and for risks on a server.
Paths are relative to the instance folder.

## Fixed

| Problem | How it worked | Fix |
|---|---|---|
| Obsidian from nothing | Create crushes obsidian to powder, Occultism's crystallizer made more obsidian from it than went in (x1.75 per round) | Recipe `occultism:crystallize/obsidian` switched off in `convergence-src/gen/modules/88_occultism.py` |
| Gold from nothing | Gilded Duskslate took one gold nugget for two blocks, and each block drops two to six nuggets | One Duskslate and one gold ingot now make one block (`convergence-src/gen/modules/86_polish.py`) |
| Books from nothing | A Deployer made a Book Stack from two books, the stack came apart into three | Deployer recipe switched off in `86_polish.py`; the crafting table recipe stays |
| Aurora crystals from nothing | Four shards make a crystal, and Fortune III dropped up to 16 | At most four shards per crystal (`betterend` loot table, written by `86_polish.py`) |
| Brass Terminal took items out of storage that was gone | For up to half a second after a vault was packed up or put on a contraption, the terminal still reached its old contents | The terminal rescans as soon as a storage block is removed, checks distance on every click, and drops what does not fit instead of losing it (`convergence-src/brassterminal`) |
| Block XP farm | Pistons wiped the "placed by a player" mark, so one block could be mined for XP again and again. Deployers earned XP as well | The mark moves with the block, and machines earn nothing (`convergence-src/blockxp`) |

## Progression fixed
- The Crushing Wheels quest came in the first tier and stood before Zinc and Wolfram, although the wheels take Mechanical Crafters from the second. It moved to the Brass chapter. The check found 23 more quests with the same fault; they now wait for the machine that makes their item.
- The Tiny Pickaxes are gone. A Mechanical Press makes the first Iron Pickaxe Head from four iron sheets.

## Needs your decision
1. **Budding amethyst.** At tier 4, Occultism turns a single amethyst cluster into a budding amethyst, which grows clusters for ever. It comes late, so it was left in.
2. **Pickpocketing.** `minecraft/config/backpacked.pickpocketing.toml` lets players take items from the backpack another player wears. Fine among friends; on an open server set `enabledPickpocketing = false`.
3. **Block XP and contraptions.** Blocks placed by a contraption or the Schematicannon carry no mark, so breaking them by hand gives XP. It is slow, because the blocks have to be paid for each time.
4. **Tesla Coil.** The pack turned this Immersive Engineering item off, but the Electrician villager still sells it.

## Checked, no problem found
- **Recipes:** `tools/dupe_check.py` follows all 14,739 recipes, breaking blocks with Fortune included, and finds no circle that ends with more than it began. Its `KNOWN` list holds the few circles that are deliberate, such as Thaumaturge's crucible, which costs essentia.
- **Quests:** rewards are XP only and no quest repeats. `tools/quest_flow.py` finds a source for every item asked for.
- **Loot:** no mob or chest table hands out creative items or large stacks of late metals.
- **Own mods:** Nexus Inventory (every action is checked by the server), Firebox (melts soft metals before the Nether, which is the plan), World Rules, Alloy Gear, Flavor Buffs.
- **Graves:** hoppers and the terminal cannot reach into them; only the owner can open one for 15 minutes.
- **Server settings:** Iron's spells do not break blocks, Trading Floor gives players no XP, fluids are only endless where Create's own list allows it.

## Not checked
- Villager and wandering trader prices were not calculated one by one.
- The terminal and Block XP fixes compile, but nobody has replayed the exploits in game.
- A dedicated server was not started with this version.
