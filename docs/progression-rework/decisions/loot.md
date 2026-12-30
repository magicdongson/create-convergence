# Decisions: Loot agent

Format and rules: `RULES.md`, "Decision log". What the mod does and the table of bosses: `../additions/loot.md`.

| No. | Decision | By | Status |
|---|---|---|---|
| LOOT-001 | The loot lies in the world's save, the bag is only a claim | this agent | Active |
| LOOT-002 | Every player who took health from the boss gets one bag | this agent | Active |
| LOOT-003 | The others get a kill of their own, not a copy | this agent | Active |
| LOOT-004 | Lava or a machine may finish a boss | this agent | Active |
| LOOT-005 | A boss that no player hurt drops as before | this agent | Active |
| LOOT-006 | Bosses are found by the tag `c:bosses` | this agent | Active |
| LOOT-007 | Five so-called mini-bosses get no bag | this agent | Active |
| LOOT-008 | The nine world tier elites get bags | this agent | Active |
| LOOT-009 | Bags on the ground go home after five minutes | this agent | Active |
| LOOT-010 | Mazes, the Crimson Portal and experience stay as they are | this agent | Active |
| LOOT-011 | Throwback's treasure bags are replaced by two fields in a boss's file | lead, this agent (how) | Active |

### LOOT-001: The loot lies in the world's save, the bag is only a claim
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Everything unopened is in `data/bossbags.dat`. The item carries a number, the owner and its look.
- Why: Whatever copies or loses items (creative, dupes, graves, a chest that is deleted) can then neither double nor lose loot.
- Instead of: Loot as the item's contents, which every copy would carry along.
- Where: `bossbags`, Ledger and BagItem
- To change it: A new way of saving; not a small change.

### LOOT-002: Every player who took health from the boss gets one bag
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Also through pets, summons, spells and projectiles. No smallest share, no reward for standing near or healing.
- Why: It is the brief's rule, and a threshold would punish the weakest in the group.
- Instead of: A share of the damage as the limit, which support classes would miss.
- Where: Fights, `hurt`
- To change it: There.

### LOOT-003: The others get a kill of their own, not a copy
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: The killer's bag holds what the game made; the others roll everything again, with their own luck and weapon, and all other mods change that roll, too.
- Why: A boss with rare loot stays rare for everybody. Quests need four kills of most bosses; four friends now need four fights together instead of sixteen.
- Instead of: Copies of the killer's loot; dividing one loot.
- Where: Fights, `roll`
- To change it: `roll` in the boss's file.

### LOOT-004: Lava or a machine may finish a boss
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Then the player who did the most damage counts as the killer, also for world tiers.
- Why: Else a lost last blow costs the loot tied to a player's kill, and the tier.
- Instead of: Loot without a killer.
- Where: Fights
- To change it: `keep_credit` in the config.

### LOOT-005: A boss that no player hurt drops as before
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Loot into the world, no bags.
- Why: Farms run by machines are part of a Create pack.
- Instead of: No loot at all.
- Where: Fights
- To change it: There.

### LOOT-006: Bosses are found by the tag `c:bosses`
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: A file for each boss adds only the look or an exception.
- Why: A new boss mod needs no code and mostly no data.
- Instead of: A list in code.
- Where: Kinds, `bossbags/data.py`
- To change it: One line in `data.py`.

### LOOT-007: Five so-called mini-bosses get no bag
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Lechery, Immortal, Cindaria, Ignited Berserker, Citadel Keeper.
- Why: 30 to 65 health, or guards that come in groups: a bag each would be a nuisance.
- Instead of: A bag for each entry of `mobs.tsv`.
- Where: `data.py`
- To change it: Add a line there.

### LOOT-008: The nine world tier elites get bags
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Found by the mark `worldtiers:elite`, not by their kind of mob.
- Why: They are fought in groups and drop materials for the next tier.
- Instead of: Only real boss mobs.
- Where: `data.py`, field `mark`
- To change it: Take them out of `ELITES`.

### LOOT-009: Bags on the ground go home after five minutes
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Also out of the void, out of other people's pockets, and at death instead of into the grave.
- Why: Nothing should need a search or a command. `/bossbags recall` is there for the rest.
- Instead of: Bags that lie for ever, or straight into the inventory, which takes the moment away.
- Where: Delivery
- To change it: `ground_seconds`.

### LOOT-010: Mazes, the Crimson Portal and experience stay as they are
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: The Reliquary is personal already, the crates are blocks of the fight.
- Why: Two systems for one reward would give it twice.
- Instead of: Bags there as well.
- Where: -
- To change it: -.

### LOOT-011: Throwback's treasure bags are replaced by two fields in a boss's file
- Date, status: 2026-12-29, Active
- Decided by: lead (same contents, only for fighters), this agent (how)
- Choice: `loot` names tables that come on top, `replaces` names items the boss may no longer hand out. Also for the Wither, to which Throwback gives the golem's bag.
- Why: No code for one mod, and the next mod with bags of its own needs only a file.
- Instead of: A change to Throwback's code, which breaks with its next version.
- Where: `data.py` INSTEAD; Fights, `replaced` and `extra`; HandOutMixin for bags put straight into inventories
- To change it: Take the line out of `INSTEAD`. For the Wither that brings back Throwback's bag for everybody around.
