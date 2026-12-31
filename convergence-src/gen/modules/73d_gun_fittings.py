"""Two quests ask for modifiers in a combined gun. An advancement counts what is in the gun's slots, so the gun alone does not do.
The slots take only what works in that gun, one of each group (combine: Mods.mayPlace), so counting is enough."""
import json, os
REQUIRES = ["irons_artifice"]


def build(g):
    guns = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "combine", "res", "gun_modifiers.json"), encoding="utf-8"))["guns"]
    for name, gun, least, title, text in (
            ("fusillade_fitted", "fusillade", 1, "Made to Measure", "Fit a modifier in the Fusillade"),
            ("horizon_full", "horizon", guns["horizon"]["slots"], "No Vacancy", "Fill every modifier slot of the Horizon")):
        g.file(f"data/convergence/advancement/{name}.json", {
            "parent": "minecraft:adventure/root",
            "display": {"icon": {"id": f"combine:{gun}"}, "title": title, "description": text, "show_toast": False, "announce_to_chat": False},
            "criteria": {"fitted": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{
                "items": f"combine:{gun}", "predicates": {"minecraft:container": {"items": {"size": {"min": least}}}}}]}}}})
