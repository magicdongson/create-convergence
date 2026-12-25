# Alloy Gear: heads and handles

Metal tools are a head on a handle. The head is what you invest in; the handle is cheap and can be changed. Tools wear, get repaired by a
Mechanical Press for metal, and leave a broken head when they run out.

## For players
1. **Head.** Cast it as before (molten metal from a Spout onto a head pattern). Bronze, brass, constantan and silver heads can also be shaped
   from sheets around a head pattern (brass on a Mechanical Crafter). Diamond heads are pressed as before.
2. **Handle.** One of seven, each with one small bonus. Every handle fits every head.
3. **Anvil.** Head left, handle right, one level. An anvil also changes the handle of a finished tool: everything else stays, the old handle comes back.
4. **Repair.** Tool on a Depot, right-click it with ingots of its metal (one per click, no more than it needs), Mechanical Press above. A Deployer
   can lay the ingots.
5. **Broken.** The handle is gone and a cracked head is left. Repair it the same way (one ingot is enough to use it again), then give it a handle.

| Handle | Made from | Bonus |
|---|---|---|
| Handle (Create Weaponry's) | stick and string, leather or wool | +3% attack speed |
| Bamboo | 2 bamboo, string | +3% movement speed |
| Treated Wood | 2 treated sticks, string | 10% chance not to wear |
| Copper-Reinforced | Deployer: copper sheet on a Handle | +0.2 mining speed under water |
| Brass-Reinforced | Deployer: brass sheet on a Handle | +0.25 block reach |
| Steel-Reinforced | Deployer: steel sheet on a Handle | +0.5 attack damage |
| Arcane | Imbuement Chamber: Handle, with source gem, amethyst and lapis | +10% experience from mining and kills |

A full repair costs the ingots in the head: sword 2, pickaxe 3, axe 3, shovel 1, hoe 2, glaive, katana, hammer and mace 3 (aeternium hammer 4).
Each ingot gives back its share.

## Tools players already have
- They keep working and keep enchantments, name and wear. No item id was removed or renamed.
- They count as having an ordinary handle without a bonus. An anvil gives them a real one; nothing comes back for the old one.
- They follow the new rules at once: repaired by the press only, and they leave a broken head.
- **Mending on them no longer uses experience.** It makes each ingot restore 50% more instead (a pickaxe: 2 ingots, not 3). The experience goes to other gear or the player.
- Tools from chests, mobs and other mods' own recipes behave the same way.

## How it works
- **There is no wrapper item.** A finished tool is the same item as always (`alloygear:bronze_pickaxe`). Everything stored on it belongs to the head; the handle is
  one component next to it, `alloygear:handle`. That is why other mods, tags, Nexus and enchanting see a normal tool, and old tools need no conversion.
- **A used head is never the plain `*_head` item again**, or it would pass for a new one in recipes. It is `alloygear:broken_tool_head` or
  `alloygear:repaired_tool_head`, with the tool's id and all its data in `alloygear:head`. No recipe takes either.
- `alloygear:laid_metal` counts ingots waiting for the press and names the tool, so diamonds laid on a tool are not netherite after a smithing table.
- Data: `alloygear/res/alloygear_modular.json` (metals, heads, tools, handles, bonuses). The generator reads the same file.
- Code: `Modular` (data, repair maths), `ModularEvents` (anvil, grindstone, breaking, bonuses), `DepotRepair` (Create), `ModularClient`, `ModularEmi`, `mixin/`.
- Mixins: `ItemStack.hurtAndBreak` (broken head, spared wear) and `setDamageValue` (nothing but the press takes wear off); `EnchantmentHelper.getRandomItemWith` (Mending
  skips these tools, also for Create Enchantment Industry); `RepairItemRecipe.canCombine`; `MechanicalPressBlockEntity.tryProcessOnBelt`.
- Recipes: `gen/modules/85i_modular_tools.py`. Type `alloygear:tool_assembly` {head, handle, result} is what the anvil reads.
- Pictures: `python alloygear/art/handles.py` (all our own pixels).

## Config: `config/alloygear-server.toml` (server side)
| Key | Default | |
|---|---|---|
| assemblyLevels | 1 | levels per anvil use |
| returnOldHandle | true | the old handle comes back on a change |
| handleBonus | 1.0 | strength of all handle bonuses, 0 = off |
| brokenHeads | true | off: tools vanish when they break, as in vanilla |
| repairCost | 1.0 | ingots for a full repair, as a share of those in the head |
| onlyPressRepairs | true | off: anvils, grindstones, crafting and Mending repair again |
| mendingBonus | 0.5 | extra durability per ingot with Mending |

## Decisions
- **The first iron pickaxe is still made at a crafting table** (head + Handle). An anvil takes 31 iron, more than you can have before that pickaxe. All other joining moved to the anvil,
  so the "Cast an Iron Sword" quest now needs one.
- **Costs that sat in the crafting recipe moved into the head**, because the anvil takes only a handle: Electrum, Nimbusite, Levitite and Advanced Netherite heads are pressed in a
  Basin from base head + upgrade template + molten metal; wolfram from pattern + Precision Mechanism + molten wolfram.
- **Steel:** with a Treated Wood handle the head becomes the Immersive Engineering tool, with any other the Create: Alloyed one. Changing the handle later does not change which it is.
- **BetterEnd** keeps its Smithing Table recipes next to the anvil. The anvil needs no template there, so it is a little cheaper.
- **Other mods' direct tool recipes stay** (Thaumaturge, Cataclysm, Subterrous and so on).
- **Void metal and aeternium still mend themselves**, one point at a time.
- An anvil still merges the enchantments of two equal tools, but takes no wear off. Two without enchantments are refused.
- Occultism's repair ritual no longer accepts these tools: it would take the essence and do nothing.
- Not modular: wood, stone, shields, bows, armour, and tools that have no head item (Ignitium, Enderitium, Iesnium, BetterEnd's hammers other than aeternium, Occultism's and others' special tools).
- "Quality" in the wish list has no counterpart in the pack. Everything stored on the tool is kept, so a quality value would be too.

## For the merge
- Rebuild `alloygear.jar`, then run the generator, `validate.py`, `package.py`. The jar and `convergence-1.0.0.jar` must be updated together, on clients and server.
- `registered_items.txt` got the eight new ids (needed by `validate.py`).
- `supergear` was not changed.

## Tested (2026-12-25)
`python nexustest/run.py NAME modular --all --without voxy --without hdr_mod --heap 6`, code in `nexustest/.../ModularTools.java`. Whole pack: 76 passed, 0 failed.
- Every tool: 159 tools, 1078 head and handle pairs joined in a real anvil menu; each tool then enchanted, named, worn out, repaired and joined again with everything kept. In this
  sweep the metal is laid on a real Depot and the press step is called directly.
- With real machines: casting by Spout, an electrum head in a Basin, brass on a handle and ingots on a tool by Deployer, a full repair and a broken-head repair under a powered Mechanical Press.
- Breaking: mining, fighting, full inventory (drops), mob, other machines' player, Deployer in attack mode (one head, no copy).
- Ways around it: crafting grid, grindstone, anvil with metal, anvil with a second tool, Mending, `setDamageValue` from other code, diamonds laid on before a netherite upgrade, broken heads in all of
  these, recipes that would take a used head, save and load.
- Old tools: one from saved data with enchantments, name and repair cost. All seven bonuses measured. EMI pages and tooltips.
- A dedicated server with a small set of mods starts and reads the new data; a mob got the steel handle's bonus.

Not tested one by one: other mods' repair machines (Create Enchantment Industry's grindstone and Blaze Forger, Occultism's Iesnium Anvil and Spirit Grindstone, Upfall's Rewinder, the Backpacked augment). They
all lower wear through `setDamageValue`, the grindstone event or `AnvilMenu`, which are guarded. Also not tested: the whole pack on a dedicated server, two players at once, a repair on a belt, and config values other than the defaults.

A small set of mods needs a copy of `alloygear.jar` without `data/alloygear/trim_material`, because the trims name items of absent mods.

## Known and left
- Copper and zinc sword, pickaxe, axe, shovel and hoe heads can be cast, but the pack has no such tools. They had no use before either.
- A tool looks the same with every handle; the tooltip names it.

## Proposed quest texts (not applied)
- `qc_guides.py` **cw.handle**: "A stick bound with string, leather or wool. Every cast tool and weapon takes one. Bamboo, treated wood, copper, brass, steel and arcane handles each add a small bonus."
- **cw.tool** (title "Handle plus Head"): "Put the head and a Handle in an &6Anvil&r. Only the first iron pickaxe also works in the crafting grid. Change the handle there whenever you like: the head keeps its enchantments. A diamond tool
  still becomes netherite at a Smithing Table." The card `create_wt:dependencies/minecraft/iron_pickaxe` still exists.
- New **cw.repair** after cw.tool, item `create:depot`, title "Press It Back Into Shape": "Lay the tool on a &6Depot&r, right-click it with ingots of its metal, and let a &6Mechanical Press&r work them in. Anvils, grindstones and Mending no longer repair cast tools. Mending makes each ingot go further."
- New **cw.broken** after cw.repair, checkmark, title "A Broken Head": "A tool that wears out loses its handle, not its head. Repair the head on a Depot and give it a new handle. All enchantments are still on it."
- `qc_main.py` **b.tool** "Cast an Iron Sword": replace "Head plus Handle makes the sword." with "Join head and Handle in an &6Anvil&r."
- **b.diamond**: replace "Add a Handle" with "Add a Handle in an Anvil".
- `qc_dims.py` **be.sword**: "Forge the blade on your new anvil, then join it to a handle at a Smithing Table or an Anvil."
