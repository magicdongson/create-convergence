package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.craisinlord.fightclub.combat.CombatProjectile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** Claws and bleeding, the thrown Blood Gold Spear, the Sporecaster's look, and Throwback's retired guns. --part look, spear, aim, claws, gear, swings, guns (default: all); --part old runs Tbswing, Tbkill and TbRules in the same game. */
final class Blades {
    private static final String TB = "throwback:", SPEAR = TB + "blood_gold_spear";
    private static final List<String> RETIRED = List.of("musket", "big_iron", "scattergun", "musket_balls", "diamond_bullets", "ap_rounds");
    /** damage of players' blows, and how many, by creature */
    private static final Map<Integer, List<Float>> BLOWS = new ConcurrentHashMap<>();
    private static final Map<Integer, Double> BLED = new ConcurrentHashMap<>();
    private static final Map<Integer, String> DEATHS = new ConcurrentHashMap<>();
    private static BlockPos o;

    static void main() throws Exception {
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> {
            if (e.getEntity().level().isClientSide) return;
            if (e.getSource().getMsgId().equals("classes.bleeding")) BLED.merge(e.getEntity().getId(), (double) e.getNewDamage(), Double::sum);
            else BLOWS.computeIfAbsent(e.getEntity().getId(), x -> java.util.Collections.synchronizedList(new ArrayList<>())).add(e.getNewDamage());
        });
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent e) -> { if (!e.getEntity().level().isClientSide) DEATHS.put(e.getEntity().getId(), e.getSource().getMsgId() + ", credit " + (e.getEntity().getKillCredit() == null ? "nobody" : e.getEntity().getKillCredit().getName().getString())); });
        NeoForge.EVENT_BUS.addListener((LivingDropsEvent e) -> DEATHS.computeIfPresent(e.getEntity().getId(), (k, v) -> v + ", loot of a player's kill " + e.isRecentlyHit()));
        create(); close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true); p.setInvulnerable(true); p.serverLevel().setDayTime(6000); p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL);
            p.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, p.server);
            p.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, 0, -9), o.offset(9, 6, 30))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, -1, -9), o.offset(9, -1, 30))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        });
        sleep(800);
        String part = System.getProperty("nexustest.part", "");
        boolean all = part.isEmpty() || part.equals("all");
        if (all || part.contains("look")) look();
        if (all || part.contains("spear")) spear();
        if (all || part.contains("aim")) aim();
        if (part.contains("old")) old();
        if (all || part.contains("claws")) { rates(); bleeding(); targets(); mark(); }
        if (all || part.contains("gear")) gear();
        if (all || part.contains("swings")) swings();
        if (all || part.contains("guns")) guns();
    }

    // ---- helpers
    private static String f(double d) { return String.format(Locale.ROOT, "%.2f", d); }
    private static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }
    private static Holder<MobEffect> bleed() { return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse("legendary_monsters:bleeding")).orElseThrow(); }
    private static void clear() { srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(64))) e.discard(); }); BLOWS.clear(); BLED.clear(); }
    private static LivingEntity mob(ServerPlayer p, String type, double z, double health) {
        LivingEntity m = (LivingEntity) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(type)).create(p.serverLevel());
        if (m instanceof Mob a) { a.setNoAi(true); a.setPersistenceRequired(); }
        m.moveTo(o.getX() + .5, o.getY(), o.getZ() + .5 + z, 180, 0);
        if (health > 0) { m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health); m.setHealth((float) health); m.getAttribute(Attributes.ARMOR).setBaseValue(0); }
        if (m.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null) m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        p.serverLevel().addFreshEntity(m); return m;
    }
    private static void hold(String id) {
        srv(p -> {
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 5); p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, item(id, 1)); p.getCooldowns().removeCooldown(p.getMainHandItem().getItem());
            BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("throwback:critical_strike_chance")).ifPresent(a -> p.getAttribute(a).setBaseValue(0));
        });
        until(() -> id(mc.player.getMainHandItem()).equals(id), 3000);
        run(() -> mc.player.getInventory().selected = 0);
        sleep(1200);
    }
    private static final java.lang.reflect.Field TICKER;
    static { try { TICKER = LivingEntity.class.getDeclaredField("attackStrengthTicker"); TICKER.setAccessible(true); } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); } }
    /** One blow of the server's player, with the whole strength or right after another. */
    private static float blow(net.minecraft.world.entity.player.Player p, LivingEntity m, boolean full) {
        try { TICKER.setInt(p, full ? 100 : 0); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        m.invulnerableTime = 0; if (p.getMainHandItem().isDamageableItem()) p.getMainHandItem().setDamageValue(0); float h = m.getHealth(); p.attack(m); float lost = h - m.getHealth(); return lost;
    }

    // ---- the Sporecaster
    private static void look() {
        clear();
        srv(p -> { p.getInventory().clearContent(); p.getInventory().setItem(1, item(TB + "jungle_spores", 1)); p.getInventory().setItem(2, item(SPEAR, 1)); });
        hold(TB + "sporecaster");
        String faces = client(() -> { var m = mc.getItemRenderer().getModel(item(TB + "sporecaster", 1), mc.level, mc.player, 0); var n = new TreeSet<String>(); for (var q : m.getQuads(null, null, net.minecraft.util.RandomSource.create(1))) n.add(q.getSprite().contents().name().toString()); return n.toString(); });
        check("the Sporecaster's model has its own picture: " + faces, faces.equals("[throwback:item/sporecaster]"));
        shot("spore_1st");
        run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); sleep(500); shot("spore_3rd"); run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); sleep(800); shot("spore_gui"); run(() -> { if (mc.screen != null) mc.screen.onClose(); }); sleep(400);
        srv(p -> { p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 35); var e = new ItemEntity(p.serverLevel(), o.getX() + .5, o.getY() + .2, o.getZ() + 2.4, item(TB + "sporecaster", 1), 0, 0, 0); e.setNeverPickUp(); p.serverLevel().addFreshEntity(e); });
        sleep(900); shot("spore_dropped"); clear();
        // what it shoots, standing still in front of the camera
        String shown = server(p -> {
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 5);
            var e = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(TB + "sporecaster_missile")).create(p.serverLevel());
            e.setNoGravity(true); e.setPos(o.getX() + .5, o.getY() + 1.5, o.getZ() + 2.6); p.serverLevel().addFreshEntity(e);
            return id(((net.minecraft.world.entity.projectile.ItemSupplier) e).getItem());
        });
        sleep(500); shot("spore_missile");
        check("the Sporecaster shoots spores: " + shown, shown.equals(TB + "jungle_spores")); clear();
        // and in earnest
        int foe = server(p -> { p.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 200, 0)); io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p).setMana(100); return mob(p, "minecraft:husk", 9, 1000).getId(); });
        sleep(300); run(() -> { KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); }); sleep(150); run(() -> mc.options.keyUse.setDown(false)); sleep(150); shot("spore_flight"); sleep(1500);
        log("a shot of the Sporecaster hurt by " + BLOWS.getOrDefault(foe, List.of()) + ", effects " + server(p -> ((LivingEntity) p.serverLevel().getEntity(foe)).getActiveEffects().toString()));
        check("the Sporecaster's shot hits", !BLOWS.getOrDefault(foe, List.of()).isEmpty()); clear();
    }

    // ---- the spear
    private static Map<String, Integer> spears() {
        return server(p -> {
            var n = new TreeMap<String, Integer>(); int inv = 0; for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (id(p.getInventory().getItem(i)).equals(SPEAR)) inv += p.getInventory().getItem(i).getCount();
            n.put("held", inv); n.put("dropped", 0); n.put("flying", 0);
            for (Entity e : p.serverLevel().getAllEntities()) { if (e instanceof ItemEntity i && id(i.getItem()).equals(SPEAR)) n.merge("dropped", i.getItem().getCount(), Integer::sum); if (e instanceof CombatProjectile c && id(c.getItem()).equals(SPEAR)) n.merge("flying", 1, Integer::sum); }
            return n;
        });
    }
    private static int total(Map<String, Integer> n) { return n.values().stream().mapToInt(i -> i).sum(); }
    private static void hurl(int ms) { run(() -> { KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); }); sleep(ms); run(() -> mc.options.keyUse.setDown(false)); }

    private static void spear() {
        clear(); srv(p -> { p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); });
        int foe = server(p -> mob(p, "minecraft:husk", 9, 1000).getId());
        hold(SPEAR); double own = server(p -> p.getAttributeValue(Attributes.ATTACK_DAMAGE));
        run(() -> { KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); }); sleep(700); shot("spear_aim_1st"); run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); sleep(300); shot("spear_aim_3rd"); run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        run(() -> mc.options.keyUse.setDown(false)); sleep(130); shot("spear_flight"); var up = spears(); sleep(1700); var after = spears();
        var hits = BLOWS.getOrDefault(foe, List.of());
        log("spear in the air " + up + ", later " + after + ", blows " + hits + ", its damage " + own);
        check("one throw leaves the hand: " + up, up.get("held") == 0 && total(up) == 1);
        check("it hits once, for its own damage " + f(own) + ": " + hits, hits.size() == 1 && hits.get(0) > own * 0.7 && hits.get(0) < own * 1.7);
        check("one spear is still there: " + after, total(after) == 1);
        // walk to it
        srv(p -> { for (Entity e : p.serverLevel().getAllEntities()) if (e instanceof CombatProjectile || e instanceof ItemEntity) { p.teleportTo(p.serverLevel(), e.getX(), o.getY(), e.getZ(), 0, 5); break; } }); sleep(2500);
        var back = spears(); int worn = server(p -> { for (int i = 0; i < 41; i++) if (id(p.getInventory().getItem(i)).equals(SPEAR)) return p.getInventory().getItem(i).getDamageValue(); return -1; });
        check("walking over it picks it up: " + back + ", worn by " + worn, back.get("held") == 1 && total(back) == 1 && worn >= 1 && worn <= 2);

        // the same poses with Fight Club's own spear, to compare
        for (String s : List.of(SPEAR, "fight_club:iron_spear")) {
            String n = s.split(":")[1]; clear(); srv(p -> p.getInventory().clearContent()); hold(s); shot("cmp_" + n + "_hold_1st");
            run(() -> { KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); }); sleep(1200); shot("cmp_" + n + "_aim_1st");
            srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 60, 5)); sleep(300);
            run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); sleep(500); shot("cmp_" + n + "_aim_3rd"); run(() -> mc.options.keyUse.setDown(false)); sleep(1500); 
            hold(s); srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 60, 5)); sleep(500); shot("cmp_" + n + "_hold_3rd"); run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        }

        // short press: no throw
        clear(); srv(p -> p.getInventory().clearContent()); hold(SPEAR); hurl(150); sleep(500);
        check("a short press throws nothing: " + spears(), spears().get("held") == 1 && total(spears()) == 1);
        // melee as before
        int near = server(p -> mob(p, "minecraft:husk", 2.5, 1000).getId()); sleep(1200);
        run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(1200);
        check("it still stabs: " + BLOWS.getOrDefault(near, List.of()) + " of " + f(own), BLOWS.getOrDefault(near, List.of()).size() == 1 && Math.abs(BLOWS.get(near).get(0) - own) < own * 0.35);

        // stuck in a wall, beside Fight Club's own
        clear(); srv(p -> { p.getInventory().clearContent(); for (int x = -4; x <= 4; x++) for (int y = 0; y < 5; y++) p.serverLevel().setBlock(o.offset(x, y, 8), Blocks.OAK_PLANKS.defaultBlockState(), 3); });
        hold(SPEAR); hurl(900); sleep(900); hold("fight_club:iron_spear"); run(() -> { mc.player.setYRot(-12); }); sleep(200); hurl(900); sleep(1200);
        srv(p -> { p.getInventory().clearContent(); p.setGameMode(GameType.SPECTATOR); p.teleportTo(p.serverLevel(), o.getX() - 2.2, o.getY() + .4, o.getZ() + 5.2, -65, 12); }); sleep(900); shot("spear_wall");
        srv(p -> { p.setGameMode(GameType.SURVIVAL); for (int x = -4; x <= 4; x++) for (int y = 0; y < 5; y++) p.serverLevel().setBlock(o.offset(x, y, 8), Blocks.AIR.defaultBlockState(), 3); });

        // full pockets
        clear(); hold(SPEAR); srv(p -> { for (int i = 1; i < 36; i++) p.getInventory().setItem(i, new ItemStack(Items.DIRT, 64)); p.getInventory().offhand.set(0, new ItemStack(Items.DIRT, 64)); }); hurl(900); sleep(1500);
        srv(p -> { p.getInventory().setItem(0, new ItemStack(Items.DIRT, 64)); for (Entity e : p.serverLevel().getAllEntities()) if (e instanceof CombatProjectile) { p.teleportTo(p.serverLevel(), e.getX(), o.getY(), e.getZ(), 0, 5); break; } }); sleep(1500);
        check("with full pockets it stays where it is: " + spears(), total(spears()) == 1 && spears().get("held") == 0);

        // Loyalty
        clear(); srv(p -> p.getInventory().clearContent());
        hold(SPEAR);
        var fits = server(p -> { var r = p.registryAccess().registryOrThrow(Registries.ENCHANTMENT); var n = new TreeSet<String>(); for (var e : r.holders().toList()) if (e.value().isSupportedItem(p.getMainHandItem())) n.add(e.key().location().toString()); p.getMainHandItem().enchant(r.getHolderOrThrow(Enchantments.LOYALTY), 3); return n; });
        log("enchantments that fit the spear: " + fits); check("Loyalty fits the spear", fits.contains("minecraft:loyalty"));
        sleep(400); hurl(900); sleep(300); var gone = spears(); boolean home = until(() -> spears().get("held") == 1, 8000);
        check("with Loyalty it flies back: " + gone + " then " + spears(), gone.get("held") == 0 && home && total(spears()) == 1 && server(p -> p.getInventory().items.stream().anyMatch(s -> id(s).equals(SPEAR) && s.isEnchanted())));

        // creative
        clear(); srv(p -> { p.getInventory().clearContent(); p.setGameMode(GameType.CREATIVE); }); hold(SPEAR); hurl(900); sleep(1200);
        srv(p -> { for (Entity e : p.serverLevel().getAllEntities()) if (e instanceof CombatProjectile) { p.teleportTo(p.serverLevel(), e.getX(), o.getY(), e.getZ(), 0, 5); break; } }); sleep(1500);
        check("in creative the hand keeps it and nothing is gained: " + spears(), spears().get("held") == 1 && spears().get("dropped") == 0);
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); }); clear();

        // the thrower dies or leaves while it flies: saved and read again
        String again = server(p -> {
            var l = p.serverLevel(); ItemStack s = item(SPEAR, 1); s.enchant(p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS), 2);
            var e = new com.craisinlord.fightclub.combat.SpearProjectile(l, p, s); var tag = new net.minecraft.nbt.CompoundTag(); e.save(tag);
            var r = EntityType.create(tag, l).orElseThrow(); ItemStack g = ((CombatProjectile) r).getItem(); return id(g) + " x" + g.getCount() + " enchanted " + g.isEnchanted();
        });
        check("saved with the world it stays the same: " + again, again.equals(SPEAR + " x1 enchanted true"));
    }

    /** The own hand before a throw, right and left, with a trident to compare. */
    private static void aim() {
        clear(); run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        for (String s : List.of(SPEAR, "minecraft:trident")) for (boolean main : new boolean[]{true, false}) {
            String n = s.split(":")[1] + (main ? "_main" : "_off"); InteractionHand h = main ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            srv(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); p.getInventory().selected = 0; p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 5); p.setItemInHand(h, item(s, 1)); });
            until(() -> id(mc.player.getItemInHand(h)).equals(s), 3000); sleep(1200); shot("aim_" + n + "_hold");
            run(() -> { KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); }); sleep(1200);
            boolean aims = client(() -> mc.player.isUsingItem() && mc.player.getUsedItemHand() == h); shot("aim_" + n);
            run(() -> mc.options.keyUse.setDown(false)); sleep(700);
            boolean left = server(p -> p.getItemInHand(h).isEmpty());
            log("AIM " + n + ": aims " + aims + ", left the hand " + left); if (main) check(n + " aims and flies", aims && left);
            clear();
        }
        srv(p -> p.getInventory().clearContent());
    }

    /** Older tests that share this world. */
    private static void old() throws Exception {
        Map<Integer, Double> hurt = new ConcurrentHashMap<>(); Map<Integer, Integer> times = new ConcurrentHashMap<>();
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> { hurt.merge(e.getEntity().getId(), (double) e.getNewDamage(), Double::sum); times.merge(e.getEntity().getId(), 1, Integer::sum); });
        srv(p -> { p.server.setDifficulty(Difficulty.HARD, true); p.setInvulnerable(true); p.getInventory().clearContent(); });
        log("== TbRules"); TbRules.main();
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); p.getInventory().clearContent(); });
        log("== Tbswing"); Tbswing.main(o, hurt, times);
        log("== Tbkill"); Tbkill.main(o, hurt);
    }

    // ---- claws
    private record Claw(String id, double chance, int ticks, int strength, double bonus) {}
    private static List<Claw> claws() {
        try {
            var all = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(Class.forName("dev.convergence.classes.Classes").getResourceAsStream("/classes_gear.json"))).getAsJsonObject().getAsJsonObject("claws");
            var l = new ArrayList<Claw>(); for (var e : all.entrySet()) { var n = e.getValue().getAsJsonObject(); l.add(new Claw(e.getKey(), n.get("chance").getAsDouble(), n.get("ticks").getAsInt(), n.get("strength").getAsInt(), n.get("bonus").getAsDouble())); }
            return l;
        } catch (ClassNotFoundException e) { throw new RuntimeException(e); }
    }

    private static void rates() {
        clear(); int n = 1500;
        for (Claw c : claws()) {
            hold(c.id);
            double[] r = server(p -> {
                var m = mob(p, "minecraft:husk", 2.5, 1000); int wounds = 0, weak = 0, top = 0, length = 0; double plain = 0, more = 0;
                for (int i = 0; i < n; i++) { m.removeEffect(bleed()); m.setHealth(1000); double d = blow(p, m, true); if (i == 0) plain = d; var e = m.getEffect(bleed()); if (e != null) { wounds++; length = e.getDuration(); } }
                for (int i = 0; i < n; i++) { m.removeEffect(bleed()); m.setHealth(1000); blow(p, m, false); if (m.hasEffect(bleed())) weak++; }
                m.removeEffect(bleed()); for (int i = 0; i < 200; i++) { m.setHealth(1000); double d = blow(p, m, true); if (m.hasEffect(bleed())) top = Math.max(top, m.getEffect(bleed()).getAmplifier() + 1); if (top > 0 && i > 0) more = Math.max(more, d); }
                double at = p.getAttributeValue(Attributes.ATTACK_DAMAGE); m.discard();
                return new double[]{wounds / (double) n, weak / (double) n, top, length, plain, more, at};
            });
            double off = 4 * Math.sqrt(c.chance * (1 - c.chance) / n);
            log(c.id + ": damage " + f(r[6]) + ", a blow " + f(r[4]) + ", against a bleeding foe " + f(r[5]) + "; bleeds " + f(r[0] * 100) + "% of blows, " + f(r[1] * 100) + "% of hasty ones, up to " + (int) r[2] + ", " + (int) r[3] + " ticks");
            check(c.id + " makes bleed at " + f(r[0] * 100) + "%, meant " + f(c.chance * 100) + "%", Math.abs(r[0] - c.chance) <= off);
            check(c.id + ": a hasty blow bleeds less: " + f(r[1] * 100) + "%", r[1] < c.chance * 0.5);
            check(c.id + " goes up to " + c.strength + " and lasts " + c.ticks, r[2] == c.strength && r[3] == c.ticks);
            check(c.id + " hits a bleeding foe " + f(r[5] / r[4]) + " times as hard, meant " + f(1 + c.bonus), Math.abs(r[5] / r[4] - 1 - c.bonus) < 0.01);
        }
        for (String s : List.of("minecraft:iron_sword", SPEAR, "minecraft:air", "cataclysm:the_incinerator")) {
            if (!s.endsWith("air")) hold(s); else srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)); sleep(300);
            double[] r = server(p -> {
                var m = mob(p, "minecraft:husk", 2.5, 1000); int wounds = 0; double a = blow(p, m, true); for (int i = 0; i < 300; i++) { m.setHealth(1000); blow(p, m, true); if (m.hasEffect(bleed())) wounds++; }
                m.addEffect(new MobEffectInstance(bleed(), 200, 0), p); m.setHealth(1000); double b = blow(p, m, true); m.discard(); return new double[]{wounds, a, b};
            });
            check(s + " is no claw: " + (int) r[0] + " wounds, " + f(r[1]) + " and " + f(r[2]) + " against a bleeding foe", r[0] == 0 && Math.abs(r[1] - r[2]) < 0.01);
        }
    }

    private static void bleeding() {
        clear();
        for (int amp : new int[]{0, 1, 2, 3}) for (int armor : new int[]{0, 20}) {
            int m = server(p -> { var e = mob(p, "minecraft:husk", 5, 1000); e.getAttribute(Attributes.ARMOR).setBaseValue(armor); e.addEffect(new MobEffectInstance(bleed(), 100, amp), p); return e.getId(); });
            sleep(6500); double lost = server(p -> 1000.0 - ((LivingEntity) p.serverLevel().getEntity(m)).getHealth());
            check("bleeding " + (amp + 1) + " for 5 seconds, armor " + armor + ": " + f(lost) + " health", Math.abs(lost - 2.5 * (amp + 1)) < 0.05); clear();
        }
        String order = server(p -> {
            var m = mob(p, "minecraft:husk", 5, 1000); m.hurt(p.damageSources().generic(), 5); int t = m.invulnerableTime; float h = m.getHealth(); m.tickCount = 20;
            bleed().value().applyEffectTick(m, 1); float drop = h - m.getHealth(); boolean same = m.invulnerableTime == t; h = m.getHealth();
            m.hurt(p.damageSources().generic(), 5); float five = h - m.getHealth(); m.hurt(p.damageSources().generic(), 7); float seven = h - m.getHealth(); m.discard();
            return f(drop) + " " + same + " " + f(five) + " " + f(seven);
        });
        check("a drop of blood falls between two blows and changes neither: " + order, order.equals("1.00 true 0.00 2.00"));

        // who killed it
        DEATHS.clear(); int before = server(p -> p.getStats().getValue(Stats.ENTITY_KILLED.get(EntityType.HUSK)));
        int m = server(p -> { var e = mob(p, "minecraft:husk", 5, 20); e.setHealth(1.4F); e.addEffect(new MobEffectInstance(bleed(), 120, 0), p); return e.getId(); });
        until(() -> DEATHS.containsKey(m), 7000); sleep(300);
        check("a foe that bleeds to death counts for the player: " + DEATHS.get(m), String.valueOf(DEATHS.get(m)).equals("classes.bleeding, credit " + server(p -> p.getName().getString()) + ", loot of a player's kill true") && server(p -> p.getStats().getValue(Stats.ENTITY_KILLED.get(EntityType.HUSK))) == before + 1);
        clear();
    }

    private static void targets() {
        hold("ec_ad:theri_claw_netherite");
        for (String s : List.of("minecraft:zombie", "minecraft:creeper", "minecraft:skeleton", "minecraft:iron_golem", "minecraft:wither", "minecraft:warden", "minecraft:ender_dragon", "ec_ad:sculkraptor", "ec_ad:coralosaur", "undead_revamp2:bigsucker", "throwback:redstone_golem", "throwback:frightener", "legendary_monsters:posessed_paladin", "cataclysm:ender_golem", "cataclysm:ignis", "cataclysm:the_leviathan", "cataclysm:netherite_monstrosity")) {
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(s))) { log("no creature " + s); continue; }
            clear();
            int e = server(p -> { try { return mob(p, s, 4, 0).getId(); } catch (RuntimeException x) { log(s + " " + x); return -1; } }); if (e < 0) continue;
            sleep(600);
            String r = server(p -> {
                if (!(p.serverLevel().getEntity(e) instanceof LivingEntity m)) return "gone";
                boolean may = m.addEffect(new MobEffectInstance(bleed(), 100, 0)) && m.hasEffect(bleed()); m.removeEffect(bleed()); double hurt = 0; int hits = 0, on = 0;
                for (int i = 0; i < 120 && m.isAlive(); i++) { m.setHealth(m.getMaxHealth()); double d = blow(p, m, true); if (d > 0) hits++; hurt += d; if (m.hasEffect(bleed())) on = Math.max(on, m.getEffect(bleed()).getAmplifier() + 1); }
                m.setHealth(m.getMaxHealth());
                if (may && hits < 10) { m.addEffect(new MobEffectInstance(bleed(), 100, 0), p); on = 1; } // it guards itself against quick blows: the effect alone
                return "may bleed " + may + ", " + hits + " of 120 blows hurt, bleeding " + on;
            });
            BLED.clear(); sleep(3500); double lost = BLED.getOrDefault(e, 0.0);
            log(s + ": " + r + ", then lost " + f(lost) + " in 3.5 s to it");
            boolean on = !r.endsWith("bleeding 0") && !r.equals("gone");
            check(s + (on ? " bleeds" : " does not bleed") + ": " + r + ", " + f(lost), on ? lost > 0 : r.contains("may bleed false") || r.contains(" 0 of 120") || r.equals("gone"));
        }
        // another player's claws on this player
        clear(); double[] r = server(p -> {
            p.setInvulnerable(false); p.server.setPvpAllowed(true); p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200); p.setHealth(200);
            var other = FakePlayerFactory.get(p.serverLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Rival")); other.setPos(p.getX(), p.getY(), p.getZ() + 1.5); other.setItemInHand(InteractionHand.MAIN_HAND, item("ec_ad:theri_claw_netherite", 1));
            int top = 0; for (int i = 0; i < 80; i++) { p.setHealth(200); blow(other, p, true); if (p.hasEffect(bleed())) top = Math.max(top, p.getEffect(bleed()).getAmplifier() + 1); }
            p.setHealth(200); return new double[]{top};
        });
        BLED.clear(); sleep(400); shot("player_bleeds"); sleep(3000);
        double lost = server(p -> { double d = BLED.getOrDefault(p.getId(), 0.0); p.removeAllEffects(); p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20); p.setHealth(20); p.setInvulnerable(true); return d; });
        check("another player's claws make a player bleed: " + (int) r[0] + ", " + f(lost) + " health", r[0] == 3 && lost > 2);
    }

    /** Marrowmaw and Worldbreaker give the same bleeding. */
    private static void mark() {
        for (String s : List.of("combine:marrowmaw", "combine:worldbreaker")) {
            clear(); if (item(s, 1).isEmpty()) { check("there is " + s, false); continue; }
            hold(s); String r = server(p -> { var m = mob(p, "minecraft:husk", 2.5, 1000); blow(p, m, true); return m.getId(); }) + ""; sleep(400);
            r = server(p -> { var e = p.serverLevel().getEntities(p, p.getBoundingBox().inflate(8)).stream().filter(x -> x instanceof LivingEntity y && y.hasEffect(bleed())).map(x -> ((LivingEntity) x).getEffect(bleed())).findFirst().orElse(null); return e == null ? "nothing" : (e.getAmplifier() + 1) + " for " + e.getDuration(); });
            check(s + " gives the same bleeding: " + r, r.startsWith("1 for 1"));
        }
        clear();
    }

    /** The attack key held for ten seconds: what a claw does in a player's hand. */
    /** Legendary Survival Overhaul gives Weakness, 4 less a blow, while both arms are hurt; the parts before leave such wounds. Heals body and arms. */
    private static void well() {
        srv(p -> { for (var part : sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.values()) sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.healBodyPart(p, part, sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.getMaxHealth(p, part)); p.setHealth(p.getMaxHealth()); });
        sleep(1500); srv(p -> p.removeAllEffects()); sleep(1500);
        var left = server(p -> p.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList()); if (!left.isEmpty()) log("effects left on the tester: " + left);
    }
    private static boolean weak() { return server(p -> p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS)); }

    private static void swings() {
        // both arms hurt, as the parts before leave them: the claws do 4 less, gold and copper nothing
        srv(p -> { for (var part : sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.values()) if (part.name().contains("ARM")) sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.hurtBodyPart(p, part, 1000); });
        check("two hurt arms make weak", until(Blades::weak, 5000)); well(); check("healed they do not", !weak());
        for (Claw c : claws()) {
            well(); clear(); int m = server(p -> mob(p, "minecraft:husk", 1.9, 10000).getId()); hold(c.id); BLOWS.clear(); BLED.clear();
            long[] t = {server(p -> p.level().getGameTime())};
            run(() -> { KeyMapping.click(mc.options.keyAttack.getKey()); mc.options.keyAttack.setDown(true); }); sleep(1000); shot("claw_" + c.id.split(":")[1]);
            for (int i = 0; i < 90; i++) { run(() -> { if (mc.player.getAttackStrengthScale(0) >= 1) KeyMapping.click(mc.options.keyAttack.getKey()); }); sleep(100); }
            run(() -> mc.options.keyAttack.setDown(false)); double sec = (server(p -> p.level().getGameTime()) - t[0]) / 20.0;
            var hits = List.copyOf(BLOWS.getOrDefault(m, List.of())); double sum = hits.stream().mapToDouble(x -> x).sum(), blood = BLED.getOrDefault(m, 0.0);
            log("SWING " + c.id + ": " + hits.size() + " blows in " + f(sec) + " s, " + f(hits.size() / sec) + " a second, " + f(sum / sec) + " damage and " + f(blood / sec) + " bleeding a second; blows " + hits.stream().limit(8).map(Blades::f).toList());
            double full = server(p -> p.getAttributeValue(Attributes.ATTACK_DAMAGE)), most = hits.stream().mapToDouble(x -> x).max().orElse(0);
            check(c.id + " hits when swung, in full: " + hits.size() + " blows, the hardest " + f(most) + " of " + f(full) + ", weak " + weak(), hits.size() >= 5 && most >= full - 0.01 && !weak());
        }
        clear();
    }

    // ---- armor and accessories: every bonus once
    private static double value(double base, java.util.Collection<net.minecraft.world.entity.ai.attributes.AttributeModifier> all) {
        double add = base, part = 0, whole = 1;
        for (var m : all) switch (m.operation()) { case ADD_VALUE -> add += m.amount(); case ADD_MULTIPLIED_BASE -> part += m.amount(); case ADD_MULTIPLIED_TOTAL -> whole *= 1 + m.amount(); }
        return add * (1 + part) * whole;
    }
    private static void strip() { srv(p -> { for (var s : net.minecraft.world.entity.EquipmentSlot.values()) if (s.isArmor()) p.setItemSlot(s, ItemStack.EMPTY); top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(c -> c.getCurios().values().forEach(h -> { for (int i = 0; i < h.getSlots(); i++) h.getStacks().setStackInSlot(i, ItemStack.EMPTY); })); }); sleep(250); }
    /** The smallest of some blows at a whole foe, so that critical strikes do not count: without and with bleeding, and what the attribute says. */
    private static double[] blows() {
        return server(p -> {
            var m = mob(p, "minecraft:husk", 2.5, 1000); double a = 1e9, b = 1e9, at = p.getAttributeValue(Attributes.ATTACK_DAMAGE);
            for (int i = 0; i < 12; i++) { m.removeAllEffects(); m.setHealth(1000); a = Math.min(a, blow(p, m, true)); m.removeAllEffects(); m.addEffect(new MobEffectInstance(bleed(), 200, 0), p); m.setHealth(1000); b = Math.min(b, blow(p, m, true)); }
            m.discard(); p.removeAllEffects(); p.setHealth(p.getMaxHealth()); return new double[]{a, b, at};
        });
    }
    /** A spear of ours sent at a foe right before it: the smallest of eight. */
    private static double thrown() {
        clear(); double low = 1e9;
        for (int i = 0; i < 8; i++) {
            int m = server(p -> { var e = mob(p, "minecraft:husk", 6, 1000); var s = new com.craisinlord.fightclub.combat.SpearProjectile(p.serverLevel(), p, item(SPEAR, 1)); s.setPos(o.getX() + .5, o.getY() + 1.2, o.getZ() + 4); s.shoot(0, 0, 1, 1.6F, 0); p.serverLevel().addFreshEntity(s); return e.getId(); });
            sleep(450); var l = BLOWS.getOrDefault(m, List.of()); if (l.size() != 1) log("a thrown spear hit " + l); if (!l.isEmpty()) low = Math.min(low, l.get(0)); clear();
        }
        return low;
    }

    private static void gear() throws Exception {
        clear(); srv(p -> { p.getInventory().clearContent(); p.setInvulnerable(true); }); strip(); well();
        var claws = new TreeMap<String, Double>(); for (Claw c : claws()) claws.put(c.id, c.bonus);
        var sets = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(Class.forName("dev.convergence.classes.Classes").getResourceAsStream("/classes_gear.json"))).getAsJsonObject().getAsJsonArray("sets");
        double air = thrown(); check("a thrown spear without gear: " + f(air), Math.abs(air - 13) < 0.05);
        for (var en : sets) {
            var set = en.getAsJsonObject(); var ids = set.getAsJsonArray("items"); String first = ids.get(0).getAsString(), kind = set.get("class").getAsString(); if (!net.neoforged.fml.ModList.get().isLoaded(first.split(":")[0])) { log("not in this run: " + first); continue; }
            for (String w : List.of("ec_ad:theri_claw_netherite", "cataclysm:tidal_claws", SPEAR)) {
                strip(); hold(w); double[] bare = blows();
                srv(p -> { for (var i : ids) { ItemStack s = item(i.getAsString(), 1); p.setItemSlot(net.minecraft.world.item.Equipable.get(s).getEquipmentSlot(), s); } }); sleep(300);
                var each = set.getAsJsonObject("each_piece"); double more = each.has("minecraft:generic.attack_damage") ? Math.pow(1 + each.get("minecraft:generic.attack_damage").getAsDouble(), ids.size()) : 1;
                double[] worn = blows(); double bonus = 1 + claws.getOrDefault(w, 0.0);
                check(kind + " " + first + " with " + w + ": " + f(bare[0]) + " becomes " + f(worn[0]) + ", at a bleeding foe " + f(worn[1]) + "; meant " + f(bare[0] * more) + ", " + f(bare[0] * more * bonus), Math.abs(worn[0] - bare[0] * more) < 0.02 && Math.abs(worn[1] - bare[0] * more * bonus) < 0.02);
            }
            String r = "throwback:ranged_damage"; var each = set.getAsJsonObject("each_piece"); double far = each.has(r) ? Math.pow(1 + each.get(r).getAsDouble(), ids.size()) : 1, got = thrown();
            check(kind + " " + first + " and the thrown spear: " + f(got) + ", meant " + f(13 * far), Math.abs(got - 13 * far) < 0.05);
        }

        // every accessory of this game, one after another, with the claws
        strip(); hold("ec_ad:theri_claw_netherite"); double[] bare = blows(); var odd = new ArrayList<String>(); int n = 0, twice = 0; double bonus = 1 + claws.get("ec_ad:theri_claw_netherite");
        for (var it : BuiltInRegistries.ITEM) {
            ItemStack s = new ItemStack(it); if (s.isEmpty()) continue;
            String slot = server(p -> { var inv = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElse(null); if (inv == null) return ""; for (String k : top.theillusivec4.curios.api.CuriosApi.getItemStackSlots(s, p).keySet()) { var h = inv.getCurios().get(k); if (h != null && h.getSlots() > 0) return k; } return ""; });
            if (slot.isEmpty()) continue;
            var before = server(p -> List.copyOf(p.getAttribute(Attributes.ATTACK_DAMAGE).getModifiers()));
            srv(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getCurios().get(slot).getStacks().setStackInSlot(0, s.copy())); sleep(200); n++;
            double[] w = blows();
            double want = server(p -> { var all = new ArrayList<>(before); var c = new top.theillusivec4.curios.api.SlotContext(slot, p, 0, false, true); for (var e : top.theillusivec4.curios.api.CuriosApi.getAttributeModifiers(c, top.theillusivec4.curios.api.CuriosApi.getSlotId(c), s).entries()) if (e.getKey().is(Attributes.ATTACK_DAMAGE)) all.add(e.getValue()); return value(p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE), all); });
            if (Math.abs(w[2] - want) > 0.01) { twice++; odd.add(id(s) + " attribute " + f(w[2]) + " meant " + f(want)); }
            if (Math.abs(w[0] - w[2]) > 0.02 || Math.abs(w[1] / w[0] - bonus) > 0.01) odd.add(id(s) + " blow " + f(w[0]) + " of " + f(w[2]) + ", at a bleeding foe " + f(w[1]));
            else if (Math.abs(w[2] - bare[2]) > 0.01) log("ACCESSORY " + id(s) + ": " + f(bare[0]) + " becomes " + f(w[0]) + ", bleeding " + f(w[1]));
            srv(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getCurios().get(slot).getStacks().setStackInSlot(0, ItemStack.EMPTY)); sleep(100);
        }
        for (String x : odd) log("ODD " + x);
        check(n + " accessories, none counts its attack damage twice: " + twice, n > 20 && twice == 0);
        strip(); double[] end = blows(); check("nothing stays when all is taken off: " + f(end[0]) + " of " + f(bare[0]), Math.abs(end[0] - bare[0]) < 0.01);
        srv(p -> p.getInventory().clearContent()); clear();
    }

    // ---- the guns
    private static void guns() {
        clear(); srv(p -> p.getInventory().clearContent());
        TagKey<net.minecraft.world.item.Item> hidden = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:hidden_from_recipe_viewers"));
        for (String g : RETIRED) check(g + " is out of the item list", server(p -> item(TB + g, 1).is(hidden)));
        var found = server(p -> {
            var out = new ArrayList<String>(); var reg = p.server.reloadableRegistries().get(); var ops = reg.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE); int n = 0;
            for (var e : reg.registryOrThrow(Registries.LOOT_TABLE).entrySet()) { n++; String s; try { s = net.minecraft.world.level.storage.loot.LootTable.DIRECT_CODEC.encodeStart(ops, e.getValue()).getPartialOrThrow().toString(); } catch (RuntimeException x) { continue; } for (String g : RETIRED) if (s.contains("\"" + TB + g + "\"")) out.add("loot " + e.getKey().location() + " " + g); }
            int r = 0; for (var h : p.serverLevel().getRecipeManager().getRecipes()) { r++; ItemStack s = ItemStack.EMPTY; try { s = h.value().getResultItem(p.registryAccess()); } catch (RuntimeException x) { }
                if (s != null) for (String g : RETIRED) if (id(s).equals(TB + g)) out.add("recipe " + h.id() + " " + g);
                for (var i : h.value().getIngredients()) for (ItemStack x : i.getItems()) for (String g : RETIRED) if (id(x).equals(TB + g) && i.getItems().length == 1) out.add("recipe " + h.id() + " needs " + g); }
            var rnd = net.minecraft.util.RandomSource.create(4); int t = 0; var listings = new ArrayList<VillagerTrades.ItemListing>(); VillagerTrades.WANDERING_TRADER_TRADES.values().forEach(a -> listings.addAll(List.of(a))); VillagerTrades.TRADES.values().forEach(x -> x.values().forEach(a -> listings.addAll(List.of(a))));
            boolean six = false; for (var l : listings) { t++; net.minecraft.world.item.trading.MerchantOffer of = null; try { of = l.getOffer(p, rnd); } catch (RuntimeException x) { } if (of == null) continue; for (String g : RETIRED) if (id(of.getResult()).equals(TB + g)) out.add("trade " + g); if (id(of.getResult()).equals("irons_artifice:six_shooter")) { six = true; log("trade: " + of.getCostA() + " for " + of.getResult()); } }
            log("looked through " + n + " loot tables, " + r + " recipes, " + t + " trades"); if (!six) out.add("no trade for the Six Shooter"); return out;
        });
        check("nothing gives a retired gun or bullet: " + found, found.isEmpty());
        var got = server(p -> { var out = new TreeMap<String, Integer>(); for (String t : List.of("jungle_chest", "bastion_additions")) { var table = p.server.reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(TB + "chests/" + t)));
            var ps = new net.minecraft.world.level.storage.loot.LootParams.Builder(p.serverLevel()).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, p.position()).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            for (int i = 0; i < 1000; i++) for (ItemStack s : table.getRandomItems(ps)) if (id(s).startsWith("irons_artifice") || RETIRED.contains(id(s).replace(TB, ""))) out.merge(t + " " + id(s), 1, Integer::sum); } return out; });
        log("a thousand chests of each: " + got); check("the chests hold the new guns", got.containsKey("jungle_chest irons_artifice:blunderbuss") && got.containsKey("bastion_additions irons_artifice:clockwork_rifle") && got.keySet().stream().noneMatch(s -> s.contains(TB)));
        var tabs = client(() -> { net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(mc.level.enabledFeatures(), true, mc.level.registryAccess()); var out = new TreeSet<String>(); for (var t : BuiltInRegistries.CREATIVE_MODE_TAB) for (ItemStack s : t.getDisplayItems()) if (RETIRED.contains(id(s).replace(TB, "")) && id(s).startsWith(TB)) out.add(id(s)); return out; });
        check("no creative tab shows them: " + tabs, tabs.isEmpty());
        // an old world: whoever has one uses it
        String[][] into = {{"musket", "clockwork_rifle"}, {"big_iron", "six_shooter"}, {"scattergun", "blunderbuss"}, {"musket_balls", "bullet"}, {"diamond_bullets", "bullet"}, {"ap_rounds", "bullet"}};
        for (String[] g : into) {
            boolean gun = !g[1].equals("bullet"); clear(); srv(p -> p.getInventory().clearContent()); hold(TB + g[0]);
            srv(p -> { ItemStack s = p.getMainHandItem(); if (gun) { s.enchant(p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.UNBREAKING), 2); p.getInventory().setItem(5, item(TB + "musket_balls", 20)); } else s.setCount(40); }); sleep(500);
            if (g[0].equals("musket")) shot("retired_hand");
            run(() -> KeyMapping.click(mc.options.keyUse.getKey())); sleep(900);
            String now = server(p -> { var n = new TreeMap<String, Integer>(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) n.merge(id(s), s.getCount(), Integer::sum); int shots = 0; for (Entity e : p.serverLevel().getAllEntities()) if (e instanceof Projectile) shots++; return n + " shots " + shots; });
            String want = gun ? "{irons_artifice:" + g[1] + "=1, minecraft:enchanted_book=1, throwback:musket_balls=20} shots 0" : "{irons_artifice:bullet=40} shots 0";
            check("an old " + g[0] + " turns into " + now, now.equals(want));
            check("  and the client sees it", client(() -> id(mc.player.getMainHandItem())).equals("irons_artifice:" + g[1]));
        }
        srv(p -> p.getInventory().clearContent()); clear();
    }
}
