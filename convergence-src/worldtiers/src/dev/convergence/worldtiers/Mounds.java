package dev.convergence.worldtiers;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Cloggers on land that is already there. Undead Revamped puts the hidden one that wakes into a Clogger into one of 700 new chunks and never into an old one, so an explored world runs
 * out of them. The land that is generated ahead for the far view counts as explored too. Here one digs itself in from time to time: the same hidden one, in the same dimension, on
 * the surface, out of sight of the players and away from what they built. New land keeps its own.
 */
public final class Mounds {
    static final ResourceLocation HIDDEN = ResourceLocation.fromNamespaceAndPath("undead_revamp2", "invisiclogger"), CLOGGER = ResourceLocation.fromNamespaceAndPath("undead_revamp2", "clogger");
    /** Every ten seconds a throw of the dice. Each may try some places, since most of them are water, lit or somebody's garden. */
    private static final int EVERY = 200, TRIES = 12, NEAR = 40, FAR = 96, APART = 160;

    private Mounds() {}

    @SubscribeEvent
    static void tick(ServerTickEvent.Post e) {
        var server = e.getServer();
        int minutes = Config.MOUNDS.get();
        if (minutes == 0 || server.getTickCount() % EVERY != 77) return;
        ServerLevel level = server.overworld();
        List<ServerPlayer> there = level.getPlayers(p -> !p.isSpectator() && p.isAlive());
        // one throw for the world, not for each player: a full server does not get more of them than a single player
        if (!there.isEmpty() && level.random.nextInt(Math.max(1, minutes * 1200 / EVERY)) == 0) dig(level, there.get(level.random.nextInt(there.size())));
    }

    /** Tries to hide one near this player. Null if there is no good place, or no room for another monster. */
    public static Mob dig(ServerLevel level, ServerPlayer near) {
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(HIDDEN) || level.getDifficulty() == Difficulty.PEACEFUL || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return null;
        var state = level.getChunkSource().getLastSpawnState();
        // the same limit the game has for its monsters: 70 in the 17 by 17 chunks around a player, more when players are apart
        if (state != null && state.getMobCategoryCounts().getInt(MobCategory.MONSTER) >= MobCategory.MONSTER.getMaxInstancesPerChunk() * state.getSpawnableChunkCount() / 289) return null;
        for (int i = 0; i < TRIES; i++) {
            BlockPos at = place(level, near.blockPosition());
            if (at == null) continue;
            var type = (EntityType<?>) BuiltInRegistries.ENTITY_TYPE.get(HIDDEN);
            if (!(type.spawn(level, at, MobSpawnType.NATURAL) instanceof Mob m)) return null;
            m.setPersistenceRequired();
            WorldTiers.LOG.debug("a Clogger dug itself in at {}", at);
            return m;
        }
        return null;
    }

    private static BlockPos place(ServerLevel level, BlockPos from) {
        RandomSource r = level.random;
        double turn = r.nextDouble() * Math.PI * 2, far = NEAR + r.nextDouble() * (FAR - NEAR);
        int x = from.getX() + (int) (Math.cos(turn) * far), z = from.getZ() + (int) (Math.sin(turn) * far);
        if (!level.isPositionEntityTicking(new BlockPos(x, 0, z))) return null;
        BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
        return fits(level, at) ? at : null;
    }

    /** Natural ground under open sky, dark at night, nothing of anybody's near and no other of its kind. */
    public static boolean fits(ServerLevel level, BlockPos at) {
        BlockState ground = level.getBlockState(at.below());
        if (!(ground.is(BlockTags.DIRT) || ground.is(BlockTags.SAND) || ground.is(BlockTags.TERRACOTTA) || ground.is(BlockTags.BASE_STONE_OVERWORLD)) || !ground.isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP)) return false;
        for (int y = 0; y < 3; y++) {
            BlockState s = level.getBlockState(at.above(y));
            if (!s.getFluidState().isEmpty() || !s.getCollisionShape(level, at.above(y)).isEmpty()) return false;
        }
        if (level.getBrightness(LightLayer.BLOCK, at) > 0) return false;
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.distanceToSqr(at.getX(), at.getY(), at.getZ()) < (NEAR - 8) * (NEAR - 8)) return false;
        // a chest, a machine, a bed: somebody lives here
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            var chunk = level.getChunkSource().getChunkNow((at.getX() >> 4) + x, (at.getZ() >> 4) + z);
            if (chunk == null || !chunk.getBlockEntities().isEmpty()) return false;
        }
        if (level.isVillage(at) || level.structureManager().getStructureWithPieceAt(at, StructureTags.VILLAGE).isValid()) return false;
        return level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(at).inflate(APART), x -> { var id = BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()); return id.equals(HIDDEN) || id.equals(CLOGGER); }).isEmpty();
    }
}
