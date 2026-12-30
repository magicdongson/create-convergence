package dev.convergence.nexustest;

import static dev.convergence.nexustest.Flight.cmd;
import static dev.convergence.nexustest.Flight.hold;
import static dev.convergence.nexustest.NexusTest.*;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** The view over the shoulder: the game starts in first person, F5 reaches it, the camera stays out of walls, and blows, spells, shots, shields and rolls go where the crosshair is although the body looks elsewhere.
 *  Freecam flies from it and gives it back. */
final class OverShoulder {
    private static final int Y = -60;
    private static volatile LivingEntity hit;
    private static final List<Projectile> SHOTS = new java.util.concurrent.CopyOnWriteArrayList<>();

    static void main() throws Exception {
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> { if (e.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer) hit = e.getEntity(); });
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent e) -> { if (!e.getLevel().isClientSide && e.getEntity() instanceof Projectile s) SHOTS.add(s); });
        create();
        close();
        srv(p -> { p.server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true); p.setInvulnerable(true); p.serverLevel().setDayTime(4000); });
        if (System.getProperty("nexustest.part", "").equals("start")) { remembered(); return; }
        check("a new game starts in first person", client(() -> mc.options.getCameraType() == CameraType.FIRST_PERSON) && !on());
        keys();
        List<String> round = new ArrayList<>();
        for (int i = 0; i < 4; i++) { f5(); round.add(view()); }
        check("F5: " + round, round.equals(List.of("THIRD_PERSON_BACK", "THIRD_PERSON_FRONT", "SHOULDER_SURFING", "FIRST_PERSON")));
        stage();
        shot("01_first_person");
        shoulder();
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:iron_sword", 1)); p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD)); });
        look(0, 10); sleep(1500);
        check("in the open the camera is " + away() + " blocks behind", away() > 3.5 && away() < 4.8 && clear());
        if (net.neoforged.fml.ModList.get().isLoaded("iris")) log("a shader pack is drawn: " + client(() -> { try { Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi"); return (Boolean) api.getMethod("isShaderPackInUse").invoke(api.getMethod("getInstance").invoke(null)); } catch (ReflectiveOperationException e) { return false; } }));
        shot("02_open");
        walls();
        blows();
        if (ModList.get().isLoaded("irons_spellbooks")) Spells.cast();
        guns();
        shield();
        roll();
        freecam();
        if (ModList.get().isLoaded("sable")) ship();
        back();
        remembered();
    }

    private static String saved() { try { return Files.readAllLines(FMLPaths.CONFIGDIR.get().resolve("shouldersurfing-client.toml")).stream().filter(l -> l.strip().startsWith("default_perspective")).findFirst().orElse("nothing").strip(); } catch (java.io.IOException e) { return e.toString(); } }
    /** What the mod does when the game starts. */
    private static void start() { run(() -> { try { var c = Class.forName("com.github.exopandora.shouldersurfing.client.ShoulderSurfing"); var o = c.getMethod("getInstance").invoke(null); c.getMethod("init").invoke(o); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); sleep(300); }

    /** The view the player chose with F5 is there at the next start. */
    private static void remembered() {
        check("the first start is in first person, noted as " + saved(), view().equals("FIRST_PERSON") && saved().endsWith("\"FIRST_PERSON\""));
        shoulderAgain(); sleep(500);
        check("F5 to the shoulder is noted as " + saved(), saved().endsWith("\"SHOULDER_SURFING\""));
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON)); start();
        check("the next start is over the shoulder", on());
        f5(); sleep(500); run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); start();
        check("and after F5 back to first person: " + view() + ", " + saved(), view().equals("FIRST_PERSON"));
    }

    // ---- Shoulder Surfing, by its name: it is not in this test's own list of jars ----
    private static Object ss() { try { return Class.forName("com.github.exopandora.shouldersurfing.api.client.ShoulderSurfing").getMethod("getInstance").invoke(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
    private static Object call(Class<?> c, Object o, String name, Object... a) {
        try { for (var m : c.getMethods()) if (m.getName().equals(name) && m.getParameterCount() == a.length) return m.invoke(o, a); throw new RuntimeException("no " + name); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    private static Class<?> api(String n) { try { return Class.forName("com.github.exopandora.shouldersurfing.api.client." + n); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
    static boolean on() { return client(() -> (Boolean) call(api("IShoulderSurfing"), ss(), "isShoulderSurfing")); }
    private static Object cam() { return call(api("IShoulderSurfing"), ss(), "getCamera"); }
    static String view() { return client(() -> String.valueOf(call(api("Perspective"), null, "current"))); }
    private static float yaw() { return client(() -> (Float) call(api("IShoulderSurfingCamera"), cam(), "getYRot")); }
    static void look(float yaw, float pitch) { run(() -> { call(api("IShoulderSurfingCamera"), cam(), "setYRot", yaw); call(api("IShoulderSurfingCamera"), cam(), "setXRot", pitch); }); }
    /** The body looks elsewhere, as after a walk. */
    private static void body(float yaw) { run(() -> { mc.player.setYRot(yaw); mc.player.yRotO = yaw; mc.player.setXRot(0); mc.player.setYBodyRot(yaw); mc.player.setYHeadRot(yaw); }); }
    static void f5() { run(() -> KeyMapping.click(mc.options.keyTogglePerspective.getKey())); sleep(300); }
    private static void shoulder() { for (int i = 0; i < 4 && !on(); i++) f5(); check("the view is over the shoulder", on()); }
    /** A press as the mouse makes it: down, a click, and up again. */
    private static void press(KeyMapping k, int ms) { run(() -> { k.setDown(true); KeyMapping.click(k.getKey()); }); sleep(ms); run(() -> k.setDown(false)); }
    private static double away() { return client(() -> Math.round(mc.gameRenderer.getMainCamera().getPosition().distanceTo(mc.player.getEyePosition(1)) * 100) / 100.0); }
    /** No block where the picture begins, a little before the camera, so nothing is cut open. */
    private static boolean clear() { return client(() -> { var c = mc.gameRenderer.getMainCamera(); return mc.level.noCollision(AABB.ofSize(c.getPosition().add(new Vec3(c.getLookVector()).scale(.05)), .02, .02, .02)); }); }
    private static float off(float a, float b) { return Math.abs(Mth.wrapDegrees(a - b)); }
    private static float served() { return server(p -> p.getYRot()); }

    private static void stage() {
        srv(p -> { for (Entity e : com.google.common.collect.Lists.newArrayList(p.serverLevel().getAllEntities())) if (!(e instanceof net.minecraft.world.entity.player.Player)) e.discard(); for (BlockPos b : BlockPos.betweenClosed(-12, Y, -12, 12, Y + 6, 12)) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); p.teleportTo(p.serverLevel(), .5, Y, .5, 0, 0); });
        sleep(700);
    }

    private static void keys() {
        List<String> bad = new ArrayList<>();
        int n = client(() -> {
            var mine = Arrays.stream(mc.options.keyMappings).filter(k -> k.getName().startsWith("key.shouldersurfing.")).toList();
            for (var k : mine) if (!k.isUnbound()) for (var o : mc.options.keyMappings) if (o != k && !o.isUnbound() && o.getKey().equals(k.getKey()) && o.getKeyModifier() == k.getKeyModifier() && (k.same(o) || o.same(k))) bad.add(k.getName() + " = " + o.getName());
            for (var k : mine) if (!k.isUnbound() && k.getKeyModifier() == KeyModifier.NONE) bad.add(k.getName() + " has no ALT");
            log("keys: " + mine.stream().map(k -> k.getName().substring(20) + "=" + k.getTranslatedKeyMessage().getString()).toList());
            return mine.size();
        });
        check(n + " keys of the view, none taken: " + bad, n == 19 && bad.isEmpty());
    }

    private static void walls() {
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(-6, Y, -2, 6, Y + 4, -2)) p.serverLevel().setBlock(b, Blocks.STONE_BRICKS.defaultBlockState(), 2); });
        look(0, 5); sleep(1500);
        check("with a wall behind: " + away() + " blocks, " + view(), away() < 2.6 && away() > 1 && clear());
        shot("03_wall_behind");
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(1, Y, -6, 1, Y + 4, 6)) p.serverLevel().setBlock(b, Blocks.STONE_BRICKS.defaultBlockState(), 2); for (BlockPos b : BlockPos.betweenClosed(-1, Y, -6, -1, Y + 4, 6)) p.serverLevel().setBlock(b, Blocks.STONE_BRICKS.defaultBlockState(), 2); });
        boolean ok = true; StringBuilder all = new StringBuilder();
        for (int a = 0; a < 360; a += 45) { look(a, a % 90 == 0 ? 20 : -20); sleep(700); all.append(a).append(": ").append(away()).append(clear() ? " " : " IN A BLOCK "); ok &= clear(); if (a == 90) shot("04_passage_side"); if (a == 45) shot("04_passage_corner"); }
        check("in a corner one block wide, all around: " + all, ok);
        look(0, 0); sleep(1000); shot("04_passage");
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(-1, Y + 2, -6, 1, Y + 2, 6)) p.serverLevel().setBlock(b, Blocks.STONE_BRICKS.defaultBlockState(), 2); });
        look(180, 0); sleep(2500);
        log("under a roof two blocks high: " + away() + ", " + view() + ", first person " + client(() -> mc.options.getCameraType().isFirstPerson()));
        check("under a low roof the camera is free", clear());
        shot("05_tunnel");
        stage(); sleep(4500);
        look(0, 10); sleep(1000);
        check("out of it the view is over the shoulder again: " + away(), on() && away() > 3.5);
    }

    private static Mob target(double x, double z) {
        Entity[] m = {null};
        srv(p -> { Mob h = EntityType.HUSK.create(p.serverLevel()); h.moveTo(x, Y, z, 180, 0); h.setNoAi(true); h.setPersistenceRequired(); h.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(500); h.setHealth(500); p.serverLevel().addFreshEntity(h); m[0] = h; });
        sleep(300);
        return (Mob) m[0];
    }

    private static void blows() {
        for (String weapon : List.of("minecraft:iron_sword", "minecraft:mace", "throwback:claymore", "")) {
            if (!weapon.isEmpty() && !BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(weapon))) continue;
            stage();
            Mob front = target(.5, 2.6), side = target(-2.2, .5);
            srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, weapon.isEmpty() ? ItemStack.EMPTY : item(weapon, 1)); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); });
            sleep(1500);
            look(0, 12); body(90); sleep(400); // the body looks at the one beside it, the crosshair is on the one in front
            // the bare hand hits only what is right under the crosshair
            if (weapon.isEmpty()) for (int a = -24; a <= 24; a += 3) { look(a, 12); sleep(150); if (client(() -> mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult h && h.getEntity().getId() == front.getId())) break; }
            hit = null;
            press(mc.options.keyAttack, 100);
            until(() -> hit != null, 2500);
            check((weapon.isEmpty() ? "the bare hand" : weapon) + " hits the one under the crosshair: " + (hit == front ? "in front" : hit == side ? "beside" : "none") + ", the body looks to " + Math.round(served()), hit == front);
            if (weapon.contains("sword")) { sleep(900); look(0, 12); body(90); press(mc.options.keyAttack, 100); sleep(120); shot("06_blow"); }
        }
    }

    /** Loaded only with Iron's Spells. */
    private static final class Spells {
        static void cast() {
            for (String id : List.of("firebolt", "cone_of_cold", "fireball")) {
                stage(); SHOTS.clear();
                var spell = io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", id));
                srv(p -> {
                    var s = item("minecraft:iron_sword", 1);
                    io.redspace.ironsspellbooks.api.spells.ISpellContainer.set(s, io.redspace.ironsspellbooks.api.spells.ISpellContainer.createImbuedContainer(spell, 1, s));
                    p.setItemInHand(InteractionHand.MAIN_HAND, s); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                    var d = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p); d.setMana(500); d.getPlayerCooldowns().clearCooldowns();
                });
                sleep(1500);
                look(0, 0); body(120); sleep(400);
                var k = client(() -> Arrays.stream(mc.options.keyMappings).filter(x -> x.getName().equals("key.irons_spellbooks.spell_quick_cast_1")).findFirst().orElseThrow());
                float[] worst = {0}; int[] seen = {0};
                run(() -> k.setDown(true)); sleep(120); run(() -> k.setDown(false));
                if (id.equals("cone_of_cold")) {
                    for (int i = 1; i <= 6; i++) { look(i * 15, 0); sleep(250); int a = i * 15; if (server(p -> io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p).isCasting())) { seen[0]++; worst[0] = Math.max(worst[0], off(served(), a)); } if (i == 3) shot("07_cast"); }
                    check("a lasting spell follows the crosshair: " + seen[0] + " looks while casting, at most " + worst[0] + " degrees off", seen[0] >= 3 && worst[0] < 12);
                } else {
                    boolean flew = until(() -> !SHOTS.isEmpty(), 4000);
                    float to = flew ? server(p -> { Vec3 v = SHOTS.getFirst().getDeltaMovement(); return (float) Math.toDegrees(Math.atan2(-v.x, v.z)); }) : 999;
                    check(id + " with a key flies to " + Math.round(to) + ", the crosshair is at 0", flew && off(to, 0) < 15);
                }
            }
        }
    }

    private static void guns() {
        for (String gun : List.of("irons_artifice:flintlock", "irons_artifice:musket", "ntgl:powdergun")) {
            if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(gun))) continue;
            stage(); target(.5, 6);
            srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item(gun, 1)); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); });
            sleep(1500);
            look(0, 5); body(120); sleep(300);
            hold(mc.options.keyAttack, true); run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(250);
            float a = served(); shot("08_" + gun.replace(':', '_')); hold(mc.options.keyAttack, false);
            check(gun + ": with the trigger pulled the body looks to " + Math.round(a) + ", the crosshair is at 0", off(a, 0) < 15);
            if (gun.startsWith("ntgl")) { run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK)); sleep(500); shot("08_ntgl_without"); shoulderAgain(); look(0, 5); }
            sleep(500); body(120); hold(mc.options.keyUse, true); run(() -> KeyMapping.click(mc.options.keyUse.getKey())); sleep(500); float b = served(); if (gun.startsWith("ntgl")) shot("08_aiming"); hold(mc.options.keyUse, false);
            check(gun + ": with the use key the body looks to " + Math.round(b), off(b, 0) < 15);
        }
    }

    private static void shield() {
        stage();
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:iron_sword", 1)); p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD)); });
        sleep(1000); look(0, 10); body(150); sleep(300);
        hold(mc.options.keyUse, true); run(() -> KeyMapping.click(mc.options.keyUse.getKey())); sleep(700);
        check("a raised shield faces the crosshair: " + Math.round(served()), server(p -> p.isBlocking()) && off(served(), 0) < 15);
        shot("09_shield");
        hold(mc.options.keyUse, false); sleep(300);
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SNOWBALL, 9)); p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY); });
        look(0, -20); sleep(600); body(150); SHOTS.clear(); press(mc.options.keyUse, 60);
        boolean threw = until(() -> !SHOTS.isEmpty(), 2000);
        float at = threw ? server(p -> { Vec3 v = SHOTS.getFirst().getDeltaMovement(); return (float) Math.toDegrees(Math.atan2(-v.x, v.z)); }) : 999;
        check("a snowball thrown into the air flies to " + Math.round(at) + ", the crosshair is at 0", off(at, 0) < 15);
        look(0, 10);
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW)); p.getInventory().add(new ItemStack(Items.ARROW, 9)); });
        sleep(600); body(150); SHOTS.clear();
        hold(mc.options.keyUse, true); run(() -> KeyMapping.click(mc.options.keyUse.getKey())); sleep(1500); shot("10_bow"); hold(mc.options.keyUse, false);
        boolean flew = until(() -> !SHOTS.isEmpty(), 2000);
        float to = flew ? server(p -> { Vec3 v = SHOTS.getFirst().getDeltaMovement(); return (float) Math.toDegrees(Math.atan2(-v.x, v.z)); }) : 999;
        check("the arrow flies to " + Math.round(to) + ", the crosshair is at 0", off(to, 0) < 15);
    }

    private static void roll() {
        var k = client(() -> Arrays.stream(mc.options.keyMappings).filter(x -> x.getName().equals("keybinds.combat_roll.roll")).findFirst().orElse(null));
        if (k == null) return;
        for (var way : List.of(mc.options.keyUp, mc.options.keyLeft)) {
            stage(); srv(p -> { p.getInventory().clearContent(); p.getFoodData().setFoodLevel(20); });
            look(0, 10); body(0); sleep(4000);
            Vec3 a = server(p -> p.position());
            hold(way, true); sleep(150); run(() -> { k.setDown(true); KeyMapping.click(k.getKey()); }); sleep(100); run(() -> k.setDown(false)); sleep(120);
            if (way == mc.options.keyUp) shot("11_roll");
            sleep(250); hold(way, false); sleep(300);
            Vec3 d = server(p -> p.position()).subtract(a);
            boolean right = way == mc.options.keyUp ? d.z > 2 && Math.abs(d.x) < 1 : d.x > 2 && Math.abs(d.z) < 1;
            check("a roll with " + way.getName() + " goes " + String.format("%.1f %.1f", d.x, d.z), right);
        }
    }

    private static void freecam() {
        stage(); shoulderAgain(); look(30, 10); sleep(500);
        Flight.toggle();
        float before = served();
        check("Freecam is on, the view over the shoulder waits", client(dev.convergence.tetheredcam.Freecam::active) && !on());
        float y0 = client(dev.convergence.tetheredcam.Freecam::yaw);
        run(() -> mc.player.turn(400, 0)); sleep(300);
        check("the mouse turns the free camera by " + off(client(dev.convergence.tetheredcam.Freecam::yaw), y0), off(client(dev.convergence.tetheredcam.Freecam::yaw), y0) > 30);
        check("and not the body: " + off(served(), before), off(served(), before) < 1);
        hold(mc.options.keyDown, true); hold(mc.options.keyJump, true); sleep(800); hold(mc.options.keyDown, false); hold(mc.options.keyJump, false);
        shot("12_freecam");
        Flight.toggle(); sleep(400);
        check("after the flight the view is over the shoulder again", on());
        f5(); check("and F5 goes on to " + view(), view().equals("FIRST_PERSON"));
        Flight.toggle(); Flight.toggle();
        check("from first person it comes back to first person: " + view(), view().equals("FIRST_PERSON"));
    }

    private static void shoulderAgain() { for (int i = 0; i < 4 && !on(); i++) f5(); }

    private static long farSearches() { try (var l = Files.lines(mc.gameDirectory.toPath().resolve("logs/latest.log"), java.nio.charset.StandardCharsets.ISO_8859_1)) { return l.filter(x -> x.contains("abnormally large AABB")).count(); } catch (java.io.IOException x) { return -1; } }

    private static void ship() {
        shoulderAgain();
        cmd("tp @s 0.5 -60 120");
        cmd("fill ~-10 ~ ~-10 ~10 ~1 ~10 oak_planks");
        cmd("fill ~-3 ~2 ~-3 ~3 ~5 ~-3 spruce_planks");
        cmd("tp @s ~ ~2 ~");
        cmd("setblock ~2 ~ ~2 create:white_seat");
        cmd("sable assemble area ~-10 ~-2 ~-10 ~10 ~3 ~10");
        sleep(4000);
        look(0, 12); sleep(1500);
        check("on a ship with its wall behind: " + away() + " blocks", on() && away() < 3.2);
        shot("13_ship_wall");
        look(180, 12); sleep(1200);
        check("on a ship with nothing behind: " + away() + " blocks", away() > 3);
        shot("14_ship");
        // the deck under the crosshair: a click turns the body there, and Sable is not asked for mobs between here and where it keeps its ships
        srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
        StringBuilder turns = new StringBuilder(); boolean right = true;
        for (int a : new int[]{90, 180, 270}) {
            look(a, 28); body(a + 150); sleep(500);
            boolean deck = client(() -> mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult h && Math.abs(h.getBlockPos().getX()) > 1000000);
            press(mc.options.keyUse, 150); float to = served(); turns.append(a).append(deck ? " (deck): " : " (no deck): ").append(Math.round(to)).append(' '); right &= off(to, a) < 40; sleep(400);
        }
        check("a click on the deck turns the body to it: " + turns, right && turns.toString().contains("(deck)"));
        shot("14_ship_deck");
        check("no search over millions of blocks: " + farSearches(), farSearches() == 0);
        while (on()) f5();
        // on a seat of the ship: the views Sable has for that are still there
        boolean sits = server(p -> {
            Vec3 eye = p.getEyePosition(), to = p.position().add(2, .2, 2);
            var h = p.level().clip(new net.minecraft.world.level.ClipContext(eye, eye.add(to.subtract(eye).scale(1.3)), net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
            log("the seat: " + h.getType() + " " + h.getBlockPos() + " " + p.level().getBlockState(h.getBlockPos()));
            if (!(p.level().getBlockState(h.getBlockPos()).getBlock() instanceof com.simibubi.create.content.contraptions.actors.seat.SeatBlock)) return false;
            com.simibubi.create.content.contraptions.actors.seat.SeatBlock.sitDown(p.level(), h.getBlockPos(), p);
            return p.isPassenger();
        });
        check("the player sits on the ship", sits);
        sleep(1500);
        List<String> round = new ArrayList<>();
        for (int i = 0; i < 6; i++) { f5(); sleep(500); round.add(on() ? "SHOULDER" : client(() -> mc.options.getCameraType().name())); if (i == 1) shot("14_seat_ship_view"); if (on()) shot("14_seat_shoulder"); }
        check("F5 on a seat of a ship: " + round, round.equals(List.of("THIRD_PERSON_BACK", "SUB_LEVEL_VIEW", "SUB_LEVEL_VIEW_UNLOCKED", "THIRD_PERSON_FRONT", "SHOULDER", "FIRST_PERSON")));
        for (int i = 0; i < 2; i++) f5();
        srv(Entity::stopRiding); sleep(1500);
        check("up from the seat out of a view of the ship: " + client(() -> mc.options.getCameraType().name()), client(() -> mc.options.getCameraType().ordinal()) <= 2);
        for (int i = 0; i < 6 && client(() -> !mc.options.getCameraType().isFirstPerson()); i++) f5();
    }

    private static void back() {
        stage();
        srv(p -> { p.getInventory().clearContent(); p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:iron_sword", 1)); });
        shoulderAgain(); f5(); sleep(1200);
        check("back in first person: " + view(), view().equals("FIRST_PERSON") && away() < .3);
        run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(200);
        shot("15_first_person_blow");
    }
}
