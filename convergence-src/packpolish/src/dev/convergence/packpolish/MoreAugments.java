package dev.convergence.packpolish;

import com.ashrex.augmented.common.augment.impl.ExperienceAugment;
import com.ashrex.augmented.common.augment.impl.FeedingAugment;
import com.ashrex.augmented.common.augment.impl.TrashAugment;
import com.ashrex.augmented.common.registry.ModAugments;
import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.common.BlockSnapshot;
import com.mrcrayfish.backpacked.common.augment.Augment;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.common.augment.Augments;
import com.mrcrayfish.backpacked.core.ModAugmentTypes;
import com.mrcrayfish.backpacked.event.BackpackedEvents;
import com.mrcrayfish.backpacked.inventory.BackpackInventory;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The second round of augments. The ids of their mods stay, so a backpack that holds them stays valid: "giant" (a joke, only a bigger picture) is Ballast, "experience" (the grave
 * keeps the experience already, so it came back twice) is Wellspring, "trash" (threw things in front of the feet, where they were picked up again) is Cinderbin. "swapping",
 * "feeding" and "farmhand" keep what they are for and do it better. Two of them grow with the bays that are open in the backpack.
 */
final class MoreAugments {
    private static final ResourceLocation BALLAST = ResourceLocation.fromNamespaceAndPath("packpolish", "ballast");
    private static final int REST = 60, PER_COAL = 64;

    /** The tool that came out of the pack, and what lies in its place. */
    private static final class Swap { int slot, pack, at, last; ItemStack tool, before; }
    private static final Map<Player, Swap> SWAPS = new WeakHashMap<>();
    /** Nexus' tool slots: which was in the hand before Switchup chose (-1 for the hotbar), which it chose, and the last stroke. */
    private static final class Turn { int was, now, last; }
    private static final Map<Player, Turn> TURNS = new WeakHashMap<>();
    private static boolean reaping;

    static void init() {
        NeoForge.EVENT_BUS.addListener(MoreAugments::strikes);
        BackpackedEvents.MINED_BLOCK.register((cut, tool, p) -> reaps(cut, p));
        NeoForge.EVENT_BUS.addListener(MoreAugments::tick);
    }

    /** How many bays of this backpack are open, 1 to 4. */
    static int bays(ItemStack pack) {
        var open = BackpackHelper.getUnlockableAugmentBays(pack);
        int n = 0;
        for (int i = 0; i < Augments.Position.values().length; i++) if (open != null && open.isUnlocked(i)) n++;
        return Math.max(1, n);
    }

    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.isAlive()) return;
        if (SWAPS.get(p) instanceof Swap s && p.tickCount - s.last > REST) { SWAPS.remove(p); back(p, s); }
        if (TURNS.get(p) instanceof Turn t && p.tickCount - t.last > REST) { TURNS.remove(p); if (ToolSlots.selected(p) == t.now) ToolSlots.select(p, t.was); } // unless the player has chosen since
        if (p.tickCount % 20 != 7) return;
        ballast(p);
        burn(p);
        eat(p);
        if (PackPolish.loaded("irons_spellbooks")) Wellspring.tick(p);
    }

    // ---- Ballast

    private static void ballast(ServerPlayer p) {
        int n = 0;
        for (BackpackInventory b : worn(p, ModAugmentTypes.GIANT.get())) n = Math.max(n, bays(b.getBackpackStack()));
        set(p, Attributes.KNOCKBACK_RESISTANCE, 0.1 * n, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.ARMOR_TOUGHNESS, 0.5 * n, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.MOVEMENT_SPEED, -0.02 * n, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static void set(ServerPlayer p, Holder<Attribute> what, double n, AttributeModifier.Operation op) {
        var a = p.getAttribute(what);
        if (a == null) return;
        var now = a.getModifier(BALLAST);
        if (n == 0) { if (now != null) a.removeModifier(BALLAST); }
        else if (now == null || now.amount() != n) a.addOrUpdateTransientModifier(new AttributeModifier(BALLAST, n, op));
    }

    private static List<BackpackInventory> worn(Player p, AugmentType<?> t) { return dev.convergence.packpolish.Augments.packs(p, t); }

    /** Puts a changed augment back into the bay it came from. */
    static void store(ItemStack pack, AugmentType<?> type, Augment<?> now) {
        Augments all = Augments.get(pack);
        for (Augments.Position at : Augments.Position.values()) if (all.getAugment(at).type() == type) { Augments.set(pack, all.setAugment(at, now)); return; }
    }

    // ---- Cinderbin

    /** What may be burned: of the listed kinds, and nothing that somebody has put work into. */
    static boolean junk(TrashAugment a, ItemStack s) {
        return !s.isEmpty() && a.test(s) && !s.isEnchanted() && !s.has(DataComponents.CUSTOM_NAME) && !s.has(DataComponents.CONTAINER) && !s.has(DataComponents.BUNDLE_CONTENTS);
    }

    private static void burn(ServerPlayer p) {
        int n = 0;
        for (var o : BackpackHelper.getBackpackInventoriesWithAugment(p, ModAugments.TRASH_AUGMENT.get())) {
            if (!(o.augment() instanceof TrashAugment a)) continue;
            BackpackInventory pack = o.inventory();
            boolean bag = a.invMode().checkBackpack(), own = a.invMode().checkPlayer(), changed = false;
            if (bag) for (int i = 0; i < pack.getContainerSize(); i++) if (junk(a, pack.getItem(i))) { n += pack.getItem(i).getCount(); pack.setItem(i, ItemStack.EMPTY); changed = true; }
            // not the hotbar and not what is worn
            if (own) for (int i = 9; i < 36; i++) if (junk(a, p.getInventory().getItem(i))) { n += p.getInventory().getItem(i).getCount(); p.getInventory().setItem(i, ItemStack.EMPTY); }
            if (n == 0) continue;
            int ash = p.getPersistentData().getInt("packpolish:ash") + n, coal = ash / PER_COAL;
            p.getPersistentData().putInt("packpolish:ash", ash % PER_COAL);
            if (coal > 0) { ItemStack left = pack.addItem(new ItemStack(Items.CHARCOAL, coal)); if (!left.isEmpty()) p.drop(left, false); changed = true; }
            if (changed) pack.setChanged();
            p.level().playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.12F, 1.6F);
            n = 0;
        }
    }

    // ---- Gutquench

    /** Plain food only: nothing that makes ill, and nothing that is kept for a moment of need. */
    private static boolean plain(ItemStack s, FoodProperties f) {
        return f != null && f.nutrition() > 0 && !f.canAlwaysEat() && s.getRarity().ordinal() < net.minecraft.world.item.Rarity.RARE.ordinal()
            && f.effects().stream().noneMatch(x -> x.effect().getEffect().value().getCategory() == MobEffectCategory.HARMFUL);
    }

    private static void eat(ServerPlayer p) {
        int missing = 20 - p.getFoodData().getFoodLevel();
        if (missing < 2 || p.getAbilities().invulnerable || p.isUsingItem()) return;
        for (var o : BackpackHelper.getBackpackInventoriesWithAugment(p, ModAugments.FEEDING_AUGMENT.get())) {
            if (!(o.augment() instanceof FeedingAugment a)) continue;
            BackpackInventory pack = o.inventory();
            int best = -1;
            float most = 0;
            for (int i = 0; i < pack.getContainerSize(); i++) {
                ItemStack s = pack.getItem(i);
                FoodProperties f = s.isEmpty() ? null : s.getFoodProperties(p);
                // nothing goes to waste, unless the need is great
                if (!plain(s, f) || f.nutrition() > missing && missing < 12) continue;
                float worth = a.mode().checkSaturation() ? f.saturation() : f.nutrition();
                if (worth > most || best < 0) { most = worth; best = i; }
            }
            if (best < 0) continue;
            dev.convergence.packpolish.Augments.consume(p, pack, best);
            return;
        }
    }

    // ---- Switchup

    private static void strikes(PlayerInteractEvent.LeftClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getAbilities().instabuild) return;
        Swap s = SWAPS.get(p);
        if (s != null) s.last = p.tickCount;
        if (TURNS.get(p) instanceof Turn t) t.last = p.tickCount;
        if (e.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        BlockState b = p.level().getBlockState(e.getPos());
        ItemStack hand = p.getMainHandItem();
        // a sword, a staff or a gun stays in the hand
        if (!hand.isEmpty() && (hand.is(ItemTags.SWORDS) || !hand.has(DataComponents.TOOL) && !(hand.getItem() instanceof BlockItem))) return;
        float now = worth(hand, b);
        List<BackpackInventory> packs = worn(p, ModAugments.SWAPPING_AUGMENT.get());
        BackpackInventory from = null;
        int at = -1, pack = -1;
        // clearly better, not a little: two pickaxes would change places all the time
        float best = now * 1.5F + 0.5F;
        for (int k = 0; k < packs.size(); k++) for (int i = 0; i < packs.get(k).getContainerSize(); i++) {
            ItemStack t = packs.get(k).getItem(i);
            if (t.isEmpty() || t.getCount() != 1 || !t.has(DataComponents.TOOL) || t.is(ItemTags.SWORDS)) continue;
            float w = worth(t, b);
            if (w > best) { best = w; from = packs.get(k); at = i; pack = k; }
        }
        if (PackPolish.loaded("nexus") && !packs.isEmpty()) {
            // a tool in one of Nexus' slots stays there and is only selected. It comes before an equal one in the backpack: nothing has to move
            int slot = ToolSlots.best(p, b, from == null ? best : best - 0.001F);
            if (slot >= 0) {
                if (s != null) { SWAPS.remove(p); back(p, s); }
                turn(p, slot);
                return;
            }
            if (from != null && ToolSlots.selected(p) >= 0) { // the tool from the backpack goes to the hotbar, never into a slot made for another kind
                turn(p, -1);
                hand = p.getMainHandItem();
            }
        }
        if (from == null) return;
        ItemStack tool = from.getItem(at), before = hand.copy();
        // what the hand held first is the best tool now: it simply comes back
        boolean home = s != null && s.slot == p.getInventory().selected && s.pack == pack && s.at == at && ItemStack.isSameItem(hand, s.tool) && ItemStack.matches(tool, s.before);
        // the second swap in a row puts the first tool back where the new one lay; the first thing in the hand still comes back in the end
        if (s != null && s.slot == p.getInventory().selected && s.pack == pack && ItemStack.isSameItem(hand, s.tool)) {
            ItemStack first = from.getItem(s.at);
            from.setItem(at, hand);
            if (at != s.at && ItemStack.matches(first, s.before)) { from.setItem(at, first); from.setItem(s.at, hand); }
            else { first = hand.copy(); }
            s.before = first.copy();
        } else {
            from.setItem(at, hand);
            s = new Swap();
            s.before = before;
            SWAPS.put(p, s);
        }
        s.slot = p.getInventory().selected;
        s.pack = pack;
        s.at = at;
        s.tool = tool.copy();
        s.last = p.tickCount;
        from.setChanged();
        if (home) SWAPS.remove(p);
        p.setItemInHand(InteractionHand.MAIN_HAND, tool);
    }

    private static void turn(ServerPlayer p, int to) {
        Turn t = TURNS.computeIfAbsent(p, x -> { Turn n = new Turn(); n.was = ToolSlots.selected(p); return n; });
        t.now = to;
        t.last = p.tickCount;
        ToolSlots.select(p, to);
    }

    /** All that names Nexus. */
    private static final class ToolSlots {
        private static final boolean ON = PackPolish.loaded("nexus");
        static int selected(Player p) { return ON ? dev.convergence.nexus.Belt.selected(p) : -1; }
        static void select(Player p, int n) { if (ON) dev.convergence.nexus.Belt.select(p, n); }

        static int best(Player p, BlockState b, float over) {
            int at = -1;
            for (var k : dev.convergence.nexus.Belt.Kind.values()) {
                ItemStack t = dev.convergence.nexus.Belt.get(p, k.ordinal());
                if (t.isEmpty() || !t.has(DataComponents.TOOL) || t.is(ItemTags.SWORDS) || k.ordinal() == selected(p)) continue;
                float w = worth(t, b);
                if (w > over) { over = w; at = k.ordinal(); }
            }
            return at;
        }
    }

    /** What a tool is worth on this block: its speed, and little if nothing drops. */
    private static float worth(ItemStack s, BlockState b) {
        float f = s.isEmpty() ? 1 : s.getDestroySpeed(b);
        return b.requiresCorrectToolForDrops() && !s.isCorrectToolForDrops(b) ? f * 0.01F : f;
    }

    /** Three seconds after the last stroke the hand holds again what it held before. */
    private static void back(ServerPlayer p, Swap s) {
        List<BackpackInventory> packs = worn(p, ModAugments.SWAPPING_AUGMENT.get());
        ItemStack hand = p.getInventory().getItem(s.slot);
        if (s.pack >= packs.size() || !ItemStack.isSameItem(hand, s.tool)) return;
        BackpackInventory pack = packs.get(s.pack);
        if (s.at >= pack.getContainerSize() || !ItemStack.matches(pack.getItem(s.at), s.before)) return;
        ItemStack before = pack.getItem(s.at);
        pack.setItem(s.at, hand);
        pack.setChanged();
        p.getInventory().setItem(s.slot, before);
    }

    // ---- Farmhand

    private static boolean ripe(BlockState s) {
        if (!(s.getBlock() instanceof BushBlock)) return false;
        if (s.getBlock() instanceof CropBlock c) return c.isMaxAge(s);
        for (var x : s.getProperties()) if (x instanceof IntegerProperty n && n.getName().equals("age")) return s.getValue(n) == n.getPossibleValues().stream().mapToInt(Integer::intValue).max().orElse(-1);
        return false;
    }

    /**
     * With a hoe in the hand the ripe crops around the one that was cut fall too. Each costs the hoe a point, and each is told to Backpacked as if it were cut by itself, so it
     * is planted again. This comes after the block is gone and not while it breaks: Backpacked remembers only one block at a time.
     */
    private static void reaps(BlockSnapshot cut, ServerPlayer p) {
        if (reaping || p.isShiftKeyDown() || !p.getMainHandItem().is(ItemTags.HOES) || !ripe(cut.state()) || worn(p, ModAugmentTypes.FARMHAND.get()).isEmpty()) return;
        reaping = true;
        try {
            for (BlockPos next : BlockPos.betweenClosed(cut.pos().offset(-1, 0, -1), cut.pos().offset(1, 0, 1))) {
                BlockPos at = next.immutable();
                ItemStack hoe = p.getMainHandItem();
                if (at.equals(cut.pos()) || !hoe.is(ItemTags.HOES) || !ripe(p.level().getBlockState(at))) continue;
                BlockSnapshot was = BlockSnapshot.capture(p.serverLevel(), at);
                if (!p.gameMode.destroyBlock(at)) continue;
                hoe.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
                BackpackedEvents.MINED_BLOCK.post().handle(was, hoe, p);
            }
        } finally { reaping = false; }
    }

    /** Keeps spare mana. Apart, because it needs Iron's Spells. */
    private static final class Wellspring {
        private static final int PER_BAY = 50;

        static void tick(ServerPlayer p) {
            var m = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p);
            float most = (float) p.getAttributeValue(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA), mana = m.getMana();
            for (var o : BackpackHelper.getBackpackInventoriesWithAugment(p, ModAugments.EXPERIENCE_AUGMENT.get())) {
                if (!(o.augment() instanceof ExperienceAugment a)) continue;
                ItemStack pack = o.inventory().getBackpackStack();
                int room = PER_BAY * bays(pack), has = Math.min(room, a.experience()), now = has;
                if (mana < most * 0.25F && has > 0) {
                    int gives = Math.min(has, Math.max(1, Math.round(most * 0.6F - mana)));
                    now -= gives;
                    mana += gives;
                    m.setMana(Math.min(most, mana));
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, new io.redspace.ironsspellbooks.network.SyncManaPacket(m));
                    p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.3F);
                } else if (mana >= most - 0.5F && p.tickCount % 100 < 20) now = Math.min(room, has + 5);
                if (now != a.experience() || a.max() != room) store(pack, ModAugments.EXPERIENCE_AUGMENT.get(), a.setMax(room).setXp(now));
            }
        }
    }

    private MoreAugments() {}
}
