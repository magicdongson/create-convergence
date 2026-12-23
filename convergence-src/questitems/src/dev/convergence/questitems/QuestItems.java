package dev.convergence.questitems;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.config.EmiConfig;
import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.client.PositionedIngredient;
import dev.ftb.mods.ftbquests.FTBQuests;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.client.gui.quests.ValidItemsScreen;
import dev.ftb.mods.ftbquests.quest.Quest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** EMI only listens on inventory screens, and FTB Quests ships without a recipe viewer: this joins the two. */
@Mod(value = "questitems", dist = Dist.CLIENT)
public final class QuestItems {
    public static final Logger LOG = LoggerFactory.getLogger("QuestItems");

    /** The quest book screen EMI was opened from, and the quest that was open in it. */
    private static Screen book;
    private static Quest quest;

    public QuestItems(IEventBus modBus) {
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener((ResourceManagerReloadListener) CardItems::load));
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            try {
                FTBQuests.setRecipeModHelper(new EmiHelper());
            } catch (IllegalStateException other) {
                LOG.info("another mod already connects FTB Quests to a recipe viewer; its clicks stay");
            }
        }));
        NeoForge.EVENT_BUS.addListener(QuestItems::onKey);
        NeoForge.EVENT_BUS.addListener(QuestItems::onInit);
    }

    /** R and U (or whatever EMI is set to) on anything in the quest book that is an item. */
    private static void onKey(ScreenEvent.KeyPressed.Pre e) {
        if (!(e.getScreen() instanceof IScreenWrapper w) || !(w.getGui() instanceof QuestScreen || w.getGui() instanceof ValidItemsScreen)) return;
        boolean uses = EmiConfig.viewUses.matchesKey(e.getKeyCode(), e.getScanCode());
        if (!uses && !EmiConfig.viewRecipes.matchesKey(e.getKeyCode(), e.getScanCode())) return;
        // an open quest lies on top of the page, and the page does not know what is in it
        Panel top = w.getGui().getTopModalPanel().map(Panel.class::cast).orElse(w.getGui());
        ItemStack stack = top.getIngredientUnderMouse().map(PositionedIngredient::ingredient)
                .filter(ItemStack.class::isInstance).map(ItemStack.class::cast).orElse(ItemStack.EMPTY);
        if (show(stack, uses)) e.setCanceled(true);
    }

    /** Left shows recipes, right shows uses. False when there is nothing to show. */
    public static boolean click(MouseButton button, ItemStack stack) {
        return (button.isLeft() || button.isRight()) && show(stack, button.isRight());
    }

    public static boolean show(ItemStack stack, boolean uses) {
        if (stack.isEmpty()) return false;
        EmiStack emi = EmiStack.of(stack.copyWithCount(1));
        if (uses) EmiApi.displayUses(emi);
        else EmiApi.displayRecipes(emi);
        return true;
    }

    public static void leaving(Screen screen) {
        book = screen;
        quest = screen instanceof IScreenWrapper w && w.getGui() instanceof QuestScreen q ? q.getViewedQuest() : null;
    }

    /** FTB Quests closes the open quest with its screen; coming back from EMI opens it again. */
    private static void onInit(ScreenEvent.Init.Post e) {
        if (e.getScreen() != book) {
            if (!(e.getScreen() instanceof dev.emi.emi.screen.RecipeScreen)) forget();
            return;
        }
        Quest back = quest;
        forget();
        if (back != null && ((IScreenWrapper) e.getScreen()).getGui() instanceof QuestScreen q)
            Minecraft.getInstance().tell(() -> q.open(back, false));
    }

    private static void forget() {
        book = null;
        quest = null;
    }
}
