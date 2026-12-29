# Alloy Gear: design (alloy bonuses, casting, trim effects)

Three layers, each with one job:

| Layer | Decides | Where |
|---|---|---|
| Alloy composition | the gear's identity: set bonus (2 and 4 pieces) and a tool perk | `res/alloygear_bonuses.json` + `AlloyBonuses.java` |
| Armour tier | how STRONG a trim effect is on that piece | `res/alloygear_trims.json` `tiers` + `TrimTiers.java` |
| Trim material | WHAT the trim effect is | `res/alloygear_trims.json` `materials` + `TrimEffects.java` |

Inspiration: the Matcha Flavoured alloy guide reads materials by role, not by a ladder ("no universal best alloy").
Here too each alloy is good at a job, and the costlier ones are more specialised or stronger in their niche, never
strictly better.

## 1. Audit (2026-12-22, 175 jars)

**Alloy gear in the pack:** bronze, brass, constantan (this mod); steel (Create: Alloyed set; pieces of the IE set that exist keep working);
electrum (Oreganized, a diamond upgrade with its own "kinetic hit" perk); Advanced Netherite iron/gold/emerald/diamond
(already have perks: mob pacifying armour and extra drops); thaumium and void metal (Thaumaturge; void already repairs
itself); terminite and aeternium (BetterEnd); black steel tools (Cataclysm).
**Other metal gear:** iron, gold, netherite (vanilla); silver (Oreganized); wolfram (Subterrous); thallasium (BetterEnd);
cincinnasite (BetterNether); levitite, nimbusite (Upfall); bostrox sword (Undead Revamped); ignitium tools (Cataclysm
Weaponery), enderitium tools (Legendary Monsters), iesnium pickaxe (Occultism).
**Ingots without gear:** copper, zinc, lead, nickel, aluminium, uranium, quicksilver, mithril, pyrium, arcane, iesnium,
ancient metal, ignitium, witherite, cursium, enderite (Cataclysm), molten metal (Legendary Monsters), andesite alloy.
**Existing trim materials:** the 10 vanilla ones; Cataclysm ancient metal, ignitium, witherite, cursium; Oreganized
silver, lead, electrum (their ingredients are Oreganized ingots, which `85b_metals` hides: redirected to IE silver/lead
and Create Additions electrum); Thaumaturge alchemical brass, thaumium, void metal and 30 essentia crystals.
**Left out on purpose:** HOP graphite (not a metal); Blue Skies and Ad Astra metals (mods absent); sheets, plates, rods,
wires (processed products: the ingot is the trim material everywhere).

## 2. Alloy identities and set bonuses

2-piece bonuses are small so alloys can be mixed; the 4-piece bonus is the identity. Tool perks work on every tool of
the alloy. Numbers are starting values, tunable in `alloygear_bonuses.json`.

| Alloy (made of) | Identity | 2 pieces | 4 pieces | Tool perk |
|---|---|---|---|---|
| Bronze (copper + tin) | ship fittings and bells: tough, sea-proof | -20% damage taken while in water | **Bell toll**: a hit of 4+ damage rings out, knocking every hostile within 4 blocks away (8 s cooldown) | **Work-hardened**: each block mined within 3 s of the last adds +8% mining speed (max +40%); each hit on the same target adds +1 damage (max +3) |
| Brass (copper + zinc) | Create's precision machinery | +5% movement speed | **Flywheel**: sprinting 3 s charges a flywheel; the next melee hit deals +50% and knocks back | **Precise**: mined drops go straight into your inventory; crits ignore 25% of the target's armour |
| Constantan (copper + nickel) | constant resistance across temperatures | +1.5 LSO thermal resistance (body temperature drifts toward normal) | **Thermocouple**: taking fire or freezing damage charges you; your next hit within 5 s deals +4 | **Hot-cut**: +30% damage to burning or freezing targets; pickaxe/shovel/axe smelt their drops (ores lose Create's crushing bonus, so it is a convenience, not a gain) |
| Steel (iron + carbon; Alloyed and IE) | heavy industry: takes punishment | armour wears 25% slower | **Plated**: the part of any single hit above 8 damage is reduced by 30% | **Heavy**: swords and axes disable shields; pickaxes mine blocks of hardness 5+ 50% faster |
| Electrum (gold + silver; Oreganized) | conductor; keeps Oreganized's kinetic hits | lightning heals instead of hurting | **Conductor**: in a thunderstorm +15% speed; when struck by lightning, Speed II and Absorption II for 10 s | (Oreganized's kinetic damage, unchanged) |
| Thaumium (iron + vis) | arcane metal | +50 Iron's max mana | +1 mana regen tier (+15% mana regen) and +10% spell power | **Attuned**: hits deal +2 magic damage that ignores armour |
| Void metal (Thaumaturge) | entropy; keeps its self-repair | - | **Hunger of the void**: at night, melee hits heal 1 HP (1 s cooldown) | (Thaumaturge's self-repair, unchanged) |
| Terminite (BetterEnd) | ender-tuned | -50% ender pearl damage | **Phase-step**: 30% chance to negate a projectile and blink 3 blocks aside (6 s cooldown) | **Reach**: +1 block reach with terminite tools |
| Aeternium (BetterEnd) | end-game anchor | levitation immunity | **Void anchor**: falling into the void sends you to your spawn point instead (once per 10 min) | **Everlasting**: repairs 1 durability every 10 s |
| Black steel (Cataclysm) | a reaver's metal | - | - | **Rend**: each hit strips 1 armour from the target for 5 s (max -5) |
| Advanced Netherite x4 | already unique (pacify piglins/phantoms/endermen, extra drops) | unchanged | unchanged | unchanged |

Balance: bronze wins at sea and in crowds, brass in mobile melee and building, constantan in harsh climates, steel against
big single hits, electrum in storms, thaumium for casters, terminite against archers, aeternium in the End. None removes
another's niche.

## 3. Create: Weaponry casting for every metal tool

Create Weaponry melts ingots in a heated Basin (100 mB per ingot), spouts the fluid into a head pattern (sword 200 mB,
pickaxe 300, axe 300, shovel 100, hoe 200: the same ingots as crafting); an anvil joins head and handle (section 7). The pack
turns its `enableVanillaRecipeOverwrite` on, so iron/gold/diamond/netherite tools are already cast. This adds the rest.

- **New molten metals** (fluids in this mod, tinted from one greyscale texture): bronze, constantan, silver, electrum,
  wolfram, thaumium, void metal, cincinnasite, black steel, levitite, nimbusite, bostrox, thallasium, terminite,
  aeternium, and the four Advanced Netherite alloys. Brass, steel, iron, gold, netherite and diamond use Create
  Weaponry's own.
- **Heat by tier:** heated for bronze, constantan, silver, electrum, thaumium, cincinnasite, thallasium,
  bostrox; **superheated** for wolfram (tungsten's melting point), void metal, black steel, nimbusite, levitite, terminite,
  aeternium and the Advanced Netherite alloys.
- **Heads:** new head items (`alloygear:<metal>_<tool>_head`) for metals without any; BetterEnd's own head items are
  cast directly (its Smithing Table recipes still work too); Create Weaponry's brass and steel heads now also make the
  Alloy Gear brass tools and Create: Alloyed's steel tools (Immersive Engineering's are no longer made; old ones keep their repair).
- **Upgrade gear is upgrade-cast:** electrum (an Oreganized diamond upgrade) spouts 100 mB molten electrum onto a diamond
  head; the Advanced Netherite alloys and nimbusite spout 100 mB onto a netherite head, levitite onto a nimbusite head.
  These heads are pressed in a Basin together with the smithing template the smithing route needs. So casting never skips a
  tier or a cost.
- **Gates kept:** wolfram heads take a Precision Mechanism in the Basin.
- **Not cast (special methods):** Cataclysm Weaponery ignitium and Legendary Monsters enderitium tools (boss drops),
  the Occultism iesnium/infused pickaxes (rituals), BetterNether ruby tools (gems), Thaumaturge elemental tools (an
  infusion upgrade). Create Weaponry's glaive/hammer/katana/mace stay with its own metals (no new weapon items).

## 4. Trim material effects

TrimsEffects is pattern-based, gives potion effects and cannot read armour tier, so this mod **replaces its role**: its
config is emptied (no effects), so nothing stacks. The jar can be removed later.

Every trim material below gets an effect; trim materials are added for metals that lack one (data
`trim_material` + palette from the ingot texture + `minecraft:trim_materials` tag). One piece, one trim: effects are
summed per material across the pieces, so mixing trims gives several weaker effects, and four of one gives one strong
effect. Each effect is capped (see `cap`), so no material stacks without limit.

| Material | Effect (value at strength 1.0 = full iron-tier set) | Situation |
|---|---|---|
| Iron | +0.15 knockback resistance | brawls, ledges |
| Copper | -40% lightning and electric damage (IE wires); taking it gives Speed I 4 s | storms, IE wiring |
| Gold | +40% XP from kills | mob farms |
| Redstone | +8% attack speed | melee DPS |
| Lapis | +15% Iron's mana regen | casters |
| Quartz | +20% critical hit damage | crit builds |
| Emerald | +1 luck | loot |
| Diamond | +1.5 armour toughness | big hits |
| Amethyst | +8% Iron's spell resistance | vs spellcasters |
| Netherite (nugget = half) | -25% fire and lava damage, burning lasts 30% shorter | Nether |
| Zinc | 25% chance armour takes no wear | long trips |
| Brass (Create and alchemical) | +0.5 block and entity reach | building, spear-length hits |
| Bronze | +2 armour while wet (rain or water) | rain, ocean |
| Constantan | +1.5 LSO cold resistance, freezing builds 30% slower | snow biomes |
| Silver | +20% damage to undead | crypts, night |
| Lead | poison and wither last 30% shorter | swamps, Wither |
| Electrum | 15% chance a melee hit arcs 3 damage to the nearest other enemy | crowds |
| Nickel | pulls dropped items within 2 blocks (radius scales) | mining |
| Aluminium | +0.25 movement efficiency (less slowdown from soul sand, snow, mud) | rough ground |
| Uranium | melee attackers are poisoned 3 s | tanking |
| Steel | -15% projectile damage (arrows, bullets) | archers, guns |
| Wolfram | -20% explosion damage | creepers, Cataclysm |
| Thaumium | +6% Iron's spell power | casters |
| Void metal | heal 4% of melee damage dealt | sustained melee |
| Quicksilver | +5% movement speed | travel |
| Mithril | +6% Iron's cooldown reduction | casters |
| Pyrium | +1.5 LSO heat resistance, +6% fire spell power | deserts, fire mages |
| Arcane ingot | +40 Iron's max mana | casters |
| Iesnium | every 4 s, hostile mobs within 8 blocks glow for 3 s | caves |
| Levitite | -15% gravity (higher jumps, slower falls) | mountains |
| Nimbusite | +3 safe fall distance | sky islands |
| Thallasium | +1 oxygen bonus | underwater |
| Terminite | 40% chance an enderman ignores your gaze | the End |
| Aeternium | the piece repairs 1 durability every 20 s | anywhere, slowly |
| Cincinnasite | +10% melee damage in the Nether | Nether |
| Bostrox | -15% damage from undead | crypts |
| Black steel | -15% damage taken in darkness (light < 7) | caves, night |
| Ancient metal | +2 max health | anywhere |
| Ignitium | melee hits set the target on fire 2 s | melee |
| Witherite | melee hits apply Wither I 2 s | melee |
| Cursium | survive a lethal hit at 1 HP; cooldown 10 min divided by strength | bosses |
| Enderitium | 8% chance to evade a melee hit | duels |
| Molten metal | melee attackers burn 2 s | tanking |
| Andesite alloy | +10% mining speed | early mining |
| Nether ruby | a kill gives Regeneration I for 2 s | chains of kills |
| Advanced Netherite alloys | netherite's fire ward at 0.6 plus their base metal's effect at 0.6 (iron: knockback, gold: XP, emerald: luck, diamond: toughness) | hybrids |
| Essentia crystals | half of a matching effect by aspect (ignis: fire ward, aqua: oxygen, aer: gravity, terra: knockback, ordo: toughness, perditio: crit, victus: on-kill regen, metallum: zinc wear, motus: speed, lux: iesnium glow; other aspects: amethyst's spell resistance) | cheap specialisation |

Effects are given in three ways: vanilla and modded attributes (an attribute modifier on that armour piece, so it is
per piece, synced and shown in the tooltip), the mod's own attributes for chance or percentage effects (read by event
handlers), and a 1 s server tick for the few timed ones (iesnium glow, aeternium repair, nickel magnet). If an optional mod
(Iron's, LSO) is missing, its effects do nothing and the tooltip says so.

## 5. Scaling formula

strength(material) = Σ over worn pieces trimmed with it of `slot weight × tier`

- **Slot weight:** helmet 0.2, chestplate 0.3, leggings 0.3, boots 0.2 (a full set sums to 1).
- **Tier** (multiplier per piece) comes from the armour's material, considering rarity, recipe depth and tier, not
  defence alone. Explicit values for every armour material in the pack (`tiers` in the JSON), for example:
  leather/cloth 0.5, gold 0.6, chainmail 0.8, iron 1.0, bronze 1.25, brass and constantan 1.3, steel 1.4, silver 1.2,
  diamond 1.6, electrum and thaumium 1.7, netherite 2.0, void metal 2.0, Advanced Netherite 2.2, aeternium and Cataclysm
  boss sets 2.5. Anything not listed gets `0.5 + defence/20 + toughness × 0.1` (iron ≈ 1.0, diamond ≈ 1.7), and is
  logged at start-up so it can be added.
- **Value** = base × strength, then capped at base × `cap` (2.5 by default; chance effects cap lower). Full iron with
  one trim: the table value. Full aeternium: 2.5×. Leather: 0.5×. A netherite chestplate alone: 0.3 × 2.0 = 0.6×.
- The trim material says WHAT; the armour says HOW STRONG. The tooltip of each trimmed piece shows its effect and its
  share.

## 6. Conflicts checked

- TrimsEffects emptied; no potion effects from trims any more.
- LSO: constantan/pyrium use LSO attributes; `78_climate` insulation is per armour and does not touch these attributes.
- Advanced Netherite, Oreganized electrum/silver, Thaumaturge void keep their own perks; no duplicate effect is added.
- Casting adds one route per tool and costs the same ingots as crafting, plus machines; upgrade gear still needs the
  lower head.

## 7. Heads and handles

A tool is its head: wear, enchantments and all other data belong to it, and the handle is one id next to them. The press
is the only repair, and a worn-out tool leaves a broken head that costs metal before it works again: half of what the head was cast from, rounded up (`repairMetal`). So a good head is
worth its enchantments, metal stays in demand, and nothing is repaired for free. Handles give one small bonus each, none
better than the others. Data in `res/alloygear_modular.json`, server rules in `config/alloygear-server.toml`; the whole
system is described in `ALLOY_GEAR_HANDOFF.md`.
