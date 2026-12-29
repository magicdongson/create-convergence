# Decisions: Combinations

Format and rules: `RULES.md`, "Decision log". "Active" means the choice holds, not that it was seen in the game.

| No. | Decision | By | Status |
|---|---|---|---|
| COMBINE-001 | The crafter is the forge | this agent | Active |
| COMBINE-002 | Every unique weapon has a use, four may share a place | this agent | Active |
| COMBINE-003 | Age of a combination | this agent | Active |
| COMBINE-004 | What the parts carried goes over | this agent | Active |
| COMBINE-005 | No wear from step 2 | this agent | Active |
| COMBINE-006 | Effects take a share of the swing | this agent | Active |
| COMBINE-007 | Who can be hurt | this agent | Active |
| COMBINE-008 | A combination is its parts | this agent | Active |
| COMBINE-009 | Teleports ask first | this agent | Active |
| COMBINE-010 | Our own shapes, drawn by script | this agent | Active |
| COMBINE-011 | One mesh for each effect | this agent | Active |
| COMBINE-012 | A chapter of its own, as a proposal | this agent | Active |
| COMBINE-013 | What you aim at can be hurt | lead | Active |
| COMBINE-014 | One swing, one effect | lead | Active |

### COMBINE-001: The crafter is the forge
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: All 32 recipes are Create mechanical crafting: 3x3 for step 1, five wide for steps 2 and 3.
- Why: It is the pack's late station, it takes any item, EMI shows it, and its place in the ages is known.
- Instead of: An own anvil block; Thaumaturge's or Ars' altars, which would shut out players of other mods.
- Where: gen/modules/99zz_combine.py
- To change it: `pattern(o)` in that module

### COMBINE-002: Every unique weapon has a use, four may share a place
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: 22 weapons take 97 weapons. Where parts are alike, a place accepts any of them. Six are left out, each with its reason in COMBINATIONS.md.
- Why: 97 separate recipes would be a list, not a tree. A choice of parts lets every find count.
- Instead of: One recipe for each weapon.
- Where: combine/res/combine_fusions.json, tools/combine_table.py
- To change it: `slots` in the JSON file, the list of left out ones in `combine_table.py`; the script stops when a weapon is missing

### COMBINE-003: Age of a combination
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: A combination belongs to the latest age of its parts, or later. Step 2 is age 6, step 3 age 7. Its metals come from the same age.
- Why: So a combination never comes before what it is made of, and never opens a gate.
- Instead of: A free choice of metal.
- Where: `age` in the JSON file
- To change it: `age` and `metal` there

### COMBINE-004: What the parts carried goes over
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: Enchantments (the higher level wins), a name, Iron's upgrades and spells and other mods' additions go into the new item. Wear does not.
- Why: The task asks for it, and nobody would melt an enchanted weapon otherwise.
- Instead of: A plain new item.
- Where: CarryOver.java, CrafterMixin.java
- To change it: CarryOver.java

### COMBINE-005: No wear from step 2
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: Step 1 wears out like a netherite weapon. Steps 2 and 3 cannot break.
- Why: A weapon that eats six others must not be lost to a forgotten repair.
- Instead of: Very high durability.
- Where: `durability` in the JSON file (0 = none)
- To change it: that number

### COMBINE-006: Effects take a share of the swing
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: Every effect and ability is a share of the full swing against that foe, so enchantments and strength count.
- Why: One number for each weapon to balance, and no effect that falls behind.
- Instead of: Fixed damage.
- Where: Harm.swing, `power` in the JSON file
- To change it: `power`, or `effectDamage` in combine-server.toml

### COMBINE-007: Who can be hurt
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: Effects hit monsters, whoever hunts the player, and what the player struck last. Never allies, the own team (scoreboard or FTB Teams), own pets, villagers or cattle nearby. Players only where PvP allows. No effect breaks blocks.
- Why: Areas that hurt villagers make a weapon useless at home. Without block damage, claims cannot be broken.
- Instead of: Hurting all that lives.
- Where: Harm.java
- To change it: `hurtPlayers` in combine-server.toml

### COMBINE-008: A combination is its parts
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: A combined accessory reports its parts to Curios, Ars and Occultism, and cannot be worn with any of them, in either order.
- Why: Effects of other mods keep working without a copy of their code, and nothing counts twice.
- Instead of: Copies of each effect.
- Where: Worn.java, FusedCurio.java, the three curio mixins
- To change it: `own` in the JSON file

### COMBINE-009: Teleports ask first
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: Riftstep and the dash stop at walls, need room to stand, and post NeoForge's teleport event.
- Why: Claims and other mods can say no.
- Instead of: A free teleport.
- Where: Abilities.java
- To change it: `teleport` in combine-server.toml

### COMBINE-010: Our own shapes, drawn by script
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: Every model and texture is drawn by tools/combine_art.py and combine_curios.py in Ashen's shades. No picture of another mod is used in a file. Ghost blades show only our own pictures, since the Tesseract draws two glaring white bars when it flies.
- Why: Licences, and one style.
- Instead of: Retouched pictures of the parts.
- Where: those two scripts
- To change it: those two scripts

### COMBINE-011: One mesh for each effect
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: Waves, rings, bolts and trails are small meshes with vanilla render types; few particles. Under a shader pack they are drawn thinner, as packs make this light dense.
- Why: Cheap, and shaders treat them like other glowing things.
- Instead of: Many particles; own shaders.
- Where: client/Mesh.java, FxClient.java
- To change it: those files

### COMBINE-012: A chapter of its own, as a proposal
- Date, status: 2026-12-28, Active
- Decided by: this agent (Combinations)
- Choice: qc_combine.py adds the chapter Combinations to the main group. gen_quests.py is not touched.
- Why: The quest files belong to another agent tonight.
- Instead of: Quests inside Spoils.
- Where: qc_combine.py
- To change it: add `qc_combine` to the import in gen_quests.py

### COMBINE-013: What you aim at can be hurt
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: What stands under the crosshair, or what a plain shot runs into, may be hurt for 3 seconds, animals and villagers too. Bystanders, own pets and team mates stay safe. This adds to COMBINE-007.
- Why: The Horizon could never hurt an animal, however well aimed.
- Instead of: Letting effects hurt everything, which kills cattle beside a fight.
- Where: Harm.aimed, Aim.take, Strike.straight
- To change it: The 60 ticks in `Harm.aimed`.

### COMBINE-014: One swing, one effect
- Date, status: 2026-12-28, Active
- Decided by: lead
- Choice: An effect on hit goes to the first foe hurt in a swing.
- Why: Better Combat hits several foes with one swing, and each would have started the effect.
- Instead of: Once for each target.
- Where: Hits.attack, Hits.dealt
- To change it: `Hits.dealt`.
