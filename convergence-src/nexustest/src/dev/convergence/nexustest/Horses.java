package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhFeature;
import icy.betterhorses.net.BhHorseCombatAlert;
import icy.betterhorses.net.HorseTracker;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.feature.HorseCombat;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

/** No horse or zebra hurts a player, wild or owned by another, and none fights for its owner. Each is also done with the two settings on, or a pass would prove nothing. */
final class Horses {
    static final String[] KINDS = {"minecraft:horse", "icys-better-horses:mustang_horse", "icys-better-horses:zebra_horse", "naturalist:zebra", "minecraft:donkey"};
    static UUID one, foe;

    @SuppressWarnings("unchecked")
    static void set(BhFeature f, boolean on) {
        try { var m = BhConfig.class.getDeclaredField("features"); m.setAccessible(true); ((Map<BhFeature, Boolean>) m.get(null)).put(f, on); }
        catch (ReflectiveOperationException x) { throw new IllegalStateException(x); }
    }
    static void both(boolean on) { srv(p -> { set(BhFeature.HORSE_PVP, on); set(BhFeature.HORSE_DEFEND, on); }); }

    static void clear() { srv(p -> { p.stopRiding(); for (Entity e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(48), x -> !(x instanceof net.minecraft.world.entity.player.Player))) e.discard(); }); sleep(300); }

    /** A horse becomes a breed when it appears, so it is found again by its place. */
    static AbstractHorse horse(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(AbstractHorse.class, p.getBoundingBox().inflate(48), x -> !x.isRemoved()).stream().findFirst().orElse(null);
    }

    static boolean make(String kind, double away) {
        clear();
        srv(p -> {
            var e = (Mob) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(kind)).create(p.serverLevel());
            e.moveTo(p.getX() + away, p.getY(), p.getZ(), -90, 0); e.setYBodyRot(-90); e.setYHeadRot(-90);
            p.serverLevel().addFreshEntity(e);
        });
        return until(() -> server(p -> horse(p) != null && ((IHorseData) horse(p)).bh_getBreedKey() != null), 5000);
    }

    /** The player stands behind it and hits it, `times` times. How much health that costs the player. */
    static float kicked(boolean owned) {
        float[] lost = {0};
        for (int i = 0; i < 8; i++) {
            srv(p -> {
                var h = horse(p); if (h == null) return;
                h.setNoAi(true); h.setHealth(h.getMaxHealth()); h.invulnerableTime = 0;
                if (owned) { h.setTamed(true); ((IHorseData) h).bh_setOwner(UUID.nameUUIDFromBytes(new byte[] {7})); }
                h.moveTo(p.getX() + 1.6, p.getY(), p.getZ(), -90, 0); h.setYBodyRot(-90); h.setYHeadRot(-90);
                p.setHealth(p.getMaxHealth()); p.invulnerableTime = 0; p.getFoodData().setFoodLevel(10);
                float was = p.getHealth();
                h.hurt(p.damageSources().playerAttack(p), 1);
                lost[0] += was - p.getHealth();
                p.setDeltaMovement(0, 0, 0);
            });
            sleep(120);
        }
        return lost[0];
    }

    /** A charge or a kick aimed at the player directly, as a rider or a guarding horse does it. */
    static float struck() {
        return server(p -> {
            var h = horse(p); float sum = 0;
            for (int i = 0; i < 2; i++) {
                p.setHealth(p.getMaxHealth()); p.invulnerableTime = 0; float was = p.getHealth();
                if (i == 0) HorseCombat.strike(p.serverLevel(), h, (IHorseData) h, p); else HorseCombat.chargeStrike(p.serverLevel(), h, (IHorseData) h, p);
                sum += was - p.getHealth();
            }
            p.setHealth(p.getMaxHealth()); p.setDeltaMovement(0, 0, 0);
            return sum;
        });
    }

    /** The player's own horse with the best bond, and a husk that stands still and gets rouse()d against, as when it hits the player. */
    static float defended() {
        srv(p -> {
            var h = horse(p); h.setNoAi(false); h.tameWithName(p); var d = (IHorseData) h; d.bh_setOwner(p.getUUID()); d.bh_setBond(100); HorseTracker.register(h);
            var z = (Mob) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("minecraft:iron_golem")).create(p.serverLevel());
            z.setNoAi(true); z.moveTo(p.getX() - 6, p.getY(), p.getZ(), 0, 0); p.serverLevel().addFreshEntity(z); foe = z.getUUID();
        });
        sleep(400);
        srv(p -> { var z = (LivingEntity) p.serverLevel().getEntity(foe); p.setHealth(p.getMaxHealth()); p.invulnerableTime = 0; p.hurt(p.damageSources().mobAttack(z), 1); });
        boolean aimed = until(() -> server(p -> horse(p) != null && ((IHorseData) horse(p)).bh_getCombatTarget() != null), 1500);
        until(() -> server(p -> { var z = (LivingEntity) p.serverLevel().getEntity(foe); return z == null || z.getHealth() < z.getMaxHealth(); }), 9000);
        return server(p -> { var z = (LivingEntity) p.serverLevel().getEntity(foe); return z == null ? 999f : z.getMaxHealth() - z.getHealth(); }) + (aimed ? 0.01f : 0);
    }

    static void main() throws Exception {
        create();
        close();
        srv(p -> { p.setInvulnerable(false); p.getInventory().clearContent(); p.server.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_NATURAL_REGENERATION).set(false, p.server);
            p.serverLevel().setDayTime(6000); p.server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true); });
        check("the pack's file says no to both: pvp " + BhFeature.HORSE_PVP.on() + ", defend " + BhFeature.HORSE_DEFEND.on(), !BhFeature.HORSE_PVP.on() && !BhFeature.HORSE_DEFEND.on());
        check("horses still fight for a rider: combat, charge and kick are on", BhConfig.horseCombatEnabled() && BhFeature.HORSE_CHARGE.on() && BhFeature.HORSE_KICK.on());
        for (String kind : KINDS) for (boolean on : new boolean[] {true, false}) {
            if (!make(kind, 1.6)) { check(kind + " appears as a breed", false); break; }
            both(on);
            float wild = kicked(false), owned = kicked(true), struck = struck();
            String s = kind + (on ? ", settings on" : ", as shipped") + ": hit while wild it takes " + wild + " health, another's " + owned + ", kick and charge " + struck;
            check(s, on ? wild > 0 && owned > 0 && struck > 0 : wild == 0 && owned == 0 && struck == 0);
            float d = make(kind, 4) ? defended() : -1;
            check(kind + (on ? ", settings on" : ", as shipped") + ": it costs its owner's enemy " + d + " health", on ? d > 0.02f : d == 0);
        }
        both(false);
        clear();
        String s = server(p -> {
            var z = (LivingEntity) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("minecraft:husk")).create(p.serverLevel());
            return HorseCombat.mayTarget(p) + " " + HorseCombat.mayTarget(z);
        });
        check("a charge may hit a player, a monster: " + s, s.equals("false true"));
    }
}
