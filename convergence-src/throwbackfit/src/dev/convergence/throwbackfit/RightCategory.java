package dev.convergence.throwbackfit;

import com.mojang.serialization.MapCodec;
import java.util.Iterator;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/** Moves mobs that a biome lists under the wrong kind to their own: bats listed as monsters filled the monsters' limit. */
public record RightCategory(HolderSet<Biome> biomes) implements BiomeModifier {
    public static final MapCodec<RightCategory> CODEC = Biome.LIST_CODEC.fieldOf("biomes").xmap(RightCategory::new, RightCategory::biomes);

    @Override public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder b) {
        if (phase != Phase.MODIFY || !biomes.contains(biome)) return;
        var spawns = b.getMobSpawnSettings();
        for (MobCategory c : MobCategory.values()) for (Iterator<MobSpawnSettings.SpawnerData> i = spawns.getSpawner(c).iterator(); i.hasNext(); ) {
            MobSpawnSettings.SpawnerData s = i.next(); MobCategory own = s.type.getCategory();
            if (own != c && own != MobCategory.MISC) { i.remove(); spawns.addSpawn(own, s); }
        }
    }

    @Override public MapCodec<? extends BiomeModifier> codec() { return CODEC; }
}
