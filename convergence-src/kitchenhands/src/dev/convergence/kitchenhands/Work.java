package dev.convergence.kitchenhands;

import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The server's side of a station: every click becomes a use of the block with what the player holds on the cursor. */
public record Work(KitchenHands.Kind kind) implements StationLogic {
    /** {x, y, z: where in the block; sneak; slot: an inventory slot to use from, or none for the cursor} */
    public static final String USE = "use";
    /** {recipe}: put what a recipe needs in, from the inventory */
    public static final String LAY = "lay";

    @Override
    public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
        if (!(player instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator() || !station.blockState().is(kind.block.get())) return;
        switch (action) {
            case USE -> {
                int slot = data.contains("slot") ? data.getInt("slot") : Hands.CURSOR;
                if (slot != Hands.CURSOR && (slot < 0 || slot >= p.getInventory().items.size())) return;
                if (Hands.use(p, hit(station, data), data.getBoolean("sneak"), slot).consumesAction()) p.swing(InteractionHand.MAIN_HAND, false);
            }
            case LAY -> {
                ResourceLocation id = ResourceLocation.tryParse(data.getString("recipe"));
                if (id != null) lay(p, station, id);
            }
            default -> { }
        }
    }

    private static BlockHitResult hit(StationContext s, CompoundTag d) {
        return new BlockHitResult(Vec3.atLowerCornerOf(s.pos()).add(in(d, "x"), in(d, "y"), in(d, "z")), Direction.UP, s.pos(), false);
    }
    private static double in(CompoundTag d, String k) { double v = d.contains(k) ? d.getDouble(k) : .5; return v >= 0 && v <= 1 ? v : .5; }

    private void lay(ServerPlayer p, StationContext s, ResourceLocation id) {
        var recipe = p.level().getRecipeManager().byKey(id).orElse(null);
        if (recipe == null) return;
        for (var want : Steps.of(kind, recipe.value(), s.blockEntity())) {
            int slot = -1;
            for (int i = 0; i < p.getInventory().items.size() && slot < 0; i++) if (want.test(p.getInventory().items.get(i))) slot = i;
            if (slot < 0 || !Hands.use(p, hit(s, new CompoundTag()), false, slot).consumesAction()) return;
        }
        p.swing(InteractionHand.MAIN_HAND, false);
    }
}
