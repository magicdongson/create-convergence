package dev.convergence.kitchenhands.client;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IPot;
import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IStockpot;
import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.ITeapot;
import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.PotBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.SteamerBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.*;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import dev.convergence.kitchenhands.Hands;
import dev.convergence.kitchenhands.KitchenHands;
import dev.convergence.kitchenhands.KitchenHands.Kind;
import dev.convergence.kitchenhands.Steps;
import dev.convergence.kitchenhands.Work;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.joml.Vector3f;

/** The player's side of a station: left click works it, right click is the other thing (the lid, taking something back), and shovel and knife work on while the button is down. */
final class WorkBehavior implements StationBehavior {
    static final String WORK = "work";
    /** How far (pixels) the shovel or the knife goes for one stir or cut, and the fewest ticks between two. */
    private static final float STROKE = 4;
    private static final int PAUSE = 4;

    private final Kind kind;
    private final Set<Item> useful = new HashSet<>();
    private Vector3f last;
    private float gone;
    private int pause;
    private boolean working;
    private String told;
    private double x, y;
    private int rest;

    WorkBehavior(Kind kind) { this.kind = kind; }

    @Override
    public void onOpen(StationView view) {
        useful.clear();
        told = null;
        rest = 0;
        for (var h : Recipes.all(view.level(), kind)) {
            for (var i : Steps.ingredients(h.value())) for (ItemStack s : i.getItems()) useful.add(s.getItem());
            var base = Steps.base(h.value());
            if (base != null) for (ItemStack s : base.getItems()) useful.add(s.getItem());
            for (ItemStack s : Steps.carrier(h.value()).getItems()) useful.add(s.getItem());
        }
        view.setInventoryFilter(this::useful);
    }

    private boolean useful(ItemStack s) {
        if (useful.contains(s.getItem())) return true;
        return switch (kind) {
            case WOK -> s.is(TagMod.KITCHEN_SHOVEL) || s.is(TagMod.OIL) || s.is(ModItems.OIL_POT.get()) || s.has(DataComponents.FOOD);
            case STOCKPOT -> s.is(ModItems.STOCKPOT_LID.get()) || s.has(DataComponents.FOOD) || s.getCapability(Capabilities.FluidHandler.ITEM) != null;
            case CHOPPING_BOARD -> s.is(TagMod.KITCHEN_KNIFE);
            case TEAPOT -> s.getCapability(Capabilities.FluidHandler.ITEM) != null;
            case STEAMER -> s.is(ModItems.STEAMER.get());
            default -> false;
        };
    }

    private static Player me() { return KitchenClient.mc().player; }
    private static ItemStack cursor() { return me().inventoryMenu.getCarried(); }

    private boolean tool(ItemStack s) { return kind == Kind.WOK && s.is(TagMod.KITCHEN_SHOVEL) || kind == Kind.CHOPPING_BOARD && s.is(TagMod.KITCHEN_KNIFE); }

    /** The left button does what is wanted next; two of those uses want a sneaking player. */
    private boolean sneaks(StationView view, ItemStack with, int button) {
        var be = view.level().getBlockEntity(view.pos());
        if (kind == Kind.WOK && with.is(TagMod.KITCHEN_SHOVEL)) return be instanceof PotBlockEntity p && p.getStatus() >= IPot.FINISHED;
        if (kind == Kind.CHOPPING_BOARD && with.isEmpty()) return true;
        return button == 1 && with.isEmpty() && kind != Kind.SHAWARMA_SPIT;
    }

    private void use(StationView view, boolean sneak, int slot) {
        Vec3 at = new Vec3(.5, .5, .5);
        var c = slot == Hands.CURSOR ? view.cursorOn(height()) : java.util.Optional.<Vector3f>empty();
        if (c.isPresent()) {
            Vec3 v = view.toWorld(c.get().x, c.get().y, c.get().z).subtract(Vec3.atLowerCornerOf(view.pos()));
            at = new Vec3(Math.clamp(v.x, 0, 1), Math.clamp(v.y, 0, 1), Math.clamp(v.z, 0, 1));
        }
        var d = new CompoundTag();
        d.putDouble("x", at.x); d.putDouble("y", at.y); d.putDouble("z", at.z);
        d.putBoolean("sneak", sneak);
        if (slot != Hands.CURSOR) d.putInt("slot", slot);
        view.sendAction(Work.USE, d);
        rehearse(view, at, sneak, slot);
    }

    /** The same use on this side, for its sounds and particles, as the game does it for a use by hand. The inventory waits for the server. */
    private static void rehearse(StationView view, Vec3 at, boolean sneak, int slot) {
        Player p = me();
        var inv = p.getInventory();
        ItemStack[] was = new ItemStack[inv.getContainerSize()];
        for (int i = 0; i < was.length; i++) { was[i] = inv.getItem(i); inv.setItem(i, was[i].copy()); }
        ItemStack held = p.inventoryMenu.getCarried();
        p.inventoryMenu.setCarried(held.copy());
        try {
            Hands.use(p, new BlockHitResult(Vec3.atLowerCornerOf(view.pos()).add(at), Direction.UP, view.pos(), false), sneak, slot);
        } finally {
            for (int i = 0; i < was.length; i++) inv.setItem(i, was[i]);
            p.inventoryMenu.setCarried(held);
        }
    }

    private float height() {
        return switch (kind) { case WOK -> 3; case STOCKPOT, SHAWARMA_SPIT -> 8; case CHOPPING_BOARD, BAMBOO_TRAY -> 2; case TEAPOT -> 6; case STEAMER -> 10; case MILLSTONE -> 14; };
    }

    @Override
    public boolean onItemClick(StationView view, String node, ItemStack stack, int button, boolean shift) {
        if (!WORK.equals(node)) return false;
        if (button == 1 && !tool(stack)) return false; // the library puts the stack away
        if (tool(stack)) { working = true; last = view.cursorOn(height()).orElse(null); gone = 0; pause = PAUSE; }
        use(view, sneaks(view, stack, button), Hands.CURSOR);
        return true;
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Click c && WORK.equals(c.node())) use(view, sneaks(view, ItemStack.EMPTY, c.button()), Hands.CURSOR);
    }

    @Override
    public boolean onInventoryShiftClick(StationView view, int slot, ItemStack stack) {
        if (slot < 0 || slot >= me().getInventory().items.size()) return false;
        use(view, sneaks(view, stack, 0), slot);
        return true;
    }

    @Override
    public void tick(StationView view) {
        if (!view.isFocused()) return;
        ItemStack held = cursor();
        hints(view, hint(view, held));
        if (pause > 0) pause--;
        if (!working) return;
        if (!KitchenClient.mc().mouseHandler.isLeftPressed() || !tool(held)) { working = false; return; }
        Vector3f now = view.cursorOn(height()).orElse(null);
        if (now != null && last != null && now.x > 0 && now.x < 16 && now.z > 0 && now.z < 16) gone += now.distance(last);
        last = now;
        if (gone < STROKE || pause > 0) return;
        gone = 0;
        pause = PAUSE;
        // serving takes a click of its own: food just done stays in the wok while the shovel still goes round
        if (!sneaks(view, held, 0)) use(view, false, Hands.CURSOR);
    }

    /** What to do is said once when it changes, and again beside a cursor that rests: the food stays in sight while somebody works. */
    private void hints(StationView view, String key) {
        var text = Component.translatable("kitchenhands." + kind.path() + "." + key);
        if (!key.equals(told)) { told = key; view.showCaption(Component.literal(text.getString().replace("\n", ". ")), 3); }
        var mouse = KitchenClient.mc().mouseHandler;
        boolean still = mouse.xpos() == x && mouse.ypos() == y;
        x = mouse.xpos();
        y = mouse.ypos();
        rest = still ? rest + 1 : 0;
        view.node(WORK).ifPresent(n -> n.setTooltip(rest >= 25 ? text : null));
    }

    /** The key of the line beside the cursor: what is to be done now. */
    private String hint(StationView view, ItemStack held) {
        var level = view.level();
        var state = level.getBlockState(view.pos());
        return switch (level.getBlockEntity(view.pos())) {
            case PotBlockEntity p -> p.getStatus() == IPot.BURNT ? "burnt" : p.getStatus() == IPot.FINISHED ? p.hasCarrier() ? "done_dish" : "done"
                    : !p.hasHeatSource(level) ? "cold" : !state.getValue(PotBlock.HAS_OIL) ? "oil" : p.getStatus() == IPot.COOKING ? "stir"
                    : p.getInputs().stream().allMatch(ItemStack::isEmpty) ? "empty" : "fill";
            case StockpotBlockEntity p -> p.hasLid() ? p.getStatus() == IStockpot.FINISHED ? "lid_done" : p.hasHeatSource(level) ? "lid" : "cold"
                    : p.getStatus() == IStockpot.FINISHED ? p.getSyrupUses() > 0 ? "syrup" : "done" : p.getStatus() == IStockpot.PUT_SOUP_BASE ? "base"
                    : p.getStatus() == IStockpot.COOKING ? "cooking" : p.getInputs().stream().allMatch(ItemStack::isEmpty) ? "empty" : "fill";
            case ChoppingBoardBlockEntity b -> b.getCurrentCutStack().isEmpty() ? "empty" : "cut";
            case MillstoneBlockEntity m -> !m.isOutputEmpty() ? "full" : m.getInput().isEmpty() ? "empty" : m.hasEntity() ? "turning" : "animal";
            case SteamerBlockEntity s -> level.getBlockState(view.pos().above()).is(state.getBlock()) ? "under" : state.getValue(SteamerBlock.HAS_LID) ? s.hasHeatSource(level) ? "lid" : "cold"
                    : s.getItems().stream().allMatch(ItemStack::isEmpty) ? "empty" : "open";
            case ShawarmaSpitBlockEntity s -> !s.cookedItem.isEmpty() && s.cookTime <= 0 ? "done" : s.cookingItem.isEmpty() ? "empty" : "cooking";
            case BambooTrayBlockEntity t -> t.isEmpty() ? "empty" : "drying";
            case TeapotBlockEntity t -> t.getStatus() == ITeapot.FINISHED ? "done" : !t.hasHeatSource(level) ? "cold" : t.getStatus() == ITeapot.PROCESSING ? "brewing"
                    : t.getTeaFluidId().equals(com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.TeapotRecipeSerializer.EMPTY_TEA_FLUID) ? "water" : t.getInput().isEmpty() ? "empty" : "fill";
            case null, default -> "empty";
        };
    }
}
