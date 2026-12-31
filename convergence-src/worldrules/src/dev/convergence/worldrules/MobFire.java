package dev.convergence.worldrules;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Mobs hurt with fire, but set none to the land: not with fireballs, breath, burning explosions or lightning of their own. Everything is asked in one place, where a fire block would be put into the world, so it holds for
 *  mobs of every mod. Players, their pets and summons, machines, dispensers, lava, thunderstorms and fire that already burns are as before. */
public final class MobFire {
    static ModConfigSpec.BooleanValue ALLOWED;
    /** In the data of something without an owner, such as a bolt of lightning, that came into the world in a mob's turn. */
    private static final String BORN = "worldrules:of_mob";
    /** How often it was refused, for the test. */
    public static int refused;

    private MobFire() {}

    static void config(ModConfigSpec.Builder b) {
        b.push("mob_fire");
        ALLOWED = b.comment("true: attacks of mobs set blocks on fire, as without this mod. Their damage to creatures is the same either way.").define("mobsIgniteBlocks", false);
        b.pop();
    }

    /** Asked for every block that changes, so the cheap question comes first. */
    public static boolean refuses(Level level, BlockState state) {
        if (!(state.getBlock() instanceof BaseFireBlock) && !state.is(BlockTags.FIRE)) return false;
        if (!(level instanceof ServerLevel l) || !l.getServer().isSameThread() || ALLOWED.get() || !ofMob(Blame.turn(), 0)) return false;
        refused++;
        return true;
    }

    private static boolean ofMob(Entity e, int deep) {
        if (e == null || e instanceof Player || deep > 5) return false;
        if (e instanceof LivingEntity) return e instanceof Mob && !(e instanceof OwnableEntity o && o.getOwnerUUID() != null) && Blame.owner(e) == null;
        if (!(e instanceof LightningBolt) && e instanceof TraceableEntity t && t.getOwner() instanceof Entity by && by != e) return ofMob(by, deep + 1);
        return e.getPersistentData().getBoolean(BORN);
    }

    /** Projectiles keep the flag too: their owner may be gone when they land. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void born(EntityJoinLevelEvent e) {
        Entity x = e.getEntity();
        if (e.loadedFromDisk() || x instanceof LivingEntity || x instanceof ItemEntity || !(e.getLevel() instanceof ServerLevel l) || !l.getServer().isSameThread()) return;
        if (x instanceof TraceableEntity t && t.getOwner() != null ? ofMob(t.getOwner(), 0) : ofMob(Blame.turn(), 0)) x.getPersistentData().putBoolean(BORN, true);
    }
}
