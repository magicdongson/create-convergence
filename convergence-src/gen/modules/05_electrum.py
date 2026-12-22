"""Electrum: C&A wants silver, which no mod here provides. Mithril is the pack's 'magic silver'."""
REQUIRES = ["createaddition", "create_wizardry"]


def build(g):
    g.write("convergence:mixing/electrum_from_mithril", {
        "type": "create:mixing", "heat_requirement": "heated",
        "ingredients": [g.I("#c:ingots/gold"), g.I("#c:ingots/gold"), g.I("create_wizardry:crushed_mithril")],
        "results": [g.res("createaddition:electrum_ingot", 3)]})
