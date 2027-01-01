# Decisions: Visual Designer

Format and rules: `RULES.md`, "Decision log". Entries 001 to 015 were written afterwards, from my documents and this chat. From 016 on, entries come with the build. "Active" means the choice holds, not that it was seen in the game.

| No. | Decision | By | Status |
|---|---|---|---|
| VISUALS-001 | Limits are the range of 95% of Ashen's own textures | this agent | Active |
| VISUALS-002 | Colour is judged by Oklab distance to one master palette | this agent | Active |
| VISUALS-003 | "How often seen" is a point estimate | this agent | Active |
| VISUALS-004 | Create's copper becomes Ashen's orange | user | Active |
| VISUALS-005 | End and Nether plants muted to the limit | lead | Active |
| VISUALS-006 | All modded ores glow | lead | Active |
| VISUALS-007 | Copied vanilla rock is replaced pixel by pixel | this agent | Active |
| VISUALS-008 | Ores in chert and the Upfall's stones stay as they are | this agent | Active |
| VISUALS-009 | Fixes are build rules, not redrawn textures | this agent | Active |
| VISUALS-010 | Items are cut to 12 tones | this agent | Active |
| VISUALS-011 | Scattering by shader id, not by texture maps | this agent | Active |
| VISUALS-012 | What is left alone | this agent | Active |
| VISUALS-013 | Order of the build | this agent | Active |
| VISUALS-014 | Full rebuild from the 12 source packs | open: user | Replaced by VISUALS-016 |
| VISUALS-015 | Modded stones in Ashen's blending come last | this agent | Proposed |
| VISUALS-016 | The 12 source packs are used for a full rebuild | user | Active |
| VISUALS-017 | Ore glow leaves out ores in chert | this agent | Replaced by VISUALS-079 |
| VISUALS-018 | Hanging and stiff plants get light, but do not sway | this agent | Active |
| VISUALS-019 | The shader script keeps edits made by hand | this agent | Active |
| VISUALS-020 | Ashen's pixels only for rock, its shades for the rest | this agent | Active |
| VISUALS-021 | Copper is found by vanilla's exact 17 shades | this agent | Active |
| VISUALS-022 | Items get at most 12 tones, metals 8 | this agent | Active |
| VISUALS-023 | Create's wood and steel stay | this agent | Active |
| VISUALS-024 | Ender ore and iesnium ore get their ground by a colour rule | this agent | Active |
| VISUALS-025 | Furniture of End and Nether woods is Ashen's drawing in that wood's colours | this agent | Active |
| VISUALS-026 | Dyed backpacks and gun effects are left alone | this agent | Active |
| VISUALS-027 | Our own mods are left out of the first build script too | this agent | Active |
| VISUALS-028 | Cataclysm's obsidian stairs and slab stay as they are | this agent | Active, reason corrected |
| VISUALS-029 | Modded ores keep one picture each | this agent | Active |
| VISUALS-030 | One running game shows both looks | this agent | Active |
| VISUALS-031 | Frame times are taken in turns, in three games | this agent | Active |
| VISUALS-032 | The scene test touches no shared file | this agent | Active |
| VISUALS-033 | Exact copies of vanilla blocks and quartz follow Ashen | this agent | Active |
| VISUALS-034 | The other flagged backgrounds stay | this agent | Active |
| VISUALS-035 | Particles come down to Ashen's strongest colour | this agent | Active |
| VISUALS-036 | The Hollow Marshal carries a light blue banner | lead | Active |
| VISUALS-037 | Missing pictures: only what a player can meet gets one | this agent | Active |
| VISUALS-038 | Clouds without a shader pack stop popping: the layers sit out Ars Nouveau's second sky | this agent | Active |
| VISUALS-039 | The labels of Sorted take the light of their place | this agent | Active |
| VISUALS-040 | Puddles share one surface, and Eclipse draws it as water | this agent | Active |
| VISUALS-041 | Terrain slabs get the shader id of their full block | this agent | Active |
| VISUALS-042 | Voxy's far grass and leaves take the plain colour | this agent | Active |
| VISUALS-043 | The fallstreak hole with a shader pack is seen in the game and stays | this agent | Active |
| VISUALS-060 | Leaning rain stops at the house | user (the wish), this agent (how) | Active |
| VISUALS-070 | Slices are cut faces on a slant, never the whole food made small | this agent | Active |
| VISUALS-071 | Wild Orchard's food takes Ashen's tone | this agent | Active |
| VISUALS-072 | Knives are one family, cleavers another | this agent | Active |
| VISUALS-073 | Immersive Engineering: warm steel, red-brown treated wood, one drawing per kind of metal thing | this agent | Active |
| VISUALS-074 | Scaffolding and models of Immersive Engineering are recoloured too | this agent | Active |
| VISUALS-075 | Gear of Alloy Gear, BetterEnd and BetterNether is one collection | this agent | Active |
| VISUALS-076 | A cast head has the outline of Create Weaponry's heads | this agent | Active |
| VISUALS-077 | Crystalite is only calmed | this agent | Active |
| VISUALS-078 | Food on the chopping board keeps its size and is really cut | this agent | Active |
| VISUALS-079 | Ores glow by masks of our own | lead | Active |
| VISUALS-080 | Fogged windows are hidden by what is in front | lead | Active |

### VISUALS-001: Limits are the range of 95% of Ashen's own textures
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: A texture is flagged when it lies outside the middle 95% of Ashen's 1001 blocks or 602 items: colour above 0.45 (block) or 0.40 (item), lightness outside 0.15 to 0.81 or 0.16 to 0.69, contrast above 0.75 or 0.89. Tones are flagged above 1.5 times the limit (28 and more for items).
- Why: The brief makes Ashen the source of truth, so its own spread is the measure. Tones get slack because a few extra are not visible.
- Instead of: Limits by taste, which nobody can check; the full range, where one odd texture would allow anything.
- Where: `ASHEN-REFERENCE.md` section 2, `convergence-src/tools/visual_audit.py`
- To change it: Edit the percentiles and the factor 1.5 in the script, run `audit` again. The counts in `VISUAL-AUDIT.md`, VISUALS-005 and VISUALS-010 depend on it.

### VISUALS-002: Colour is judged by Oklab distance to one master palette
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The palette is the 548 colours that at least 10 Ashen textures use. `check` rejects a mean distance above 0.03.
- Why: Oklab follows what the eye sees. Ashen's blocks lie at 0.005 in the middle and 0.023 at the 90th percentile, so 0.03 leaves room. Both numbers, 10 textures and 0.03, are my judgement.
- Instead of: Distance in RGB, which overrates blue; a palette per mod, which would not tie the pack together.
- Where: `ASHEN-REFERENCE.md` section 2, `visual_audit.py`
- To change it: Edit both numbers in the script. Every agent that draws something is checked against them.

### VISUALS-003: "How often seen" is a point estimate
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: 5 points if world generation names the block, up to 4 for recipes, 2 for a place in the quest book. Mobs and blocks from structure files are ranked by judgement.
- Why: It can be read from files without starting the game. The weights are a guess.
- Instead of: Counting blocks in a generated world: needs the game, which may not run now.
- Where: `VISUAL-AUDIT.md`, `visual_audit.py`
- To change it: Edit `seen` in the script. Only the order of the lists depends on it.

### VISUALS-004: Create's copper becomes Ashen's orange
- Date, status: 2026-12-27, Active
- Decided by: user, in this chat: "Make it orange". The lead's LEAD-012 says the same and names the lead.
- Choice: Create's pink copper (`915e51`) moves to Ashen's copper shades (`682a19` to `ca965b`). Immersive Engineering's copper follows; that part, and checking the weathered stages separately, is my addition.
- Why: Two coppers stand side by side all through the early game, 0.07 to 0.08 apart.
- Instead of: Keeping Create's pink; moving vanilla's copper to pink, which would change Ashen itself.
- Where: `VISUAL-AUDIT.md` work list row 7, commit `d60e74b`
- To change it: Leave that rule out of the build and keep the copper ramp in `ie_style.py`.

### VISUALS-005: End and Nether plants muted to the limit
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-013), on my advice
- Choice: Colour down to the 97.5% limit of VISUALS-001, hue kept. About 80 textures of BetterEnd and BetterNether.
- Why: One look for the whole pack.
- Instead of: Louder plants, because these are other worlds.
- Where: `VISUAL-AUDIT.md` work list row 8, `DESIGN.md` section 10
- To change it: One rule in `extend_ashen.py`. A higher limit for these two mods alone is possible.

### VISUALS-006: All modded ores glow
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-013), on my advice
- Choice: The 58 modded ore blocks without shader id 502 get it.
- Why: Vanilla's ores and Create's zinc glow already, so the others look forgotten.
- Instead of: No glow for any ore. That would undo an option the pack turned on.
- Where: `VISUAL-AUDIT.md` work list row 14, later `patch_shader_ids.py`
- To change it: Take the ids out again, or switch glowing ores off in the shader's options for all.

### VISUALS-007: Copied vanilla rock is replaced pixel by pixel
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Where a mod's pixel equals the vanilla block's pixel at the same place, the build takes Ashen's pixel. It applies from 25% equal pixels with at least 3 different colours. 217 textures.
- Why: Recolouring keeps vanilla's pattern, so the ore shows as a square. The equal pixels are proof of what was copied. 25% and 3 colours are judgement, set after looking at contact sheets.
- Instead of: Redrawing 217 textures; one recolour for all greys, which leaves the pattern.
- Where: `ASHEN-REFERENCE.md` section 6, `copied` in `visual_audit.py`
- To change it: Edit the two thresholds. Rows 5 and 9 of the work list build on it.

### VISUALS-008: Ores in chert and the Upfall's stones stay as they are
- Date, status: 2026-12-27, Active
- Decided by: this agent, from the World Designer's table
- Choice: No new rule for ores in chert, pearlstone, rustslate and duskslate. Ores that never generate get rule VISUALS-007 but no work by hand. The soul soil form of `betternether:nether_ruby_ore` keeps its netherrack texture.
- Why: Measured in the served packs, the rock these ores share with their stone differs by 0.002 to 0.019 on average; 0.02 is just visible. Levitite ore shares only 2% of its pixels, so that one, like pearled cloud, still needs a look on a sheet. The ruby is one block with one texture, so soul soil would need a new block.
- Instead of: A background rule for every stone; a new soul soil ore.
- Where: `VISUAL-AUDIT.md`, "Ores in other stones"
- To change it: Add the stone to the rule's list of hosts. If the recolour of these stones changes, measure again.

### VISUALS-009: Fixes are build rules, not redrawn textures
- Date, status: 2026-12-27, Active
- Decided by: this agent, inside the limits of `BRIEF.md` and `DESIGN.md` section 7
- Choice: Rules in `extend_ashen.py` and `patch_shader_ids.py` wherever possible. Drawing by hand only for our own mods and for single faults.
- Why: Most faults repeat over dozens of textures, a rule survives mod updates, and no other author's art enters the repository.
- Instead of: Hand-made replacements in `Convergence Fixes`.
- Where: `VISUAL-AUDIT.md` work list
- To change it: A hand-made texture in `Convergence Fixes` lies above the bundle and wins at any time.

### VISUALS-010: Items are cut to 12 tones
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The item rule reduces to 12 tones, metals to the shades of their material. 408 items.
- Why: Ashen's items have 10 tones in the middle, ingots 6 or 7; Immersive Engineering's ingots have 47 to 60. That 12 looks right on all of them is a guess until the contact sheets.
- Instead of: Leaving gradients; 8 tones as for blocks, which may break small details.
- Where: `VISUAL-AUDIT.md` work list row 6
- To change it: One number in `extend_ashen.py`.

### VISUALS-011: Scattering by shader id, not by texture maps
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Light through leaves, plants, ice and similar is given by block ids in `patch_shader_ids.py`, about 311 blocks. No `_s` maps.
- Why: No pack declares LabPBR, so Eclipse ignores the maps and reads ids only.
- Instead of: Drawing `_s` maps for every texture and declaring LabPBR, which would also change the gloss of everything else.
- Where: `ASHEN-REFERENCE.md` section 8
- To change it: Edit the id groups. The list goes by names, so each group is looked at first.

### VISUALS-012: What is left alone
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Dyes, chalk glyphs, spell icons, glow layers, tinted masks, Create's andesite, brass and coloured menus, and particles stay.
- Why: Their colours carry meaning, are computed in the game, or already fit. Particles were counted, not looked at one by one.
- Instead of: Grading every file the same way.
- Where: `VISUAL-AUDIT.md`, "Already fits, leave alone"
- To change it: Remove the mod or name from `EXCLUDE` or `SKIP` in `extend_ashen.py`.

### VISUALS-013: Order of the build
- Date, status: 2026-12-27, Active
- Decided by: this agent; the lead decides when it starts
- Choice: Shader ids with ore glow, copied rock, unopened folders and the damaged gloss maps first. Then warm greys, item tones, copper and plants. Variants last.
- Why: The first group fixes the most visible faults and is easy to undo. The colour rules build on correct rock.
- Instead of: Copper first, because it is decided: its casings would be checked again after the warm-grey rule.
- Where: `VISUAL-AUDIT.md` work list
- To change it: Change the order column. Rows 5, 6, 7 and 8 come after 2.

### VISUALS-014: Full rebuild from the 12 source packs
- Date, status: 2026-12-27, Replaced by VISUALS-016
- Decided by: nobody yet. The lead passed the question to the user.
- Choice: Allow `tools/build_packs.py` to download the 12 original packs. Until then, work only with `extend_ashen.py`, and download or copy nothing.
- Why: `build_ashen_bundle.py` and the patch that brings the bundle to other players (`tools/make_pack_patch.py`) need them.
- Instead of: Copying them from the old instance's `testrun`: forbidden by `RULES.md`.
- Where: `HANDOFF.md`, `DESIGN.md` section 10
- To change it: Needs the user's answer. Without the packs, the new look can be built and tested here, but no patch can be made for others.

### VISUALS-015: Modded stones in Ashen's blending come last
- Date, status: 2026-12-27, Proposed
- Decided by: this agent's recommendation, unanswered
- Choice: Soft edges and random variants for common modded stones only after everything else, and only if a speed test allows it.
- Why: Connected textures cost memory and frame time. How much was not measured.
- Instead of: Building it with the ore rule; dropping it.
- Where: `VISUAL-AUDIT.md` work list row 11
- To change it: Move or delete the row. Nothing depends on it.

### VISUALS-016: The 12 source packs are used for a full rebuild
- Date, status: 2026-12-27, Active
- Decided by: the user, passed on by the lead
- Choice: The packs lie in `tools/packs/cache`, ignored by git. The bundle is rebuilt from them and `ashen.patch` is remade.
- Why: The user allowed it: "yes copy the 12 texture packs". Before any change, the installed bundle could be rebuilt from them pixel for pixel.
- Instead of: Working only with `extend_ashen.py`, without a patch for other players.
- Where: `tools/packs/ashen.patch`
- To change it: Put the old `ashen.patch` back from git.

### VISUALS-017: Ore glow leaves out ores in chert
- Date, status: 2026-12-27, Replaced by VISUALS-079
- Decided by: this agent
- Choice: All modded ores glow like vanilla's, except the 8 in chert.
- Why: The shader lets saturated pixels glow, and the chert itself is saturated: the whole block would shine.
- Instead of: All 62 ores.
- Where: `ORE` and `NOT` in `convergence-src/tools/patch_shader_ids.py`
- To change it: Remove `chert` from the exception and run the script.

### VISUALS-018: Hanging and stiff plants get light, but do not sway
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: They get id 81 (light passes through, no waving). Plants that stand on the ground get id 54.
- Why: Waving moves the top of a block. A hanging plant would tear off its ceiling.
- Instead of: One id for all plants.
- Where: `STIFF`, `STAND` and `GROUPS` in `patch_shader_ids.py`
- To change it: Move the name to the other list and run the script.

### VISUALS-019: The shader script keeps edits made by hand
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `patch_shader_ids.py` only remakes `block.properties` in an existing `Eclipse Convergence.zip`. `--all` starts from the original.
- Why: The solar eclipse and solid particles were edited by hand. A plain run would have lost them.
- Instead of: Always starting from the original shader.
- Where: `patch_shader_ids.py`
- To change it: Use `--all`.

### VISUALS-020: Ashen's pixels only for rock, its shades for the rest
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Where a mod copied a vanilla rock, brick or sand pixel for pixel, Ashen's pixel takes its place. Planks, logs, netherite and amethyst take only Ashen's shades.
- Why: Ashen draws planks and furniture differently, so copied places would not line up.
- Instead of: Copying places for every vanilla block.
- Where: `ROCK` and `SHADES` in `convergence-src/tools/ashen_rules.py`
- To change it: Move the block name between the two lists.

### VISUALS-021: Copper is found by vanilla's exact 17 shades
- Date, status: 2026-12-27, Active
- Decided by: this agent; the colour itself is the user's ("Make it orange")
- Choice: A texture that uses them becomes orange. Weathered stages follow Ashen's stages. Aluminium and leather that share the shades stay as they are.
- Why: Create and its addons use exactly these shades. Searching by hue would also hit bricks, skin and wood.
- Instead of: A hue rule; a list of textures by hand.
- Where: `COPPER`, `ORANGE`, `STAGES`, `NOT_COPPER` in `ashen_rules.py`, and `ie_style.py`
- To change it: Change the `ORANGE` ramp.

### VISUALS-022: Items get at most 12 tones, metals 8
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Larger pictures and animations may have more.
- Why: Ashen's items have 5 to 14.
- Instead of: Mapping every metal to a fixed ramp: many metals have no Ashen ramp, and they would look alike.
- Where: `ITEM_TONES`, `METAL_TONES` in `ashen_rules.py`
- To change it: Change the numbers.

### VISUALS-023: Create's wood and steel stay
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The planks in casings and cogwheels, and the greys of the machine mods, do not take Ashen's shades.
- Why: On a sheet the cogwheels and casings turned dark brown and lost their contrast. They are the look of the pack's machines.
- Instead of: The same rule for all mods.
- Where: `CASING` and `MACHINES` in `ashen_rules.py`
- To change it: Remove the name from the list.

### VISUALS-024: Ender ore and iesnium ore get their ground by a colour rule
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Ender ore: the yellow green rock becomes Ashen's end stone shades. Iesnium ore: the white rock becomes netherrack. Levitite in duskslate and pearled cloud stay.
- Why: Judged on sheets. Ender ore was yellow green on beige, iesnium a white square in red ground. Levitite has a dark blue rim that fits, and the pearls lie on the served cloud.
- Instead of: Leaving all four; drawing them new.
- Where: `OWN_ROCK` in `ashen_rules.py`
- To change it: Remove the line for that ore.

### VISUALS-025: Furniture of End and Nether woods is Ashen's drawing in that wood's colours
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Barrels, bookshelves and crafting tables. Chiseled bookshelves keep the mod's drawing.
- Why: Ashen's drawings are a different shape, and the colour of the wood must stay readable.
- Instead of: Shades only.
- Where: `FURNITURE` and `Rules.wood` in `ashen_rules.py`
- To change it: Remove a name from `FURNITURE`.

### VISUALS-026: Dyed backpacks and gun effects are left alone
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `backpackedwoc` (17 dye colours), muzzle flashes, tool palettes and screen overlays are not recoloured.
- Why: Their exact colour carries meaning, or they are light.
- Instead of: Opening every folder.
- Where: `OTHER` in `extend_ashen.py`
- To change it: Add the folder to `OTHER`.

### VISUALS-027: Our own mods are left out of the first build script too
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Wild Orchard, Alloy Gear, Supergear, Firebox, Crafting Tree, Comforts' bags and the others.
- Why: They are drawn in Ashen's colours. A second pass turns them grey.
- Instead of: Leaving them out only in `extend_ashen.py`.
- Where: `ASHEN_OURS` in `build_ashen_bundle.py`, `EXCLUDE` in `extend_ashen.py`
- To change it: Remove the name from both lists.

### VISUALS-028: Cataclysm's obsidian stairs and slab stay as they are
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Nothing is changed.
- Why: Corrected on 2026-12-27: there is no fault. The file has 48 pixels, but it is a drawing of 16 pixels enlarged three times, so the stairs show 16 per block. The audit had judged it by the size of the file.
- Instead of: A crop step in the build, as this entry said before.
- Where: `VISUAL-AUDIT.md` work list row 12
- To change it: Nothing to change.

### VISUALS-029: Modded ores keep one picture each
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: No second variant on Ashen's `stone1` and `deepslate1`, although the work list named it.
- Why: It needs a changed blockstate and model for every ore. The visible fault was the wrong rock, and that is gone.
- Instead of: Two variants, like Ashen's own ores.
- Where: `VISUAL-AUDIT.md` work list row 2
- To change it: Do it together with row 11, after the speed test.

### VISUALS-030: One running game shows both looks
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The scene test changes packs and shader inside one game instead of starting the game twice.
- Why: World, trees and camera are then the same to the block, and one start is saved. Trees grow by chance, so two games would differ.
- Instead of: Two games, one per look.
- Where: `convergence-src/nexustest/src/dev/convergence/nexustest/Scenes.java`
- To change it: Start `Scenes` once per look and drop the loop in `main()`.

### VISUALS-031: Frame times are taken in turns, in three games
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Twelve blocks of 20 seconds in the order ABBAABBAABBA in each game, 15 seconds of settling before each, three games. Only the shader's block list differs. A difference counts when it is more than twice its error.
- Why: Drift by heat or other programs hits both looks alike in this order. The old and new shader packs differ in `block.properties` alone, which `scenes.py check` tests before a run.
- Instead of: One long run per look, where drift looks like a difference.
- Where: `scenes.py`, `table()`; `Scenes.java`, `ORDER`, `BLOCK`, `SETTLE`
- To change it: Change these constants or `--runs`.

### VISUALS-032: The scene test touches no shared file
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The game adds the old packs itself, Iris is reached by reflection, and `Scenes` is found by its class name.
- Why: The QA Engineer asks that `run.py`, `NexusTest.java` and `deps` stay alone, so that branches do not collide.
- Instead of: New options in `run.py`, which I had proposed.
- Where: `Scenes.java`, `prepare()` and `iris()`
- To change it: Ask the QA Engineer for a pack folder option.

### VISUALS-033: Exact copies of vanilla blocks and quartz follow Ashen
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Thaumaturge's alchemical furnace side and golem fetter and Kaleidoscope's diamond block take Ashen's drawing. Quartz takes the shades of Ashen's white quartz. Nine textures changed.
- Why: They are vanilla's pictures under another name, and quartz had gone grey beside Ashen's white one.
- Instead of: A rule for every exact copy: it would also change Create's copper roof tops, which must match their connected sheets, and egg and cake textures nobody had checked.
- Where: `convergence-src/tools/ashen_rules.py`, `COPIES` and `SHADES`
- To change it: Add or remove names in `COPIES`.

### VISUALS-034: The other flagged backgrounds stay
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Create's copper parts, logs with faces, crucibles, netherite blocks, the arcane anvil and Farmer's Delight's stoves are not changed.
- Why: I looked at each beside vanilla's and Ashen's block. They have Ashen's shades and a drawing of their own. The stoves come from the hand made Ashen pack for that mod.
- Instead of: Replacing pixels until the audit is silent.
- Where: `visual-audit.tsv`, "background is vanilla"
- To change it: Name the texture in `COPIES`.

### VISUALS-035: Particles come down to Ashen's strongest colour
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: A modded animation whose mean colour is above 0.56 comes down to it, all its pictures by the same share; Undead Revamped's to 0.45, like its mobs. Hue and brightness stay. 65 of the modded animations changed.
- Why: 0.56 is the limit that 97.5% of Ashen's own 304 particles keep. One share for the whole animation, because single shares would make it flicker.
- Instead of: The full recolour of blocks: many particles are grey and get their colour from the game, and effects must stay readable. Ashen keeps its own flames and hearts strong as well.
- Where: `convergence-src/tools/ashen_rules.py`, `particles()` and `MAX_COLOUR`; `extend_ashen.py`
- To change it: Change the number, rebuild, remake the patch.

### VISUALS-036: The Hollow Marshal carries a light blue banner
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-049), recommended by this agent
- Choice: `minecraft:light_blue_banner` instead of the black one. The Combat Designer builds it.
- Why: Black (lightness 0.23) on a dark mob (0.31) before Ashen's nether bricks (0.17) can hardly be seen. Light blue (0.72) also fits the blue circle of its Mark.
- Instead of: Red, which is Slagback's colour of heat.
- Where: `ELITES` in `convergence-src/gen/modules/96b_world_tiers.py`, owned by the Combat Designer
- To change it: One word in `ELITES`.

### VISUALS-037: Missing pictures: only what a player can meet gets one
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked by the Progression Architect
- Choice: Ars Nouveau's Planarium projector gets the look of the Planarium as an item and stays invisible as a block. The other 26 rows stay, each with its reason in `VISUAL-AUDIT.md`. The audit skips `ars_nouveau:source_gem`, whose model and picture exist.
- Why: The projector's item is in the mod's creative tab and not hidden. The others are hidden, have no source, or draw themselves in another way.
- Instead of: Pictures for all 26, which nobody would see. A general rule for left over block files: it also dropped Naturalist's glow goop, a real block.
- Where: `Convergence Fixes/assets/ars_nouveau/`, `LEFTOVER` in `convergence-src/tools/visual_audit.py`
- To change it: Delete the two files. Not seen in a game.

### VISUALS-038: Clouds without a shader pack stop popping: the layers sit out Ars Nouveau's second sky
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: The layered clouds of Create Atmospherics are not drawn into the sky picture that Ars Nouveau makes for its sky blocks. The sky, the low cloud deck and the weather stay in that picture, and it now uses the right time within the tick.
- Why: Ars Nouveau draws the sky a second time in every frame. Create Atmospherics keeps its cloud meshes between frames (`cloudcache.jar` makes that work) and leaves out what the camera does not see. In the second sky the view of the camera is not set, so meshes made there were cut for a wrong direction and stayed on the screen for up to half a second. Filmed in the game: standing still, a fifth to a third of the sky changed in single frames.
- Instead of: Taking out `cloudcache.jar`, which costs frames. Switching Ars Nouveau's sky off in its config, which empties its sky blocks. More blend steps, which do not touch the cause.
- Where: `SecondSky`, `ArsSecondSkyMixin`, `AtmosphericsSecondSkyMixin` in `convergence-src/shaderfixes`
- To change it: Take the two mixins out of `shaderfixes.mixins.json`.

### VISUALS-039: The labels of Sorted take the light of their place
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: The items and words of Sorted on chests are drawn in the light in front of the chest, or of the chest itself if that is brighter. Words never fall under block light 5.
- Why: They were always drawn in full light, so they glowed at night, most of all with a shader pack. The small floor keeps words readable in a dark room. The preview in Sorted's settings stays bright.
- Instead of: Switching the labels off. A fixed lower light, which would be wrong by day and by night.
- Where: `LabelLight`, `SortedLabelMixin`, `SortedLabelSinkMixin` in `convergence-src/shaderfixes`
- To change it: `WORDS` in `LabelLight`.

### VISUALS-040: Puddles share one surface, and Eclipse draws it as water
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: The puddles of Create Atmospherics get a model of our own: neighbours flow together and the shore is soft. In Eclipse Convergence they have their own block id (9, frozen 10) and are drawn as water: sky reflection, biome colour, rain rings, darker ground where it is deeper, no swell. Our texture is made by a script.
- Why: Each block was one blue stamp with a dark outline and painted glints, lit like coloured glass. Eclipse's own water id does not fit: it sinks and waves the surface and ignores the shape of the texture. Without a shader pack the same model gives a soft, see-through patch.
- Instead of: New stamps in the old shape, which stay a grid of blots. Switching the mod's puddles off and keeping only Eclipse's wet ground, which has no puddles you can step in.
- Where: `PuddleModel`, `puddle_texture.py` in `convergence-src/shaderfixes`; `OWN` in `convergence-src/tools/patch_shader_ids.py`; `dimensions/all_translucent.*` in Eclipse Convergence (`tools/packs/eclipse.patch`)
- To change it: Colours and strength in `puddle_texture.py`; `WET` in `PuddleModel` for the size; darkness of the ground in `all_translucent.fsh` (0.38 + 0.25).

### VISUALS-041: Terrain slabs get the shader id of their full block
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Every slab of Terrain Slabs gets the id of the block its double slab shows, if light passes through that block: sand and red sand were missing. A snowy grass slab counts as snowy grass, and plants on a slab as the plant. Modded sands join vanilla's sand.
- Why: Sand slabs were darker and greyer than the sand beside them, because only full sand had the soft light. The same id means the same strength, so nothing looks more see-through than its block.
- Instead of: Soft light for dirt, gravel, mud and clay slabs: their full blocks have none in Eclipse, so the slab would stand out the other way. Eclipse has no id for them to share.
- Where: `terrain_slabs()` and `GROUPS` in `convergence-src/tools/patch_shader_ids.py`
- To change it: `SSS_IDS` in that script, then run it and `tools/make_pack_patch.py "Eclipse Convergence"`.

### VISUALS-042: Voxy's far grass and leaves take the plain colour
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Living Horizons' light and dark patches leave out the block column at 0 0, the only place where Voxy asks for a colour.
- Why: Voxy takes one colour for each biome at 0 0 0 and gives it to all far terrain. There the patch is the darkest there is for grass and nearly the lightest for leaves. Plains grass (145 189 89) is given to the far terrain as 115 170 85. In pictures with Eclipse the change is small, 2 to 9 steps of red and 1 to 4 of green: the shader pack and the haze cover most of it.
- Instead of: Lowering `groundVariation`, which takes the patches from the near terrain too. Patches in the far terrain, which need changes in Voxy's own shader.
- Where: `HorizonsFarTintMixin` in `convergence-src/shaderfixes`
- To change it: Take the mixin out of `shaderfixes.mixins.json`.

### VISUALS-043: The fallstreak hole with a shader pack is seen in the game and stays
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: `CloudHole` stays as it was written: a few smooth sheets with an opening instead of loose white blocks.
- Why: It had never been seen in a game. Before: a ring of white cubes in the pack's soft sky. After: a thin bright sheet with a round opening. Without a shader pack the mod's own blocks stay, because there all clouds are blocks.
- Instead of: Hiding the event with a shader pack.
- Where: `CloudHole`, `AtmosphericsCloudHoleMixin` in `convergence-src/shaderfixes`
- To change it: `LAYERS` and `THICK` in `CloudHole`.

### VISUALS-060: Leaning rain stops at the house
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), this agent (how)
- Choice: Rain and snow of Create: Atmospherics lean with the wind only as far as open sky reaches. Beside a house they fall straighter. Drops look for a roof every tick, and the wide sheets at the edge of a shower are left out near a player who is under a roof.
- Why: The mod draws a sheet for each column outdoors and leans it up to 2.4 blocks sideways for each block of height, without looking at what it leans into. Sheets from outside so hung in the rooms.
- Instead of: `slantedRain = false`, which also takes the leaning rain away outdoors.
- Where: `shaderfixes/.../RainRoofs.java` and the three `AtmosphericsRain*Mixin`; test `Play`, part `rain`
- To change it: Delete the three names from `shaderfixes.mixins.json`.

### VISUALS-070: Slices are cut faces on a slant, never the whole food made small
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Every slice shows its cut face large, leans the same way and fills 12 to 14 pixels: wedges for apples and pears, half rounds for citrus, two coins for roots, a wedge with a high rim for pies, two cuts for meat, a striped fillet for fish. Slices of our own mods and 19 of other mods.
- Why: At 16 pixels the old slices looked like the whole item or like a bowl. A cut face with a rim of skin is the one thing a whole fruit does not have.
- Instead of: Recolouring the mods' slices: the drawing was the weak part.
- Where: `wildorchard/art_slices.py`, `tools/slice_art.py`
- To change it: Change the shape or the ramp there, run `wildorchard/art.py` or `slice_art.py`.

### VISUALS-071: Wild Orchard's food takes Ashen's tone
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Everything `art.py` paints except leaves, saplings and blossoms is stored at 0.86 of its brightness and 0.74 of its colour.
- Why: Our own mods are left out of the recolour, so their fruit was the brightest thing in a chest.
- Instead of: Taking the mod into the recolour: that would treat hand picked colours twice.
- Where: `ashen()` and `PLANT` in `wildorchard/art.py`
- To change it: The two numbers.

### VISUALS-072: Knives are one family, cleavers another
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: 39 knives and cleavers share angle, length, handle, bolster and light. Blade shape, material and accents stay each mod's own. All use `item/handheld`.
- Why: They lay side by side in the kitchen with five handle lengths and three angles.
- Instead of: Leaving the hand made Farmer's Delight ones as the master: their proportions fit no other blade shape. The Enchanter's Knife keeps its 3D model; machetes and sickles are weapons and stay.
- Where: `tools/knife_art.py`
- To change it: One line per knife in `K`.

### VISUALS-073: Immersive Engineering: warm steel, red-brown treated wood, one drawing per kind of metal thing
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: The steel ramp has no green in its light end, treated wood is a brown of its own instead of Create's dark oak, cloth and aluminium have ramps. Fire, lamps and red paint keep their colour. Ingots, nuggets, plates, dusts, raw lumps, rods, wires, coils, storage blocks and sheet metal are drawn from one template per kind.
- Why: The nearest shade rule had turned light steel green, cooled the fires and made cloth look like zinc. Metal items had a soft photo-like shading that no Ashen item has.
- Instead of: A new drawing for every machine: their textures are wrapped round 3D models, so only shades change there and no layout moves.
- Where: `tools/ie_style.py`, `tools/ie_metals.py`
- To change it: `RAMPS` for the look of the machines, `METAL` in `ie_metals.py` for the items.

### VISUALS-074: Scaffolding and models of Immersive Engineering are recoloured too
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Scaffolding, quoins, windmills, water wheel, wall mounts, connectors and carts go through the same ramps. The build had taken them for tint masks or did not know their folder.
- Why: Steel scaffolding stood beside recoloured steel in the mod's own colours.
- Instead of: Adding them to `Convergence Fixes`: that would commit the author's pixels.
- Where: `MASKED`, `MODELS`, `wants()` in `ie_style.py`; `extend_ashen.py`
- To change it: The two patterns.

### VISUALS-075: Gear of Alloy Gear, BetterEnd and BetterNether is one collection
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Each metal has a ramp, a second material and a make: bronze plain and riveted, brass with gear teeth and copper, constantan banded with steel, thallasium scaled, terminite horned with violet veins, aeternium crowned with a green core, cincinnasite inlaid with blue, nether ruby cut like a gem, flaming ruby burning. More tier, more work: plain ends of handles, then caps, then lit cores. The same rules paint item, loose head and worn armor.
- Why: The alloys were one iron set in three tints, and the worn armor of the two other mods was left in neon. Drawing all three views from one table keeps them alike.
- Instead of: Tinting Ashen's iron, as before. Aeternium keeps its red-brown handles and the Nether sets their blue ones: players know them by that.
- Where: `tools/gear_art.py`
- To change it: `M` for the metals, `ARMOR` for the shapes, `pattern()` for worn armor.

### VISUALS-076: A cast head has the outline of Create Weaponry's heads
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: All 17 metals share one silhouette per tool and differ in ramp and mark: vein, grain, rune, inlay, band, glowing core.
- Why: They come out of the same mould, and the cracks of broken heads are drawn for that outline. Silver, levitite, nimbusite and the four netherites were all the same near-white before.
- Instead of: Heads shaped like the finished tool of the other mod: that would need the mod's pixels.
- Where: `HEADS`, `cast()` in `tools/gear_art.py`
- To change it: The line of the metal.

### VISUALS-077: Crystalite is only calmed
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Worn crystalite and the two elytra of BetterEnd get the muted colours of their items. The drawing stays.
- Why: Violet and teal with crystals on one shoulder are its identity, and its texture has a layout of its own.
- Instead of: A new drawing.
- Where: `AURORA` in `extend_ashen.py`
- To change it: The numbers in the line below it.

### VISUALS-078: Food on the chopping board keeps its size and is really cut
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Pies and cakes are the mod's own block, cut into halves and quarters as Kaleidoscope does it; loaves into slabs; all other food is its picture, as thick as an item in the hand, cut into strips. The last cut shows one to three of the result. Apple, chocolate and berry pie, cake, pumpkin and kelp roll use the models that Kaleidoscope Compat already has.
- Why: The picture shrank with every cut, a pie lay there as a flat icon, and hoglin hide, the wheat book and red coral showed paper or a blue coral.
- Instead of: Own 3D models for 60 kinds of meat, flowers and hides.
- Where: `gen/board_models.py`, `BOARD_CAKES`, `BOARD_MODEL`, `BOARD_PICTURES` in `97b_one_kitchen.py`
- To change it: Add the food to one of the three tables, build Convergence again.

### VISUALS-079: Ores glow by masks of our own
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: One mask for each ore texture, its strength set by how bright the ore is. This changes how VISUALS-006 is done.
- Why: The shader only lit bright, saturated pixels, so most ores stayed black.
- Instead of: A higher strength in the shader, which only makes the bright ones brighter; emissive textures of Continuity, which are fully bright.
- Where: `tools/ore_glow.py`, `packpolish` OreGlow, EMISSIVE_ORES=0 in the shader settings
- To change it: `PLAIN`, `MAGIC` and `SEEN` in the script, then run it again.

### VISUALS-080: Fogged windows are hidden by what is in front
- Date, status: 2026-12-28, Active
- Decided by: user (the report), lead (how)
- Choice: Weather Glass keeps its fogged windows, drawn with the enlarged depth that the sun beams already use.
- Why: It draws after the shader pack, which leaves a depth of three quarters the size, so windows showed through roofs.
- Instead of: Turning the fog on windows off, or drawing the world at full size, which costs frames.
- Where: `shaderfixes`, WeatherGlassFogMixin, LateDepth; test `Frost`
- To change it: Take the mixin out of `shaderfixes.mixins.json`.

### VISUALS-081: No ground snow from the shader
- Date, status: 2026-12-29, Active
- Decided by: user (the wish), this agent (how)
- Choice: `ShaderSnow` is 0 by default, in the settings file and in every quality profile of the shader pack. Whoever wants it finds it in the shader's menu under Weather Effects.
- Why: The profiles High and up set it to 1, so picking a profile would have brought it back.
- Instead of: Only a line in the settings file.
- Where: `tools/packs/eclipse.patch` (settings.glsl, shaders.properties), `Eclipse Convergence.zip.txt`
- To change it: Set `ShaderSnow` to 1, 2 or 3.

### VISUALS-082: A steady depth for what is drawn after the shader
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: The depth that fogged windows and sun beams use is calculated at full size, without the small movement that the shader gives every frame, and the film on a pane is moved a little towards the viewer. This changes how VISUALS-080 is done.
- Why: The enlarged depth repeated every fourth row and moved with each frame, so panes hid their own frost in stripes that switched on and off.
- Instead of: Drawing the world at full size, which costs frames; no depth test, which shows windows through roofs again.
- Where: `shaderfixes`, LateDepth, WeatherGlassFogMixin; tests `Flicker` and `Frost`
- To change it: `polygonOffset` in WeatherGlassFogMixin; a smaller number brings the stripes back.

### VISUALS-083: Coloured light passes small blocks by their shape
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Every block that the shader does not know and that is no full cube lets its lamp light pass, more or less by how much of the block is filled; panels and slabs stop it only on their closed side.
- Why: The shader treats an unknown block as a solid cube, so shelves, chopping boards and cutting boards stood in a black cloud beside a lantern.
- Instead of: A list of block names, which misses the next mod.
- Where: `shaderfixes`, LightShapes, IrisLightShapesMixin; test `Shelves`
- To change it: List a block in the shader's `block.properties`; listed blocks are left alone.

### VISUALS-084: No flickering line at the top of the window
- Date, status: 2026-12-29, Active
- Decided by: user (the report), this agent (how)
- Choice: Every step of the shader that looks at neighbouring pixels stays inside the part of the buffer that is drawn in every frame: the drawn size minus 0.94 pixels.
- Why: The world fills three quarters of the buffer, and the picture shifts by up to 0.44 pixels from frame to frame. The last row is therefore drawn in some frames only, depending on the window's height. The sky beside it counted as the edge of a block and showed the raw noise of the clouds.
- Instead of: Drawing the world at full size, which costs frames.
- Where: `tools/packs/eclipse.patch` (composite1, composite4, composite5, composite6, composite11); test `EdgeLine`, with Voxy, in window sizes for all four remainders
- To change it: The lines with 0.94 in those files.

### VISUALS-085: What glows faintly keeps its own colour in the dark
- Date, status: 2026-12-29, Active
- Decided by: user (the wish), World Designer (how), this agent (checked)
- Choice: The shader's night vision, which turns dim things blue-grey, leaves out blocks that glow a little by themselves, such as ores.
- Why: The user wants the ores fainter and not blue; fainter masks alone turned blue.
- Instead of: No night vision at all, which changes every dark place.
- Where: `tools/packs/eclipse.patch` (composite, composite4, composite11); test `OreStill`
- To change it: The line with `purkinje *=` in composite11.

### VISUALS-086: Create: Atmospherics alone makes the clouds, out over the far land
- Date, status: 2027-01-01, Active
- Decided by: user (the wish), this agent (how)
- Choice: Atmospherics draws the clouds, with Complementary too, and its deck goes on for 4096 blocks over Voxy's land. Living Horizons' cloud settings are neutral.
- Why: The user wants one mod in charge. Living Horizons only changes Sodium's own clouds, which Atmospherics switches off, so its 85% opacity never showed; the value is 1.0 now in case that changes.
- Instead of: Complementary's own clouds (they know nothing of the weather); Distant Horizons, for which the mod's far clouds were made.
- Where: `config/aeronauticswinds-client.toml` (renderCloudsWithShaders, farCloudBand), `config/livinghorizons.json`, `shaderfixes` (FarClouds, VoxyFarCloudsMixin, AtmosphericsFarBandMixin); test `Clouds`
- To change it: farCloudBand = false leaves the far clouds out, renderCloudsWithShaders = false gives the shader its own clouds back. The Eclipse packs keep their own clouds either way.
