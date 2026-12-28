package dev.convergence.worldrules;

import com.github.ysbbbbbb.kaleidoscopecookery.api.event.SickleHarvestEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** A sickle picks berry and coffee bushes and leaves them standing. Kaleidoscope's sickle cut down every plant that is not a crop. */
final class Sickles {
    /** Bushes with a harvest of their own: the sickle uses them like an empty hand does. */
    private static final TagKey<Block> PICKS = block("sickle_picks");
    /** Fruit without one: it drops and starts again at age 0. */
    private static final TagKey<Block> REGROWS = block("sickle_regrows");
    /** Young or special plants the sweep leaves alone. */
    private static final TagKey<Block> SPARES = block("sickle_spares");
    private static final TagKey<Item> SICKLES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("worldrules", "sickles"));

    private Sickles() {}

    private static TagKey<Block> block(String name) { return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("worldrules", name)); }

    static void register() {
        NeoForge.EVENT_BUS.addListener(Sickles::hit);
        NeoForge.EVENT_BUS.addListener(Sickles::mined);
        if (ModList.get().isLoaded("kaleidoscope_cookery")) Sweep.register();
    }

    private static boolean bush(BlockState s) { return s.is(PICKS) || s.is(REGROWS) || s.getBlock() instanceof SweetBerryBushBlock; }

    /** A sickle does not cut a bush with a blow either. Any other tool, or the bare hand, still does. */
    private static void hit(PlayerInteractEvent.LeftClickBlock e) {
        if (e.getItemStack().is(SICKLES) && bush(e.getLevel().getBlockState(e.getPos()))) e.setCanceled(true);
    }

    private static void mined(BlockEvent.BreakEvent e) {
        if (e.getPlayer().getMainHandItem().is(SICKLES) && bush(e.getState())) e.setCanceled(true);
    }

    /** Only loaded with Kaleidoscope Cookery. */
    private static final class Sweep {
        static void register() { NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, Sweep::harvest); }

        static void harvest(SickleHarvestEvent e) {
            BlockState s = e.getHarvestState();
            if (!bush(s)) {
                if (s.is(SPARES)) e.setCanceled(true);
                return;
            }
            e.setCanceled(true);
            Player player = e.getEntity();
            BlockPos pos = e.getHarvestPos();
            if (!(player.level() instanceof ServerLevel level)) return;
            if (s.is(REGROWS)) {
                IntegerProperty age = BlockStateProperties.AGE_3;
                if (!s.hasProperty(age) || s.getValue(age) < 3) return;
                Block.dropResources(s, level, pos, null, player, e.getSickle());
                level.setBlock(pos, s.setValue(age, 0), Block.UPDATE_ALL);
                level.levelEvent(null, LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(s));
                e.setCostDurability(true);
                return;
            }
            var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
            ItemInteractionResult with = s.useItemOn(ItemStack.EMPTY, level, player, InteractionHand.MAIN_HAND, hit);
            boolean picked = with.consumesAction();
            if (with == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) picked = s.useWithoutItem(level, player, hit) != InteractionResult.PASS;
            e.setCostDurability(picked);
        }
    }
}
