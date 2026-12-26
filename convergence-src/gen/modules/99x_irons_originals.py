"""Iron's Spells keeps its own crafting recipes next to the pack's versions, so players can choose either way.
Every crafting recipe that an earlier module rewrote comes back as convergence:irons_original/<name>. Recipes the pack
switched off stay off (duplicates and item loops, see 98_dedupe.py and 86_polish.py), and so do the routes that
Create: Wizardry adds under Iron's name: they are not Iron's own.
Runs after all modules that change Iron's recipes."""
REQUIRES = ["irons_spellbooks"]
IS = "irons_spellbooks:"


def build(g):
    back = []
    for rid in sorted(r for r, now in g.written.items() if r.startswith(IS) and now is not None and g.exists(r)):
        old = g.orig(rid)
        if old["type"] not in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless"):
            continue
        assert old != g.written[rid], f"{rid} was written without a change"
        g.write("convergence:irons_original/" + rid[len(IS):], old)
        back.append(rid)
    if len(back) < 30:
        raise SystemExit(f"only {len(back)} of Iron's own recipes came back: does this module still run after the ones that change them?")
    print(f"  Iron's own recipes: {len(back)} back next to the pack's")
