# Handoff: check everything before this goes into `main`

Branch `convergence-next`, 2026-12-25. **Do not merge it into `main` until every box below is checked and the user says so.**
Do not trust the notes of earlier sessions: check each point again, in the game where it says so, and write what you saw next to the box.

## What is merged here
| Branch | What | Its own handoff |
|---|---|---|
| `jam-toast` | a toast for every jam; stockpots, jams and juices make three | `HANDOFF-jam-toast.md` |
| `legendary-monsters` | Legendary Monsters in recipes, progression and quests | `HANDOFF-legendary-monsters.md` |
| `quest-rewards` | new rewards for all quests, any order | `HANDOFF-quest-rewards.md` |
| `convergence-next` itself | 43 Essences, six per craft | `HANDOFF-convergence-next.md` |
| `main` up to f660472 | local rain wets and cools players | commit text |

Left out on purpose: `showcase` (the website, its own history), `wip-legendary-monsters` and `wip-quest-rewards` (old snapshots; the finished branches replace them).

## Set up
1. `git fetch && git switch convergence-next`. Set `PRISM_DATA` and `PACK_MODS` (mods folder of the played instance, read only).
2. `validate.py` needs this branch's jars: make a folder of links to the played mods with `minecraft/mods/*.jar` of this branch on top, and use that as `PACK_MODS`.
3. Test games: `run.py NAME TEST --all --without voxy --without hdr_mod`, and for each own jar `--without NAME.jar --jar PATH`. Write `.jar`: `--without nexus` also drops nexuslib and the game stops. `nexus` and `questitems` are replaced by the runner.
4. Batch tests into few launches. Stop only games you started.

## Checks
### Build
- [ ] Every own mod builds from source, and the jars in `minecraft/mods` match the sources (`tools/build.sh`; `convergence-1.0.0.jar` from `package.py`).
- [ ] `gen/run.py`, `validate.py`, `tools/quest_flow.py`, `gen_quests.py`, `tools/dupe_check.py`, all parts of `tools/pack_audit.py`. Known: three `MISSING LINK` lines (andesite, brass), tangled lines in `immersive`. Read the `DEAD END` lines one by one; nobody has.
- [ ] No recipe, loot table or tag error in the log of a full-pack start.

### Toast, jams, juices, stews
- [ ] Craft a toast from each jam; it has that jam's name, picture and effects. An old `jam_toast` becomes cherry.
- [ ] **Cook** a jam, a juice and a stew in a stockpot: three portions, and each takes one bottle or bowl. Never tried in game.
- [ ] Hand-made and mixer juices: three bottles in, three out. Golden apple ones still give one.
- [ ] Recipe viewer and quest texts show the same amounts.

### Essences
- [ ] Test word `teas` (128 checks). Then play: tooltips, badges, all pictures.
- [ ] Balance: level III for eight minutes, six per scrap, food effects two levels up. Try it with the best foods and against bosses.
- [ ] Every harmful one in survival: Harming, Blasting, Freezing, Mysterious Poison. None may kill a healthy player without a chance to react.
- [ ] Each base can be had in survival, above all Somnolence Extract, Bee Secreted Fluid, Arapholia and Mana Potion IV.
- [ ] Damage works on a server with PvP off.

### Legendary Monsters
- [ ] Everything under "Not tested" in its handoff. Its structures need a **new world**.
- [ ] Bosses can be found, fought and give their loot; recipes and quests use it; nothing skips a stage of the pack.

### Quests
- [ ] Test word `order` on the full pack (it passed with 8 mods only).
- [ ] Finish quests before the ones they depend on: they count, and every reward can be claimed once.
- [ ] Read the rewards of each chapter: they fit the stage, and none is a boss or gate item.
- [ ] Look at every chapter's layout, most of all Coffee & Infusions (38 new quests) and Legends.

### Rain
- [ ] Rain that falls in one place wets and cools a player standing in it, and nobody beside it.

### Together
- [ ] A dedicated server with this branch's jars and configs starts, and a client joins and plays.
- [ ] An existing world opens without missing items.

## Release, only after all that and the user's yes
Fetch, merge a moved `main` into this branch, check again, then fast-forward `main`. Update the jars, `minecraft/config/flavorbuffs-common.toml` and `minecraft/config/ftbquests` on the server and all clients together, with the server stopped.

## Traps
- **Never push the local `main` of `Convergence Inventory Test` (442d3cc).** It holds the old history with other people's packs.
- That folder also holds uncommitted work of someone else, and an old first try of the jam toast in `convergence-src/wildorchard`. This branch replaces that try.
- `gen_quests.py` and `quest_flow.py` redraw quest pictures and move the `immersive` chapter on this machine: restore `build-data/assets`, `mod_links.json` and `immersive.snbt`.
- FTB Quests rewrites its files in game: restore them before a commit.
