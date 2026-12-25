package dev.convergence.alloygear;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Client side: a loose head looks like the new head it once was, cracked when broken; tooltips. */
final class ModularClient {
    private static final List<String> SHAPES = List.of("sword", "pickaxe", "axe", "shovel", "hoe", "glaive", "katana", "hammer", "mace");

    static void init(IEventBus modBus) {
        modBus.addListener((ModelEvent.RegisterAdditional e) -> SHAPES.forEach(s -> e.register(crack(s))));
        modBus.addListener((ModelEvent.ModifyBakingResult e) -> {
            Map<ModelResourceLocation, BakedModel> models = e.getModels();
            for (var item : List.of(Modular.BROKEN, Modular.USED)) {
                boolean broken = item == Modular.BROKEN;
                models.computeIfPresent(ModelResourceLocation.inventory(item.getId()), (k, m) -> new Head(m, broken));
            }
        });
        NeoForge.EVENT_BUS.addListener(ModularClient::tooltip);
    }

    private static ModelResourceLocation crack(String shape) { return ModelResourceLocation.standalone(AlloyGear.rl("item/crack_" + shape)); }

    /** Shows the head item's own model, whichever pack or mod draws it. */
    private static final class Head extends BakedModelWrapper<BakedModel> {
        private final Map<ResourceLocation, BakedModel> cracked = new HashMap<>();
        private final ItemOverrides overrides;

        Head(BakedModel plain, boolean broken) {
            super(plain);
            overrides = new ItemOverrides() {
                @Override public BakedModel resolve(BakedModel m, ItemStack stack, ClientLevel level, LivingEntity holder, int seed) {
                    Modular.HeadData d = stack.get(Modular.HEAD);
                    Modular.Tool t = d == null ? null : Modular.tool(BuiltInRegistries.ITEM.get(d.tool()));
                    if (t == null) return plain;
                    BakedModel head = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(new ItemStack(t.head()));
                    return broken ? cracked.computeIfAbsent(d.tool(), k -> new Cracked(head, Minecraft.getInstance().getModelManager().getModel(crack(t.shape())))) : head;
                }
            };
        }

        @Override public ItemOverrides getOverrides() { return overrides; }
    }

    private static final class Cracked extends BakedModelWrapper<BakedModel> {
        private final BakedModel crack;
        Cracked(BakedModel head, BakedModel crack) { super(head); this.crack = crack; }
        @Override public BakedModel applyTransform(net.minecraft.world.item.ItemDisplayContext c, com.mojang.blaze3d.vertex.PoseStack pose, boolean left) {
            originalModel.applyTransform(c, pose, left);
            return this; // the head alone would lose its crack
        }
        @Override public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) { return List.of(originalModel, crack); }
    }

    static Component bonus(Modular.Handle h) {
        MutableComponent text = Component.empty();
        if (h.attribute() != null) {
            double shown = Modular.bonus(h.amount()) * (h.operation() == AttributeModifier.Operation.ADD_VALUE ? 1 : 100);
            BuiltInRegistries.ATTRIBUTE.getOptional(h.attribute()).ifPresent(a -> text.append(Component.translatable("attribute.modifier.plus." + h.operation().id(),
                    ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(shown), Component.translatable(a.getDescriptionId()))));
        }
        if (h.spare() > 0) text.append(Component.translatable("alloygear.tooltip.spare", percent(Math.min(0.5, Modular.bonus(h.spare())))));
        if (h.xp() > 0) text.append(Component.translatable("alloygear.tooltip.xp", percent(Modular.bonus(h.xp()))));
        return text;
    }

    private static String percent(double share) { return ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(share * 100); }

    private static void tooltip(ItemTooltipEvent e) {
        ItemStack stack = e.getItemStack();
        List<Component> tip = e.getToolTip();
        if (Modular.isHandle(stack)) {
            tip.add(bonus(Modular.HANDLES.get(BuiltInRegistries.ITEM.getKey(stack.getItem()))).copy().withStyle(ChatFormatting.BLUE));
            tip.add(Component.translatable("alloygear.tooltip.handle_use").withStyle(ChatFormatting.GRAY));
            return;
        }
        boolean head = Modular.isHead(stack);
        ItemStack tool = Modular.subject(stack);
        if (tool.isEmpty()) return;
        if (head) {
            if (tool.has(DataComponents.ENCHANTMENTS)) tool.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).addToTooltip(e.getContext(), tip::add, e.getFlags());
            tip.add(Component.translatable("item.durability", tool.getMaxDamage() - tool.getDamageValue(), tool.getMaxDamage()).withStyle(ChatFormatting.GRAY));
            tip.add(Component.translatable("alloygear.tooltip." + (stack.is(Modular.BROKEN.get()) ? "broken" : "repaired")).withStyle(ChatFormatting.GRAY));
        }
        Modular.Handle h = Modular.handle(tool);
        if (h != null) tip.add(Component.translatable("alloygear.tooltip.handle", BuiltInRegistries.ITEM.get(h.id()).getDescription()).withStyle(ChatFormatting.GRAY)
                .append(bonus(h).copy().withStyle(ChatFormatting.BLUE)));
        ItemStack[] metals = Modular.tool(tool).metal().getItems();
        Component metal = metals.length == 0 ? CommonComponents.EMPTY : metals[0].getHoverName();
        int laid = Modular.laid(stack);
        if (tool.isDamaged()) tip.add(Component.translatable("alloygear.tooltip.repair", Modular.needed(tool), metal).withStyle(ChatFormatting.DARK_GRAY));
        if (laid > 0) tip.add(Component.translatable("alloygear.tooltip.laid", laid, metal).withStyle(ChatFormatting.GOLD));
    }

    private ModularClient() {}
}
