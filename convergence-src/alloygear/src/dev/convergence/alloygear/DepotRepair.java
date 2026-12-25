package dev.convergence.alloygear;

import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;
import java.util.Optional;

/**
 * Repair with Create: the tool lies on a Depot, metal is laid on it (by hand or by a Deployer), a Mechanical Press works it
 * in. A press has no slot for metal, so the metal waits on the tool. Only loaded with Create.
 */
public final class DepotRepair {
    static void register() {
        NeoForge.EVENT_BUS.addListener(DepotRepair::lay);
        NeoForge.EVENT_BUS.addListener(DepotRepair::deployer);
    }

    private static void lay(PlayerInteractEvent.RightClickBlock e) {
        DepotBehaviour depot = BlockEntityBehaviour.get(e.getLevel(), e.getPos(), DepotBehaviour.TYPE);
        if (depot == null) return;
        ItemStack on = depot.getHeldItemStack(), metal = e.getItemStack();
        if (!Modular.matches(on, metal)) return;
        boolean room = Modular.takes(on, metal);
        if (!room && Modular.laid(on) == 0) return; // nothing to repair: a Depot like any other
        e.setCanceled(true); // one click too many must not swap the tool for the metal
        e.setCancellationResult(InteractionResult.sidedSuccess(e.getLevel().isClientSide));
        if (e.getLevel().isClientSide) return;
        Player p = e.getEntity();
        int laid = Modular.laid(on);
        if (room) {
            Modular.lay(on, ++laid);
            if (!p.hasInfiniteMaterials()) metal.shrink(1);
            depot.blockEntity.notifyUpdate();
            e.getLevel().playSound(null, e.getPos(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 0.7f, 1.3f);
        }
        p.displayClientMessage(Component.translatable("alloygear.message.laid", laid, Modular.needed(Modular.subject(on))), true);
    }

    /** A Deployer over the Depot or belt lays metal on as well. */
    private static void deployer(DeployerRecipeSearchEvent e) {
        ItemStack on = e.getInventory().getItem(0), metal = e.getInventory().getItem(1);
        if (!Modular.takes(on, metal)) return;
        e.addRecipe(() -> {
            ItemStack out = on.copyWithCount(1);
            Modular.lay(out, Modular.laid(on) + 1);
            ResourceLocation id = AlloyGear.rl("lay_metal");
            DeployerApplicationRecipe r = new ItemApplicationRecipe.Builder<>(DeployerApplicationRecipe::new, id)
                    .require(Ingredient.of(on.getItem())).require(Ingredient.of(metal.getItem())).output(out).build();
            return Optional.of(new RecipeHolder<>(id, r));
        }, 150);
    }

    /** Called by the press for an item on a Depot or belt, before it looks for a recipe. */
    public static boolean press(TransportedItemStack item, List<ItemStack> out, boolean simulate) {
        ItemStack done = Modular.pressed(item.stack);
        if (done.isEmpty()) return false;
        if (!simulate) out.add(done);
        return true;
    }

    private DepotRepair() {}
}
