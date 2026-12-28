# World Tiers (`worldtiers`)

Runs on the server. It has no packets and no registry entries of its own, so a client without it can join. A world has one tier from 0 to 6. Certain bosses raise it, and a higher tier lets in more dangerous mobs and elites. Why it is built this way: `docs/progression-rework/COMBAT.md`, sections 3 to 6.

## Data
`gen/modules/96b_world_tiers.py` writes all of it to `data/worldtiers/worldtiers/`. Change the tables there, not the files. `/reload` reads them again.

| Folder | One file is | Fields |
|---|---|---|
| `tiers/0.json` to `6.json` | a tier | `name`, `line` (the text under the title), `deeds`: any one of these kills opens it. `last`: of a swarm, only the last one counts |
| `gates/` | mobs that are held back | `entities`, `min_tier`, `max_block_light` in the wild; `vanilla_rule`: also ask for ground and darkness, for mobs whose mod does not |
| `patrols/` | patrols another mod sends to players | `entities`, `first_day`, `share`: how many of them come at tier 0, 1, 2 and so on, 0 to 1. The other mod's own chance is rolled first |
| `guests/` | a mob that comes to new places | `entity`, `min_tier`, `weight`, `min`, `max`, `biomes`; if needed `structure`, `sky`, `escort`, `no_drops` |
| `elites/` | an elite | among others `name`, `base`, `min_tier`, `chance`, `biomes`, `health`, `hit`, `sign`, `moves`, `loot`; `trial`: only with the switch below. Times are in ticks |

`sign.shine` is `open` (the default) or `closed`: in which state the blocks on the elite shine. Beside these, the generator writes the elites' loot tables and one advancement for each tier, `worldtiers:tier_1` to `tier_6`.

## Commands
Everything but `status` needs operator rights.

| Command | Does |
|---|---|
| `/worldtiers` or `/worldtiers status` | the tier, and what opens the next one |
| `/worldtiers set <tier>` | sets it, up or down |
| `/worldtiers deed`, `deed add <deed>`, `deed remove <deed>` | shows, adds or forgets deeds. Forgetting one does not lower the tier |
| `/worldtiers check <mob> <pos>` | may this mob spawn there, and if not, why |
| `/worldtiers patrol <mob> <pos>` | sends a mob as a patrol, so the day and the tier decide whether it comes |
| `/worldtiers elite <name> <pos>` | calls an elite, also one on trial. With `check` behind it: may one come there, and if not, why |

## Config
`config/worldtiers-common.toml`

| Switch | Normal | Does |
|---|---|---|
| `deeds` | true | kills raise the tier. Off: only `/worldtiers set` does |
| `witness_distance` | 64 | a kill that no player struck still counts if one is this near |
| `hold_back_mobs` | true | the gates. Off: the light rule is off too |
| `light_rule` | true | the listed mobs need darkness in the wild |
| `new_mobs` | true | the guests |
| `title` | true | large letters and a sound at a new tier; the chat line always comes |
| `elites` | true | elites come at all |
| `trial_elites` | **false** | also those with `trial` in their file. None has it now |
| `elite_chance` | 1.0 | multiplies the chance of every elite |
| `undead_break_doors` | **false** | the 13 kinds of Undead Revamped that want to break doors may |

## Build and test
From `convergence-src`, with `PRISM_DATA` and `PACK_MODS` set as for the generator:

```bash
bash tools/build.sh worldtiers
bash worldtiers/test/run.sh <empty folder>
python worldtiers/test/boss_loot.py <the same folder>
```

| Test | Checks | Needs |
|---|---|---|
| `test/run.sh` | the rules in Java; then the generator, and whether its files fit the installed mods | no game |
| `test/boss_loot.py` | whether every boss surely gives what the Creative Blaze Cake and the Convergence Armor take | no game |
| `test/server_test.py` | commands, and that tier and deeds outlive a restart | a dedicated server |
| `nexustest`: `Tiers`, `Elites`, `TrialElites`, `EliteLooks` (pictures), `Doors`, `Bosses` | the rest, in a world | the game, see `nexustest/README.md` |

Copy the new jar to `minecraft/mods` **together with** new generator output: an old jar does not know new fields.
