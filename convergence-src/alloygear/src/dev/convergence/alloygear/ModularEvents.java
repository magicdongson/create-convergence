package dev.convergence.alloygear;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** Anvils, grindstones, breaking and the handles' bonuses. The press is in {@link DepotRepair}. */
final class ModularEvents {
    private static final ResourceLocation HANDLE_ID = AlloyGear.rl("handle");

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.HIGH, ModularEvents::anvil);
        bus.addListener(ModularEvents::taken);
        bus.addListener(ModularEvents::grindstone);
        bus.addListener(ModularEvents::attributes);
        bus.addListener(ModularEvents::blockXp);
        bus.addListener(ModularEvents::killXp);
    }

    /** What an anvil makes of these two. Empty when it is not about heads and handles. */
    static ItemStack assemble(ItemStack left, ItemStack right, Level level) {
        if (!Modular.isHandle(right)) return ItemStack.EMPTY;
        ResourceLocation handle = BuiltInRegistries.ITEM.getKey(right.getItem());
        ItemStack out;
        if (left.is(Modular.USED.get())) out = Modular.toTool(left);
        else if (Modular.tool(left) != null) {
            if (left.getCount() != 1 || handle.equals(left.get(Modular.HANDLE))) return ItemStack.EMPTY;
            out = left.copy();
        } else {
            var in = new AssemblyRecipe.Pair(left, right);
            var recipe = level.getRecipeManager().getRecipeFor(Modular.ASSEMBLY.get(), in, level).orElse(null);
            if (recipe == null) return ItemStack.EMPTY;
            out = recipe.value().assemble(in, level.registryAccess());
            out.applyComponents(left.getComponentsPatch()); // a new head carries nothing but, perhaps, a name
        }
        if (!out.isEmpty()) out.set(Modular.HANDLE, handle);
        return out;
    }

    private static void anvil(AnvilUpdateEvent e) {
        ItemStack left = e.getLeft(), right = e.getRight();
        if (left.isEmpty() || right.isEmpty()) return;
        ItemStack out = assemble(left, right, e.getPlayer().level());
        if (!out.isEmpty()) {
            String name = e.getName();
            if (name != null && !name.isBlank() && !name.equals(left.getHoverName().getString())) out.set(DataComponents.CUSTOM_NAME, Component.literal(name));
            e.setOutput(out);
            e.setCost(ModularConfig.get(ModularConfig.LEVELS));
            e.setMaterialCost(1);
        } else if (Modular.isHead(left) || Modular.isHead(right)) {
            e.setCanceled(true);
        } else if (Modular.onlyPress(left) && (right.is(left.getItem()) ? right.getTagEnchantments().isEmpty() : left.getItem().isValidRepairItem(left, right))) {
            // merging the enchantments of two tools still works, but wears nothing off: see ItemStackMixin
            e.setCanceled(true);
        }
    }

    /** An anvil swallows its whole left slot: hand back the other heads of the stack, and the old handle. */
    private static void taken(AnvilRepairEvent e) {
        Player p = e.getEntity();
        ItemStack left = e.getLeft();
        if (p.level().isClientSide || !Modular.isHandle(e.getRight()) || assemble(left, e.getRight(), p.level()).isEmpty()) return;
        if (Modular.tool(left) != null) {
            ResourceLocation old = left.get(Modular.HANDLE);
            if (old != null && Modular.HANDLES.containsKey(old) && ModularConfig.get(ModularConfig.RETURN_HANDLE))
                p.getInventory().placeItemBackInInventory(new ItemStack(BuiltInRegistries.ITEM.get(old)));
        } else if (left.getCount() > 1) p.getInventory().placeItemBackInInventory(left.copyWithCount(left.getCount() - 1));
    }

    private static void grindstone(GrindstoneEvent.OnPlaceItem e) {
        if (!e.getTopItem().isEmpty() && !e.getBottomItem().isEmpty() && (Modular.onlyPress(e.getTopItem()) || Modular.onlyPress(e.getBottomItem()))) e.setCanceled(true);
    }

    /** Called just before a worn-out stack disappears. */
    static void broke(ItemStack tool, LivingEntity holder) {
        if (holder == null || holder.level().isClientSide || Modular.tool(tool) == null || !ModularConfig.get(ModularConfig.BROKEN_HEAD)) return;
        ItemStack head = Modular.breakTool(tool);
        if (holder instanceof Player p) {
            p.displayClientMessage(Component.translatable("alloygear.message.broke", tool.getHoverName()), true);
            // not the hand: the game empties it after the last hit. Create's Deployer empties the other slots itself, other machines' players do not
            if (!(p instanceof FakePlayer) || p.getClass().getName().startsWith("com.simibubi.create."))
                for (int i = 0; i < p.getInventory().items.size(); i++)
                    if (i != p.getInventory().selected && p.getInventory().items.get(i).isEmpty()) {
                        p.getInventory().items.set(i, head);
                        return;
                    }
        }
        ItemEntity drop = new ItemEntity(holder.level(), holder.getX(), holder.getY() + 0.5, holder.getZ(), head);
        drop.setDefaultPickUpDelay();
        holder.level().addFreshEntity(drop);
    }

    /** Wear after the handle's chance to spare it. */
    static int wear(ItemStack tool, int amount, net.minecraft.util.RandomSource random) {
        if (amount <= 0) return amount;
        Modular.Handle h = Modular.handle(tool);
        if (h == null || h.spare() <= 0) return amount;
        double chance = Math.min(0.5, Modular.bonus(h.spare()));
        int left = 0;
        for (int i = 0; i < amount; i++) if (random.nextDouble() >= chance) left++;
        return left;
    }

    private static void attributes(ItemAttributeModifierEvent e) {
        Modular.Handle h = Modular.handle(e.getItemStack());
        if (h == null || h.attribute() == null) return;
        double amount = Modular.bonus(h.amount());
        if (amount != 0) BuiltInRegistries.ATTRIBUTE.getHolder(h.attribute()).ifPresent(a ->
                e.addModifier(a, new AttributeModifier(HANDLE_ID, amount, h.operation()), EquipmentSlotGroup.MAINHAND));
    }

    private static int more(int xp, ItemStack tool, net.minecraft.util.RandomSource random) {
        Modular.Handle h = Modular.handle(tool);
        if (h == null || h.xp() <= 0 || xp <= 0) return xp;
        double extra = xp * Modular.bonus(h.xp());
        return xp + (int) extra + (random.nextDouble() < extra - (int) extra ? 1 : 0);
    }

    private static void blockXp(BlockDropsEvent e) {
        if (e.getBreaker() instanceof Player) e.setDroppedExperience(more(e.getDroppedExperience(), e.getTool(), e.getLevel().random));
    }

    private static void killXp(LivingExperienceDropEvent e) {
        Player p = e.getAttackingPlayer();
        if (p != null) e.setDroppedExperience(more(e.getDroppedExperience(), p.getMainHandItem(), p.getRandom()));
    }

    private ModularEvents() {}
}
