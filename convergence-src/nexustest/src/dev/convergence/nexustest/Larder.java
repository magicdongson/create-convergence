package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;
import static dev.convergence.nexustest.QuestsMeals.call;
import static dev.convergence.nexustest.QuestsMeals.id;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.irisshaders.iris.Iris;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;

/** Food with a body, food that gets smaller while it is eaten, the settings for both, the optional pack "Convergence Voxel Items", and what all of it costs. Needs --jar mealtime.jar; the pack comes along as config/voxelpack.
 *  -part cost: lists, meals and the cost, needs the machine for itself (SOLO=1). -part crowd: only the cost. -part show: all but the cost. -part sheets: only the lists and the pictures of every food. Pictures food_* have to be looked at. */
final class Larder {
    private static BlockPos o;

    // ---- the mod, by name
    private static Object foods(String v) { try { return Class.forName("dev.convergence.mealtime.Foods").getField(v).get(null); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }
    /** ALL, WORLD or FLAT */
    private static void food(String v) { run(() -> call("Mealtime", null, "setFoods", foods(v))); }
    private static void bites(boolean v) { run(() -> call("Mealtime", null, "setBites", v)); }
    private static BakedModel model(ItemStack s, LivingEntity who) { return mc.getItemRenderer().getModel(s, mc.level, who, 0); }
    private static boolean body(BakedModel m) { return m.getClass().getName().equals("dev.convergence.mealtime.Body"); }
    private static boolean bitten(BakedModel m) { return body(m) && (boolean) call("Body", m, "bitten"); }
    private static int failed() { try { return Class.forName("dev.convergence.mealtime.Body").getField("failed").getInt(null); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }
    private interface Part { void run() throws Exception; }
    /** A part that breaks does not take the others with it. */
    private static void part(String n, Part p) { long t = System.currentTimeMillis(); try { p.run(); } catch (Throwable x) { check(n + " ran through: " + x, false); org.slf4j.LoggerFactory.getLogger("nexustest").error(n, x); key(false); run(() -> mc.setScreen(null)); } log("part " + n + " took " + (System.currentTimeMillis() - t) / 1000 + " s"); }
    private static int faces(BakedModel m) { return m.getQuads(null, null, mc.level.random).size(); }

    // ---- pictures
    private static NativeImage pic() { NativeImage[] i = {null}; run(() -> i[0] = Screenshot.takeScreenshot(mc.getMainRenderTarget())); return i[0]; }
    private static void shot2(String n) { run(() -> { mc.getToasts().clear(); mc.gui.getChat().clearMessages(false); }); sleep(150); var i = pic(); Bodies.save(i, "food_" + n); i.close(); }

    /** Every item given, side by side in slots. */
    private static final class Sheet extends Screen {
        final List<ItemStack> l; final int step;
        Sheet(List<ItemStack> l, int step) { super(Component.literal("sheet")); this.l = l; this.step = step; }
        @Override public void renderBackground(GuiGraphics g, int x, int y, float t) { g.fill(0, 0, width, height, 0xFF8B8B8B); }
        @Override public void render(GuiGraphics g, int mx, int my, float t) {
            super.render(g, mx, my, t); int cols = width / step;
            for (int i = 0; i < l.size(); i++) g.renderItem(l.get(i), i % cols * step + 1, i / cols * step + 1);
        }
        @Override public boolean isPauseScreen() { return false; }
    }
    private static void sheets(String name, List<ItemStack> l) {
        int page = client(() -> mc.getWindow().getGuiScaledWidth() / 18 * (mc.getWindow().getGuiScaledHeight() / 18));
        for (int i = 0; i * page < l.size(); i++) { var part = l.subList(i * page, Math.min(l.size(), (i + 1) * page)); run(() -> mc.setScreen(new Sheet(part, 18))); sleep(900); shot2(name + "_" + i); }
        run(() -> mc.setScreen(null)); sleep(200);
    }

    // ---- the place
    private static void hall() {
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.SURVIVAL); var l = p.serverLevel(); l.setDayTime(5000); o = p.blockPosition().above(30);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-12, -1, -6), o.offset(12, 9, 14))) l.setBlock(b, b.getY() < o.getY() || b.getZ() == o.getZ() + 14 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            p.teleportTo(l, o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0); p.getInventory().clearContent();
        });
        sleep(3000);
    }
    private static void things() { srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(48))) e.discard(); }); sleep(300); }
    private static void frames(List<ItemStack> l, int w, int h) {
        srv(p -> { int i = 0; for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            var f = new ItemFrame(p.serverLevel(), o.offset(w / 2 - x, y, 13), Direction.NORTH); f.setItem(l.get(i++ % l.size()).copy(), false); p.serverLevel().addFreshEntity(f); } });
        sleep(1200);
    }
    private static void dropped(List<ItemStack> l, int n, double near) {
        srv(p -> { for (int i = 0; i < n; i++) { var e = new ItemEntity(p.serverLevel(), o.getX() + .5 + (i % 20 - 9.5) * 0.55, o.getY() + .1, o.getZ() + near + i / 20 * 0.6, l.get(i * 37 % l.size()).copy(), 0, 0, 0); e.setNeverPickUp(); e.setUnlimitedLifetime(); p.serverLevel().addFreshEntity(e); } });
        sleep(1500);
    }
    private static void look(float pitch) { srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, pitch)); sleep(700); }
    private static void hold(ItemStack s) {
        srv(p -> { p.stopUsingItem(); p.removeAllEffects(); p.getFoodData().setFoodLevel(6); p.getFoodData().setSaturation(4); p.getFoodData().setExhaustion(0); p.getInventory().clearContent(); p.getInventory().selected = 0; p.getInventory().setItem(0, s.copyWithCount(Math.min(5, s.getMaxStackSize()))); p.getInventory().setItem(1, item("minecraft:bread", 3)); });
        run(() -> mc.player.getInventory().selected = 0); until(() -> ItemStack.isSameItem(mc.player.getMainHandItem(), s), 3000); sleep(600);
    }
    private static void key(boolean on) { run(() -> mc.options.keyUse.setDown(on)); }
    /** Eats until so much of the time has passed. */
    private static boolean eatTo(float t) {
        key(true); int all = client(() -> mc.player.getMainHandItem().getUseDuration(mc.player));
        return until(() -> mc.player.isUsingItem() && mc.player.getTicksUsingItem() >= all * t, 9000);
    }

    static void main() throws Exception {
        new File(mc.gameDirectory, "screenshots").mkdirs(); String part = System.getProperty("nexustest.part", "");
        if (mc.player == null) create(); close(); hall();
        run(() -> mc.options.bobView().set(false)); Bodies.view("first");
        FrameCost.window(1600, 900);
        List<ItemStack> all = client(QuestsMeals::edibles);
        check("on without a word from the player", client(() -> call("Mealtime", null, "foods").toString().equals("WORLD") && (boolean) call("Mealtime", null, "bites"))); food("ALL");
        check("the eating animations stay off", !client(() -> (boolean) call("Mealtime", null, "on")));
        lists(all);
        food("FLAT"); sheets("slots_flat", all); food("ALL"); sheets("slots_3d", all);
        if (part.equals("sheets")) return;
        if (part.equals("mv")) { part("meals", Larder::meals); part("voxels", Larder::voxels); check("no picture failed", failed() == 0); return; }
        if (part.equals("eat")) { look(8); toTheEnd(); return; }
        if (part.equals("last")) { part("cost", () -> cost(all)); part("meals", Larder::meals); part("world", () -> world(all)); check("no picture failed", failed() == 0); return; }
        if (part.equals("whole")) { part("cost", () -> cost(all)); part("meals", Larder::meals); part("world", () -> world(all)); part("voxels", Larder::voxels); check("no picture failed", failed() == 0); return; }
        if (part.equals("voxels")) { part("voxels", Larder::voxels); check("no picture failed", failed() == 0); return; }
        if (part.equals("crowd")) { part("cost", () -> cost(all)); return; }
        if (part.equals("cost")) { part("meals", Larder::meals); part("cost", () -> cost(all)); check("no picture failed", failed() == 0); return; }
        part("settings", Larder::settings); part("meals", Larder::meals); part("world", () -> world(all)); part("voxels", Larder::voxels); if (!part.equals("show")) part("cost", () -> cost(all));
        check("no picture failed", failed() == 0);
    }

    // ---- which foods have a body
    private static void lists(List<ItemStack> all) {
        Map<String, List<String>> by = new TreeMap<>(); List<String> own = new ArrayList<>(), flat = new ArrayList<>(), full = new ArrayList<>(); int[] sum = new int[4];
        long start = System.nanoTime();
        run(() -> { for (ItemStack s : all) model(s, null); }); double ms = (System.nanoTime() - start) / 1e6;
        for (ItemStack s : all) run(() -> {
            BakedModel m = model(s, null); String id = id(s);
            if (body(m)) { by.computeIfAbsent((String) call("Body", m, "form"), k -> new ArrayList<>()).add(id); int f = faces(m); sum[0] += f; sum[1] = Math.max(sum[1], f); sum[2] += (int) call("Body", m, "seen"); if (!(boolean) call("Body", m, "empties")) full.add(id); for (float t : new float[] {0.1F, 0.35F, 0.7F, 1}) if (faces((BakedModel) call("Body", m, "after", t, false)) == 0) sum[3]++; }
            else (m.isGui3d() || m.isCustomRenderer() ? own : flat).add(id + (m == mc.getModelManager().getMissingModel() ? " MISSING" : ""));
        });
        int n = by.values().stream().mapToInt(List::size).sum();
        by.forEach((k, v) -> log("FORM " + k + " " + v.size() + ": " + String.join(" ", v)));
        log("FOODS " + all.size() + ", with a body " + n + ", with a model of their own " + own.size() + " " + own + ", flat " + flat.size() + " " + flat);
        log("FACES %.0f on average, %d at most, %.0f in a slot; made in %.0f ms, %.2f ms each".formatted(sum[0] / (double) n, sum[1], sum[2] / (double) n, ms, ms / n));
        log("FULL TO THE END " + full.size() + ": " + String.join(" ", full));
        check("every food has a body or a model of its own, or is in the list of what stays flat", flat.stream().allMatch(i -> i.contains("sand_paper") || i.contains("sandpaper")));
        check("every food can be drawn at every stage; " + sum[3] + " stages with nothing left", failed() == 0 && sum[3] == 0);
        // the old picture has to be the same object as before
        ItemStack a = item("minecraft:apple", 1); food("FLAT"); check("off: the game's own model", client(() -> model(a, null) == mc.getItemRenderer().getItemModelShaper().getItemModel(a))); food("ALL");
        check("on again without a restart", client(() -> body(model(a, null))));
    }

    private static void settings() throws Exception {
        Path f = mc.gameDirectory.toPath().resolve("config/mealtime-client.toml");
        food("WORLD"); bites(false); String s = Files.readString(f); check("written down: " + s.replaceAll("(?m)^\\s*#.*$|\\s+", " "), s.contains("food_models = \"WORLD\"") && s.contains("bites = false") && s.contains("enabled = false"));
        ItemStack a = item("minecraft:apple", 1); run(() -> mc.setScreen(new Sheet(List.of(a), 18))); sleep(500); shot2("settings_world_only"); run(() -> mc.setScreen(null));
        food("ALL"); bites(true);
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen(null, mc.options))); sleep(500);
        run(() -> { for (var c : mc.screen.children()) if (c instanceof net.minecraft.client.gui.components.AbstractSelectionList<?> l) l.setScrollAmount(l.getMaxScroll()); }); sleep(400); shot2("settings_options");
        run(() -> mc.setScreen(null)); sleep(300);
    }

    // ---- meals
    /** Apples eaten to the end with both settings. The test world is peaceful, where hunger fills up by itself, so this needs another difficulty: 6 and an apple's 4 are 10. */
    private static void toTheEnd() {
        srv(p -> p.server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true)); boolean same = true; ItemStack apple = item("minecraft:apple", 1);
        for (int k = 0; k < 6; k++) {
            boolean on = k % 2 == 1; bites(on); food(on ? "ALL" : "FLAT"); hold(apple); key(true); boolean done = until(() -> mc.player.getMainHandItem().getCount() == 4, 9000); key(false); run(() -> mc.gameMode.releaseUsingItem(mc.player)); sleep(500);
            int[] got = server(p -> new int[] {p.getMainHandItem().getCount(), p.getFoodData().getFoodLevel(), Math.round(p.getFoodData().getSaturationLevel() * 100)});
            same &= got[0] == 4 && got[1] == 10 && got[2] == 640; check("eaten to the end, bodies and bites " + on + ": " + got[0] + " left, food " + got[1] + ", saturation " + got[2] / 100F, done);
        }
        check("eating gives the same with and without: food 10, saturation 6.4", same);
        srv(p -> p.server.setDifficulty(net.minecraft.world.Difficulty.PEACEFUL, true));
    }
    private static void meals() {
        look(8);
        for (String n : new String[] {"minecraft:apple", "minecraft:cooked_beef", "minecraft:mushroom_stew", "minecraft:honey_bottle", "minecraft:pumpkin_pie", "farmersdelight:hamburger", "farmersdelight:barbecue_stick"}) {
            if (!ModList.get().isLoaded(n.split(":")[0])) continue;
            ItemStack s = item(n, 1); String name = n.replace(':', '_');
            for (String view : new String[] {"first", "front"}) {
                Bodies.view(view); hold(s); shot2("eat_" + name + "_" + view + "_0"); int last = Integer.MAX_VALUE, changes = 0;
                for (float t : new float[] {0.3F, 0.6F, 0.85F}) {
                    boolean there = eatTo(t); boolean b = client(() -> bitten(model(mc.player.getMainHandItem(), mc.player))); var i = pic(); key(false); run(() -> mc.gameMode.releaseUsingItem(mc.player));
                    Bodies.save(i, "food_eat_" + name + "_" + view + "_" + (int) (t * 100)); i.close(); if (there && b) changes++; sleep(500);
                }
                check(n + " gets smaller while it is eaten, " + view, changes == 3);
                check(n + " is whole again after the meal was broken off", client(() -> { var m = model(mc.player.getMainHandItem(), mc.player); return body(m) && !bitten(m); }));
            }
        }
        Bodies.view("first"); ItemStack apple = item("minecraft:apple", 1);
        hold(apple); boolean began = eatTo(0.6F) && client(() -> bitten(model(mc.player.getMainHandItem(), mc.player)));
        check("the stack in a slot stays whole meanwhile", client(() -> { var m = model(mc.player.getMainHandItem(), mc.player); var g = m.applyTransform(net.minecraft.world.item.ItemDisplayContext.GUI, new com.mojang.blaze3d.vertex.PoseStack(), false); return faces(g) == (int) call("Body", model(mc.player.getMainHandItem(), null), "seen"); }));
        run(() -> mc.player.getInventory().selected = 1); sleep(250);
        check("another slot: the bread is whole, the apple too", began && client(() -> !bitten(model(mc.player.getInventory().getItem(1), mc.player)) || mc.player.getTicksUsingItem() < 6 && mc.player.isUsingItem()) && client(() -> !bitten(model(mc.player.getInventory().getItem(0), mc.player))));
        key(false); sleep(300);
        hold(apple); srv(p -> p.setItemInHand(InteractionHand.OFF_HAND, item("minecraft:apple", 5))); sleep(400); eatTo(0.6F);
        check("the same food in the other hand stays whole", client(() -> bitten(model(mc.player.getMainHandItem(), mc.player)) && !bitten(model(mc.player.getOffhandItem(), mc.player))));
        shot2("eat_two_hands"); key(false); srv(p -> p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY)); sleep(300);
        toTheEnd();
        check("the next one is whole", client(() -> { var m = model(mc.player.getMainHandItem(), mc.player); return body(m) && !bitten(m); }));
        // the hands of the eating animations use the same bodies
        run(() -> call("Mealtime", null, "set", true));
        for (String n : new String[] {"minecraft:apple", "minecraft:mushroom_stew", "minecraft:honey_bottle"}) { hold(item(n, 1)); for (float t : new float[] {0.3F, 0.7F}) { eatTo(t); var i = pic(); Bodies.save(i, "food_hands_" + n.substring(10) + "_" + (int) (t * 100)); i.close(); key(false); run(() -> mc.gameMode.releaseUsingItem(mc.player)); sleep(500); } }
        run(() -> call("Mealtime", null, "set", false));
        // another player, as the server tells it: only "is using the main hand"
        srv(p -> p.getInventory().clearContent());
        for (String n : new String[] {"minecraft:apple", "minecraft:mushroom_stew"}) {
            run(() -> { var r = new RemotePlayer(mc.level, new GameProfile(UUID.nameUUIDFromBytes(new byte[] {1, 3}), "Onlooker")); r.setId(-77002); r.moveTo(o.getX() + .5, o.getY(), o.getZ() + 2.6, 160, 0); r.yHeadRot = r.yHeadRotO = r.yBodyRot = r.yBodyRotO = 160; r.setItemInHand(InteractionHand.MAIN_HAND, item(n, 3)); mc.level.addEntity(r); });
            sleep(500); shot2("other_" + n.substring(10) + "_0");
            run(() -> { var r = (RemotePlayer) mc.level.getEntity(-77002); r.getEntityData().set(flags(), (byte) 1); });
            boolean b = until(() -> { var r = (RemotePlayer) mc.level.getEntity(-77002); return r.getTicksUsingItem() > 18 && bitten(model(r.getMainHandItem(), r)); }, 4000); shot2("other_" + n.substring(10) + "_60");
            run(() -> { var r = (RemotePlayer) mc.level.getEntity(-77002); r.getEntityData().set(flags(), (byte) 0); }); sleep(200);
            check("another player's " + n + " gets smaller and is whole again", b && client(() -> { var r = (RemotePlayer) mc.level.getEntity(-77002); return !bitten(model(r.getMainHandItem(), r)); }));
            run(() -> mc.level.removeEntity(-77002, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED));
        }
    }
    @SuppressWarnings("unchecked") private static net.minecraft.network.syncher.EntityDataAccessor<Byte> flags() {
        try { var f = LivingEntity.class.getDeclaredField("DATA_LIVING_ENTITY_FLAGS"); f.setAccessible(true); return (net.minecraft.network.syncher.EntityDataAccessor<Byte>) f.get(null); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }

    // ---- in the world
    private static void shader(boolean on) { run(() -> { try { Iris.getIrisConfig().setShadersEnabled(on); Iris.getIrisConfig().save(); Iris.reload(); } catch (java.io.IOException e) { throw new RuntimeException(e); } }); sleep(6000); }
    private static final String[] SOME = {"throwback:soul_tome", "throwback:tidal_tome", "minecraft:apple", "minecraft:bread", "minecraft:cooked_beef", "minecraft:cookie", "minecraft:pumpkin_pie", "minecraft:mushroom_stew", "minecraft:beetroot_soup", "minecraft:honey_bottle", "minecraft:potion", "minecraft:carrot", "minecraft:melon_slice", "minecraft:sweet_berries",
        "minecraft:cooked_chicken", "minecraft:cooked_cod", "minecraft:golden_apple", "minecraft:chorus_fruit", "farmersdelight:hamburger", "farmersdelight:tomato", "farmersdelight:barbecue_stick", "farmersdelight:vegetable_soup", "farmersdelight:apple_cider", "farmersdelight:cake_slice", "kaleidoscope_cookery:fried_egg", "farmersdelight:roast_chicken"};
    private static List<ItemStack> some() { List<ItemStack> l = new ArrayList<>(); for (String s : SOME) if (BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse(s))) l.add(item(s, 1)); return l; }
    private static void world(List<ItemStack> all) {
        var some = some(); boolean iris = ModList.get().isLoaded("iris");
        for (int k = 0; k < (iris ? 2 : 1); k++) {
            if (iris) shader(k == 1); String on = k == 1 ? "_shader" : "";
            things(); frames(some, 12, 2); look(0); srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + 6.5, 0, 0)); sleep(900); shot2("frames" + on);
            food("FLAT"); sleep(400); shot2("frames_flat" + on); food("ALL");
            things(); dropped(some, some.size() * 2, 2.2); look(28); shot2("dropped" + on);
            things(); look(5);
            for (String n : new String[] {"minecraft:apple", "minecraft:mushroom_stew", "minecraft:honey_bottle", "minecraft:cooked_beef", "minecraft:bread"}) for (String v : new String[] {"first", "front"}) { Bodies.view(v); hold(item(n, 1)); shot2("held_" + n.substring(10) + "_" + v + on); }
            Bodies.view("first");
        }
        if (iris) shader(false);
        if (ModList.get().isLoaded("emi")) {
            srv(p -> { p.getInventory().clearContent(); for (int i = 0; i < 36; i++) p.getInventory().setItem(i, some.get(i % some.size()).copyWithCount(Math.min(3, some.get(i % some.size()).getMaxStackSize()))); }); sleep(500);
            run(() -> { mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); }); sleep(1500); shot2("inventory"); close();
        }
    }

    // ---- the optional pack
    private static void pack(boolean on) {
        run(() -> { var r = mc.getResourcePackRepository(); r.reload(); if (on) r.addPack("file/Convergence Voxel Items"); else r.removePack("file/Convergence Voxel Items"); });
        Object f = client(mc::reloadResourcePacks); ((java.util.concurrent.CompletableFuture<?>) f).join(); sleep(1500);
    }
    private static void voxels() throws Exception {
        Path from = mc.gameDirectory.toPath().resolve("config/voxelpack"); if (!Files.isDirectory(from)) { log("no voxel pack came along"); return; }
        Path to = mc.getResourcePackDirectory().resolve("Convergence Voxel Items");
        try (var w = Files.walk(from)) { for (Path p : w.toList()) { Path t = to.resolve(from.relativize(p).toString()); if (Files.isDirectory(p)) Files.createDirectories(t); else Files.copy(p, t, java.nio.file.StandardCopyOption.REPLACE_EXISTING); } }
        run(() -> mc.getResourcePackRepository().reload());
        check("the pack is offered and off", client(() -> mc.getResourcePackRepository().isAvailable("file/Convergence Voxel Items") && !mc.getResourcePackRepository().getSelectedIds().contains("file/Convergence Voxel Items")));
        List<ItemStack> l = new ArrayList<>(); List<String> flat = new ArrayList<>(); Map<String, List<String>> by = new TreeMap<>();
        run(() -> { for (Item i : BuiltInRegistries.ITEM) { var s = i.getDefaultInstance(); if (s.isEmpty()) continue; var m = model(s, null); if (!body(m) && !m.isGui3d() && !m.isCustomRenderer()) l.add(s); } });
        ItemStack sword = item("minecraft:iron_sword", 1), bow = item("minecraft:bow", 1), clock = item("minecraft:clock", 1);
        check("without it a sword is the game's", !client(() -> body(model(sword, null))));
        List<ItemStack> show = new ArrayList<>(); for (int i = 0; i < l.size(); i++) if (i % Math.max(1, l.size() / 1050) == 0) show.add(l.get(i));
        sheets("voxel_off", show); pack(true);
        run(() -> { for (ItemStack s : l) { var m = model(s, null); if (body(m)) by.computeIfAbsent((String) call("Body", m, "form"), k -> new ArrayList<>()).add(id(s)); else flat.add(id(s)); } });
        log("VOXEL of " + l.size() + " flat items: " + by.entrySet().stream().map(e -> e.getKey() + " " + e.getValue().size()).toList() + ", still flat " + flat.size() + " " + flat.stream().limit(60).toList());
        for (String ns : new String[] {"minecraft", "throwback", "create", "farmersdelight", "irons_spellbooks", "ars_nouveau", "punchy", "mealtime", "tomes"}) log("VOXEL " + ns + " " + by.values().stream().flatMap(List::stream).filter(i -> i.startsWith(ns + ":")).count() + " of " + l.stream().filter(s -> id(s).startsWith(ns + ":")).count());
        check("with it a sword has a body", client(() -> body(model(sword, null))));
        srv(p -> { p.getInventory().clearContent(); p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:bow", 1)); p.getInventory().setItem(5, item("minecraft:arrow", 5)); }); sleep(600);
        BakedModel still = client(() -> model(mc.player.getMainHandItem(), mc.player)); key(true); sleep(1300); BakedModel drawn = client(() -> model(mc.player.getMainHandItem(), mc.player)); shot2("voxel_bow_drawn"); key(false);
        check("a drawn bow still changes its look", still != drawn && body(still) && body(drawn));
        sheets("voxel_on", show);
        for (int k = 0; k < (ModList.get().isLoaded("iris") ? 2 : 1); k++) {
            if (ModList.get().isLoaded("iris")) shader(k == 1); String on = k == 1 ? "_shader" : "";
            for (String n : new String[] {"minecraft:iron_sword", "minecraft:diamond_pickaxe", "minecraft:iron_ingot", "create:wrench", "throwback:soul_tome"}) { if (!ModList.get().isLoaded(n.split(":")[0])) continue; for (String v : new String[] {"first", "front"}) { Bodies.view(v); hold(item(n, 1)); sleep(900); shot2("voxel_held_" + n.replace(':', '_') + "_" + v + on); } }
            Bodies.view("first"); var few = new ArrayList<ItemStack>(); for (String n : new String[] {"minecraft:iron_sword", "minecraft:diamond", "minecraft:iron_ingot", "minecraft:clock", "minecraft:compass", "minecraft:book", "minecraft:string", "minecraft:water_bucket", "minecraft:golden_helmet", "minecraft:oak_door", "minecraft:arrow", "minecraft:music_disc_cat"}) few.add(item(n, 1));
            things(); frames(few, 12, 1); dropped(few, 24, 9); srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + 6.5, 0, 12)); sleep(900); shot2("voxel_world" + on); things(); look(5);
        }
        if (ModList.get().isLoaded("iris")) shader(false);
        pack(false);
        check("off again: the game's own models", client(() -> model(sword, null) == mc.getItemRenderer().getItemModelShaper().getItemModel(sword) && model(clock, null).getClass() != still.getClass()));
        check("food keeps its body", client(() -> body(model(item("minecraft:apple", 1), null))));
    }

    // ---- cost
    private record Cost(double frame, double card) {}
    private static Cost one(String n, String v) { food(v); double g = FrameCost.measure(n + " " + v, 4); return new Cost(FrameCost.median, g); }
    /** Flat, body, flat, body, so that a slow drift of the machine does not count. */
    private static void pair(String n) {
        Cost a = one(n, "FLAT"), b = one(n, "ALL"), c = one(n, "FLAT"), d = one(n, "ALL"); food("ALL");
        log("FOODCOST %-34s flat %6.2f ms, body %6.2f ms, more %+5.2f ms; card %5.2f to %5.2f".formatted(n, (a.frame + c.frame) / 2, (b.frame + d.frame) / 2, (b.frame + d.frame - a.frame - c.frame) / 2, (a.card + c.card) / 2, (b.card + d.card) / 2));
    }
    private static void cost(List<ItemStack> all) {
        run(() -> { mc.options.framerateLimit().set(260); mc.options.enableVsync().set(false); }); FrameCost.hooks(); Bodies.view("first"); srv(p -> p.getInventory().clearContent());
        for (ItemStack s : all) run(() -> model(s, null)); // made before, not during
        boolean iris = ModList.get().isLoaded("iris");
        for (int k = 0; k < (iris ? 2 : 1); k++) {
            if (iris) shader(k == 1); String on = k == 1 ? ", shader" : "";
            things(); look(0); pair("nothing on screen" + on);
            var most = all.subList(0, Math.min(90, all.size())); run(() -> mc.setScreen(new Sheet(most, 18))); pair("90 foods in slots" + on);
            run(() -> mc.setScreen(new Sheet(all, 18))); pair(all.size() + " foods in slots" + on); run(() -> mc.setScreen(null));
            frames(all, 20, 8); srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY() + 2, o.getZ() + .5, 0, 0)); srv(p -> p.setNoGravity(true)); sleep(600); pair("160 foods in frames" + on); shot2("cost_frames_" + k); srv(p -> p.setNoGravity(false)); things();
            dropped(all, 200, 2); look(20); pair("200 foods on the ground" + on); srv(p -> p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(48)).stream().skip(20).forEach(net.minecraft.world.entity.Entity::discard)); sleep(500); pair("20 foods on the ground" + on); things(); dropped(all, 200, 2); look(20); shot2("cost_ground_" + k); things();
        }
        if (iris) shader(false);
        check("measured", true);
    }
}
