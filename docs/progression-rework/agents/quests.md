# Report: Quest Designer
**Status:** Awaiting integration. Build steps 1 to 12 are done. Open: the book in game, with a copy of an old save. Branch `claude/rework-quests-989f71`. No recipe and no generated file was changed.

## Looked at
- All `qc_*.py`, the quest engine, layout, rewards, hints, flowchart and order checker; the committed book.
- `DESIGN.md` version 2, `PROGRESSION.md`, `COMBAT.md`, `RENEWABLES-MATRIX.md`, the other reports.
- 18,242 recipes as the order checker loads them, loot tables, mod files where a text needed proof.

## Result: `QUESTBOOK.md`
- Audit of 49 chapters and 1,091 quests: order, thin texts, dead ends, rewards, wrong facts now and after changes 1 to 51.
- New structure on the seven ages, a page for the world tiers, 18 new quests, 16 moved, 5 removed, all with ids.
- Rules for text and rewards, three finished examples, Age III complete with 25 quests.
- Build plan in 13 steps with what each waits for.

## Needs from others
- **Lead:** pass on the six decisions in `QUESTBOOK.md` section 10. The user asked me to make them. The first belongs with changes 8 to 10.
- **Recipe Engineer:** decisions 1 to 3: purple chalk, the apparatus, seven more loot tables.
- **Progression Architect:** check decision 2 (four mithril nuggets) with `what_if.py`.
- **Combat Designer:** only the Hierophant is a deed for tier 4, but the quest ends with any maze boss. Should every maze boss count? Then decision 5: advancements `worldtiers:tier_1` to `tier_6`, also for players who join later.
- **Equipment Designer:** gear and boss numbers for the texts, at the end.

## Built (steps 1 to 4)
1. Four wrong texts, three missing lines.
2. Five duplicates became links.
3. Sixteen quests moved to the page of their age, with id, reward and experience.
4. New lines, three new quests, opening and closing quests, links on eight pages, new layout for five pages.

## Built (steps 5, 6, 8, 9)
- **5 and 6:** texts and lines for changes 1 to 23, purple chalk, the apparatus and the Eldritch Eyes. `e.component` came early, because the accumulator needs it now.
- **8:** chapter `tiers` in the new `qc_tiers.py`, which also writes the deed line into eleven boss quests. `z.dungeon`. Links to the tiers on eight pages. All nine elites are named at their tier, and no quest asks for one (QUESTS-057).
- **9:** factories for wolfram, silver, netherite scrap, mithril and amber.

## Built (steps 7, 10, 11, 12)
- **First fix:** `ie.armor` takes `alloyed:steel_chestplate`, and the outdated texts of `agents/recipes.md` are right.
- **7:** texts and lines for changes 24 to 55, `e.bottle`, `k.gimbal`, the upper netherites.
- **10:** the big picture, the wishes, the chapter index and the gates follow the seven ages. "Tier" now means only the world.
- **11:** new layout for `electric` and `sky`. The other changed pages were looked at as a drawing and stay.
- **12:** health of the eight bosses and how to wake them, good gear for each age on the tier page.

After merging, the lead runs `gen/run.py`, then `tools/quest_flow.py`, then `gen_quests.py`, and commits the generated files.

## Files changed
`qc_main.py`, `qc_magic.py`, `qc_world.py`, `qc_tech.py`, `qc_dims.py`, `qc_new.py`, `qc_guides.py`, `qc_web.py`, `quest_rewards.py`, `quest_hints.py`, `quest_layout.json`, `qc_tiers.py` (new), `qc_immersive.py`, `qc_occult.py`, `quest_art.py`, `gen_quests.py`, `tools/quest_flow.py`, `QUESTBOOK.md`, `decisions/quests.md`, this report.

## Tests
- Generator on a scratch copy, today's book: 1,091 quests, sanity errors none. All ids are in the committed book.
- Generator on a scratch copy, the plan: 1,104 quests, sanity errors none, no overlaps, no circle. 1,086 ids, tasks and reward items unchanged.
- Order checker on today's book: three missing lines, no quest without a source, no reward that cannot be had.
- **Build after step 4:** 1,089 quests in 49 chapters, sanity errors none, no overlaps, no circle. Gone: only the five planned ids. No id and no reward item differs. One task differs, `th.hierophant`. Experience rises at `b.burner`, `e.tesla`, `ar.apparatus`. Same result with the link file of today and with a new one.
- **Order checker after step 4:** no missing line, nothing too early, no reward that cannot be had.
- Lines that cross / run through a quest: andesite 1 / 1, electric 2 / 0, immersive 2 / 1 (as before).
- **Build after step 12:** 1,105 quests in 50 chapters, sanity errors none, no overlaps, no circle. Gone: only the five planned ids. No other id differs. Two tasks differ: `th.hierophant`, `ie.armor`. Four old quests give another item in an old slot, none got a new slot (QUESTS-042). Built with the merged recipes, in a scratch copy.
- **Order checker after step 12:** no missing line, nothing too early.
- **Build after step 9:** 1,103 quests in 50 chapters, sanity errors none, no overlaps. Gone: only the five planned ids. No other id and no reward item differs; the changed task and the experience are those of step 4. Same result with the link file of today and with a new one.
- **Order checker after step 9:** no missing line, nothing too early.
- Lines that cross / run through a quest: andesite 1 / 1, brass 1 / 0, electric 2 / 1, arcane 2 / 0, immersive 2 / 1.
- **Not tested:** anything in game, and progress in a real save.

## Open points
- **Combat Designer:** The Dungeon has no spawn entry and is not tied to dripstone caves. It stands in two rare underground rooms, 1 in 1150 and 1 in 1500 chunks, in the whole Overworld (QUESTS-031). COMBAT.md section 2 says dripstone caves. The Clogger is 1 in 700 chunks. Is that often enough for the first deed?
- `wt.4` follows the Combat Designer's final list: all five maze bosses, the Chimera and the Dead King. Their data for it is not merged here yet.
- **Combat Designer:** when a `health_multiplier` changes, the text of that boss quest must change too (QUESTS-049).
- **Lead or QA Engineer:** the book in game with a copy of an old save.
