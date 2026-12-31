# Decisions: light (brief 4: sections 19, 22, 23, 24, 35)

Format and rules: `RULES.md`, "Decision log". Numbers and pictures: `additions/v6-light.md`.

### LIGHT-001: The ore glow has no dark side and no dark corner, and keeps its ore in small pictures
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: without a shader pack the glow layer is drawn without side shade and corner shade; its mipmaps keep the share of ore pixels and mix colours in linear light (`OreMips`). How bright an ore is stays as it was (`ore_glow.json`).
- Why: contrast to the rock in the dark at 5/24/48/90 blocks: 0.028/0.028/0.038/0.040 before, 0.042/0.042/0.052/0.051 after. The gain is the missing shade; the old glow did not fade with distance.
- Instead of: a brighter glow. The user wants it faint and in the ore's own colour.
- Where: `packpolish/OreGlow.java`, `OreMips.java`, `mixin/iris/PbrSpriteMixin.java`
- To change it: `OreMips.on = false` brings the old way back (used by the test).

### LIGHT-002: With Eclipse, night vision works on the haze before an ore and not on the ore's own light
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: `composite4.fsh` writes how much of a pixel's light is the ore's own; `composite11.fsh` gives the rest the night vision and adds the ore's own light, up to twice where haze takes most of it.
- Why: the pack's night vision makes haze about five times brighter; ore pixels were left out of it entirely, so far ores were dark holes in the haze (VISUALS-085 had set that mask to all or nothing).
- Instead of: less haze or a stronger glow; both change more than ores.
- Where: `tools/packs/eclipse.patch`
- To change it: the two places marked "Convergence" in the shader, then `tools/make_pack_patch.py "Eclipse Convergence"`.

### LIGHT-003: Our glow layer covers the ores that Complementary leaves dark
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: while a pack whose name starts with "Complementary" is on, iron, redstone, emerald and coal ore and their deepslate forms get our layer too.
- Why: Complementary lights ore pixels only where they are colourful (iron: red minus blue over 0.15). Ashen's are greyer. Contrast at 5 blocks: iron 0.001 to 0.063, redstone 0.007 to 0.086, emerald 0.004 to 0.116.
- Instead of: changing the pack (its licence forbids it), or its PBR mode for our masks, which would lose its materials everywhere else.
- Where: `OreGlow.MISSED`
- To change it: the list there. The light is a little warm, because the pack colours all block light.

### LIGHT-004: Without a shader pack, water has one colour above and below
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: the haze under water is the biome's water colour times the mean of the Ashen water picture, as bright as before times 1.5, darker at night except with night vision. How far one sees is the game's and stays.
- Why: above 173658, below 11117a before (indigo), 1a3959 after.
- Instead of: a new texture; the biome colours stay the one source.
- Where: `shaderfixes/WaterFog.java`
- To change it: the three numbers there. With a shader pack it does nothing.

### LIGHT-005: The line in the deep sea where Voxy begins stays
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: no change.
- Why: Create: Atmospherics makes its near sea 0.92 opaque over 10 blocks of depth, Voxy keeps the texture's 0.75. The difference is 5 to 15 of 255 for each colour and shows only from high up. Without that mod there is no line.
- Instead of: a change in that mod's shader text or in Voxy's models, for little gain and with every update to check again.
- Where: `HANDOFF.md`
- To change it: `aw_ocean_mesh.fsh` of that mod (`awDeep`), at load time.

### LIGHT-006: Both Complementary packs are choices beside Eclipse
- Date, status: 2026-12-30, Active
- Decided by: user (asked for both, brief 4 section 23); settings by this agent
- Choice: r5.10.1 of both, unchanged, by `tools/packs/packs.json`. Eclipse stays the default. Both: `GLOWING_ORE_MASTER=2`, `GLOWING_ORE_MULT=0.30`. Reimagined also: `WATER_STYLE_DEFINE=3`.
- Why: with its own water style Reimagined laid Ashen's water picture over the sea as a honeycomb. Everything else fits as it comes: its puddles are off, so ours are not doubled, and coloured light switches itself off with Voxy.
- Instead of: a tuned copy; the licence allows only unchanged files from Modrinth or CurseForge, with credit (README).
- Where: `minecraft/shaderpacks/Complementary*.txt`, `packs.json`, `README.md`
- To change it: the txt files, or the shader screen in the game.

### LIGHT-007: Shine is left out
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: not in the pack.
- Why: with Living Horizons 1.14.3 the game does not start: both redirect the same call in `ModelBlockRenderer` and Shine 2.0.2 demands it (`looks5`, "Critical injection failure"). Living Horizons does the water, waves and grass and stays.
- Instead of: leaving Living Horizons out, or changing Shine (All Rights Reserved).
- Where: nothing in the pack
- To change it: try a later version of either.

### LIGHT-008: A server shares all land it has on Diorama's map
- Date, status: 2026-12-30, Active; section 35 is with the models specialist now
- Decided by: this agent
- Choice: `share-land=generated`, 500 KB a second for each player.
- Why: by default only visited land goes over, and far land is made without a visitor.
- Instead of: `visited`; it hides land that Voxy shows anyway.
- Where: `minecraft/config/diorama-server.properties`
- To change it: that file on the server.

### LIGHT-009: Visual Effects+ is left out
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: not in the pack; Polytone, which it needs, neither.
- Why: it is one block of sky, clouds, haze, rain, snow, leaves, fireflies, wind and water, beside Create: Atmospherics, Living Horizons, Subtle Effects and Dynamic Surroundings, which do the same. In the picture it turns the water teal, against the one water colour of section 24. 0.64 ms without a shader pack.
- Instead of: keeping it for its sky, which is the finest of the three tried (blue, with rays at sunrise). Parts of it cannot be shipped alone (All Rights Reserved).
- Where: nothing in the pack
- To change it: a player who plays without a shader pack can add the pack and Polytone himself.

### LIGHT-010: Sunbathing is left out
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: not in the pack.
- Why: its sun rays only work without a shader pack. With the sun half behind a ridge, at noon and at night the pictures showed no difference one would see, for 0.13 ms and one more mod (Polytone).
- Instead of: Living Horizons' own `lightShafts`, already there and off, see LIGHT-011.
- Where: nothing in the pack
- To change it: add the pack and Polytone.

### LIGHT-011: Living Horizons' light options stay off
- Date, status: 2026-12-30, Active
- Decided by: this agent; the settings came from a player's own (commit cfcacbcd)
- Choice: no change to `livinghorizons.json`.
- Why: that player had them off. All eleven together cost 1.12 ms without a shader pack (sun shadows 0.86, the others 0.08 to 0.34 each), and the picture gains a bluer distance and faint shadows, not more. With Eclipse they do nothing and cost nothing (4.87 and 4.90 ms).
- Instead of: switching some on for everyone.
- Where: `minecraft/config/livinghorizons.json`
- To change it: the mod's own menu.

### LIGHT-012: At 48 blocks an ore needs 0.55 of its near contrast
- Date, status: 2026-12-31, Active
- Decided by: the coordinator, after looking at the whole-pack pictures
- Choice: the ore test's limit for 24 and 48 blocks is 0.55, before it was 0.66.
- Why: with Eclipse the ores keep 0.59 in the dark and 0.63 in dim light at 48 blocks. Haze takes the rest, and near ores are right: faint and in their own colours. 0.66 was this agent's own guess, not something the user asked for.
- Instead of: a stronger glow, which would make near ores too bright.
- Where: `nexustest/Vista.java`, part `ores`/`glow`
- To change it: the number there. With Complementary the test still fails at 48 blocks (0.38): its haze is thicker and may not be changed.
