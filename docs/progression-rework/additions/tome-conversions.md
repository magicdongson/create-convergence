# The two tomes and what they can be translated into

Throwback has exactly two tomes. Each has one way into each of three other schools of magic, and each is used up by it. All six use the other mod's own altar, so nothing here is a new kind of recipe: `convergence-src/gen/modules/76c_tome_conversions.py`. All are Age IV, because the Enchanting Apparatus and the Runic Matrix are.

| Source tome | Destination mod | Result | Arcane Essence | Secondary ingredient | Method | Tier | Balance rationale |
|---|---|---|---|---|---|---|---|
| Soul Tome `throwback:soul_tome` | Iron's Spells | Scroll of Fire Breath, level 6 of 10, rare (`irons_spellbooks:fire_breath`) | 4 | `irons_spellbooks:fire_rune`, `irons_spellbooks:rare_ink` | Enchanting Apparatus, 3000 source, `convergence:apparatus/tome_soul_to_fire_breath` | Age IV | The same short cone of fire. Rare ink writes rare spells at the Scroll Forge too, so the ink is not saved |
| Soul Tome | Ars Nouveau | Glyph of Flare (`ars_nouveau:glyph_flare`) | 4 | 2 `ars_nouveau:fire_essence` | Enchanting Apparatus, 3000 source, `convergence:apparatus/tome_soul_to_flare` | Age IV | Hurts what already burns, as the tome's flames do. Saves the blaze rod, the fire charges and the experience of the usual way, costs a tome from a fortress |
| Soul Tome | Thaumaturge | Lesser focus with Spray (range 6) and Fire (power 2, duration 3), channeled | 4 | `thaumaturge:focus_1`, `thaumaturge:crystal_ignis` | Infusion, instability 3, 40 ignis, 20 spiritus, 20 praecantatio, `convergence:infusion/tome_soul_to_focus` | Age IV | Fits the lesser focus. Asks for the research of Spray, so nothing is skipped |
| Tidal Tome `throwback:tidal_tome` | Iron's Spells | Scroll of Ray of Frost, level 2 of 5, uncommon (`irons_spellbooks:ray_of_frost`) | 3 | `irons_spellbooks:ice_rune`, `irons_spellbooks:uncommon_ink` | Enchanting Apparatus, 2000 source, `convergence:apparatus/tome_tidal_to_ray_of_frost` | Age IV | One exact line, as the jet. Iron's has no water; ice is the school the pack counts water to |
| Tidal Tome | Ars Nouveau | Glyph of Cold Snap (`ars_nouveau:glyph_cold_snap`) | 3 | `ars_nouveau:water_essence`, `minecraft:prismarine_crystals` | Enchanting Apparatus, 2000 source, `convergence:apparatus/tome_tidal_to_cold_snap` | Age IV | Hurts what is wet. Saves the experience, costs a tome from the mechanical crafter |
| Tidal Tome | Thaumaturge | Lesser focus with Beam (range 16) and Frost (power 2, duration 3), channeled | 3 | `thaumaturge:focus_1`, `thaumaturge:crystal_aqua` | Infusion, instability 2, 30 aqua, 20 gelum, 15 praecantatio, `convergence:infusion/tome_tidal_to_focus` | Age IV | One exact line that slows, as Ray of Frost. The push stays with the tome: a beam holds one effect, and the aspect of water alone hurts hardly anything. Asks for the research of Beam and Frost |

The two infusions need the entry "Books That Cast" (`convergence:tomes`) in Convergence Arcana. It opens after Infused Cloth, `thaumaturge:focus_beam` and `thaumaturge:focus_elemental`.

No way back exists: no recipe turns a scroll, glyph or focus into a tome.
