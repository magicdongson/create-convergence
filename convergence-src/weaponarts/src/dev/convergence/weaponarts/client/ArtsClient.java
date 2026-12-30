package dev.convergence.weaponarts.client;

import dev.convergence.weaponarts.Art;
import dev.convergence.weaponarts.Moves;
import dev.convergence.weaponarts.Show;
import dev.convergence.weaponarts.WeaponArts;
import net.bettercombat.client.animation.PlayerAttackAnimatable;
import net.bettercombat.logic.AnimatedHand;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = WeaponArts.ID, dist = Dist.CLIENT)
public final class ArtsClient {
    public ArtsClient() {
        Show.play = ArtsClient::play;
        NeoForge.EVENT_BUS.addListener(ArtsClient::tooltip);
    }

    private static void play(Show m) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(m.player()) instanceof AbstractClientPlayer p) || !(p instanceof PlayerAttackAnimatable a)) return;
        if (m.art() < 0) { a.stopAttackAnimation(4); return; }
        Art art = Art.values()[m.art()];
        a.playAttackAnimation(Moves.animation(art), art == Art.MACE ? AnimatedHand.MAIN_HAND : AnimatedHand.TWO_HANDED, Moves.length(art), Moves.upswing(art));
    }

    private static void tooltip(ItemTooltipEvent e) {
        Art a = Art.of(e.getItemStack().getItem());
        if (a == null) return;
        String key = "weaponarts.move." + Moves.name(a);
        int at = Math.min(1, e.getToolTip().size());
        e.getToolTip().add(at, Component.translatable("weaponarts.use", Component.translatable(key).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY));
        e.getToolTip().add(at + 1, Component.literal(" ").append(Component.translatable(key + ".good")).withStyle(ChatFormatting.DARK_GREEN));
        e.getToolTip().add(at + 2, Component.literal(" ").append(Component.translatable(key + ".bad")).withStyle(ChatFormatting.RED));
    }
}
