# CREATE: CONVERGENCE — COMPLETE GAMEPLAY, COMBAT, WORLD, VISUALS & PROGRESSION OVERHAUL

## Project Objective

Implement the following comprehensive improvements in the Minecraft 1.21.1 NeoForge modpack, Create: Convergence.

This is a unified implementation task covering quests, progression, item discovery, combat, weapons, rendering, weather, world systems, Create automation, storage, maps, and cross-mod compatibility.

Treat every section as part of one cohesive modpack rather than a collection of unrelated fixes. The objective is to improve the overall gameplay experience while preserving the modpack's established identity, progression, balance, and visual direction.

### Core implementation requirements

Before making changes:

- Inspect the actual installed Minecraft, NeoForge, mod, resource-pack, shader, and dependency versions.
- Inspect existing configurations, datapacks, recipes, loot tables, item registrations, entity definitions, models, textures, animations, sound events, and custom code.
- Identify the actual cause of each reported issue before implementing a fix.
- Verify real item IDs, block IDs, entity IDs, registry names, tags, and resource locations. Never invent identifiers.
- Prefer existing mod APIs, configuration options, and compatibility systems over unnecessary custom implementations.
- Avoid duplicating functionality already provided by installed mods.
- Preserve existing worlds and player data wherever possible.
- Do not remove entire mods when a targeted compatibility fix or content-specific adjustment is possible.
- Do not introduce progression shortcuts, unintended resource duplication, or combat exploits.
- Test the final implementation in actual gameplay, including multiplayer where relevant.

Use the Ashen resource pack and the existing Convergence aesthetic as the primary visual references. Maintain consistency across vanilla and modded content.

---

# PART I — QUESTS, PROGRESSION & ITEM DISCOVERY

## 1. Fix the Void Metal Ingot Quest

The Void Metal Ingot quest is currently not functioning correctly.

Investigate the exact cause.

- Verify the correct Void Metal Ingot registry ID.
- Inspect its namespace, tags, item components, and any relevant NBT requirements.
- Check the quest's detection conditions and completion triggers.
- Determine whether the issue comes from an incorrect item reference, missing dependency, outdated quest definition, or incorrect item-detection logic.
- Ensure the quest recognizes the actual item obtained through normal gameplay.
- Verify that crafting, obtaining, and consuming or using the item do not cause incorrect quest behavior.
- Preserve the intended progression requirements and rewards.

**Acceptance criteria:** The Void Metal Ingot quest should complete reliably when the player obtains the correct item.

## 2. Complete Questbook Audit

Perform a comprehensive audit of the entire FTB Quests progression system.

Inspect every quest, chapter, dependency, reward, and completion condition.

### Validate quest references

Check every quest for:

- Correct item and block IDs.
- Correct entity and advancement references.
- Valid recipe references.
- Correct tags and item components.
- Valid quest dependencies.
- Correct completion conditions.
- Valid reward definitions.
- Missing or outdated references.
- Duplicate or redundant objectives.
- Unreachable or impossible objectives.

### Progression validation

Identify:

- Quests that can be completed without completing their intended prerequisites.
- Missing dependencies between related objectives.
- Objectives that require unavailable items.
- Recipes that are not introduced or explained appropriately.
- Rewards that bypass important progression.
- Missing milestones for major mod systems.
- Chapters that contain incomplete or disconnected progression paths.

Ensure that Create manufacturing, magic, combat, exploration, boss encounters, and dimensional progression connect logically.

### Automated validation

Where possible, create a validation process that checks quest definitions against actual registries, recipes, advancements, and loot tables.

Generate a report identifying:

- Quest name and identifier.
- Problematic reference.
- Cause of the issue.
- Implemented correction.
- Any remaining limitation.

Do not silently delete broken quests. Repair them or replace them with appropriate alternatives while preserving their intended purpose.

## 3. Comprehensive Item Categorization and Search

Create a comprehensive categorization system for vanilla and modded items.

The objective is to make item discovery and filtering much more useful throughout the modpack.

### Required categories

Organize items into appropriate categories, including:

- Weapons.
- Armor.
- Tools.
- Accessories.
- Food.
- Cooking ingredients.
- Potions and consumables.
- Magic equipment.
- Spellbooks and tomes.
- Wands and staffs.
- Ores and raw materials.
- Ingots and metals.
- Gems and crystals.
- Building blocks.
- Decorative blocks.
- Storage components.
- Machinery.
- Create components.
- Mechanical components.
- Ammunition.
- Mob drops.
- Boss drops.
- Farming materials.
- Plants and crops.
- Quest items.
- Miscellaneous items.

Items should be allowed to belong to multiple categories when appropriate.

For example, a magical accessory may belong to both Accessories and Magic Equipment.

### Search functionality

Make categories useful for actual item discovery.

Support searching by:

- Item name.
- Material.
- Weapon type.
- Equipment type.
- Intended purpose.
- Crafting ingredient.
- Mob or boss source.
- Mod name.
- Related category.
- Common synonyms.

Examples:

- Searching for "sword" should find relevant sword-type weapons.
- Searching for "meat" should find applicable food items.
- Searching for a boss name should find relevant drops.
- Searching for "brass" should find brass materials and relevant Create components.
- Searching for "armor ingredients" should find materials used in armor recipes.
- Searching for "bleeding" should identify weapons and equipment associated with that mechanic.

### Implementation

- Inspect existing item tags and categorization systems first.
- Use consistent custom tags where necessary.
- Ensure all relevant vanilla and modded items are included.
- Avoid incorrect categorization based solely on item names.
- Ensure category assignments remain maintainable when content is updated.
- Do not create duplicate entries or misleading search results.

Produce a complete category inventory and document the tagging logic.

## 4. EMI — Complete Boss and Miniboss Loot Information

Improve EMI integration so players can discover the sources of important mob and boss drops.

### Loot information

Add missing information for relevant bosses and minibosses, including:

- Drop item.
- Source entity.
- Guaranteed or chance-based drop.
- Drop quantity or range.
- Relevant loot-table conditions.
- Any important special conditions.

### Broader item acquisition information

Audit existing EMI information for incomplete or missing acquisition details.

Where appropriate, include:

- Crafting recipes.
- Processing recipes.
- Mob drops.
- Boss drops.
- Environmental acquisition.
- Special progression requirements.

Avoid duplicating information already supplied correctly by EMI or its addons.

Verify that all referenced items and entities exist in the installed environment.

---

# PART II — WEAPONS, COMBAT & EQUIPMENT

## 5. Sporecaster and Pyre Sovereign — Missing Textures

Fix the missing textures associated with:

- Sporecaster.
- Pyre Sovereign.

For each weapon:

- Identify the exact missing texture, model, or resource reference.
- Inspect model definitions, texture paths, namespaces, and resource locations.
- Determine whether the issue originates from the mod, a resource-pack override, an incorrect model reference, or a missing dependency.
- Restore the intended appearance wherever original assets are available.
- If assets genuinely do not exist, create appropriate replacements consistent with the weapon's intended design and Convergence's visual direction.
- Verify first-person, third-person, inventory, dropped-item, and GUI appearances.
- Ensure no missing-texture placeholders remain.

Do not replace missing textures with generic item artwork. Preserve each weapon's individual identity.

## 6. Blood Gold Spear — Restore Throwing Functionality

The Blood Gold Spear currently cannot be thrown.

Investigate why its throwing functionality is unavailable.

- Inspect item behavior, projectile registration, interaction handlers, and weapon configuration.
- Restore throwing functionality without breaking normal melee behavior.
- Ensure the thrown projectile uses the appropriate spear model and appearance.
- Implement appropriate projectile collision, damage, and recovery behavior based on the existing weapon design.
- Ensure the spear works correctly in multiplayer.
- Check compatibility with existing combat and animation systems.
- Prevent duplication, disappearing projectiles, and incorrect item-state handling.

The Blood Gold Spear should function as a proper throwable spear rather than being limited to melee attacks.

## 7. Claw Weapons — Bleeding and Damage Synergy

Give claw-type weapons a dedicated bleeding mechanic.

### Bleeding application

- Ensure claw weapons have a chance to inflict bleeding on successful attacks.
- Scale bleeding application chances with weapon tier.
- Lower-tier claws should have a modest chance of applying bleeding.
- Higher-tier claws should have progressively better chances.
- Balance probabilities against attack speed and damage so faster weapons do not become disproportionately powerful.
- Ensure bleeding duration, damage, and stacking behavior are balanced with existing status effects.

### Increased damage against bleeding targets

- Claw weapons should deal increased damage to targets already affected by bleeding.
- Make the bonus meaningful without becoming excessive.
- Consider scaling the bonus with weapon tier.
- Ensure the damage bonus applies consistently to all applicable claw weapons.
- Prevent unintended double application or recursive damage calculations.
- Ensure the damage bonus does not incorrectly apply to unrelated weapon types.

### Compatibility

- Integrate with existing bleeding effects and status-effect systems wherever possible.
- Avoid creating redundant bleeding implementations if an existing mod already provides the required effect.
- Ensure correct interaction with damage attribution, player kill credit, armor, and other combat modifiers.
- Test against vanilla mobs, modded mobs, bosses, and multiplayer targets.

Produce a balancing table documenting each claw weapon's tier, bleeding chance, bleeding parameters, and bonus damage.

## 8. Horizon, Doomseeker, and Fusillade — Weapon Modifier System

Improve customization and progression for:

- Horizon.
- Doomseeker.
- Fusillade.

Give these weapons modifier slots comparable to the customization systems found in Iron's Arms and Create Gunsmithing.

### Modifier slots

- Add appropriate modifier slots to all three weapons.
- Determine the appropriate number of slots based on weapon power and progression tier.
- Ensure each weapon has a meaningful customization identity.
- Support compatible modifiers from existing weapon-modification systems where technically possible.
- Avoid creating redundant modifier systems if an existing implementation can be extended.

### Compatibility

Investigate compatibility with:

- Iron's Arms.
- Create Gunsmithing.
- Existing weapon attachments and modification systems.
- Other relevant weapon-enhancement mods already installed.

Where direct compatibility is unavailable, implement an appropriate integration rather than forcing incompatible modifier types into the weapons.

### Balance

- Ensure modifiers complement each weapon's intended role.
- Prevent combinations that create unintended damage, firing-rate, or ammunition exploits.
- Preserve progression distinctions between the three weapons.
- Make modifier availability and costs appropriate to each weapon's tier.

## 9. Horizon, Doomseeker, and Fusillade — Firing Sounds and Recoil

The current firing feedback for these weapons feels too flat.

Improve their audio and firing feedback using Iron's Arms and Create Gunsmithing as references.

### Firing sounds

- Replace or improve the current firing sounds.
- Aim for the more impactful, distinctive audio presentation found in Iron's Arms and Create Gunsmithing.
- Give each weapon an identifiable firing sound that reflects its design and firing characteristics.
- Avoid simply reusing identical sounds across all three weapons.
- Use appropriate original or properly licensed sound assets.
- Ensure sound volume and attenuation are balanced for first-person and nearby-player perspectives.

### Recoil

- Introduce appropriate firing recoil so the weapons feel more responsive and impactful.
- Give each weapon distinct recoil characteristics.
- Ensure recoil reflects its firing behavior and intended role.
- Avoid excessive camera movement or uncontrollable visual shaking.
- Ensure recoil works correctly in first-person and does not create unnecessary visual problems in third-person.
- Integrate recoil with existing camera and combat systems.
- Ensure recoil behaves correctly when firing repeatedly or using modified weapons.

### Overall firing feedback

Coordinate firing sounds, recoil, muzzle effects, and projectile behavior.

Make the weapons feel substantially more satisfying without compromising usability.

Ensure modifier upgrades interact correctly with firing behavior.

## 10. Rocket Launcher — Missing Detonation Textures and Effects

The rocket launcher currently has missing textures associated with rocket detonation.

Investigate and fix the detonation visuals.

- Identify the missing texture, particle, model, or rendering reference.
- Inspect projectile detonation effects and associated resource definitions.
- Restore the intended detonation appearance if original assets exist.
- If assets are missing, create suitable replacements consistent with the rocket launcher's visual identity.
- Ensure the detonation effect renders correctly at different distances.
- Check particle rendering, transparency, lighting, and shader compatibility.
- Verify that the detonation effect appears correctly in first-person and third-person gameplay.
- Ensure the effect works alongside Voxy, Roxy, Iris, and supported shader configurations.
- Prevent missing-texture placeholders and broken particle effects.

## 11. Throwback Firearms — Disable Musket, Big Iron, and Scattergun

Disable the following Throwback firearms:

- Musket.
- Big Iron.
- Scattergun.

These weapons should no longer be available as usable weapons in the modpack.

### Removal and integration audit

- Identify every source of these weapons, including item registrations, recipes, loot tables, trades, quest rewards, and progression references.
- Prevent the weapons from being obtained through normal gameplay.
- Remove or disable their crafting and acquisition recipes.
- Update EMI visibility appropriately.
- Remove references from quests, loot tables, and progression systems where necessary.
- Check whether other mods or custom recipes depend on these items.
- Preserve unrelated Throwback content and weapons.
- Avoid disabling the entire Throwback mod.

If these firearms are referenced by existing recipes or progression systems, replace those references with appropriate alternatives rather than leaving broken recipes or progression gaps.

## 12. Player Models — Fix See-Through Rendering

Player models are currently rendering incorrectly and can appear see-through.

Investigate the underlying rendering issue.

Inspect:

- Player model rendering layers.
- Depth testing and depth writes.
- Transparency handling.
- Armor rendering.
- Entity render types.
- Shader interactions.
- First-person and third-person rendering.
- Custom player-model modifications.
- Compatibility with Iris, Voxy, Roxy, Punchy, and Better Combat.

Ensure player models render consistently and remain opaque where appropriate.

Preserve intended invisibility effects and other legitimate transparency mechanics.

Test:

- First-person view.
- Third-person front and rear views.
- Different armor sets.
- Cosmetic armor.
- Player animations.
- Multiplayer player models.
- Shader-enabled and shader-disabled environments.

## 13. Tome Models — Fix Overlapping Layers

Fix the visual issue where tome models have overlapping layers or incorrect depth.

- Inspect the model geometry and layer positioning.
- Identify intersecting surfaces, duplicate geometry, and incorrect depth offsets.
- Correct model separation without changing the intended design.
- Preserve the tome's appearance, proportions, and visual identity.
- Verify inventory, held-item, dropped-item, GUI, and animated rendering.
- Ensure the fix works with resource packs and supported shaders.

Do not solve the issue by simply hiding or removing model layers that are part of the intended design.

## 14. Combat Integration Audit

Treat all weapon and combat changes as part of one cohesive system.

Inspect interactions with:

- Better Combat.
- Punchy.
- Iron's Arms.
- Create Gunsmithing.
- Throwback.
- Existing bleeding and status-effect systems.
- Existing projectile and ammunition systems.
- Armor and accessory systems.
- Relevant rendering and animation mods.

Identify conflicts involving:

- Animations.
- Attributes.
- Modifiers.
- Projectiles.
- Damage calculations.
- Sound events.
- Visual effects.
- Kill attribution.
- Multiplayer synchronization.

Preserve the intended behavior of each weapon and avoid introducing incompatible parallel systems.

---

# PART III — ITEM MODELS, FOOD PRESENTATION & RESOURCE PACKS

## 15. Optional Voxel Item Resource Pack

Create a separate optional voxel-style resource pack that enhances existing 2D item models.

The objective is to give selected items more dimensional, detailed appearances while preserving their recognizable designs.

### Visual requirements

- Preserve original item silhouettes and proportions.
- Preserve original color palettes and visual identity.
- Do not redesign items into unrelated objects.
- Maintain consistency with Ashen's visual direction.
- Use appropriate geometry and texture detail.
- Avoid unnecessarily complex models.
- Preserve existing item model predicates and animation behavior.

Include applicable items from:

- Vanilla Minecraft.
- Punchy.
- Mealtime.
- Throwback.
- Create.
- Other installed mods.

### Optional installation

- Keep the voxel resource pack separate from Ashen.
- Make it independently enableable and disableable.
- Ensure disabling it restores the normal item models.
- Avoid requiring players to use the voxel pack to retain normal item functionality.

Verify inventory, held-item, dropped-item, GUI, and shader rendering.

## 16. Food Models and Eating Presentation

Improve food presentation across the entire modpack.

Inspect vanilla food, Mealtime, Farmer's Delight and addons, other food mods, and custom Convergence food items.

### Food-item inventory

Create a complete inventory of applicable food items before implementing models.

Do not limit the work to a small selection of vanilla foods.

### High-quality 3D food models

Create or integrate 3D models for applicable food items.

Models should have:

- Consistent visual quality.
- Appropriate proportions.
- Recognizable ingredients.
- Carefully constructed geometry.
- Consistent texture resolution.
- Cohesive lighting and shading.
- Appropriate detail without unnecessary polygon complexity.
- Correct item display transforms.

Use Ashen as the primary visual reference.

Maintain a consistent style without making every food item look identical.

Where appropriate, make food look like a recognizable miniature version of its real-world form.

### Dynamic eating sprites

When Mealtime is enabled, food item sprites should visually change during the eating process to create the impression that the food is gradually being consumed.

Consider:

- Full food appearance before eating.
- Intermediate consumed appearance during eating.
- Reduced or partially consumed appearance near completion.
- Correct final state after eating.

Do not alter the underlying food item, stack size, nutrition, or consumption behavior merely to achieve the visual effect.

Ensure the animation resets correctly when:

- Eating is interrupted.
- The player switches items.
- The player stops eating.
- The player changes inventory slots.
- The player finishes consuming the item.
- The player begins eating another food item.

Avoid visual state leaking between different food items.

### Mealtime settings integration

Add a user-accessible setting to toggle 3D food models.

At minimum:

- 3D food models enabled.
- 3D food models disabled.

When disabled, use the appropriate existing 2D item sprite.

The setting must:

- Persist across restarts.
- Be configurable through Mealtime's settings interface where supported.
- Apply consistently to all supported food items.
- Update rendering without requiring a restart if the existing configuration architecture permits it.

Do not overwrite a player's existing settings during updates.

If the current Mealtime API does not support additional settings, investigate a compatible extension or configuration implementation rather than silently modifying unrelated configuration behavior.

### Compatibility

Verify:

- Inventory rendering.
- Held-item rendering.
- Eating animations.
- Item frames where applicable.
- Dropped-item rendering.
- GUI rendering.
- Shader compatibility.
- Resource-pack compatibility.
- Multiplayer synchronization.

Keep model complexity reasonable and avoid performance problems when many food items are displayed.

---

# PART IV — ENVIRONMENT, WEATHER & RENDERING

## 17. Weathered Glass — Rendering and Connected Texture Fixes

Fix the weathered-glass rendering problems demonstrated in the supplied screenshots.

### Tint disappearing near the player

Walking close to weathered glass currently causes its weather tint to disappear.

- Investigate transparency sorting, camera-relative rendering, shader behavior, render layers, or another rendering issue.
- Ensure the weathered tint remains consistent regardless of player distance or camera position.
- Prevent the effect from disappearing when approaching, walking alongside, or looking through the glass.

### Inconsistent large windows

Some large windows only display the weather effect on part of their glass.

- Ensure the weathered appearance applies consistently across the entire connected window.
- Fix inconsistent tinting, missing sections, and rendering differences between adjacent glass blocks.
- Test large uninterrupted windows, irregular window shapes, and mixed orientations.

### Framed Blocks compatibility

Make weathered glass compatible with Framed Blocks.

- Ensure weather effects and connected textures work correctly when glass is used in framed blocks.
- Preserve the framed block's shape, appearance, and transparency.
- Investigate model, texture, render-layer, and connected-texture compatibility.
- Avoid seams, incorrect tint boundaries, and missing weather effects.

**Acceptance criteria:** Weathered glass should maintain consistent tinting and connected visual effects regardless of player proximity, window size, or use with Framed Blocks.

## 18. Snow Particles — Remove Floating White Orbs

The current snowfall effect produces strange white spherical particles that appear to float in place rather than fall naturally.

- Identify the mod or rendering system responsible for these particles.
- Disable the problematic white snow-orb effect by default.
- Preserve the normal snowfall experience where possible.
- Ensure remaining snow particles move naturally and do not appear suspended in the air.
- If the effect is configurable, expose the setting clearly so players can enable it manually.
- Avoid disabling unrelated weather particles or environmental effects.

**Default behavior:** The distracting floating white snow particles should be disabled.

## 19. Emissive Ores — Lighting and Distance Rendering

Improve emissive ore textures and their rendering behavior.

The current ores look incorrect when viewed under shadows or from farther away, with their emissive appearance becoming difficult to distinguish.

- Audit emissive ore textures and rendering configurations.
- Fix emissive textures that become excessively dark or visually distorted under shadows.
- Ensure emissive details remain visible and consistent at different viewing distances.
- Investigate mipmapping, texture filtering, emissive maps, shader interactions, and lighting calculations.
- Preserve the intended material appearance rather than making every ore excessively bright.
- Ensure emissive textures remain readable underground, in dim environments, and under different lighting conditions.
- Test with shaders enabled and disabled.
- Verify compatibility with Voxy, Roxy, and other rendering optimizations.

**Acceptance criteria:** Emissive ores should remain recognizable, visually consistent, and appropriately luminous without disappearing or becoming distorted under shadows or at a distance.

## 20. Indoor Weather Detection — Better Shelter Recognition

Improve the detection of whether a player is indoors or sheltered.

Currently, weather effects can incorrectly appear inside buildings.

- Audit the existing weather and shelter-detection systems.
- Improve detection of roofs, walls, enclosed spaces, windows, and partial structures.
- Prevent inappropriate rain and snow effects from appearing inside properly sheltered buildings.
- Account for large windows, glass roofs, framed blocks, and other transparent building materials.
- Avoid treating every structure with an open wall or window as completely exposed.
- Ensure weather effects transition naturally when entering or leaving shelter.
- Avoid excessive false positives that prevent weather effects from appearing outdoors.

Test:

- Fully enclosed houses.
- Buildings with large glass windows.
- Glass roofs and skylights.
- Covered porches and partial shelters.
- Large open structures.
- Underground bases.
- Player-built structures using modded blocks.

## 21. Weather Effects — World-Space Rendering

Fix weather rendering behavior where weather effects appear relative to the player's character position instead of behaving consistently in world space.

The objective is to make weather effects behave as part of the world rather than appearing incorrectly attached to the player's position.

### Identify the actual source

Audit the complete weather and rendering stack, including:

- Weather and climate mods.
- Seasons mods.
- Temperature and survival mods.
- Particle systems.
- Shader packs.
- Iris.
- Sodium and related rendering optimizations.
- Custom weather compatibility code.
- Relevant resource-pack effects.

Determine which system is responsible for the incorrect positioning.

Do not assume the weather mod itself is responsible if the issue originates in shader compatibility or rendering transformations.

### World-space positioning

Inspect:

- World coordinates.
- Player-relative rendering offsets.
- Camera transformations.
- Particle origin and movement.
- Chunk and terrain interaction.
- Render distance.
- Particle lifetime.
- Weather volume boundaries.
- Dimension changes.
- Player movement and camera movement.

Ensure weather effects remain spatially coherent with the environment.

Effects should not appear to move incorrectly with the player, intersect terrain in visually implausible ways, or exhibit inconsistent positioning when the camera moves.

Preserve appropriate behavior for effects that are intentionally player-relative, such as specific visual overlays or status indicators.

Do not globally convert every particle into a world-space effect without examining its intended behavior.

### Terrain interaction

Test weather effects against:

- Mountains.
- Hills.
- Valleys.
- Forests.
- Buildings.
- Overhangs.
- Caves and enclosed areas.
- Water.
- Snow-covered terrain.
- Modded terrain and structures.

## 22. Rendering and Visual Mod Compatibility

Improve overall visual quality with shaders disabled and establish reliable compatibility when shaders are enabled.

### Without shaders

- Improve default lighting, atmosphere, weather, and environmental effects.
- Ensure the game remains visually polished without requiring a shader pack.
- Identify visual features that currently depend on shader functionality and provide appropriate alternatives where possible.
- Avoid unnecessary performance overhead.

### With shaders

- Identify visual features that conflict with shader rendering.
- Disable, replace, or adapt conflicting features when shaders are enabled.
- Avoid duplicate effects, incorrect lighting, excessive particles, and broken transparency.
- Ensure shader detection and feature switching are reliable.
- Restore appropriate features when shaders are disabled again.

### Voxy, Roxy, and distant terrain

Ensure rendering mods and visual enhancements work together.

- Improve compatibility with Living Horizons.
- Ensure distant terrain and environmental effects render correctly alongside Voxy and Roxy.
- Investigate missing visual effects, terrain inconsistencies, lighting differences, and rendering conflicts.
- Preserve appropriate terrain transitions between nearby chunks and distant terrain.
- Avoid disabling entire mods when a targeted compatibility fix is possible.

### Resource packs and visual additions

Evaluate and integrate the following resources where compatible:

- Visual Effects Plus: https://modrinth.com/resourcepack/visual-effects-plus/gallery?g=1.21.1
- Sunbathing Godrays: https://modrinth.com/resourcepack/sunbathing-godrays
- Shine: https://modrinth.com/mod/shine/gallery

For each:

- Verify Minecraft 1.21.1 compatibility.
- Inspect actual functionality and dependencies.
- Check compatibility with existing resource packs, shader configuration, and rendering mods.
- Integrate only features that improve the overall visual direction.
- Avoid duplicate effects and unnecessary visual clutter.

## 23. Shader Support — Complementary Shaders

Add and configure support for both:

- Complementary Shaders Unbound.
- Complementary Shaders Reimagined.

Ensure the modpack works properly with both shader options.

- Verify compatibility with the installed Iris version and rendering environment.
- Test lighting, shadows, reflections, water, weather, transparency, and emissive textures.
- Ensure weathered glass behaves correctly.
- Verify compatibility with Voxy, Roxy, and Living Horizons.
- Identify features that need to be disabled or adjusted when shaders are active.
- Establish sensible default settings for visual quality and performance.
- Preserve the ability to play without shaders.

Do not assume that settings suitable for one Complementary variant will work identically with the other.

## 24. Water Rendering — Above and Below the Surface

Improve water rendering consistency from above and below the water surface.

Investigate and correct differences involving:

- Water color.
- Transparency.
- Fog.
- Distortion.
- Light attenuation.
- Surface transitions.
- Underwater visibility.
- Reflections.
- Refraction.

Maintain realistic water-surface reflections and refraction.

Ensure transitions between above-water and underwater views are smooth and consistent.

Test with:

- Shaders enabled and disabled.
- Complementary Unbound.
- Complementary Reimagined.
- Iris.
- Voxy.
- Roxy.
- Different water depths.
- Different lighting conditions.
- Different dimensions and modded water environments where applicable.

## 25. Create Atmospherics — Weather Visual Improvements

Improve the weather and environmental visual presentation provided by Create Atmospherics.

### Weather effects

- Make different weather events visually distinguishable.
- Improve atmosphere, lighting, particles, and environmental presentation.
- Avoid duplicate fog, particle, and lighting effects.
- Ensure effects do not conflict with other weather or shader systems.

### Per-player visual customization

Where technically supported, allow client-side visual customization without desynchronizing server-side gameplay.

Separate visual preferences from actual gameplay conditions.

A player's visual settings should not change server-authoritative weather, temperature, or environmental mechanics.

### Shader compatibility

- Adapt weather effects to shader-enabled environments.
- Avoid duplicate fog and particles.
- Ensure appropriate fallback behavior without shaders.
- Verify compatibility with Complementary Shaders and the rest of the rendering stack.

---

# PART V — MAPS, BOSSES & MOB SYSTEMS

## 26. Entity Map Icons — Improve Visibility and Identification

Improve entity icons displayed on the map and minimap.

- Audit existing entity icon functionality.
- Add missing icons for relevant mobs and entities.
- Improve the visual distinction between passive mobs, hostile mobs, bosses, minibosses, and important special entities.
- Ensure icons are recognizable at normal map scales.
- Use a consistent visual style that fits the modpack.
- Avoid cluttering the map with unnecessary icons.
- Ensure icons update correctly when entities move, despawn, or change state.
- Include relevant modded entities, not just vanilla mobs.
- Verify that icon rendering works in different dimensions.

Prioritize important entities that players may need to locate, including bosses, minibosses, rare mobs, and significant threats.

## 27. Boss and Miniboss Spawn Notifications

Add stylized notifications when important bosses and minibosses naturally spawn.

The purpose is to ensure players do not miss significant encounters or important mob spawns, such as a Clogger spawn.

### Natural spawn notifications

- Detect natural spawning of configured bosses and minibosses.
- Display a distinctive notification identifying the entity.
- Include the cardinal direction relative to the player:
  - North.
  - South.
  - East.
  - West.
- Support combined directions such as Northeast, Northwest, Southeast, and Southwest.
- Calculate direction relative to the player's current orientation and position.
- Ensure notifications only appear when the player and entity are in the same dimension.
- Avoid notifying players about unrelated entities in other dimensions.
- Prevent repeated notifications for the same spawn event.

### Boss-specific awakening notifications

For bosses with dedicated arenas, battle zones, or scripted encounter areas, use a more thematic notification.

Examples of the intended presentation:

- "[Boss Name] has awakened..."
- "[Boss Name] stirs within the arena..."
- "[Boss Name] has entered the world..."

These should feel distinct from ordinary miniboss notifications.

### Notification design

- Create a polished, stylized presentation consistent with the Convergence aesthetic.
- Use appropriate visual hierarchy and typography.
- Make boss notifications more prominent than miniboss notifications.
- Include directional information where applicable.
- Avoid excessive screen obstruction.
- Ensure notifications are readable and do not overlap important HUD elements.
- Support multiplayer and server-side spawn detection correctly.

### Configuration

- Allow the notification system to distinguish bosses from minibosses.
- Support adding or removing entities from the notification list.
- Avoid notifying players about every ordinary hostile mob.

## 28. Mob Spawning — Audit Missing and Broken Spawns

Ensure all intended mobs are actually capable of spawning.

- Audit spawn configurations for vanilla and modded mobs.
- Identify entities that are intended to spawn naturally but currently cannot.
- Investigate biome restrictions, dimension restrictions, spawn placement rules, light requirements, mob caps, structure conditions, and conflicting spawn modifications.
- Fix incorrect or conflicting configurations.
- Ensure bosses and minibosses with intended natural spawn conditions can actually appear.
- Preserve deliberate rarity and progression restrictions.
- Do not indiscriminately increase spawn rates.
- Verify that mobs spawn in their intended environments and dimensions.

Produce a list of entities whose spawning was broken, the cause, and the implemented correction.

## 29. Prevent Mob Fire Attacks from Igniting Forests

Prevent mob fire attacks from causing unintended forest fires.

The objective is to preserve the combat functionality and visual presentation of fire attacks while preventing unnecessary environmental destruction.

- Identify the attacks and entities responsible for igniting terrain.
- Prevent those attacks from unintentionally setting trees, leaves, and surrounding terrain on fire.
- Preserve damage to entities.
- Preserve appropriate fire visuals and combat effects.
- Avoid globally disabling fire mechanics.
- Preserve normal player fire behavior and intended environmental mechanics.
- Ensure the solution works with vanilla and relevant modded entities.

Test in forests, structures, and other environments where unintended fire spread would be problematic.

## 30. Tamed Bears — Craftable Bear Armor

Add craftable armor for tamed bears.

- Create bear armor that can be equipped by tamed bears.
- Design armor models and textures that fit the modpack's visual identity.
- Ensure the armor visibly appears on the bear when equipped.
- Create recipes appropriate to the material and progression tier.
- Balance protection and durability against other defensive equipment.
- Ensure the armor works with the existing bear taming and interaction systems.
- Support removing, replacing, and recovering armor.
- Prevent armor duplication or item loss through interaction bugs.
- Ensure compatibility with relevant bear variants and modded bear entities where appropriate.

Consider multiple armor tiers if the existing progression and available materials justify them.

## 31. Wearable Light Sources — Immersive Lanterns

Add or integrate Immersive Lanterns:

https://modrinth.com/mod/immersive-lanterns

The goal is to allow players to carry a visible light source while exploring.

- Verify compatibility with Minecraft 1.21.1 and the installed NeoForge environment.
- Integrate wearable lighting into the existing equipment and accessory systems where supported.
- Ensure lanterns provide appropriate illumination while equipped.
- Check compatibility with Nexus and accessory slots.
- Ensure the lantern is visually represented on the player.
- Verify lighting behavior with shaders enabled and disabled.
- Balance light sources against existing equipment and progression.
- Avoid duplicated light calculations or excessive performance overhead.

If direct integration is unavailable, implement the closest compatible solution without breaking the mod's intended functionality.

---

# PART VI — CREATE AUTOMATION & STORAGE

## 32. Create Automation — Improve Resource Washing Rewards

Adjust gravel washing and other appropriate factory processing recipes to make Create automation more rewarding.

### Gravel washing

- Increase the chance of obtaining an iron nugget from washing gravel.
- Add a small chance of obtaining a complete iron ore block.
- Keep the whole-ore outcome significantly rarer than the nugget outcome.
- Ensure the expected resource yield remains balanced against mining and other progression methods.

### Broader factory progression

Apply similar design logic to other appropriate Create processing systems.

- Audit existing factory processing recipes.
- Identify processes that feel unrewarding or do not provide meaningful incentives for automation.
- Improve selected outputs and secondary byproducts where appropriate.
- Reward players for investing in larger, more sophisticated factories.
- Create meaningful reasons to automate repetitive resource production.
- Preserve material scarcity and progression balance.
- Avoid making automation so powerful that it invalidates exploration, mining, or other resource systems.

### Design principles

- Automation should provide consistency, throughput, and long-term efficiency.
- Processing should create interesting resource opportunities.
- Rare bonus outputs should make factory systems feel rewarding without becoming guaranteed resource duplication.
- Different Create machines and processing chains should have distinct purposes.
- Avoid simply increasing every recipe's output.

Test expected yields over repeated processing runs and compare them against the cost of building and operating the relevant factory.

## 33. Storage Terminal — Correct Shift-Click Crafting Behavior

Fix the storage terminal's shift-click crafting behavior.

Currently, shift-click crafting should be based on the ingredients currently present in the crafting grid, rather than pulling additional ingredients from the entire storage network.

### Required behavior

- Determine the maximum number of crafts possible using the ingredients currently present in the crafting grid.
- Do not silently pull additional ingredients from the storage network to increase the crafting quantity.
- Preserve the current crafting-grid contents as the source of available ingredients for this operation.
- Ensure crafting does not consume more ingredients than are actually present in the grid.
- Preserve normal crafting behavior for supported recipe types.

### Edge cases

Test:

- Shaped recipes.
- Shapeless recipes.
- Recipes with container items.
- Recipes with returned or remaining ingredients.
- Recipes with multiple output items.
- Partially filled crafting grids.
- Insufficient ingredient quantities.
- Multiplayer crafting interactions.

Ensure the behavior is predictable and does not cause item duplication, ingredient loss, or unexpected network withdrawals.

## 34. Blaze Burner and Firebox — Recipe Compatibility

Make the Create Blaze Burner count as a Firebox for recipes and machinery that require a Firebox.

Investigate whether the Firebox can be removed after compatibility is established.

### Compatibility

- Audit all recipes, machines, and systems that currently require the Firebox.
- Determine how those requirements are implemented.
- Make the Blaze Burner satisfy the relevant Firebox requirements wherever appropriate.
- Preserve distinctions between different heat levels or fuel requirements if those are part of the intended mechanics.
- Ensure existing Create machinery and custom recipes continue working.

### Firebox removal assessment

Consider removing the standalone Firebox only after completing a dependency audit.

If removal is appropriate:

- Replace all Firebox recipe references.
- Update quests and progression requirements.
- Update EMI information.
- Handle existing worlds and previously obtained Firebox items.
- Avoid invalidating existing player progression.
- Provide migration or compatibility behavior where necessary.

If the Firebox provides functionality that cannot be replaced safely, retain it and implement compatibility instead.

Do not remove the Firebox simply for consistency if doing so would break existing content.

---

# PART VII — DIORAMA & DISTANT TERRAIN

## 35. Diorama — Integrate LOD Terrain

Investigate integrating distant terrain from the existing LOD rendering system into the Diorama map mod.

The objective is for Diorama to display distant terrain consistently with the terrain rendered by the installed LOD system.

### Technical investigation

Inspect:

- Diorama's rendering architecture.
- Diorama's map and terrain representation.
- Available APIs and extension points.
- Voxy and Roxy rendering architecture.
- Living Horizons compatibility.
- Available terrain data and LOD representations.
- Coordinate systems and terrain scaling.
- Existing rendering hooks.

Do not assume an API exists without verifying it.

### Implementation

- Determine whether direct integration is technically possible.
- Reuse available terrain data where supported.
- Ensure terrain positioning and coordinates align correctly.
- Preserve appropriate terrain appearance and transitions.
- Avoid unnecessary duplicate terrain generation.
- Avoid significant performance or memory overhead.
- Provide a graceful fallback when LOD data is unavailable.

If direct integration is not feasible, investigate a separate Diorama addon or compatibility layer.

Do not modify unrelated rendering systems unnecessarily.

### Testing

Verify:

- Near terrain.
- Distant terrain.
- Terrain transitions.
- Different dimensions.
- World exploration.
- Shader-enabled and shader-disabled rendering.
- Voxy and Roxy configurations.

Document technical limitations and any required external dependencies.

---

# PART VIII — CROSS-SYSTEM INTEGRATION & QUALITY ASSURANCE

## 36. Full Compatibility Audit

Treat all requests as interconnected systems rather than isolated additions.

Inspect interactions across the installed modpack, especially:

### Combat and equipment

- Better Combat.
- Punchy.
- Iron's Arms.
- Create Gunsmithing.
- Throwback.
- Existing bleeding and status-effect systems.
- Projectile and ammunition systems.
- Armor and accessories.

### Rendering and visual systems

- Iris.
- Sodium and related rendering optimizations.
- Voxy.
- Roxy.
- Living Horizons.
- Complementary Shaders Unbound.
- Complementary Shaders Reimagined.
- Ashen.
- Other installed resource packs.
- Entity Model Features.
- Entity Texture Features.

### Gameplay and progression

- Create.
- Create Atmospherics.
- FTB Quests.
- EMI and its addons.
- Storage systems.
- Magic mods.
- Boss and mob systems.
- Diorama.
- Firebox.
- Immersive Lanterns.

Identify conflicts involving:

- Rendering layers.
- Transparency and depth.
- Model geometry.
- Animations.
- Attributes.
- Damage calculations.
- Projectiles.
- Modifier systems.
- Sound events.
- Particles.
- Recipes.
- Loot tables.
- Item references.
- Quest conditions.
- Multiplayer synchronization.
- World data and migration.

Prefer targeted compatibility fixes over disabling entire mods or features.

## 37. Testing Requirements

Test the complete implementation rather than only checking whether the game launches.

### Quests and progression

1. Void Metal Ingot quest completes correctly.
2. All quest references resolve to valid items, entities, recipes, and advancements.
3. Quest dependencies are valid.
4. No impossible or unreachable objectives remain.
5. Progression does not contain unintended shortcuts.
6. Rewards and completion conditions work correctly.

### Item discovery and EMI

7. Item categories include relevant vanilla and modded items.
8. Multi-category items appear in appropriate categories.
9. Search finds relevant items through names, materials, purposes, and synonyms.
10. Boss and miniboss drops display correct sources and quantities.
11. No duplicate or invalid EMI entries remain.

### Combat

12. Sporecaster has no missing textures or models.
13. Pyre Sovereign has no missing textures or models.
14. Blood Gold Spear can be thrown and retains melee functionality.
15. All applicable claw weapons can inflict bleeding.
16. Bleeding chances scale appropriately with weapon tier.
17. Claws deal increased damage to bleeding targets.
18. Bleeding mechanics do not create unintended stacking or damage exploits.
19. Horizon has functional modifier slots.
20. Doomseeker has functional modifier slots.
21. Fusillade has functional modifier slots.
22. Compatible modifiers from Iron's Arms and Create Gunsmithing work where supported.
23. All three weapons have improved, distinctive firing sounds.
24. Recoil works correctly and feels appropriate for each weapon.
25. Rocket launcher detonation effects render correctly.
26. Musket, Big Iron, and Scattergun are disabled without breaking unrelated Throwback content.
27. Damage attribution and player kill credit remain correct.

### Models and visuals

28. Player models no longer render incorrectly or appear see-through.
29. Tome model layers no longer overlap incorrectly.
30. Optional voxel resource pack works independently of Ashen.
31. Food models render correctly.
32. Dynamic eating sprites reset correctly when eating is interrupted or completed.
33. Mealtime's 2D/3D setting persists correctly.
34. No missing textures or model references remain.

### Weather and rendering

35. Weathered glass retains its tint when approached.
36. Large windows display consistent weather effects across all glass sections.
37. Weathered glass and connected textures work with Framed Blocks.
38. Floating white snow particles are disabled by default.
39. Emissive ores render correctly under shadows and at a distance.
40. Weather effects correctly recognize sheltered interiors.
41. Weather effects behave coherently in world space.
42. Visual features work with shaders disabled.
43. Shader-specific compatibility adjustments work correctly.
44. Living Horizons, Voxy, and Roxy coexist without major visual conflicts.
45. Both Complementary shader variants work correctly.
46. Water rendering remains consistent above and below the surface.
47. Create Atmospherics weather effects render correctly without duplicated effects.

### Mobs and exploration

48. Entity map icons cover important vanilla and modded entities.
49. Boss and miniboss notifications display accurate spawn information and direction.
50. Notifications respect dimension boundaries.
51. Notifications do not repeatedly trigger for the same spawn event.
52. All intended mobs can spawn under their intended conditions.
53. Mob fire attacks do not cause unintended forest fires.
54. Tamed bears can equip and use crafted armor.
55. Wearable lanterns function correctly with the equipment system.

### Create and storage

56. Gravel washing provides improved iron rewards without breaking resource balance.
57. Other selected factory recipes provide meaningful automation incentives.
58. Storage terminal shift-click crafting uses only the ingredients currently in the crafting grid.
59. Storage crafting does not silently withdraw additional ingredients.
60. Blaze Burner satisfies appropriate Firebox recipe requirements.
61. Firebox removal, if implemented, does not break existing recipes, quests, or worlds.

### Diorama

62. Diorama displays distant terrain correctly where integration is supported.
63. Terrain aligns correctly between nearby and distant rendering.
64. Fallback behavior works when LOD data is unavailable.

### Multiplayer and stability

65. All relevant combat changes work in multiplayer.
66. Server-authoritative mechanics remain synchronized.
67. Client-side visual preferences do not desynchronize gameplay.
68. No item duplication, item loss, or invalid inventory states occur.
69. No new crashes, severe rendering errors, or persistent log errors are introduced.

---

# PART IX — REQUIRED DELIVERABLES

Do not provide only a proposal or list of suggested fixes. Implement the changes wherever technically possible.

Provide the following deliverables:

## 1. Implementation report

Document:

- Every implemented feature.
- Every repaired issue.
- Every modified system.
- Any intentionally unchanged behavior.
- Any feature that could not be implemented.

## 2. Modified files and assets

List relevant:

- Java or Kotlin source files.
- Mixins and compatibility code.
- Configurations.
- Datapacks.
- Recipes.
- Loot tables.
- Quest files.
- Tags.
- Models.
- Textures.
- Sounds.
- Resource-pack assets.
- Shader configuration changes.

Explain what each significant modification accomplishes.

## 3. Balance documentation

Provide:

- Claw weapon bleeding and damage balancing table.
- Horizon, Doomseeker, and Fusillade modifier breakdown.
- Create processing recipe changes and expected yields.
- Bear armor progression and protection values.
- Any relevant changes to weapon or equipment progression.

## 4. Compatibility documentation

Document:

- Existing mod functionality reused.
- Compatibility patches added.
- Custom systems implemented.
- Known incompatibilities.
- Technical limitations.
- Any mods or resources that could not be integrated.

## 5. Testing report

For each major feature, report:

- Test performed.
- Expected behavior.
- Actual behavior.
- Pass or failure.
- Remaining issues.

Do not mark a feature as working simply because its code compiles.

## 6. Final cleanup

Before considering the work complete:

- Remove unused code and assets introduced during development.
- Remove obsolete references to disabled content.
- Validate all recipes and registries.
- Check resource locations.
- Check quest references.
- Check EMI information.
- Check client and server logs.
- Verify fresh-world behavior.
- Verify existing-world compatibility where relevant.

---

# FINAL DESIGN PRINCIPLES

Create: Convergence should feel like one cohesive, carefully integrated modpack.

Every system should contribute to the overall experience:

- Combat should feel responsive, distinctive, and balanced.
- Weapons should have complete visuals, meaningful customization, and satisfying feedback.
- Item discovery should be intuitive and comprehensive.
- Quests should guide players through a coherent progression.
- Weather should behave naturally and respond correctly to the environment.
- Buildings should provide believable shelter.
- Visual effects should remain consistent across rendering configurations.
- Important encounters should be communicated clearly.
- Exploration should remain rewarding.
- Create automation should provide meaningful long-term incentives.
- Storage and crafting should behave predictably.
- Models, textures, sounds, and UI should share a consistent visual identity.

Preserve the established Convergence progression and Ashen-inspired aesthetic throughout.

**Do not sacrifice compatibility, performance, stability, or progression balance for visual spectacle or convenience.**
