# Equipment Designer

**Status:** Awaiting integration. Branch `claude/rework-equipment-e2d726`. All 55 rows of `changes.tsv` are built; ranks 3, 4, 6, 13 and 14 by others.

**Looked at:** class files, data and configs of every mod with weapons, armor, guns, spells or trinkets; `alloygear`, `supergear`, `brassterminal`; the live recipes through `tools/packdata.py` and `ages.py`; Cataclysm's damage limit in code; Create Enchantment Industry.

**Files:** [EQUIPMENT.md](../EQUIPMENT.md), the tables in [equipment/](../equipment/), [tools/equipment_balance.py](../tools/equipment_balance.py), [decisions/equipment.md](../decisions/equipment.md), this report.

**Built:** `gen/modules/89b_protection.py`, `gen/modules/89c_gun_balance.py`, `alloygear/res/alloygear_balance.json` with `ItemBalance.java`, three configs (`create_enchantment_industry-server`, `irons_artifice-server`, `cataclysm-common`).

## Needs from others
| Who | What |
|---|---|
| Lead | run the game test: `python convergence-src/nexustest/run.py gear Gear --all --without voxy --without hdr_mod --heap 7` |
| Combat Designer | new goals for hits to die, elite hits of 13 to 21, boss limits of `changes.tsv` rank 4 (sections 3 and 5). All players share one limit, so a mixin for groups is worth it |
| Quest Designer | the function of each set (section 7) belongs in the quest texts |
| QA Engineer | first start: the server log must say `balance: 51 items changed`; tooltips of a Butcher Knife (8) and a wizard chestplate (6); Nailgun hits for 3 and 5; Protection file loads; Harbinger time with a levitite sword is about 43 s of steady hits |

## Tests
- Every id in `changes.tsv` exists in the live item list or recipes.
- The balance tool uses the vanilla armor formula and Cataclysm's bucket as read from the class files.
- Ages recomputed on a new build: 37 items had an old age and are corrected. An earlier line here said none had changed; that run read an outdated recipe cache.
- Build phase: generator ran, `alloygear` compiled, `validate.py` finds every id, `equipment_check.py` finds all 55 rows in the build and catches two errors put in on purpose.
- `nexustest/Gear.java` is compiled, not run.
- **Not tested:** anything in the game.

## Open points
See EQUIPMENT.md section 11.
