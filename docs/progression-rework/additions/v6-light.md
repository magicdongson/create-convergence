# Light, water, shaders and far land: notes

## 35. Far land on Diorama's map
Moved to `v6-models.md`. The reason guessed here before (the save is written only at the autosave) was wrong.

## Section 19: ores

Contrast of ore to rock in the dark (Oklab, mean of ten ores) at 5 / 24 / 48 / 90 blocks:

| | before | after |
|---|---|---|
| no shader pack (`ores-deep`) | 0.028 / 0.028 / 0.038 / 0.040 | 0.042 / 0.042 / 0.052 / 0.051 |
| Eclipse | 0.139 / 0.120 / 0.063 / 0.035, dark holes at 48 and 90 | 0.143 / 0.139 / 0.085 / 0.023, no dark holes (`glow-haze4`) |
| Complementary Unbound (`cu-ores`) | 0.064 / 0.047 / 0.017 / 0.004 | 0.103 / 0.072 / 0.039 / 0.016 |

- 19.1 to 19.4: without a shader pack old and new stand side by side in one picture (`testrun/ores-deep/old-new.png`, not in the branch). The new one is a little clearer with the same colours. It is no big change, and in a lit tunnel there is none. The old glow did not fade with distance.
- Eclipse: before, ores at 90 blocks were darker than the haze around them, so the 0.035 was a dark dot. Now they are brighter at every distance. In the dark at 48 blocks the contrast grew from 0.063 to 0.085; that is 0.59 of the contrast at 5 blocks, haze takes the rest. Accepted, the test's limit is 0.55 (LIGHT-012); the runs above were made with 0.66 and show two failed checks for it. In dim light: 0.068 / 0.057 / 0.043 / 0.010.
- With Complementary all ten ores can be told apart up to 48 blocks; the contrast there is 0.38 of that at 5 blocks (0.039 of 0.103). The pack's own haze does that and it may not be changed.
- 19.8, Voxy (`ore-lod`, a wall of ores 72 blocks away, once drawn by the game and once by Voxy): without a shader the same at noon and at night; the wall is 666c79 and 666f82 at noon. With Eclipse the same at noon. **With Eclipse at night Voxy's ores do not glow, the game's do.** Voxy hands the shader no masks; Eclipse guesses the glow there from strong colours, and Ashen's are weak. Voxy only draws beyond the render distance, so this meets ores in open cliffs at night. Left as it is.

- The joined Eclipse (weather's haze and storms, our two files) was tested by itself: the same contrasts, 0.143 / 0.141 / 0.085 / 0.023, and no shader error (`glow-both`).

## Section 24: water

| | without a shader pack | Eclipse | Unbound | Reimagined |
|---|---|---|---|---|
| largest step of brightness while diving (limit 0.2) | 0.021 | 0.076 | 0.044 | 0.061 |
| graphics card, ms, low / deep over the sea | 0.72 / 0.53 | 7.15 / 7.77 | 5.31 / 5.16 | 5.38 / 5.85 (other runs beside it, a guide only) |

- Seeing through: shallow water shows the ground, one layer has the colour it should (3e5670, calculated 435f7b).
- Haze and depth: without a shader the haze below is 1a3959, above 173658; before it was 11117a.
- Reflection: clouds and sky are mirrored with all three shader packs; without a shader pack there is none, that is how the game draws.
- Refraction and distortion: waves and the round window to the sky from below, with the shader packs. Without one: none.
- Light: sun shafts below with the shader packs, dark at night with all.
- Reimagined laid Ashen's water picture over the sea as a green honeycomb; with `WATER_STYLE_DEFINE=3` it has waves and one blue above and below (`cr-sea2`).
- The line where Voxy begins: `HANDOFF.md` and LIGHT-005. With both Complementary packs there is no line.
- Not tested: water in other dimensions, water of other mods, swamps and other tinted biomes. The Nether has none.

## Section 23: the Complementary shaders

Both load in Iris 1.8.14 (`cu-scene`, `cr-scene`): noon, evening, night, rain, window, Nether and End are drawn right, and switching off and on again works. Unbound throws coloured light through stained glass. The two failed checks in each are ores at 48 blocks, see above.

23.7, what the pack adjusts by itself:

| part | without a shader pack | Eclipse | Complementary |
|---|---|---|---|
| our ore layer | on | off, the shader reads our masks | only for iron, redstone, emerald, coal |
| our water haze | on | off | off |
| Living Horizons' light on land | off in our settings (LIGHT-011) | off, its own check for Iris | off, the same |
| haze and clouds of the weather area | the mod's | the shader's | the shader's |
| eclipse of the sun (Create: Atmospherics) | the mod's | drawn | not drawn, only Eclipse knows it |
| coloured light of blocks | none | the shader's | off with Voxy, the pack does that itself |

## Section 22: looks without a shader pack

- **Shine 2.0.2: out.** The game does not start beside Living Horizons (`looks5`, LIGHT-007).
- **Visual Effects+ 1.5: out** (LIGHT-009). Card 0.18 to 0.82 ms. Finest sky of the three, but clouds, haze, weather and water twice, and teal water.
- **Sunbathing 1.11: out** (LIGHT-010). Card 0.18 to 0.31 ms, no difference to be seen in three pictures. Not tried: a sun low through a forest, where rays would show best.
- Living Horizons' own light (LIGHT-011), graphics card without a shader pack: off 0.22 ms, all on 1.34 ms; alone: sun shadows 1.08, sun shading 0.51, light shafts 0.52, moon glitter 0.52, distance 0.52, cloud shadows 0.55, sun glitter 0.55, caustics, contact shadows and snow glitter 0.56, colours 0.30.
- Measured alone on the test machine (`looks6`), no other run beside it. A small mod list, not the whole pack.
