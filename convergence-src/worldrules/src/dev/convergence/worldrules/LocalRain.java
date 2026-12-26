package dev.convergence.worldrules;

import com.enzonic.aeronauticswinds.weather.CloudCoverage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.neoforged.fml.ModList;

/** Create: Atmospherics lets it rain in one place and not in another. The game's own rain switch knows nothing of that. */
public final class LocalRain {
    private static final boolean ON = ModList.get().isLoaded("aeronauticswinds");

    /** What falls at this spot, or null where the game's own weather counts. */
    public static Precipitation at(Level level, BlockPos pos) {
        return ON && level.dimensionType().hasSkyLight() && !level.dimensionType().hasCeiling() ? Clouds.at(level, pos) : null;
    }

    private static final class Clouds {
        static Precipitation at(Level level, BlockPos pos) {
            if (!CloudCoverage.isPrecipitationAt(level, pos.getX(), pos.getY(), pos.getZ())) return Precipitation.NONE;
            return CloudCoverage.isRainingAt(level, pos.getX(), pos.getY(), pos.getZ()) ? Precipitation.RAIN : Precipitation.SNOW;
        }
    }
}
