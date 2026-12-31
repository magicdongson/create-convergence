package dev.convergence.worldrules;

import com.leclowndu93150.thaumaturge.api.aspect.AspectCapabilities;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.IAspectSource;
import com.leclowndu93150.thaumaturge.content.essentia.reservoir.BlockEntityEssentiaReservoir;
import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Thaumaturge's book says the infusion altar draws from an Essentia Reservoir, but the mod registers the reservoir for tubes only.
 *  This registers it as a source as well. It only gives: devices that fill jars from a distance leave it alone, as before. */
final class Reservoirs {
    static void register(IEventBus bus) {
        bus.addListener((RegisterCapabilitiesEvent e) -> e.registerBlockEntity(AspectCapabilities.CONTAINER, TTBlockEntities.ESSENTIA_RESERVOIR.get(), (r, side) -> new Source(r)));
    }

    private record Source(BlockEntityEssentiaReservoir reservoir) implements IAspectSource {
        @Override public AspectList getAspects() { return reservoir.contents(); }
        @Override public void setAspects(AspectList l) {}
        @Override public boolean accepts(Holder<IAspect> aspect) { return false; }
        @Override public int fill(Holder<IAspect> aspect, int amount) { return 0; }
        @Override public boolean isBlocked() { return false; }

        /** All of it or nothing, through the face that the tubes use. */
        @Override public boolean drain(Holder<IAspect> aspect, int amount) {
            for (Direction d : Direction.values()) if (reservoir.releasesOn(d)) return amount > 0 && reservoir.extract(aspect, amount, d, false) == amount;
            return false;
        }
    }
}
