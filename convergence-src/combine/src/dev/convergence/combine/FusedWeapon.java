package dev.convergence.combine;

import dev.convergence.combine.Fusions.Weapon;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Every combined weapon for close fights. Being a sword gives it the sword enchantments of all mods. */
public final class FusedWeapon extends SwordItem implements Fused {
    private final Weapon spec;

    FusedWeapon(Weapon w) {
        super(tier(w), Fused.properties(w.step(), w.durability()).attributes(attributes(w)));
        spec = w;
    }
    @Override public Weapon spec() { return spec; }

    private static ItemAttributeModifiers attributes(Weapon w) {
        var b = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, w.damage() - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, w.speed() - 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (w.reach() > 0) b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(Combine.id("reach"), w.reach(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        return b.build();
    }
    static Tier tier(Weapon w) {
        return new Tier() {
            @Override public int getUses() { return w.durability() > 0 ? w.durability() : 4000; }
            @Override public float getSpeed() { return 8; }
            @Override public float getAttackDamageBonus() { return 0; }
            @Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
            @Override public int getEnchantmentValue() { return 16 + 3 * w.step(); }
            @Override public Ingredient getRepairIngredient() { return Ingredient.of(Fusions.stack(w.repair())); }
        };
    }

    @Override public boolean isEnchantable(ItemStack stack) { return stack.getCount() == 1 && !stack.isEnchanted(); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || spec.ability() == null || !Config.get(Config.ABILITIES)) return InteractionResultHolder.pass(s);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(s);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.consume(s);
        if (!Abilities.run(p, s, spec)) return InteractionResultHolder.fail(s);
        p.getCooldowns().addCooldown(this, (int) (spec.ability().num("cooldown", 10) * 20 * Config.get(Config.COOLDOWN)));
        p.swing(hand, true);
        if (s.isDamageableItem()) s.hurtAndBreak(2, p, EquipmentSlot.MAINHAND);
        return InteractionResultHolder.consume(s);
    }

    @Override public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) { return !spec.kind().equals("sword") && !spec.kind().equals("spear"); }
    @Override public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slotChanged) { return slotChanged || !old.is(now.getItem()); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Fused.describe(spec.id(), spec.slots(), List.of(), 2, tooltip);
        if (spec.ability() != null && spec.ability().kind().equals("rite"))
            tooltip.add(Component.translatable("combine.blood", stack.getOrDefault(Combine.CHARGE.get(), 0)).withStyle(ChatFormatting.DARK_RED));
    }
}
