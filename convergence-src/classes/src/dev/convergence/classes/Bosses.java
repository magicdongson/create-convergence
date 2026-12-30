package dev.convergence.classes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.mcreator.throwback.entity.HellmuncherBodyEntity;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** The numbers of Throwback's three bosses, from classes_bosses.json, and the body of the Hellmuncher. */
public final class Bosses {
    /** The most one wave of the Golem does before difficulty, armor and protection. */
    public static final float SHOCKWAVE = 16;
    private static final String DONE = "classes:numbers", LOST = "classes:lost";
    private static final double GAP = 4.25;
    private static Map<ResourceLocation, Map<Holder<Attribute>, Double>> numbers;

    private Bosses() {}

    private static Map<ResourceLocation, Map<Holder<Attribute>, Double>> numbers() {
        if (numbers != null) return numbers;
        var all = new HashMap<ResourceLocation, Map<Holder<Attribute>, Double>>();
        for (var mob : Classes.json("classes_bosses.json").getAsJsonObject("bosses").entrySet()) {
            var m = new HashMap<Holder<Attribute>, Double>();
            for (var a : mob.getValue().getAsJsonObject().entrySet()) m.put(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(a.getKey())).orElseThrow(), a.getValue().getAsDouble());
            all.put(ResourceLocation.parse(mob.getKey()), m);
        }
        return numbers = all;
    }

    /** Once in the life of a boss. Afterwards its health is its own, also when its chunk loads again. */
    @SubscribeEvent
    static void join(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof LivingEntity boss)) return;
        var mine = numbers().get(BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType()));
        if (mine == null || boss.getPersistentData().getBoolean(DONE)) return;
        boss.getPersistentData().putBoolean(DONE, true);
        mine.forEach((a, v) -> { var x = boss.getAttribute(a); if (x != null) x.setBaseValue(v); });
        boss.setHealth(boss.getMaxHealth());
    }

    private static Entity linked(LivingEntity body, String key) {
        String id = body.getPersistentData().getString(key);
        try { return id.isEmpty() ? null : ((ServerLevel) body.level()).getEntity(UUID.fromString(id)); } catch (IllegalArgumentException x) { return null; }
    }

    /** One tick of a segment: it hangs behind the one before it, and goes when the head has been gone for five seconds. */
    public static void follow(LivingEntity body) {
        var data = body.getPersistentData();
        // once the head is dead its segments stay dead, also after it is gone from the world
        if (data.getInt(LOST) > 100) { body.setHealth(0); return; }
        body.setHealth(body.getMaxHealth());
        body.setDeltaMovement(Vec3.ZERO);
        if (body.level().isClientSide) return;
        if (!(linked(body, "HeadUUID") instanceof LivingEntity head) || !head.isAlive()) {
            data.putInt(LOST, linked(body, "HeadUUID") != null ? 101 : data.getInt(LOST) + 1);
            return;
        }
        data.remove(LOST);
        Entity before = linked(body, "PrevUUID");
        if (before == null) before = head;
        body.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(before.getX(), before.getY() + before.getBbHeight() * 0.9, before.getZ()));
        Vec3 way = before.position().subtract(body.position());
        double far = way.length();
        if (far > 0) { Vec3 to = body.position().add(way.scale((far - GAP) / far)); body.teleportTo(to.x, to.y, to.z); }
    }

    /** What a segment takes, the head takes, once and with its armor. Throwback handed it on as damage that no armor stops, and rolled for a critical strike a second time. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void handOn(LivingDamageEvent.Pre e) {
        if (!(e.getEntity() instanceof HellmuncherBodyEntity body) || !(body.level() instanceof ServerLevel) || e.getSource().getEntity() == null) return;
        if (!(linked(body, "HeadUUID") instanceof LivingEntity head) || !head.isAlive()) return;
        Combat.forwarding = true;
        try { head.hurt(e.getSource(), e.getContainer().getNewDamage()); } finally { Combat.forwarding = false; }
    }
}
