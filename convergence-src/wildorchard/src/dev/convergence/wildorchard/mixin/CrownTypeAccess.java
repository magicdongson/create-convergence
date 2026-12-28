package dev.convergence.wildorchard.mixin;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FoliagePlacerType.class)
public interface CrownTypeAccess {
    @Invoker("<init>") static <P extends FoliagePlacer> FoliagePlacerType<P> create(MapCodec<P> codec) { throw new AssertionError(); }
}
