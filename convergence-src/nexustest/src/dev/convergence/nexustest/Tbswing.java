package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import java.util.Map;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;

/** Every melee weapon of Throwback, one by one: its numbers, a real click on a mob in front, one of its pictures in each view. The pictures swing_* have to be looked at. */
final class Tbswing {
    private static BlockPos o;
    private static Map<Integer, Double> hurt;
    private static Map<Integer, Integer> times;

    static void main(BlockPos at, Map<Integer, Double> h, Map<Integer, Integer> t) throws Exception {
        o = at; hurt = h; times = t;
        srv(p -> { p.serverLevel().setDayTime(6000); p.getAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(net.minecraft.resources.ResourceLocation.parse("throwback:critical_strike_chance")).orElseThrow()).setBaseValue(0); });
        var data = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(Class.forName("dev.convergence.classes.Classes").getResourceAsStream("/classes_gear.json"))).getAsJsonObject().getAsJsonObject("weapons");
        models();
        if (System.getProperty("nexustest.script", "").endsWith("models")) return;
        for (String s : List.of("dark_blade", "enchanted_sword")) wall("throwback:" + s);
        for (var w : data.entrySet()) one(w.getKey(), w.getValue().getAsJsonArray().get(0).getAsDouble(), w.getValue().getAsJsonArray().get(1).getAsDouble());
        for (String s : List.of("ruby_tool_sword", "ruby_tool_axe", "ruby_tool_pickaxe", "ruby_tool_shovel", "ruby_tool_hoe", "blood_gold_pickaxe", "blood_gold_shovel", "blood_gold_hoe")) one("throwback:" + s, -1, -1);
        for (String s : List.of("wooden_slingshot", "thunderbow", "netherite_repeater", "big_iron", "musket", "scattergun", "copper_wand", "the_seer", "soul_tome")) picture("throwback:" + s);
    }

    private static void clear() { srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(48))) e.discard(); }); hurt.clear(); times.clear(); }
    private static int put(double z) {
        return server(p -> {
            LivingEntity m = EntityType.HUSK.create(p.serverLevel()); ((net.minecraft.world.entity.Mob) m).setNoAi(true); ((net.minecraft.world.entity.Mob) m).setPersistenceRequired();
            m.moveTo(o.getX() + .5, o.getY(), o.getZ() + .5 + z, 180, 0); m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); m.setHealth(1000); m.getAttribute(Attributes.ARMOR).setBaseValue(0); m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            p.serverLevel().addFreshEntity(m); return m.getId();
        });
    }
    private static void hold(String id) {
        srv(p -> { p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 8); p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, item(id, 1)); p.getCooldowns().removeCooldown(p.getMainHandItem().getItem()); });
        until(() -> BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(id), 3000);
        run(() -> mc.player.getInventory().selected = 0);
        sleep(2600);
    }

    private static void one(String id, double damage, double speed) {
        String name = id.split(":")[1];
        clear(); run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        int near = put(1.9), far = put(7);
        hold(id);
        double[] n = server(p -> new double[]{p.getAttributeValue(Attributes.ATTACK_DAMAGE), p.getAttributeValue(Attributes.ATTACK_SPEED), p.entityInteractionRange()});
        var way = server(p -> { var a = WeaponRegistry.getAttributes(item(id, 1)); return a == null ? "none" : a.attacks().length + " blows, first " + a.attacks()[0].animation() + ", " + (a.isTwoHanded() ? "two hands" : "one hand"); });
        run(() -> KeyMapping.click(mc.options.keyAttack.getKey()));
        sleep(220); shot("swing_" + name + "_1st");
        sleep(1600);
        double d = hurt.getOrDefault(near, 0.0), b = hurt.getOrDefault(far, 0.0); int hits = times.getOrDefault(near, 0);
        boolean numbers = damage < 0 || Math.abs(n[0] - damage) < 0.01 && Math.abs(n[1] - speed) < 0.01;
        check(String.format("%s: %.1f damage, %.2f a second = %.1f, reach %.1f; %s; one click did %.2f in %d hits, %.2f at 7 blocks", name, n[0], n[1], n[0] * n[1], n[2], way, d, hits, b), numbers && !way.equals("none") && d > 0);
        run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); sleep(900);
        run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(200); shot("swing_" + name + "_3rd"); sleep(700);
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
    }

    /** The five whose model files gave errors or warnings in the log: a real model in the hand and a picture of their own in the hotbar. */
    private static void models() {
        var all = List.of("eviscerator", "big_iron", "blood_gold_spear", "musket", "scattergun", "storm_spear");
        for (String s : all) {
            String got = client(() -> { var m = mc.getItemRenderer().getModel(item("throwback:" + s, 1), mc.level, mc.player, 0); var none = mc.getModelManager().getMissingModel();
                int quads = 0; var hand = m.applyTransform(net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, new com.mojang.blaze3d.vertex.PoseStack(), false);
                var sprites = new java.util.TreeSet<String>();
                for (var side : new net.minecraft.core.Direction[]{null, net.minecraft.core.Direction.UP, net.minecraft.core.Direction.DOWN, net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.WEST})
                    for (var q : hand.getQuads(null, side, net.minecraft.util.RandomSource.create(1))) { quads++; sprites.add(q.getSprite().contents().name().toString()); }
                return (m == none || quads == 0 || sprites.contains("minecraft:missingno") || hand.getParticleIcon().contents().name().getPath().equals("missingno") ? "wrong " : "ok ") + quads + " faces of " + sprites + ", particle " + hand.getParticleIcon().contents().name(); });
            check("model of " + s + " in the hand: " + got, got.startsWith("ok"));
        }
        srv(p -> { for (int i = 0; i < all.size(); i++) p.getInventory().setItem(i, item("throwback:" + all.get(i), 1)); }); sleep(900); shot("model_hotbar");
        for (String s : all) picture("throwback:" + s);
        srv(p -> p.getInventory().clearContent());
    }

    /** The beam of a sword stops at a wall. */
    private static void wall(String id) {
        double part = id.endsWith("dark_blade") ? 0.25 : 0.33;
        clear(); int open = put(6);
        hold(id); run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(1500);
        double full = server(p -> p.getAttributeValue(Attributes.ATTACK_DAMAGE)), beam = hurt.getOrDefault(open, 0.0);
        check(id + "'s beam does " + beam + " of " + full + " at 6 blocks, " + times.getOrDefault(open, 0) + " time(s) in one click", Math.abs(beam - full * part) < 0.05);
        clear(); int behind = put(6);
        srv(p -> { for (int x = -3; x <= 3; x++) for (int y = 0; y < 5; y++) p.serverLevel().setBlock(o.offset(x, y, 4), Blocks.STONE.defaultBlockState(), 3); });
        hold(id); run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); sleep(1500);
        check(id + " does nothing behind a wall: " + hurt.getOrDefault(behind, 0.0), hurt.getOrDefault(behind, 0.0) == 0);
        srv(p -> { for (int x = -3; x <= 3; x++) for (int y = 0; y < 5; y++) p.serverLevel().setBlock(o.offset(x, y, 4), Blocks.AIR.defaultBlockState(), 3); });
    }

    private static void picture(String id) {
        clear(); put(5); hold(id); String name = id.split(":")[1];
        boolean melee = List.of("eviscerator", "blood_gold_spear", "storm_spear").contains(name);
        check(id + (melee ? " is" : " is not") + " swung by Better Combat", server(p -> { var a = WeaponRegistry.getAttributes(item(id, 1)); return melee == (a != null && a.attacks() != null && a.attacks().length > 0); }));
        shot("hold_" + name + "_1st"); run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); sleep(500); shot("hold_" + name + "_3rd"); run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
    }
}
