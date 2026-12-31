package dev.convergence.nexustest;

import static dev.convergence.nexustest.Elites.arena;
import static dev.convergence.nexustest.Elites.command;
import static dev.convergence.nexustest.NexusTest.*;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.registry.EmiStackList;
import dev.emi.emi.search.EmiSearch;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** Finding things: the words of the item search, EMI's pages of what mobs drop against what they really drop, and whether every mob that a biome lists can spawn there.
 *  -part items,search,sources,loot,pages,spawns; lists for reading land in logs/. */
final class Find {
    private static final String PART = System.getProperty("nexustest.part", "").isEmpty() ? "items,search,sources,loot,pages,spawns" : System.getProperty("nexustest.part");

    static void main() throws Exception {
        BlockPos home = arena();
        check("EMI is ready", until(() -> EmiStackList.stacks.size() > 1000 && !EmiApi.getRecipeManager().getRecipes().isEmpty(), 180_000));
        sleep(8000);
        for (String part : PART.split(",")) switch (part) {
            case "items" -> items();
            case "search" -> search();
            case "loot" -> loot(home);
            case "pages" -> pages();
            case "sources" -> sources();
            case "spawns" -> spawns(home);
            default -> check("part " + part, false);
        }
    }

    private static String id(Item i) { return BuiltInRegistries.ITEM.getKey(i).toString(); }
    private static void write(String name, Collection<String> lines) {
        try { Files.write(Path.of(mc.gameDirectory.getPath(), "logs", name), lines); } catch (IOException x) { throw new java.io.UncheckedIOException(x); }
    }

    // ---------------------------------------------------------------- the categories
    @SuppressWarnings("unchecked")
    private static List<String> categories(Object index, Item i) {
        try { return (List<String>) index.getClass().getMethod("categories", Item.class).invoke(index, i); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); }
    }
    private static Object index() {
        try { return Class.forName("dev.convergence.finder.Finder").getField("index").get(null); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); }
    }

    private static void items() throws Exception {
        Object index = index();
        @SuppressWarnings("unchecked") var tabs = (Map<Item, List<String>>) index.getClass().getField("tabs").get(index);
        var lines = new ArrayList<String>();
        lines.add("id\tname\tcategories\tkinds\tclass\tblock\ttabs\tdamage\tcombat\ttags\tcomponents");
        var count = new TreeMap<String, Integer>();
        run(() -> {
            var seen = new HashSet<Item>();
            for (var s : EmiStackList.stacks) if (s.getKey() instanceof Item i && seen.add(i)) {
                var cats = categories(index, i);
                cats.forEach(c -> count.merge(c, 1, Integer::sum));
                ItemStack st = new ItemStack(i);
                var tags = i.builtInRegistryHolder().tags().map(t -> t.location().toString()).sorted().toList();
                var has = new TreeSet<String>();
                i.components().keySet().forEach(k -> { String c = String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(k)); if (!c.matches("minecraft:(max_stack_size|lore|enchantments|repair_cost|attribute_modifiers|rarity)")) has.add(c); });
                String combat = "";
                try { var a = net.bettercombat.logic.WeaponRegistry.getAttributes(st); if (a != null) combat = a.category() + "/" + a.pose(); } catch (Throwable ignored) {}
                double[] hit = {0};
                st.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (a, m) -> { if (a.is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) hit[0] += m.amount(); });
                lines.add(String.join("\t", id(i), st.getHoverName().getString(), String.join(",", cats.stream().filter(c -> !c.startsWith("~")).toList()), String.join(",", cats.stream().filter(c -> c.startsWith("~")).map(c -> c.substring(1)).toList()),
                    chain(i.getClass(), Item.class), i instanceof BlockItem b ? chain(b.getBlock().getClass(), Block.class) : "", String.join(",", tabs.getOrDefault(i, List.of())), String.valueOf(hit[0]), combat, String.join(",", tags), String.join(",", has)));
            }
        });
        write("find_items.tsv", lines);
        log("categories " + count);
        check((lines.size() - 1) + " items have a category", lines.stream().skip(1).noneMatch(l -> l.split("\t", -1)[2].isEmpty()));
        long filled = count.keySet().stream().filter(c -> !c.startsWith("~")).count();
        check("all 26 categories have items: " + filled, filled == 26);
    }
    private static String chain(Class<?> c, Class<?> top) {
        var names = new ArrayList<String>();
        for (; c != null && c != top; c = c.getSuperclass()) names.add(names.isEmpty() ? c.getName() : c.getSimpleName());
        return String.join("<", names);
    }

    // ---------------------------------------------------------------- the search
    private static List<String> found(String text) {
        return client(() -> { var q = new EmiSearch.CompiledQuery(text); return EmiStackList.stacks.stream().filter(q::test).map(s -> String.valueOf(s.getId())).distinct().toList(); });
    }
    private static final String[][] ASK = {  // what is typed, what must be there, what must not
        {"sword", "minecraft:iron_sword minecraft:netherite_sword", "minecraft:bread minecraft:cobblestone"},
        {"meat", "minecraft:beef minecraft:cooked_porkchop minecraft:mutton minecraft:chicken", "minecraft:apple minecraft:stone"},
        {"brass", "create:brass_ingot create:brass_sheet create:brass_casing create:mechanical_arm create:brass_nugget", "minecraft:dirt"},
        {"armor ingredients", "minecraft:leather minecraft:iron_ingot minecraft:diamond", "minecraft:dirt minecraft:iron_chestplate minecraft:apple minecraft:red_stained_glass"},
        {"weapon", "minecraft:bow minecraft:iron_sword minecraft:trident", "minecraft:bread"},
        {"armor", "minecraft:iron_helmet minecraft:diamond_boots", "minecraft:cobblestone"},
        {"helmet", "minecraft:iron_helmet minecraft:turtle_helmet", "minecraft:iron_boots"},
        {"iron sword", "minecraft:iron_sword", "minecraft:diamond_sword minecraft:iron_ingot"},
        {"the leviathan", "cataclysm:tidal_claws cataclysm:abyssal_egg", "minecraft:dirt"},
        {"leviathan drops", "cataclysm:tidal_claws", "minecraft:dirt"},
        {"ender dragon", "ends_delight:dragon_leg irons_spellbooks:dragonskin", "minecraft:dirt"},
        {"wither", "minecraft:nether_star", "minecraft:dirt"},
        {"blaze", "minecraft:blaze_rod", "minecraft:dirt"},
        {"boss drops", "minecraft:nether_star cataclysm:ignitium_ingot cataclysm:void_core", "minecraft:dirt minecraft:cobblestone"},
        {"bleeding", "legendary_monsters:golden_halbert", "minecraft:iron_sword minecraft:bread"},
        {"made with blaze rod", "minecraft:brewing_stand", "minecraft:dirt"},
        {"farmers delight", "farmersdelight:rich_soil", "minecraft:dirt"},
        {"farmer's delight", "farmersdelight:rich_soil", "minecraft:dirt"},
        {"trinket", "", "minecraft:dirt"}, {"spellbook", "irons_spellbooks:iron_spell_book", "minecraft:dirt"},
        {"staves", "irons_spellbooks:blood_staff", "minecraft:stick"}, {"gun", "irons_artifice:flintlock", "minecraft:dirt"},
        {"ammo", "minecraft:arrow", "minecraft:bow"}, {"ammunition", "minecraft:arrow minecraft:spectral_arrow", "minecraft:bow"},
        {"gem", "minecraft:diamond minecraft:emerald", "minecraft:dirt"}, {"ore", "minecraft:iron_ore minecraft:raw_iron", "minecraft:spore_blossom minecraft:nether_star minecraft:trident"}, {"trident", "minecraft:trident", "minecraft:dirt"}, {"cog", "create:cogwheel create:large_cogwheel", "minecraft:dirt"},
        {"seeds", "minecraft:wheat_seeds minecraft:beetroot_seeds", "minecraft:bread minecraft:poppy"}, {"plants", "minecraft:poppy minecraft:oak_sapling", "minecraft:dirt"}, {"flower", "minecraft:poppy", "minecraft:oak_sapling"}, {"container", "minecraft:chest minecraft:barrel", "minecraft:dirt"},
        {"machinery", "create:millstone create:mechanical_press", "minecraft:dirt"}, {"mechanical component", "create:cogwheel create:shaft create:precision_mechanism", "minecraft:bread"},
        {"cooking ingredients", "minecraft:wheat minecraft:brown_mushroom", "minecraft:cobblestone"}, {"potion", "minecraft:potion", "minecraft:dirt"},
        {"furniture", "minecraft:red_bed", "minecraft:dirt minecraft:torch minecraft:crafting_table"}, {"quest items", "", ""}, {"weap", "minecraft:iron_sword", "minecraft:bread"}, {"claymore", "", "minecraft:dirt"},
        {"warhammer", "minecraft:mace", "minecraft:bread"}, {"light source", "minecraft:torch minecraft:glowstone", "minecraft:dirt"}, {"fuel", "minecraft:coal", "minecraft:dirt"},
    };

    private static void search() {
        int all = client(() -> EmiStackList.stacks.size());
        for (String[] a : ASK) {
            long t = System.nanoTime();
            var got = new HashSet<>(found(a[0]));
            long ms = (System.nanoTime() - t) / 1_000_000;
            // an item of a mod that is not in a small list cannot be asked for
            var missing = split(a[1]).stream().filter(i -> !got.contains(i)).toList();
            var wrong = split(a[2]).stream().filter(got::contains).toList();
            check("\"" + a[0] + "\" finds " + got.size() + " items in " + ms + " ms" + (missing.isEmpty() ? "" : ", not " + missing) + (wrong.isEmpty() ? "" : ", but also " + wrong), !got.isEmpty() && missing.isEmpty() && wrong.isEmpty() && got.size() < all / 2);
        }
        check("EMI's own signs still work", found("@minecraft sword -iron").stream().allMatch(i -> i.startsWith("minecraft:") && !i.contains("iron")));
        for (String q : List.of("sword", "meat", "brass", "armor ingredients", "the leviathan", "bleeding")) {
            run(() -> { mc.setScreen(new InventoryScreen(mc.player)); EmiApi.setSearchText(q); });
            sleep(1500);
            shot("find_search_" + q.replace(' ', '_'));
            log("  " + q + ": " + found(q).stream().limit(60).toList());
        }
        run(() -> EmiApi.setSearchText(""));
        close();
    }
    private static List<String> split(String s) { return s.isEmpty() ? List.of() : java.util.Arrays.stream(s.split(" ")).filter(i -> BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(i))).toList(); }

    // ---------------------------------------------------------------- does EMI say where things come from
    private static void sources() {
        var from = new HashMap<Item, Set<String>>();
        var shown = new HashSet<ResourceLocation>();
        client(() -> {
            for (var r : EmiApi.getRecipeManager().getRecipes()) {
                String kind = r.getCategory().getId().toString();
                if (r.getId() != null) shown.add(r.getId());
                boolean info = kind.equals("emi:info");
                for (var o : info ? r.getInputs() : r.getOutputs()) for (var s : o.getEmiStacks()) if (s.getKey() instanceof Item i) from.computeIfAbsent(i, x -> new TreeSet<>()).add(kind);
                if (kind.matches(".*(ores|worldgen).*")) for (var o : r.getInputs()) for (var s : o.getEmiStacks()) if (s.getKey() instanceof Item i) from.computeIfAbsent(i, x -> new TreeSet<>()).add(kind);
            }
            return 0;
        });
        var lines = new ArrayList<String>();
        lines.add("id\tname\tsources\tcategories");
        int[] none = {0};
        Object index = index();
        run(() -> {
            var seen = new HashSet<Item>();
            for (var s : EmiStackList.stacks) if (s.getKey() instanceof Item i && seen.add(i)) {
                var k = from.getOrDefault(i, Set.of());
                if (k.isEmpty()) none[0]++;
                lines.add(String.join("\t", id(i), new ItemStack(i).getHoverName().getString(), String.join(" ", k), String.join(",", categories(index, i))));
            }
        });
        write("find_sources.tsv", lines);
        for (String i : List.of("minecraft:axolotl_bucket", "throwback:bottled_glowbug", "legendary_monsters:withered_horn", "irons_spellbooks:music_disc_whispers_of_ice"))
            if (BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(i))) check("a note says where " + i + " comes from", from.getOrDefault(BuiltInRegistries.ITEM.get(ResourceLocation.parse(i)), Set.of()).contains("emi:info"));
        if (BuiltInRegistries.RECIPE_TYPE.containsKey(ResourceLocation.parse("ec_ad:archie_trade"))) {
            check("EMI shows Archie's trades: " + from.values().stream().filter(k -> k.contains("ec_ad:archie_trade")).count() + " items", from.values().stream().anyMatch(k -> k.contains("ec_ad:archie_trade")));
            run(() -> mc.setScreen(new InventoryScreen(mc.player)));
            sleep(500);
            run(() -> EmiApi.displayRecipes(dev.emi.emi.api.stack.EmiStack.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse("ec_ad:chorus_fossil")))));
            sleep(1000);
            shot("find_trades");
            run(() -> EmiApi.displayRecipes(dev.emi.emi.api.stack.EmiStack.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse("minecraft:axolotl_bucket")))));
            sleep(1000);
            shot("find_note");
            close();
        }
        // the recipes the game knows, against those EMI shows: by kind, crafting and processing alike
        var known = new TreeMap<String, int[]>();
        var lost = new ArrayList<String>();
        run(() -> { for (var h : mc.level.getRecipeManager().getRecipes()) {
            int[] n = known.computeIfAbsent(String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(h.value().getType())), x -> new int[2]);
            n[0]++;
            if (shown.contains(h.id())) n[1]++; else lost.add(BuiltInRegistries.RECIPE_TYPE.getKey(h.value().getType()) + "\t" + h.id() + "\t" + h.value().getClass().getName());
        } });
        var kinds = new ArrayList<String>();
        kinds.add("recipe type\tin the game\tshown by EMI under their own id");
        known.forEach((k, n) -> kinds.add(k + "\t" + n[0] + "\t" + n[1]));
        write("find_recipe_kinds.tsv", kinds);
        write("find_recipes_not_shown.tsv", lost);
        log((lines.size() - 1) + " items, " + none[0] + " without any page that says where they come from; " + lost.size() + " recipes not shown under their own id");
        check("the lists of sources are written", lines.size() > 1000);
    }

    // ---------------------------------------------------------------- what mobs drop
    private static EntityType<?> mobOf(EmiRecipe r) {
        try { var f = r.getClass().getDeclaredField("type"); f.setAccessible(true); return (EntityType<?>) f.get(r); } catch (ReflectiveOperationException x) { return null; }
    }
    private static List<EmiRecipe> lootPages(String kind) { return EmiApi.getRecipeManager().getRecipes().stream().filter(r -> r.getCategory().getId().toString().matches("emi_loot:.*" + kind + ".*")).toList(); }

    private static Map<EntityType<?>, Set<Item>> mobPages() {
        var out = new LinkedHashMap<EntityType<?>, Set<Item>>();
        client(() -> { for (var r : lootPages("mob")) if (mobOf(r) != null) for (var o : r.getOutputs()) for (var s : o.getEmiStacks()) if (s.getKey() instanceof Item i) out.computeIfAbsent(mobOf(r), x -> new HashSet<>()).add(i); return 0; });
        return out;
    }

    private static final List<ItemStack> FELL = new ArrayList<>();

    private static final Set<String> OWN_DEATH = Set.of("cataclysm:ignis", "cataclysm:the_harbinger", "cataclysm:the_leviathan", "legendary_monsters:cloud_golem", "legendary_monsters:posessed_paladin", "legendary_monsters:the_obliterator");
    /** In the spawn lists, but kept back by their own mod for a reason this test cannot fulfil. */
    private static final Map<String, String> WAITS = Map.of("undead_revamp2:neocrorines", "only near the Chiseled Dripstone Pillar of its dungeon", "thaumaturge:taintacle", "only on tainted ground",
            "icys-better-horses:tarpan_horse", "its breed file has weight 0", "icys-better-horses:giganteus_horse", "its breed file has weight 0", "icys-better-horses:przewalski_horse", "its breed file has weight 0");
    private static void loot(BlockPos home) throws Exception {
        var shown = mobPages();
        log(shown.size() + " mobs have a page in EMI");
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, (LivingDropsEvent e) -> { for (var d : e.getDrops()) FELL.add(d.getItem().copy()); });
        var drop = LivingEntity.class.getDeclaredMethod("dropAllDeathLoot", ServerLevel.class, DamageSource.class);
        drop.setAccessible(true);
        var lines = new ArrayList<String>();
        lines.add("mob\tpage\tdropped and shown\tdropped, not shown\tshown, not dropped in 40 kills");
        int[] n = {0, 0, 0};
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            // Iron's catacombs zombie, once made, is a plain zombie to the game: its page is the zombie's
            if (Boolean.TRUE.equals(server(p -> { try { var m = type.create(p.serverLevel()); return m != null && m.getType() != type; } catch (Throwable t) { return false; } }))) continue;
            var got = new TreeMap<String, Integer>();
            String bad = server(p -> {
                try {
                    FELL.clear();
                    for (int i = 0; i < 40; i++) {
                        if (!(type.create(p.serverLevel()) instanceof LivingEntity m) || m instanceof net.minecraft.world.entity.player.Player) return "no mob";
                        m.moveTo(home.getX() + 20.5, home.getY(), home.getZ() + 0.5);
                        m.setLastHurtByPlayer(p);
                        drop.invoke(m, p.serverLevel(), p.damageSources().playerAttack(p));
                        m.discard();
                    }
                } catch (Throwable t) { return "error " + (t.getCause() == null ? t : t.getCause()); }
                for (var s : FELL) got.merge(id(s.getItem()), s.getCount(), Integer::sum);
                p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(60)).forEach(net.minecraft.world.entity.Entity::discard);
                return null;
            });
            if ("no mob".equals(bad)) continue;
            var page = new TreeSet<String>();
            shown.getOrDefault(type, Set.of()).forEach(i -> page.add(id(i)));
            got.remove("minecraft:air"); page.remove("minecraft:air");
            var both = new TreeSet<>(got.keySet()); both.retainAll(page);
            var hidden = new TreeSet<>(got.keySet()); hidden.removeAll(page);
            // this test hands out the loot without a real death, so these bosses' own way of dying, which gives no bag, is passed by (additions/loot.md)
            if (OWN_DEATH.contains(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString())) hidden.remove("immersiveengineering:shader_bag_epic");
            var never = new TreeSet<>(page); never.removeAll(got.keySet());
            n[0]++;
            if (!hidden.isEmpty()) n[1]++;
            lines.add(String.join("\t", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString(), bad != null ? bad : shown.containsKey(type) ? "yes" : "no", String.join(" ", both), hidden.stream().map(h -> h + "*" + got.get(h)).collect(java.util.stream.Collectors.joining(" ")), String.join(" ", never)));
        }
        write("find_loot.tsv", lines);
        check(n[0] + " mobs killed 40 times each; EMI hides something of " + n[1], n[1] == 0);
    }

    /** Pictures of pages, and the elites' own. */
    private static void pages() {
        var ids = client(() -> { var l = new ArrayList<String>(); for (var r : lootPages("")) l.add(r.getCategory().getId() + "\t" + r.getId() + "\t" + (mobOf(r) == null ? "" : BuiltInRegistries.ENTITY_TYPE.getKey(mobOf(r))) + "\t" + r.getOutputs().size()); return l; });
        write("find_pages.tsv", ids);
        long elites = ids.stream().filter(l -> l.contains("elites/")).count();
        boolean whole = net.neoforged.fml.ModList.get().isLoaded("undead_revamp2") && net.neoforged.fml.ModList.get().isLoaded("thaumaturge");  // their loot is made of these mods' things
        check("nine elites have a page: " + elites, elites == 9 || !whole);
        long empty = ids.stream().filter(l -> l.endsWith("\t0")).count();
        check("no page of loot is empty: " + empty, empty == 0);
        var twice = client(() -> { var l = new ArrayList<String>(); for (var r : lootPages("gameplay")) if (String.valueOf(r.getId()).matches(".*(elites/|_ominous|reliquary).*")) {
            var all = r.getOutputs().stream().map(o -> o.getEmiStacks().stream().map(s -> s.getId() + "*" + s.getAmount()).toList().toString()).toList();
            log("  " + r.getId() + " " + all);
            if (new HashSet<>(all).size() < all.size()) l.add(String.valueOf(r.getId())); } return l; });
        log("pages of ours with the same thing twice: " + twice);
        check("no page of loot is listed twice", new HashSet<>(ids).size() == ids.size());
        run(() -> mc.setScreen(new InventoryScreen(mc.player)));
        sleep(1500);
        for (String mob : List.of("minecraft:ender_dragon", "minecraft:wither", "ars_nouveau:wilden_boss", "irons_spellbooks:dead_king", "irons_spellbooks:fire_boss", "throwback:frightener", "throwback:redstone_golem", "cataclysm:the_leviathan", "cataclysm:aptrgangr", "minecraft:hoglin", "minecraft:enderman")) {
            boolean there = client(() -> { var r = lootPages("mob").stream().filter(x -> mobOf(x) != null && BuiltInRegistries.ENTITY_TYPE.getKey(mobOf(x)).toString().equals(mob)).findFirst(); r.ifPresent(EmiApi::displayRecipe); return r.isPresent(); });
            check(mob + " has a page", there || !BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(mob)));
            if (there) { sleep(700); shot("find_page_" + mob.replace(':', '_')); }
        }
        for (String part : List.of("elites/slagback", "dead_king_ominous", "hierophant_reliquary")) {
            boolean there = client(() -> { var r = lootPages("gameplay").stream().filter(x -> String.valueOf(x.getId()).contains(part)).findFirst(); r.ifPresent(EmiApi::displayRecipe); return r.isPresent(); });
            check(part + " has a page", there || !whole);
            if (there) { sleep(700); shot("find_page_" + part.replace('/', '_')); }
        }
        run(() -> mc.setScreen(null));
    }

    // ---------------------------------------------------------------- natural spawns
    private record Entry(EntityType<?> type, MobCategory list) {}
    private static final int ROLLS = 150;
    private static final String[] FLOORS = {"grass_block", "sand", "stone", "deepslate", "gravel", "snow_block", "ice", "mud", "podzol", "mycelium", "moss_block", "oak_leaves", "netherrack", "soul_sand", "crimson_nylium", "warped_nylium", "basalt", "end_stone", "upfall:skygrass_block", "red_sand", "upfall:mist", "sculk", "water", "lava"};

    private static void spawns(BlockPos home) {
        // what the pack holds back on purpose is opened: the world tier, and the bosses some mobs wait for
        String tier = "";
        for (int t = 9; t > 0 && !tier.contains("->"); t--) tier = command("worldtiers set " + t);
        log("world tier: " + tier);
        srv(p -> {
            try {
                var v = Class.forName("net.mcreator.throwback.network.ThrowbackModVariables$MapVariables");
                Object now = v.getMethod("get", net.minecraft.world.level.LevelAccessor.class).invoke(null, p.serverLevel());
                for (String f : List.of("frightenerDefeated", "hellmuncherDefeated", "redstoneGolemDefeated")) v.getField(f).setBoolean(now, true);
                var c = Class.forName("com.github.L_Ender.cataclysm.world.data.CMWorldData");
                Object sea = c.getMethod("get", net.minecraft.world.level.Level.class, net.minecraft.resources.ResourceKey.class).invoke(null, p.serverLevel(), net.minecraft.world.level.Level.OVERWORLD);
                c.getMethod("setLeviathanDefeatedOnce", boolean.class).invoke(sea, true);
            } catch (ReflectiveOperationException x) { log("bosses not set: " + x); }
        });
        srv(p -> p.serverLevel().setDefaultSpawnPos(home.offset(5000, 0, 0), 0));
        // every mob in the spawn lists of the biomes, after all biome modifiers
        var where = new LinkedHashMap<Entry, List<Holder<Biome>>>();
        var problems = new TreeMap<String, String>();
        srv(p -> {
            for (var b : p.server.registryAccess().registryOrThrow(Registries.BIOME).holders().toList()) for (var cat : MobCategory.values()) for (var d : b.value().getMobSettings().getMobs(cat).unwrap())
                where.computeIfAbsent(new Entry(d.type, cat), x -> new ArrayList<>()).add(b);
        });
        log(where.size() + " mobs in spawn lists");
        for (String dim : List.of("minecraft:overworld", "minecraft:the_nether", "minecraft:the_end", "upfall:the_upfall")) {
            var level = server(p -> p.server.getLevel(net.minecraft.resources.ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dim))));
            if (level == null) continue;
            var here = where.entrySet().stream().filter(e -> !problems.containsKey(key(e.getKey())) && e.getValue().stream().anyMatch(b -> dim.equals(dimension(b)))).toList();
            for (int y : dim.endsWith("overworld") ? new int[]{100, 63, 20, -20} : new int[]{dim.endsWith("nether") ? 60 : dim.endsWith("upfall") ? 100 : 90, dim.endsWith("upfall") ? 50 : 30}) {
                BlockPos at = new BlockPos(dim.endsWith("overworld") ? home.getX() + 32 : 304, y, dim.endsWith("overworld") ? 32 + 40 * Math.abs(y % 7) : 304);
                for (boolean roof : new boolean[]{false, true}) {
                    build(level, at, roof);
                    sleep(3000);  // light
                    for (long time : roof ? new long[]{18000} : new long[]{6000, 18000}) {
                        srv(p -> { for (var l : p.server.getAllLevels()) l.setDayTime(time); });
                        sleep(600);
                        for (var e : here) {
                            if (problems.getOrDefault(key(e.getKey()), "").startsWith("ok")) continue;
                            String best = "";
                            var biomes = e.getValue().stream().filter(b -> dim.equals(dimension(b))).toList();
                            for (int i = 0; i < Math.min(3, biomes.size()); i++) {
                                var b = biomes.get(i * (biomes.size() - 1) / Math.max(1, Math.min(3, biomes.size()) - 1));
                                String said = attempt(level, at, b, e.getKey(), dim + " y=" + y + (roof ? " roofed" : time == 6000 ? " day" : " night"));
                                if (rank(said) > rank(best)) best = said;
                                if (said.startsWith("ok")) break;
                            }
                            if (rank(best) > rank(problems.getOrDefault(key(e.getKey()), ""))) problems.put(key(e.getKey()), best);
                        }
                    }
                }
            }
        }
        var lines = new ArrayList<String>();
        lines.add("mob\tlist\town category\tplacement\tbiomes\tresult");
        int broken = 0;
        for (var e : where.entrySet()) {
            String r = problems.getOrDefault(key(e.getKey()), "not tried");
            String waits = WAITS.get(key(e.getKey()).replaceAll("/.*", ""));
            if (!r.startsWith("ok") && waits != null) r = "by design: " + waits;
            if (!r.matches("(ok|by design).*")) { broken++; log("  no spawn: " + key(e.getKey()) + ": " + r); }
            var t = e.getKey().type;
            lines.add(String.join("\t", BuiltInRegistries.ENTITY_TYPE.getKey(t).toString(), e.getKey().list.getName(), t.getCategory().getName(), SpawnPlacements.hasPlacement(t) ? String.valueOf(SpawnPlacements.getHeightmapType(t)) : "none", e.getValue().size() + ": " + e.getValue().stream().limit(4).map(b -> b.unwrapKey().get().location().toString()).toList(), r));
        }
        write("find_spawns.tsv", lines);
        var listed = new HashSet<EntityType<?>>();
        where.keySet().forEach(e -> listed.add(e.type));
        var rest = new ArrayList<String>();
        rest.add("mob\tname\tcategory\tplacement rule\tspawn egg\tin a structure's own list");
        srv(p -> {
            var inside = new HashMap<EntityType<?>, Set<String>>();
            p.server.registryAccess().registryOrThrow(Registries.STRUCTURE).holders().forEach(h -> h.value().spawnOverrides().values().forEach(o -> o.spawns().unwrap().forEach(d -> inside.computeIfAbsent(d.type, x -> new TreeSet<>()).add(h.key().location().toString()))));
            for (var t : BuiltInRegistries.ENTITY_TYPE) if (!listed.contains(t) && isMob(p.serverLevel(), t))
                rest.add(String.join("\t", BuiltInRegistries.ENTITY_TYPE.getKey(t).toString(), t.getDescription().getString(), t.getCategory().getName(), String.valueOf(SpawnPlacements.hasPlacement(t)), String.valueOf(net.minecraft.world.item.SpawnEggItem.byId(t) != null), String.join(" ", inside.getOrDefault(t, Set.of()))));
        });
        write("find_nospawn.tsv", rest);
        log((rest.size() - 1) + " mobs are in no biome's list");
        check(where.size() + " mobs of the spawn lists tried; " + broken + " never came", broken == 0);
    }
    private static boolean isMob(ServerLevel l, EntityType<?> t) { try { return t.create(l) instanceof Mob; } catch (Throwable x) { return false; } }
    private static String key(Entry e) { return BuiltInRegistries.ENTITY_TYPE.getKey(e.type) + "/" + e.list.getName(); }
    private static int rank(String s) { return s.isEmpty() ? 0 : s.startsWith("ok") ? 9 : s.charAt(0) - '0'; }
    private static String dimension(Holder<Biome> b) {
        for (var t : b.tags().toList()) { if (t.location().getPath().equals("is_nether")) return "minecraft:the_nether"; if (t.location().getPath().equals("is_end")) return "minecraft:the_end"; }
        if (b.unwrapKey().get().location().getNamespace().equals("upfall")) return "upfall:the_upfall";
        return "minecraft:overworld";
    }

    /** A field of floors, each five blocks wide, with room above and nothing else. */
    private static void build(ServerLevel level, BlockPos at, boolean roof) {
        srv(p -> {
            for (int cx = 0; cx <= 2; cx++) for (int cz = 0; cz <= 1; cz++) level.setChunkForced((at.getX() >> 4) + cx, (at.getZ() >> 4) + cz, true);
            for (int x = -1; x <= 40; x++) for (int z = -1; z <= 20; z++) for (int y = -7; y <= 9; y++) {
                BlockPos q = at.offset(x, y, z);
                int f = x / 5 + 8 * (z / 5);
                boolean in = x >= 0 && z >= 0 && x < 40 && z < 15, rim = in && (x % 5 == 4 || z % 5 == 4);
                BlockState s;
                if (y == 9 || !in) s = y >= 0 && !roof ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState();
                else if (y >= 0) s = Blocks.AIR.defaultBlockState();
                else if (roof && FLOORS[f].equals("lava")) s = Blocks.STONE.defaultBlockState();  // dark means dark
                else {
                    BlockState floor = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(FLOORS[f])).orElse(Blocks.STONE).defaultBlockState();
                    s = floor.getFluidState().isEmpty() ? y == -1 ? floor : Blocks.STONE.defaultBlockState() : rim || y == -7 ? (FLOORS[f].equals("water") ? Blocks.CLAY : Blocks.STONE).defaultBlockState() : floor;
                }
                level.setBlock(q, s, 2 | 16);
            }
        });
    }

    /** The checks of the game's own spawner, in its order. The first character says how far it got. */
    private static String attempt(ServerLevel level, BlockPos at, Holder<Biome> biome, Entry e, String place) {
        return server(p -> {
            var t = e.type;
            if (t.getCategory() == MobCategory.MISC) return "1 its own category is misc, which never spawns";
            for (int cx = 0; cx <= 2; cx++) for (int cz = 0; cz <= 1; cz++) {
                var c = level.getChunk((at.getX() >> 4) + cx, (at.getZ() >> 4) + cz);
                c.fillBiomesFromNoise((x, y, z, s) -> biome, level.getChunkSource().randomState().sampler());
            }
            var r = level.random;
            int best = 1; String why = "2 no floor fits: " + SpawnPlacements.getPlacementType(t).getClass().getSimpleName();
            for (int f = 0; f < FLOORS.length; f++) {
                boolean wet = FLOORS[f].equals("water") || FLOORS[f].equals("lava");
                for (int dy : wet ? new int[]{-2, -3, -5, -6, 0} : new int[]{0, 5}) {
                    BlockPos q = at.offset(f % 8 * 5 + 2, dy, f / 8 * 5 + 2);
                    if (!SpawnPlacements.isSpawnPositionOk(t, level, q)) continue;
                    if (best < 3) { best = 3; why = "3 its own rule says no everywhere"; }
                    int rule = 0, body = 0;
                    for (int i = 0; i < ROLLS; i++) {
                        if (!SpawnPlacements.checkSpawnRules(t, level, MobSpawnType.NATURAL, q, r)) continue;
                        rule++;
                        if (body > 0) continue;
                        if (!level.noCollision(t.getSpawnAABB(q.getX() + 0.5, q.getY(), q.getZ() + 0.5))) { if (best < 4) { best = 4; why = "4 no room for its body on " + FLOORS[f]; } continue; }
                        try {
                            if (!(t.create(level) instanceof Mob m)) return "4 it is no mob";
                            m.moveTo(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, 0, 0);
                            if (!EventHooks.checkSpawnPosition(m, level, MobSpawnType.NATURAL)) { if (best < 5) { best = 5; why = "5 the mob itself refuses the place on " + FLOORS[f]; } m.discard(); continue; }
                            body++;
                            m.discard();
                        } catch (Throwable x) { return "6 error " + x; }
                    }
                    if (body > 0) return "ok " + rule + " of " + ROLLS + " on " + FLOORS[f] + (dy == 0 ? "" : " " + dy) + ", " + place + ", " + biome.unwrapKey().get().location();
                }
            }
            return why + " (" + place + ")";
        });
    }
}
