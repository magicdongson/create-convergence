# Decisions: furniture and names (looks)

### LOOKS-001: Furniture takes its colors from the block it is made of
- Date, status: 2026-12-29, Active
- Decided by: user (Handcrafted has to fit Ashen), this agent (how)
- Choice: Each of Handcrafted's 1009 textures keeps its drawing, and every shade becomes the shade Ashen gave the same vanilla block: oak planks for oak furniture, red wool for red cushions, an anvil for handles, terracotta for pots. Trophies of vanilla animals use Ashen's own animal textures.
- Why: One recolor for everything made oak yellow and acacia uneven, and it put out the fire in the oven.
- Instead of: The general rules of `extend_ashen.py`; new drawings by hand.
- Where: `convergence-src/tools/furniture.py`, `extend_ashen.py`, `tools/packs/ashen.patch`; test `Furnished`
- To change it: `materials()` in `furniture.py` names the block for each part. Then `extend_ashen.py --only assets/handcrafted/` and `make_pack_patch.py`.

### LOOKS-002: The mod's art is made on the player's computer
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: The repository holds only color numbers for Handcrafted, as for the other mods. The pictures are made from the player's own jar.
- Why: The mod names its own "Terrarium Licence" and its jar holds no text of it, so nothing says its art may be passed on.
- Instead of: Shipping changed copies of its textures.
- Where: `tools/packs/ashen.patch`
- To change it: Only with the authors' permission.

### LOOKS-003: Furniture is Age 0 decoration
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Handcrafted's recipes stay cheap, without machines. Only two change, because the same ingredients already made something else: dining benches need two sticks and a plank as legs (Thaumaturge's table), and plates take two terracotta (terracotta slab).
- Why: Furniture gives no power. A locked chair would only annoy.
- Instead of: Gating it behind Create; changing Thaumaturge's table, which its first research needs.
- Where: `gen/modules/85k_handcrafted.py`
- To change it: The two recipes there.

### LOOKS-004: Cupboards and drawers count as chests
- Date, status: 2026-12-29, Active
- Decided by: lead (storage lists), this agent (how)
- Choice: Counters, cupboards, desks, drawers, nightstands, shelves and side tables open as a Nexus page, are found by the Storage Terminal, work with funnels and belts, and are in Create's list of storage that rides on contraptions. The oven warms the room like a smoker, and the terminal leaves it alone.
- Why: The mod never offers its containers to NeoForge, so only hoppers reached them.
- Instead of: Naming them in `nearby_storage`, which is for storage without a screen.
- Where: `packpolish` (Furniture), `gen/modules/85k_handcrafted.py`, `brassterminal` tag `excluded`; test `Furnished`
- To change it: Take a piece out of `STORAGE` in 85k, or the line in `Furniture.register`.

### LOOKS-005: Same names only where nobody can mix them up
- Date, status: 2026-12-29, Active
- Decided by: user ("Shabby Wizard's"), this agent (the other names)
- Choice: Where two things a player can get share a name, the one with fewer mentions gets a name that says what it is. The weaker wizard set is Throwback's: 13 armor and 3% spell damage a piece, against Iron's 15 to 16 armor, 125 mana and 5% spell power a piece.
- Why: "Void Sword", "Warp Scroll", "Iron Axe Head" and others each meant two different things.
- Instead of: Adding the mod's name to everything; renaming ids, which would break saves and recipes.
- Where: `names` in `gen/modules/86_polish.py`; test `Furnished`
- To change it: The line in `names`.

### LOOKS-006: Twins that stay twins
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Steel doors, trapdoors, catwalks and scaffolding of two mods, natural slabs, framed blocks and items hidden from the recipe viewer keep their names.
- Why: They are the same thing in the same material, or no player gets them.
- Instead of: Longer names that explain nothing.
- Where: nothing changed
- To change it: Add them to `names` in `gen/modules/86_polish.py`.

### LOOKS-007: Ad Astra stays on the wall
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: When a fancy painting is turned, its box moves to the wall at once.
- Why: The mod only remembers the direction. The default picture, Ad Astra, therefore came back with a wrong box and dropped off the wall after the world was opened again.
- Instead of: Leaving the picture out.
- Where: `packpolish` (FancyPaintingMixin); test `Furnished`
- To change it: Remove the mixin once Handcrafted fixes it.
