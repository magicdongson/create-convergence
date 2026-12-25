package dev.convergence.alloygear;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Map;

/** Client side: molten metal colours, and tooltips for trim effects and alloy set bonuses. */
final class AlloyClient {
    static void init(IEventBus modBus) {
        modBus.addListener((RegisterClientExtensionsEvent e) -> Casting.FLUID_TYPES.forEach((id, type) -> {
            int tint = Casting.TINT.get(id);
            e.registerFluidType(new IClientFluidTypeExtensions() {
                @Override public ResourceLocation getStillTexture() { return Casting.still(); }
                @Override public ResourceLocation getFlowingTexture() { return Casting.flow(); }
                @Override public int getTintColor() { return tint; }
            }, type.get());
        }));
        NeoForge.EVENT_BUS.addListener(AlloyClient::tooltip);
        ModularClient.init(modBus);
    }

    private static void tooltip(ItemTooltipEvent e) {
        ItemStack stack = e.getItemStack();
        List<Component> tip = e.getToolTip();
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim != null && stack.getItem() instanceof ArmorItem armour) {
            trim.material().unwrapKey().ifPresent(k -> {
                Map<String, Double> fx = TrimData.effectsOf(k.location());
                double tier = TrimData.tier(stack.getItem());
                for (var en : fx.entrySet()) {
                    tip.add(Component.translatable("alloygear.tooltip.trim", Component.translatable("alloygear.effect." + en.getKey())).withStyle(ChatFormatting.GOLD));
                    double share = TrimData.slotWeight(armour.getType().getSlot()) * tier * en.getValue();
                    tip.add(Component.translatable("alloygear.tooltip.trim_strength", String.format("%.0f%%", share * 100), String.format("%.2f", tier)).withStyle(ChatFormatting.DARK_GRAY));
                    TrimData.Effect effect = TrimData.EFFECTS.get(en.getKey());
                    if (effect != null && effect.holder == null && effect.attrs.stream().noneMatch(p -> TrimData.attribute(p.attribute()).isPresent()))
                        tip.add(Component.translatable("alloygear.tooltip.trim_missing", effect.attrs.isEmpty() ? "?" : effect.attrs.get(0).attribute().getNamespace()).withStyle(ChatFormatting.DARK_GRAY));
                }
            });
        }
        String fam = AlloyBonuses.family(stack.getItem());
        if (fam.isEmpty()) return;
        Player p = Minecraft.getInstance().player;
        boolean isArmour = stack.getItem() instanceof ArmorItem;
        String base = "alloygear.set." + fam;
        if (isArmour) {
            int n = p == null ? 0 : AlloyBonuses.pieces(p, fam);
            boolean two = net.minecraft.client.resources.language.I18n.exists(base + ".two"), four = net.minecraft.client.resources.language.I18n.exists(base + ".four");
            if (!two && !four) return;
            tip.add(Component.translatable("alloygear.tooltip.set", Component.translatable(base), n).withStyle(ChatFormatting.AQUA));
            if (two) tip.add(Component.literal(" 2: ").append(Component.translatable(base + ".two")).withStyle(n >= 2 ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
            if (four) tip.add(Component.literal(" 4: ").append(Component.translatable(base + ".four")).withStyle(n >= 4 ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        } else if (net.minecraft.client.resources.language.I18n.exists(base + ".tool")) {
            tip.add(Component.translatable(base + ".tool").withStyle(ChatFormatting.AQUA));
        }
    }

    private AlloyClient() {}
}
