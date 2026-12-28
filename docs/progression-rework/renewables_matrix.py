"""Writes RENEWABLES-MATRIX.md from renewables.json (one entry per resource). Run: python docs/progression-rework/renewables_matrix.py
Sources, recipes and demand in the JSON were read from the installed jars and our generated data; the judgements are written by hand.
With --build <output of gen/run.py> it first compares the named loot tables with that build and writes nothing if one is wrong.
Add --fix to correct the lists in renewables.json. PRISM_DATA and PACK_MODS as in tools/packdata.py."""
import argparse, collections, json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ROWS = json.load(open(os.path.join(HERE, "renewables.json"), encoding="utf-8"))
CRIT = ["Progression demand", "Acquisition difficulty", "Renewable input suitability", "Create integration suitability", "Factory value", "Balance safety"]


def check_sources(build, fix):
    """Every loot table a row names must still give the item, and every table that gives it must be named."""
    sys.path.insert(0, os.path.join(HERE, "tools"))
    from packdata import load
    p, wrong = load(build), 0
    elites = os.path.join(build, "data/worldtiers/worldtiers/elites")
    off = {"worldtiers:elites/" + f[:-5] for f in (os.listdir(elites) if os.path.isdir(elites) else ()) if json.load(open(os.path.join(elites, f), encoding="utf-8")).get("trial")}

    def gives(table, item):
        if ":modifier " in table:  # a loot modifier is written "mod:modifier name"
            return table.replace("modifier ", "") in p.loot_mods
        return table not in off and f'"{item}"' in p.loot.get(table, "")
    for r in ROWS:
        gone = [t for t in r["loot"] if not gives(t, r["id"])]
        new = sorted(t for t in p.loot if t not in r["loot"] and gives(t, r["id"]))
        for t in gone: print(f"{r['id']}: {t} no longer gives it")
        for t in new: print(f"{r['id']}: {t} gives it and is not named")
        wrong += len(gone) + len(new)
        r["loot"] = sorted([t for t in r["loot"] if t not in gone] + new)
    if wrong and fix:
        with open(os.path.join(HERE, "renewables.json"), "w", encoding="utf-8", newline="\n") as f:
            json.dump(ROWS, f, ensure_ascii=False, indent=1)
    print(f"{wrong} loot sources {'corrected' if fix else 'wrong'}")
    if wrong and not fix: sys.exit(1)


a = argparse.ArgumentParser()
a.add_argument("--build"); a.add_argument("--fix", action="store_true")
a = a.parse_args()
if a.build: check_sources(a.build, a.fix)
AGE = {"Renewable": "renewable", "Limited": "renewable only through limited conditions, or in small amounts", "Finite": "finite"}


def wheels(time, rpm, stack):
    """Items an hour through one pair of crushing wheels, from CrushingWheelControllerBlockEntity (Create 6.0.10)."""
    v = 4 * rpm / 50
    rate = 20 if stack == 1 else min(20, max(.25, v / math.log2(stack)))
    ticks = max(0, time - 20) / rate + min(time, 20) / v
    return stack * 72000 / max(1, ticks)


def fan(stack): return stack * 72000 / (((stack - 1) // 16 + 1) * 150 + 1)


def num(x): return f"{x:,.0f}" if x >= 10 else f"{x:.1f}"
def some(l, n, word): return ", ".join(f"`{x}`" for x in l[:n]) + (f" and {len(l) - n} more {word}" if len(l) > n else "") if l else ""
def cell(s): return str(s).replace("|", "/").replace("\n", " ")
def pick(*d): return [r for r in ROWS if r["decision"] in d]


def block(r):
    p, d = r.get("proposal"), r["demand"]
    now = "; ".join(x for x in (r["alternatives"], "recipes: " + some(r["other_recipes"], 5, "recipes") if r["other_recipes"] else "",
                                "loot: " + some(r["loot"], 6, "tables") if r["loot"] else "") if x)
    no = "None: " + ("the recipe that exists stays as it is" if r["create_recipes"] and "switch_off" not in r else "no route proposed")
    keep = {"Reject": "Not applicable: existing sources stay", "Defer": "See reasoning"}.get(r["decision"], "")
    rows = [("Current sources", now), ("Current renewability", AGE[r["renewability"]]), ("Existing Create recipes", some(r["create_recipes"], 8, "recipes") or "none"),
            ("Existing modded alternatives", r["alternatives"]), ("Progression importance", r["importance"]), ("Current scarcity", r["scarcity"]),
            ("Demand", f"{d['recipes']} recipes, {d['pieces']} pieces if each is made once" + ("; largest: " + ", ".join(f"`{x.rsplit(' ', 1)[0]}` {x.rsplit(' ', 1)[1]}" for x in d["largest"]) if d["largest"] else "")),
            ("Proposed renewable input", p["input"] if p else no), ("Proposed processing method", p["method"] if p else no), ("Proposed output", p["output"] if p else no),
            ("Required infrastructure", p["infrastructure"] if p else keep), ("Progression unlock", p["unlock"] if p else keep),
            ("Gameplay impact", r["impact"]), ("Exploit assessment", r["exploit"]),
            ("Recommendation", f"**{r['decision']}**, priority {r['priority']}" + (f"; switch `{r['switch_off']}` off" if "switch_off" in r else "")), ("Reasoning", r["reasoning"])]
    out = [f"### `{r['id']}`", "", "| Field | |", "|---|---|"] + [f"| {a} | {cell(b)} |" for a, b in rows]
    return out + ["", "Scores: " + "; ".join(f"{c} **{s}** ({w})" for c, (s, w) in zip(CRIT, r["scores"])) + ".", ""]


def recipe(r):
    p = r["proposal"]
    out = [f"### `{r['id']}` ({r['decision']})", "", f"- **Input:** {p['input']}. **Machine:** {p['method']}.", f"- **Output:** {p['output']}.",
           f"- **Age:** {p['unlock']}.", f"- **Renewable input from:** {p['source']}.", f"- **Automation:** {p['automation']}.", f"- **Used in:** {p['downstream']}.", f"- **Loop check on paper:** {p['loop']}."]
    for x in p["recipes"]:
        if x["action"] == "off": out.append(f"- **Switch off** `{x['id']}`: {x['note']}."); continue
        out.append(f"- **{'New recipe' if x['action'] == 'new' else 'Change'}** `{x['id']}`: {x['note']}. Average per run {x['chance']:g}; {x['need']}.")
        out += ["", "```json", json.dumps(x["json"]), "```", ""]
    return out + [""]


count = collections.Counter(r["decision"] for r in ROWS)
o = ["# Renewables matrix", "", "Owner: Recipe Engineer. **Approved by the lead (`DESIGN.md`, section 10) and the Progression Architect (`agents/progression.md`), built on 2026-12-27, not tested in game.** That includes the exact mithril recipe (LEAD-027). Sources are listed as they are after progression changes 1 to 23; the exact old and new recipes are in `RECIPE-EXPORT.md`.", "",
     "Generated by `renewables_matrix.py` from `renewables.json`; change the JSON, not this file. Sources and conflicts: `RENEWABLES-AUDIT.md` and `ULTIMATE-FACTORY.md`.", "",
     f"{len(ROWS)} candidates: " + ", ".join(f"**{count[k]} {k}**" for k in ("Implement", "Modify", "Defer", "Reject")) + ".", "",
     "## 1. Rulings", "",
     "| # | Question | Ruling | Why |", "|---|---|---|---|",
     "| 1 | Wither skulls from blackstone | Switch `create_ultimate_factory:crushing_blackstone` off | Cobblestone haunts to blackstone, so 300 cobblestone would call the Wither |",
     "| 2 | Wither roses from poppies | Keep, at 1% instead of 100% | A rose opens no boss; 1% is the design's number for unique mob items |",
     "| 3 | Chorus fruit from apples | Switch `create_ultimate_factory:haunting_apple` off | `create_dragons_plus:ending/chorus_fruit_from_apple` does it after the dragon |",
     "| 4 | End stone from cobblestone | Switch `create_ultimate_factory:compat/aeronautics_mixing_endstonepowder` off | It grows 1.5 for 1 without the dragon; the ending fan makes it after the dragon |",
     "| 5 | Ender pearls from end stone | One recipe, `aeronautics:crushing/end_stone_powder`, with a pearl at 4% | Ultimate Factory's own never runs here; the yield per end stone stays 0.08 |",
     "| 6 | Nautilus shells and Heart of the Sea | Keep both at 1% | Shells can be fished by machine; the heart needs living coral from a warm ocean |",
     "| 7, 8 | Mithril | Allowed by the user, slowly; it takes a mithril nugget in | A source gem alone is too early: it can be had in Age II |",
     "| 9 | Amethyst from crying obsidian | 10% instead of 37.5% | Closes a real loop: 1 amethyst becomes 3 |",
     "| 10 | Amber, silver, glowstone time, terracotta | Approved; silver only from `oreganized:crushing/glance` | See the rows |",
     "| 10 | Wolfram | Approved in a new form that takes a nugget in | Deepslate alone would hand over the first one |",
     "| 11 | Crushing wheels | Age II, as `DESIGN.md` says | `create:mechanical_crafting/crushing_wheel` runs in Mechanical Crafters, and those need brass casing |", "",
     "## 2. All candidates at a glance", "",
     "Scores: demand, difficulty, input, Create fit, factory value, balance safety.", "", "| Group | Resource | Today | Decision | Priority | Scores |", "|---|---|---|---|---|---|"]
o += [f"| {r['group']} | `{r['id']}` | {r['renewability'].lower()} | {r['decision']} | {r['priority']} | {' '.join(str(s) for s, _ in r['scores'])} |" for r in ROWS]
o += ["", "## 3. Built recipes, complete", "", "\"Average per run\" is chance times amount. Chances roll on their own for each item (`ProcessingOutput`).", ""]
for r in pick("Implement", "Modify"): o += recipe(r)
o += ["### Also switched off, from rejected rows", ""] + [f"- `{r['switch_off']}` (row `{r['id']}`)." for r in ROWS if "switch_off" in r] + [""]
o += ["## 4. What one factory line gives in an hour", "",
      "Worked out from Create 6.0.10's class files and `fanProcessingTime` 150 in `create-server.toml`. Not measured in game.", "",
      "**Crushing wheels:** a stack of n items moves on by `clamp(4 x rpm / 50 / log2(n), 0.25, 20)` per tick until 20 ticks are left, then by `4 x rpm / 50`. "
      "**Fan:** a stack takes `((n - 1) / 16 + 1) x 150 + 1` ticks; one belt spot is one stack, and several spots work side by side.", "",
      "| Output | Recipe | Chance | Ticks | 64 rpm, stacks of 16 | 256 rpm, stacks of 64 | Input per hour for these |", "|---|---|---|---|---|---|---|"]
LINES = [("Netherite scrap", "create_ultimate_factory:crushing_netherite", .005, 350),
         ("Silver nugget (changed)", "oreganized:crushing/glance", .3, 250),
         ("Ender pearl (changed)", "aeronautics:crushing/end_stone_powder", .04, 450), ("Glowstone dust (changed)", "create_ultimate_factory:crushing_soulsand", .125, 250),
         ("Heart of the Sea", "create_ultimate_factory:crushing_coral", .01, 250), ("Nautilus shell", "create_ultimate_factory:crushing_redsandstone", .01, 150),
         ("Lapis", "create_ultimate_factory:crushing_limestone", .08, 250), ("Cinder flour (changed)", "create_ultimate_factory:crushing_scoria", .125, 125)]
for n, i, c, t in LINES:
    a, b = wheels(t, 64, 16), wheels(t, 256, 64); o.append(f"| {n} | `{i}` | {c:.1%} | {t} | {num(a * c)} | {num(b * c)} | {num(a)} / {num(b)} |")
o += [f"| Wither rose (changed) | `create_ultimate_factory:haunting_witherrose` | 1.0% | fan | {num(fan(16) * .01)} (one spot, stacks of 16) | {num(fan(64) * .01)} (one spot, stacks of 64) | {num(fan(16))} / {num(fan(64))} |",
      "| Diamond | `create_ultimate_factory:compacting_coalblock` | 30.0% | press | 720 | 2,700 | 2,400 / 9,000 runs of 81 coal |",
      "| Amber (new) | `convergence:compacting/amber_from_bark` | 30.0% | press | 720 | 2,700 | 2,400 / 9,000 runs of 9 bark |",
      "| Wolfram nugget (new) | `convergence:compacting/wolfram_nugget` | 50.0% extra | mixer, 100 | 418 | 642 | 837 / 1,285 runs of 4 deepslate (86 / 56 ticks each) |",
      "| Mithril scrap (new) | `convergence:mixing/mithril_scrap` | 5.0% | mixer, 400 | 16 | 36 | 2,600 / 5,700 sourcestone (326 / 713 runs of about 221 / 101 ticks) |", "",
      f"**The input is the limit, not the machine.** One fan spot haunts or \"ends\" about {num(fan(16))} items an hour. Fed by one such spot, a line of nether bricks gives about {num(fan(16) / 4 * .005)} netherite scrap an hour "
      f"({num(fan(16) / 2.75 * .005)} when the returned bricks go round again).", "",
      "## 5. Checks", "",
      "- **Circle checker** (`convergence-src/tools/dupe_check.py`, driven on a copy of the recipes): with all proposals together the prices settle, with stone costing something and with stone, sand, wood, water and lava free. "
      "With stone free, **today's** recipes contain one growing circle, the amethyst loop of ruling 9; the proposals remove it. A recipe made to double on purpose was reported.",
      "- **After the build:** the checker ran again on the generated recipes, in both modes: no growing circle. With stone free it also counts wolfram and mithril as free, because the seed nugget cancels itself out, so that mode ran a second time without those two recipes: no circle either.",
      "- **Conflicts:** no new recipe shares its machine and input with another active recipe. Glance shares with its `_recycling` twin and wins by name, as today.",
      "- **Not seen by the checker:** recipes made in code, villager trades, Fortune bonuses of other mods, source and power (counted as free).",
      "- **Not tested in game.** Nothing here has run in Minecraft.", "",
      "## 6. Deferred", ""] + [f"- `{r['id']}`: {r['reasoning']}" for r in pick("Defer")]
o += ["", "## 7. Kept out on purpose", "", "Resources with a real case for a machine route that stay tied to a fight, a place or a choice of the user:", ""]
o += [f"- `{r['id']}`: {r['reasoning']}" for r in pick("Reject") if r["scores"][5][0] <= 2 or r["group"] == "Boss"]
o += ["", "The other rejected rows are already renewable, or almost nothing asks for them. Each row says which.", "", "## 8. Every candidate in full", ""]
for g in dict.fromkeys(r["group"] for r in ROWS):
    o += [f"## {g}", ""]
    for r in ROWS:
        if r["group"] == g: o += block(r)
open(os.path.join(HERE, "RENEWABLES-MATRIX.md"), "w", encoding="utf-8", newline="\n").write("\n".join(o).rstrip() + "\n")
print(len(ROWS), "rows", dict(count))
