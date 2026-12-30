# Brief 2: Offgrid, Villages Unbound, Fight Club and Throwback

Added on 29 December 2026. In short, from the same request:

> Add / fully integrate Throwback. Don't add materials that are redundant, for example there are rubies in this mod: replace them with nether rubies and leave them in the nether; use a similar methodology with other items. Add the class types across the entire game and add Better Combat compat and Fight Club compat for everything applicable. Loot chests from this mod specifically should be rare. Heart crystals from this mod should also be rare and should have the same sprite/model as the heart crystals from Legendary Survival Overhaul. Integrate some loot items into other loot pools. Create a new mod that allows all boss drops from bosses of any/every mod to have their own player specific loot bag/boxes that are fire/lava proof etc. Integrate the new bosses etc into progression, update the quest system to match.

---

CREATE: CONVERGENCE — ADDITIONAL MOD INTEGRATIONS & GAMEPLAY EXPANSION
PROJECT-WIDE INSTRUCTION
Integrate the following proposals into the existing Create: Convergence redesign.
These are not isolated mod installations. Every accepted mod, feature, weapon, item, creature, class, and gameplay mechanic must be evaluated against the existing progression architecture and integrated into the broader experience.
The Lead Coordinator must coordinate these additions with the existing agents and update the master progression graph, recipe dependency graph, questbook, compatibility documentation, and implementation tracker.
Do not introduce redundant materials, overlapping mechanics, unnecessary progression branches, or disconnected content.
Preserve the existing design philosophy:
Cohesive progression.
Meaningful cross-mod integration.
Create-centered manufacturing.
Terraria-inspired interconnected progression.
Combat and equipment scaling.
Dimensional progression.
Ashen visual consistency.
Meaningful exploration and rewards.

1. OFFGRID — BUILDING FLEXIBILITY & ARCHITECTURAL INTEGRATION
Mod: Offgrid
Minecraft 1.21.1 files:
https://www.curseforge.com/minecraft/mc-mods/offgrid/files/all?page=1&pageSize=20&version=1.21.1&showAlphaFiles=hide
Objective
Evaluate, integrate, and configure Offgrid to expand building flexibility throughout Create: Convergence.
Offgrid provides features such as:
Multipart building.
Mixed slabs.
Windowlogging.
More flexible block placement.
Additional architectural possibilities.
The goal is to make building and factory construction less restrictive while preserving the visual identity and technical consistency of the modpack.
Implementation requirements
Inspect the appropriate Minecraft 1.21.1 NeoForge release.
Verify compatibility with the current Minecraft, NeoForge, Create, and installed building-related mods.
Audit the mod's complete feature set rather than only its advertised features.
Identify conflicts with existing blocks, multipart systems, blockstate implementations, and building mechanics.
Verify that supported blocks and combinations behave correctly.
Ensure features work in survival gameplay and do not introduce unintended duplication or placement exploits.
Evaluate interactions with Create machinery, moving contraptions, decorative blocks, and modded building materials.
Ensure building features do not cause rendering, collision, or performance problems.
Visual integration
Integrate Offgrid-supported blocks and combinations into the Ashen visual direction where applicable.
Preserve existing Ashen textures.
Ensure mixed block combinations have consistent visual transitions.
Check texture seams and model alignment.
Avoid introducing visually inconsistent building materials.
Verify compatibility with the existing shader and resource-pack configuration.
Progression and quest integration
Offgrid is primarily a building-quality and architectural feature.
Do not artificially gate basic building functionality behind progression.
If its features introduce genuinely new construction materials or manufacturing opportunities, integrate those naturally into the appropriate progression branches.
Deliverables
Mod compatibility report.
Complete feature audit.
Installation and configuration.
Documented conflicts or limitations.
Visual validation.
In-game testing.

2. VILLAGES UNBOUND — VILLAGE GENERATION & WORLD EXPLORATION
Datapack: Villages Unbound
Reference and gallery:
https://modrinth.com/datapack/villages-unbound/gallery
<escape>Decision: Evaluate before adoption. Do not automatically install it without checking compatibility and world-generation implications.</escape>
Objective
Evaluate Villages Unbound as a potential enhancement to village generation, settlement variety, and exploration.
The goal is to make the Overworld feel more interesting and populated with distinctive settlements without compromising world-generation stability or the existing progression balance.
Research and evaluation
Inspect the complete datapack, including its gallery, supported features, world-generation changes, structures, and dependencies.
Determine:
What village types and architectural styles it introduces.
How it modifies existing village generation.
Whether it adds new structures or modifies existing ones.
Which biomes and terrain types it supports.
Whether its structures use vanilla or modded blocks.
Whether it changes villager placement, professions, or trading.
Whether it conflicts with existing structure and world-generation mods.
Whether it works correctly with the modpack's world-generation configuration.
Integration requirements
If accepted:
Integrate it into a fresh test world.
Verify generation across relevant biomes.
Inspect village layouts and structure variety.
Check compatibility with existing structure mods.
Verify that villages do not generate in inappropriate terrain or overlap important structures.
Confirm that villager behavior and trading remain functional.
Check that generation does not create excessive structure density or performance issues.
Progression integration
Evaluate whether villages should contribute more meaningfully to progression.
Potential integration opportunities:
Distinctive settlements with different architectural identities.
Village-based exploration objectives.
Existing or new villager professions that support the modpack's progression.
Appropriate loot and trading opportunities.
Connections to early-game manufacturing and resource acquisition.
Do not make villages an alternative route that bypasses important Create manufacturing, boss, or dimensional progression.
Village loot and trades must be balanced against other resource sources.
Ashen integration
Review all structures and block palettes for consistency with Ashen.
Where practical:
Replace visually inconsistent materials with appropriate existing alternatives.
Maintain each settlement's architectural identity.
Preserve the intended visual variety.
Ensure custom or modified assets match Ashen's pixel density and palette.
Decision requirement
Produce a written recommendation:
Integrate as-is.
Integrate with modifications.
Integrate only selected features.
Reject due to compatibility, visual, or progression concerns.
If rejected, document the reason and any alternative approach worth considering.
Deliverables
Full feature and compatibility audit.
Gallery-based architectural reference documentation.
World-generation test results.
Progression and loot assessment.
Ashen compatibility assessment.
Final adoption recommendation.

3. FIGHT CLUB — EXPANDED WEAPON COMBAT & CREATE WEAPONRY INTEGRATION
Mod: Fight Club
Minecraft 1.21.1 versions:
https://modrinth.com/mod/fight-club/versions?g=1.21.1
Related mod: Create Weaponry
Combat compatibility: Better Combat
Objective
Add and fully integrate Fight Club into Create: Convergence.
Expand the combat system with additional weapon mechanics and make the existing Create Weaponry weapon types feel equally intentional, distinctive, and mechanically complete.
The Glaive, Katana, Mace, and Hammer weapon types from Create Weaponry must receive the same level of mechanical consideration as the weapons introduced or supported by Fight Club.
Everything applicable must work correctly with Better Combat.
3.1 Mod audit and compatibility
Before implementation:
Inspect all available Fight Club releases for Minecraft 1.21.1.
Identify the appropriate NeoForge-compatible release.
Inspect its complete weapon roster and mechanics.
Document weapon attributes, attacks, animations, effects, and special mechanics.
Inspect Create Weaponry's weapon implementations.
Inspect Better Combat's supported weapon configuration and animation systems.
Identify existing compatibility layers and conflicts.
Verify that all three mods can coexist with the current pack versions.
Do not assume that a weapon works with Better Combat merely because it appears in-game.
Test actual attack behavior and animation compatibility.
3.2 Create Weaponry weapon expansion
Develop distinctive mechanics for the following weapon types:
Glaive.
Katana.
Mace.
Hammer.
Use Fight Club's design philosophy as inspiration, but do not simply duplicate its weapon mechanics.
Each weapon type should have a recognizable combat identity.
Consider appropriate differences in:
Reach.
Attack speed.
Attack patterns.
Damage distribution.
Area coverage.
Mobility.
Defensive utility.
Special attacks.
Crowd-control characteristics.
Combat role.
These are design considerations, not instructions to give every weapon every possible feature.
Each weapon must have strengths, weaknesses, and a reason to choose it over another weapon.
Avoid making one weapon type universally superior.
3.3 Better Combat compatibility
Ensure all applicable weapons work correctly with Better Combat.
Check:
Attack animations.
Attack timing.
Weapon reach.
Hit detection.
Attack combinations.
Dual-wielding, if supported.
Special attacks.
Weapon-specific behavior.
Damage calculations.
Server-side synchronization.
Multiplayer consistency.
Do not implement visual animations that are disconnected from actual attack behavior.
If a weapon requires a custom animation or compatibility configuration, implement and document it appropriately.
3.4 Progression integration
Integrate Fight Club and Create Weaponry into the existing equipment and manufacturing progression.
Weapons should be crafted through meaningful combinations of:
Metals and alloys.
Processed materials.
Mechanical components.
Specialized manufacturing.
Dimensional resources.
Boss materials where appropriate.
Assign weapon tiers based on their actual strength and intended progression stage.
Do not make all weapons available immediately.
Advanced weapons should require appropriately advanced materials and manufacturing processes.
Ensure combat equipment progression is consistent with the redesigned enemy and boss difficulty.
3.5 Balance and testing
Test each weapon against representative enemies and bosses at the intended progression stage.
Evaluate:
Damage output.
Attack speed.
Effective reach.
Crowd control.
Animation responsiveness.
Resource costs.
Durability.
Combat role.
Performance in multiplayer.
Avoid balancing weapons exclusively around a single target dummy or damage-per-second measurement.
Different weapon roles should remain useful in different encounters.
Deliverables
Fight Club integration.
Full weapon compatibility audit.
Create Weaponry weapon mechanic expansion.
Better Combat compatibility for all applicable weapons.
Weapon progression and crafting integration.
Balance documentation.
Animation and multiplayer testing.
Complete weapon-by-weapon testing report.

4. THROWBACK — FULL CONTENT, CLASS, EXPLORATION & BOSS INTEGRATION
Mod: Throwback
Reference:
https://www.curseforge.com/minecraft/mc-mods/throwback
Objective
Add and fully integrate Throwback into Create: Convergence.
Throwback should become a meaningful part of the overall gameplay experience, including its content, materials, class types, loot, bosses, equipment, and progression opportunities.
Do not simply install the mod and leave its content disconnected from the rest of the pack.
Audit the entire mod before making changes.
Identify all of its:
Materials.
Items.
Weapons.
Armor.
Class types.
Enemies.
Bosses.
Structures.
Loot containers.
Progression mechanics.
Crafting recipes.
Unique gameplay systems.
Integrate the useful content into the existing progression architecture.
4.1 Material consolidation and redundancy prevention
Do not add redundant materials when an existing Convergence material can fulfill the same role.
For example:
If Throwback introduces Rubies, replace or consolidate them with the existing Nether Rubies concept.
Nether Rubies should remain associated with the Nether.
Preserve the intended rarity and acquisition identity of the material.
Update relevant recipes, loot tables, item references, tags, quest requirements, and visual assets consistently.
Apply the same methodology to other redundant materials.
For every potentially redundant item:
Identify its intended gameplay purpose.
Search the existing modpack for equivalent materials.
Compare rarity, acquisition, progression, and crafting roles.
Determine whether it should be retained, replaced, consolidated, or differentiated.
Update every relevant recipe and reference.
Verify that the change does not break existing mod functionality.
Do not indiscriminately rename unrelated materials or remove items that have genuinely distinct uses.
Create a material consolidation table documenting all decisions.
4.2 Class types throughout the game
Integrate Throwback's class types across the broader gameplay experience.
The class system must not feel isolated to Throwback-specific equipment or encounters.
Audit the class mechanics and determine how they interact with:
Existing weapons.
Fight Club.
Create Weaponry.
Better Combat.
Existing armor.
Accessories.
Boss progression.
Enemy progression.
Quest progression.
Other combat-related mods.
Make applicable class types meaningful throughout the entire game.
Where appropriate, expand or adapt existing items so that equipment from other mods can participate in the class system.
Avoid forcing every item into a class if doing so would create meaningless or incompatible classifications.
Class balance
Ensure class progression remains viable from early game through endgame.
Evaluate:
Weapon compatibility.
Damage scaling.
Equipment availability.
Armor and accessory interactions.
Special abilities.
Class-specific progression.
Boss encounter viability.
Avoid a class becoming obsolete because its equipment does not scale with the redesigned progression.
4.3 Better Combat and Fight Club compatibility
Ensure all applicable Throwback weapons work correctly with:
Better Combat.
Fight Club.
Create Weaponry.
Audit each weapon individually.
Check:
Weapon classification.
Animation assignment.
Attack behavior.
Reach.
Attack speed.
Damage calculations.
Special attacks.
Class interactions.
Multiplayer synchronization.
Do not assume that compatibility for one weapon automatically applies to the entire weapon roster.
Create compatibility configurations or custom implementations where necessary.
4.4 Loot chest rarity and distribution
Throwback loot chests should be rare and valuable discoveries.
Do not allow them to become a common source of progression-critical materials.
Review:
Spawn conditions.
Structure frequency.
Loot table contents.
Loot quantities.
Duplicate items.
Progression-stage appropriateness.
Balance their appearance frequency against the modpack's other structures and loot systems.
Integrate selected Throwback loot items into other appropriate loot pools where this improves world integration.
Examples of potential locations:
Existing structure chests.
Appropriate biome-specific loot.
Dimension-specific loot.
Rare encounter rewards.
Progression-appropriate exploration rewards.
Do not distribute all Throwback items everywhere.
Every item should have an appropriate source and rarity.
Maintain meaningful differences between ordinary loot, rare discoveries, boss rewards, and progression-critical materials.
4.5 Heart Crystal rarity and visual integration
Throwback Heart Crystals should also be rare.
Their acquisition must be balanced against the existing health progression system.
Do not allow them to make player health progression trivial or excessively easy to accumulate.
Integrate their appearance with the Heart Crystals from Legendary Survival Overhaul.
The Throwback Heart Crystal should use the same sprite/model presentation as the corresponding Legendary Survival Overhaul Heart Crystal.
Inspect the actual assets and rendering implementation.
Where possible, reuse the existing LSO asset or implement an appropriate resource-pack override rather than creating a visually approximate replacement.
Verify:
Item icon.
In-world model.
GUI presentation.
Texture resolution.
Model orientation.
Visual consistency.
Functional behavior.
Do not change the underlying functionality of either item unless required for compatibility and explicitly documented.
4.6 Unified boss loot bag system — New custom mod
Create a dedicated custom mod or an appropriately modular implementation to provide a unified boss loot bag system.
Objective: All boss drops from bosses belonging to any installed mod should be deliverable through player-specific loot bags or loot boxes.
The system must not be limited to Throwback bosses.
It should work across the entire modpack, including existing and newly integrated boss mods.
Core functionality
Develop a reusable system that:
Detects supported boss defeat events.
Identifies the relevant boss and its loot.
Creates the appropriate boss-specific reward container.
Associates the reward with the eligible player or players.
Prevents unrelated players from claiming another player's rewards.
Supports multiplayer encounters.
Preserves appropriate loot quantities and drop chances.
Handles bosses with multiple reward types.
Supports custom boss loot tables.
Provides clear item descriptions and identification.
Player-specific reward ownership
Loot must be associated with the appropriate player.
Determine and document how eligibility is calculated for multiplayer encounters.
Consider:
Damage contribution.
Participation.
Proximity.
Existing boss reward rules.
Party or team mechanics.
Boss-specific reward conditions.
Avoid rewarding players who were not meaningfully involved (having never damaged the boss) in an encounter unless the existing boss design explicitly supports shared rewards.
Make the ownership system reliable across multiplayer sessions.
Environmental protection
Loot bags and boxes must be fire- and lava-proof.
They must not be destroyed by:
Fire.
Lava.
Ordinary environmental damage that would destroy a normal dropped item, where the system can reliably prevent it.
They must remain recoverable after dangerous boss encounters.
Evaluate how the implementation behaves when:
The player dies.
The player disconnects.
The server restarts.
The reward is not collected.
Multiple bosses are defeated.
Several players receive rewards simultaneously.
Prevent item duplication, lost rewards, and ownership exploits.
Boss-specific reward identity
Loot containers should clearly identify their source boss.
Possible presentation:
Boss-specific names.
Distinctive icons.
Source information.
Appropriate visual effects.
Different container appearances where justified.
Do not reduce every boss reward to an indistinguishable generic container.
Preserve the identity and value of each boss encounter.
Compatibility and extensibility
The system must be modular.
Do not hardcode compatibility for only the currently installed bosses.
Design a registration or integration mechanism that can support additional boss mods and future content.
Audit each installed boss mod and determine how its drops are currently generated.
Preserve existing loot behavior wherever possible.
Where direct interception of boss drops is unreliable, use an appropriate supported API, event, loot-table integration, or compatibility implementation.
Do not silently suppress existing drops.
Ensure each boss's reward logic is documented and tested.
Progression integration
Boss loot bags must become part of the broader reward architecture.
Boss-specific drops should remain meaningful.
The new system should improve reward reliability and multiplayer fairness without removing the excitement of rare drops or trivializing boss materials.
Consider whether specific bosses should reward:
Guaranteed core materials.
Chance-based rare materials.
Equipment components.
Class-specific rewards.
Progression unlock items.
Cosmetic or collectible rewards.
The final reward structure must respect each boss's intended role in progression.
4.7 Integrate Throwback bosses into overall progression
Audit every Throwback boss and determine its correct place in the redesigned progression.
For each boss, establish:
Intended progression stage.
Required equipment.
Expected combat difficulty.
Encounter location.
Prerequisite objectives.
Reward structure.
Material drops.
Related equipment.
Connections to other mods.
Questbook dependencies.
Adjust boss health, damage, mechanics, and rewards to fit the broader combat progression.
Do not leave Throwback bosses disconnected from the new enemy and boss difficulty tiers.
Integrate appropriate bosses into dimensional progression where their encounter locations and content justify it.
4.8 Questbook integration
Update the questbook to include all relevant Throwback content.
Include:
Class introductions.
Class equipment progression.
New materials.
Exploration objectives.
Rare loot discoveries.
Heart Crystal acquisition.
Boss encounters.
Boss-specific loot bags.
Important crafting recipes.
Progression milestones.
Quests should explain how Throwback content connects to the rest of Create: Convergence.
Avoid creating a completely separate Throwback-only quest chapter that feels disconnected from the main progression.
4.9 Ashen visual integration
All applicable Throwback items, blocks, weapons, loot containers, and other assets must be reviewed for Ashen compatibility.
Pay particular attention to:
Nether Rubies.
Heart Crystals.
Boss loot bags.
Weapons.
Armor.
Materials.
Custom blocks.
GUI assets.
Reuse or adapt existing Ashen-compatible assets wherever appropriate.
Ensure all custom or replaced assets maintain consistent pixel density, palette, shading, and material treatment.
4.10 Throwback deliverables
Produce:
Throwback installed and verified.
Complete mod content audit.
Material redundancy and consolidation report.
Nether Ruby replacement and integration where applicable.
Integrated class progression.
Better Combat compatibility.
Fight Club compatibility.
Create Weaponry compatibility where applicable.
Rare and balanced Throwback loot chests.
Rare Heart Crystal acquisition.
LSO-compatible Heart Crystal appearance.
Unified player-specific boss loot bag system.
Fire- and lava-proof reward containers.
Compatibility with all relevant installed boss mods.
Boss progression integration.
Questbook updates.
Ashen visual integration.
Complete testing and documentation.

PART VI — CROSS-SYSTEM INTEGRATION REQUIREMENTS
5. Shared Progression Architecture
The Lead Coordinator must integrate all accepted content into one progression graph.
Do not create separate, unrelated progression systems for Offgrid, Villages Unbound, Fight Club, or Throwback.
Evaluate how each contributes to:
Exploration.
Building.
Manufacturing.
Equipment.
Combat.
Boss progression.
Dimensional progression.
Loot.
Player progression.
Important relationships
The following systems must be reviewed together:
Fight Club + Create Weaponry + Better Combat + Throwback
All applicable weapons must have coherent mechanics, animations, class interactions, and progression placement.
Throwback + existing boss mods + custom boss loot system
Bosses must retain their identity while participating in the unified player-specific reward system.
Throwback + Legendary Survival Overhaul
Heart Crystal appearance and health progression must be visually and mechanically consistent.
Offgrid + Create + Ashen
Architectural flexibility must work with factory construction and maintain visual consistency.
Villages Unbound + world generation + loot progression
Village changes must coexist with existing world-generation mods and contribute to exploration without bypassing the intended progression.
6. Updated Agent Ownership
Assign the following responsibilities:
Lead Coordinator
Coordinate all additions.
Resolve integration conflicts.
Approve mod adoption decisions.
Maintain the unified progression architecture.
Review the complete cross-system integration.
Progression Architect
Evaluate material redundancy.
Integrate Throwback classes and bosses into progression.
Assess Villages Unbound's exploration and loot impact.
Determine unlock stages for new equipment and content.
Recipe Engineer
Integrate relevant materials into Create manufacturing.
Consolidate redundant materials.
Update recipes affected by Nether Ruby replacement.
Integrate equipment crafting and relevant boss materials.
Avoid redundant resource-generation routes.
Quest Designer
Integrate new class, weapon, boss, exploration, and building content.
Update all affected quest dependencies.
Document boss loot and reward milestones.
Combat Designer
Integrate Fight Club and Create Weaponry mechanics.
Review Throwback weapon behavior.
Coordinate class-based combat.
Balance Throwback bosses and other new encounters.
World Designer
Evaluate Villages Unbound.
Review world-generation compatibility.
Integrate relevant structures, exploration, and encounter locations.
Equipment Designer
Audit all Fight Club, Create Weaponry, and Throwback equipment.
Establish weapon roles.
Integrate class compatibility.
Balance equipment across the complete progression.
Visual Designer
Integrate Offgrid and Villages Unbound assets where applicable.
Match Throwback materials and equipment to Ashen.
Reuse the LSO Heart Crystal visual assets.
Design consistent boss loot container appearances.
QA Engineer
Test all new mod combinations.
Validate weapon animations and combat behavior.
Test boss reward ownership.
Test environmental loot protection.
Validate world generation.
Check material and recipe consistency.
Test all progression and quest changes.

PART VII — TESTING & ACCEPTANCE CRITERIA
7. Required validation
Do not consider any addition complete simply because the mod loads.
Offgrid
Verify all relevant building features.
Test mixed slabs and multipart combinations.
Test block placement and collision.
Test Create-related construction interactions.
Verify visual consistency.
Villages Unbound
Test new-world generation.
Inspect representative biomes.
Check structure compatibility.
Check villager behavior.
Check loot balance.
Verify performance.
Fight Club and Create Weaponry
Test every applicable weapon individually.
Verify Better Combat integration.
Verify animation and attack behavior.
Test multiplayer synchronization.
Check class and progression compatibility.
Throwback
Verify material consolidation.
Check recipes and item references.
Test class mechanics.
Test all applicable weapon compatibility.
Verify rare loot chest distribution.
Verify Heart Crystal rarity.
Verify Heart Crystal visual matching.
Unified boss loot system
Test every supported boss integration.
Verify:
Correct boss identification.
Correct reward generation.
Player-specific ownership.
Multiplayer fairness.
Fire and lava protection.
Persistence across server restarts.
No lost or duplicated rewards.
Correct handling of multiple players.
Compatibility with existing boss loot tables.
Questbook and progression
Verify that every accepted addition has the correct:
Progression stage.
Prerequisites.
Crafting dependencies.
Boss and exploration objectives.
Rewards.
Unlock conditions.
Ensure the new content feels like part of the same modpack.
8. Final deliverables
Produce:
Updated mod list and compatibility report.
Offgrid integration and test report.
Villages Unbound evaluation and adoption decision.
Fight Club and Create Weaponry weapon integration documentation.
Better Combat compatibility report.
Throwback full content audit.
Material consolidation table.
Class progression documentation.
Updated boss progression graph.
Unified boss loot system source code and documentation.
Boss-by-boss reward integration matrix.
Updated questbook.
Ashen compatibility assets.
Full testing report.
Updated master progression and dependency graphs.

FINAL EXECUTION REQUIREMENT
Treat these additions as part of the existing Create: Convergence redesign, not a separate project.
Research each mod thoroughly before implementation.
Integrate mandatory additions where compatibility permits, and make explicit adoption decisions for proposed content that requires evaluation.
Prioritize:
Compatibility and technical correctness.
Progression cohesion.
Meaningful gameplay.
Material and mechanic consolidation.
Combat and reward balance.
Visual consistency.
Long-term maintainability.
Do not introduce redundant materials, duplicate mechanics, disconnected quest chapters, or arbitrary progression gates.
Every new system must have a clear purpose within the larger experience.
The final result should feel like these mods were deliberately selected, adapted, and integrated as part of one cohesive Create-focused modpack.
