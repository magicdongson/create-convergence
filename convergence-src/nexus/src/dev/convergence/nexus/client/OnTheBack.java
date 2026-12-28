package dev.convergence.nexus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.backpacked.client.ClientRegistry;
import com.mrcrayfish.backpacked.common.backpack.CosmeticProperties;
import com.mrcrayfish.backpacked.common.backpack.BackpackManager;
import com.mrcrayfish.backpacked.core.ModSyncedDataKeys;
import com.mrcrayfish.backpacked.platform.Services;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What several mods put on the same back: a worn backpack, Weapon Master's hotbar items, Create's backtank. Each knew nothing of the others. */
public final class OnTheBack {
    private OnTheBack() {}

    /** Where Weapon Master puts an item that hangs on the back, behind the middle of the body. */
    private static final float ITEMS = 0.14f;
    private static final Map<BakedModel, Float> DEPTH = new java.util.WeakHashMap<>();
    private static Player wearer;
    /** Off only in the test that takes pictures of before and after. */
    public static boolean on = true;

    public static void wearer(LivingEntity e) { wearer = e instanceof Player p ? p : null; }

    /** A backtank fills the place of the backpack and is bigger: the backpack only stuck out of it. */
    public static boolean tank(LivingEntity e) {
        return on && BuiltInRegistries.ITEM.getKey(e.getItemBySlot(EquipmentSlot.CHEST).getItem()).getPath().endsWith("_backtank");
    }

    /** Hangs the items of the hotbar on the outside of the backpack instead of inside it. */
    public static void behindPack(PoseStack pose, String part) {
        if (!on || wearer == null || !part.equals("body")) return;
        float out = depth(wearer) - ITEMS;
        if (out > 0) pose.translate(0, 0, out);
    }

    /** The outer face of the visible backpack, in blocks behind the middle of the body, or 0. The steps are those of Backpacked's BackpackLayer. */
    private static float depth(Player p) {
        if (tank(p)) return 0;
        CosmeticProperties look = ModSyncedDataKeys.COSMETIC_PROPERTIES.getValue(p).orElse(null);
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        if (look == null || chest.is(Items.ELYTRA) && !look.showWithElytra() || !Services.BACKPACK.isBackpackVisible(p)) return 0;
        var pack = ClientRegistry.instance().getBackpackOrDefault(look.cosmetic().orElse(BackpackManager.getDefaultOrFallbackCosmetic()));
        if (pack == null) return 0;
        BakedModel m = Minecraft.getInstance().getModelManager().getModel(pack.getBaseModel());
        float giant = 1 + 0.5f * ModSyncedDataKeys.BACKPACK_SCALE.getValue(p);
        return 1.05f * ((chest.isEmpty() ? 2 : 3) / 16f + giant * DEPTH.computeIfAbsent(m, OnTheBack::back));
    }

    private static float back(BakedModel m) {
        float z = 0.5f;
        RandomSource r = RandomSource.create();
        for (int d = 0; d <= 6; d++)
            for (var q : m.getQuads(null, d == 6 ? null : Direction.values()[d], r)) {
                int[] v = q.getVertices();
                for (int i = 0; i < 4; i++) z = Math.max(z, Float.intBitsToFloat(v[i * v.length / 4 + 2]));
            }
        return z - 0.5f;
    }
}
