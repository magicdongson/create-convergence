package dev.convergence.nexus.mixin;

import com.minecraftserverzone.weaponmaster.setup.configs.ConfigHolder;
import com.minecraftserverzone.weaponmaster.setup.events_on_client.ClientOnlyForgeSetup;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.convergence.nexus.BodyTools;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The player's own body shows the tool slots too. See {@link BodyTools}. */
@Pseudo
@Mixin(targets = "com.minecraftserverzone.weaponmaster.itemlayers.HumanoidItemLayer", remap = false)
abstract class BodyToolsMixin {
    @Unique private BodyTools.View nexus$view;

    @Inject(method = "renderWithItems", at = @At("HEAD"), require = 0, remap = false)
    private void nexus$look(LivingEntity e, PoseStack pose, MultiBufferSource buffer, int light, CallbackInfo ci) {
        int[] shown = new int[9];
        for (int i = 0; i < 9; i++) shown[i] = ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[i].get() ? 1 : 0;
        nexus$view = BodyTools.view((Player) e, ClientOnlyForgeSetup.whitelist, ClientOnlyForgeSetup.blacklist, shown);
    }

    @Redirect(method = {"renderWithItems", "hasItems"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;"), require = 0, remap = false)
    private ItemStack nexus$item(Inventory inv, int slot) { return nexus$view == null ? inv.getItem(slot) : nexus$view.get(inv, slot); }

    @Redirect(method = {"renderWithItems", "hasItems"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Inventory;selected:I", opcode = Opcodes.GETFIELD), require = 0, remap = false)
    private int nexus$selected(Inventory inv) { return nexus$view == null ? inv.selected : nexus$view.selected(); }

    @Redirect(method = "renderWithItems", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/item/TieredItem"), require = 0, remap = false)
    private boolean nexus$tool(Object item, Class<?> tiered) { return BodyTools.tool(item); }
}
