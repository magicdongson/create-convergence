package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** Throwback in the pack: open portals, one mana, class numbers for the weapons of all mods, limits, accessory slots, its bosses, and with -part weapons each of its weapons swung. */
final class Tbclass {
    private static final Map<Integer, Double> HURT = new ConcurrentHashMap<>();
    private static final Map<Integer, Integer> TIMES = new ConcurrentHashMap<>();
    private static BlockPos o;
    private static final String T = "throwback:", I = "irons_spellbooks:";

    static void main() throws Exception {
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> { HURT.merge(e.getEntity().getId(), (double) e.getNewDamage(), Double::sum); TIMES.merge(e.getEntity().getId(), 1, Integer::sum); });
        create(); close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.HARD, true); p.setInvulnerable(true); p.serverLevel().setDayTime(18000); p.getInventory().clearContent();
            o = p.blockPosition();
            floor(p.serverLevel());
        });
        sleep(800);
        String part = System.getProperty("nexustest.part", "");
        if (part.contains("weapons") || part.equals("all")) Tbswing.main(o, HURT, TIMES);
        if (part.contains("kill") || part.equals("all")) Tbkill.main(o, HURT);
        if (part.contains("weapons") || part.contains("kill")) return;
        if (part.equals("boss")) { golem(); hellmuncher(); return; }
        clear(); srv(p -> { p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); });
        portals(); bosses(); hurtTime(); mana(); classes(); criticals(); steal(); slots(); gear(); golem(); hellmuncher();
    }

    static void floor(ServerLevel l) {
        for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, 0, -9), o.offset(9, 6, 30))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, -1, -9), o.offset(9, -1, 30))) l.setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
    }

    // ---- helpers
    private static Holder<Attribute> attr(String id) { return BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(id)).orElseThrow(); }
    private static double val(LivingEntity e, String id) { return e.getAttributeValue(attr(id)); }
    private static void mod(ServerPlayer p, String id, double amount, AttributeModifier.Operation how) {
        var a = p.getAttribute(attr(id)); var name = ResourceLocation.parse("nexustest:t");
        a.removeModifier(name); if (amount != 0) a.addTransientModifier(new AttributeModifier(name, amount, how));
    }
    private static final AttributeModifier.Operation MORE = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, PLUS = AttributeModifier.Operation.ADD_VALUE;
    private static EntityType<?> type(String id) { return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalStateException("no entity " + id)); }
    private static LivingEntity mob(ServerPlayer p, String id, double z) {
        LivingEntity m = (LivingEntity) type(id).create(p.serverLevel());
        m.moveTo(o.getX() + .5, o.getY(), o.getZ() + .5 + z, 180, 0);
        if (m instanceof Mob x) { x.setNoAi(true); x.setPersistenceRequired(); }
        p.serverLevel().addFreshEntity(m);
        return m;
    }
    private static LivingEntity target(ServerPlayer p) {
        LivingEntity m = mob(p, "minecraft:husk", 4);
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); m.setHealth(1000); m.getAttribute(Attributes.ARMOR).setBaseValue(0);
        return m;
    }
    private static DamageSource source(ServerPlayer p, String type, Entity direct) {
        return new DamageSource(p.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(type))), direct, p);
    }
    private static double once(ServerPlayer p, DamageSource s, float amount) {
        LivingEntity m = target(p); float before = m.getHealth(); m.hurt(s, amount); double d = before - m.getHealth(); m.discard(); return d;
    }
    private static void clear() { srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(96))) e.discard(); }); HURT.clear(); TIMES.clear(); }
    private static Object tb(ServerPlayer p) {
        try {
            var holder = Class.forName("net.mcreator.throwback.network.ThrowbackModVariables").getField("PLAYER_VARIABLES").get(null);
            @SuppressWarnings("unchecked") var type = ((java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType<Object>>) holder).get();
            return p.getData(type);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    private static double copy(ServerPlayer p) { try { Object v = tb(p); return v.getClass().getField("currentMana").getDouble(v); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
    private static void copy(ServerPlayer p, double n) { try { Object v = tb(p); v.getClass().getField("currentMana").setDouble(v, n); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
    private static io.redspace.ironsspellbooks.api.magic.MagicData magic(ServerPlayer p) { return io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p); }
    private static boolean near(double a, double b) { return Math.abs(a - b) < 0.06; }
    private static String f(double d) { return String.format("%.2f", d); }

    // ---- tests
    private static void portals() {
        for (var to : List.of(Level.NETHER, Level.END)) {
            check("a player may go to " + to.location(), server(p -> !NeoForge.EVENT_BUS.post(new EntityTravelToDimensionEvent(p, to)).isCanceled()));
            check("a cow may go to " + to.location(), server(p -> !NeoForge.EVENT_BUS.post(new EntityTravelToDimensionEvent(EntityType.COW.create(p.serverLevel()), to)).isCanceled()));
            srv(p -> { p.setGameMode(GameType.CREATIVE); p.teleportTo(p.server.getLevel(to), 0.5, 100, 0.5, 0, 0); });
            sleep(2500);
            check("the player is in " + to.location(), server(p -> p.level().dimension() == to));
            srv(p -> { p.teleportTo(p.server.overworld(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0); p.setGameMode(GameType.SURVIVAL); });
            sleep(1500);
        }
        check("Throwback's missiles still stay in their world", server(p -> NeoForge.EVENT_BUS.post(new EntityTravelToDimensionEvent(type(T + "magic_missile").create(p.serverLevel()), Level.NETHER)).isCanceled()));
    }

    private static void bosses() {
        record Want(String id, double health, double armor, double hit) {}
        for (var w : List.of(new Want("minecraft:wither", 300, 4, -1), new Want("minecraft:ender_dragon", 200, 0, -1), new Want(T + "redstone_golem", 300, 10, 13), new Want(T + "frightener", 450, 12, 14), new Want(T + "hellmuncher_head", 650, 14, 18))) {
            String got = server(p -> {
                LivingEntity m = mob(p, w.id, 6);
                String s = f(m.getMaxHealth()) + "/" + f(val(m, "minecraft:generic.armor"));
                boolean ok = near(m.getMaxHealth(), w.health) && near(val(m, "minecraft:generic.armor"), w.armor) && (w.hit < 0 || near(val(m, "minecraft:generic.attack_damage"), w.hit));
                m.setHealth(50);
                var t = new CompoundTag(); m.saveAsPassenger(t); m.discard();
                LivingEntity again = (LivingEntity) EntityType.create(t, p.serverLevel()).orElseThrow();
                p.serverLevel().addFreshEntity(again);
                ok &= near(again.getMaxHealth(), w.health) && near(again.getHealth(), 50);
                s += ", loaded again " + f(again.getHealth()) + "/" + f(again.getMaxHealth()); again.discard();
                return (ok ? "ok " : "wrong ") + s;
            });
            check(w.id + " on hard: " + got, got.startsWith("ok"));
        }
        clear();
    }

    private static void hurtTime() {
        String got = server(p -> {
            p.getAttribute(attr(T + "critical_strike_chance")).setBaseValue(0);
            LivingEntity a = target(p); a.hurt(p.damageSources().playerAttack(p), 5); int one = a.invulnerableTime; a.discard();
            LivingEntity b = target(p); var arrow = EntityType.ARROW.create(p.serverLevel()); arrow.setOwner(p); b.hurt(p.damageSources().arrow(arrow, p), 5); int two = b.invulnerableTime; b.discard();
            LivingEntity c = target(p); var shot = (AbstractArrow) type(T + "musket_ball").create(p.serverLevel()); shot.setOwner(p); c.hurt(p.damageSources().arrow(shot, p), 5); int three = c.invulnerableTime; c.discard();
            LivingEntity d = target(p); d.hurt(p.damageSources().playerAttack(p), 5); d.invulnerableTime = 15; d.hurt(p.damageSources().playerAttack(p), 9); int four = d.invulnerableTime; d.discard();
            return one + " " + two + " " + three + " " + four;
        });
        check("time without harm after a blow, an arrow, a ball of Throwback, a harder blow within it: " + got, got.equals("20 20 0 15"));
    }

    private static void mana() {
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); magic(p).setMana(80); });
        sleep(150);
        check("Throwback reads the same mana", server(p -> near(copy(p), magic(p).getMana())));
        // no regeneration while numbers are compared
        srv(p -> p.getAttribute(attr(I + "mana_regen")).setBaseValue(0));
        sleep(300);
        for (var w : List.of(Map.entry("wooden_wand", 2), Map.entry("copper_wand", 4), Map.entry("ruby_wand", 8), Map.entry("blood_gold_wand", 9), Map.entry("enchanted_staff", 6), Map.entry("ice_staff", 8), Map.entry("magic_bell", 7),
                Map.entry("redstone_coil", 8), Map.entry("shadow_rose", 11), Map.entry("soul_tome", 2), Map.entry("sporecaster", 12), Map.entry("the_looter", 4), Map.entry("the_seer", 9), Map.entry("thunder_zapper", 9), Map.entry("tidal_tome", 3), Map.entry("wand_of_sparking", 3), Map.entry("golden_wand", 6), Map.entry("emerald_wand", 8))) {
            srv(p -> { magic(p).setMana(80); p.setItemInHand(InteractionHand.MAIN_HAND, item(T + w.getKey(), 1)); });
            sleep(400);
            srv(p -> p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND));
            sleep(250);
            double m = server(p -> { p.releaseUsingItem(); return (double) magic(p).getMana(); });
            check(w.getKey() + " takes " + w.getValue() + " of the one mana: " + f(80 - m), near(80 - m, w.getValue()));
        }
        clear();
        check("with 1 mana a copper wand does nothing", server(p -> { magic(p).setMana(1); return true; }));
        srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, item(T + "copper_wand", 1))); sleep(500);
        srv(p -> p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND)); sleep(200);
        check("no missile, mana " + f(server(p -> (double) magic(p).getMana())), server(p -> near(magic(p).getMana(), 1) && p.serverLevel().getEntities(p, p.getBoundingBox().inflate(60)).isEmpty()));
        srv(p -> { magic(p).setMana(50); mod(p, T + "mana_cost", -0.2, MORE); }); sleep(400);
        check("20% cheaper for a spell too: ", server(p -> { magic(p).addMana(-10); double m = magic(p).getMana(); log("50 - 10 = " + m); return near(m, 42); }));
        srv(p -> { mod(p, T + "mana_cost", 0, MORE); magic(p).setMana(20); }); sleep(300);
        srv(p -> copy(p, copy(p) + 15)); sleep(150);
        check("mana from a pearl arrives: " + f(server(p -> (double) magic(p).getMana())), server(p -> near(magic(p).getMana(), 35)));
        String t = server(p -> { double a = val(p, I + "max_mana"); p.getAttribute(attr(T + "max_mana")).setBaseValue(60); mod(p, T + "magic_damage", 0.15, MORE); return f(a) + " " + f(val(p, I + "spell_power")); });
        sleep(500);
        String after = server(p -> f(val(p, I + "max_mana")) + " " + f(val(p, I + "spell_power")));
        check("two Mana Crystals and 15% magic: from " + t + " to " + after, after.equals(f(Double.parseDouble(t.split(" ")[0]) + 40) + " " + f(Double.parseDouble(t.split(" ")[1]) * 1.15)));
        srv(p -> { p.getAttribute(attr(T + "max_mana")).setBaseValue(20); mod(p, T + "magic_damage", 0, MORE); p.getAttribute(attr(I + "mana_regen")).setBaseValue(1); magic(p).setMana(40); });
        sleep(5000);
        double back = server(p -> (double) magic(p).getMana());
        check("it comes back at Iron's speed, not at two: 40 to " + f(back) + " in 5 s", back > 45 && back < 56);
        run(() -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = false; });
        sleep(400); shot("tbclass_one_mana_bar");
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); magic(p).setMana(1000); }); sleep(700); shot("tbclass_no_mana_bar");
    }

    private static void classes() {
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); mod(p, T + "ranged_damage", 0.2, MORE); mod(p, T + "magic_damage", 0.3, MORE); });
        sleep(500);
        record Case(String what, String type, String shot, double want) {}
        var all = new ArrayList<>(List.of(new Case("an arrow", "minecraft:arrow", "minecraft:arrow", 12), new Case("a trident", "minecraft:trident", "minecraft:trident", 12), new Case("a fist", "minecraft:player_attack", null, 10),
                new Case("a musket ball of Throwback, which has it already", "minecraft:arrow", T + "musket_ball", 10), new Case("a wand's missile, which has it already", "minecraft:arrow", T + "magic_missile", 10),
                new Case("a spell of Iron's, which reads spell power", I + "fire_magic", null, 10)));
        for (String s : List.of("thaumaturge:focus_fire", "ars_nouveau:spell", "ntgl:bullet", "create:potato_cannon", "immersiveengineering:revolver_casull"))
            if (net.neoforged.fml.ModList.get().isLoaded(s.split(":")[0])) all.add(new Case(s, s, null, s.startsWith("thaum") ? 13 : s.startsWith("ars") ? 10 : 12));
        for (Case c : all) {
            double got = server(p -> { Entity shot = c.shot == null ? p : type(c.shot).create(p.serverLevel()); return once(p, source(p, c.type, shot), 10); });
            check("10 damage with 20% ranged and 30% magic, " + c.what + ": " + f(got), near(got, c.want));
        }
        srv(p -> { mod(p, T + "ranged_damage", 5, MORE); mod(p, T + "magic_damage", 0, MORE); }); sleep(400);
        check("the most a class adds is 60%", server(p -> near(once(p, source(p, "minecraft:arrow", EntityType.ARROW.create(p.serverLevel())), 10), 16)));
        srv(p -> { mod(p, T + "ranged_damage", 0, MORE); mod(p, I + "spell_power", 0.5, MORE); }); sleep(400);
        check("Iron's spell power makes wands stronger", server(p -> near(once(p, source(p, "minecraft:arrow", type(T + "magic_missile").create(p.serverLevel())), 10), 15)));
        srv(p -> mod(p, I + "spell_power", 0, MORE));
        clear();
    }

    private static void criticals() {
        srv(p -> { mod(p, T + "critical_strike_chance", 1, PLUS); mod(p, T + "critical_strike_multiplier", 3, PLUS); });
        double[] r = server(p -> { int n = 400, c = 0; double most = 0; for (int i = 0; i < n; i++) { double d = once(p, p.damageSources().playerAttack(p), 10); if (d > 10.1) c++; most = Math.max(most, d); } return new double[]{c / (double) n, most}; });
        check("critical strikes stop at 35% and 2.5 times: " + f(r[0]) + ", " + f(r[1]), r[0] > 0.25 && r[0] < 0.45 && near(r[1], 25));
        srv(p -> { mod(p, T + "critical_strike_chance", 0, PLUS); mod(p, T + "critical_strike_multiplier", 0, PLUS); });
        check("wounds stop at one half more", server(p -> { LivingEntity m = target(p); m.getAttribute(attr(T + "vulnerability")).setBaseValue(4); m.hurt(p.damageSources().playerAttack(p), 10); double d = 1000 - m.getHealth(); m.discard(); return near(d, 15); }));
        double shred = server(p -> { LivingEntity m = target(p); m.getAttribute(Attributes.ARMOR).setBaseValue(20); m.addEffect(new net.minecraft.world.effect.MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(T + "armor_shred")).orElseThrow(), 100, 1)); double a = m.getAttributeValue(Attributes.ARMOR); m.discard(); return a; });
        check("Armor Shred II takes 20% of the armor: " + f(shred), near(shred, 16));
        double armor = server(p -> { for (var s : List.of("helmet", "chestplate", "leggings", "boots")) { ItemStack i = item("minecraft:netherite_" + s, 1); p.setItemSlot(((net.minecraft.world.item.ArmorItem) i.getItem()).getEquipmentSlot(), i); } return 0.0; });
        sleep(400);
        check("a full set of netherite has 20 armor, not 25: " + f(server(p -> p.getAttributeValue(Attributes.ARMOR))), server(p -> near(p.getAttributeValue(Attributes.ARMOR), 20)));
        srv(p -> { for (var s : EquipmentSlot.values()) if (s.isArmor()) p.setItemSlot(s, ItemStack.EMPTY); });
    }

    private static void steal() {
        srv(p -> { p.setInvulnerable(false); p.setHealth(5); p.getFoodData().setFoodLevel(6); mod(p, T + "lifesteal", 0.5, PLUS); once(p, p.damageSources().playerAttack(p), 5); });
        double one = server(p -> (double) p.getHealth());
        srv(p -> { for (int i = 0; i < 20; i++) once(p, p.damageSources().playerAttack(p), 50); });
        double many = server(p -> (double) p.getHealth());
        check("life steal: 20% at most (" + f(one - 5) + " of 5), and 2 health a second at most (" + f(many - 5) + ")", near(one - 5, 1) && near(many - 5, 2));
        srv(p -> { mod(p, T + "lifesteal", 0, PLUS); p.setHealth(20); p.setInvulnerable(true); });
    }

    private static int accessories() { return server(p -> CuriosApi.getCuriosInventory(p).flatMap(c -> c.getStacksHandler("accessory")).map(h -> h.getSlots()).orElse(-1)); }
    private static void award(String id) { srv(p -> { var a = p.server.getAdvancements().get(ResourceLocation.parse(id)); if (a == null) { log("WARN no advancement " + id); return; } for (String c : p.getAdvancements().getOrStartProgress(a).getRemainingCriteria()) p.getAdvancements().award(a, c); }); sleep(500); }
    private static void slots() {
        int a = accessories(); award("worldtiers:tier_2"); int b = accessories(); award("worldtiers:tier_4"); int c = accessories();
        srv(p -> NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(p))); sleep(400); int d = accessories();
        check("accessory slots at the start, at tier 2, at tier 4, after joining again: " + a + b + c + d, a == 1 && b == 2 && c == 3 && d == 3);
        boolean kept = server(p -> { var t = new CompoundTag(); p.saveWithoutId(t); return t.toString().contains("classes:tier_4"); });
        check("the slots are saved with the player", kept);
    }

    private static void gear() throws Exception {
        var json = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(Class.forName("dev.convergence.classes.Classes").getResourceAsStream("/classes_gear.json"))).getAsJsonObject();
        for (var en : json.getAsJsonArray("sets")) {
            var set = en.getAsJsonObject(); var items = set.getAsJsonArray("items");
            String first = items.get(0).getAsString();
            if (!net.neoforged.fml.ModList.get().isLoaded(first.split(":")[0])) { log("not here: " + first); continue; }
            srv(p -> { for (var s : EquipmentSlot.values()) if (s.isArmor()) p.setItemSlot(s, ItemStack.EMPTY); for (var i : items) { ItemStack s = item(i.getAsString(), 1); p.setItemSlot(net.minecraft.world.item.Equipable.get(s).getEquipmentSlot(), s); } });
            sleep(350);
            for (var a : set.getAsJsonObject("each_piece").entrySet()) {
                String id = a.getKey(); if (id.startsWith("+")) continue;
                double got = server(p -> { double n = 1; for (var m : p.getAttribute(attr(id)).getModifiers()) if (m.id().getNamespace().equals("classes")) n *= 1 + m.amount(); return n; });
                double want = Math.pow(1 + a.getValue().getAsDouble(), items.size());
                check("age " + set.get("age") + " " + set.get("class").getAsString() + " " + first + ": " + id + " " + f((got - 1) * 100) + "%", Math.abs(got - want) < 0.001);
            }
        }
        log("tooltip: " + client(() -> String.join(" | ", item("minecraft:leather_chestplate", 1).getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(x -> x.getString()).toList())));
        srv(p -> { for (var s : EquipmentSlot.values()) if (s.isArmor()) p.setItemSlot(s, ItemStack.EMPTY); });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void data(Entity e, String field, Object v) {
        try { ((Entity) e).getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor) e.getClass().getField(field).get(null), v); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }
    private static void golem() {
        clear();
        int[] id = server(p -> {
            LivingEntity g = mob(p, T + "redstone_golem", 8); LivingEntity m = mob(p, "minecraft:husk", 10);
            m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); m.setHealth(1000); m.getAttribute(Attributes.ARMOR).setBaseValue(0);
            data(g, "DATA_damagesaved", 5000); data(g, "DATA_blocking", true); data(g, "DATA_blockingduration", 0);
            return new int[]{g.getId(), m.getId()};
        });
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        sleep(1200); shot("tbclass_golem");
        check("the Golem's wave after 5000 blocked damage does 16: " + f(HURT.getOrDefault(id[1], 0.0)), near(HURT.getOrDefault(id[1], 0.0), 16));
        clear();
    }

    private static void hellmuncher() {
        clear();
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.teleportTo(p.server.getLevel(Level.NETHER), 0.5, 100, 0.5, 0, 0); });
        sleep(3000);
        int head = server(p -> { var l = p.serverLevel(); Entity h = type(T + "hellmuncher_head").spawn(l, BlockPos.containing(0, 80, 30), MobSpawnType.MOB_SUMMONED); return h.getId(); });
        sleep(6000);
        String got = server(p -> {
            var l = p.serverLevel(); LivingEntity h = (LivingEntity) l.getEntity(head);
            if (h == null) return "wrong: no head";
            var segments = new ArrayList<LivingEntity>(); for (Entity e : l.getAllEntities()) if (e.getType() == type(T + "hellmuncher_body")) segments.add((LivingEntity) e);
            double far = 0; String prev = h.getStringUUID();
            for (int i = 0; i < segments.size(); i++) { String want = prev; LivingEntity next = segments.stream().filter(s -> s.getPersistentData().getString("PrevUUID").equals(want)).findFirst().orElse(null); if (next == null) return "wrong: the chain ends after " + i; Entity before = l.getEntity(java.util.UUID.fromString(prev)); far = Math.max(far, next.distanceTo(before)); prev = next.getStringUUID(); }
            float a = h.getHealth(); h.invulnerableTime = 0; LivingEntity s = segments.get(7); s.invulnerableTime = 0; p.getAttribute(attr(T + "critical_strike_chance")).setBaseValue(0);
            s.hurt(p.damageSources().playerAttack(p), 20); double lost = a - h.getHealth();
            return (segments.size() == 15 && far < 7 && near(lost, 16.8) ? "ok " : "wrong ") + segments.size() + " segments, widest gap " + f(far) + ", 20 damage to the eighth took " + f(lost) + " from the head";
        });
        check("Hellmuncher: " + got, got.startsWith("ok"));
        // how long a tick takes with it in the world
        double ms = server(p -> { long[] t = p.server.getTickTimesNanos(); double n = 0; for (long x : t) n += x; return n / t.length / 1e6; });
        log("a tick with the Hellmuncher takes " + f(ms) + " ms");
        for (int n = 1; n <= 3; n++) {
            srv(p -> {
                p.setGameMode(GameType.SPECTATOR); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 2000));
                Entity h = p.serverLevel().getEntity(head); ((Mob) h).setNoAi(true); h.setDeltaMovement(Vec3.ZERO);
                BlockPos c = h.blockPosition(); for (BlockPos b : BlockPos.betweenClosed(c.offset(-16, -7, -16), c.offset(16, 9, 16))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
                for (int x = -16; x <= 16; x += 4) for (int z = -16; z <= 16; z += 4) p.serverLevel().setBlock(c.offset(x, -7, z), Blocks.GLOWSTONE.defaultBlockState(), 2);
                p.teleportTo(p.serverLevel(), h.getX() + 9, h.getY() + 5, h.getZ() + 9, 135, 20);
            });
            sleep(2500); shot("tbclass_hellmuncher_" + n);
        }
        srv(p -> ((LivingEntity) p.serverLevel().getEntity(head)).kill()); sleep(3000);
        check("the segments go with the head", server(p -> { for (Entity e : p.serverLevel().getAllEntities()) if (e.getType() == type(T + "hellmuncher_body") && e.isAlive()) return false; return true; }));
        srv(p -> p.teleportTo(p.server.overworld(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0));
        sleep(1000);
    }
}
