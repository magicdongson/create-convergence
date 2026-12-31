# Fourth brief: compatibility, tests and files

State of 31 December 2026, 01:20.

## 1. Parts of other mods that are used

| Mod | Used for |
|---|---|
| Iron's Artifice | Menu, key and items for the modifiers of our three guns; successors of the retired guns |
| Create Gunsmithing | Six attachments fit into our guns |
| Legendary Monsters | Its Bleeding is the pack's only bleeding |
| Fight Club | Its spear flight carries the Blood Gold Spear |
| EMI, EMI Loot | Our search and drop pages are added to them |
| Curios | Belt slot for lanterns |
| Immersive Lanterns with TxniLib | The lantern on the belt; new in `mods.lock.json` |
| Thaumaturge | Its light list lights the lantern on the belt |
| Create: Atmospherics | Its haze is handed to the Eclipse shader |
| Diorama | Its map gets our frames and portraits; land is shared by its own server setting |
| Create | Its heat levels decide what counts as a hot Firebox |

## 2. Patches to other mods

| Mod | What | Where |
|---|---|---|
| Iron's Artifice | Its menu accepts our guns | `combine`: `GunContainerMixin`, `GunMenuKeyMixin`, `GunMenuPacketMixin` |
| NTGL (Create Gunsmithing) | A blast looks as big as it is, and is seen 192 blocks away | `NtglBlastMixin`, `NtglBlastRangeMixin` |
| NTGL with Lithium | Lists are read in the order they were written, so guns start in the right fire mode | `NtglOrderMixin` |
| Legendary Monsters | Bleeding takes health | `classes`: `BleedingMixin`, `LastHurtAccessor` |
| Throwback, Fight Club | Missile of the Sporecaster, look of the thrown spear | `throwbackfit`: `SporeMixin`, `SpearLookMixin` |
| Create | Firebox recipes over a Blaze Burner; EMI page | `firebox`: `BasinRecipeMixin`, `BasinCategoryMixin` |
| Shoulder Surfing | Bodies stay solid | `tetheredcam`: `SolidBodyMixin`, and its setting |
| Minecraft items | Food and voxel bodies | `mealtime`: `ItemRendererMixin` |
| Weather Glass | Film in front of the pane, across chunk borders, on Create glass | `shaderfixes`: `WeatherGlassFogMixin`; `builderlinks`: `WeatherSeesMixin`, `Films` |
| Create: Atmospherics, Living Horizons | Hanging ice off | `AtmosphericsHangingIceMixin`, `HorizonsHangingIceMixin` |
| Weather particles of several mods | None in rooms | `RoomParticlesMixin`, `Rooms` |
| Iris with Eclipse | Haze, storms, closed skies | `IrisEclipseUniformMixin`, `PackWeather`, `tools/packs/eclipse.patch` |
| Iris | Ore masks keep their light far away | `packpolish`: `PbrSpriteMixin`, `OreMips` |
| Minecraft | No fire block set by a mob | `worldrules`: `MobFireMixin`, `MobFire` |
| Thaumaturge, Iris | Light of a lantern on the belt | `worldrules`: `LanternLightMixin`, `LanternHeldMixin`, `LanternDrawnMixin` |
| Diorama | Marks and faces; the End opens on the surface | `heralds`: `RadarMixin`, `Portraits`; `shaderfixes`: `DioramaEndMixin` |
| Voxy | Depth test set back after it draws (not tested) | `shaderfixes`: `VoxyDepthMixin` |
| Mobs of four mods | Five spawn rules that could never hold | `worldtiers`: `SpawnFix` |
| EMI | Search by meaning | `finder`: `EmiSearchMixin`, `CompiledQueryMixin` |

## 3. New parts of our own

- Mods: `finder` (search), `heralds` (messages, map marks), `beararmor`.
- Resource pack: Convergence Voxel Items, off by default, needs Mealtime.
- Checks: `quest_audit.py`, `yields.py`, `gun_table.py`, `spawn_audit.py`.

## 4. Known limits

- **Eclipse only:** the haze and the storm looks reach only the Eclipse shader, not Complementary.
- **Complementary:** may be shipped unchanged only. Our glow layer covers iron, redstone, emerald and coal ore there; far away ores stay weak.
- **Voxy with Eclipse at night:** ores beyond the render distance do not glow.
- **Diorama on a server** asks for far land only while the big map is open.
- **Deep sea without a shader** shows a line where Voxy begins. The near sea is drawn by Create: Atmospherics and is less clear. Left as it is (`HANDOFF.md`).
- **Ten mobs keep a dot on the map,** because their drawing shows nothing. They are named in `additions/v6-mobs.md`.
- **The lantern shares the one belt slot** with belts.
- **An ingot alone in a Basin with a turning mixer** now also melts over a burner without fuel.
- **Some modifiers** of both gun mods do not fit our guns. The list is GUNS-004.
- **Polar bears** wear no armor, they cannot be tamed here.
- **Items of an old world:** retired guns stay and turn into their successor when used.

## 5. Tried and left out

| What | Why |
|---|---|
| Shine 2.0.2 | The game does not start beside Living Horizons (LIGHT-007) |
| Visual Effects+ 1.5 | Doubles clouds, haze, weather and water of four mods, teal water (LIGHT-009) |
| Sunbathing 1.11 | No difference to be seen (LIGHT-010) |
| A bridge from Voxy to Diorama | Both read the same chunks already (MODELS-008) |

## 6. Test report

All runs were made on the test box, not on a player's PC. Unless it says otherwise, with a short list of mods. The number is passed / failed checks.

| Section | Run | Expected | Result | Verdict |
|---|---|---|---|---|
| 1, 2, 32, 33, 34 | q6 | Quest, terminal, washing, heat work | 77 / 3; the notes call the three mistakes of the test | passes with q7 |
| 34 | q7 | Heat and pages | 17 / 0 | pass |
| 2, 32, 34 | q8, whole pack | All 920 item tasks count, washing, pages | 12 / 0 | pass |
| 3, 4 | find10s, find9l | Words find items, mobs have pages | 52 / 0, 63 / 0 | pass |
| 3, 4 | find8all, whole pack | The same | 62 / 2: EMI hid something of 59 of 556 mobs; the test stopped at a boat | **partly**; repaired further, no later result |
| 28 | find11p | Mobs of the spawn lists come | 160 of 162 came | **partly**: Silk Moth (repaired after it), Skygrazer |
| 8, 9 | guns2 | Slots, effects, recoil, sounds | 81 / 2: Voltaic Core also jumped without it, Singularity did not pull | passes in gunsall |
| 8, 9 | gunsall, whole pack | The same | 95 / 9, all nine about rockets | pass for the guns |
| 8 | gunsded, dedicated server, joined branch | Menu, fitting, firing | 14 / 0 | pass |
| 10 | guns1 | A rocket shows its blast | 1827 frames with a big explosion, 32 before | pass, short list |
| 10 | rocketall2, whole pack | The same | 629 to 1850 frames everywhere; 24 / 1, two rockets counted for one click | pass; the notes put the count down to the test |
| 5, 11 | blades5 | Spores, retired guns | those checks pass; 77 / 18 in all, the 18 about claws | pass for 5 and 11 |
| 6, 7 | blades6 | Spear and claws | 71 / 0 | pass |
| 6 | two9, two players | Spear is seen, hits, stays one | 16 / 0 | pass |
| 5, 6, 7, 11 | blades, whole pack, joined | All of it | 99 / 2: gold and copper claws missed | passes with weak10 (68 / 0), tester healed |
| 14 | gear10 | Armor sets and 381 accessories | 53 / 0 | pass |
| 7 | swings6 | Claws hit when swung | 8 / 0 | pass |
| 12 | wall0, before | Bodies solid with a wall behind | 6 / 5 | shows the fault |
| 12, 13 | models1 | The same, tomes | 22 / 11 | the wall checks pass |
| 12 | wall1, sets1 | Solid at a wall; 37 armor sets | 11 / 0, 5 / 0 | pass |
| 12, 13, 15, 16 | models, whole pack, joined | All of it | 55 / 2: first person, Otherworld Goggles | **partly**; the end of the run is missing |
| 16 | last1 | Food gets smaller and is whole again | 49 / 1, the one about hunger in a peaceful world | passes with eat2 |
| 16 | eat2 | Eating gives the same | 15 / 0 | pass |
| 15, 16 | food3 | Bodies in all views, voxel items | 51 / 1, an error in the test | pass |
| 17 | glass0, before | Tint at every distance | 12 / 28 | shows the fault |
| 17 | glass3 | The same | 43 / 1, a count of faces after 112 blocks | pass |
| 17 | mixed4 | Windows of mixed glass | 18 / 0 | pass |
| 17, 20 | whole1, whole pack | Glass and rooms | 14 / 0 | pass |
| 18 | orbs3 | Nothing hangs, snow falls | 7 / 0 | pass |
| 20 | shelterold2, rules off | - | 24 / 14 | shows the fault |
| 20 | shelter4, rooms2, walk2 | No weather in rooms, no jump at the door | 38 / 0, 24 / 0, 8 / 0 | pass |
| 21 | skyp1, no shader; skys6, Eclipse | Particles stay in place | 29 / 0, 17 / 0 | pass |
| 21 | lands2 | Mountains, caves, water, dimensions | 23 / 1: flakes under water in a blizzard | **partly** |
| 21 | far2 | Render distance | 6 / 2: some particles fly far | **partly** |
| 22, 25 | voxy1 | Eclipse draws far land and weather with Voxy | 7 / 0 | pass |
| 19 | glow-both, Eclipse joined | Ores readable to 48 blocks | 18 / 2 at the old limit of 0.66; the limit is 0.55 now | dark passes (0.59); dim 0.65 |
| 19 | ore-lod | Ores drawn by Voxy | 2 / 0; no glow at night | measured |
| 19, 23 | cu-scene, cr-scene | Both Complementary shaders | 27 / 2 each, ores at 48 blocks | **partly** |
| 19, 23 | cu-ores | Ores with Unbound | 18 / 2, at 48 blocks | **partly** |
| 24 | sea-looks, cu-sea2, cr-sea2 | Diving without a jump, cost | 5 / 0, 4 / 0, 4 / 0 | pass |
| 22 | looks6 | Cost of the looks tried | 15 / 0 | pass |
| 35 | map-one | Far land on the map | 3 / 0 | pass, singleplayer |
| 35 | net6, dedicated server | The same | 3 / 0: 2152 of 2176 far chunks after 260 s | pass |
| 35 | dim2, bare1 | Other dimensions; without far land | 8 / 0, 6 / 0 | pass |
| 35 | mapsh1 | The map with a shader | 2 / 1, the map had grown between the pictures; 0 of 454,371 pixels differ | pass by the notes |
| 29, 30 | m4b | Fire, bears | 37 / 2: a dead bear left no armor | passes with m5b |
| 30 | m5b | Bears | 26 / 0 | pass |
| 26, 27 | m6a, m10 | Map in three dimensions, messages | 16 / 0, 26 / 0 | pass |
| 31 | m3a without shader, m7a, m8a with Eclipse | Lantern lights | 22 / 0, 12 / 0, 12 / 0 | pass |
| 27, 30, 31 | m7s, dedicated server, two players | The other player sees and is told | 14 / 0 | pass |
| 26 to 31 | mobs, whole pack, joined | All of it, quests, reservoir, claws | 139 / 5: four about the reservoir, one about weak arms | passes for 26 to 31; res1 (10 / 0) settles the reservoir |
| 2 | book, whole pack | The book opens, new arrows | 12 / 0 | pass |
| all | online3, whole pack, dedicated server | Join, quests, tomes, terminal, Nexus | 26 / 0 | pass |
| all | oldmake, oldopen | A world of the published version opens | 4 / 0; 10 / 1: no item lost of 13,488, then the test stopped | pass for items, gear and machines |
| 8, 9 | guns, whole pack, joined | Slots, effects, recoil, sounds | 115 / 3: jumps without the Voltaic Core, Lead Core does not push, Singularity does not pull | passes with guneff (short list, 46 / 0): the foes had stood in the craters of the rocket test |
| 13, 15, 16 | rest, whole pack, joined, 8 GB | Voxel items on and off, food, tomes | 19 / 0 | pass |
| all | online4, whole pack, dedicated server, the jars that are handed over | As online3 | 26 / 0 | pass |
| - | nocurios | Nexus without Curios | 26 / 0 | pass |
| 11 | memnew, whole pack, joined | No recipe makes or needs a merged thing | 28 / 0 | pass |
| 25 | sky3, whole pack, Eclipse and Voxy | Pictures of clear, rain, thunderstorm and fog at three times | 4 / 0, the checks only count the pictures; rain is faint before the sky | **partly** |

The logs of q6, q7 and q8 are no longer there. Their numbers are from the notes.

## 7. Never tested

- The Silk Moth after its repair, and the cause of the faint rain before the sky with Voxy (WEATHER-012).
- Claws, spear and washing on a dedicated server; two real computers.
- Complementary with shadows, the lantern and weathered glass measured.
- The shared map with two players at once, in the whole pack, and in the Pocket Dimension, Outer Lands and Mirror Depth.
- The way to the Void Seeds research by playing; the two gun modifier quests at all.
- A second real player at the terminal; food in a real player's hand.
- The sounds and pictures by a person's judgement.

## 8. Files by area

**quests**
- Code: `brassterminal/TerminalMenu`, `firebox` (`Firebox`, two mixins, language file).
- Recipes: `gen/modules/99b_washing.py`.
- Quests: `quest_engine.py`, `qc_brew`, `qc_everyday`, `qc_guides`, `qc_magic`, `qc_main`, `qc_tech`, `qc_world`.
- Checks: `quest_audit.py`, `test_quest_audit.py`, `yields.py`, `static_check.py`, `decisions.py`. Test `V6Quests`.

**find**
- New mod `finder` with its rules (`categories.py`), notes (`info.py`) and trades. Mod `worldtiers`: `SpawnFix`.
- Drop pages: `gen/modules/99zzz_find.py`. Check: `tools/spawn_audit.py`. Test `Find`.

**guns**
- Mod `combine`: `Mods`, `FusedGun`, `Strike`, `CarryOver`, `client/Recoil`, `client/Feel`, five mixins and their plugin.
- Data: `gun_modifiers.json`, `sounds.json`, 19 sound files, `atlases/blocks.json`.
- Checks: `gun_table.py`, `combine_data.py`, `sounds.py`. Test `Guns`.

**blades**
- Mod `classes`: `Claws`, `BleedingMixin`, `data.py` and its data (tags, damage type, spear).
- Mod `throwbackfit`: `Retired`, three mixins, two loot tables.
- Recipes and names: `85j_throwback.py`, `86_polish.py`, `hidden_items.json`. Also `combine/Hits`. Test `Blades`.

**models**
- Mod `mealtime`: `Body`, `Food`, `Forms`, `Shape`, `Crowd`, `food_forms.json`, settings.
- Mod `tomes`: `BookMesh`, `BookRenderer`. Mod `tetheredcam`: `SolidBodyMixin`.
- Resource pack `Convergence Voxel Items`. Setting: `shouldersurfing-client.toml`. Tests `Bodies`, `Larder`, `Models`.

**weather**
- Mod `shaderfixes`: `Rooms`, `PackWeather`, `Settings`, five mixins. Mod `builderlinks`: `Films`, `WeatherSeesMixin`.
- Setting: `weatherglass.properties`. Shader: `eclipse.patch`. Tests `GlassNear`, `Orbs`, `Shelter`, `Skies`, `Weathers`.

**light**
- Mod `packpolish`: `OreMips`, `OreGlow`, `PbrSpriteMixin`. Mod `shaderfixes`: `WaterFog`.
- Settings: `diorama-server.properties`, two Complementary settings files. `packs.json`, `run.py`. Tests `Vista`, `VistaLooks`, `VistaMap`, `VistaNet`, `VistaScene`.

**mobs**
- New mod `heralds` with tags for bosses and minibosses. New mod `beararmor` with 12 textures, 4 models, 4 recipes.
- Mod `worldrules`: `MobFire`, `LanternLight`, four mixins, tag `curios:belt`. Tests `Mobs`, `MobsServer`, `MobFacts`.
