package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** The three combined guns and what they are fitted with, the Pyre Sovereign seen from every side, and rockets that go off without a missing texture.
 *  Parts: views, rockets, numbers, fit, effects, carry, recoil; dedicated runs beside a server. */
final class Guns {
    static final String[] GUNS = {"fusillade", "doomspeaker", "horizon"};
    static final Map<Integer, Double> DEALT = new ConcurrentHashMap<>();
    /** particle class -> pictures drawn, of them missing */
    static final Map<String, int[]> DRAWN = new ConcurrentHashMap<>();
    /** Shots of the pack's own guns that this client has seen. */
    static final java.util.concurrent.atomic.AtomicInteger SHOTS = new java.util.concurrent.atomic.AtomicInteger();
    static final Map<Integer, Integer> HITS = new ConcurrentHashMap<>();
    /** Who killed what, by the event: the source's entity and the one the game credits. */
    static final List<String> DEATHS = new java.util.concurrent.CopyOnWriteArrayList<>();
    static final Map<String, String> TYPES = new ConcurrentHashMap<>();
    static final double Y = -60;

    static void main() throws Exception {
        if (System.getProperty("nexustest.part", "").equals("dedicated")) { dedicated(); return; }
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> {
            if (e.getSource().getEntity() instanceof ServerPlayer && !(e.getEntity() instanceof ServerPlayer)) {
                HITS.merge(e.getEntity().getId(), 1, Integer::sum);
                DEALT.merge(e.getEntity().getId(), (double) e.getNewDamage(), Double::sum);
                TYPES.put(e.getSource().typeHolder().getRegisteredName(), e.getSource().getDirectEntity() == null ? "-" : e.getSource().getDirectEntity().getType().toString());
            }
        });
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> { if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) particles(); });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> { if (!e.getEntity().level().isClientSide) DEATHS.add(e.getSource().getEntity() + " " + (e.getSource().getEntity() instanceof ServerPlayer) + (e.getEntity().getKillCredit() instanceof ServerPlayer)); });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> { if (!e.getLevel().isClientSide() && (e.getEntity() instanceof net.minecraft.world.entity.projectile.Projectile || e.getEntity().getClass().getName().contains("nukateam"))) FLEW.add(e.getEntity() + ""); });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent e) -> { if (e.getEntity() instanceof ServerPlayer) CHANGED.merge(e.getSlot() + "", 1, Integer::sum); if (e.getEntity() instanceof ServerPlayer && CHANGED.values().stream().mapToInt(x -> x).sum() < 40) TOLD.add(e.getSlot() + " " + e.getFrom() + e.getFrom().getComponentsPatch() + " -> " + e.getTo() + e.getTo().getComponentsPatch()); });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) -> { if (e.getSource().typeHolder().is(ResourceLocation.parse("combine:strike"))) LEAST.add(e.getOriginalAmount()); });
        try { // counts the shots this client sees
            @SuppressWarnings("unchecked") var hook = (java.util.function.BiConsumer<Object, Object>) (Object) Class.forName("dev.convergence.combine.FusedGun").getField("shot").get(null);
            Class.forName("dev.convergence.combine.FusedGun").getField("shot").set(null, (java.util.function.BiConsumer<Object, Object>) (a, b) -> { SHOTS.incrementAndGet(); hook.accept(a, b); });
        } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
        create();
        close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true);
            p.serverLevel().setDayTime(4000);
            p.getAbilities().invulnerable = true; p.onUpdateAbilities();
        });
        String part = System.getProperty("nexustest.part", "");
        for (String s : new String[]{"views", "rockets", "numbers", "fit", "effects", "carry", "enhance", "recoil"}) if (part.isEmpty() || part.contains(s)) try {
            close();
            switch (s) { case "views" -> views(); case "rockets" -> rockets(); case "numbers" -> numbers(); case "fit" -> fit(); case "effects" -> effects(); case "carry" -> carry(); case "enhance" -> enhance(); default -> recoil(); }
        } catch (RuntimeException x) { x.printStackTrace(); check(s + " runs without an error: " + x, false); }
    }

    // ------------------------------------------------------------ helpers
    static Object get(Object from, Class<?> in, String name) {
        try { Field f = in.getDeclaredField(name); f.setAccessible(true); return f.get(from); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }
    @SuppressWarnings("unchecked")
    static void particles() {
        for (Queue<Particle> q : ((Map<?, Queue<Particle>>) get(mc.particleEngine, net.minecraft.client.particle.ParticleEngine.class, "particles")).values()) for (Particle x : q) if (x instanceof TextureSheetParticle t) {
            var sprite = (TextureAtlasSprite) get(t, TextureSheetParticle.class, "sprite");
            int[] n = DRAWN.computeIfAbsent(t.getClass().getSimpleName(), k -> new int[2]);
            n[0]++;
            if (sprite == null || sprite.contents().name().getPath().equals("missingno")) n[1]++;
        }
    }
    static String drawn() {
        var m = new TreeMap<String, String>();
        DRAWN.forEach((k, v) -> m.put(k, v[0] + (v[1] > 0 ? " (" + v[1] + " MISSING)" : "")));
        return m.toString();
    }
    static int missing() { return DRAWN.values().stream().mapToInt(v -> v[1]).sum(); }
    static void snap(String name) { run(() -> Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), c -> {})); }
    static void clear() { srv(p -> { List<Entity> l = new ArrayList<>(); p.serverLevel().getAllEntities().forEach(e -> { if (e != null && e != p) l.add(e); }); l.forEach(Entity::discard); }); }
    /** Rockets and blasts leave holes, and a foe in a hole can be neither pushed nor pulled. */
    static void mend(int far) {
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(-14, -63, -6, 14, -61, far)) { var w = (b.getY() == -61 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(); if (p.serverLevel().getBlockState(b) != w) p.serverLevel().setBlock(b, w, 2); } });
    }
    static Mob foe(ServerPlayer p, double x, double z, double health) {
        Mob m = EntityType.HUSK.create(p.serverLevel());
        m.moveTo(x, Y, z, 180, 0);
        m.setNoAi(true); m.setPersistenceRequired(); m.setSilent(true);
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health); m.setHealth((float) health);
        m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        p.serverLevel().addFreshEntity(m);
        return m;
    }
    static void hold(ItemStack s) {
        srv(p -> { p.getInventory().clearContent(); p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, s); });
        run(() -> mc.player.getInventory().selected = 0);
        sleep(900);
    }
    static void stand(float yaw, float pitch) { srv(p -> p.teleportTo(p.serverLevel(), .5, Y, .5, yaw, pitch)); sleep(300); }
    static void view(CameraType t) { run(() -> mc.options.setCameraType(t)); sleep(350); }

    // ------------------------------------------------------------ the Pyre Sovereign
    static void views() {
        String id = "combine:pyre_sovereign";
        clear(); stand(0, 5); hold(item(id, 1));
        DRAWN.clear();
        check("the Pyre Sovereign has a model without missing pictures: " + quads(id), quads(id).endsWith(" 0"));
        view(CameraType.FIRST_PERSON); shot("pyre_first");
        view(CameraType.THIRD_PERSON_BACK); shot("pyre_back");
        view(CameraType.THIRD_PERSON_FRONT); shot("pyre_front");
        view(CameraType.FIRST_PERSON);
        srv(p -> {
            var e = new ItemEntity(p.serverLevel(), .5, Y + .3, 2.4, item(id, 1)); e.setNoGravity(true); e.setDeltaMovement(0, 0, 0); e.setNeverPickUp(); p.serverLevel().addFreshEntity(e);
            var f = new net.minecraft.world.entity.decoration.ItemFrame(p.serverLevel(), new BlockPos(2, -59, 3), net.minecraft.core.Direction.NORTH);
            p.serverLevel().setBlockAndUpdate(new BlockPos(2, -59, 4), Blocks.STONE.defaultBlockState()); f.setItem(item(id, 1)); p.serverLevel().addFreshEntity(f);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        });
        stand(-10, 20); sleep(700); shot("pyre_dropped");
        hold(item(id, 1));
        run(() -> mc.setScreen(new InventoryScreen(mc.player))); sleep(900); shot("pyre_inventory"); close();
        clear(); stand(0, 5);
        int[] f = server(p -> new int[]{foe(p, .5, 3.2, 100000).getId(), foe(p, 2.4, 5, 100000).getId()});
        sleep(300);
        for (int i = 0; i < 8; i++) {
            until(() -> mc.player.getAttackStrengthScale(0) >= 1, 3000);
            run(() -> { var t = mc.level.getEntity(f[0]); if (t != null) mc.gameMode.attack(mc.player, t); mc.player.swing(InteractionHand.MAIN_HAND); });
            sleep(120); snap("pyre_swing" + i);
        }
        view(CameraType.THIRD_PERSON_BACK);
        run(() -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
        for (int i = 0; i < 6; i++) { sleep(350); snap("pyre_ability" + i); }
        sleep(800);
        check("nothing around the Pyre Sovereign has a missing picture: " + drawn(), missing() == 0);
        view(CameraType.FIRST_PERSON);
    }
    /** "faces, missing" of a baked item model. */
    static String quads(String id) {
        return client(() -> {
            var m = mc.getItemRenderer().getModel(item(id, 1), mc.level, mc.player, 0);
            int all = 0, bad = 0;
            var r = net.minecraft.util.RandomSource.create(1);
            for (int i = -1; i < 6; i++) for (var q : m.getQuads(null, i < 0 ? null : net.minecraft.core.Direction.from3DDataValue(i), r)) { all++; if (q.getSprite().contents().name().getPath().equals("missingno")) bad++; }
            if (m.getParticleIcon().contents().name().getPath().equals("missingno")) bad++;
            return all + " faces, missing " + bad;
        });
    }

    // ------------------------------------------------------------ rockets
    static final String[] LAUNCHERS = {"cgs:launcher"};
    static void fire(ServerPlayer p) {
        try {
            var mode = Class.forName("com.nukateam.ntgl.common.data.holders.WeaponMode");
            var msg = Class.forName("com.nukateam.ntgl.common.network.message.weapon.C2SMessageShoot");
            Object m = msg.getConstructor(int.class, float.class, float.class, float.class, float.class, InteractionHand.class, mode).newInstance(p.getId(), p.getYRot(), p.getXRot(), 0F, 0F, InteractionHand.MAIN_HAND, mode.getField("PRIMARY").get(null));
            why = why(p); FLEW.clear();
            Class.forName("com.nukateam.ntgl.common.network.ServerPlayHandler").getMethod("handleShoot", msg, LivingEntity.class).invoke(null, m, p);
            if (FLEW.isEmpty()) { log("NUMBERS no rocket left: " + why + " " + CHANGED + " " + TOLD); TOLD.clear(); try { listeners(p); } catch (Exception x) { log("NUMBERS could not ask: " + x); } }
            else log("NUMBERS a rocket left: " + FLEW);
        } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }
    static final List<String> TOLD = new java.util.concurrent.CopyOnWriteArrayList<>();
    static String why = "";
    /** What flew off since the last shot, and how often the library was told that the hand holds something new. */
    static final List<String> FLEW = new java.util.concurrent.CopyOnWriteArrayList<>();
    static final Map<String, Integer> CHANGED = new ConcurrentHashMap<>();
    /** Asks the event of a shot at every step who stopped it. */
    static void listeners(ServerPlayer p) throws ReflectiveOperationException {
        var type = Class.forName("com.nukateam.ntgl.common.event.GunFireEvent$Pre");
        var make = type.getConstructors()[0]; Object[] with = new Object[make.getParameterCount()];
        for (int i = 0; i < with.length; i++) { var c = make.getParameterTypes()[i]; with[i] = c == LivingEntity.class ? p : c == ItemStack.class ? p.getMainHandItem() : c == InteractionHand.class ? InteractionHand.MAIN_HAND : c.getSimpleName().equals("WeaponMode") ? c.getField("PRIMARY").get(null) : null; }
        var e = (net.neoforged.bus.api.Event) make.newInstance(with);
        var lists = Class.forName("net.neoforged.bus.EventBus").getDeclaredMethod("getListenerList", Class.class); lists.setAccessible(true);
        Object list = lists.invoke(NeoForge.EVENT_BUS, type); var get = list.getClass().getMethod("getListeners"); get.setAccessible(true);
        for (var l : (net.neoforged.bus.api.EventListener[]) get.invoke(list)) {
            boolean was = ((net.neoforged.bus.api.ICancellableEvent) e).isCanceled();
            try { l.invoke(e); } catch (RuntimeException x) { log("NUMBERS " + l + " threw " + x); }
            log("NUMBERS   asked " + l + ": canceled " + was + " -> " + ((net.neoforged.bus.api.ICancellableEvent) e).isCanceled());
        }
    }
    /** What makes the gun library refuse a shot without a word. */
    static String why(ServerPlayer p) throws ReflectiveOperationException {
        var keys = Class.forName("com.nukateam.ntgl.common.foundation.init.ModSyncedDataKeys");
        var out = new StringBuilder("creative " + p.isCreative() + " holds " + p.getMainHandItem() + " uses " + p.getUseItem());
        for (String k : new String[]{"getReloadKey", "getEquipKey"}) {
            Object key = keys.getMethod(k, InteractionHand.class).invoke(null, InteractionHand.MAIN_HAND);
            out.append(' ').append(k).append(' ').append(key.getClass().getMethod("getValue", LivingEntity.class).invoke(key, p));
        }
        var dt = Class.forName("com.nukateam.ntgl.common.data.WeaponData");
        Object data = dt.getConstructor(ItemStack.class, LivingEntity.class).newInstance(p.getMainHandItem(), p);
        var mode = Class.forName("com.nukateam.ntgl.common.data.holders.WeaponMode"); dt.getMethod("setWeaponMode", mode).invoke(data, mode.getField("PRIMARY").get(null));
        String u = "com.nukateam.ntgl.common.util.util.";
        for (String m : new String[]{"WeaponStateHelper.hasAmmo", "WeaponStateHelper.getAmmoCount", "WeaponStateHelper.isAmmoIgnored", "WeaponStateHelper.getFireMode", "WeaponModifierHelper.getMultishotAmount", "WeaponModifierHelper.getProjectileAmount", "WeaponModifierHelper.getEquipTime", "WeaponModifierHelper.getAllFuel", "FuelUtils.hasFuel"}) {
            String[] n = m.split("\\."); Object v; try { v = Class.forName(u + n[0]).getMethod(n[1], dt).invoke(null, data); } catch (java.lang.reflect.InvocationTargetException x) { v = x.getCause(); } catch (NoSuchMethodException x) { v = "?"; }
            out.append(' ').append(n[1]).append(' ').append(v);
        }
        var tr = Class.forName("com.nukateam.ntgl.common.util.trackers.ShootTracker"); Object shoot = tr.getMethod("getShootTracker", LivingEntity.class, InteractionHand.class).invoke(null, p, InteractionHand.MAIN_HAND);
        out.append(" cooldown ").append(tr.getMethod("hasCooldown").invoke(shoot)).append(' ').append(tr.getMethod("getRemaining").invoke(shoot));
        out.append(" slowed ").append(p.server.tickRateManager().isFrozen()).append(" at ").append(p.position()).append(" looks ").append(p.getYRot()).append('/').append(p.getXRot());
        return out + " " + p.getMainHandItem().getComponentsPatch();
    }
    static void rockets() {
        for (String id : LAUNCHERS) if (BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id))) {
            log("NUMBERS " + id + " item model: " + quads(id));
            check(id + " has a model without missing pictures", quads(id).endsWith(" 0"));
        }
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE));
        Block[] walls = {Blocks.STONE, Blocks.DIRT, Blocks.GLASS, Blocks.OAK_PLANKS, Blocks.OBSIDIAN};
        for (int far : new int[]{7, 24, 60, 90}) for (Block wall : far == 7 ? walls : new Block[]{Blocks.STONE}) {
            clear();
            srv(p -> { for (BlockPos b : BlockPos.betweenClosed(-7, -60, far, 7, -52, far + 3)) p.serverLevel().setBlockAndUpdate(b, wall.defaultBlockState()); });
            stand(0, far > 50 ? -2 : -6); hold(item("cgs:launcher", 1));
            view(far == 24 ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
            DRAWN.clear();
            String name = wall.builtInRegistryHolder().key().location().getPath() + "_" + far;
            for (int i = 0; i < 3; i++) {
                srv(Guns::fire); log("NUMBERS " + name + " shot " + i + ": " + server(p -> p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, p.getBoundingBox().inflate(120), e -> e.getClass().getName().contains("nukateam")).toString()));
                for (int k = 0; k < (far == 7 ? 8 : far < 90 ? 12 : 18); k++) { sleep(70); if (i == 1) snap("rocket_" + name + "_" + k); }
                sleep(600);
            }
            boolean hole = server(p -> p.serverLevel().getBlockState(new BlockPos(0, -58, far)).isAir());
            log("NUMBERS rocket at " + name + ": " + drawn() + ", hole " + hole);
            check("a rocket at " + name + " has no missing picture: " + missing(), missing() == 0 && !DRAWN.isEmpty());
            int big = DRAWN.getOrDefault("HugeExplosionParticle", new int[1])[0];
            check("a rocket at " + name + " goes off as big as its blast: " + big, big > 150);
        }
        for (String[] g : new String[][]{{"cgs:launcher", "ntgl:semi"}, {"cgs:shotgun", "ntgl:semi"}, {"cgs:nailgun", "ntgl:auto"}}) {
            hold(item(g[0], 1)); String starts = server(p -> { try { return why(p).replaceAll(".*getFireMode (\\S+) .*", "$1"); } catch (ReflectiveOperationException x) { return x + ""; } });
            check(g[0] + " starts in the mode its author put first: " + starts, starts.equals(g[1]));
        }
        hold(item("cgs:launcher", 1)); sleep(1500);
        srv(p -> { try { // a full magazine
            var dt = Class.forName("com.nukateam.ntgl.common.data.WeaponData"); Object data = dt.getConstructor(ItemStack.class, LivingEntity.class).newInstance(p.getMainHandItem(), p);
            var mode = Class.forName("com.nukateam.ntgl.common.data.holders.WeaponMode"); dt.getMethod("setWeaponMode", mode).invoke(data, mode.getField("PRIMARY").get(null));
            Class.forName("com.nukateam.ntgl.common.util.util.WeaponStateHelper").getMethod("setMaxAmmo", dt).invoke(null, data);
        } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }); sleep(1500);
        for (boolean use : new boolean[]{false, true}) { // and as a player does it
            FLEW.clear(); int[] got = new int[1];
            java.util.function.Consumer<net.neoforged.bus.api.Event> asked = e -> { if (e.getClass().getName().endsWith("GunFireEvent$Pre")) got[0]++; };
            try { @SuppressWarnings("unchecked") var type = (Class<net.neoforged.bus.api.Event>) Class.forName("com.nukateam.ntgl.common.event.GunFireEvent$Pre"); NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, true, type, asked); } catch (ClassNotFoundException x) { throw new RuntimeException(x); }
            var key = use ? mc.options.keyUse : mc.options.keyAttack;
            run(() -> { key.setDown(true); net.minecraft.client.KeyMapping.click(key.getKey()); }); sleep(120); run(() -> key.setDown(false)); sleep(1200);
            log("NUMBERS real " + (use ? "use" : "attack") + " button: the shot event came " + got[0] + " times, flew " + FLEW);
            if (!use) check("a loaded launcher fires one rocket for a click of the attack button: " + FLEW.size(), FLEW.size() == 1);
            NeoForge.EVENT_BUS.unregister(asked);
        }
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(-7, -60, 5, 7, -51, 94)) p.serverLevel().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState()); });
        mend(104);
        clear(); stand(0, 0); hold(item("cgs:launcher", 1)); view(CameraType.FIRST_PERSON);
        srv(p -> foe(p, .5, 12, 100000)); sleep(300); DRAWN.clear(); DEALT.clear(); TYPES.clear();
        srv(Guns::fire); sleep(200); snap("rocket_foe_0"); sleep(150); snap("rocket_foe_1"); sleep(900);
        log("NUMBERS rocket at a foe: " + drawn() + " dealt " + DEALT + " " + TYPES);
        check("a rocket at a foe has no missing picture", missing() == 0);
        check("a rocket's damage counts for its shooter: " + DEALT, DEALT.values().stream().mapToDouble(x -> x).sum() > 0);
        mend(20);
        srv(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL));
        srv(p -> { p.getAbilities().invulnerable = true; p.onUpdateAbilities(); });
    }

    // ------------------------------------------------------------ damage a second
    static void trigger(boolean down) { run(() -> { mc.options.keyUse.setDown(down); if (down) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); }); }
    /** Fires two whole rounds of heat and cooling at one foe. Returns {burst, sustained}. */
    static double[] shoot(ItemStack gun, String name) {
        clear(); stand(0, 0); hold(gun);
        srv(p -> foe(p, .5, 9, 1000000)); sleep(400);
        DEALT.clear();
        long t0 = server(p -> p.level().getGameTime());
        trigger(true);
        sleep(1300); snap("fire_" + name);
        until(() -> mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem().getItem()), 30000);
        sleep(150);
        long hot = server(p -> p.level().getGameTime());
        double burst = DEALT.values().stream().mapToDouble(x -> x).sum() / ((hot - t0) / 20.0);
        until(() -> !mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem().getItem()), 9000);
        long end = server(p -> p.level().getGameTime());
        double steady = DEALT.values().stream().mapToDouble(x -> x).sum() / ((end - t0) / 20.0);
        trigger(false);
        run(() -> mc.gameMode.releaseUsingItem(mc.player));
        log(String.format(java.util.Locale.ROOT, "NUMBERS %s: %.1f a second while it fires, %.1f with cooling, hot after %d ticks", name, burst, steady, hot - t0));
        return new double[]{burst, steady};
    }
    /** The strongest sets by tools/gun_table.py. */
    static final List<List<String>> BEST = List.of(List.of("irons_artifice:overcharged_powder_modifier", "irons_artifice:enchanted_bullet_modifier", "cgs:shotgun_spread_barrel"),
            List.of("irons_artifice:overcharged_powder_modifier", "irons_artifice:hair_trigger_modifier", "cgs:gatling_drum", "irons_artifice:gun_oil_modifier"),
            List.of("irons_artifice:overcharged_powder_modifier", "irons_artifice:hair_trigger_modifier", "cgs:gatling_drum", "irons_artifice:gun_oil_modifier"));
    static ItemStack fitted(String gun, List<String> with) {
        ItemStack s = item("combine:" + gun, 1);
        if (!with.isEmpty()) s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(with.stream().map(i -> item(i, 1)).toList()));
        return s;
    }
    static void numbers() {
        view(CameraType.FIRST_PERSON);
        double[] bare = new double[3], full = new double[3];
        for (int i = 0; i < 3; i++) {
            bare[i] = shoot(fitted(GUNS[i], List.of()), GUNS[i])[1];
            full[i] = shoot(fitted(GUNS[i], BEST.get(i)), GUNS[i] + "_full")[1];
            check(GUNS[i] + " gains from its modifiers, not too much: " + bare[i] + " -> " + full[i], full[i] > bare[i] * 1.1 && full[i] < bare[i] * 1.55);
            if (i > 0) check(GUNS[i] + " bare " + bare[i] + " still beats a full " + GUNS[i - 1] + " " + full[i - 1], bare[i] > full[i - 1]);
        }
        // nothing beyond the rules: the same modifier in every slot counts once
        double twice = shoot(fitted("fusillade", List.of(BEST.get(0).get(0), BEST.get(0).get(0), BEST.get(0).get(0))), "fusillade_thrice")[1], once = shoot(fitted("fusillade", List.of(BEST.get(0).get(0))), "fusillade_once")[1];
        check("three of the same count once: " + once + ", " + twice, Math.abs(twice / once - 1) < 0.12);
    }

    // ------------------------------------------------------------ the slots
    static com.google.gson.JsonObject rules() {
        try (var in = new java.io.InputStreamReader(net.neoforged.fml.ModList.get().getModFileById("combine").getFile().findResource("gun_modifiers.json").toUri().toURL().openStream(), java.nio.charset.StandardCharsets.UTF_8)) {
            return com.google.gson.JsonParser.parseReader(in).getAsJsonObject();
        } catch (java.io.IOException x) { throw new RuntimeException(x); }
    }
    static boolean menuOpens() {
        run(() -> { try { var m = Class.forName("io.redspace.irons_artifice.client.InputHandler").getDeclaredMethod("tryOpenModifierMenu", net.minecraft.client.player.LocalPlayer.class); m.setAccessible(true); m.invoke(null, mc.player); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        return until(() -> mc.screen != null && mc.player.containerMenu.getClass().getSimpleName().equals("GunModifierMenu"), 4000);
    }
    static void slotClick(int slot, int button, ClickType t) { run(() -> mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, slot, button, t, mc.player)); sleep(120); }
    static int inGun() { return server(p -> { var c = p.getInventory().getItem(0).get(DataComponents.CONTAINER); return c == null ? 0 : (int) c.nonEmptyStream().count(); }); }
    /** Everything the player has, also inside the gun and at the cursor. */
    static int have(String id) {
        return server(p -> {
            int n = p.containerMenu.getCarried().is(item(id, 1).getItem()) ? p.containerMenu.getCarried().getCount() : 0;
            for (ItemStack s : p.getInventory().items) { if (s.is(item(id, 1).getItem())) n += s.getCount(); var c = s.get(DataComponents.CONTAINER); if (c != null) for (ItemStack i : c.nonEmptyItems()) if (i.is(item(id, 1).getItem())) n += i.getCount(); }
            for (Entity e : p.serverLevel().getAllEntities()) if (e instanceof ItemEntity i && i.getItem().is(item(id, 1).getItem())) n += i.getItem().getCount();
            return n;
        });
    }
    static void fit() {
        clear(); stand(0, 0);
        var rules = rules();
        List<String> none = new ArrayList<>();
        for (var e : rules.getAsJsonArray("modifiers")) { String id = e.getAsJsonObject().get("id").getAsString(); if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id))) none.add(id); }
        check("every modifier in the table exists: " + none, none.isEmpty());
        String powder = "irons_artifice:overcharged_powder_modifier", seek = "irons_artifice:seeking_powder_modifier", oil = "irons_artifice:gun_oil_modifier";
        for (String g : GUNS) {
            hold(item("combine:" + g, 1));
            int slots = rules.getAsJsonObject("guns").getAsJsonObject(g).get("slots").getAsInt();
            check(g + " opens the modifier menu", menuOpens());
            int n = client(() -> mc.player.containerMenu.slots.size() - 36);
            check(g + " has " + n + " slots", n == slots);
            StringBuilder wrong = new StringBuilder();
            for (var e : BuiltInRegistries.ITEM.stream().filter(i -> { var k = BuiltInRegistries.ITEM.getKey(i); return k.getNamespace().equals("irons_artifice") || k.getNamespace().equals("cgs"); }).toList()) {
                String id = BuiltInRegistries.ITEM.getKey(e).toString();
                boolean want = false;
                for (var m : rules.getAsJsonArray("modifiers")) if (m.getAsJsonObject().get("id").getAsString().equals(id)) for (var x : m.getAsJsonObject().getAsJsonArray("guns")) want |= x.getAsString().equals(g);
                boolean may = server(p -> p.containerMenu.slots.get(0).mayPlace(new ItemStack(e)));
                if (may != want) wrong.append(' ').append(id);
            }
            check(g + " takes exactly what the table says, wrong:" + wrong, wrong.isEmpty());
            // the slots of a player: 9..35 main, then the bar; slot "n" is the first of the main ones
            srv(p -> { p.getInventory().setItem(9, item(powder, 1)); p.getInventory().setItem(10, item(powder, 1)); p.getInventory().setItem(11, item(oil, 1)); p.getInventory().setItem(12, item("minecraft:stone", 1)); });
            sleep(200);
            slotClick(n, 0, ClickType.QUICK_MOVE); slotClick(n + 1, 0, ClickType.QUICK_MOVE); slotClick(n + 2, 0, ClickType.QUICK_MOVE); slotClick(n + 3, 0, ClickType.QUICK_MOVE);
            sleep(200);
            check(g + " holds one of each kind: " + inGun(), inGun() == 2);
            shot("menu_" + g);
            // the gun itself leaves its place while its menu is open
            slotClick(n + 27, 0, ClickType.PICKUP); slotClick(0, 0, ClickType.PICKUP); slotClick(n + 9, 0, ClickType.PICKUP);
            sleep(400);
            check(g + " taken away while open copies nothing: " + have(powder) + " and " + have(oil), have(powder) == 2 && have(oil) == 1 && have("combine:" + g) == 1);
            close(); sleep(200);
            check(g + " closed: still all there: " + have(powder) + " " + have(oil) + " " + have("combine:" + g), have(powder) == 2 && have(oil) == 1 && have("combine:" + g) == 1);
            // dropped and picked up again; and the modifiers come out again
            hold(fitted(g, List.of(powder, oil)));
            srv(p -> { p.drop(true); }); sleep(300);
            srv(p -> { for (Entity e : p.serverLevel().getAllEntities()) if (e instanceof ItemEntity i) { i.setNoPickUpDelay(); i.teleportTo(p.getX(), p.getY(), p.getZ()); } });
            until(() -> server(p -> p.getInventory().getItem(0).is(item("combine:" + g, 1).getItem())), 4000);
            sleep(400);
            check(g + " keeps them when dropped: " + inGun(), inGun() == 2);
            check(g + " opens again", menuOpens());
            slotClick(0, 0, ClickType.QUICK_MOVE); slotClick(1, 0, ClickType.QUICK_MOVE); sleep(200);
            check(g + " gives them back: " + inGun() + ", " + have(powder) + ", " + have(oil), inGun() == 0 && have(powder) == 1 && have(oil) == 1);
            close();
        }
        hold(fitted("horizon", List.of(powder, "irons_artifice:hair_trigger_modifier", "cgs:gatling_drum", "irons_artifice:voltaic_core_modifier", "irons_artifice:incendiary_tip_modifier")));
        srv(p -> p.getInventory().setItem(20, item("cgs:gatling_drum", 1))); sleep(400);
        for (String s : new String[]{"horizon", "gatling_drum"}) {
            List<String> l = client(() -> { for (ItemStack i : mc.player.getInventory().items) if (BuiltInRegistries.ITEM.getKey(i.getItem()).getPath().equals(s)) return i.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(net.minecraft.network.chat.Component::getString).toList(); return List.<String>of(); });
            log("tooltip " + l);
            check(s + " says what it does", l.stream().anyMatch(x -> x.contains("40% more shots")) && l.stream().noneMatch(x -> x.contains("combine.")));
        }
        run(() -> mc.setScreen(new InventoryScreen(mc.player))); sleep(500);
        double[] at = client(() -> { var i = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.screen; var s = i.getMenu().slots.stream().filter(x -> x.getItem().is(item("combine:horizon", 1).getItem())).findFirst().orElseThrow(); return new double[]{i.getGuiLeft() + s.x + 8, i.getGuiTop() + s.y + 8}; });
        hover(at[0], at[1]); sleep(500); shot("tooltip_horizon"); close();
    }

    // ------------------------------------------------------------ what each one does
    static void effects() {
        view(CameraType.FIRST_PERSON); mend(20);
        record Try(String gun, String with, String what, java.util.function.Predicate<ServerPlayer> ok) {}
        Mob[] m = new Mob[3];
        int[] most = new int[1]; boolean[] seen = new boolean[1];
        List<Try> all = List.of(
                new Try("fusillade", "irons_artifice:incendiary_tip_modifier", "sets on fire", p -> m[0].isOnFire()),
                new Try("fusillade", "irons_artifice:frozen_jacket_modifier", "chills", p -> m[0].getTicksFrozen() > 0),
                new Try("fusillade", "irons_artifice:venom_capsule_modifier", "poisons", p -> m[0].hasEffect(net.minecraft.world.effect.MobEffects.POISON)),
                new Try("fusillade", "irons_artifice:steel_core_modifier", "goes through", p -> DEALT.containsKey(m[1].getId())),
                new Try("fusillade", "irons_artifice:voltaic_core_modifier", "jumps", p -> DEALT.containsKey(m[2].getId())),
                new Try("doomspeaker", "irons_artifice:blackpowder_charge_modifier", "explodes", p -> HITS.getOrDefault(m[2].getId(), 0) >= 3),
                new Try("fusillade", "irons_artifice:lead_core_modifier", "pushes", p -> m[0].getZ() > 6.8),
                new Try("doomspeaker", "irons_artifice:singularity_charge_modifier", "pulls", p -> m[2].getX() < 1.55),
                new Try("fusillade", "irons_artifice:trick_bullet_modifier", "bounces", p -> DEALT.containsKey(m[1].getId())));
        for (Try t : all) for (boolean on : new boolean[]{false, true}) {
            clear(); stand(0, 4); hold(fitted(t.gun, on ? List.of(t.with) : List.of()));
            boolean bounce = t.what.equals("bounces");
            srv(p -> {
                BlockPos.betweenClosed(-6, -60, 8, 6, -56, 8).forEach(b -> p.serverLevel().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState()));
                for (int i = 0; i < 3; i++) {
                    // 140: from 150 health on a foe counts as big and cannot be pulled. 4.9: out of the way of a scatter blast, within the five blocks of a jump
                    m[i] = foe(p, i == 2 ? t.what.equals("jumps") ? 4.9 : 2.2 : .5, i == 1 ? 7.6 : i == 2 ? 6.4 : 6, t.what.equals("pulls") ? 140 : 100000);
                    m[i].getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0);
                    if (t.what.equals("pushes") || t.what.equals("pulls")) m[i].setNoAi(false);
                    m[i].getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
                }
                if (t.what.equals("poisons")) { m[0].discard(); var cow = EntityType.COW.create(p.serverLevel()); cow.moveTo(.5, Y, 6, 180, 0); cow.setNoAi(true); cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100000); cow.setHealth(100000); p.serverLevel().addFreshEntity(cow); m[0] = cow; }
                if (t.what.equals("pushes") || t.what.equals("goes through")) m[2].discard();
                if (t.what.equals("pulls")) m[1].discard();
                if (bounce) { // shots into a wall come back to one that stands beside the player
                    m[0].discard(); m[2].discard(); m[1].moveTo(.5, Y, -2.4);
                    BlockPos.betweenClosed(-6, -60, 8, 6, -56, 8).forEach(b -> p.serverLevel().setBlockAndUpdate(b, Blocks.STONE.defaultBlockState()));
                }
            });
            if (bounce) stand(0, 0);
            sleep(400); DEALT.clear(); HITS.clear(); seen[0] = false; SHOTS.set(0);
            boolean flat = server(p -> { for (BlockPos b : BlockPos.betweenClosed(-4, -61, 4, 6, -61, 9)) if (!p.serverLevel().getBlockState(b).isSolid()) return false; return true; });
            trigger(true);
            // so many shots and not so much time: two turns of the slowest, every eighth of those that are not a rocket
            for (int i = 0; i < 100 && SHOTS.get() < 20 && !seen[0]; i++) { sleep(100); seen[0] = server(p -> t.ok.test(p)); }
            if (on) snap("effect_" + t.what.replace(' ', '_'));
            trigger(false); run(() -> mc.gameMode.releaseUsingItem(mc.player));
            String how = server(p -> String.format("z %.1f x %.1f moves %s ai %s age %d", m[0].getZ(), m[2].getX(), m[0].getDeltaMovement(), !m[0].isNoAi(), m[0].tickCount));
            check(t.gun + (on ? " with " : " without ") + t.with + " " + t.what + ": " + seen[0] + " after " + SHOTS + " shots, " + how + ", hit " + DEALT.size() + ", level ground " + flat, flat && seen[0] == on && (on || SHOTS.get() >= 20));
        }
        srv(p -> BlockPos.betweenClosed(-6, -60, 8, 6, -56, 8).forEach(b -> p.serverLevel().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState())));
        // who killed it
        for (String g : GUNS) {
            clear(); stand(0, 4); hold(item("combine:" + g, 1));
            DEATHS.clear();
            srv(p -> foe(p, .5, 7, 12)); sleep(300);
            int before = server(p -> p.getStats().getValue(net.minecraft.stats.Stats.ENTITY_KILLED.get(EntityType.HUSK)));
            trigger(true); until(() -> !DEATHS.isEmpty(), 4000); trigger(false); run(() -> mc.gameMode.releaseUsingItem(mc.player));
            int after = server(p -> p.getStats().getValue(net.minecraft.stats.Stats.ENTITY_KILLED.get(EntityType.HUSK)));
            check(g + "'s kill counts for the player: " + DEATHS + ", kills " + before + " -> " + after, DEATHS.size() == 1 && DEATHS.get(0).endsWith("truetrue") && after == before + 1);
        }
    }

    // ------------------------------------------------------------ joining guns
    static void carry() {
        clear(); stand(0, 0); hold(ItemStack.EMPTY);
        String powder = "irons_artifice:overcharged_powder_modifier", steel = "irons_artifice:steel_core_modifier", tip = "irons_artifice:bloodletting_tip_modifier", oil = "irons_artifice:gun_oil_modifier";
        String r = server(p -> {
            try {
                var c = Class.forName("dev.convergence.combine.CarryOver").getMethod("onto", ItemStack.class, java.util.Collection.class);
                ItemStack rifle = item("irons_artifice:clockwork_rifle", 1); rifle.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(item(powder, 1), item(tip, 1), item(steel, 1))));
                ItemStack six = item("irons_artifice:blunderbuss", 1); six.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(item(steel, 1))));
                ItemStack gat = item("cgs:gatling", 1);
                @SuppressWarnings("unchecked") var type = (net.minecraft.core.component.DataComponentType<net.minecraft.nbt.CompoundTag>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse("ntgl:attachments"));
                var tag = new net.minecraft.nbt.CompoundTag(); tag.put("magazine", item("cgs:gatling_drum", 1).save(p.registryAccess())); gat.set(type, tag);
                ItemStack fus = item("combine:fusillade", 1);
                c.invoke(null, fus, List.of(gat, item("cgs:shotgun", 1), rifle, six));
                ItemStack doom = item("combine:doomspeaker", 1);
                ItemStack fus2 = fitted("fusillade", List.of(powder, steel, oil));
                c.invoke(null, doom, List.of(fus2, item("cataclysm:laser_gatling", 1)));
                p.getInventory().setItem(1, fus); p.getInventory().setItem(2, doom);
                return "";
            } catch (ReflectiveOperationException x) { return x + " " + x.getCause(); }
        });
        check("guns join " + r, r.isEmpty());
        sleep(500);
        check("nothing that was fitted is lost: " + have(powder) + " " + have(steel) + " " + have(tip) + " " + have("cgs:gatling_drum") + " " + have(oil), have(powder) == 2 && have(steel) == 3 && have(tip) == 1 && have("cgs:gatling_drum") == 1 && have(oil) == 1);
        check("the new guns hold what fits: ", server(p -> p.getInventory().getItem(1).get(DataComponents.CONTAINER).nonEmptyStream().count() == 2 && p.getInventory().getItem(2).get(DataComponents.CONTAINER).nonEmptyStream().count() == 3));
    }

    // ------------------------------------------------------------ enchantments beside modifiers, and repairs
    static void enhance() {
        String powder = "irons_artifice:overcharged_powder_modifier", steel = "irons_artifice:steel_core_modifier";
        for (String g : GUNS) {
            double[] one = new double[3];
            for (int k = 0; k < 3; k++) { // bare, Sharpness V, Sharpness V with two modifiers
                ItemStack s = fitted(g, k == 2 ? List.of(powder, steel) : List.of());
                if (k > 0) server(p -> { s.enchant(p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS), 5); return 0; });
                clear(); stand(0, 0); hold(s); srv(p -> foe(p, .5, 7, 100000)); sleep(300);
                LEAST.clear(); trigger(true); sleep(900); trigger(false); run(() -> mc.gameMode.releaseUsingItem(mc.player)); sleep(300);
                one[k] = LEAST.stream().filter(x -> x < 11).max(Float::compare).orElse(0F); // a plain shot: pellets are less, rockets and rays more
                if (k == 2) check(g + " keeps enchantment and modifiers together", server(p -> p.getMainHandItem().isEnchanted() && p.getMainHandItem().get(DataComponents.CONTAINER).nonEmptyStream().count() == 2));
            }
            log(String.format(java.util.Locale.ROOT, "NUMBERS %s a shot before armour: bare %.2f, Sharpness V %.2f, with two modifiers %.2f", g, one[0], one[1], one[2]));
            check(g + ": Sharpness V counts once, 0.9 a shot", Math.abs(one[1] - one[0] - .9) < .05);
        }
        String said = server(p -> {
            var out = new java.util.ArrayList<String>();
            ItemStack a = item("combine:fusillade", 1), b = fitted("fusillade", List.of(powder, steel)), plain = item("combine:fusillade", 1);
            for (ItemStack s : List.of(a, b, plain)) s.setDamageValue(900);
            var at = net.minecraft.world.inventory.ContainerLevelAccess.create(p.level(), p.blockPosition());
            var anvil = new net.minecraft.world.inventory.AnvilMenu(91, p.getInventory(), at);
            anvil.getSlot(0).set(a.copy()); anvil.getSlot(1).set(b.copy()); if (!anvil.getSlot(2).getItem().isEmpty()) out.add("anvil eats a fitted gun");
            anvil.getSlot(1).set(plain.copy()); if (anvil.getSlot(2).getItem().isEmpty()) out.add("anvil refuses a plain gun");
            anvil.getSlot(0).set(b.copy()); if (anvil.getSlot(2).getItem().isEmpty() || anvil.getSlot(2).getItem().get(DataComponents.CONTAINER).nonEmptyStream().count() != 2) out.add("anvil loses what the first gun holds");
            var stone = new net.minecraft.world.inventory.GrindstoneMenu(92, p.getInventory(), at);
            stone.getSlot(0).set(a.copy()); stone.getSlot(1).set(b.copy()); if (!stone.getSlot(2).getItem().isEmpty()) out.add("grindstone eats a fitted gun");
            var grid = net.minecraft.world.item.crafting.CraftingInput.of(2, 1, List.of(a.copy(), b.copy()));
            if (p.level().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, grid, p.level()).isPresent()) out.add("crafting eats a fitted gun");
            var free = net.minecraft.world.item.crafting.CraftingInput.of(2, 1, List.of(a.copy(), plain.copy()));
            if (p.level().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, free, p.level()).isEmpty()) out.add("crafting refuses plain guns");
            return out.toString();
        });
        check("no repair destroys what is fitted: " + said, said.equals("[]"));
    }
    static final List<Float> LEAST = new java.util.concurrent.CopyOnWriteArrayList<>();

    // ------------------------------------------------------------ recoil and sound
    static volatile float most, side, aim;
    static final Map<String, Float> HEARD = new ConcurrentHashMap<>();
    static void recoil() {
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles e) -> { if (mc.player != null) { most = Math.max(most, Math.abs(e.getPitch() - e.getCamera().getXRot())); side = Math.max(side, Math.abs(e.getYaw() - e.getCamera().getYRot())); } });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.PlayLevelSoundEvent.AtPosition e) -> { if (e.getLevel().isClientSide() || e.getSound() == null) return; var s = e.getSound().value().getLocation(); if (s.getNamespace().equals("combine")) HEARD.merge(s.getPath() + " x" + Math.round(e.getNewVolume() * 100) / 100F, 1F, Float::sum); });
        for (int i = 0; i < 3; i++) {
            float[] v = new float[3];
            for (int k = 0; k < 3; k++) {
                clear(); stand(0, 0); hold(fitted(GUNS[i], k == 2 ? List.of("irons_artifice:buffer_spring_modifier", "irons_artifice:suppressor_attachment_modifier") : List.of())); view(k == 1 ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
                most = side = 0; SHOTS.set(0); HEARD.clear();
                float before = client(() -> mc.player.getXRot());
                trigger(true); sleep(1000); snap("recoil_" + GUNS[i] + "_" + k); sleep(1500); trigger(false); run(() -> mc.gameMode.releaseUsingItem(mc.player));
                v[k] = most;
                float s = side; String h = HEARD.toString();
                check(GUNS[i] + " leaves the aim alone, view " + k, client(() -> mc.player.getXRot()) == before);
                sleep(900); most = 0; sleep(300);
                check(GUNS[i] + " view " + k + ": up to " + v[k] + " up, " + s + " aside in " + SHOTS + " shots, comes back to " + most, v[k] > 0.05 && v[k] <= 4.01 && most < 0.05);
                log("NUMBERS " + GUNS[i] + " view " + k + " heard " + h);
                check(GUNS[i] + " sounds like itself " + h, h.contains(k == 2 ? "shot.quiet" : "shot." + GUNS[i]));
            }
            check(GUNS[i] + " kicks less in third person and with a buffer spring: " + v[0] + " " + v[1] + " " + v[2], v[1] < v[0] * 0.6 && v[2] < v[0] * 0.75);
        }
        view(CameraType.FIRST_PERSON);
    }

    // ------------------------------------------------------------ on a server
    static void dedicated() {
        Lan.hear("hosting");
        Lan.connect("joined the dedicated server");
        Lan.console("gamerule doMobSpawning false", "difficulty peaceful", "effect give Guest minecraft:resistance infinite 4 true", "forceload add -16 -16 16 16", "tp Guest 0.5 100 0.5");
        sleep(4000);
        Lan.console("fill -16 -60 -16 16 -46 16 air", "fill -16 -61 -16 16 -61 16 grass_block", "tp Guest 0.5 -60 0.5 0 8");
        sleep(3000);
        Lan.console("difficulty normal", "gamemode survival Guest", "clear Guest", "effect give Guest minecraft:resistance infinite 4 true");
        for (String g : GUNS) {
            Lan.console("kill @e[type=!player]", "tp Guest 0.5 -60 0.5 0 4", "clear Guest", "item replace entity Guest weapon.mainhand with combine:" + g, "item replace entity Guest inventory.0 with irons_artifice:hair_trigger_modifier", "item replace entity Guest inventory.1 with irons_artifice:incendiary_tip_modifier",
                    "summon husk 0.5 -60 6.2 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Health:1000f,attributes:[{id:\"minecraft:generic.max_health\",base:1000},{id:\"minecraft:generic.knockback_resistance\",base:1}]}");
            run(() -> mc.player.getInventory().selected = 0); sleep(1200);
            check("on a server " + g + " opens its modifiers", menuOpens());
            int n = client(() -> mc.player.containerMenu.slots.size() - 36);
            slotClick(n, 0, ClickType.QUICK_MOVE); slotClick(n + 1, 0, ClickType.QUICK_MOVE); sleep(300); close(); sleep(400);
            int client = client(() -> { var c = mc.player.getMainHandItem().get(DataComponents.CONTAINER); return c == null ? 0 : (int) c.nonEmptyStream().count(); });
            check("on a server " + g + " holds both, on both sides: " + client, client == 2 && Lan.has("weapon.mainhand", "combine:" + g + "[minecraft:container=[{slot:0,item:{id:\"irons_artifice:hair_trigger_modifier\",count:1}},{slot:1,item:{id:\"irons_artifice:incendiary_tip_modifier\",count:1}}]]"));
            trigger(true); sleep(2500); trigger(false); run(() -> mc.gameMode.releaseUsingItem(mc.player)); sleep(400);
            float left = client(() -> { for (var e : mc.level.entitiesForRendering()) if (e instanceof net.minecraft.world.entity.monster.Husk h) return h.getHealth(); return 1000F; });
            check("on a server " + g + " hits: " + (1000 - left), left < 960);
            check("still connected after " + g, client(() -> mc.level != null));
        }
    }
}
