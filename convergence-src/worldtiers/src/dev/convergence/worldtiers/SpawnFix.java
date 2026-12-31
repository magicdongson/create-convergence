package dev.convergence.worldtiers;

import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/** Mobs whose own mod gives them a place in the spawn lists and a rule that can never hold there. How often they come stays their mod's number. */
final class SpawnFix {
    private static final ResourceLocation BIGSUCKER = ResourceLocation.parse("undead_revamp2:bigsucker");
    /** Land animals to the game, which want daylight where they stand; but they live in deep water, where at most the top three blocks have it, or in the End, which has none. */
    private static final Set<ResourceLocation> NO_LIGHT = Set.of(ResourceLocation.parse("betterend:silk_moth"), ResourceLocation.parse("naturalist:giant_isopod"), ResourceLocation.parse("naturalist:whale"));
    /** May only appear in water, and refuses any place with water. */
    private static final ResourceLocation CRAB = ResourceLocation.parse("cataclysm:amethyst_crab");

    private SpawnFix() {}

    /** The Bigsucker wants to be below y 5 in the dark, but asks for the height of the surface there, which is never so low. */
    @SuppressWarnings("unchecked")
    static void placements(RegisterSpawnPlacementsEvent e) {
        BuiltInRegistries.ENTITY_TYPE.getOptional(BIGSUCKER).ifPresent(t -> e.register((EntityType<net.minecraft.world.entity.Mob>) t, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getLevel().dimension() == Level.OVERWORLD && pos.getY() < 5 && level.getMaxLocalRawBrightness(pos) <= 7, RegisterSpawnPlacementsEvent.Operation.REPLACE));
    }

    static void position(MobSpawnEvent.PositionCheck e) {
        if (!SpawnGate.wild(e.getSpawnType()) || e.getResult() != MobSpawnEvent.PositionCheck.Result.DEFAULT) return;
        var mob = e.getEntity();
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        boolean free = NO_LIGHT.contains(id) || id.equals(CRAB) && mob.checkSpawnRules(e.getLevel(), e.getSpawnType());  // the crab's rule is its rarity
        if (free && e.getLevel().isUnobstructed(mob)) e.setResult(MobSpawnEvent.PositionCheck.Result.SUCCEED);
    }
}
