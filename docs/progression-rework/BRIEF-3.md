# CREATE: CONVERGENCE — THROWBACK, MAGIC, STORAGE, UI & IMMERSION IMPROVEMENTS

Implement the following changes in the Minecraft 1.21.1 NeoForge modpack. Treat this as an integration and polish pass. Inspect the existing mods, configurations, datapacks, resource packs, recipes, and custom code before making changes.

Preserve the established Convergence progression, Ashen visual identity, and compatibility between systems.

Do not implement superficial workarounds. Identify the underlying systems involved, make changes at the appropriate level, and test the results in-game.

---

## 1. Throwback Tomes — Mana-Based Casting, Buffs, and Animations

Rework Throwback's tomes so they function like magical spellbooks rather than conventional durability-based weapons.

### Mana and balance
- Replace durability consumption with mana costs for tome abilities and attacks.
- Remove durability limitations so tomes cannot break through ordinary use.
- Adjust mana costs according to each tome's power, frequency of use, and progression tier.
- Buff or otherwise rebalance tome attacks where necessary so they remain worthwhile throughout progression.
- Ensure stronger tomes offer meaningful improvements over earlier options without invalidating other magic systems.
- Preserve distinct identities and purposes for individual tomes.

### Casting animation
Create a distinctive magical casting animation:
- The tome opens and floats in front of the player.
- Its pages and magical effects animate during casting.
- The tome launches its attack from the open-book position.
- The book closes and returns to its normal position after casting.
- Make the animation work in first-person and third-person perspectives where practical.
- Prevent animation conflicts, repeated-casting glitches, visual clipping, and interruption issues.
- Give different tome types appropriate magical visual effects.

### Punchy compatibility
- Integrate tome attacks with Punchy.
- Ensure attack animations, impact feedback, and combat interactions work correctly.
- Avoid conflicts between custom tome animations and Punchy's combat animations.

The tome should feel like an actual magical artifact being activated, not simply a normal weapon with a different texture.

## 2. Throwback Tome → Cross-Mod Spell Conversion

Create a dedicated conversion recipe for **every tome added by Throwback**, allowing its associated magical ability to be learned through other magic systems in the modpack.

The goal is to integrate Throwback tomes into the wider magic progression rather than allowing them to exist as isolated magical items.

### Conversion recipes
- Audit every tome added by Throwback. Do not omit any.
- Create one conversion recipe per tome.
- Each recipe should produce the corresponding spell, glyph, or learnable magical ability in another supported magic system.
- Integrate with:
  - Iron's Spells 'n Spellbooks
  - Ars Nouveau
  - Thaumaturge
  - Other compatible magic systems installed in the pack.
- Choose the destination magic system based on the tome's actual abilities and theme.
- Do not force every tome into every magic system.
- Where multiple magic systems have appropriate equivalents, consider providing separate conversion paths.

### Recipe costs and progression

Every conversion should be a meaningful investment rather than a cheap shortcut.

Each recipe must require:
1. The corresponding Throwback tome.
2. Multiple Arcane Essence.
3. At least one additional thematic or progression-appropriate ingredient.

Potential secondary ingredients:
- Rare magical components.
- Magic-mod-specific crafting materials.
- Gems, crystals, and enchanted materials.
- Boss or progression-related drops.
- Rare components produced through Create processing.

Determine the additional ingredient individually for each tome based on its magical theme, strength, and progression tier.

**Balance requirements:**
- Higher-tier tomes should require more valuable ingredients and/or greater Arcane Essence quantities.
- Avoid making early-game spells excessively expensive.
- Prevent late-game spells from being obtained prematurely.
- Preserve the value of each magic mod's native progression.
- Avoid trivially renewable or exploitable recipes.
- Do not use arbitrary ingredients simply to inflate recipe costs.

### Crafting and presentation
- Use appropriate crafting mechanics from the destination magic system wherever possible.
- If a native conversion mechanic is unavailable, use a suitable custom recipe type.
- Make recipes discoverable in JEI.
- Provide clear names, descriptions, and tooltips explaining the source tome and resulting spell.
- Integrate conversions into the questbook and relevant progression milestones.
- Ensure converted spells retain appropriate scaling, rarity, and progression restrictions.

### Complete recipe audit

Produce a recipe-by-recipe table covering every Throwback tome:

| Field | Required information |
|---|---|
| Source tome | Exact Throwback item |
| Destination mod | Magic system receiving the spell |
| Result | Exact spell, glyph, or learnable ability |
| Arcane Essence | Required quantity |
| Secondary ingredient | Exact item and quantity |
| Crafting method | Native or custom recipe type |
| Progression tier | When conversion becomes available |
| Balance rationale | Why the cost is appropriate |

Verify that every tome, destination spell, and crafting mechanic exists in the installed versions. Do not invent item IDs, spell IDs, or unsupported conversion mechanics.

The conversion should feel like extracting and translating the magical knowledge contained within a Throwback tome into another magical discipline. It should be an expensive but worthwhile alternative progression path, not a way to bypass either mod's intended progression.

---

## 3. Storage Link — Connected Textures and Brass Storage Pipes

Improve the visual identity of Storage Link blocks and their associated pipe network.

### Storage Link connected textures
- Create connected textures for Storage Link blocks.
- The intended appearance is a storage container with a pipe integrated into or passing through the box.
- Make connections visually continuous when Storage Link blocks are placed next to compatible blocks.
- Ensure textures adapt correctly to block orientation and connection states.
- Avoid visible seams, inconsistent faces, or disconnected-looking pipe sections.

### Brass Storage Pipes
- Add brass storage pipes that complement the Storage Link blocks.
- Use brass as the primary material, with a green accent matching the existing Storage Link visual identity.
- Make pipes look like a coherent extension of the Storage Link system.
- Include appropriate connected textures, orientations, and connection-state visuals.
- Ensure the new blocks integrate with the existing storage network functionality rather than being purely decorative.

---

## 4. Nexus — Accessory Slot Coverage

Audit Nexus accessory integration and ensure Nexus effects and functionality apply consistently across **all accessory slots**.

- Inspect every accessory slot supported by the installed accessory-slot system.
- Ensure Nexus recognizes items equipped in every supported slot.
- Fix cases where an accessory works in one slot but not another.
- Verify attributes, effects, bonuses, and other Nexus functionality are applied correctly.
- Prevent duplicate effect application when the same item or effect can be detected through multiple slots.
- Ensure unequipping, swapping, and moving accessories updates effects correctly.
- Test compatibility with the complete installed accessory-slot configuration, not just default slots.

---

## 5. Handcrafted — Ashen Texture Integration

Add Handcrafted using its Minecraft 1.21.1-compatible release:

https://www.curseforge.com/minecraft/mc-mods/handcrafted/files/all?page=1&pageSize=20&version=1.21.1&showAlphaFiles=hide

Integrate Handcrafted into the existing Ashen texture direction.

- Audit Handcrafted's complete item and block texture collection.
- Create or adapt textures so Handcrafted fits the Ashen resource pack.
- Preserve Handcrafted's intended visual identity while making its palette, shading, material treatment, and texture density consistent with Ashen.
- Pay particular attention to furniture, decorative blocks, workstations, storage, and household objects.
- Ensure textures remain coherent beside vanilla blocks and other already-integrated mods.
- Check blockstates, models, item models, and connected textures where applicable.
- Avoid generic recolors that lose distinctions between materials.
- Verify that relevant Handcrafted assets are covered and no missing textures or model errors are introduced.

---

## 6. Armor and Item Naming — Reduce Confusion

Audit armor sets and other easily confused items throughout the modpack.

### Wizard armor sets
There are currently two Wizard armor sets. Keeping both is fine, but their names should clearly communicate their differences in quality and progression.

- Rename the weaker set to communicate its inferior or earlier-tier status.
- For example, use a name such as "Shabby Wizard's [Armor Piece]" if appropriate.
- Keep the stronger set's name distinct and recognizable.
- Ensure naming is consistent across the helmet, chestplate, leggings, and boots.

### Broader naming audit
- Find other items with identical or highly similar names despite having different stats, purposes, or progression tiers.
- Prioritize armor, weapons, tools, accessories, and magic equipment.
- Rename only where confusion is likely.
- Use descriptive names that communicate material, quality, tier, or intended role.
- Preserve established lore and naming conventions.
- Update tooltips, quest references, recipes, translations, and other references affected by renamed items.

---

## 7. Recipe Selection — Conditional Recipe Cycle Button

Improve recipe selection wherever multiple recipes can produce the same output or satisfy the same crafting input.

- Add a small, sleek recipe-cycle button.
- Only display the button when the currently selected or inputted recipe has multiple valid options.
- Hide the button when only one recipe is available.
- Allow players to cycle between valid recipe alternatives without leaving the current interface.
- Ensure the selected recipe is clearly indicated.
- Preserve ingredient availability and craftability indicators when cycling.
- Make the button visually consistent with the existing Convergence interface.
- Avoid unnecessary UI clutter or overlapping controls.
- Ensure the selected recipe remains correct when the player changes inputs, switches inventories, or closes and reopens the interface.

---

## 8. Shoulder Surfing Reloaded — Mod Integration

Add Shoulder Surfing Reloaded:

https://www.curseforge.com/minecraft/mc-mods/shoulder-surfing-reloaded

- Use the appropriate Minecraft 1.21.1-compatible release.
- Verify compatibility with the existing NeoForge environment and installed camera, rendering, and combat mods.
- Ensure the camera behaves correctly with Punchy and Better Combat, where applicable.
- Check interactions with custom player animations, spellcasting, weapons, shields, and modded equipment.
- Configure sensible defaults without unnecessarily restricting player customization.
- Ensure camera positioning does not cause excessive clipping through the player, terrain, or nearby blocks.
- Test first-person and third-person transitions, camera collision, and modded combat animations.

---

## 9. Damage Over Time — Player Kill Attribution

Fix kill attribution for damage-over-time effects.

- Ensure enemies defeated by player-applied damage-over-time effects count as player kills.
- Cover applicable effects such as poison, burning, bleeding, magic damage, and other installed modded status effects.
- Preserve the original source of the damage and attribute kills to the player responsible for applying the effect.
- Ensure kill attribution works with experience, loot, advancements, quests, kill counters, and other systems that depend on player kills.
- Avoid incorrectly attributing environmental damage or effects applied by unrelated entities to the player.
- Test cases where the player applies an effect and the enemy is defeated after the player stops directly attacking.

---

## 10. HUD Layout — Atmospherics, Sleeping Clock, and Greenhouse Effect

Clean up HUD placement and prevent unnecessary overlay overlap.

### Create Atmospherics information card
- Move the Create Atmospherics information card to the left corner of the screen.
- Keep it readable without obstructing important gameplay information.

### Sleeping clock
- Move the clock displayed while sleeping away from the map area.
- Ensure it does not overlap the map, minimap, or other HUD elements.

### General overlay layout
- Audit relevant HUD elements for overlapping positions.
- Resolve existing conflicts and minimize unnecessary overlap.
- Preserve readability at different screen resolutions and GUI scales.
- Prefer clean spacing and consistent alignment over simply shrinking every overlay.
- Test with all relevant HUD mods enabled simultaneously.

### Greenhouse effect information card
- Change the greenhouse effect information card so it is only visible while the player holds Tab.
- Hide it completely when Tab is released.
- Ensure it does not remain visible because of an interrupted key press, interface transition, or another overlay state.
- Avoid interfering with Tab's existing inventory or interface functionality.

---

## 11. Nexus Search — Search Clearing and Interface Polish

Improve the Nexus search interface with convenient search-clearing behavior.

### Clear search when leaving an inventory
- Add a Nexus configuration option to automatically clear the search field when the player closes or leaves an inventory.
- Make this option configurable rather than forcing one behavior on every player.
- Ensure it works consistently when switching between inventories and interfaces.
- Preserve the search when the option is disabled.

### Search clear button
- Add a small, sleek "X" button beside the search field.
- Clicking it immediately clears the current search query.
- Only display the button when the search field contains text.
- Keep the button visually integrated with the existing Nexus interface.
- Ensure it does not interfere with typing, focus, or other search controls.

---

## 12. Integration and Quality Assurance

Treat these as interconnected changes rather than isolated additions.

### Before implementation
- Inspect installed versions and source/configuration files of relevant mods.
- Identify existing compatibility layers, mixins, resource-pack overrides, and custom implementations.
- Confirm every requested feature is supported by the actual installed mod versions.
- Prefer native configuration, datapack, resource-pack, or addon solutions where appropriate.
- Use custom code only when necessary and document why.
- Check for conflicts with existing Convergence recipes, progression, and questbook entries.

### Testing checklist
Verify that:

- Throwback tomes use mana instead of durability.
- Tome casting animations work with Punchy.
- Every Throwback tome has an appropriate, balanced cross-mod spell conversion recipe.
- Conversion recipes require multiple Arcane Essence and an appropriate secondary ingredient.
- Conversion recipes respect magic progression and are visible in JEI.
- Storage Link connected textures and brass pipes visually connect correctly.
- Nexus effects work across every supported accessory slot.
- Handcrafted assets are consistently integrated with Ashen.
- Confusing armor and item names are corrected without breaking references.
- Recipe cycling appears only when multiple valid recipes exist.
- Shoulder Surfing Reloaded works alongside existing camera, combat, and animation systems.
- Damage-over-time kills correctly count as player kills.
- HUD elements no longer create unnecessary overlap.
- Nexus search-clearing options and the clear button behave correctly.

### Required deliverables
1. Implemented changes, not just proposed changes.
2. A list of modified files, configurations, resource-pack assets, recipes, and code.
3. A complete Throwback tome conversion recipe table.
4. Any compatibility patches or custom implementations, with explanations.
5. A list of features that could not be implemented and the specific technical reason.
6. Testing results, including remaining bugs or known limitations.

**Final design principle:** Do not sacrifice progression balance, existing functionality, or visual cohesion just to complete an individual request. The final result should feel like these features were designed as part of the same modpack from the beginning.
