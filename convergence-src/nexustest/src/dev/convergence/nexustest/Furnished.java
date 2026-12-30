package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;

/** Handcrafted: every state, item and painting has its model and picture, storage opens as a Nexus page and is seen by the Storage
 *  Terminal, recipes load, and the names the pack changed are shown. Needs handcrafted, brassterminal, packpolish and convergence. */
final class Furnished {
    private static final String H = "handcrafted";
    private static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped"};
    private static final String[] STORAGE = {"counter", "cupboard", "desk", "drawer", "nightstand", "shelf", "side_table"};
    private static BlockPos o;

    private static void put(int x, int y, int z, String s) { var b = Light.state(s); srv(p -> p.serverLevel().setBlock(o.offset(x, y, z), b, 2 | 16)); }
    private static void look(double x, double y, double z, float yaw, float pitch) {
        srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch); });
        sleep(2500);
    }
    private static void clear() {
        srv(p -> {
            var l = p.serverLevel();
                        for (BlockPos b : BlockPos.betweenClosed(o.offset(-16, 0, -4), o.offset(16, 7, 26))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-16, -1, -4), o.offset(16, -1, 26))) l.setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) if (e instanceof Painting || e instanceof net.minecraft.world.entity.item.ItemEntity) e.discard();
        });
    }

    private static void models() {
        run(() -> {
            var r = RandomSource.create(1);
            var bad = new TreeSet<String>(); var crumbs = new TreeSet<String>(); int states = 0, blocks = 0, items = 0;
            for (Block b : BuiltInRegistries.BLOCK) {
                if (!BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(H)) continue;
                blocks++;
                for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                    states++;
                    if (s.getRenderShape() != net.minecraft.world.level.block.RenderShape.INVISIBLE && broken(mc.getBlockRenderer().getBlockModel(s), s, r)) bad.add(s.toString());
                }
            }
            check(blocks + " blocks in " + states + " states, all with model and texture", states > 1000 && bad.isEmpty());
            bad.stream().limit(20).forEach(s -> log("BAD " + s)); bad.clear();
            for (var i : BuiltInRegistries.ITEM) if (BuiltInRegistries.ITEM.getKey(i).getNamespace().equals(H)) {
                items++;
                var s = new ItemStack(i);
                var m = mc.getItemRenderer().getModel(s, mc.level, null, 0);
                if (unseen(m, null, r)) bad.add(i.toString());
                else if (missing(m.getParticleIcon())) crumbs.add(i.toString()); // only the crumbs of an item that breaks in the hand, which furniture never does
                if (s.getHoverName().getString().contains("handcrafted.")) bad.add(i + " has no name");
            }
            check(items + " items, all with model, texture and name", items > 200 && bad.isEmpty());
            bad.stream().limit(20).forEach(s -> log("BAD " + s)); bad.clear();
            log("NOTE items without a picture for their crumbs: " + crumbs);
            var reg = mc.level.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT); int n = 0;
            for (var v : reg) if (reg.getKey(v).getNamespace().equals(H)) { n++; if (missing(mc.getPaintingTextures().get(v))) bad.add(reg.getKey(v).toString()); }
            check(n + " paintings, all with their picture", n > 20 && bad.isEmpty());
            bad.forEach(s -> log("BAD " + s));
        });
    }
    private static boolean missing(net.minecraft.client.renderer.texture.TextureAtlasSprite s) { return s.contents().name().getPath().equals("missingno"); }
    private static boolean broken(net.minecraft.client.resources.model.BakedModel m, BlockState s, RandomSource r) {
        return unseen(m, s, r) || missing(m.getParticleIcon());
    }
    private static boolean unseen(net.minecraft.client.resources.model.BakedModel m, BlockState s, RandomSource r) {
        if (m == null || m == mc.getModelManager().getMissingModel()) return true;
        for (int d = -1; d < 6; d++) for (var q : m.getQuads(s, d < 0 ? null : Direction.values()[d], r)) if (missing(q.getSprite())) return true;
        return false;
    }

    /** Which pack or mod a picture comes from, so the test says whether Ashen's version is the one on screen. */
    private static void source() {
        String from = client(() -> mc.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath(H, "textures/block/table/table/oak_table.png")).or(() ->
                mc.getResourceManager().listResources("textures/block", x -> x.getNamespace().equals(H) && x.getPath().endsWith(".png")).values().stream().findFirst()).map(x -> x.sourcePackId()).orElse("nothing"));
        log("NOTE Handcrafted's textures come from " + from);
        check("Ashen's version of the textures is on top", !from.contains(H));
    }

    private static void pictures() {
        run(() -> { mc.options.hideGui = true; mc.options.fov().set(60); mc.options.bobView().set(false); mc.getToasts().clear(); });
        String[] row = {"table", "chair[facing=north]", "bench[facing=north]", "dining_bench", "couch[facing=north]", "counter[facing=north]", "cupboard[facing=north]", "desk[facing=north]", "drawer[facing=north]", "nightstand[facing=north]", "side_table[facing=north]"};
        for (int part = 0; part < 2; part++) {
            clear();
            int from = part * 6, to = Math.min(11, from + 6);
            for (int w = from; w < to; w++) for (int k = 0; k < row.length; k++) {
                put(11 - k * 2, w - from, 8 + (w - from) * 2, "minecraft:smooth_stone");
                put(11 - k * 2, w - from, 7 + (w - from) * 2, "handcrafted:" + WOODS[w] + "_" + row[k]);
                put(-11, w - from, 7 + (w - from) * 2, "minecraft:" + WOODS[w] + "_planks");
            }
            look(1, 5, -3, 0, 18);
            shot("furniture_woods_" + (part + 1));
            look(5, 2.2, 2, 0, 14);
            shot("furniture_near_" + (part + 1));
        }
        clear();
        String[] dyes = {"white", "light_gray", "gray", "black", "brown", "red", "orange", "yellow", "lime", "green", "cyan", "light_blue", "blue", "purple", "magenta", "pink"};
        for (int i = 0; i < 16; i++) {
            put(8 - i, 0, 5, "minecraft:" + dyes[i] + "_wool");
            put(8 - i, 1, 6, "minecraft:smooth_stone"); put(8 - i, 1, 5, "handcrafted:oak_chair[facing=north,color=" + dyes[i] + "]");
        }
        look(.5, 1.6, -1.5, 0, 12);
        shot("furniture_cloth");
        clear();
        String[] kitchen = {"spruce_counter[facing=north]", "oven[facing=north,lit=true]", "spruce_counter[facing=north,type=2]", "spruce_cupboard[facing=north]", "spruce_drawer[facing=north]", "bench[facing=north]"};
        for (int x = -5; x <= 5; x++) for (int y = 0; y < 5; y++) put(x, y, 6, "minecraft:spruce_planks");
        for (int i = 0; i < kitchen.length; i++) put(3 - i, 0, 5, "handcrafted:" + kitchen[i]);
        put(2, 2, 5, "handcrafted:kitchen_hood[facing=north]"); put(2, 3, 5, "handcrafted:kitchen_hood_pipe");
        put(3, 2, 5, "handcrafted:spruce_shelf[facing=north]"); put(1, 2, 5, "handcrafted:spruce_shelf[facing=north]");
        put(0, 1, 5, "handcrafted:terracotta_medium_pot"); put(3, 1, 5, "handcrafted:blue_glazed_wide_pot"); put(1, 1, 5, "handcrafted:white_crockery_combo"); put(-1, 1, 5, "handcrafted:berry_jam_jar"); put(4, 0, 5, "minecraft:iron_block"); put(-3, 0, 5, "minecraft:smoker");
        put(-1, 3, 5, "handcrafted:fox_trophy[facing=north]"); put(-2, 3, 5, "handcrafted:goat_trophy[facing=north]"); put(-3, 3, 5, "handcrafted:salmon_trophy[facing=north]"); put(-4, 2, 5, "handcrafted:wolf_trophy[facing=north]"); put(-4, 0, 4, "handcrafted:creeper_trophy[facing=north]");
        look(.5, .8, .5, 0, 5);
        shot("furniture_kitchen");
        look(1.9, .6, 2.2, 0, 14);
        shot("furniture_kitchen_near");
        if (net.neoforged.fml.ModList.get().isLoaded("iris")) {
            Light.shaders(true); look(.5, .8, .5, 0, 5); shot("furniture_kitchen_shader");
            Light.shaders(false); sleep(3000);
        }
        clear();
        String[] stones = {"andesite", "blackstone", "bricks", "calcite", "deepslate", "diorite", "dripstone", "granite", "quartz", "red_sandstone", "sandstone", "stone"};
        for (int i = 0; i < 12; i++) { put(6 - i, 0, 5, "handcrafted:" + stones[i] + "_pillar_trim"); put(6 - i, 1, 5, "minecraft:" + stones[i].replace("dripstone", "dripstone_block").replace("quartz", "quartz_block")); put(6 - i, 2, 5, "handcrafted:" + stones[i] + "_corner_trim"); }
        look(.5, .6, -1.5, 0, 4);
        shot("furniture_trims");
        paintings();
    }

    private static void paintings() {
        clear();
        for (int x = -14; x <= 14; x++) for (int y = 0; y < 8; y++) put(x, y, 6, "minecraft:spruce_planks");
        String bad = server(p -> {
            var l = p.serverLevel(); var reg = l.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT);
            var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(H, "fancy_painting"));
            double x = 13; int y = 0, high = 0; int hung = 0, all = 0; String e = "";
            for (var h : reg.holders().filter(h -> h.key().location().getNamespace().equals(H)).sorted(java.util.Comparator.comparing((net.minecraft.core.Holder.Reference<net.minecraft.world.entity.decoration.PaintingVariant> h) -> -h.value().height()).thenComparing(h -> h.key().location().toString())).toList()) {
                all++;
                int w = h.value().width(), t = h.value().height();
                if (x - w < -14) { x = 13; y += high; high = 0; }
                if (y + t > 8) continue;
                high = Math.max(high, t);
                var q = (Painting) type.create(l);
                q.setVariant(h);
                BlockPos at = o.offset((int) (x - (w - 1) / 2), y + (t - 1) / 2, 5);
                q.setPos(at.getX(), at.getY(), at.getZ());
                var tag = new CompoundTag(); q.save(tag);
                tag.putByte("facing", (byte) Direction.NORTH.get2DDataValue()); tag.putInt("TileX", at.getX()); tag.putInt("TileY", at.getY()); tag.putInt("TileZ", at.getZ());
                q = (Painting) type.create(l); // a new one, as when a world is opened
                q.load(tag);
                if (q.survives() && l.addFreshEntity(q)) hung++; else e += h.key().location() + " ";
                x -= w;
            }
            return hung + " of " + all + (e.isEmpty() ? "" : ", not: " + e);
        });
        check("paintings hang on the wall: " + bad, !bad.contains("not:") && !bad.startsWith("0"));
        look(.5, 2, -7, 0, 0);
        shot("furniture_paintings");
    }

    private static void hand() {
        clear();
        run(() -> mc.options.hideGui = false);
        for (String id : new String[]{"oak_chair", "spruce_counter", "red_cushion", "hammer", "fancy_painting", "oven", "bear_trophy"}) {
            srv(p -> { p.getInventory().clearContent(); p.getInventory().selected = 0; p.getInventory().setItem(0, item("handcrafted:" + id, 1)); });
            look(.5, 0, 0, 0, 10);
            shot("furniture_hand_" + id);
        }
    }

    private static void storage() {
        clear();
        var wrong = new TreeSet<String>();
        for (String w : WOODS) for (String s : STORAGE) {
            put(0, 0, 4, "minecraft:air"); put(0, 0, 4, "handcrafted:" + w + "_" + s);
            String r = server(p -> {
                var l = p.serverLevel(); var at = o.offset(0, 0, 4);
                var h = l.getCapability(Capabilities.ItemHandler.BLOCK, at, null);
                if (h == null) return "nothing can reach into it";
                if (h.getSlots() != 27) return h.getSlots() + " slots";
                if (!h.insertItem(26, new ItemStack(Items.DIRT, 7), false).isEmpty() || h.getStackInSlot(26).getCount() != 7) return "does not take items";
                return l.getBlockState(at).is(net.minecraft.tags.TagKey.create(Registries.BLOCK, ResourceLocation.parse("create:simple_mounted_storage"))) ? "" : "not in Create's list";
            });
            if (!r.isEmpty()) wrong.add(w + "_" + s + ": " + r);
            srv(p -> { if (p.serverLevel().getBlockEntity(o.offset(0, 0, 4)) instanceof net.minecraft.world.Container c) c.clearContent(); });
        }
        check("77 storage pieces hold 27 stacks and other mods reach them", wrong.isEmpty());
        wrong.forEach(s -> log("BAD " + s));
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); });
        for (String s : STORAGE) {
            put(0, 0, 3, "minecraft:air"); put(0, 0, 3, "handcrafted:spruce_" + s);
            look(.5, 0, .5, 0, 25);
            srv(p -> p.serverLevel().getCapability(Capabilities.ItemHandler.BLOCK, o.offset(0, 0, 3), null).insertItem(4, new ItemStack(Items.APPLE, 9), false));
            Terminals.use(o.offset(0, 0, 3));
            check("the " + s + " opens as a Nexus page with its apples", client(() -> nexus() != null && menu().slots.stream().anyMatch(x -> x.getItem().is(Items.APPLE) && x.getItem().getCount() == 9)));
            shot("furniture_open_" + s);
            close();
        }
        srv(p -> { p.getInventory().clearContent(); p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(12)).forEach(e -> e.discard()); });
        // breaking a full one drops what it holds
        srv(p -> p.serverLevel().destroyBlock(o.offset(0, 0, 3), true, p));
        sleep(700);
        check("a broken side table drops itself and its apples", server(p -> {
            var m = new TreeMap<String, Integer>();
            p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(12)).forEach(e -> add(m, e.getItem(), false));
            for (int i = 0; i < 9; i++) add(m, p.getInventory().getItem(i), false);
            log("NOTE dropped " + m);
            return m.getOrDefault("minecraft:apple", 0) == 9 && m.containsKey("handcrafted:spruce_side_table");
        }));
        // hopper into a cupboard, oven beside a terminal
        put(3, 0, 4, "handcrafted:spruce_cupboard"); put(3, 1, 4, "minecraft:hopper");
        srv(p -> ((net.minecraft.world.Container) p.serverLevel().getBlockEntity(o.offset(3, 1, 4))).setItem(0, new ItemStack(Items.COAL, 3)));
        check("a hopper fills the cupboard", until(() -> server(p -> ((net.minecraft.world.Container) p.serverLevel().getBlockEntity(o.offset(3, 0, 4))).countItem(Items.COAL)) == 3, 8000));
        terminal();
        oven();
    }

    private static void terminal() {
        BlockPos t = o.offset(0, 0, 3);
        srv(p -> { p.getInventory().clearContent(); Terminals.block(p, t, "brassterminal:storage_terminal"); });
        put(1, 0, 3, "handcrafted:oak_counter"); put(-1, 0, 3, "handcrafted:oak_shelf"); put(0, 0, 4, "handcrafted:oven"); put(0, 1, 3, "handcrafted:spruce_drawer");
        srv(p -> {
            var l = p.serverLevel();
            l.getCapability(Capabilities.ItemHandler.BLOCK, o.offset(1, 0, 3), null).insertItem(0, new ItemStack(Items.DIAMOND, 5), false);
            l.getCapability(Capabilities.ItemHandler.BLOCK, o.offset(-1, 0, 3), null).insertItem(0, new ItemStack(Items.DIAMOND, 6), false);
            l.getCapability(Capabilities.ItemHandler.BLOCK, o.offset(0, 1, 3), null).insertItem(0, new ItemStack(Items.DIAMOND, 7), false);
            ((net.minecraft.world.Container) l.getBlockEntity(o.offset(0, 0, 4))).setItem(1, new ItemStack(Items.COAL, 2));
        });
        look(.5, 0, .5, 0, 25);
        Terminals.use(t);
        check("the Storage Terminal counts the diamonds of counter, shelf and drawer", Terminals.count("diamond", 18));
        check("it leaves the oven's coal alone", client(() -> { var m = dev.convergence.terminal.TerminalMenu.shownHere; return m != null && m.entries.stream().noneMatch(e -> e.stack().is(Items.COAL)); }));
        shot("furniture_terminal");
        close();
    }

    private static void oven() {
        put(5, 0, 4, "handcrafted:oven[facing=north]");
        srv(p -> {
            var c = (net.minecraft.world.Container) p.serverLevel().getBlockEntity(o.offset(5, 0, 4));
            c.setItem(0, new ItemStack(Items.BEEF, 1)); c.setItem(1, new ItemStack(Items.COAL, 1));
        });
        check("the oven cooks beef", until(() -> server(p -> ((net.minecraft.world.Container) p.serverLevel().getBlockEntity(o.offset(5, 0, 4))).getItem(2).is(Items.COOKED_BEEF)), 15000));
        check("something below can take the steak", server(p -> { var h = p.serverLevel().getCapability(Capabilities.ItemHandler.BLOCK, o.offset(5, 0, 4), Direction.DOWN); return h != null && !h.extractItem(0, 1, true).isEmpty(); }));
    }

    private static void recipes() {
        int[] n = server(p -> {
            var made = new TreeSet<String>(); int k = 0;
            for (var r : p.server.getRecipeManager().getRecipes()) {
                var out = r.value().getResultItem(p.registryAccess());
                if (!out.isEmpty() && BuiltInRegistries.ITEM.getKey(out.getItem()).getNamespace().equals(H)) { k++; made.add(BuiltInRegistries.ITEM.getKey(out.getItem()).toString()); }
            }
            int items = 0; var none = new ArrayList<String>();
            for (var id : BuiltInRegistries.ITEM.keySet()) if (id.getNamespace().equals(H)) { items++; if (!made.contains(id.toString())) none.add(id.toString()); }
            log("NOTE furniture without a recipe: " + none);
            return new int[]{k, items, none.size()};
        });
        check(n[0] + " recipes for " + n[1] + " pieces, none left out", n[0] > 250 && n[2] == 0);
        String s = "minecraft:oak_slab", k = "minecraft:stick";
        check("slabs, sticks and a plank make a dining bench", crafts("handcrafted:oak_dining_bench", s, s, s, k, "minecraft:oak_planks", k, "", "", ""));
        check("two terracotta make plates", crafts("handcrafted:terracotta_plate", "minecraft:terracotta", "minecraft:terracotta", "", "", "", "", "", "", ""));
        if (net.neoforged.fml.ModList.get().isLoaded("thaumaturge")) check("Thaumaturge's table is not a dining bench", crafts("thaumaturge:table_wood", s, s, s, "minecraft:oak_planks", "", "minecraft:oak_planks", "", "", ""));
    }
    private static boolean crafts(String want, String... in) {
        String got = server(p -> {
            var l = new ArrayList<ItemStack>();
            for (String i : in) l.add(i.isEmpty() ? ItemStack.EMPTY : item(i, 1));
            var c = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, l);
            var all = p.server.getRecipeManager().getRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, c, p.level()).stream().map(r -> BuiltInRegistries.ITEM.getKey(r.value().assemble(c, p.registryAccess()).getItem()).toString()).toList();
            return String.join(",", new TreeSet<>(all));
        });
        if (!got.equals(want)) log("NOTE gives " + got);
        return got.equals(want);
    }

    private static void names() {
        String[][] want = {{"throwback:wizard_set_helmet", "Shabby Wizard's Hat"}, {"throwback:wizard_set_chestplate", "Shabby Wizard's Robe"}, {"throwback:wizard_set_leggings", "Shabby Wizard's Leggings"}, {"throwback:wizard_set_boots", "Shabby Wizard's Boots"},
                {"legendary_monsters:void_sword", "Void Greatsword"}, {"throwback:ice_staff", "Ricochet Ice Staff"}, {"throwback:musket", "Bastion Musket"}, {"throwback:blood_gold_repeater", "Blood Gold Repeater"}, {"throwback:extendo_grip", "Extendo Glove"},
                {"throwback:treasure_bag", "Redstone Golem Treasure Bag"}, {"throwback:treasure_bag_frightener", "Frightener Treasure Bag"}, {"throwback:treasure_bag_hellmuncher", "Hellmuncher Treasure Bag"}, {"throwback:seed_bag", "Bag of Random Seeds"},
                {"irons_artifice:cowboy_hat", "Gunslinger's Hat"}, {"oreganized:thermometer", "Lead Thermometer"}, {"oreganized:speedometer", "Electrum Speedometer"}, {"ars_n_spells:blank_scroll", "Blank Spell Scroll"}, {"waystones:blank_scroll", "Blank Waystone Scroll"},
                {"waystones:warp_scroll", "Waystone Warp Scroll"}, {"aeronauticswinds:anemometer", "Kinetic Anemometer"}, {"aeronauticswinds:wind_vane", "Kinetic Wind Vane"}, {"kaleidoscope_cookery:millstone", "Animal Millstone"}, {"kaleidoscope_cookery:straw_block", "Rice Straw Bale"},
                {"betternether:smoker", "Smoker Plant"}, {"ec_ad:amber", "Fossil Amber"}, {"ec_ad:amber_ore", "Fossil Amber Ore"}, {"lendersdelight:raw_brute_deepling_meat", "Raw Deepling Brute Meat"}, {"lendersdelight:raw_warlock_deepling_meat", "Raw Deepling Warlock Meat"},
                {"cgs:axe_iron", "Iron Pneumatic Axe Head"}, {"cgs:hammer_netherite", "Netherite Pneumatic Hammer Head"}, {"handcrafted:oak_chair", "Oak Dining Chair"}, {"handcrafted:dark_oak_table", "Dark Oak Dining Table"}, {"betternether:oak_chair", "Rustic Oak Chair"}};
        int seen = 0; List<String> bad = new ArrayList<>();
        for (String[] w : want) {
            var id = ResourceLocation.parse(w[0]);
            if (!net.neoforged.fml.ModList.get().isLoaded(id.getNamespace())) continue;
            seen++;
            String got = client(() -> net.minecraft.ChatFormatting.stripFormatting(new ItemStack(BuiltInRegistries.ITEM.get(id)).getHoverName().getString()));
            if (!got.equals(w[1])) bad.add(w[0] + " is called " + got);
        }
        check(seen + " of " + want.length + " renamed things show the new name", bad.isEmpty());
        bad.forEach(s -> log("BAD " + s));
    }

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent();
            var l = p.serverLevel(); l.setDayTime(3500); l.setWeatherParameters(24000, 0, false, false);
            var r = l.getGameRules(); r.getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            o = p.blockPosition();
        });
        models(); source(); recipes(); names(); pictures(); hand(); storage();
    }
}
