package dev.convergence.settlements;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Villages Unbound is "all rights reserved", so its files stay as they are and everything is changed on the way into the world:
 * the joints that still carry the pack's old name ({@link dev.convergence.settlements.mixin.StructureTemplateMixin}), what stands and lies in the houses
 * ({@link ByAge}, lists in data/settlements/worldgen/processor_list), and where a village may stand ({@link Ground}).
 */
@Mod(Settlements.ID)
public final class Settlements {
    public static final String ID = "settlements";
    private static final DeferredRegister<StructureProcessorType<?>> PROCESSORS = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, ID);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<ByAge>> BY_AGE = PROCESSORS.register("by_age", () -> () -> ByAge.CODEC);

    /** Not built where another structure stands or will stand. */
    public static final TagKey<Structure> KEEPS_APART = tag("keeps_apart");
    /** Not built where much of the ground below is lava, water or a drop. */
    public static final TagKey<Structure> NEEDS_LAND = tag("needs_land");
    /** Not built unless nearly all of the ground below is water, and its middle stands at the water's level and not on an iceberg. */
    public static final TagKey<Structure> NEEDS_WATER = tag("needs_water");
    /** Built inside the Nether, at a height of their own. */
    public static final TagKey<Structure> UNDER_ROOF = tag("under_a_roof");
    /** Small things that do not stop a village: it simply stands over them. */
    public static final TagKey<Structure> IGNORED = tag("ignored_by_villages");

    public Settlements(IEventBus bus) { PROCESSORS.register(bus); }

    private static TagKey<Structure> tag(String name) { return TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(ID, name)); }
}
