"""The knowledge of Throwback's two tomes in the other schools of magic. Each tome has one way into each of three mods, by that mod's own
altar: the Enchanting Apparatus writes a scroll (Iron's) or a glyph (Ars Nouveau), the Runic Matrix a focus (Thaumaturge).
The tome is used up. Arcane essence always goes in, with one thing that belongs to the element. Table: docs/progression-rework/additions/tome-conversions.md"""
REQUIRES = ["throwback", "irons_spellbooks", "ars_nouveau", "thaumaturge"]
I, A, T = "irons_spellbooks:", "ars_nouveau:", "thaumaturge:"
E = I + "arcane_essence"
SOUL, TIDAL = "throwback:soul_tome", "throwback:tidal_tome"
LANG = {
    "convergence.tome.from_soul": "Translated from a Soul Tome", "convergence.tome.from_tidal": "Translated from a Tidal Tome",
    "convergence.tome.focus_soul": "Focus of the Soul Tome", "convergence.tome.focus_tidal": "Focus of the Tidal Tome",
    "research.convergence.tomes.title": "Books That Cast",
    "research.convergence.tomes.stage_0": "Two old books do magic by themselves. The Soul Tome breathes the fire of souls, the Tidal Tome throws the sea. Both only ever do one thing.<BR>If I took such a book apart in an infusion, its one thing could live on in a focus.",
    "research.convergence.tomes.stage_1": "The book is lost, but its magic stays. A Soul Tome becomes a focus that sprays fire. A Tidal Tome becomes a focus with a cold beam.<BR>Other mages do the same at an Enchanting Apparatus: there the books become a scroll of Fire Breath or Ray of Frost, or a glyph, Flare or Cold Snap.",
}


def build(g):
    def said(kind, **more):
        return {"minecraft:lore": ['{"translate":"convergence.tome.from_%s","color":"gray","italic":false}' % kind], **more}

    def apparatus(name, tome, parts, source, result):
        g.need(tome, *parts, result["id"])
        assert parts.count(E) >= 3 and len(parts) <= 8, name
        g.write(f"convergence:apparatus/tome_{name}", {"type": "ars_nouveau:enchanting_apparatus", "keepNbtOfReagent": False,
            "reagent": g.I(tome), "pedestalItems": [g.I(p) for p in parts], "sourceCost": source, "result": result})

    def scroll(spell, level, kind):
        assert I + spell in g.spells, spell
        return {"count": 1, "id": I + "scroll", "components": said(kind, **{I + "spell_container": {
            "data": [{"id": I + spell, "index": 0, "level": level, "locked": True}], "maxSpells": 1, "mustEquip": False, "spellWheel": False}})}

    # the ink is the one the Scroll Forge asks for the same level: a tome is a book of one spell, not a way around the ink
    apparatus("soul_to_fire_breath", SOUL, [E, I + "rare_ink", E, I + "fire_rune", E, E], 3000, scroll("fire_breath", 6, "soul"))
    apparatus("tidal_to_ray_of_frost", TIDAL, [E, I + "uncommon_ink", E, I + "ice_rune", E], 2000, scroll("ray_of_frost", 2, "tidal"))
    apparatus("soul_to_flare", SOUL, [E, A + "fire_essence", E, E, A + "fire_essence", E], 3000, {"count": 1, "id": A + "glyph_flare", "components": said("soul")})
    apparatus("tidal_to_cold_snap", TIDAL, [E, A + "water_essence", E, "minecraft:prismarine_crystals", E], 2000, {"count": 1, "id": A + "glyph_cold_snap", "components": said("tidal")})

    def node(part, children=(), **settings):
        o = {"part": T + part}
        if settings:
            o["settings"] = settings
        if children:
            o["children"] = list(children)
        return o

    def infusion(name, tome, parts, instability, kind, style, spell, **aspects):
        g.need(tome, *parts)
        assert parts.count(E) >= 3
        g.write(f"convergence:infusion/tome_{name}", {"type": "thaumaturge:infusion", "aspects": [{"amount": n, "aspect": T + a} for a, n in aspects.items()],
            "catalyst": g.I(tome), "components": [g.I(p) for p in parts], "instability": instability, "research": {"entry": "convergence:tomes"},
            "result": {"count": 1, "id": T + "focus_1", "components": said(kind, **{"minecraft:item_name": '{"translate":"convergence.tome.focus_%s"}' % kind,
                T + "spell": {"style": style, "root": node("origin", [spell])}})}})

    infusion("soul_to_focus", SOUL, [E, T + "focus_1", E, T + "crystal_ignis", E, E], 3, "soul", "channeled",
             node("spray", [node("fire", power=2, duration=3)], range=6), ignis=40, spiritus=20, praecantatio=20)
    infusion("tidal_to_focus", TIDAL, [E, T + "focus_1", E, T + "crystal_aqua", E], 2, "tidal", "channeled",
             node("beam", [node("frost", power=2, duration=3)], range=16), aqua=30, gelum=20, praecantatio=15)

    # Who has not learned to put these parts on a focus does not get them ready-made
    g.file("data/convergence/thaumaturge/research_entry/tomes.json", {"category": "convergence:convergence_arcana", "name": "research.convergence.tomes.title",
        "parents": ["convergence:cloth", "~thaumaturge:focus_beam", "~thaumaturge:focus_elemental"], "column": 4, "row": 3, "icons": [SOUL, TIDAL],
        "stages": [{"text": "research.convergence.tomes.stage_0", "required_knowledge": [{"type": "observation", "category": "thaumaturge:auromancy", "amount": 1}]},
                   {"text": "research.convergence.tomes.stage_1", "recipes": ["convergence:infusion/tome_soul_to_focus", "convergence:infusion/tome_tidal_to_focus"]}],
        "note_aspects": [{"aspect": T + "ignis", "amount": 3}, {"aspect": T + "aqua", "amount": 3}, {"aspect": T + "cognitio", "amount": 2}], "complexity": 1})
    g.lang("convergence", LANG)
