package dev.convergence.weaponarts;

import net.celsiusqc.create_wt.items.custom.weapon_types.GlaiveItem;
import net.celsiusqc.create_wt.items.custom.weapon_types.HammerItem;
import net.celsiusqc.create_wt.items.custom.weapon_types.KatanaItem;
import net.celsiusqc.create_wt.items.custom.weapon_types.MaceItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The four weapons of Create Weaponry and the one move each has. All numbers are here.
 * windUp and cooldown in ticks; length and upswing are for Better Combat's movement: the blow lands after length * upswing.
 */
public enum Art {
    /** Wide Reap: a full circle that hurts at the blade's end and pushes away. Weak against whoever stands close. */
    GLAIVE("wide_reap", 7, 100, "bettercombat:two_handed_spin", 14, "glaive_slash_slow", 2.5, 1.0, 1.25, 0),
    /** Passing Cut: a dash that cuts everybody on the way. Afterwards the guard is open. */
    KATANA("passing_cut", 3, 120, "bettercombat:two_handed_slash_horizontal_right", 10, "katana_slash", 1.5, 1.6, 0.5, 0),
    /** Crack Armor: one heavy blow on one foe, whose armor counts for less. A miss costs just as much. */
    MACE("crack_armor", 10, 140, "bettercombat:one_handed_slam", 20, "mace_slam", 3.0, 1.1, 0.25, 1),
    /** Ground Slam: a wave along the ground. Slow, a hit taken breaks it, and it misses whoever is in the air. */
    HAMMER("ground_slam", 14, 160, "bettercombat:two_handed_slam_heavy", 28, "hammer_slam", 1.0, 0.8, 0, 0);

    /** Wide Reap: how far from the player the blade reaches, inside what distance only the shaft hits, and what each does. */
    static final double REAP = 4.5, SHAFT = 2;
    static final float REAP_POWER = 1.1F, SHAFT_POWER = 0.4F;
    static final double REAP_PUSH = 0.9;
    /** Passing Cut: push forward, how long it cuts, how wide, how strong; how long the guard stays open and what that costs. */
    static final double DASH = 1.7, DASH_WIDTH = 1.1;
    static final int DASH_TICKS = 6, OPEN_TICKS = 20;
    static final float DASH_POWER = 1.5F, OPEN = 1.3F;
    /** Crack Armor: strength, half angle, and how long the armor stays cracked. */
    static final float CRACK_POWER = 1.3F;
    static final double CRACK_ANGLE = 40;
    static final int CRACKED = 120;
    /** Ground Slam: reach, half angle, strength near and far, throw upwards, slowness in ticks. */
    static final double SLAM = 5.5, SLAM_ANGLE = 55, SLAM_UP = 0.45;
    static final float SLAM_NEAR = 1.3F, SLAM_FAR = 0.7F;
    static final int SLAM_SLOW = 40;
    /** Bosses and the like: thrown and cracked less. */
    static final float BIG = 150;

    final String move, animation, sound;
    final int windUp, cooldown, length;
    /** Balance of the weapon itself: damage on top of the mod's own, blows a second, reach and knockback instead of the mod's own. */
    final double damage, speed, reach, knockback;

    Art(String move, int windUp, int cooldown, String animation, int length, String sound, double damage, double speed, double reach, double knockback) {
        this.move = move; this.windUp = windUp; this.cooldown = cooldown; this.animation = animation; this.length = length; this.sound = sound;
        this.damage = damage; this.speed = speed; this.reach = reach; this.knockback = knockback;
    }

    float upswing() { return (float) windUp / length; }
    ResourceLocation swing() { return ResourceLocation.fromNamespaceAndPath("bettercombat", sound); }

    public static Art of(Item i) {
        return i instanceof GlaiveItem ? GLAIVE : i instanceof KatanaItem ? KATANA : i instanceof MaceItem ? MACE : i instanceof HammerItem ? HAMMER : null;
    }
}
