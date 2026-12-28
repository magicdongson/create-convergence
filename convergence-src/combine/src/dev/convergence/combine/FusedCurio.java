package dev.convergence.combine;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.hollingsworth.arsnouveau.api.mana.IManaDiscountEquipment;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.Set;

/** An accessory that goes on doing what its parts did, and one thing of its own. */
public final class FusedCurio extends Item implements ICurioItem, IManaDiscountEquipment {
    final Fusions.Curio spec;
    /** Parts whose own tick is safe to run from inside another item. */
    private static final Set<String> TICKS = Set.of("ars_nouveau:belt_of_levitation", "irons_spellbooks:frostward_ring", "irons_spellbooks:poisonward_ring");

    FusedCurio(Fusions.Curio c) { super(Fused.properties(c.step(), 0)); spec = c; }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slot, ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> out = LinkedHashMultimap.create();
        int n = 0;
        LivingEntity e = slot.entity();
        for (ItemStack p : Worn.inside(stack)) {
            if (p.getItem() instanceof FusedCurio) continue;
            n++;
            // a part only gives its attributes in the slot it was made for
            String own = CuriosApi.getItemStackSlots(p, e == null || e.level().isClientSide).keySet().stream().filter(s -> !s.equals("curio")).sorted().findFirst().orElse(slot.identifier());
            ResourceLocation name = Combine.id(spec.id() + "/" + slot.identifier() + "/" + slot.index() + "/" + n);
            for (var m : CuriosApi.getAttributeModifiers(new SlotContext(own, e, slot.index(), false, slot.visible()), name, p).entries())
                out.put(m.getKey(), new AttributeModifier(name.withSuffix("/" + m.getValue().id().toString().hashCode()), m.getValue().amount(), m.getValue().operation()));
        }
        return out;
    }

    @Override
    public void curioTick(SlotContext slot, ItemStack stack) {
        for (ItemStack p : Worn.inside(stack))
            if (TICKS.contains(p.getItem().builtInRegistryHolder().key().location().toString()) && p.getItem() instanceof ICurioItem i) i.curioTick(slot, p);
        CurioPowers.tick(slot, stack);
    }
    @Override public void onUnequip(SlotContext slot, ItemStack now, ItemStack stack) { if (!now.is(this)) CurioPowers.off(slot.entity(), this); }

    @Override
    public boolean canEquip(SlotContext slot, ItemStack stack) { return slot.entity() == null || Worn.clash(slot.entity(), slot, stack).isEmpty(); }
    @Override public boolean canEquipFromUse(SlotContext slot, ItemStack stack) { return true; }
    @Override public ICurio.SoundInfo getEquipSound(SlotContext slot, ItemStack stack) { return new ICurio.SoundInfo(SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 0.8F, 1.3F); }
    @Override public boolean makesPiglinsNeutral(SlotContext slot, ItemStack stack) { return false; }

    @Override
    public int getManaDiscount(ItemStack stack, Spell spell) {
        int sum = 0;
        for (ItemStack p : Worn.inside(stack)) if (p != stack && !(p.getItem() instanceof FusedCurio) && p.getItem() instanceof IManaDiscountEquipment d) sum += d.getManaDiscount(p, spell);
        return sum;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Fused.describe(spec.id(), spec.slots(), stack.has(Combine.PARTS.get()) ? Worn.parts(stack) : List.of(), spec.lines(), tooltip);
        tooltip.add(Component.translatable("combine.no_stack").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }
}
