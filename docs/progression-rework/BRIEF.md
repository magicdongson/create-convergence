# CREATE: CONVERGENCE — COMPLETE MULTI-AGENT PROGRESSION, GAMEPLAY & VISUAL REDESIGN

## PROJECT MISSION

Perform a comprehensive redesign of Create: Convergence, transforming it into a cohesive, interconnected Minecraft progression experience that feels like a single, intentionally designed content expansion rather than a collection of individually functioning mods.

This is a substantial development project involving progression architecture, recipes, manufacturing systems, renewable resource generation, quests, combat, bosses, dimensions, world difficulty, equipment, resource-pack integration, and technical optimization.

**Use multiple specialized development agents working under one coordinating lead agent. All agents must have their own individually visible sub-chats.**

The lead agent must coordinate the overall project while specialized agents independently research, design, implement, and test their assigned systems.

The finished experience should have:

- Deeply interconnected crafting and manufacturing progression.
- Meaningful early-, mid-, late-, and endgame technologies.
- Recipe trees where previously acquired items remain relevant throughout progression.
- Extensive renewable resource generation through Create processing.
- Integration of Create: Ultimate Factory as the foundation for renewable-resource recipes.
- A cohesive questbook guiding the entire experience.
- Combat progression that scales alongside technological advancement.
- New and progressively more dangerous enemies, elite creatures, and bosses.
- Deliberate dimensional progression integrated into the main gameplay loop.
- Weapons, tools, and armor with meaningful progression scaling.
- Complete visual cohesion with the Ashen 16x resource pack.
- Thorough testing, documentation, and maintainable implementation.

**Take your time. Prioritize design quality, meaningful gameplay, compatibility, and completeness over implementation speed.**

---

# PART I — PROJECT SETUP & MULTI-AGENT ORGANIZATION

## 1. Isolated Development Environment

Perform all work in a completely separate development environment.

**Existing project:**
https://github.com/magicdongson/create-convergence

Create:

- A new Git branch named `convergence-progression-rework`.
- A separate Prism Launcher instance cloned from the existing development instance.
- A dedicated location for shared project documentation, design specifications, and agent coordination.

Preserve the original Git branch and Prism instance completely untouched.

The new instance must retain the original Minecraft version, NeoForge version, Java configuration, mod versions, and existing mod list unless an explicitly approved change is necessary.

All changes must be committed incrementally with descriptive commit messages.

## 2. Mandatory Multi-Agent Visibility & Sub-Chat Organization

**Every specialized agent must operate as a separate, individually visible sub-agent with its own dedicated sub-chat.**

Do not run the entire project through one agent with hidden delegation or consolidate all specialist work into one conversation.

I want to be able to:

- See every agent independently.
- Open and review each agent's conversation.
- Follow research, design decisions, and implementation progress.
- Communicate with individual agents.
- Review completed work and unresolved issues.
- Monitor dependencies and integration progress.

Create nine visible sub-chats:

1. **Lead Coordinator – Project Architecture & Integration**
2. **Progression Architect – Mod Audit & Progression Design**
3. **Recipe Engineer – Manufacturing & Cross-Mod Recipes**
4. **Quest Designer – Questbook & Player Experience**
5. **Combat Designer – Enemies, Elites & Bosses**
6. **World Designer – Dimensions & World Progression**
7. **Equipment Designer – Weapons, Tools & Armor**
8. **Visual Designer – Ashen Resource Pack & SSS**
9. **QA Engineer – Compatibility, Performance & Testing**

The Recipe Engineer must also own the renewable-resource expansion, with support from the Progression Architect and QA Engineer.

Do not simulate separate agents by merely labeling sections of one agent's output.

Use actual independently visible sub-agent conversations if the development environment supports them. If it does not, explicitly report that limitation and use the closest genuinely supported alternative. Never pretend that hidden delegation or ordinary separate task notes are visible sub-chats.

## 3. Agent Responsibilities

### Agent 0 — Lead Architect & Integration Coordinator

Own the overall project.

Responsibilities:

- Audit the existing project.
- Read and incorporate the design philosophy in Vazkii's modpack design guide.
- Establish the overall progression architecture.
- Define progression stages and milestones.
- Create the master progression dependency graph.
- Establish shared material, balance, naming, and design conventions.
- Assign specialized agents their responsibilities.
- Maintain a central task tracker.
- Identify overlapping responsibilities and conflicts.
- Coordinate Git branches, merges, and shared files.
- Review proposed changes before integration.
- Ensure all subsystems work together.
- Perform final progression, compatibility, and gameplay validation.

Maintain one authoritative design document that all agents must follow.

### Agent 1 — Mod Audit & Progression Architecture

Audit all installed mods and their relevant content.

Identify:

- Existing progression stages.
- Recipes, machines, materials, and components.
- Redundant or underutilized content.
- Disconnected progression branches.
- Cross-mod integration opportunities.
- Progression exploits and bypasses.
- Renewable resources and existing methods of obtaining them.
- Materials that are unnecessarily dependent on finite exploration, mining, or combat sources.

Deliver:

- Complete mod audit.
- Progression-stage specification.
- Material and component hierarchy.
- Master dependency graph.
- Renewable-resource audit.
- Recommended progression changes.

### Agent 2 — Recipe Engineering, Manufacturing & Renewable Resource Generation

Own the recipe and manufacturing redesign throughout the pack.

Responsibilities:

- Integrate Create: Ultimate Factory.
- Audit its complete recipe collection.
- Expand renewable resource generation across vanilla and modded content.
- Integrate manufacturing processes across mods.
- Rework alloys, intermediate components, machine recipes, and production chains.
- Keep earlier components relevant in later stages.
- Introduce meaningful multi-stage manufacturing.
- Remove redundant intermediates.
- Prevent unintended recipe bypasses.
- Preserve appropriate alternative production methods.
- Document every recipe addition and modification.

Use Terraria's Zenith crafting progression as inspiration.

Advanced items should bring together components and technologies from multiple previously established manufacturing branches.

Do not simply make recipes more expensive. Make them more meaningful.

### Agent 3 — Questbook & Player Progression Experience

Completely redesign the questbook.

Responsibilities:

- Organize quests around the new progression architecture.
- Establish clear stage transitions.
- Introduce manufacturing, exploration, combat, and dimensional objectives.
- Explain the purpose of important components and production chains.
- Integrate boss and enemy unlock milestones.
- Integrate dimensional progression.
- Introduce renewable-resource and factory-development milestones.
- Balance rewards.
- Improve descriptions, icons, navigation, and organization.

The questbook should guide players without becoming an overwhelming checklist of individual recipes.

### Agent 4 — Combat, Enemy & Boss Progression

Responsibilities:

- Audit existing hostile creatures and bosses.
- Establish enemy difficulty tiers.
- Rebalance boss health, damage, abilities, and encounters.
- Introduce elite creature variants.
- Reuse suitable existing models, textures, animations, sounds, and behaviors.
- Develop new high-quality creatures when necessary.
- Increase the appearance frequency of selected dangerous creatures at appropriate milestones.
- Introduce meaningful enemy drops and boss rewards.
- Integrate enemy and boss unlocks with the questbook.

Use Terraria's Hardmode as inspiration for progression-based enemy unlocks and world difficulty changes.

Use Mutant Monsters as inspiration for substantial elite creature variants:

https://www.curseforge.com/minecraft/mc-mods/mutant-monsters

Do not limit the design to Mutant Monsters or existing creature mods.

Create a dedicated mod if necessary to provide modular progression-based spawning, elite variants, and difficulty management.

### Agent 5 — Dimensional Progression & World Integration

Responsibilities:

- Audit all available dimensions.
- Establish deliberate dimensional progression.
- Assign dimensions appropriate progression stages.
- Integrate dimensional materials into the manufacturing graph.
- Assign appropriate enemies, elites, and bosses to each dimension.
- Establish exploration objectives.
- Integrate dimensional progression with quest dependencies.
- Introduce progression-based world changes.

The Overworld, Nether, End, and additional modded dimensions must feel like interconnected parts of one larger progression system.

### Agent 6 — Weapons, Tools, Armor & Equipment Progression

Responsibilities:

- Audit existing equipment.
- Establish meaningful equipment tiers.
- Rebalance weapon damage and armor protection.
- Allow substantially stronger weapons and tools in later stages.
- Introduce unique weapon effects and specialized equipment properties.
- Integrate alloys and advanced components into equipment crafting.
- Incorporate dimensional and boss materials.
- Balance durability, repair, and equipment limitations.

Combat equipment should be another meaningful branch of the manufacturing progression.

### Agent 7 — Ashen Resource Pack & Visual Integration

Responsibilities:

- Audit all custom and modded assets.
- Inspect the existing Ashen 16x resource pack.
- Establish its texture, shading, palette, model, and material conventions.
- Rework applicable block and item textures.
- Match stone backgrounds to Ashen's corresponding stone textures.
- Implement appropriate subsurface scattering properties.
- Review models, GUI icons, machine textures, particles, and visual effects.
- Ensure the resource pack works correctly with the existing shader configuration.

Use Ashen as the visual source of truth.

### Agent 8 — Technical Integration, Performance & Quality Assurance

Responsibilities:

- Audit datapacks, scripts, configuration systems, and quest implementations.
- Validate recipe definitions and dependencies.
- Check mod compatibility and API usage.
- Identify performance bottlenecks.
- Optimize expensive inventory operations and synchronization.
- Check for recipe conflicts and progression exploits.
- Validate resource-pack and shader compatibility.
- Test multiplayer synchronization where applicable.
- Continuously review the other agents' work.
- Maintain a bug tracker and verify resolutions.
- Validate renewable-resource recipes, probability distributions, automation, and resource loops.

## 4. Agent Coordination & Shared Development Rules

All agents must work from the same authoritative project documentation.

The lead coordinator must maintain:

- Progression-stage specification.
- Master recipe dependency graph.
- Material and component reference.
- Renewable-resource coverage matrix.
- Create: Ultimate Factory recipe reference.
- Boss and enemy progression specification.
- Dimensional progression specification.
- Questbook structure.
- Ashen visual reference specification.
- Implementation and integration tracker.

### Task ownership

Assign clear ownership of files and systems.

Avoid multiple agents independently modifying the same scripts, recipes, quest chapters, or resource-pack assets.

When multiple agents need to modify shared systems:

1. Assign one primary owner.
2. Have other agents submit proposals or changes for review.
3. Integrate changes through the lead coordinator.
4. Test the combined implementation before merging.

### Parallel execution

Parallelize independent work wherever possible.

For example:

- Ashen asset auditing can run alongside progression research.
- Combat auditing can run alongside recipe auditing.
- Quest structure can be designed alongside dimensional progression.
- Renewable-resource auditing can run alongside the main recipe audit.
- Recipe implementation can begin once progression dependencies are approved.

Do not allow dependent implementation to begin before shared specifications are established.

### Communication and progress visibility

Every agent must report:

- What it inspected.
- What it intends to change.
- Dependencies on other agents.
- Files and systems it owns.
- Implementation status.
- Testing performed.
- Remaining issues.

Maintain these visible statuses:

- Not started.
- Researching.
- Planning.
- Implementing.
- Testing.
- Awaiting integration.
- Completed.
- Blocked.

The lead coordinator must periodically provide consolidated progress reports.

Important architectural decisions must be documented in the shared project files and communicated to affected agents.

---

# PART II — UNIFIED PROGRESSION & GAMEPLAY DESIGN

## 5. Overall Progression Philosophy

Use Vazkii's modpack design guide as a foundational design reference:

https://vazkii.notion.site/How-I-Design-Modpacks-0c9966d96f3843fea722446db8662bd6

Apply its principles throughout the project.

The experience should feel like a deliberately designed Create expansion, not a collection of mods with unrelated progression systems.

Core principles:

- Meaningful progression over recipe quantity.
- Meaningful integration over forced dependencies.
- Gameplay depth over artificial grind.
- Multiple interconnected progression branches.
- Clear progression milestones.
- Early-game technologies remaining useful later.
- Distinctive content from every integrated mod.
- Gradual introduction of complexity.
- A satisfying endgame rewarding mastery of the entire ecosystem.

## 6. Interconnected Recipe Trees & Manufacturing Progression

Use Terraria's Zenith crafting progression as a major inspiration.

I want recipe trees where early components become important ingredients in increasingly advanced technologies.

Advanced machinery should require products from previously established manufacturing chains.

Different branches should eventually converge into sophisticated components and endgame technologies.

Examples:

- Early alloys becoming essential machine components.
- Create processing chains supplying materials to other technologies.
- Specialized machinery unlocking new manufacturing methods.
- Dimensional resources becoming ingredients in advanced alloys.
- Boss drops contributing to sophisticated equipment or machine components.
- Advanced technologies requiring products from multiple previously developed branches.

Do not introduce arbitrary dependencies or excessive intermediate items.

Every recipe should have a logical purpose and contribute to the broader manufacturing ecosystem.

Create a comprehensive dependency graph before implementing changes.

## 7. Progression Stages & Technological Advancement

Establish distinct progression stages based on the actual content of the modpack.

Each stage must introduce meaningful new capabilities.

Define:

- Primary objectives.
- Materials and alloys.
- New manufacturing processes.
- Machinery.
- Components.
- Combat equipment.
- Enemy difficulty.
- Boss encounters.
- Dimensional objectives.
- Major unlocks.
- Connections to previous and future stages.

Allow parallel progression branches where appropriate.

The player should gradually develop increasingly sophisticated factories and combat capabilities.

Do not force all progression into a single linear chain.

## 8. Renewable Resource Generation & Create: Ultimate Factory Integration

### Core objective

Integrate **Create: Ultimate Factory** into the modpack and use its design philosophy as the foundation for expanding renewable resource generation throughout Create: Convergence.

Mod reference:

https://www.curseforge.com/minecraft/mc-mods/create-ultimate-factory

Minecraft 1.21.1 NeoForge files:

https://www.curseforge.com/minecraft/mc-mods/create-ultimate-factory/files/all?page=1&pageSize=20&version=1.21.1&showAlphaFiles=hide

The goal is to make a much wider selection of vanilla and modded resources renewable through Create processing recipes, particularly materials that are normally finite, difficult to obtain, or dependent on exploration, mining, or combat.

Follow the general philosophy of Create: Ultimate Factory:

Take renewable or farmable materials, process them through existing Create machinery, and give them a chance to produce more valuable resources.

Rare outputs should have appropriately low probabilities. Common outputs can be more reliable.

**Do not create an entirely new geological extraction or resource-generation system.** Prioritize straightforward, well-integrated Create processing recipes that feel like natural extensions of Ultimate Factory.

### 8.1 Integrate Create: Ultimate Factory

Install the appropriate Minecraft 1.21.1 NeoForge release.

Before implementation:

- Verify the correct file and dependencies.
- Verify compatibility with the existing Minecraft, NeoForge, Create, and addon versions.
- Inspect the mod's complete existing recipe collection.
- Identify all recipe types.
- Document ingredients and processing methods.
- Record output quantities and probability distributions.
- Identify its existing renewable inputs and outputs.
- Identify recipes that overlap with the current modpack.

Preserve original functionality unless a specific recipe needs adjustment for modpack balance.

Treat Ultimate Factory's existing recipes as the reference standard for new renewable-resource recipes.

Avoid duplicating recipes that it already provides.

Do not directly modify the original mod's files. Implement additions and adjustments through appropriate datapacks, KubeJS, or other compatible systems.

### 8.2 Audit renewable resource coverage across the entire pack

Investigate the entire modpack and identify materials that could benefit from renewable production.

Prioritize:

- Rare ores and minerals.
- Nether and End resources.
- Modded metals and alloys.
- Rare crafting ingredients.
- Materials used extensively in equipment, machinery, and progression.
- Resources normally obtained through limited structures, exploration, or mob drops.

Use the following list as an investigation checklist, not an instruction to add every recipe regardless of balance.

| Resource | Desired investigation |
|---|---|
| Glowstone | Expand existing Soul Sand crushing |
| Netherite Scraps | Expand existing Nether Brick crushing |
| Mithril | Introduce a renewable processing route |
| Diamonds | Review and integrate existing coal-based production |
| Amethyst | Expand renewable crystal processing |
| Nether Quartz | Introduce renewable mineral processing |
| Lapis Lazuli | Expand limestone-based production |
| Blaze Powder | Review Scoria processing |
| Ender Pearls | Expand End Stone processing |
| Rare modded ores | Create equivalent renewable processing routes where appropriate |

Inspect all existing recipes and sources before making changes.

Do not add a second recipe simply because the resource appears on this list.

### 8.3 Mandatory Renewable-Resource Decision Matrix

**Before implementing any renewable-resource recipe, the agents must complete a decision matrix for every candidate resource.**

This matrix is mandatory. Do not jump directly from identifying a resource to creating a recipe.

The purpose is to establish which resources genuinely benefit from renewable production, which should remain tied to their existing gameplay sources, and how any new production route should fit into the larger progression system.

The Recipe Engineer owns the matrix. The Progression Architect must review progression decisions, and the QA Engineer must verify technical feasibility and balance.

#### A. Required candidate evaluation table

Create one row for every investigated candidate, including resources ultimately rejected.

Use this structure:

| Evaluation field | Required information |
|---|---|
| Resource | Exact item, block, or material; include relevant mod and item ID |
| Current sources | All known existing acquisition methods |
| Current renewability | Renewable, partially renewable, finite, or renewable only through limited conditions |
| Existing Create recipes | All relevant existing recipes, including Ultimate Factory |
| Existing modded alternatives | Rituals, mob drops, structures, machines, trading, or other methods |
| Progression importance | Early, mid, late, endgame, or progression-critical |
| Current scarcity | Common, uncommon, rare, very rare, or effectively limited |
| Demand | Approximate importance and quantity required by major recipes |
| Proposed renewable input | Farmable or reliably renewable input material |
| Proposed processing method | Crushing, washing, haunting, mixing, milling, pressing, or another supported method |
| Proposed output | Item, quantity, and probability |
| Required infrastructure | Machines, power, automation, and prerequisite technology |
| Progression unlock | The stage or milestone at which the recipe becomes available |
| Gameplay impact | Effects on mining, exploration, combat, dimensions, and existing acquisition methods |
| Exploit assessment | Duplication, feedback loops, resource inflation, or progression bypass risks |
| Recommendation | Implement, modify existing route, defer, or reject |
| Reasoning | Specific explanation supporting the decision |

Do not use vague assessments. Every recommendation must be supported by the actual recipes, item sources, and progression context found in the project.

#### B. Mandatory decision categories

Assign every candidate one of these four decisions:

**1. Implement — New renewable route**

Use when:

- The resource is important to ongoing manufacturing or progression.
- Its current acquisition is meaningfully finite, inconvenient, or excessively dependent on repeated exploration.
- A suitable renewable input exists.
- A Create processing route is technically feasible.
- The route does not invalidate important gameplay.

Document the complete proposed recipe and unlock conditions.

**2. Modify — Existing renewable route**

Use when:

- A renewable recipe already exists.
- Its output rate, input requirements, processing method, or progression placement needs adjustment.
- Ultimate Factory already covers the resource, but the existing implementation needs integration or balancing.

Avoid creating duplicate recipes.

**3. Defer — Renewable route should unlock later**

Use when:

- Renewable production is desirable.
- The resource is too important or powerful to make renewable at its current progression stage.
- An appropriate manufacturing technology or dimensional milestone has not yet been reached.
- Additional progression research is necessary.

Record the intended unlock condition and what information is still missing.

**4. Reject — Keep existing acquisition methods**

Use when:

- The resource is already sufficiently renewable.
- Its finite or exploration-based acquisition is an important gameplay objective.
- Making it renewable would trivialize a boss, dimension, structure, or major milestone.
- No logical Create processing route exists.
- The proposed route would create unacceptable balance or technical problems.

Every rejection must include a specific explanation. Do not reject candidates simply because they are difficult to implement.

#### C. Renewable-resource decision scoring

In addition to the decision category, score each candidate from 1–5 in the following areas:

| Criterion | Score 1 | Score 5 |
|---|---|---|
| Progression demand | Rarely needed | Essential across major progression branches |
| Acquisition difficulty | Already easy to obtain | Highly restrictive or burdensome |
| Renewable input suitability | No logical input | Abundant, reliable farmable input |
| Create integration suitability | Forced or awkward | Natural, intuitive Create processing route |
| Factory value | Little automation benefit | Strong long-term factory purpose |
| Balance safety | High risk of bypassing progression | Easy to balance without invalidating existing gameplay |

Use these scores as a structured comparison aid, not an automatic recipe-generation formula.

A high score does not automatically mean a resource must become renewable. Progression-critical materials, unique boss rewards, and dimension-specific materials require explicit design review.

Include a short written justification for the final decision.

#### D. Candidate priority

Assign each candidate a priority:

- **Critical:** Required for a major progression or manufacturing bottleneck.
- **High:** Important recurring material with meaningful factory potential.
- **Medium:** Useful quality-of-life or secondary manufacturing opportunity.
- **Low:** Optional convenience or niche material.
- **Excluded:** Deliberately retained as finite, exploration-based, combat-based, or otherwise restricted.

The priority should influence implementation order, not override the decision category.

#### E. Required decision matrix output

Deliver a complete matrix covering:

- Vanilla resources.
- Nether and End resources.
- Create and addon resources.
- Every relevant modded metal and alloy.
- Magical materials.
- Rare crafting ingredients.
- Important equipment and machinery components.
- Relevant mob- and boss-associated materials.

The agents must inspect actual installed mods, recipe files, tags, and acquisition methods. Do not assume that a resource is absent or nonrenewable without checking.

Include a separate list of resources that were considered but intentionally excluded.

The matrix must be updated whenever a new material is introduced into the progression system or an existing acquisition method changes.

### 8.4 Follow Ultimate Factory's recipe design philosophy

Use familiar Create processing mechanics wherever appropriate:

- Crushing.
- Milling.
- Washing / Splashing.
- Haunting.
- Mixing.
- Compacting.
- Pressing.
- Other existing Create processing types supported by the installed version and addons.

Examples of intended design:

- Crushing renewable Soul Sand to produce Glowstone Dust.
- Crushing renewable Nether Bricks to produce Netherite Scraps at an extremely low probability.
- Crushing renewable Limestone to obtain Quartz and Lapis Lazuli.
- Crushing renewable End Stone to obtain Ender Pearls at a low probability.
- Using renewable materials and existing Create processing chains to obtain additional rare resources.

These examples describe the intended design philosophy. Verify existing recipes before changing or adding anything.

Do not force every resource into a crushing recipe.

Choose the most appropriate processing mechanic for the material being produced.

The processing method, ingredients, output quantity, and probability must make sense together.

### 8.5 Extend renewable production to modded materials

Pay particular attention to materials from mods already installed in the pack.

Investigate:

- **Iron's Spells 'n Spellbooks:** Mithril and other magical materials.
- **Advanced Netherite:** Netherite-related materials.
- **Immersive Engineering:** Metals and industrial materials.
- **Create and its addons:** Modded stones, minerals, and processing materials.
- **Alloy Gear:** Alloy materials and equipment progression.
- **Occultism:** Resources already obtainable through rituals.
- **Thaumaturge:** Magical resources and materials.
- **Other installed mods:** Rare or important crafting ingredients.

For example, Mithril should have a renewable production method comparable in design to Netherite Scrap production, but balanced around its actual rarity and role in progression.

Check existing mod-specific renewable methods first.

Do not add renewable recipes for materials that are already easily renewable unless the additional production route has a meaningful purpose.

### 8.6 Balance and probability

Use Ultimate Factory's existing recipes as a reference for balancing.

Evaluate:

- Input material availability.
- Output quantity.
- Processing time.
- Probability of successful rare outputs.
- Whether the input material is renewable.
- Amount of automation required.
- Material importance in progression.
- How easily a factory could scale production.
- Whether the recipe competes with existing acquisition methods.

Rare materials should have genuinely rare output probabilities.

Common secondary materials can have higher output rates.

Do not make expensive materials effectively free simply because a Create machine can automate the recipe.

Avoid infinite loops where outputs can be fed back into the same recipe to generate unlimited resources without additional investment.

For every new recipe, document:

- Input item and quantity.
- Processing method.
- Processing duration, if applicable.
- Output item and quantity.
- Output probability.
- Expected average output per processing operation.
- Renewable input source.
- Intended progression stage.
- Automation requirements.
- Relevant downstream recipes.

Where multiple outputs have independent probabilities, verify that the recipe implementation actually supports the intended probability behavior.

### 8.7 Preserve modpack progression

Renewability should supplement normal gameplay rather than replace it.

- Mining should remain useful.
- Exploration should remain rewarding.
- Bosses and mobs should retain their unique drops and purposes.
- Rare materials should still feel valuable.
- Automated production should become an attractive long-term alternative.
- Advanced resources should require meaningful infrastructure or input investment.

Players should eventually be able to construct factories that supply important materials indefinitely, but achieving that capability should require appropriate progression.

Do not allow renewable processing to bypass major progression gates.

For example:

- A rare material may become renewable only after the relevant manufacturing technology is unlocked.
- Some resources may require materials from a specific dimension.
- Certain production routes may require advanced machines or infrastructure.
- Boss-specific rewards should retain their unique gameplay significance even if some associated materials gain alternative sources.

The Progression Architect must approve the stage placement of new renewable recipes.

The Quest Designer must represent important renewable production unlocks as meaningful factory milestones.

### 8.8 Recipe compatibility and implementation

Before creating or changing recipes:

1. Inspect all existing recipes for the target materials.
2. Identify existing renewable sources.
3. Check for duplicate or conflicting recipes.
4. Examine item tags and modded material variants.
5. Check compatibility with existing Create addons.
6. Verify outputs integrate correctly with downstream recipes.
7. Verify the processing type is supported by the installed versions.
8. Confirm the recipe cannot create unintended resource loops.

Prefer datapack or KubeJS recipe additions where appropriate.

Avoid modifying original Ultimate Factory mod files directly.

Ensure recipes appear correctly in JEI and work with normal Create automation.

### 8.9 Required renewable-resource deliverables

Produce:

1. Create: Ultimate Factory integrated into the modpack.
2. An inventory of its existing renewable-resource recipes.
3. A complete renewable-resource audit of the modpack.
4. A list of resources already renewable through existing mechanics.
5. A list of missing renewable resources worth addressing.
6. A completed decision matrix for every investigated candidate.
7. A documented list of rejected and deferred candidates with reasons.
8. New recipes for appropriate vanilla and modded materials.
9. Balanced input requirements and output probabilities.
10. Compatibility checks against the existing recipe database.
11. A complete recipe-by-recipe export documenting all additions and modifications.
12. Testing results confirming that the recipes function correctly.

The recipe export must distinguish original Ultimate Factory recipes, unchanged recipes, adjusted recipes, and newly added Convergence recipes.

### 8.10 Overall renewable-resource design philosophy

**Make Create: Ultimate Factory's approach universal across the modpack.**

Players should be able to take materials they can already farm, generate, or obtain reliably and process them through Create machinery to produce increasingly rare resources.

Keep recipes simple, intuitive, automatable, and balanced.

Favor clever material conversions and low-probability rare outputs over unnecessarily complicated new mechanics.

The end result should feel like an expanded version of Create: Ultimate Factory that understands and integrates the entire Convergence modpack, rather than a separate resource-generation system bolted onto it.

---

## 9. Combat, Enemy & Boss Progression

Combat must scale alongside technological advancement.

The world should become progressively more challenging as players reach major milestones.

Use Terraria's Hardmode progression as inspiration.

### Enemy tiers

Introduce progression-based enemy tiers with:

- Stronger existing creatures.
- Elite variants.
- New creature types.
- Increased appearance frequency of selected dangerous creatures.
- Unique abilities and combat behaviors.
- Progression-appropriate drops.
- Biome-specific and dimensional variants.

Use existing mod assets whenever suitable, but develop new high-quality creatures when necessary.

Mutant Monsters is a useful reference for elite creature design:

https://www.curseforge.com/minecraft/mc-mods/mutant-monsters

Elite creatures should be meaningful encounters, not simply normal mobs with oversized health bars.

### Progression checkpoints

Major milestones should unlock new enemy populations and encounter types.

Possible triggers:

- Reaching a major technological stage.
- Defeating a significant boss.
- Completing a dimensional objective.
- Acquiring an important progression item.

World difficulty should evolve deliberately rather than through unrestricted global multipliers.

### Bosses

Audit all existing bosses and place them within progression.

Adjust:

- Health.
- Damage.
- Abilities.
- Phases.
- Attack patterns.
- Encounter mechanics.
- Rewards.

Allow bosses and enemies to have substantially greater health and damage in later stages so advanced equipment and combat progression remain meaningful.

Avoid relying exclusively on inflated statistics. Introduce interesting mechanics and encounters.

Major bosses should unlock meaningful progression opportunities where appropriate.

---

## 10. Weapon, Tool & Armor Progression

Establish a much more substantial equipment progression.

Advanced weapons and tools should be meaningfully stronger than early-game alternatives.

Integrate equipment crafting with:

- Alloys.
- Advanced machine components.
- Dimensional materials.
- Boss drops.
- Rare creature materials.
- Specialized manufacturing processes.

Ensure weapon damage, armor protection, durability, and enemy health scale together.

Advanced equipment should provide unique functionality in addition to higher numerical values.

Maintain meaningful equipment progression throughout the entire playthrough.

---

## 11. Dimensional Progression

Create a clear dimensional progression integrated directly into the main progression architecture.

The Overworld, Nether, End, and all additional dimensions must have defined roles.

For each dimension, establish:

- Intended progression stage.
- Appropriate equipment requirements.
- Important materials.
- Unique creatures.
- Elite encounters.
- Bosses.
- Manufacturing opportunities.
- Exploration objectives.
- Progression rewards.
- Dependencies on earlier and later stages.

Dimensions should contribute to the larger manufacturing and combat ecosystem.

Use dimensional materials in meaningful recipes and ensure exploration is worthwhile.

Consider progression-based changes to existing dimensions, including new enemy populations and additional challenges unlocked through major milestones.

Dimensional progression must be reflected directly in the questbook and master dependency graph.

---

# PART III — QUESTBOOK & PLAYER EXPERIENCE

## 12. Complete Questbook Redesign

Redesign the questbook to accurately represent the new unified progression.

Organize it around:

- Technological stages.
- Manufacturing branches.
- Important materials.
- Machine unlocks.
- Production milestones.
- Renewable-resource factory milestones.
- Combat objectives.
- Boss progression.
- Dimensional exploration.
- Advanced technologies.
- Endgame achievements.

Explain the purpose of important items and processes.

Do not simply ask players to craft items without explaining their relevance.

Use quest dependencies to communicate the actual progression graph.

Include important renewable-resource unlocks when they represent a meaningful advancement in factory capability.

Rewards should complement progression without bypassing intended manufacturing or exploration.

Maintain clear navigation and consistent visual presentation.

---

# PART IV — ASHEN VISUAL INTEGRATION

## 13. Complete Ashen 16x Compatibility

Use the existing Ashen 16x resource pack as the visual source of truth.

Audit every relevant custom and modded asset.

### Block textures

- Match all stone backgrounds to corresponding Ashen stone textures.
- Maintain consistent pixel density.
- Match color palettes, shading, contrast, and texture detail.
- Ensure machine blocks and decorative blocks blend naturally with the environment.
- Preserve material distinctions.

### Subsurface scattering

Inspect Ashen's existing SSS implementation and apply equivalent material treatment to every new or modified block that would logically use it.

- Inspect existing material maps.
- Identify applicable material types.
- Match existing SSS conventions.
- Avoid indiscriminate scattering.
- Verify behavior with the intended shader configuration.

### Complete asset audit

Review:

- Blocks.
- Items.
- Machines.
- Ores.
- Alloys.
- Components.
- Models.
- GUIs.
- Icons.
- Particles.
- Custom visual effects.

Preserve existing assets that already fit Ashen.

Place changes in a dedicated compatibility resource pack rather than modifying the original Ashen pack.

---

# PART V — TECHNICAL IMPLEMENTATION & QUALITY CONTROL

## 14. Technical Implementation

Audit the existing implementation before making changes.

Inspect:

- Datapacks.
- KubeJS scripts.
- CraftTweaker scripts.
- Quest files.
- Resource packs.
- Configuration files.
- Custom mods.
- Existing compatibility implementations.

Use appropriate existing systems wherever possible.

Avoid introducing unnecessary dependencies.

Keep all custom scripts modular, documented, and organized.

Ensure:

- Recipes are correct.
- JEI/REI displays the intended recipes.
- Quest dependencies match actual progression.
- No unintended bypasses exist.
- Materials and tags remain compatible.
- Machine recipes work correctly.
- Multiplayer synchronization remains reliable.
- Resource packs and shaders load correctly.
- Renewable processing recipes behave as intended.
- Rare-output probabilities are correctly implemented.
- Automation does not introduce resource duplication or infinite loops.

## 15. Testing & Continuous Integration

Testing must happen throughout development, not just at the end.

Require each agent to validate its own work before submitting it for integration.

The QA agent should continuously review integrated changes.

### Progression testing

Perform actual survival progression testing.

Verify:

- Early-game progression is achievable.
- All manufacturing branches are functional.
- Cross-mod dependencies work.
- Advanced recipes are obtainable.
- No critical progression paths are inaccessible.
- No unintended recipe bypasses exist.
- Earlier technologies remain relevant.
- Bosses are appropriately balanced.
- Enemy tiers unlock correctly.
- Dimensional progression works.
- Questbook dependencies are accurate.
- Endgame progression is achievable.
- Renewable production unlocks at the intended stages.
- Renewable production does not trivialize mining, exploration, or boss progression.

### Renewable-resource testing

For every new or modified renewable-resource recipe:

- Verify the input is obtainable as intended.
- Verify the processing method.
- Verify output quantities.
- Verify probability distributions.
- Verify repeated automation.
- Verify output routing.
- Verify that no unintended resource loops exist.
- Verify JEI visibility.
- Verify compatibility with downstream recipes.

Where practical, run repeated controlled processing tests to compare observed output rates with intended probabilities.

### Combat testing

Test encounters using equipment appropriate to each progression stage.

Check:

- Enemy health and damage.
- Boss health and damage.
- Weapon effectiveness.
- Armor protection.
- Elite enemy behavior.
- Spawn conditions.
- Boss rewards.
- Difficulty transitions.

### Visual testing

Check every modified asset in-game.

Verify:

- Ashen texture consistency.
- Stone background matching.
- SSS material behavior.
- Models and item appearances.
- GUI consistency.
- Shader compatibility.
- Missing textures and assets.

### Technical testing

Check:

- Crashes.
- Recipe loading errors.
- Quest errors.
- Performance regressions.
- Multiplayer issues.
- Configuration problems.
- Resource-pack loading.
- Unintended interactions between modified systems.

Do not mark a feature complete simply because its code compiles.

---

# PART VI — FINAL DELIVERABLES

## 16. Required Project Outputs

The lead agent must ensure the completed project includes:

1. **Complete progression redesign:** Documented progression stages and gameplay objectives.
2. **Master dependency graph:** Comprehensive interconnected recipe and material tree.
3. **Updated recipes:** Complete manufacturing and cross-mod integration changes.
4. **Renewable-resource expansion:** Ultimate Factory integration and balanced renewable processing across vanilla and modded resources.
5. **Renewable-resource audit:** Existing routes, missing opportunities, additions, and rejected candidates with reasons.
6. **Renewable-resource decision matrix:** Complete evaluation and documented decision for every candidate.
7. **Complete recipe export:** Recipe-by-recipe documentation of existing Ultimate Factory recipes, Convergence additions, and modifications.
8. **Questbook redesign:** Updated chapters, quests, dependencies, descriptions, and rewards.
9. **Combat progression:** Enemy tiers, elite creatures, boss rebalancing, and progression unlocks.
10. **Dimensional progression:** Defined dimensional order, objectives, encounters, and resource dependencies.
11. **Equipment progression:** Weapons, tools, armor, damage, and durability balancing.
12. **Ashen compatibility pack:** All modified textures, models, and material maps.
13. **Custom mod or scripts where necessary:** Modular implementations for features not supported by existing mods.
14. **Technical documentation:** Modified files, implementations, APIs, and configuration changes.
15. **Testing report:** Actual progression, renewable production, combat, visual, compatibility, and performance testing.
16. **Agent completion report:** Each agent's responsibilities, completed work, unresolved issues, and integration status.

Keep the entire project in the new Git branch and Prism instance.

---

# FINAL DESIGN STANDARD

The finished result should feel like a single, purposefully designed Create expansion with a complete gameplay progression of its own.

The manufacturing, renewable-resource, exploration, combat, dimensional, and equipment systems must all reinforce one another.

Players should gradually develop increasingly sophisticated factories, manufacture increasingly powerful equipment, explore increasingly dangerous environments, encounter stronger creatures and bosses, and discover new resources that contribute to even more advanced technologies.

Renewable resource generation should become an important long-term reward for technological advancement. Players should be able to build factories that turn reliable farmable inputs into valuable resources, but these capabilities must be earned through progression and balanced around the value of their outputs.

I want the same consistency in visual presentation. Every custom machine, material, block, creature, and item should feel like it belongs in the Ashen aesthetic.

The Terraria-inspired progression philosophy should be particularly evident:

- Earlier items and technologies remain relevant.
- Multiple progression branches eventually converge.
- Major bosses and milestones change what is available in the world.
- New enemy populations and challenges appear as progression advances.
- Dimensions introduce meaningful new resources and gameplay.
- Renewable factories turn previously acquired resources into increasingly valuable outputs.
- Endgame achievements require mastery of the entire progression.

**Do not settle for a superficial recipe shuffle, arbitrary crafting restrictions, inflated enemy statistics, or a questbook that merely documents disconnected mods.**

**Do not make renewable resources trivial or turn every rare material into an unlimited commodity without meaningful investment.**

The goal is a cohesive, deeply integrated, polished, and genuinely enjoyable progression experience.

## EXECUTION INSTRUCTION

Start by establishing the isolated environment, reading the design reference, auditing the repository, and creating the visible agent sub-chats.

Have the lead agent establish the shared architecture before dependent implementation begins.

Delegate independent research and implementation tasks in parallel, continuously integrate and review their work, and resolve conflicts through the lead coordinator.

The Recipe Engineer must begin with a complete audit of Create: Ultimate Factory and all existing renewable-resource recipes before proposing additions.

The Progression Architect must review every proposed renewable route for progression impact.

The Quest Designer must incorporate meaningful factory and renewable-production milestones.

The QA Engineer must validate recipe behavior, probability, automation, and compatibility.

The complete renewable-resource decision matrix must be finished and reviewed before the renewable recipe expansion is considered finalized.

Work incrementally, test continuously, and do not consider the project finished until the entire progression has been validated as one connected gameplay experience.

**Quality and cohesion take priority over speed.**

**IMPORTANT: All nine agents must remain individually visible through their own sub-chats whenever the environment supports that capability. Do not claim that delegation or sub-chat creation occurred unless it actually did.**
