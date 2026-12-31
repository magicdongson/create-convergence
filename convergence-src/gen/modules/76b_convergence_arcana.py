"""Convergence Arcana: a Thaumonomicon tab for the recipes that join Thaumaturge to the other magic mods. Scan a machine or
table of Ars Nouveau or Iron's Spells to open it. Every recipe here is an extra way to an item that keeps its own recipe."""
REQUIRES = ["ars_nouveau", "irons_spellbooks", "thaumaturge", "cataclysm", "create", "create_thaumaturgy", "auric"]
CAT = "convergence:convergence_arcana"
ICON = "ars_nouveau:textures/item/source_gem.png"
TEXT = {
    "unlock_arcana": ("Discovering Convergence Arcana", [
        "Other mages work with source and with mana. Both feel close to vis. I want to know how close.<BR>First I should scan one of their tables or gems with my thaumometer.",
        "Source, mana and vis are one power in three shapes, and each can be turned into the others.<BR>I will keep my notes on this in a new section of the Thaumonomicon."]),
    "arcana": ("Three Schools, One Power", [
        "My crucible can make what the other schools burn. Amethyst becomes a source gem, and lapis becomes arcane essence.<BR>An Imbuement Chamber goes the other way: it turns salis mundus into arcane essence, and arcane essence into source gems."]),
    "auric_sourcelink": ("The Auric Sourcelink", [
        "A Sourcelink burns wood to make source. An energized node gives vis all day and burns nothing. If a vis relay fed the link instead of a fire, a jar should fill by itself.",
        "It works. Set the Auric Sourcelink within eight blocks of a vis relay that is linked to an energized node, and a Source Jar within five blocks of the link. An Imbuement Chamber beside the jar then never goes hungry.<BR>With an empty hand I choose the aspect it draws. Aer, terra and aqua behave alike. Ordo is slow and sparing. Ignis is quick and greedy. Perditio is the quickest and leaks a little flux.<BR>It draws nothing while the jars are full or while it feels redstone. The node takes its vis from the chunk around it, and that slowly runs down. When it gets low I tune the link to Ordo or let it rest."]),
    "essences": ("Distilled Essences", [
        "An Imbuement Chamber needs three offerings to color a source gem with an element. I think a crucible full of the right aspect would do it alone.",
        "It works. A source gem dropped into a crucible takes on fire, water, air or earth. The chamber still works too, and needs no essentia."]),
    "cloth": ("Infused Cloth", [
        "Enchanted fabric already holds vis. Infusing it with arcane essence makes the magic cloth that other mages wear, for half the essence."]),
    "shield": ("Shield of the Ancients", [
        "The metal that the desert guardians wear remembers how to protect. Infused into a shield with source, it makes an Enchanter's Shield without any gold."]),
    "knowledge": ("Forbidden Pages", [
        "The oldest libraries hold torn pages that teach Eldritch spells. A book left between tainted and entropic crystals starts to write such pages by itself.<BR>Eight of them and an echo shard make a manuscript, and each manuscript teaches one spell."]),
}


def build(g):
    def crucible(name, out, **aspects):
        g.need(out)
        g.write(f"convergence:crucible/{name}", {"type": "thaumaturge:crucible", "catalyst": g.I("ars_nouveau:source_gem"),
            "aspects": [{"aspect": f"thaumaturge:{a}", "amount": n} for a, n in aspects.items()],
            "research": {"entry": "convergence:essences"}, "result": {"count": 1, "id": out}})

    ELEMENTS = {"fire": "ignis", "water": "aqua", "air": "aer", "earth": "terra"}
    for e, a in ELEMENTS.items():
        crucible(f"{e}_essence", f"ars_nouveau:{e}_essence", **{a: 20, "praecantatio": 5})

    def infusion(name, entry, catalyst, parts, out, instability, count=1, **aspects):
        g.need(catalyst, out, *parts)
        g.write(f"convergence:infusion/{name}", {"type": "thaumaturge:infusion", "aspects": [{"amount": n, "aspect": f"thaumaturge:{a}"} for a, n in aspects.items()],
            "catalyst": g.I(catalyst), "components": [g.I(p) for p in parts], "instability": instability,
            "research": {"entry": f"convergence:{entry}"}, "result": {"count": count, "id": out}})

    infusion("magic_cloth", "cloth", "thaumaturge:fabric", ["irons_spellbooks:arcane_essence"] * 4, "irons_spellbooks:magic_cloth", 1, praecantatio=15, fabrico=10)
    infusion("enchanters_shield", "shield", "minecraft:shield", ["cataclysm:ancient_metal_ingot", "ars_nouveau:source_gem_block"] * 2,
             "ars_nouveau:enchanters_shield", 3, praemunio=40, praecantatio=20)

    infusion("ancient_knowledge_fragment", "knowledge", "minecraft:book", ["thaumaturge:crystal_vitium", "irons_spellbooks:arcane_essence", "thaumaturge:crystal_perditio", "irons_spellbooks:arcane_essence"],
             "irons_spellbooks:ancient_knowledge_fragment", 5, count=2, cognitio=40, alienis=20, praecantatio=20)

    # ---- research
    base = "data/convergence/thaumaturge/"
    g.file(base + "research_category/convergence_arcana.json", {"required_research": "convergence:unlock_arcana",
        "formula": [{"aspect": f"thaumaturge:{a}", "amount": n} for a, n in (("praecantatio", 15), ("permutatio", 10), ("spiritus", 5), ("vitreus", 5), ("auram", 5))],
        "icon": ICON, "background": "thaumaturge:textures/gui/gui_research_back_4.png", "overlay_background": "thaumaturge:textures/gui/gui_research_back_over.png", "index": 8})
    scan = {"blocks": ["ars_nouveau:imbuement_chamber", "ars_nouveau:source_jar", "ars_nouveau:arcane_pedestal", "irons_spellbooks:inscription_table",
                       "irons_spellbooks:arcane_anvil", "irons_spellbooks:alchemist_cauldron"],
            "items": ["ars_nouveau:source_gem", "irons_spellbooks:arcane_essence"]}
    g.need(*scan["blocks"][:2], *scan["items"])
    g.file(base + "scan/f_other_magic.json", {"key": "convergence:f_other_magic", **scan})

    def know(cat):
        return [{"type": "observation", "category": cat, "amount": 1}]

    lang = {"research_category.convergence.convergence_arcana": "Convergence Arcana"}

    def entry(name, parents, col, row, icon, stages, cat=CAT, meta=None, notes=None):
        title, texts = TEXT[name]
        assert len(texts) == len(stages), name
        o = {"category": cat, "name": f"research.convergence.{name}.title", "parents": parents, "column": col, "row": row}
        if meta:
            o["meta"] = meta
        o["icons"] = [icon]
        o["stages"] = [{"text": f"research.convergence.{name}.stage_{i}", **s} for i, s in enumerate(stages)]
        if notes:
            o["note_aspects"] = [{"aspect": f"thaumaturge:{a}", "amount": n} for a, n in notes.items()]
            o["complexity"] = 1
        g.file(base + f"research_entry/{name}.json", o)
        lang[f"research.convergence.{name}.title"] = title
        lang.update({f"research.convergence.{name}.stage_{i}": t for i, t in enumerate(texts)})

    entry("unlock_arcana", ["thaumaturge:unlock_alchemy"], -2, 2, ICON,
          [{"required_research": ["convergence:f_other_magic"], "required_knowledge": know("thaumaturge:alchemy")}, {}],
          cat="thaumaturge:basics", meta=["round", "spiky"], notes=dict(praecantatio=2, permutatio=2))
    entry("arcana", ["convergence:unlock_arcana"], 0, 0, ICON, [{"recipes": ["convergence:crucible/source_gem", "convergence:crucible/arcane_essence"]}], meta=["round", "hidden"])
    ess = [f"convergence:crucible/{e}_essence" for e in ELEMENTS]
    entry("essences", ["convergence:arcana"], -2, 1, "ars_nouveau:fire_essence", [{"required_knowledge": know("thaumaturge:alchemy")}, {"recipes": ess}], notes=dict(praecantatio=2, ignis=2))
    entry("auric_sourcelink", ["convergence:arcana", "~thaumaturge:vis_relay", "~create_thaumaturgy:thaumic_mechanism"], 0, 2, "auric:auric_sourcelink",
          [{"required_knowledge": know("thaumaturge:auromancy")}, {"recipes": ["auric:arcane_workbench/auric_sourcelink"]}], notes=dict(auram=3, praecantatio=2, permutatio=2))
    entry("cloth", ["convergence:arcana", "~thaumaturge:infusion"], 2, 1, "irons_spellbooks:magic_cloth", [{"recipes": ["convergence:infusion/magic_cloth"]}])
    entry("shield", ["convergence:cloth"], 2, 3, "ars_nouveau:enchanters_shield", [{"recipes": ["convergence:infusion/enchanters_shield"]}], notes=dict(praemunio=3, metallum=2))
    entry("knowledge", ["convergence:cloth"], 4, 1, "irons_spellbooks:ancient_knowledge_fragment", [{"recipes": ["convergence:infusion/ancient_knowledge_fragment"]}], notes=dict(cognitio=3, alienis=2))
    g.lang("convergence", lang)
