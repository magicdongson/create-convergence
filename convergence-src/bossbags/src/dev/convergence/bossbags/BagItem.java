package dev.convergence.bossbags;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class BagItem extends Item {
    BagItem() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE)); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) open(p, s);
        // the game puts this back into the hand, and the hand may already hold something out of the bag
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    /** Everything happens on the server's one thread, and the bag leaves the ledger piece by piece as the items reach the player: a second opening finds nothing. */
    static void open(ServerPlayer p, ItemStack s) {
        var claim = s.get(BossBags.CLAIM.get());
        if (claim == null) return;
        if (!claim.owner().equals(p.getUUID())) { say(p, "not_yours", claim.ownerName()); return; }
        Ledger ledger = Ledger.of(p.server);
        Ledger.Bag b = ledger.find(s);
        if (b == null) { s.setCount(0); say(p, "empty"); return; }
        if (!p.isAlive() || p.isSpectator()) return;
        List<Component> got = new ArrayList<>();
        boolean last = b.unknown.isEmpty();
        if (last) s.setCount(0);  // its own slot is free for what is inside
        for (var it = b.items.iterator(); it.hasNext(); ) {
            ItemStack in = it.next(), before = in.copy();
            // a full inventory in Creative swallows items, so it is asked first
            if (p.getInventory().getFreeSlot() >= 0 || p.getInventory().getSlotWithRemainingSpace(in) >= 0) p.getInventory().add(in);
            int n = before.getCount() - in.getCount();
            if (n > 0) got.add(Component.literal(n + " ").append(before.getHoverName()));
            if (in.isEmpty()) it.remove();
        }
        ledger.setDirty();
        if (b.items.isEmpty() && last) ledger.remove(b);
        else if (last) {
            // something did not fit: the bag stays, in the hand if there is room, else it waits
            ledger.recall(b);
            Delivery.deliver(p, false);
            say(p, "no_room", b.items.size());
        } else say(p, "unknown_items", b.unknown.size());
        p.inventoryMenu.broadcastChanges();
        if (got.isEmpty()) return;
        p.sendSystemMessage(Component.translatable("message.bossbags.opened", b.name, ComponentUtils.formatList(got, Component.literal(", "))).withStyle(ChatFormatting.GRAY));
        ServerLevel level = p.serverLevel();
        level.playSound(null, p.blockPosition(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.PLAYERS, 1, 0.8F);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4F, 1.4F);
        level.sendParticles(dust(b.color), p.getX(), p.getY() + 1.1, p.getZ(), 24, 0.4, 0.4, 0.4, 0);
    }

    static void say(ServerPlayer p, String key, Object... with) { p.displayClientMessage(Component.translatable("message.bossbags." + key, with), true); }

    static DustParticleOptions dust(int color) { return new DustParticleOptions(Vec3.fromRGB24(color).toVector3f(), 1); }

    /** An item without a bag behind it falls to dust; one in the wrong pocket goes home. */
    @Override public void inventoryTick(ItemStack s, Level level, Entity e, int slot, boolean selected) {
        if (!(e instanceof ServerPlayer p) || p.tickCount % 20 != 0 || !s.has(BossBags.CLAIM.get())) return;
        Ledger ledger = Ledger.of(p.server);
        Ledger.Bag b = ledger.find(s);
        if (b == null) { s.setCount(0); say(p, "empty"); }
        else if (!b.owner.equals(p.getUUID())) { s.setCount(0); ledger.recall(b); say(p, "went_home", b.ownerName); }
        else if (b.state != Ledger.State.HELD) ledger.state(b, Ledger.State.HELD, level.getGameTime());
    }

    // ---- on the ground ----
    @Override public boolean canBeHurtBy(ItemStack s, DamageSource source) { return false; }
    @Override public int getEntityLifespan(ItemStack s, Level level) { return Integer.MAX_VALUE; }

    @Override public boolean onEntityItemUpdate(ItemStack s, ItemEntity e) {
        var claim = s.get(BossBags.CLAIM.get());
        if (claim == null) return false;
        if (e.level() instanceof ServerLevel level) {
            if (e.tickCount == 1 || e.tickCount % 20 == 0) {
                Ledger ledger = Ledger.of(level.getServer());
                Ledger.Bag b = ledger.find(s);
                if (b == null) { e.discard(); return true; }
                if (e.tickCount == 1) guard(e, b);  // also for one thrown out of an inventory
                if (b.state != Ledger.State.GROUND) ledger.state(b, Ledger.State.GROUND, level.getGameTime());
            }
            if (e.getY() < level.getMinBuildHeight() - 4) {
                Ledger ledger = Ledger.of(level.getServer());
                if (ledger.find(s) instanceof Ledger.Bag b) ledger.recall(b);
                e.discard();
                return true;
            }
        } else if (e.tickCount % 4 == 0) {
            var r = e.level().random;
            e.level().addParticle(dust(claim.color()), e.getX() + (r.nextFloat() - 0.5) * 0.5, e.getY() + 0.2 + r.nextFloat() * 0.6, e.getZ() + (r.nextFloat() - 0.5) * 0.5, 0, 0.02, 0);
        }
        return false;
    }

    static void guard(ItemEntity e, Ledger.Bag b) {
        e.setTarget(b.owner);
        e.setUnlimitedLifetime();
        e.setInvulnerable(true);
        e.setGlowingTag(true);
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        var c = s.get(BossBags.CLAIM.get());
        if (c == null) return;
        // the source, also if somebody gave the bag another name
        if (s.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME) && s.has(net.minecraft.core.component.DataComponents.ITEM_NAME)) lines.add(s.get(net.minecraft.core.component.DataComponents.ITEM_NAME).copy().withStyle(ChatFormatting.DARK_AQUA));
        lines.add(Component.translatable("item.bossbags.boss_bag.owner", c.ownerName()).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.bossbags.boss_bag.use").withStyle(ChatFormatting.DARK_GRAY));
        if (flag.isAdvanced()) lines.add(Component.literal(c.boss().toString()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
