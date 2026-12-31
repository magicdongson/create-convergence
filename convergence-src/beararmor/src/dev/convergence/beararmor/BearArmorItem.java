package dev.convergence.beararmor;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Not an ArmorItem: a dispenser would put that on anybody, and players would try to wear it. */
public final class BearArmorItem extends Item {
    public final Holder<SoundEvent> sound;
    private final net.minecraft.tags.TagKey<Item> repair;
    private final ResourceLocation texture;

    BearArmorItem(String name, Properties p, int armor, int toughness, float firm, Holder<SoundEvent> sound, String repair) {
        super(p.attributes(attributes(armor, toughness, firm)));
        this.sound = sound;
        this.repair = ItemTags.create(ResourceLocation.parse(repair));
        texture = ResourceLocation.fromNamespaceAndPath(BearArmor.ID, "textures/entity/bear/" + name);
    }

    private static ItemAttributeModifiers attributes(int armor, int toughness, float firm) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BearArmor.ID, "armor");
        var b = ItemAttributeModifiers.builder().add(Attributes.ARMOR, new AttributeModifier(id, armor, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY);
        if (toughness > 0) b.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, toughness, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY);
        if (firm > 0) b.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, firm, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY);
        return b.build();
    }

    /** Of the brown bear, or of the black one, whose body has other measures. */
    public ResourceLocation texture(boolean black) { return texture.withSuffix(black ? "_black.png" : ".png"); }

    @Override public boolean isValidRepairItem(ItemStack armor, ItemStack with) { return with.is(repair); }

    @Override public void appendHoverText(ItemStack stack, TooltipContext c, List<Component> lines, TooltipFlag flag) { lines.add(Component.translatable("beararmor.worn_by").withStyle(ChatFormatting.GRAY)); }
}
