# Brief 6 (2027-01-01): visual, UI, compatibility and gameplay polish

Text of the PDF, as given. The screenshot is a friend's bug list; its own words are at the end.

```
                 CREATE: CONVERGENCE

                           VISUAL, UI, COMPATIBILITY & GAMEPLAY POLISH

                                          Implementation prompt • Minecraft 1.21.1 • NeoForge

Master implementation prompt

Implement the following fixes and improvements in the existing Create: Convergence modpack (Minecraft 1.21.1,
NeoForge). Treat the attached reference screenshot and its embedded images as visual evidence of the reported problems
—not as permission to make unrelated redesigns. Before changing anything, inspect the actual installed mod versions,
resource packs, shader packs, configs, datapacks, KubeJS scripts, recipes, item models, entity renderers, accessory-slot
systems, UI integrations, and compatibility layers. Confirm which mod or asset is responsible for each issue. Preserve the
pack's established Ashen/Convergence visual identity, progression, balance, and intended mod interactions. Do not make
superficial visual imitations where real functionality or compatibility is requested.

1. Create Weaponry item models and held-item orientation

Audit the Create Weaponry tinkering weapons and their resource-pack models. Some voxel-style item sprites/models look
bad like the redstone repeater, and the weapons are reportedly held in the wrong orientation—appearing to be gripped by
the blade rather than by the handle. Correct item geometry, texture readability, display transforms, hand transforms, and
first-/third-person presentation so each weapon is held naturally by its intended grip. Improve sprites/models while
retaining a coherent voxel-art style and clear silhouettes. Check GUI, ground, frame, offhand, first-person, and third-person
render contexts; avoid fixing one context at the expense of another.

2. Voxel-pack accessory alignment

Fix the Create goggles/accessory rendering issue shown in the reference: with the voxel resource pack active, the goggles
visibly float or sit incorrectly relative to the character. Identify the accessory renderer, model transform, attachment point,
and any resource-pack-specific override involved. Align the goggles correctly on the player model across supported player
models, poses, perspectives, and compatible cosmetic/accessory systems. Preserve the intended appearance and do not
hard-code a single player skin or model.

3. Solar eclipse and shader compatibility

The solar-eclipse moon/disc does not match the shader-rendered sun in apparent size and/or shape. Investigate the eclipse
texture, celestial rendering, shader uniforms, and shader-pack compatibility. Make the eclipse visually consistent with the
sun's apparent scale and intended shape across every shader style supported by the pack, including the configured shader
and relevant fallback styles. Test with shaders enabled and disabled and avoid shader-specific fixes that break other
supported packs.

4. Nexus furnace interfaces must be functional

The furnace interface shown in the reference is styled like Nexus but is not fully integrated into Nexus. Integrate supported
furnace-type screens (including the Blast Furnace interface shown) into the actual Nexus UI system, using its real layout,
interaction, navigation, theming, slot behavior, tooltips, and screen conventions. Do not merely apply Nexus colors or
decorate the vanilla/modded screen. Preserve all furnace functionality, recipe display, input/output behavior, progress
indicators, inventory interactions, and compatibility with relevant furnace mods. Audit other furnace variants so the
implementation is consistent.

5. Enchantment description duplication and accuracy

Some enchantment descriptions appear twice, likely because two overlapping mods or integrations both register or inject
tooltip descriptions. Trace the source of the duplicate text and ensure each enchantment receives one authoritative,
correctly formatted description. Do not globally suppress legitimate tooltip content. Audit affected enchantments, including
the reported Skewer III and Lethal Shard entries, against their actual registered behavior and configuration. The screenshot
text indicates that Skewer increases the number of additional targets pierced by thrown tridents and spears per
enchantment level; verify the exact implementation and describe it accurately. The Lethal Shard description is not fully
legible in the reference, so inspect the in-game definition rather than guessing.

6. Black cloud rendering / visual artifacts

Investigate the black cloud artifacts visible in the reference screenshot. Determine whether the cause is the resource pack,
shader, cloud renderer, weather effect, dimension rendering, or a mod compatibility issue. Fix the underlying rendering
problem and verify normal cloud appearance across relevant weather, biome, dimension, shader, and graphics
configurations. Do not hide clouds or disable an entire visual feature as a workaround unless that is an existing user-
configurable option.

7. Zebra appearance variation and world-tier quest information

Give zebras meaningfully varied stripe patterns. At minimum, provide dozens of distinct, visually recognizable stripe
variations, distributed so that zebras do not all look identical. Prefer a robust variation system (for example, deterministic
pattern variants or a suitable texture/model system) that keeps each individual zebra's pattern stable rather than changing
randomly every render. Also add clear information about the modpack's world tiers to the quest book: explain what the
tiers mean, how players progress between them, and relevant gameplay implications. Derive exact tier names,
requirements, and effects from the installed pack's actual progression systems; do not invent mechanics.

8. Boss waypoint behavior

Change boss waypoint visibility so a boss waypoint disappears from the active world/map display when the player is more
than 200 blocks away. Preserve the waypoint coordinates in chat as requested, so players can still refer back to the
location. Confirm whether the waypoint system supports distance-based visibility and implement the behavior at the
appropriate layer. Clarify and test boundary behavior around 200 blocks, dimension changes, reconnects, and multiple boss
waypoints. Do not delete stored coordinates when only visibility should change.

9. Explosion textures on AMD/Linux

Investigate missing explosion textures, reported especially on AMD GPUs and Linux. Identify the exact effect,
texture/material, render path, shader interaction, and platform-specific trigger. Fix missing asset references, unsupported
formats, pipeline assumptions, or compatibility issues at their source. Test on AMD/Linux where possible, and also verify
NVIDIA and other supported graphics configurations. Do not treat this as an AMD-only texture replacement if the
underlying issue affects other systems.
10. Draggable Nexus recipe-window bar

Make the small bar/handle beside the recipe window draggable within the Nexus interface. It should respond predictably to
mouse input, move the intended panel or window, remain within sensible screen bounds, and not interfere with recipe
clicks, scrolling, tooltips, or other UI controls. Follow Nexus's existing interaction and layout conventions and ensure the
behavior works at supported GUI scales and screen resolutions.

11. Offgrid and framed-glass connected textures

Ensure Offgrid blocks and framed glass panes use their correct connected textures and weathered-glass effects. Verify edge,
corner, interior, isolated, pane-to-pane, and block-to-pane connections as applicable. Make sure the intended
weathering/transparency/reflection effects render on both NVIDIA and AMD GPUs, including Linux. Inspect resource-pack
CTM definitions, model predicates, render layers, shader hooks, and mod-specific connected-texture compatibility.
Preserve correct transparency and avoid opaque seams, broken borders, or inconsistent joins.

12. Backpack slot theme and SwitchUp integration

Restyle backpack slots and related locked-slot visuals so they match the Nexus theme, including the lock
appearance/animation and consistent slot states. Integrate SwitchUp with Nexus tool slots so its tool-selection behavior
works with the actual Nexus slot system rather than only visually resembling it. The reference describes SwitchUp as
selecting the best tool for the block being mined and switching back after the player stops, with a short delay. Verify the
installed SwitchUp implementation and ensure the integration respects Nexus slot rules, tool availability, player input, and
existing backpack functionality. Avoid duplicate slot systems or conflicting keybinds.

13. Molten-metal ingot recipes

Ensure every molten metal supported by the pack has a valid ingot-casting/production recipe using ingot-shaped casts or
the appropriate equivalent pattern. Audit all registered molten-metal fluids and their corresponding ingot items. Add only
missing recipes, use the correct material/fluid mappings and temperatures or processing requirements where applicable,
and prevent duplicate, exploitable, or progression-breaking recipes. Confirm that each recipe works in the intended casting
equipment and that outputs match the pack's material conventions.

Implementation requirements and acceptance tests

• Inventory installed versions and identify the owner of each affected feature before editing.
• Use the screenshot as a visual reference and inspect the actual in-game assets/screens where possible.
• Prefer targeted fixes in the responsible mod configuration, resource-pack assets, scripts, or compatibility layer; avoid

     unnecessary mod replacement.
• Preserve existing progression, recipe balance, multiplayer behavior, and compatibility with the pack's supported shader

     and GPU configurations.
• Do not invent item IDs, enchantment effects, world-tier rules, recipe mappings, or API hooks. Verify them in installed

     files and source/API documentation.
• Check logs for missing textures, model bake errors, shader compile errors, renderer exceptions, and duplicate tooltip

     registrations.
• Test relevant UI interactions, player perspectives, accessory alignment, item transforms, dimensions, weather, shader

     states, GPU paths, and recipe outputs.
• Keep changes modular and documented. Report files changed, root causes, compatibility decisions, tests performed,

     and unresolved limitations.
• Do not mark a task complete merely because the visual symptom is hidden; verify the underlying behavior and
     regression-test nearby systems.

Visual reference supplied by the user

The original combined screenshot is embedded below. Use it to identify the reported symptoms and compare before/after
results. The individual issue descriptions above are the authoritative task list.
Original reference screenshot (1431 × 1833 pixels)
Reference-image interpretation notes

• Top reference: voxel-style Create Weaponry item appearance/held orientation, alongside unusual LOD visual artifacts.
• Character reference: Create goggles floating or misaligned when the voxel resource pack is enabled.
• Sky reference: solar eclipse scale/shape mismatch under shader rendering.
• Interface reference: Blast Furnace screen needs genuine Nexus functionality and integration.
• Terrain reference: black cloud/sky rendering artifacts.
• Building reference: Offgrid and framed-glass connected textures and weathered-glass effects.
• Backpack reference: Nexus-themed locked slots and SwitchUp compatibility with Nexus tool slots.

Important: the screenshot is a combined issue report. Some small text is difficult to read at the provided resolution; where
a detail is unclear, inspect the live modpack implementation and do not guess.
```

## The words in the screenshot

- resource pack Convergence Voxel Items has some items that look bad like the redstone repeater; all Create Weaponry tinkering weapons are held by the player wrong, by the blade, in the wrong orientation; please fix and improve their sprites somewhat
- weird LOD visual bugs, investigate/fix (four pictures: pieces of far land and trees floating in the sky, by day, in fog, at night)
- with the voxel pack Create goggles float off the character; ensure proper accessory alignment
- solar eclipse moon does not match the shader sun in size or shape; fix for all shader styles
- new Nexus UIs for furnaces etc. need to be part of Nexus with full Nexus functionality, not just styled after it
- some enchantment descriptions are doubled, likely two overlapping mods (Skewer III: "Thrown tridents and spears pierce one extra target per level." and "[Left Shift] What it does")
- some clouds appear black from above
- make all zebras have unique stripes or at least dozens of variations
- include information about world tiers in the quest book
- make boss waypoints disappear if the player goes 200 blocks away from them, leave the coords in chat though
- explosion textures are still missing on AMD cards, especially on Linux
- make the little bar next to the recipe window draggable in Nexus
- make sure Offgrid and framed glass panes have the correct connected textures and weathered glass effects on both NVIDIA and AMD
- make the locks on the backpack slots match Nexus' theme
- make "switchup" work with Nexus' tool slots
- make sure all molten metals have an ingot recipe, using ingot patterns or something else
