package dev.convergence.auric;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

/**
 * What it draws and what comes out, per second. 100 centivis are one vis. A Node Dynamo draws 20 (10 on Ordo). In five
 * minutes Aer took a chunk from 137 vis to 116; an ordinary Source Gem takes 500 Source.
 */
public enum Primal implements StringRepresentable {
    AER(20, 25, 0, 0xFFFF7E), TERRA(20, 25, 0, 0x56C000), AQUA(20, 25, 0, 0x3CD4FC),
    IGNIS(32, 35, 0, 0xFF6A1E), ORDO(10, 15, 0, 0xD5D4EC), PERDITIO(32, 45, 0.02F, 0x6A5488);

    public final int centivis, source, colour;
    public final float flux;
    public final ResourceKey<IAspect> aspect = ResourceKey.create(IAspect.REGISTRY_KEY, ResourceLocation.fromNamespaceAndPath("thaumaturge", getSerializedName()));

    Primal(int centivis, int source, float flux, int colour) { this.centivis = centivis; this.source = source; this.flux = flux; this.colour = colour; }

    @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    public MutableComponent title() { return Component.translatable("auric.aspect." + getSerializedName()).withColor(this == PERDITIO ? 0x9A80C0 : colour); }
    public String vis() { return String.format(Locale.ROOT, "%.2f", centivis / 100F); }
    public Primal next(boolean back) { return values()[Math.floorMod(ordinal() + (back ? -1 : 1), values().length)]; }
}
