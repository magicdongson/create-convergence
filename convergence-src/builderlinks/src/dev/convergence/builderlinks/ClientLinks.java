package dev.convergence.builderlinks;

import com.kruf.createcopycatcasing.copycat.ICopycatEncasedBlock;
import com.kruf.createcopycatcasing.registry.BlockRegistry;
import dev.convergence.builderlinks.mixin.CreateGlassAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import xfacthd.framedblocks.api.FramedBlocksClientAPI;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;
import xfacthd.framedblocks.api.model.util.ModelUtils;

final public class ClientLinks {
    /** What the framed block would hand its own model. */
    public static final ModelProperty<ModelData> FRAME = new ModelProperty<>();
    /** Sides that a neighbour with the same look covers, a bit for each. */
    public static final ModelProperty<Integer> COVERED = new ModelProperty<>();

    static final boolean IRIS = there("iris") && there("sodium"), WEATHER = there("weatherglass") && there("continuity");
    /** Panes in slabs are drawn by the chunk itself, which takes all of these. */
    static final boolean DRAWS_SLOTS = Thin.SLOTS && there("sodium") && there("continuity");
    private static boolean there(String mod) { return net.neoforged.fml.loading.LoadingModList.get().getModFileById(mod) != null; }

    static net.minecraft.world.level.Level level() { return Minecraft.getInstance().level; }

    static void init(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST, ClientLinks::colors);
        if (WEATHER) bus.addListener(EventPriority.LOWEST, Films::outermost);
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> FramedBlocksClientAPI.INSTANCE.addConTexProperty(BuilderLinks.ID, CreateGlassAccessor.links$property())));
    }

    /** Grass, leaves and water in a frame: the frame's own colours look for a framed block in the world, which is not there. */
    private static void colors(RegisterColorHandlersEvent.Block e) {
        e.register((state, level, pos, tint) -> {
            if (level == null || pos == null) return -1;
            BlockState look = ICopycatEncasedBlock.getMaterial(level, pos);
            if (look.isAir()) return -1;
            var be = Frames.frame(level, pos);
            if (be == null) return Minecraft.getInstance().getBlockColors().getColor(look, level, pos, tint);
            if (tint < -1 && be instanceof IFramedDoubleBlockEntity two) return two.getCamoTwo().getTintColor(level, pos, ModelUtils.decodeSecondaryTintIndex(tint));
            return tint >= 0 ? be.getCamo().getTintColor(level, pos, tint) : -1;
        }, BlockRegistry.COPYCAT_ENCASED_SHAFT.get(), BlockRegistry.COPYCAT_ENCASED_COGWHEEL.get(), BlockRegistry.COPYCAT_ENCASED_LARGE_COGWHEEL.get(), BlockRegistry.COPYCAT_ENCASED_FLUID_PIPE.get());
    }
}
