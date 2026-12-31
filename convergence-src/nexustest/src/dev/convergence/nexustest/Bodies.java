package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Is a player's body see-through? The same picture in a checkered room and in one with black and white swapped, with and without the body: what of the pattern comes through the body is its transparency. The light that such rooms throw on the body is the same.
 *  In every view, over the shoulder also beside a wall, for another player, for every armor there is, in first person, with and without the shader pack. -part armor: every armor set as well. -part wall: only with a wall behind the player. */
final class Bodies {
    private static final int W = 640;
    private static BlockPos o;
    private static volatile boolean hide;
    private static boolean shaders;

    static void shader(boolean on) {
        run(() -> { try { Iris.getIrisConfig().setShadersEnabled(on); Iris.getIrisConfig().save(); Iris.reload(); } catch (java.io.IOException e) { throw new RuntimeException(e); } });
        sleep(6000); shaders = client(() -> IrisApi.getInstance().isShaderPackInUse());
    }
    /** walls: x offsets of walls beside the player */
    private static void room(Block b, int... walls) {
        srv(p -> {
            var l = p.serverLevel();
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-7, -1, -7), o.offset(7, 8, 7))) {
                int x = q.getX() - o.getX(), y = q.getY() - o.getY(), z = q.getZ() - o.getZ();
                boolean wall = y < 0 || Math.abs(x) == 7 || Math.abs(z) == 7;
                for (int w : walls) wall |= w >= 10 ? z == 9 - w : x == w && y < 4; // 10 and more: behind the player
                l.setBlock(q, wall ? ((x + y + z & 1) == 0 ? b : b == Blocks.WHITE_CONCRETE ? Blocks.BLACK_CONCRETE : Blocks.WHITE_CONCRETE).defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            }
        });
        sleep(shaders ? 2600 : 1300);
    }
    static void view(String v) {
        run(() -> {
            boolean over = v.startsWith("shoulder");
            if (ModList.get().isLoaded("shouldersurfing")) try {
                Class<?> pc = Class.forName("com.github.exopandora.shouldersurfing.api.client.Perspective"), api = Class.forName("com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing");
                Object to = null; String n = over ? "SHOULDER_SURFING" : v.equals("front") ? "THIRD_PERSON_FRONT" : v.equals("back") ? "THIRD_PERSON_BACK" : "FIRST_PERSON";
                for (Object c : pc.getEnumConstants()) if (c.toString().equals(n)) to = c;
                api.getMethod("changePerspective", pc).invoke(api.getMethod("getInstance").invoke(null), to);
                return;
            } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
            mc.options.setCameraType(v.equals("front") ? CameraType.THIRD_PERSON_FRONT : v.equals("first") ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK);
        });
        sleep(1200);
    }
    private static NativeImage pic() { NativeImage[] i = {null}; run(() -> { mc.getToasts().clear(); mc.gui.getChat().clearMessages(false); }); sleep(shaders ? 250 : 120); run(() -> i[0] = Screenshot.takeScreenshot(mc.getMainRenderTarget())); return i[0]; }
    static void save(NativeImage i, String n) { try { i.writeToFile(new File(mc.gameDirectory, "screenshots/" + n + ".png")); } catch (java.io.IOException e) { throw new RuntimeException(e); } }
    private static int far(int a, int b) { return Math.max(Math.abs((a & 255) - (b & 255)), Math.max(Math.abs((a >> 8 & 255) - (b >> 8 & 255)), Math.abs((a >> 16 & 255) - (b >> 16 & 255)))); }

    /** {part of the body that lets more than a fifth through, mean of what comes through, pixels of the body, middle value of what comes through} */
    static double[] through(NativeImage r, NativeImage b, NativeImage r0, NativeImage b0) {
        int w = r.getWidth(), h = r.getHeight() * 5 / 6; // without the hotbar
        boolean[] in = new boolean[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) in[y * w + x] = far(r.getPixelRGBA(x, y), r0.getPixelRGBA(x, y)) > 14 || far(b.getPixelRGBA(x, y), b0.getPixelRGBA(x, y)) > 14;
        int n = 0, bad = 0; double sum = 0; int e = 4; int[] of = new int[101];
        for (int y = e; y < h - e; y++) next: for (int x = e; x < w - e; x++) {
            for (int dy = -e; dy <= e; dy += e) for (int dx = -e; dx <= e; dx += e) if (!in[(y + dy) * w + x + dx]) continue next;
            int all = far(r0.getPixelRGBA(x, y), b0.getPixelRGBA(x, y)); if (all < 60) continue;
            double t = far(r.getPixelRGBA(x, y), b.getPixelRGBA(x, y)) / (double) all; n++; of[(int) (Math.min(1, t) * 100)]++; sum += Math.min(1, t); if (t > 0.2) bad++;
        }
        int m = 0; for (int c = of[0]; c * 2 < n; c += of[++m]);
        return new double[] {n == 0 ? 0 : bad / (double) n, n == 0 ? 0 : sum / n, n, m / 100.0};
    }

    private static void wear(String[] set) { srv(p -> { int i = 0; for (EquipmentSlot s : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) { String id = set[i++]; p.setItemSlot(s, id == null ? ItemStack.EMPTY : item(id, 1)); } }); }

    /** Every armor material with what it has for the four places. */
    private static Map<String, String[]> sets() {
        Map<String, String[]> m = new LinkedHashMap<>();
        for (var i : BuiltInRegistries.ITEM) if (i instanceof ArmorItem a && a.getEquipmentSlot().isArmor() && a.getEquipmentSlot() != EquipmentSlot.BODY) {
            String id = BuiltInRegistries.ITEM.getKey(i).toString(), key = id.split(":")[0] + ":" + a.getMaterial().unwrapKey().map(k -> k.location().getPath()).orElse("?") + " " + i.getClass().getSimpleName().replaceAll("(?i)helmet|chestplate|leggings|boots", "");
            String[] s = m.computeIfAbsent(key, k -> new String[4]); int at = 3 - a.getEquipmentSlot().getIndex(); if (s[at] == null) s[at] = id;
        }
        return m;
    }

    private static final String[] BARE = new String[4], IRON = {"minecraft:iron_helmet", "minecraft:iron_chestplate", "minecraft:iron_leggings", "minecraft:iron_boots"}, NETHERITE = {"minecraft:netherite_helmet", "minecraft:netherite_chestplate", "minecraft:netherite_leggings", "minecraft:netherite_boots"};

    private static final Map<String, Double> ALPHA = new LinkedHashMap<>();
    /** How solid Shoulder Surfing wants the own body right now. */
    private static double alpha() {
        if (!ModList.get().isLoaded("shouldersurfing")) return 1;
        try { Class<?> c = Class.forName("com.github.exopandora.shouldersurfing.client.ShoulderSurfing"); Object i = c.getMethod("getInstance").invoke(null), r = c.getMethod("getCameraEntityRenderer").invoke(i);
            return ((Number) r.getClass().getMethod("getCameraEntityAlpha").invoke(r)).doubleValue(); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }

    /** All looks in one view, before both rooms. The wall is there from the start, so the camera has settled. */
    private static void look(String view, Map<String, String[]> looks, boolean mustBeSolid, int... walls) {
        view(view);
        Map<String, NativeImage> red = new LinkedHashMap<>(), blue = new LinkedHashMap<>();
        for (Block b : new Block[] {Blocks.WHITE_CONCRETE, Blocks.BLACK_CONCRETE}) {
            var into = b == Blocks.WHITE_CONCRETE ? red : blue;
            room(b, walls); hide = true; sleep(shaders ? 1500 : 400); into.put("", pic()); hide = false;
            for (var e : looks.entrySet()) { wear(e.getValue()); sleep(shaders ? 900 : 350); into.put(e.getKey(), pic()); ALPHA.put(e.getKey(), alpha()); }
        }
        List<String> bad = new ArrayList<>(); double worst = 0;
        for (String n : looks.keySet()) {
            double alpha = ALPHA.getOrDefault(n, 1.0); double[] t = through(red.get(n), blue.get(n), red.get(""), blue.get(""));
            String at = (shaders ? "shader " : "plain ") + view + " " + n; boolean ok = t[3] < 0.1 && alpha > 0.999; worst = Math.max(worst, t[3]); // edges that move and the shadow on the floor are in t[0], so the middle value decides
            if (looks.size() < 12 || !ok) { log("THROUGH %-60s %5.1f %% of the body lets light through, %5.1f %% on average, %5.1f %% in the middle, %d pixels, Shoulder Surfing draws it at %.2f".formatted(at, t[0] * 100, t[1] * 100, t[3] * 100, (int) t[2], alpha));
                save(red.get(n), "body_" + at.replaceAll("[^a-z0-9_]+", "_") + "_r"); save(blue.get(n), "body_" + at.replaceAll("[^a-z0-9_]+", "_") + "_b"); }
            if (!ok) bad.add(n + " %.0f%%".formatted(t[3] * 100));
            if (t[2] < 300 && mustBeSolid) log("few pixels of a body: " + at + " " + (int) t[2]);
        }
        if (mustBeSolid) check((shaders ? "shader " : "plain ") + view + ": " + looks.size() + " looks are solid, worst " + "%.1f".formatted(worst * 100) + " %: " + bad, bad.isEmpty());
        red.values().forEach(NativeImage::close); blue.values().forEach(NativeImage::close);
    }

    /** Cosmetic armor over a bare body and over iron. */
    private static void cosmetic() {
        if (!ModList.get().isLoaded("cosmeticarmorreworked")) return;
        String[] ids = {"minecraft:diamond_boots", "minecraft:diamond_leggings", "minecraft:diamond_chestplate", "minecraft:diamond_helmet"};
        for (boolean on : new boolean[] {true, false}) {
            srv(p -> { try { Object m = Class.forName("lain.mods.cos.impl.ModObjects").getField("invMan").get(null); var c = (net.minecraft.world.Container) m.getClass().getMethod("getCosArmorInventory", UUID.class).invoke(m, p.getUUID());
                for (int i = 0; i < 4; i++) c.setItem(i, on ? item(ids[i], 1) : ItemStack.EMPTY); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
            sleep(800); if (!on) return;
            Map<String, String[]> two = new LinkedHashMap<>(); two.put("cosmetic", BARE); two.put("cosmetic over iron", IRON); look("back", two, true);
        }
    }

    /** How much of the checkered pattern shows inside the body: the two rooms are each other's negative, so whatever moves or shines averages out and only the pattern counts. */
    private static double pattern(NativeImage r, NativeImage b, NativeImage r0, NativeImage b0) {
        int w = r.getWidth(), h = r.getHeight() * 5 / 6, e = 6; double top = 0, low = 0, sd = 0, s0 = 0; int n = 0; boolean[] in = new boolean[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) in[y * w + x] = far(r.getPixelRGBA(x, y), r0.getPixelRGBA(x, y)) > 14 && far(b.getPixelRGBA(x, y), b0.getPixelRGBA(x, y)) > 14 || far(r.getPixelRGBA(x, y), b.getPixelRGBA(x, y)) * 2 < far(r0.getPixelRGBA(x, y), b0.getPixelRGBA(x, y));
        for (int y = e; y < h - e; y++) next: for (int x = e; x < w - e; x++) {
            for (int dy = -e; dy <= e; dy += e) for (int dx = -e; dx <= e; dx += e) if (!in[(y + dy) * w + x + dx]) continue next;
            double d = (r.getPixelRGBA(x, y) >> 8 & 255) - (b.getPixelRGBA(x, y) >> 8 & 255), d0 = (r0.getPixelRGBA(x, y) >> 8 & 255) - (b0.getPixelRGBA(x, y) >> 8 & 255); if (Math.abs(d0) < 40) continue;
            n++; top += d * d0; low += d0 * d0; sd += d; s0 += d0;
        }
        return n < 300 ? 1 : (top - sd * s0 / n) / (low - s0 * s0 / n);
    }

    /** The body while it moves: every pose and motion before both rooms, from behind and with a wall at the back. */
    private static void moves() {
        Map<String, Runnable[]> m = new LinkedHashMap<>(); Runnable none = () -> {};
        java.util.function.Function<net.minecraft.world.entity.Pose, Runnable[]> pose = q -> new Runnable[] {() -> { srv(p -> p.setForcedPose(q)); run(() -> mc.player.setForcedPose(q)); }, () -> { srv(p -> p.setForcedPose(null)); run(() -> mc.player.setForcedPose(null)); }};
        java.util.function.Function<String, Runnable[]> use = n -> new Runnable[] {() -> { srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item(n, 1)); p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.ARROW, 9)); }); sleep(400); run(() -> mc.options.keyUse.setDown(true)); sleep(900); }, () -> { run(() -> { mc.options.keyUse.setDown(false); mc.gameMode.releaseUsingItem(mc.player); }); srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); }); sleep(300); }};
        m.put("sneaking", new Runnable[] {() -> run(() -> mc.options.keyShift.setDown(true)), () -> run(() -> mc.options.keyShift.setDown(false))});
        m.put("swimming", pose.apply(net.minecraft.world.entity.Pose.SWIMMING)); m.put("gliding", pose.apply(net.minecraft.world.entity.Pose.FALL_FLYING)); m.put("spinning", pose.apply(net.minecraft.world.entity.Pose.SPIN_ATTACK));
        m.put("bow", use.apply("minecraft:bow")); m.put("shield", use.apply("minecraft:shield")); m.put("eating", use.apply("minecraft:golden_apple"));
        m.put("sword", new Runnable[] {() -> { srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:netherite_sword", 1))); sleep(500); run(() -> mc.options.keyAttack.setDown(true)); run(() -> net.minecraft.client.KeyMapping.click(mc.options.keyAttack.getKey())); sleep(150); }, () -> { run(() -> mc.options.keyAttack.setDown(false)); srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); }); sleep(700); }});
        m.put("riding", new Runnable[] {() -> srv(p -> { var h = net.minecraft.world.entity.EntityType.MINECART.create(p.serverLevel()); h.setNoGravity(true); h.setPos(p.getX(), p.getY(), p.getZ()); p.serverLevel().addFreshEntity(h); p.startRiding(h, true); }), () -> { srv(p -> { var h = p.getVehicle(); p.stopRiding(); if (h != null) h.discard(); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0); }); sleep(400); }});
        wear(IRON);
        for (int wall : new int[] {0, 11}) {
            String at = (shaders ? "shader " : "plain ") + (wall == 0 ? "back" : "wall"); view(wall == 0 ? "back" : "shoulder"); int[] walls = wall == 0 ? new int[0] : new int[] {wall};
            Map<String, NativeImage[]> got = new LinkedHashMap<>(); Map<String, Double> alpha = new LinkedHashMap<>(); int k = 0;
            for (Block b : new Block[] {Blocks.WHITE_CONCRETE, Blocks.BLACK_CONCRETE}) {
                room(b, walls); wear(IRON); sleep(shaders ? 1500 : 500);
                for (var e : m.entrySet()) { e.getValue()[0].run(); sleep(shaders ? 700 : 350); var i = got.computeIfAbsent(e.getKey(), x -> new NativeImage[4]); i[k] = pic(); alpha.merge(e.getKey(), alpha(), Math::min); hide = true; sleep(shaders ? 700 : 250); i[k + 2] = pic(); hide = false; e.getValue()[1].run(); sleep(300); }
                k++;
            }
            List<String> bad = new ArrayList<>();
            for (var e : got.entrySet()) { var i = e.getValue(); double[] t = through(i[0], i[1], i[2], i[3]); double g = pattern(i[0], i[1], i[2], i[3]); boolean ok = Math.abs(g) < 0.05 && alpha.get(e.getKey()) > 0.999 && t[2] > 300; if (!ok) bad.add(e.getKey());
                log("MOVE %-11s %-9s %5.1f %% of the pattern shows, %5.1f %% in the middle, %d pixels, drawn at %.2f".formatted(at, e.getKey(), g * 100, t[3] * 100, (int) t[2], alpha.get(e.getKey()))); save(i[0], "move_" + at.replace(' ', '_') + "_" + e.getKey() + "_r"); save(i[1], "move_" + at.replace(' ', '_') + "_" + e.getKey() + "_b"); for (var x : i) x.close(); }
            check(at + ": the body is solid in " + got.size() + " motions " + bad, bad.isEmpty());
        }
        wear(BARE);
    }

    static void main() throws Exception {
        new File(mc.gameDirectory, "screenshots").mkdirs();
        String part = System.getProperty("nexustest.part", "");
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, (RenderPlayerEvent.Pre e) -> { if (hide) e.setCanceled(true); });
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, (RenderHandEvent e) -> { if (hide) e.setCanceled(true); });
        create(); close();
        srv(p -> { p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.serverLevel().setDayTime(6000); p.getInventory().clearContent(); o = p.blockPosition().above(20); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0); });
        srv(p -> p.serverLevel().setBlock(o.below(), Blocks.WHITE_CONCRETE.defaultBlockState(), 2));
        run(() -> { mc.options.bobView().set(false); mc.options.fovEffectScale().set(0.0); /* armor that makes faster widens the view, and the walls would count as body */ mc.gui.getChat().clearMessages(false); });
        sleep(3000);
        Map<String, String[]> few = new LinkedHashMap<>(); few.put("bare", BARE); few.put("iron", IRON); few.put("netherite", NETHERITE);
        for (String n : new String[] {"irons_spellbooks:netherite_mage", "irons_spellbooks:pyromancer", "ars_nouveau:arcanist"}) {
            String[] s = {n + "_helmet", n + "_chestplate", n + "_leggings", n + "_boots"}; if (n.startsWith("ars")) s = new String[] {n + "_hood", n + "_robes", n + "_leggings", n + "_boots"};
            if (BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse(s[1]))) few.put(n, s);
        }
        Map<String, String[]> all = client(Bodies::sets); log(all.size() + " armor sets: " + all.keySet());
        for (boolean on : ModList.get().isLoaded("iris") && !part.contains("plain") ? part.contains("whole") ? new boolean[] {true} : new boolean[] {false, true} : new boolean[] {false}) {
            shader(on); if (on) check("the shader pack is drawn", shaders);
            if (part.equals("sets")) { look("back", all, true); continue; }
            if (part.contains("moves")) { moves(); continue; }
            if (part.contains("last")) { cosmetic(); continue; }
            if (part.contains("whole")) { // the whole pack: what the other runs did not have
                look("back", few, true); look("shoulder back to a wall 2", few, true, 11); look("first", few, true); if (on) look("back", all, true); cosmetic(); continue;
            }
            if (part.contains("wall")) { // only what the setting changes
                look("back", few, true); look("shoulder back to a wall 2", few, true, 11); look("shoulder back to a wall 3", few, true, 12); look("shoulder back to a wall 4", few, true, 13); continue;
            }
            look("back", few, true); look("front", few, true);
            if (ModList.get().isLoaded("shouldersurfing")) {
                look("shoulder", few, true);
                Map<String, String[]> two = new LinkedHashMap<>(); two.put("bare", BARE); two.put("iron", IRON);
                look("shoulder ", two, true, -1); look("shoulder  ", two, true, 1); look("shoulder   ", two, true, -2, 2);
                look("shoulder back to a wall 2", few, true, 11); look("shoulder back to a wall 3", two, true, 12); look("shoulder back to a wall 4", two, true, 13);
            }
            look("first", few, true);
            if (part.contains("armor")) look("back", all, true);
            // another player, in a mixed armor
            view("first"); wear(BARE);
            run(() -> { var r = new RemotePlayer(mc.level, new GameProfile(UUID.nameUUIDFromBytes(new byte[] {1, 3}), "Onlooker")); r.setId(-77002); r.moveTo(o.getX() + .5, o.getY(), o.getZ() + 3.5, 180, 0); r.yHeadRot = r.yHeadRotO = r.yBodyRot = r.yBodyRotO = 180;
                r.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); r.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD)); mc.level.addEntity(r); });
            NativeImage[] p = new NativeImage[4]; int i = 0;
            for (Block b : new Block[] {Blocks.WHITE_CONCRETE, Blocks.BLACK_CONCRETE}) { room(b); hide = true; sleep(1000); p[i + 2] = pic(); hide = false; sleep(1000); p[i++] = pic(); }
            double[] t = through(p[0], p[1], p[2], p[3]); save(p[0], "body_other_" + on);
            check("another player is solid, shader " + on + ": %.1f %%, %d pixels".formatted(t[0] * 100, (int) t[2]), t[3] < 0.1 && t[2] > 300);
            run(() -> mc.level.removeEntity(-77002, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED));
            // meant to be unseen: that has to stay
            view("back"); srv(q -> q.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20000, 0, false, false))); sleep(800);
            NativeImage none = pic(); hide = true; sleep(800); NativeImage empty = pic(); hide = false; int seen = 0;
            for (int y = 0; y < none.getHeight() * 5 / 6; y++) for (int x = 0; x < none.getWidth(); x++) if (far(none.getPixelRGBA(x, y), empty.getPixelRGBA(x, y)) > 40) seen++;
            save(none, "body_invisible_" + on); check("a player with the invisibility effect stays unseen, " + seen + " pixels differ", seen < 400);
            srv(q -> q.removeAllEffects());
        }
        view("first");
    }
}
