#!/usr/bin/env python3
"""Writes the Curios slots of the guide books listed in nexus/.../Books.java. usage: python3 tools/nexus_books.py   (from convergence-src)"""
import json, re
ids = re.findall(r'(?:of|held)\("(\w+)", "', open("nexus/src/dev/convergence/nexus/Books.java", encoding="utf-8").read())
D = "nexus/res/data/nexus/curios/"
for i, b in enumerate(ids):
    json.dump({"order": 950 + i, "size": 1, "icon": "nexus:slot/tool_book", "render_toggle": False, "validators": ["nexus:book"]}, open(f"{D}slots/nexus_book_{b}.json", "w", newline="\n"), indent=2)
p = json.load(open(D + "entities/player.json"))
p["slots"] = [s for s in p["slots"] if not s.startswith("nexus_book_")] + ["nexus_book_" + b for b in ids]
json.dump(p, open(D + "entities/player.json", "w", newline="\n"), indent=2)
print(len(ids), "books")
