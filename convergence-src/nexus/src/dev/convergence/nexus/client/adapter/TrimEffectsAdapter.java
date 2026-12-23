package dev.convergence.nexus.client.adapter;

import dev.convergence.nexus.client.NexusClient;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.client.page.PageBuilder.Button;
import dev.convergence.nexus.client.page.PageBuilder.Cell;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dev.foxgirl.trimeffects.TrimEffects2;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;

/** Which effects the worn armor trims give, asked from TrimsEffects itself. */
public final class TrimEffectsAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        b.header(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Kit.t("trims"));
        var reg = p.registryAccess().registryOrThrow(Registries.MOB_EFFECT);
        boolean any = false;
        for (ItemStack a : p.getArmorSlots()) {
            var trim = a.get(DataComponents.TRIM);
            if (trim == null) continue;
            any = true;
            var d = TrimEffects2.INSTANCE.createTrimDetails(TrimEffects2.toRegistryEntryGetter(reg), trim);
            MutableComponent fx = Component.empty();
            if (d == null) fx.append(Kit.t("trims.noeffect"));
            else for (var e : d.effects()) { if (!fx.getSiblings().isEmpty()) fx.append(", "); fx.append(e.value().getDisplayName()); }
            b.pair(a.getHoverName(), fx);
        }
        if (!any) b.text(Kit.t("trims.none"));
    }
}
