package dev.convergence.worldtiers;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** Which mobs may spawn in the wild. Spawners, structures' own mobs, summons and commands are left alone. */
final class SpawnGate {
    private static final String GUEST = "worldtiers:guest";

    private SpawnGate() {}

    private static boolean wild(MobSpawnType t) { return t == MobSpawnType.NATURAL || t == MobSpawnType.CHUNK_GENERATION; }

    /** A refused spawn is a lost turn, not a turn for another mob. So a low tier is calmer and not merely different. */
    @SubscribeEvent
    static void check(MobSpawnEvent.SpawnPlacementCheck e) {
        if (!wild(e.getSpawnType()) || !e.getPlacementCheckResult()) return;
        var gate = Tiers.now.gates().get(e.getEntityType());
        if (gate == null || !Config.GATE.get() && !gate.plain()) return;  // without its gate a mob with no rule of its own would appear in the air and by day
        if (judge(e.getEntityType(), e.getLevel(), e.getPos()) != TierRules.Verdict.ALLOWED && !lair(e.getEntityType(), e.getLevel(), e.getPos()))
            e.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
    }

    static TierRules.Verdict judge(EntityType<?> type, ServerLevelAccessor level, BlockPos pos) {
        var gate = Tiers.now.gates().get(type);
        if (gate == null) return TierRules.Verdict.ALLOWED;
        return TierRules.judge(gate, TierData.current, level.getBrightness(LightLayer.BLOCK, pos),
                !gate.plain() || SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level, pos, type), !gate.plain() || Monster.isDarkEnoughToSpawn(level, pos, level.getRandom()), Config.LIGHT.get());
    }

    private static long patrolTurn = -1;
    private static boolean patrolComes;

    /** The mod that sends a patrol rolls first, this thins it out. Its members join in one tick, so one roll decides for all of them.
     *  Thaumaturge asks no spawn event about its patrols, so they are met at the door of the world. */
    @SubscribeEvent
    static void patrol(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() || !(e.getLevel() instanceof ServerLevel level) || !(e.getEntity() instanceof Mob mob) || mob.getSpawnType() != MobSpawnType.PATROL || !Config.GATE.get()) return;
        var rule = Tiers.now.patrols().get(mob.getType());
        if (rule == null) return;
        if (patrolTurn != level.getGameTime()) {
            patrolTurn = level.getGameTime();
            double share = rule.share(TierData.current, level.getDayTime() / 24000L);
            patrolComes = level.getRandom().nextDouble() < share;
            WorldTiers.LOG.info("World tiers: a patrol of {} {} (tier {}, day {}, share {})", mob.getType().toShortString(), patrolComes ? "comes" : "is held back", TierData.current, level.getDayTime() / 24000L, share);
        }
        if (!patrolComes) e.setCanceled(true);
    }

    /** Whether a structure here names this mob as its own, like the necromancers of the catacombs. */
    static boolean lair(EntityType<?> type, ServerLevelAccessor accessor, BlockPos pos) {
        if (!(accessor instanceof ServerLevel level)) return false;
        var structures = level.structureManager();
        for (var structure : structures.getAllStructuresAt(pos).keySet()) {
            var own = structure.spawnOverrides().get(type.getCategory());
            if (own == null || own.spawns().unwrap().stream().noneMatch(s -> s.type == type)) continue;
            if (own.boundingBox() == StructureSpawnOverride.BoundingBoxType.PIECE ? structures.getStructureWithPieceAt(pos, structure).isValid() : structures.getStructureAt(pos, structure).isValid()) return true;
        }
        return false;
    }

    /** Adds the mobs of the open tiers to the choice. The limit on how many monsters live at once stays the game's own. */
    @SubscribeEvent
    static void choice(LevelEvent.PotentialSpawns e) {
        if (e.getMobCategory() != MobCategory.MONSTER || !(e.getLevel() instanceof ServerLevel level) || !Config.GUESTS.get()) return;
        if (e.getSpawnerDataList().isEmpty()) return;  // a place meant to have no monsters stays so
        for (var g : Tiers.now.guests()) if (here(g, level, e.getPos())) e.addSpawnerData(g.spawn());
    }

    static boolean here(Tiers.Guest g, ServerLevel level, BlockPos pos) {
        if (TierData.current < g.tier() || !g.lives(level.getBiome(pos)) || g.sky() && !level.canSeeSky(pos)) return false;
        if (g.structure() == null) return true;
        var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(g.structure());
        return structure != null && level.structureManager().getStructureWithPieceAt(pos, structure).isValid();
    }

    /** Remembers who came as a guest, and brings the escort. */
    @SubscribeEvent
    static void arrive(FinalizeSpawnEvent e) {
        if (e.getSpawnType() != MobSpawnType.NATURAL || !(e.getLevel() instanceof ServerLevel level) || !Config.GUESTS.get()) return;
        Mob mob = e.getEntity();
        for (var g : Tiers.now.guests()) {
            if (g.spawn().type != mob.getType() || !here(g, level, mob.blockPosition())) continue;
            mob.getPersistentData().putString(GUEST, g.id().toString());
            // on the next turn, when the mob itself is in the world: spawning in the middle of a spawn would repeat this event
            if (g.escort() != null) level.getServer().tell(new net.minecraft.server.TickTask(level.getServer().getTickCount() + 1, () -> escort(g, level, mob)));
            return;
        }
    }

    private static void escort(Tiers.Guest g, ServerLevel level, Mob mob) {
        if (!mob.isAlive() || mob.isRemoved()) return;
        for (int i = 0; i < g.escorts(); i++)
            if (g.escort().spawn(level, mob.blockPosition(), MobSpawnType.REINFORCEMENT) instanceof Mob m) m.getPersistentData().putString(GUEST, g.id().toString());
    }

    private static Tiers.Guest guest(net.minecraft.world.entity.Entity mob) {
        if (!mob.getPersistentData().contains(GUEST)) return null;
        String id = mob.getPersistentData().getString(GUEST);
        return Tiers.now.guests().stream().filter(g -> g.id().toString().equals(id)).findFirst().orElse(null);
    }

    /** A Citadel Keeper who walks outside is no way to netherite. */
    @SubscribeEvent
    static void drops(LivingDropsEvent e) {
        var g = guest(e.getEntity());
        if (g == null || g.noDrops().isEmpty()) return;
        Set<ResourceLocation> none = g.noDrops();
        e.getDrops().removeIf(i -> none.contains(BuiltInRegistries.ITEM.getKey(i.getItem().getItem())));
    }

    /** Some mods keep their monsters in Peaceful, which is right for a lair but not for a guest. */
    @SubscribeEvent
    static void peace(MobDespawnEvent e) {
        if (e.getEntity().level().getDifficulty() == Difficulty.PEACEFUL && !e.getEntity().hasCustomName() && e.getEntity().getPersistentData().contains(GUEST)) e.setResult(MobDespawnEvent.Result.ALLOW);
    }
}
