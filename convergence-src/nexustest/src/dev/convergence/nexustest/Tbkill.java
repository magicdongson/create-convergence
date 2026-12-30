package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

/** Shots of Throwback's own bows and guns with and without the ranged number, and a real death of each of its bosses with what it leaves. */
final class Tbkill {
    /** what left the bow: the damage it carries (times its speed is what it does; the speed of pellets varies) */
    private static final List<Double> SHOTS = java.util.Collections.synchronizedList(new ArrayList<>());

    static void main(BlockPos o, Map<Integer, Double> hurt) throws Exception {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (e.getLevel().isClientSide || !(e.getEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow a) || !(a.getOwner() instanceof ServerPlayer p)) return;
            SHOTS.add(a.getBaseDamage());
            log("shot " + BuiltInRegistries.ENTITY_TYPE.getKey(a.getType()) + " base " + f(a.getBaseDamage()) + " speed " + f(a.getDeltaMovement().length()) + " critical " + a.isCritArrow() + " ranged " + f(p.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("throwback:ranged_damage")).orElseThrow())) + " own " + a.getPersistentData().getBoolean("classes:own_ranged"));
        });
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0); });
        for (String s : List.of("minecraft:bow", "throwback:wooden_slingshot", "throwback:thunderbow", "throwback:netherite_repeater", "throwback:blood_gold_repeater", "throwback:big_iron", "throwback:musket", "throwback:scattergun")) {
            double plain = shoot(o, s, 0, hurt), more = shoot(o, s, 0.5, hurt);
            log(s + ": target lost " + f(plain) + ", with 50% ranged damage " + f(more));
            if (!s.equals("minecraft:bow")) { check(s + " shoots " + f(PLAIN[0]) + ", with 50% ranged damage " + f(PLAIN[1]) + ", and hits", plain > 0 && more > 0 && Math.abs(PLAIN[1] / PLAIN[0] - 1.5) < 0.03); continue; }
            check(s + " with 50% ranged damage: " + f(plain) + " becomes " + f(more), s.equals("minecraft:bow") ? plain >= 6 && plain <= 11 && more >= 9 && more <= 16.5 /* the game's own dice */ : plain > 0 && Math.abs(more / plain - 1.5) < 0.12);
        }
        srv(p -> p.getAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("throwback:ranged_damage")).orElseThrow()).removeModifier(ResourceLocation.parse("nexustest:shot")));
        for (String s : List.of("redstone_golem", "frightener", "hellmuncher_head")) kill(s, o);
    }

    private static final double[] PLAIN = new double[2];
    private static String f(double d) { return String.format(java.util.Locale.ROOT, "%.2f", d); }

    private static double shoot(BlockPos o, String id, double ranged, Map<Integer, Double> hurt) throws Exception {
        int target = server(p -> {
            var l = p.serverLevel();
            for (Entity e : l.getEntities(p, p.getBoundingBox().inflate(64))) e.discard();
            p.getInventory().clearContent(); p.getInventory().selected = 0;
            p.setItemInHand(InteractionHand.MAIN_HAND, item(id, 1));
            int slot = 9;
            for (String a : List.of("minecraft:arrow", "throwback:musket_balls", "throwback:rock")) p.getInventory().setItem(slot++, item(a, 64));
            var a = p.getAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("throwback:ranged_damage")).orElseThrow());
            var name = ResourceLocation.parse("nexustest:shot"); a.removeModifier(name); if (ranged > 0) a.addTransientModifier(new AttributeModifier(name, ranged, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            p.getAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("throwback:critical_strike_chance")).orElseThrow()).setBaseValue(0);
            LivingEntity m = (LivingEntity) EntityType.HUSK.create(l); m.moveTo(o.getX() + .5, o.getY(), o.getZ() + 5.5, 180, 0); ((Mob) m).setNoAi(true);
            m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); m.setHealth(1000); m.getAttribute(Attributes.ARMOR).setBaseValue(0); m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            l.addFreshEntity(m); return m.getId();
        });
        hurt.clear(); sleep(1500); SHOTS.clear();
        run(() -> { mc.player.setYRot(0); mc.player.setXRot(4); mc.player.getInventory().selected = 0; KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); });
        sleep(id.endsWith("bow") || id.endsWith("slingshot") ? 3500 : 250);
        run(() -> mc.options.keyUse.setDown(false)); sleep(1500);
        PLAIN[ranged > 0 ? 1 : 0] = SHOTS.isEmpty() ? 0 : SHOTS.get(0);
        return hurt.getOrDefault(target, 0.0);
    }

    private static void kill(String name, BlockPos o) throws Exception {
        boolean nether = name.startsWith("hell"), bags = ModList.get().isLoaded("bossbags");
        srv(p -> {
            for (Entity e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(64))) e.discard();
            p.getInventory().clearContent(); p.setGameMode(nether ? GameType.CREATIVE : GameType.SURVIVAL); p.setInvulnerable(true);
            if (nether) p.teleportTo(p.server.getLevel(Level.NETHER), 0.5, 100, 0.5, 0, 0);
        });
        sleep(nether ? 4000 : 500);
        int id = server(p -> {
            LivingEntity b = (LivingEntity) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("throwback:" + name)).spawn(p.serverLevel(), p.blockPosition().offset(0, 0, 8), MobSpawnType.MOB_SUMMONED);
            return b.getId();
        });
        sleep(2500);
        String[] end = {"alive"};
        for (int i = 0; i < 80 && end[0].equals("alive"); i++) {
            end[0] = server(p -> { if (!(p.serverLevel().getEntity(id) instanceof LivingEntity b) || b.isDeadOrDying()) return "dead"; b.invulnerableTime = 0; b.hurt(p.damageSources().playerAttack(p), 60); return "alive"; });
            sleep(400);
        }
        sleep(9000);
        Map<String, Integer> left = server(p -> {
            var got = new TreeMap<String, Integer>(); var all = new ArrayList<ItemStack>(p.getInventory().items);
            for (Entity e : p.serverLevel().getAllEntities()) if (e instanceof ItemEntity i) all.add(i.getItem());
            for (ItemStack s : all) if (!s.isEmpty()) got.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum);
            return got;
        });
        check(name + " is " + end[0] + " and leaves " + left, end[0].equals("dead") && !left.isEmpty());
        if (bags) {
            check(name + ": one bag of ours, none of Throwback's", left.entrySet().stream().filter(e -> e.getKey().startsWith("bossbags:")).mapToInt(Map.Entry::getValue).sum() == 1 && left.keySet().stream().noneMatch(s -> s.startsWith("throwback:") && s.contains("treasure_bag")));
            Map<String, Integer> in = server(p -> {
                for (Entity e : p.serverLevel().getAllEntities()) if (e instanceof ItemEntity i && BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getNamespace().equals("bossbags")) { p.setItemInHand(InteractionHand.MAIN_HAND, i.getItem().copy()); i.discard(); break; }
                for (int i = 0; i < 36; i++) { ItemStack s = p.getInventory().getItem(i); if (BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("bossbags")) { p.getInventory().setItem(i, ItemStack.EMPTY); p.setItemInHand(InteractionHand.MAIN_HAND, s); break; } }
                p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND);
                var got = new TreeMap<String, Integer>(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) got.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum); return got;
            });
            check(name + "'s bag held " + in, in.keySet().stream().anyMatch(s -> s.startsWith("throwback:")));
        }
        if (nether) srv(p -> p.teleportTo(p.server.overworld(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0));
        sleep(1000);
    }
}
