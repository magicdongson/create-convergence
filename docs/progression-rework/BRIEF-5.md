# Fifth brief

As Christopher gave it on 31 December 2026.

# Minecraft Modpack — Complete Integration, Overhaul, Fixes & Feature Development

**Target:** Minecraft 1.21.1, NeoForge

Implement all the following changes directly into the existing modpack, its custom mods, datapacks, resource packs, configurations, and supporting systems wherever appropriate.

This is a comprehensive modpack development and integration task. All requested features must be implemented against the actual installed project, not approximated using assumed mod versions, registry IDs, APIs, or placeholder functionality.

---

# 0. General Implementation Requirements

Before making any modifications, thoroughly inspect the existing project.

### Project inspection

- Identify the actual Minecraft, NeoForge, Java, and installed mod versions.
- Inspect the complete mod selection and identify relevant dependencies, APIs, registries, mixins, events, and compatibility systems.
- Examine existing custom mods, source code, datapacks, resource packs, configurations, recipes, questbook entries, and assets.
- Identify existing implementations that can be extended instead of creating duplicate systems.
- Inspect the existing progression, crafting, equipment, combat, magic, exploration, resource gathering, automation, and world-generation systems.
- Review existing rendering implementations, shader integrations, HUD layouts, GUI modifications, and resource-pack overrides.
- Identify potential conflicts between the requested changes and existing functionality before implementing anything.

### Development principles

1. Integrate changes into the existing project rather than creating unnecessary standalone mods.
2. Prefer modifying existing custom mods when appropriate.
3. Reuse existing APIs, systems, conventions, and infrastructure.
4. Avoid introducing new dependencies or downloads unless absolutely necessary.
5. Do not modify third-party JARs when an existing custom mod can provide the required compatibility.
6. Preserve existing functionality unless a specific change explicitly requires modifying it.
7. Maintain the modpack's progression, gameplay balance, and visual identity.
8. Avoid unnecessary rewrites, duplicated functionality, guessed registry IDs, and placeholder implementations.
9. Ensure server-authoritative behavior for gameplay mechanics and proper client/server synchronization.
10. Test implementations against the actual installed modpack, not just isolated development environments.

**Important:** A feature is not complete merely because its code compiles. It must be integrated, functional, and tested within the existing modpack.

---

# 1. Voxy SeedGen Integration and LOD Compatibility

Integrate [Voxy SeedGen](https://modrinth.com/mod/voxy-seedgen) into the modpack.

### Requirements

- Properly integrate and configure Voxy SeedGen with the existing world-generation and LOD systems.
- Investigate compatibility with every other installed LOD-related mod.
- Identify and resolve rendering conflicts, duplicate generation, data incompatibilities, and other issues.
- Ensure generated LOD data remains compatible with the existing world-generation pipeline.
- Most importantly, ensure generated LODs can still be transferred, imported, or otherwise used by the Diorama map mod.
- Preserve existing Diorama functionality and any established LOD-to-Diorama conversion workflow.
- Do not sacrifice compatibility with other LOD mods simply to get Voxy SeedGen working.
- Preserve existing world-generation settings and avoid unnecessary changes to terrain generation.

### Testing

Test the complete workflow:

1. Generate or load a world.
2. Generate the relevant LOD data using Voxy SeedGen.
3. Verify that the other installed LOD systems continue functioning.
4. Transfer, import, or convert the generated LOD data into Diorama.
5. Verify that Diorama displays the expected terrain information.
6. Check for rendering errors, missing data, and compatibility issues.

---

# 2. StructBlend Integration

Integrate [StructBlend](https://www.curseforge.com/minecraft/mc-mods/structblend).

### Requirements

- Investigate the mod's functionality, dependencies, compatibility, and intended integration.
- Ensure it works with existing structure-generation mods and world-generation configurations.
- Check for conflicts involving structure placement, blending, terrain transitions, and generation order.
- Preserve existing structure distribution and generation behavior unless changes are necessary for compatibility.
- Verify that it works alongside the other newly integrated world-generation and LOD systems.
- Ensure it does not introduce unwanted terrain modifications or interfere with existing structures.

### Testing

Verify structure generation, blending behavior, terrain transitions, and compatibility with existing world-generation systems.

---

# 3. Backpack Augment Audit and Redesign

Conduct a complete audit of the backpack augment roster in the context of the actual installed modpack.

The goal is not simply to recolor existing augments. Identify and redesign augments that are redundant, underwhelming, or effectively useless because other installed mods already provide the same functionality.

## 3.1 Audit and evaluation

Review every available backpack augment and document its current functionality.

Identify augments that:

- Duplicate abilities or features already provided by installed mods.
- Overlap heavily with existing equipment, accessories, spells, machines, or progression systems.
- Provide too little practical benefit to justify using an augment slot.
- Are outclassed by another augment or become irrelevant as the player progresses.
- Have effects that do not meaningfully contribute to the modpack's gameplay.

Consider the complete mod selection, including:

- Create automation and machinery.
- Combat and weapon systems.
- Magic and spellcasting.
- Exploration and mobility.
- Farming and resource gathering.
- Storage and inventory management.
- Equipment and accessories.
- Utility and quality-of-life systems.
- Existing progression and upgrade systems.

Do not redesign augments simply for the sake of changing them. Preserve augments that already have a distinct and worthwhile purpose.

## 3.2 Redesign and replacement functionality

Replace redundant or ineffective augment functionality with genuinely useful mechanics that fill gaps in the modpack.

Requirements:

- Give every redesigned augment a distinct identity and practical purpose.
- Avoid introducing another version of a mechanic players can already obtain through other equipment, accessories, spells, machines, or upgrades.
- Ensure redesigned augments have meaningful trade-offs and appropriate progression requirements.
- Consider interactions with other installed mods to prevent exploits, unintended stacking, or excessive power.
- Preserve appropriate balance across early, mid, and late-game progression.
- Update augment names, descriptions, recipes, textures, models, and progression requirements to reflect redesigned functionality.

## 3.3 Visual improvements

Improve and colorize the remaining backpack augments.

- Establish a consistent visual language across the entire augment roster.
- Create clear visual distinctions between augment types and tiers.
- Match the Ashen 16x aesthetic and the broader visual identity of Create: Convergence.
- Ensure textures and models render correctly in inventory screens, equipped backpacks, tooltips, and other relevant views.
- Preserve compatibility with the existing resource-pack and rendering setup.

## 3.4 Required audit deliverable

Create a complete augment audit table containing:

| Augment | Current functionality | Identified issue or overlap | Decision | Proposed redesign |
|---|---|---|---|---|

Include every existing augment.

For each augment, document:

- What it currently does.
- Why it is redundant, weak, or still useful.
- Whether it should be retained or redesigned.
- Specific replacement functionality, if applicable.

Use the actual installed augment roster and mod selection. Do not invent augment names or assume functionality without inspecting the relevant files and implementation.

---

# 4. Backpack Slot Locking Animation

Redesign the visual appearance and unlocking animation of locked backpack slots.

## 4.1 Locked appearance

- Display a chain running diagonally across each locked slot, forming an X.
- Place a prominent lock in the middle of the chain.
- Ensure the chain and lock are visually clear and consistent with the existing backpack UI.
- Match the backpack's existing visual style and the broader resource-pack aesthetic.

## 4.2 Unlocking animation

When a slot is unlocked:

- Animate the chain wiggling before breaking apart.
- Animate the broken chain falling away and disappearing off-screen.
- Make the lock participate in the animation where appropriate.
- Make the animation responsive and satisfying without unnecessarily delaying access to the newly unlocked slot.
- Ensure the animation plays when unlocking a slot, not every time the backpack interface is opened.

Preserve existing backpack functionality, slot unlocking logic, and UI interactions.

---

# 5. Iron's Spells Summon Bar HUD Positioning

Move the Iron's Spells 'n Spellbooks summon bar so that it appears directly underneath the Jade HUD.

### Requirements

- Inspect the existing HUD positioning and rendering implementation.
- Adjust the summon bar's position without breaking its functionality, animations, or visibility.
- Ensure the two HUD elements do not overlap.
- Account for different screen resolutions, GUI scales, and aspect ratios.
- Preserve the ability to configure or disable the relevant HUD elements where supported.
- Avoid hardcoded positioning that only works at one resolution.

Verify the placement across different GUI scales and screen dimensions.

---

# 6. Nexus-Style Interfaces for Workstations

Extend the Nexus interface improvements to relevant vanilla and modded workstation screens.

Include:

- Furnaces and furnace variants.
- Anvils.
- Other appropriate crafting, processing, and workstation interfaces.

### Requirements

- Apply the Nexus visual and interaction style consistently.
- Preserve each workstation's original functionality, recipe handling, inventory slots, progress indicators, and interactions.
- Adapt layouts to each screen rather than forcing every workstation into an identical interface.
- Ensure compatibility with other mods that modify or extend these screens.
- Avoid visual clutter and maintain a clean, readable interface.
- Preserve existing GUI scaling and responsive behavior.
- Audit available workstation screens and implement improvements wherever appropriate and technically supported.

Do not compromise workstation functionality for visual consistency.

---

# 7. Nexus Recipe Scrolling Improvements

Make Nexus recipe navigation compatible with click-and-drag scrolling.

### Requirements

- Allow users to click and drag the scroll area to browse recipes.
- Support dragging through both recipe lists and grids where applicable.
- Preserve existing mouse-wheel scrolling.
- Ensure dragging feels smooth and responsive.
- Prevent accidental recipe selection while dragging.
- Handle mouse release correctly, including when the cursor leaves the scroll area.
- Ensure the interaction works with different GUI scales and screen resolutions.
- Preserve existing recipe selection and navigation functionality.

Test both mouse-wheel and click-and-drag navigation.

---

# 8. Player Spell Protection for Owned Entities

Prevent players from damaging their own tamed or player-owned entities with spells they cast.

### Requirements

Apply ownership protection to:

- Direct spell hits.
- Spell projectiles.
- Area-of-effect spell damage.
- Other applicable spell damage implementations.

Correctly identify the entity's owner and the player responsible for the spell.

### Protection rules

- Protect only the player's own tamed or player-owned entities.
- Do not grant blanket immunity to all tamed entities.
- Do not prevent legitimate damage from other players or hostile sources.
- Preserve normal spell damage against hostile mobs and valid targets.
- Avoid unintended protection against unrelated damage types.

### Technical requirements

- Ensure the protection is server-authoritative.
- Ensure it works correctly in multiplayer.
- Check compatibility with existing pet, companion, summon, and ownership systems.
- Handle indirect damage sources correctly by tracking the responsible caster.
- Avoid bypasses through projectile or area-of-effect damage.

Test different spell types, ownership relationships, and multiplayer scenarios.

---

# 9. Wolfram Nugget Quest Recipe Fluid Fix

Fix the Create recipe displayed in the questbook for obtaining Wolfram Nuggets.

### Current issue

The quest display incorrectly shows water as the required fluid.

### Required behavior

- Correct the displayed fluid to lava, matching the intended Create recipe.
- Inspect the actual recipe definition and questbook entry to determine whether the issue originates in the recipe itself, quest data, or recipe-display integration.
- Ensure the corrected recipe is consistent across the questbook and EMI.
- Verify that the actual crafting or processing behavior uses the intended fluid.
- Avoid changing unrelated recipes or processing requirements.

Test both actual recipe execution and its displayed information.

---

# 10. Clogger Spawning in Previously Explored Areas

Adjust Clogger spawning so that new Cloggers can appear in previously explored and generated areas, rather than being restricted to newly explored terrain.

### Investigation

- Investigate the current spawning implementation.
- Identify why previously explored areas are excluded.
- Determine whether the issue involves chunk generation, spawn eligibility, spawn checks, persistent chunk data, or other restrictions.

### Required behavior

- Allow eligible existing chunks to support future Clogger spawns.
- Preserve the intended rarity of Cloggers. They should remain uncommon.
- Do not solve this by indiscriminately increasing global spawn rates.
- Preserve existing biome, environmental, light-level, and other intended spawn conditions.
- Respect normal mob caps.
- Avoid excessive spawning or repeated spawn attempts.
- Ensure the change works in existing worlds without requiring players to generate new terrain.
- Ensure newly explored and previously explored areas follow consistent spawning rules.

Test both previously explored and newly generated chunks.

---

# 11. Voxel Food Model Overhaul

The current voxel food models are excessively complicated and visually cluttered.

Completely revisit and redesign the voxel food models in the custom voxel model resource pack.

### Requirements

- Use the existing placeable food models throughout the modpack as the primary visual inspiration.
- Examine their proportions, silhouettes, level of detail, color distribution, and overall visual language.
- Rework the voxel food models to be considerably simpler, cleaner, and more recognizable.
- Avoid unnecessary geometry, excessive voxel detail, and overly complicated shapes.
- Maintain recognizable food silhouettes and appropriate visual differences between food types.
- Ensure models remain visually appealing when held, placed, and viewed in-world.
- Maintain consistency across the entire food collection rather than redesigning individual items in isolation.

The goal is to make the voxel food models feel like they belong alongside the existing placeable food models.

---

# 12. Missing Explosion Textures

Every explosion texture is currently missing.

Investigate and fix all missing explosion textures across the modpack.

### Requirements

- Identify every affected explosion texture, including those belonging to custom mods, weapons, projectiles, and explosion effects.
- Determine whether the problem originates from:
  - Missing resource files.
  - Incorrect texture paths.
  - Model references.
  - Resource-pack overrides.
  - Incompatible rendering implementations.
- Restore or recreate the necessary textures.
- Ensure textures load correctly in-game and are not replaced by missing-texture placeholders.
- Preserve the intended visual appearance of each explosion.
- Check all relevant explosion effects rather than fixing only the first visible occurrence.
- Verify compatibility with the existing rendering and resource-pack setup.

Do not consider this complete until every affected explosion texture has been checked.

---

# 13. Complete 3D Resource Pack Overhaul

Heavily redesign and refine the existing 3D resource pack using [Tools and Utilities](https://modrinth.com/resourcepack/tools-and-utils) as the primary visual inspiration.

### Reference analysis

Study the reference resource pack's:

- Modeling style.
- Geometry.
- Proportions.
- Textures.
- Silhouettes.
- Approach to converting items into 3D models.
- Overall visual consistency.

Apply a similarly cohesive visual direction throughout the existing resource pack.

### Redesign requirements

- Heavily emphasize the reference pack's modeling philosophy and visual quality without directly copying its assets.
- Revisit existing 3D models and identify opportunities to improve proportions, silhouettes, geometry, and texturing.
- Avoid models that look unnecessarily bulky, excessively detailed, or inconsistent with the reference aesthetic.
- Maintain compatibility with existing modpack textures, item models, animations, and resource-pack overrides.
- Ensure models look appropriate in first-person, third-person, inventory, and dropped-item views.
- Maintain consistency across vanilla and modded items wherever they fall within the resource pack's scope.
- Preserve functionality and visual clarity.

The finished pack should feel like one coherent 3D modeling project rather than a collection of unrelated models.

Coordinate this overhaul with the voxel food model redesign and other visual improvements to maintain a unified aesthetic.

---

# 14. Wolfram Mining Compatibility

Wolfram must be capable of mining Mythril.

### Requirements

- Investigate the existing mining-level and tool-tier systems.
- Adjust Wolfram's mining capability so that it can successfully mine Mythril.
- Ensure the change works with the existing progression and tool-tier configuration.
- Preserve the intended material hierarchy.
- Avoid unintentionally granting Wolfram unrelated mining capabilities.
- Verify that Mythril blocks drop correctly when mined with Wolfram.
- Ensure the actual mining behavior matches the configured mining tier.

Test Wolfram against Mythril and relevant neighboring material tiers.

---

# 15. Mining Power Tooltips and Jade Integration

Add mining-power information to all pickaxes.

### Pickaxe tooltips

- Display the mining power of every pickaxe in its item tooltip.
- Ensure the information accurately reflects the pickaxe's actual mining capability.
- Include both vanilla and modded pickaxes.

### Jade integration

- Integrate mining-power information into Jade's block information display.
- When looking at a mineable block, Jade should display the mining power required to mine it.
- Make the information easy to understand and consistent with the existing tooltip presentation.

### Technical requirements

- Obtain values dynamically from the relevant tool and block properties wherever possible rather than manually hardcoding them.
- Account for custom tools, modded materials, and existing mining-tier modifications.
- Avoid displaying misleading values when a tool or block does not expose a conventional mining-power property.
- Preserve existing Jade functionality and compatibility with other Jade extensions.

Test that displayed values match actual mining behavior.

---

# 16. Atmospheric Events and Shader Compatibility

Atmospheric events currently lose visual features or behave differently depending on whether shaders are enabled or disabled.

Investigate and fix these inconsistencies.

### Investigation

- Identify which atmospheric event features disappear, degrade, or behave incorrectly when shaders are enabled.
- Compare event rendering with shaders enabled and disabled.
- Determine whether the issue involves:
  - Particle rendering.
  - Post-processing.
  - Weather effects.
  - Lighting.
  - Transparency.
  - Fog.
  - Shader compatibility.
  - Rendering pipelines.
  - Other relevant visual systems.

### Requirements

- Restore missing features and preserve the intended appearance and behavior of atmospheric events.
- Extend shader compatibility to every shader included in the modpack, not just one specific shader.
- Ensure atmospheric events retain their visual features across supported shader configurations.
- Preserve performance and avoid unnecessary rendering overhead.
- Do not simply disable problematic effects when shaders are active as a workaround.
- Preserve normal functionality when shaders are disabled.

### Testing

Test every atmospheric event with:

1. Shaders disabled.
2. Each shader option included in the modpack enabled.
3. Relevant weather, lighting, and environmental conditions.
4. Different graphics settings where they affect rendering.

Document any genuine limitations of individual shader implementations.

---

# 17. Temporary Boss Spawn Waypoints and Chat Notifications

Implement temporary waypoints for boss spawn notifications.

### Required behavior

When a boss spawns:

- Automatically create a temporary waypoint identifying its location.
- Display the boss's coordinates in chat as part of the spawn notification.
- Ensure the waypoint is clearly associated with the corresponding boss.
- Preserve existing boss spawn notifications and other waypoint functionality.

### Waypoint lifecycle

Automatically remove the waypoint when the corresponding boss:

- Despawns.
- Dies.
- Is otherwise no longer present in the world.

### Technical requirements

- Investigate the most reliable way to track boss entity state and waypoint lifecycle.
- Avoid leaving stale waypoints behind after an encounter ends.
- Handle multiple bosses and simultaneous boss encounters correctly.
- Prevent duplicate notifications and duplicate waypoints for the same spawn event.
- Ensure the system works in multiplayer and dedicated-server environments.
- Correctly associate each waypoint with its corresponding boss entity.
- Handle dimension changes and entity removal appropriately.

The waypoint should exist only for the duration of the relevant boss encounter.

---

# 18. Molten Alloy Basin Recipe Logic

Improve basin alloying logic so that compatible molten metals can form alloys when heated, even if they were initially placed into the basin separately.

### Current issue

Two molten metals can exist together in a basin without being mixed.

If a recipe exists that combines those metals into an alloy when heated, the basin should still recognize and execute that recipe.

### Required behavior

- Detect when multiple compatible molten metals are present in a basin.
- Check whether their combined contents match an existing alloy recipe.
- If a valid alloy recipe exists and the basin is subsequently heated, automatically process the contents into the resulting alloy.
- Do not require the metals to be introduced simultaneously or in a particular order.
- Apply this logic to all applicable alloy recipes rather than implementing isolated fixes for individual metals.
- Preserve existing recipe conditions, required quantities, fluid compatibility, and processing requirements.
- Ensure unrelated molten metals do not combine without a valid recipe.
- Prevent incorrect duplication, fluid loss, or unintended recipe execution.
- Preserve existing basin behavior for recipes that do not involve alloying.

### Testing

Test:

- Different input orders.
- Different heating sequences.
- Correct and incorrect quantities.
- Valid and invalid metal combinations.
- Partial and complete recipe inputs.
- Existing alloy recipes.
- Existing non-alloy basin recipes.

Ensure processing is deterministic and cannot duplicate materials.

---

# 19. Everfull Urn — Purified Water Canteen Integration

Implement a custom compatibility feature allowing the Everfull Urn (`thaumaturge:everfull_urn`) to fill canteens with purified water.

### Implementation location

- Implement this in one of the existing custom mods, preferably `worldrules` if appropriate.
- Do not modify the Thaumaturge or Legendary Survival Overhaul JARs.
- Do not introduce additional downloads or dependencies.
- Preserve all existing Everfull Urn functionality.

## 19.1 Required interaction

When right-clicking a placed Everfull Urn with an empty or partially filled Canteen or Large Canteen from Legendary Survival Overhaul:

- Fill the canteen completely.
- The resulting water must be purified.
- If the canteen already contains dirty water, replace or purify that water as part of the filling operation.
- Support both standard Canteens and Large Canteens.
- Play the normal canteen filling sound.

## 19.2 Enchantment and item-data preservation

- Respect the Reservoir enchantment's additional capacity.
- Calculate the correct full capacity, including Reservoir's bonus.
- Preserve the canteen's existing enchantments.
- Preserve custom names, metadata, and all other relevant item data.
- Avoid replacing the item with a freshly generated canteen that loses existing properties.

## 19.3 Interaction restrictions

- Do nothing if the canteen is already full and contains purified water.
- Only affect the two supported canteen types.
- Glass bottles must continue functioning exactly as before.
- Buckets must continue functioning exactly as before.
- Pipes and other fluid interactions must remain unchanged.
- The Everfull Urn's existing automatic filling functionality must remain unchanged.

## 19.4 Quest and documentation

- If the Everfull Urn has an associated quest, update its description or instructions to mention its ability to fill Legendary Survival Overhaul canteens with purified water.
- Add the feature to the changelog for the next update.

## 19.5 Testing requirements

Test both Canteen and Large Canteen variants under the following conditions:

| Test case | Expected result |
|---|---|
| Empty canteen | Filled completely with purified water |
| Partially filled canteen | Filled completely with purified water |
| Canteen containing dirty water | Water becomes purified and canteen is filled |
| Full purified canteen | No changes |
| Canteen with Reservoir | Correct additional capacity respected |
| Canteen with other enchantments | Enchantments preserved |
| Canteen with custom name | Name preserved |
| Glass bottle | Existing behavior unchanged |
| Bucket | Existing behavior unchanged |
| Pipe interaction | Existing behavior unchanged |

Additionally:

- Verify the implementation works on a dedicated server.
- Verify correct synchronization between server and client.
- Ensure no item duplication, fluid duplication, or unintended item-data loss occurs.
- Test both canteen sizes with relevant enchantment configurations.

**Release restriction:** Implement and save this feature for the next update. Do not publish or release it, restart the server, or make changes to the user's PC without obtaining explicit permission first.

---

# 20. Complete Integration, Regression Testing, and Delivery

After implementing all requested changes, test them together within the actual modpack.

Do not treat individual features as complete without verifying their interactions with the rest of the project.

## 20.1 Integration and compatibility checks

Verify:

- All newly integrated mods work with the existing modpack.
- Voxy SeedGen and StructBlend work with existing world-generation systems.
- LOD generation and Diorama workflows remain functional.
- Existing mod dependencies remain satisfied.
- No dependency, mixin, rendering, or resource-pack conflicts are introduced.
- Existing custom mods continue functioning.
- Backpack augments do not conflict with existing equipment, spells, machines, or progression.
- HUD modifications do not overlap or break other HUD elements.
- Nexus interfaces preserve workstation functionality.
- Spell protection correctly respects ownership systems.
- Recipe modifications work in both actual processing and recipe-display interfaces.
- Clogger spawning remains balanced in existing and newly generated terrain.
- Mining-power displays accurately represent actual mining behavior.
- Atmospheric events remain functional across supported shader configurations.
- Boss waypoints correctly track entity lifecycles.
- Molten alloy recipes do not cause duplication or unintended processing.
- Everfull Urn compatibility preserves all existing item and fluid interactions.

## 20.2 Visual and asset verification

Verify:

- Every backpack augment has been audited and classified as retain or redesign.
- Redundant and ineffective augments have meaningful replacement functionality.
- Augment textures, models, names, descriptions, and recipes are updated.
- Augments maintain appropriate progression and balance.
- Backpack locking visuals and unlocking animations work correctly.
- Iron's Spells summon bar appears directly beneath Jade without overlapping.
- Nexus-style interfaces work across supported workstation screens.
- Voxel food models have been simplified and visually unified.
- Explosion textures load correctly across all affected effects.
- The 3D resource pack has consistent modeling and texturing.
- Models render correctly in first-person, third-person, inventory, and dropped-item views.
- No missing-texture placeholders or broken model references remain.

## 20.3 Gameplay verification

Verify:

- Players cannot damage their own tamed entities with their spells.
- Other players and hostile sources can still damage valid targets normally.
- Nexus recipe scrolling supports both mouse-wheel and click-and-drag navigation.
- Wolfram Nugget quest recipes display lava instead of water.
- Actual Wolfram Nugget processing uses the intended fluid.
- Cloggers can spawn in previously explored areas while remaining uncommon.
- Wolfram can successfully mine Mythril and obtain the correct drops.
- Pickaxe tooltips and Jade mining requirements match actual mining behavior.
- Boss notifications and temporary waypoints correctly follow boss encounters.
- Compatible molten metals alloy correctly regardless of insertion order.
- Everfull Urn fills supported canteens with purified water while preserving item data and enchantments.

## 20.4 Multiplayer and dedicated-server testing

Where applicable, verify:

- Server-authoritative gameplay mechanics.
- Correct client/server synchronization.
- Ownership checks.
- Spell damage protection.
- Boss waypoint synchronization and cleanup.
- Clogger spawning behavior.
- Recipe processing.
- Everfull Urn interactions.
- No duplicated items, fluids, or entities.
- No client-only assumptions in server-side implementations.

## 20.5 Logging and regression testing

- Review logs for errors, warnings, missing assets, and unexpected behavior.
- Check for broken mixins and failed injections.
- Check for missing registry entries and invalid resource references.
- Check recipe loading and questbook integration.
- Check shader and rendering errors.
- Check multiplayer synchronization and networking errors.
- Resolve regressions introduced by the changes.
- Retest affected systems after making compatibility fixes.

## 20.6 Final deliverables

Provide a comprehensive implementation report containing:

1. **Backpack augment audit:** Complete table of every existing augment, its original functionality, identified issues, retain/redesign decision, and proposed or implemented replacement.
2. **Implemented augment changes:** Names, functionality, balance considerations, recipes, and progression requirements.
3. **Integration report:** Voxy SeedGen, StructBlend, LOD compatibility, and Diorama workflow.
4. **Visual overhaul report:** Backpack UI, food models, 3D resource pack, explosion textures, and other asset changes.
5. **UI and HUD report:** Nexus workstation interfaces, recipe scrolling, and Iron's Spells summon bar.
6. **Gameplay report:** Spell ownership protection, Clogger spawning, Wolfram mining, mining-power displays, and boss waypoints.
7. **Recipe and processing report:** Wolfram Nugget quest correction, molten alloy basin improvements, and Everfull Urn integration.
8. **Modified files:** List all modified source files, assets, models, textures, configurations, recipes, datapacks, and other project files.
9. **Testing results:** Document what was tested, how it was tested, and whether each requirement passed.
10. **Compatibility limitations:** Clearly identify anything that could not be implemented or verified and explain why.
11. **Changelog:** Update the changelog with all implemented features and fixes for the next update.

---

# FINAL DEVELOPMENT AND RELEASE RESTRICTIONS

**Implementation and testing are authorized. Publishing, releasing, restarting the server, and modifying the user's PC are not authorized without explicit permission.**

- Implement and save completed work for the next update.
- Do not publish or release the modpack or its changes.
- Do not restart the server.
- Do not make changes to the user's PC without explicit authorization.
- Do not perform destructive operations or overwrite important existing files without appropriate safeguards.
- Preserve the existing project and its working state.
- Do not claim a feature is complete if it has only been partially implemented or compiled without functional testing.
- Clearly distinguish implemented, tested, partially implemented, and unverified features.

**The task is not complete merely because the changes compile. Every requested feature must be implemented, integrated, and tested against the actual existing Minecraft 1.21.1 NeoForge modpack.**

The final result should be a cohesive, stable, balanced, and visually consistent modpack update in which all requested systems work together without introducing regressions or sacrificing existing functionality.
