> **Old draft, not used.** The real armor is the mod `convergence-src/supergear`; see "Convergence Armor" in `HANDOFF.md`.

# Convergence super gear: design (PREVIEW, not implemented)

Status: design and art only. Nothing is installed, built or committed. The user has to approve the art first.
Art: `textures/item/*.png` (16x16), `textures/models/armor/convergence_layer_{1,2}.png` (64x32), `preview.png`.

Note: the progression audit (`scratchpad/audit/progression_report.md`) was not on disk, so the inputs below
come straight from the jar data: lang files, recipes, configs, and `javap` of the ArmorMaterial and Tier classes.

## 1. Final-tier gear per mod (from the jars)

Armor is listed as helmet/chest/legs/boots armor points, then T = toughness and KB = knockback resistance per piece.

| Mod | Final armor (ids) | Armor stats | Final weapons / magic (ids) | Weapon stats |
|---|---|---|---|---|
| Vanilla | netherite_* | 3/8/6/3 = 20, T3, KB0.1 | netherite_sword | 8 |
| L_Ender's Cataclysm 3.33 | `cataclysm:ignitium_{helmet,chestplate,leggings,boots}`, `ignitium_elytra_chestplate`; `cursium_*` | Ignitium 6/11/9/6 = 32, T4, KB0.15; Cursium 5/10/8/5 = 28, T4 | `ceraunus` (16), `soul_render` (15), `the_incinerator` (14), `infernal_forge`/`void_forge` (13), `wrath_of_the_desert`, `cursed_bow`, `laser_gatling` | config `attack_damage` |
| Cataclysm Weaponery 3.0 | none | – | `cataclysm_weaponery:ignitium_sword` "Wither's Soul" (template + ignitium + nether star + netherite sword) | +12, -2.5 speed, 5077 durability |
| Legendary Monsters 2.2.4 | `legendary_monsters:annihilator_*` (smithing upgrade) | 6/12/8/5 = 31, T4, KB0.2, ench 35; teleport, Supernova at ½ HP, crit AoE, anti-weakness/slowness | `soul_great_sword`, `shattered_greatsword`, `somber_key_blade`, `wand_of_clouds`, `axe_of_lightning` | best tier +10 |
| BetterEnd | `betterend:aeternium_*` | 4/9/7/4 = 24, T3.5, KB0.2 | `aeternium_sword`, `aeternium_spear` | tier +4.5, 2196 durability |
| Advanced Netherite 2.3.1 | `advancednetherite:netherite_diamond_*` | at most 5/9/7/5, T4, KB0.1 | `netherite_diamond_sword` | tier +5, 3092 durability |
| Iron's Spellbooks 3.16.5 | `irons_spellbooks:netherite_mage_*` (Battlemage) | 3/8/6/3, T3 + mana/spell power | `netherite_spell_book` (Ancient Codex), `dragonskin_spell_book`, `ice_spell_book`; `graybeard_staff`, `pyrium_staff`, `ice_staff`, `boreal_blade` | books: max 12 slots, +200 mana, best CDR 20%, best cast-time 15% |
| Ars Nouveau 5.14 | `ars_nouveau:battlemage_{hood,robes,leggings,boots}` (tier 3 via `armor_upgrade`) | diamond-based mage armor | `archmage_spell_book`, `spell_bow` | – |
| Thaumaturge 1.1.1 | `thaumaturge:void_robe_{helm,chest,legs}` + `void_boots` | 4/9/7/4 = 24, T2 | `void_sword`, `staff_rod_primal`, `focus_3`, `curio_eldritch`, `ingot_void` | – |
| Occultism 1.228 | none | – | `iesnium_ingot`, `marid_essence`, `afrit_essence`, `dimensional_matrix` | – |
| Create Weaponry (create_wt) | none | – | `create_wt:netherite_{katana,glaive,hammer}` | netherite tier |
| Undead Revamped 1.8f | `undead_revamp2:bostroxset_*` (Juggernaut), `primodialarmour_*` | about 6-8 per piece | `bostroxsword` | – |
| Upfall 1.4 | `upfall:levitite_*` (smithing upgrade) | T4, KB0.15 | `levitite_sword` | tier +11 |
| Oreganized 5.7 (jar-in-jar) | `oreganized:electrum_*` | diamond tier + speed | `electrum_sword`, `electrum_machete` | – |
| Create Alloyed | `alloyed:steel_*` | mid tier (not used) | `steel_sword` | – |
| YDM's Weapon Master | adds no items (it only shows held weapons on the body) | – | – | – |

The numbers to beat: armor 32 total (Ignitium) or 12 on one chestplate (Annihilator), toughness 4, KB 0.2. Melee
damage 16 (Ceraunus) and 15 (Soul Render). Spell books: 12 slots, +200 mana, 20% cooldown reduction (CDR),
15% cast-time reduction.

## 2. The set

Every piece uses **Convergent Alloy** (`supergear:convergent_alloy`), made in Create by **superheated Mixing**:
ignitium ingot + cursium ingot + witherite ingot + aeternium ingot + iesnium ingot + void metal ingot
(`thaumaturge:ingot_void`) + enderitium ingot (`legendary_monsters:enderitium_ingot`) + arcane ingot
(`irons_spellbooks:arcane_ingot`) + source gem, which gives 2 alloy. This ties in Ignis, Maledictus, the Harbinger,
the End, the Otherworld, the Eldritch, Iron's and Ars at once.

Each piece is made in one final step. The stations are split so every major system builds part of the set:
Ars x2, Thaumaturge x2, Create x2, Occultism x1.

| Piece (id) | Name | Final step | Combines | Stats (beats every input) | Mechanics |
|---|---|---|---|---|---|
| `supergear:convergence_helmet` | Helm of Convergence | **Ars Enchanting Apparatus**, 12 000 source | reagent `cataclysm:ignitium_helmet`; pedestals `cataclysm:cursium_helmet`, `legendary_monsters:annihilator_helmet`, `betterend:aeternium_helmet`, `irons_spellbooks:netherite_mage_helmet`, `ars_nouveau:battlemage_hood`, `thaumaturge:void_robe_helm`, 2x alloy | 7 armor, T5, KB0.2; +150 Iron's mana, +10% spell power, +100 Ars mana | night vision; endermen stay calm (Annihilator) |
| `supergear:convergence_chestplate` | Aegis of Convergence | **Thaumaturge Infusion** (research `void_robe_armor`; praecantatio 150, praemunio 150, alienis 100, ignis 100, vacuos 100; instability 8) | catalyst `cataclysm:ignitium_elytra_chestplate`; components `cursium_chestplate`, `annihilator_chestplate`, `aeternium_chestplate`, `netherite_mage_chestplate`, `battlemage_robes`, `void_robe_chest`, `undead_revamp2:bostroxset_chestplate`, `upfall:levitite_chestplate`, 4x alloy | 13 armor, T5, KB0.2; +4 max HP, +10% spell resist | **elytra flight** (kept from the Ignitium Elytra chestplate, NeoForge `canElytraFly`) |
| `supergear:convergence_leggings` | Greaves of Convergence | **Create Mechanical Crafter** (5x5) | `ignitium_leggings`, `cursium_leggings`, `annihilator_leggings`, `aeternium_leggings`, `netherite_mage_leggings`, `battlemage_leggings`, `void_robe_legs`, `advancednetherite:netherite_diamond_leggings`, 3x alloy, 2x precision mechanism | 10 armor, T5, KB0.2; +10% cooldown reduction, +5% move speed | – |
| `supergear:convergence_boots` | Treads of Convergence | **Ars Enchanting Apparatus**, 10 000 source | reagent `ignitium_boots`; pedestals `cursium_boots`, `annihilator_boots`, `aeternium_boots`, `netherite_mage_boots`, `battlemage_boots`, `upfall:levitite_boots`, `irons_spellbooks:speed_boots`, 2x alloy | 7 armor, T5, KB0.2; +15% move speed, +1 step height | no fall damage (Levitite, Atmospheric boots) |
| `supergear:convergence_edge` | Convergence Edge (greatsword) | **Create Mechanical Crafter** (diagonal 5x5) | `cataclysm:ceraunus`, `cataclysm:soul_render`, `cataclysm_weaponery:ignitium_sword`, `legendary_monsters:soul_great_sword`, `betterend:aeternium_sword`, `create_wt:netherite_katana`, `advancednetherite:netherite_diamond_sword`, `thaumaturge:void_sword`, 3x alloy, precision mechanism | **20 attack damage**, 1.4 speed, 6000 durability, fireproof; +10% spell power while held | on hit: Wither II for 3 s and 10% lifesteal (Soul Render / Wither's Soul) |
| `supergear:convergence_scepter` | Scepter of the Nine Paths | **Thaumaturge Infusion** (research `staff_rod_primal`) | catalyst `thaumaturge:staff_rod_primal`; components `irons_spellbooks:graybeard_staff`, `pyrium_staff`, `ice_staff`, `cataclysm:wrath_of_the_desert`, `cataclysm:cursed_bow`, `ars_nouveau:spell_bow`, `legendary_monsters:wand_of_clouds`, `cataclysm:void_core`, 2x alloy | Iron's staff: +30% spell power, +300 mana, +15% CDR, 9 melee damage; can be imbued with a spell at the Arcane Anvil | ranged comes from the imbued spell (Iron's) |
| `supergear:convergence_codex` | Codex of Convergence | **Occultism ritual**, Marid tier (pentacle `occultism:craft_marid`) | activation `irons_spellbooks:netherite_spell_book`; ingredients `dragonskin_spell_book`, `ice_spell_book`, `ars_nouveau:archmage_spell_book`, `thaumaturge:focus_3`, `thaumaturge:curio_eldritch`, `occultism:dimensional_matrix`, `occultism:marid_essence`, 2x alloy | Iron's spellbook curio: **15 slots** (vs 12), +400 mana (vs 200), +15% spell power, 25% CDR (vs 20%), 20% cast-time reduction (vs 15%) | goes in the spellbook curio slot; spells carry over from the Ancient Codex (`keepNbt`-style copy) |

**Armor material `supergear:convergence`:** 7/13/10/7 = **37** (Ignitium 32, Annihilator 31), toughness 5,
KB 0.2 per piece, durability multiplier 55 (605/880/825/715), enchantability 30, repaired with Convergent Alloy,
fireproof items, netherite equip sound.

**Set bonus (all 4 pieces):**
- Immune to fire and lava (Ignitium).
- Immune to Wither, Levitation, Slowness and Weakness (Annihilator boots, Shulker helmet).
- +1 Iron's mana regen.
- *Last Stand:* when HP drops below 25%, 3 s of invulnerability and a Cataclysm-style void-rune shockwave. Cooldown 120 s, shown as a cooldown on the chestplate.

## 3. Art

- The palette has 15 colours: void-black/violet base (netherite, Thaumaturge void, Occultism), Ignitium gold and ember, Cursium/Aeternium teal, Iesnium cyan highlight, Ars source magenta for the central "convergence" gem. Pieces have a 1 px dark outline in the vanilla/Ashen style.
- Motifs: Cursium/Ignitium horns on the helm, Annihilator-style shoulder plates, a gem at the centre of every piece, gold bands for Create brass.
- Generator: `supergear/art.py`. Run it again after any palette or pixel change.

## 4. Implementation plan (after approval only)

1. **New Java mod `convergence-src/supergear/`**, laid out like flavorbuffs: `src/dev/convergence/supergear/`, `res/`, `deps`.
   - `deps`: `irons_spellbooks-*.jar`, `irons_lib-*.jar`, `curios-neoforge-*.jar` (and nothing for Ars, Thaumaturge or Occultism, which are only used through data).
   - `SuperGear.java`: `@Mod("supergear")`, `DeferredRegister` for items, ArmorMaterial (`Registries.ARMOR_MATERIAL`, layer `supergear:convergence`) and a creative tab.
   - `ConvergenceArmorItem extends ArmorItem`: per-piece attribute modifiers through `ItemAttributeModifiers` (Iron's `AttributeRegistry.MAX_MANA/SPELL_POWER/COOLDOWN_REDUCTION/SPELL_RESIST`, vanilla speed and step height). The chestplate overrides `canElytraFly` and `elytraFlightTick`. The set bonus runs in `PlayerTickEvent.Post`: effect removal and fire immunity. `LivingIncomingDamageEvent` handles Last Stand and cancels fall damage for the boots.
   - `ConvergenceEdge extends SwordItem` with its own `Tier` (19 + 1 base = 20, -2.6 speed, 6000 durability). It overrides `hurtEnemy` for wither and lifesteal.
   - `ConvergenceScepter extends io.redspace.ironsspellbooks.item.weapons.StaffItem` with Iron's attribute container.
   - `ConvergenceCodex extends io.redspace.ironsspellbooks.item.SpellBook(15)` with `.withSpellbookAttributes(...)`, copying how ItemRegistry builds the Ancient Codex.
   - Ars mana: add the attribute `ars_nouveau:ars_nouveau.perk.max_mana` by registry lookup, so the mod does not depend on Ars at compile time. Check the id in game.
2. **Resources:** `res/assets/supergear/textures/item/*.png` and `textures/models/armor/convergence_layer_{1,2}.png` (copy from this folder), item models (`item/generated`; `handheld` for the edge and scepter), and `lang/en_us.json`. Tags: `minecraft:enchantable/{head,chest,leg,foot}_armor`, `enchantable/sword`, `enchantable/durability`, `c:armors/*`, `curios:spellbook` for the codex, and `irons_spellbooks` imbuable/staff tags where needed. Insulation for LSO in `78_climate.py`.
3. **Recipes:** new module `convergence-src/gen/modules/99z_supergear.py` (runs last; `REQUIRES = ["supergear", "cataclysm", "irons_spellbooks", "ars_nouveau", "thaumaturge", "occultism", "legendary_monsters", "betterend"]`). Start with `g.need(...)` on every input id.
   - Alloy: `create:mixing`, `heat_requirement: superheated`.
   - Legs and Edge: `g.mech(...)`.
   - Helm and Boots: `ars_nouveau:enchanting_apparatus` (`keepNbtOfReagent: true` so enchantments carry over).
   - Chest and Scepter: `thaumaturge:infusion`, using `g.orig("thaumaturge:infusion/void_robe_chest")` as a template for the research and instability fields.
   - Codex: copy an existing Marid ritual from `g.orig("occultism:ritual/craft_miner_marid_master")` and swap its activation item, ingredients and result. Risk: Occultism rituals point at a `ritual_dummy` item that Occultism registers itself. Check that the field is optional, or reuse an existing dummy; if neither works, fall back to the Ars Enchanting Apparatus.
4. **Quests:** one "Convergence" capstone quest per piece, after the Creative Blaze Cake (`gen_quests.py`). Run `validate.py`.
5. **Build and check:** `bash tools/build.sh supergear`, `gen/run.py`, `package.py`, then one test launch with a recipe check in JEI/EMI, an elytra test, and a set-bonus test. Then add it to `mods.lock.json` and HANDOFF.md, and commit.
