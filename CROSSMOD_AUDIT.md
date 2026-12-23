# Cross-mod compatibility audit: Create, Ars Nouveau, Thaumaturge, Iron's Spells, L_Ender's Cataclysm

Date: 2026-12-22. Scope: Minecraft 1.21.1, NeoForge only. **Nothing has been downloaded or changed for this audit.**

## Method
- **Installed mods:** read from `minecraft/mods/` and from each jar's own `neoforge.mods.toml`.
- **Generator:** read `convergence-src/gen/modules/`.
- **Upstream:** the Modrinth API (`/v2/project`, `/v2/project/<slug>/version`, filtered to game version 1.21.1 **and** loader `neoforge`) and api.cfwidget.com for CurseForge.
- **Cross-mod recipe count:** a scan of every mod jar plus `build-data` found which recipe types already use each mod's items.

"Verified" means the API returned a 1.21.1 NeoForge file. A feature listed under "what it does" comes from the jar itself (installed mods) or from the project page (not installed). Project pages were not tested in game.

## 0. Base mods: all current
| Mod | Installed | Latest 1.21.1 NeoForge | Source |
|---|---|---|---|
| Create | 6.0.10 | 6.0.10 (2026-04-21) | [Modrinth](https://modrinth.com/mod/create) |
| Ars Nouveau | 5.14.0 | 5.14.0 (2026-11-30) | [Modrinth](https://modrinth.com/mod/ars-nouveau) |
| Iron's Spells 'n Spellbooks | 3.16.5 | 3.16.5 (2026-12-19) | [Modrinth](https://modrinth.com/mod/irons-spells-n-spellbooks), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks) |
| L_Ender's Cataclysm | 3.33 | 3.33 (2026-09-20) | [Modrinth](https://modrinth.com/mod/l_enders-cataclysm) |
| Thaumaturge (Leclowndu93150 and others) | 1.1.1 | **not verified**: not on Modrinth, and cfwidget found no slug for it | CurseForge (page not found through the API) |

Thaumaturge needs Lithostitched ≥1.8.0 and Curios ≥9.0.0; Jade, Dynamic Trees and Sable are optional (from the jar). Thaumaturgic Brewing, an addon, asks for Thaumaturge ≥1.1.0, so 1.1.1 is at least that new.

## 1. Every compat project found
### Already installed (dedicated integrations)
| Project | Links | Installed / latest | Needs (from the jar) | What it does (from the jar) |
|---|---|---|---|---|
| **Create: Thaumaturgy** (wenderXD) | [ModpackIndex listing](https://www.modpackindex.com/mod/220045/create-thaumaturgy) (no Modrinth project, no CurseForge slug found) | 1.0.0 / not verifiable | NeoForge ≥21.1.219, Create [6.0.10,6.1), Thaumaturge ≥1.0.12; optional `deployer` (Create: Deployer API) and `trading_floor` | About 190 blocks: essentia tubes (encased, dense, smart), Essentia Pump, Dense Buffer/Valve, Warded Tank/Spout/Drain, Essentia Packager and Gauge (only with Deployer API), Infusion Trigger, Arcane Assembler, Drafting Table, Infusion Frogport, Ignis Burner, Thaumic Turbine, Infernal Crusher, Pressure Crucible, Vis Still, Primal Distiller, Steam Alembic, Node Dynamo, golem seals for Create logistics, Pech Trading Depot (only with Trading Floor). 247 recipes (50 arcane workbench, 12 infusion, 6 crucible, 14 crushing, sequenced assembly, and more). 101 research entries in its own category. Each recipe family can be turned off in `create_thaumaturgy-common.toml` (all are on), and recipes can check the condition `create_thaumaturgy:feature`. |
| **Create: Wizardry** (TTZPlayz) | [Modrinth](https://modrinth.com/mod/create-wizardry), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/create-wizardry) | 0.5.1-pre1 / 0.5.1-pre1 (2026-06-28, beta) | Create `[6.0.6, 6.0.10]`, Iron's `[3.15.0, 3.17.0)`, irons_lib, GeckoLib, playeranimator | Arcane pipes and pump, Mana Siphon, Channeler, Blaze Caster. 194 Create recipes for Iron's items: 67 sequenced assembly, 43 deploying, 43 filling, 42 mixing, 19 emptying. **Iron's 3.17 will fall outside its range**, so hold Iron's at 3.16.x until Wizardry updates. |
| **Ars Creo** | [Modrinth](https://modrinth.com/mod/ars-creo), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ars-creo) | 5.4.0 / 5.4.0 (2026-05-24) | Ars ≥5.0, Create ≥6.0.9 | Starbuncle Wheel, a rotation source (config: speed 16/24, 16 SU), plus Create-side behaviour coded in the mod. Only one data recipe. |
| **Ars 'n Spells** (otectus) | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ars-n-spells), [Modrinth](https://modrinth.com/mod/ars-n-spells) (stale at 3.3.5), [GitHub](https://github.com/otectus/ars-n-spells) | 3.5.1 / 3.5.1 on CurseForge (2026-12-20) | Ars [5.13,6.0); Iron's optional | Shared mana pool (mode `iss_primary`), spell-power affinity, five rituals and the Spell Loom, which puts an Ars spell onto an Iron's scroll. **It touches combat:** resonance allows up to 5× damage (`max_damage_multiplier = 5.0`). That is the existing config, flagged only; this audit changes no combat. |
| Create: Enchantment Industry | [Modrinth](https://modrinth.com/mod/create-enchantment-industry) | 2.5.4b / 2.5.4b | Create, Create: Dragons Plus | Grinding recipes use 2 Ars items; it doesn't link the five mods. |
| Cataclysm: Spellbooks | [Modrinth](https://modrinth.com/mod/cataclysm-spellbooks), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/cataclysm-spellbooks) | 1.1.15 **disabled** / 1.1.15 (2026-10-26, beta) | Cataclysm, Iron's, AzureLib, Ace's Spell Utils | Spells, gear and combat content. Out of scope (no combat); **keep it disabled.** |

### Not installed: checked candidates
| Project | Links | 1.21.1 NeoForge? | Latest | Needs | Verdict (see §5) |
|---|---|---|---|---|---|
| **Create: Deployer API** | [Modrinth](https://modrinth.com/mod/deployer), [GitHub](https://github.com/LIUKRAST/Deployer) | yes | 1.3.0 (2026-12-18), maintained | Create | **Recommend.** It turns on Create: Thaumaturgy's Essentia Packager and Gauge, so essentia joins Create's stock network. Library only; adds nothing by itself. |
| **Create: Trading Floor** | [Modrinth](https://modrinth.com/mod/create-trading-floor) | yes | 3.0.16 (2026-02-14) | Create | Optional. Turns on the Pech Trading Depot, and also adds automated villager trading pack-wide. Villager trades are not yet audited for exploits (HANDOFF). |
| **Create: Ars Compat** (Kebolder) | [Modrinth](https://modrinth.com/mod/create-ars-noua), [GitHub](https://github.com/Kebolder/createarscompat) | yes | 1.0.1 (2026-06-30) | Create, Ars | **Recommend.** The Mechanical Arm can use the Arcane Pedestal and Platform, which automates the Enchanting Apparatus. Tiny mod, source is public. |
| **Create Ars Nouveau** ("Create Ars Compact", jar `createarscompact`) | [Modrinth](https://modrinth.com/mod/create-ars-nouveau) | yes | 1.20.6 (2026-08-10), no deps declared | (Create, Ars implied) | Optional. Its Sorcerer Blaze Burner runs on Source to heat basins and boilers. It mirrors Create: Thaumaturgy's Ignis Burner (essentia to heat), so each mod keeps its own fuel. 17k downloads; no source link. Read the jar before installing. |
| Create: Ars Nouveau Compat | [Modrinth](https://modrinth.com/mod/create-ars-nouveau-compat) | yes | 1.1 (2026-07-26) | **create-compat-core** (a library) | Reject. It is recipes only plus a library; the generator can write the same recipes with no extra mod. |
| Cataclysm x Create Integration | [Modrinth](https://modrinth.com/mod/cataclysm_create) | yes | 2026-09-03 | none listed | Reject. It duplicates `60_boss_eyes` (eyes are already Mechanical Crafted) and `80_machine_routing`, and says its goal is to make gear "significantly cheaper". |
| NeoCreate: Cataclysm (unofficial port) | [Modrinth](https://modrinth.com/mod/neocreate-cataclysm) | yes | 0.1.0 (2026-06-09) | none listed | Reject. Its Creative Blaze Cake recipe fights the pack's capstone (`90_capstone`), and it offers a creative motor from an alloy of all ingots. Early version of an unofficial port. |
| KubeJS (+ Rhino, Better Advanced Tooltips) | [Modrinth](https://modrinth.com/mod/kubejs) | yes | 2101.7.2-build.381 (2026-11-01) | Rhino 2101.2.8 (beta), Better Advanced Tooltips 2101.1.0 | Not needed (see §7, Tooling). |
| KubeJS Create | [Modrinth](https://modrinth.com/mod/kubejs-create) | yes | 2101.3.1-build.18 (2025-11-12, beta, a year old) | KubeJS, Create | Not needed. |
| KubeJS Ars Nouveau | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/kubejs-ars-nouveau) | yes | 1.3.2 (2025-11-03) | KubeJS, Ars | Not needed. |
| KubeJS Iron's Spells | [Modrinth](https://modrinth.com/mod/isskjs) | yes | 7.2-3.16-r2 (2026-12-04) | KubeJS, Iron's | Not needed. It is for making *new spells* (combat), which is out of scope. |
| **KubeJS Thaumaturge** | none | **does not exist**: no project found on Modrinth, CurseForge or the web | — | — | Thaumaturge recipes (arcane workbench, crucible, infusion), research entries, scans and aspects are all plain datapack JSON, so the generator can write them. It already does (`76_arcane_exchange`, `77_aspects`). |
| Ars Additions | [Modrinth](https://modrinth.com/mod/ars-additions) | yes | 21.3.0 (2026-02-18) | Ars, Curios | Out of scope: Ars QoL, not compat. Could go in the T6 addon sweep. |
| Recipe Integration | [Modrinth](https://modrinth.com/mod/recipe-integration) | yes (beta) | 0.4.0 (2026-04-07) | — | Reject. Generic recipes for many mods, mostly absent here; risks duplicate routes, which goes against `98_dedupe`. |
| Ars Technic | [Modrinth](https://modrinth.com/mod/ars-technic) | yes | 0.1.0 (2024-09-18) | — | Reject. Abandoned and unclear. |
| Electrodynamic Thaumaturgy | [Modrinth](https://modrinth.com/mod/electrodynamic_thaumaturgy) | yes (beta) | 0.0.2 (2025-11) | Patchouli | Reject. Its own magic mod, not linked to Thaumaturge. |
| Create Little Sorcery, create X ars nouveau | Modrinth | — | — | — | Not mods: these are modpacks. |
| Iron's ↔ Thaumaturge, Ars ↔ Thaumaturge, Ars ↔ Cataclysm, Iron's ↔ Cataclysm (non-combat) | — | **none found** | — | — | Custom work (§7). |

## 2. What the generator already does
| Module | Link |
|---|---|
| `30_irons` | Arcane Anvil and Alchemist Cauldron are Mechanical Crafted; Scroll Forge takes brass casing. Cataclysm, Thaumaturge crystals, Ars essences and other mob drops fill the Iron's school focus tags. |
| `31_school_orbs` | School upgrade orbs need Cataclysm and fossil boss trophies. |
| `60_boss_eyes` | All 8 Cataclysm eyes are Mechanical Crafted from fossil, arcane and electric parts. |
| `70_thaumaturge` | Create crushes Thaumaturge ores (replacing Create: Thaumaturgy's own crushing recipes, not adding a second set), heated mixing turns cinnabar into quicksilver, and washing turns clusters into nuggets. |
| `71_ars_nouveau` | Imbuement Chamber and Arcane Core take brass; Enchanting Apparatus takes a Precision Mechanism; amethyst crushes into source gems. |
| `76_arcane_exchange` | One-way exchange: salis mundus → arcane essence → source gem (Imbuement), plus crucible routes. Built so it cannot be looped for profit. |
| `77_aspects` | Aspects for boss trophies, fossils and monster drops. |
| `75_monster_parts` | Cataclysm drops crush into materials. |
| `80_machine_routing` | 85 late-game gear recipes moved to the Mechanical Crafter, across Cataclysm, Iron's, Thaumaturge, Create: Thaumaturgy and others. |
| `86_polish`, `92_links`, `98_dedupe` | Cataclysm's Mechanical Fusion Anvil takes uranium; the Laser Gatling takes a capacitor; Drygmies can't farm bosses; duplicate routes from Create: Thaumaturgy and Create: Wizardry are off. |

Cross-mod recipe counts from the scan (recipes of another mod's type that use this mod's items):
- **Iron's:** about 250 Create recipes, almost all from Create: Wizardry. Strong.
- **Thaumaturge:** about 55 Create recipes plus 7 purifying. Good.
- **Cataclysm:** 34 Mechanical Crafting and 10 mixing. Fair.
- **Ars:** 8 cutting (archwood, from Create itself), 3 crushing and 2 milling. **Weakest link.**

## 3. Dependencies of the recommended items
| Item | Needs | Already present? |
|---|---|---|
| Create: Deployer API 1.3.0 | Create | yes |
| Create: Ars Compat 1.0.1 | Create, Ars Nouveau | yes |
| Create Ars Nouveau 1.20.6 (optional) | none declared; check its `mods.toml` after download | — |
| Create: Trading Floor 3.0.16 (optional) | Create | yes |
| Generator modules | Python 3, the existing `gen/` | yes |

No recommended item needs a new library, Fabric code or Sinytra Connector.

## 4. Compatibility matrix (5×5)
Each cell gives what exists now (✔ addon or generator module), then **gap**: the work left. The matrix is symmetric, so read each pair once.

| | Create | Ars Nouveau | Thaumaturge | Iron's | Cataclysm |
|---|---|---|---|---|---|
| **Create** | — | ✔ Ars Creo (wheel); `71` brass and precision gates, amethyst→source crushing. **Gap:** Arm on pedestals (Create: Ars Compat); Source-fuelled heat (optional addon); Create processing for Ars materials (custom) | ✔ Create: Thaumaturgy (essentia tubes, pumps, tanks, infusion automation, Ignis Burner, Infernal Crusher); `70` ores. **Gap:** Essentia Packager and Gauge need Deployer API; optional Pech depot needs Trading Floor | ✔ Create: Wizardry (≈194 recipes, mana pipes, Mana Siphon); `30` stations | ✔ `60` eyes, `80` gear routing, `75` drops. **Gap:** Create processing for Cataclysm building blocks and leftover materials (custom, small) |
| **Ars Nouveau** | (see Create row) | — | ✔ `76` one-way exchange (salis → essence → gem; crucible gem route). **Gap:** no aspects on most Ars materials, so they can't be scanned or melted; no infusion recipe uses Ars parts (custom) | ✔ Ars 'n Spells (mana, Spell Loom); `30` essences as focus; `76`. Complete; no work proposed | ✗ only Drygmy blacklist and focus tags. **Gap:** small: Cataclysm materials as optional Apparatus or Imbuement inputs for Ars utility items (custom, optional) |
| **Thaumaturge** | | | — | ✔ `30` crystals as focus; `76` crucible→arcane essence. **Gap:** aspects for Iron's materials (ink, arcane ingot, cloth); Thaumaturge research gate on the cross-mod recipes (custom) | ✔ `77` aspects for trophies and drops. **Gap:** aspects for Cataclysm metals and blocks; an optional infusion use for a Cataclysm metal (custom) |
| **Iron's** | | | | — | ✔ `31` orbs need trophies; `30` drops as focus. Cataclysm: Spellbooks stays disabled (combat). Complete for the non-combat scope |
| **Cataclysm** | | | | | — |

## 5. Conflicts and overlaps
- **Heat sources:** Create: Thaumaturgy's Ignis Burner (essentia) and Create Ars Nouveau's Sorcerer Blaze Burner (Source) both heat Create basins. That is one fuel per magic system, so it fits "keep each mod's identity". Both must keep heat at or below a superheated Blaze Burner; check their configs and that no recipe makes superheating cheaper than blaze cake.
- **Cataclysm x Create Integration** and **NeoCreate: Cataclysm** duplicate `60_boss_eyes`, `80_machine_routing` and `90_capstone` (Creative Blaze Cake), and both cheapen boss gear. Not recommended.
- **Create: Ars Nouveau Compat** would add a library (create-compat-core) for recipes the generator can write itself.
- **Create: Wizardry vs future Iron's:** its range stops at Iron's 3.17.0; updating Iron's first would stop the game loading.
- **Create: Trading Floor:** villager trade automation is a new exploit surface (the pack's audit hasn't covered villager trades yet). The villager-voices session also works on villagers; Trading Floor doesn't touch voices, but do it after that work merges.
- **Ars 'n Spells:** resonance (up to 5× damage) and cross-mod progression bonuses are combat effects that already exist. Flagged only; out of scope.
- **Recipe duplication:** every new generator recipe must pass `98_dedupe` and `tools/pack_audit.py clashes loops`. Ars has 26 `ars_nouveau:crush` recipes (the Crush glyph); mirroring them into Create crushing must skip any input Create already crushes.
- **Create: Thaumaturgy's "cape server" call:** a third-party listing (ModDex) says the mod contacts a cape server. The installed 1.0.0 jar holds no URLs and no cape code (checked with grep), so this doesn't apply to the version here. Check again on any update.
- **Ars Additions, KubeJS Iron's Spells:** fine on their own, but not compat (out of scope).

## 6. Recommended integrations, ranked
| # | Item | Kind | Why | Cost |
|---|---|---|---|---|
| 1 | **Create: Deployer API 1.3.0** | download (library) | Turns on essentia logistics already shipped in Create: Thaumaturgy (`essentia_logistics = true`): Essentia Packager and Gauge, so essentia joins Create's stock network. This was the one missing piece of "Create: Thaumaturgy in full". Maintained (2026-12-18). | low |
| 2 | **Generator: Ars ↔ Create processing** (`71_ars_nouveau` or a new `71b_ars_create`) | custom | Ars is the weakest link (§2). Milling magebloom into fiber; Create crushing for those Ars Crush-glyph recipes that Create has no route for; sequenced assembly or deploying for blank parchment (paper + fiber); mechanical crafting for heavy Ars blocks only where `80` rules apply. | low-med |
| 3 | **Create: Ars Compat 1.0.1** | download | The Mechanical Arm can feed Arcane Pedestals, which automates the Enchanting Apparatus with Create logistics. Tiny, open source. | low |
| 4 | **Generator: aspects pass** (extend `77_aspects`) | custom | Aspects for Ars, Iron's and Cataclysm *materials* that have none, so they can be scanned, melted in the crucible and used in research. Built from the inventory index, skipping items that already have aspects. | low |
| 5 | **Generator: Thaumaturge research category "Convergence Arcana"** | custom | Research entries (data-driven `thaumaturge/research_entry`, `research_category`, `scan`) for the pack's cross-mod crucible and infusion recipes. Today they borrow the glowstone research. Parents link to Thaumaturge's own entries (e.g. `~thaumaturge:infusion`), and scans on Create, Ars and Iron's blocks give observation points. This links research progression to the other systems. | med |
| 6 | **Generator: a few custom infusion and crucible recipes** | custom | 3-6 recipes that *add* a Thaumaturge route to an existing other-mod item, without replacing the native one. Examples to check: an infusion route for Iron's arcane cloth, crucible routes for Ars essences; a Create: Thaumaturgy machine taking a Cataclysm metal only where `92_links` style allows. Each keeps the native route; `quest_flow.py` checks for loops. | med |
| 7 | Create Ars Nouveau (Sorcerer Blaze Burner) | download, optional | Source-fuelled heat, Ars's counterpart to the Ignis Burner. Read the jar and config first; balance heat against the blaze cake. | low-med |
| 8 | Generator: small Cataclysm material pass | custom | Create crushing and stonecutting for Cataclysm building blocks; Ars Imbuement or Apparatus *alternative* routes for one or two Ars utility items using Cataclysm metals. No boss or gear changes. | low |
| 9 | Create: Trading Floor 3.0.16 | download, optional | Turns on the Pech Trading Depot. Only after a villager-trade audit. | low (+ audit) |
| 10 | Quests | custom | Add the new links to the Mod Map (`qc_web.py` `MODS`) and an "Arcane Engineering" section. Run with the game closed. | low |

Rejected: Cataclysm x Create Integration, NeoCreate: Cataclysm, Create: Ars Nouveau Compat, Recipe Integration, Ars Technic, Electrodynamic Thaumaturgy, KubeJS and its addons, Cataclysm: Spellbooks (stays disabled).

## 7. Features that need custom work
- No addon covers these pairs: **Ars ↔ Thaumaturge** beyond `76`; **Iron's ↔ Thaumaturge** (aspects, research); **Ars ↔ Cataclysm**; Create processing of **Ars materials**; **Thaumaturge research** linked to the other systems. All of these are datapack JSON, so the generator covers them (items 2, 4, 5, 6, 8).
- **Tooling recommendation: stay with the Python generator, no KubeJS.**
  - The generator already does everything KubeJS recipe scripts would: overrides, `mechify`, `disable`, tags, loot, recipe conditions.
  - It adds things KubeJS doesn't. `g.need()` stops the build on a missing item. `REQUIRES` skips a module when its mod is absent. New recipes get `neoforge:mod_loaded` conditions automatically. `validate.py`, `quest_flow.py` and `pack_audit.py` check the output, and the quest book reads the same data.
  - Output is a normal datapack inside `convergence-1.0.0.jar`. The server checks and syncs it, so it works in multiplayer, and no mod files are modified.
  - KubeJS would add 3-6 jars, the Rhino script engine and a second source of recipes that `98_dedupe` and `quest_flow` can't see.
  - No KubeJS Thaumaturge exists, and Thaumaturge's data is JSON anyway.
  - KubeJS would only be worth it for runtime logic (events, custom block behaviour), and nothing here needs that.
- **Stability rules each new module will follow:**
  - Its own `REQUIRES` list, so an absent mod skips the module.
  - Recipe conditions `neoforge:mod_loaded`, plus `create_thaumaturgy:feature` where a Create: Thaumaturgy family is involved, so it respects that mod's config toggles.
  - `g.need()` on every id.
  - Dedupe and clash checks.
  - No config edits except where listed and approved.

## 8. Proposed order
1. **Downloads (one approval):** Deployer API (#1) and Create: Ars Compat (#3), plus optionally Create Ars Nouveau (#7). Into the scratchpad, read the jars and check deps, then add to `mods.lock.json`.
2. **Generator modules** in this order: Ars ↔ Create processing (#2), aspects pass (#4), Cataclysm material pass (#8), custom infusion and crucible (#6), research category (#5, which depends on #4 and #6). Then `gen/run.py`, `validate.py`, `pack_audit.py`, `quest_flow.py`.
3. **One test launch** (`tools/test_launch.sh "Test World"`, after checking `pgrep -f 'java.*minecraft'`):
   - The log is clean.
   - Essentia Packager and Gauge recipes appear.
   - The Arm targets a pedestal.
   - New recipes appear in EMI.
   - The research category opens.

   Afterwards restore the main checkout's files from git.
4. **Quests (#10)** with the game closed, then HANDOFF notes.
5. **Later and optional:** Trading Floor (#9) after a villager-trade audit and after the villager-voices work merges.

## 9. Implementation status (2026-12-22)
The user approved items 1, 3, 7 and 9. Day-to-day detail is in `HANDOFF-crossmod-compat.md`.

| # | Item | Status |
|---|---|---|
| 1 | Create: Deployer API 1.3.0 | On the branch (`mods.lock.json` + `.index/deployer.pw.toml`). Test launch clean, on the pack rebased onto main 2639453. Essentia Packager and Gauge recipe conditions are met; not yet looked at in EMI. |
| 3 | Create: Ars Compat 1.0.1 | On the branch. Test launch clean. Arm on Arcane Pedestal not yet tried by hand. |
| 7 | Create Ars Nouveau 1.20.6 | **Left out** (the user's decision, 2026-12-22). Read from the jar: it replaces 36 Ars recipes (gold to brass); its novice spell book needs Just Dire Things (not installed), so the book becomes uncraftable; its mixing recipes need `sauce:source_fluid` (Sauce Lib, undeclared and absent); one recipe doubles essences; it replaces 183 Ars textures. |
| 9 | Create: Trading Floor 3.0.16 | On the branch. Test launch clean. Villager-trade audit done 2026-12-22: no loops. |
| 2, 4, 5, 6, 8, 10 | Generator modules, quests | Done 2026-12-22: `71b_ars_create`, `76b_convergence_arcana`, `77_aspects`, quests. See "session 5" in `HANDOFF.md`. |

Test method: jars copied into the live instance only for the launch, then removed. The main checkout was restored from git each time. Baseline recipe parse errors: 66, unchanged with the new mods.
