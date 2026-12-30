package dev.convergence.settlements.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.settlements.Ground;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The one place where the game plans a building, also for /locate and maps. A village that may not stand here is not planned at all. */
@Mixin(ChunkGenerator.class)
abstract class ChunkGeneratorMixin {
    /** Chunks are planned on several threads at once. */
    @Unique private static final ThreadLocal<ChunkGeneratorStructureState> settlements$STATE = new ThreadLocal<>();

    @Inject(method = "createStructures", at = @At("HEAD"))
    private void settlements$begin(RegistryAccess registries, ChunkGeneratorStructureState state, StructureManager manager, ChunkAccess chunk, StructureTemplateManager templates, CallbackInfo ci) { settlements$STATE.set(state); }

    @Inject(method = "createStructures", at = @At("RETURN"))
    private void settlements$end(CallbackInfo ci) { settlements$STATE.remove(); }

    @WrapOperation(method = "tryGenerateStructure", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/Structure;generate(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/biome/BiomeSource;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;JLnet/minecraft/world/level/ChunkPos;ILnet/minecraft/world/level/LevelHeightAccessor;Ljava/util/function/Predicate;)Lnet/minecraft/world/level/levelgen/structure/StructureStart;"))
    private StructureStart settlements$freeGround(Structure structure, RegistryAccess registries, ChunkGenerator generator, BiomeSource biomes, RandomState random, StructureTemplateManager templates, long seed, ChunkPos pos, int references, LevelHeightAccessor heights, Predicate<Holder<Biome>> biome, Operation<StructureStart> original) {
        StructureStart start = original.call(structure, registries, generator, biomes, random, templates, seed, pos, references, heights, biome);
        ChunkGeneratorStructureState state = settlements$STATE.get();
        return state == null || !start.isValid() || Ground.fits(structure, start, new Ground.Place(registries, generator, biomes, random, templates, seed, pos, heights, state)) ? start : StructureStart.INVALID_START;
    }
}
