package dev.convergence.worldrules.mixin;

import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The pack has one brass and one iron sheet, Create's, and no recipe for Thaumaturge's plates. The parts list of a golem is written in code and still asked for them. */
@Mixin(GolemProperties.class)
abstract class GolemPlatesMixin {
    @ModifyVariable(method = "merge", at = @At("HEAD"), argsOnly = true)
    private static ItemStack worldrules$sheet(ItemStack part) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(part.getItem());
        if (!id.getNamespace().equals("thaumaturge")) return part;
        String sheet = switch (id.getPath()) { case "plate_brass" -> "brass_sheet"; case "plate_iron" -> "iron_sheet"; default -> null; };
        if (sheet == null) return part;
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("create", sheet)).map(i -> part.transmuteCopy(i, part.getCount())).orElse(part);
    }
}
