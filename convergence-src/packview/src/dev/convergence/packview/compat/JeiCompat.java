package dev.convergence.packview.compat;

import dev.convergence.packview.Overlay;
import java.util.Collection;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

/** Tells JEI where the panels are so its ingredient list and bookmarks stay clear of them.
 *  JEI finds this class by its annotation, so it is only loaded when JEI is installed. */
@JeiPlugin
public final class JeiCompat implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() { return ResourceLocation.fromNamespaceAndPath("packview", "jei"); }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration r) {
        r.addGlobalGuiHandler(new IGlobalGuiHandler() {
            @Override
            public Collection<Rect2i> getGuiExtraAreas() { return Overlay.areas(); }
        });
    }
}
