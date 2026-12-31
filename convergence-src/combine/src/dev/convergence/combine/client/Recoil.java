package dev.convergence.combine.client;

import dev.convergence.combine.FusedGun;
import dev.convergence.combine.Mods;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The recoil of the combined guns. Each shot throws the picture up and aside by an amount of its gun, and it comes back by itself. Where the player
 *  aims never changes, so no hit depends on this setting, and the server knows nothing of it. */
final class Recoil {
    static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue RECOIL, BEHIND;
    static {
        var b = new ModConfigSpec.Builder();
        RECOIL = b.comment("How far the view kicks when a combined gun fires. 0 turns it off. Only the picture moves, never the aim.").defineInRange("recoil", 1.0, 0.0, 2.0);
        BEHIND = b.comment("How much of that is left in third person.").defineInRange("recoilThirdPerson", 0.3, 0.0, 1.0);
        SPEC = b.build();
    }
    /** Degrees. The view never leaves the aim by more, whatever fires. */
    private static final float MOST = 4;
    private static float up, side, roll, oldUp, oldSide, oldRoll, settle = 0.7F;
    private static int turn = 1;

    private static float strength() { return SPEC.isLoaded() ? RECOIL.get().floatValue() : 1; }
    /** How far the gun jumps in the hand. */
    static float hand(ItemStack s) {
        Mods.Stats m = Mods.of(s);
        return (float) (m.kick.num("hand", 1) * Math.sqrt(m.recoil)) * strength();
    }

    static void shot(LivingEntity who, Mods.Stats with) {
        if (who != Minecraft.getInstance().player) return;
        var r = who.getRandom();
        float much = (float) with.recoil;
        settle = (float) with.kick.num("settle", 0.7);
        turn = r.nextInt(4) == 0 ? turn : -turn; // mostly left, right, left
        add(much * (float) with.kick.num("up", 0.6) * (0.85F + r.nextFloat() * 0.3F), much * turn * (float) with.kick.num("side", 0.2) * (0.6F + r.nextFloat() * 0.8F), much * turn * (float) with.kick.num("roll", 0.3));
    }
    /** A scatter blast, a rocket or a ray: only the server knows when. */
    static void more(float size) {
        var p = Minecraft.getInstance().player;
        if (p == null || !(p.getMainHandItem().getItem() instanceof FusedGun)) return;
        Mods.Stats with = Mods.of(p.getMainHandItem());
        float much = (float) with.recoil * size;
        add(much * (0.5F + (float) with.kick.num("up", 0.6)), 0, much * turn * (float) with.kick.num("roll", 0.3));
    }
    private static void add(float u, float s, float r) {
        up = Math.min(MOST, up + u); side = Mth.clamp(side + s, -MOST / 2, MOST / 2); roll = Mth.clamp(roll + r, -MOST / 2, MOST / 2);
    }

    static void tick(ClientTickEvent.Pre e) {
        if (Minecraft.getInstance().isPaused()) return;
        oldUp = up; oldSide = side; oldRoll = roll;
        up *= settle; side *= settle; roll *= settle;
        if (Math.abs(up) + Math.abs(side) + Math.abs(roll) < 0.004F) up = side = roll = 0;
    }

    static void camera(ViewportEvent.ComputeCameraAngles e, float part, float much) {
        if (up == 0 && oldUp == 0 && side == 0) return;
        much *= strength();
        if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) much *= SPEC.isLoaded() ? BEHIND.get().floatValue() : 0.3F;
        if (much <= 0) return;
        e.setPitch(e.getPitch() - Mth.lerp(part, oldUp, up) * much);
        e.setYaw(e.getYaw() + Mth.lerp(part, oldSide, side) * much);
        e.setRoll(e.getRoll() + Mth.lerp(part, oldRoll, roll) * much);
    }
    private Recoil() {}
}
