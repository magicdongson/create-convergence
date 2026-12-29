package dev.convergence.kitchenhands;

import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.MillstoneBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.TeapotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.ITeapot;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeItem;
import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.station.StationTags;
import com.pockyl.diegesis.api.station.StationType;
import dev.convergence.kitchenhands.client.KitchenClient;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;

/** The stations of Kaleidoscope Cookery seen from close up. A click is the same use of the block as before, so recipes, rules and machines stay as they are. */
@Mod(KitchenHands.ID)
public final class KitchenHands {
    public static final String ID = "kitchenhands";
    /** Items that keep their own use on these blocks: they are put down there, or read what is in the pot. */
    public static final TagKey<net.minecraft.world.item.Item> OWN_USE = TagKey.create(Registries.ITEM, id("own_use"));

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }

    public enum Kind {
        WOK(() -> ModBlocks.POT.get()), STOCKPOT(() -> ModBlocks.STOCKPOT.get()), CHOPPING_BOARD(() -> ModBlocks.CHOPPING_BOARD.get()),
        MILLSTONE(() -> ModBlocks.MILLSTONE.get()), STEAMER(() -> ModBlocks.STEAMER.get()), SHAWARMA_SPIT(() -> ModBlocks.SHAWARMA_SPIT.get()),
        BAMBOO_TRAY(() -> ModBlocks.BAMBOO_TRAY.get()), TEAPOT(() -> ModBlocks.TEAPOT.get());

        public final Supplier<Block> block;
        Kind(Supplier<Block> block) { this.block = block; }
        public String path() { return name().toLowerCase(Locale.ROOT); }
        public ResourceLocation id() { return KitchenHands.id(path()); }
    }

    static final Map<Kind, ModConfigSpec.BooleanValue> ON = new EnumMap<>(Kind.class);

    public KitchenHands(IEventBus bus, ModContainer mod) {
        var b = new ModConfigSpec.Builder();
        for (Kind k : Kind.values()) ON.put(k, b.comment("Go close up when this block is used. Off: it is used as Kaleidoscope Cookery made it.").translation("kitchenhands.config." + k.path()).define(k.path(), true));
        mod.registerConfig(ModConfig.Type.CLIENT, b.build());
        for (Kind k : Kind.values()) {
            Diegesis.station(k.id()).block(k.block)
                    .logic(station -> new Work(k))
                    .orientation(StationType.Orientation.PLAYER)
                    .openWhen((player, pos, state) -> opens(k, player, pos))
                    .anchor((level, pos, state) -> {
                        if (k != Kind.MILLSTONE || !state.is(k.block.get())) return pos;
                        var part = state.getValue(MillstoneBlock.PART);
                        return pos.offset(-part.getPosX(), 0, -part.getPosY());
                    })
                    .register();
        }
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Hands::dies);
        if (FMLEnvironment.dist.isClient()) KitchenClient.start(mod);
    }

    static boolean opens(Kind k, Player player, BlockPos pos) {
        if (player.isSecondaryUseActive() || player.isUsingItem()) return false;
        if (player.level().isClientSide && !ON.get(k).get()) return false;
        ItemStack held = player.getMainHandItem();
        if (held.is(OWN_USE) || held.getItem() instanceof RecipeItem || held.is(k.block.get().asItem()) || StationTags.keepsStationsClosed(player)) return false;
        // finished tea is one click away: the pot itself goes into the hand
        return !(k == Kind.TEAPOT && player.level().getBlockEntity(pos) instanceof TeapotBlockEntity t && t.getStatus() == ITeapot.FINISHED);
    }
}
