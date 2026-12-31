package dev.convergence.handfit;

import com.astemir.astemirlib.re.client.model.system.attachable.Attachable;
import io.redspace.ironslib.kinetic_weapon.KineticWeapon;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonSpecialItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Items whose movement in the hand is written into Minecraft's own hand by another mod, so that Punchy would lose it. */
final class OwnLook {
    private static final boolean MOONLIGHT = ModList.get().isLoaded("moonlight"), IRONS_LIB = ModList.get().isLoaded("irons_lib"), ASTEMIR = ModList.get().isLoaded("astemirlib_re") || ModList.get().isLoaded("astemirlib");
    /** By name, as nothing else is needed from them. */
    private static final Set<String> GUNS = Set.of("io.redspace.irons_artifice.item.GunItem"),
        MOVES = Set.of("net.hecco.subterrous.definition.item.BulwarkItem");
    /** Big models that their mod places in the hand by itself. Punchy tilts them into the player's face; found by looking at every weapon of the pack. */
    private static final Pattern BIG = Pattern.compile("cataclysm:(?!black_steel_(?!targe)|athame|khopesh).*|cataclysm_weaponery:.*|legendary_monsters:(?!enderitium_|void_sword|anchor_handle).*"
        + "|immersiveengineering:(buzzsaw|chemthrower|drill|railgun|revolver|shield)"
        + "|ars_nouveau:(enchanters_(sword|shield|fishing_rod)|spell_(bow|crossbow)|(splash|lingering)_flask_cannon)|arsdelight:enchanters_knife|undead_revamp2:(chainsword|wincallerfan)");
    private static final ResourceLocation THROWN = ResourceLocation.fromNamespaceAndPath("throwback", "blood_gold_spear");
    private static final Map<Item, Boolean> KNOWN = new IdentityHashMap<>(), TWO = new IdentityHashMap<>();

    static boolean has(ItemStack s) {
        if (s.isEmpty()) return false;
        return KNOWN.computeIfAbsent(s.getItem(), i -> is(i, MOVES) || big(s) || turns(s) || MOONLIGHT && Moon.has(i)) || IRONS_LIB && Spear.has(s) || ASTEMIR && Attached.has(s);
    }
    static boolean bothHands(ItemStack s) { return !s.isEmpty() && TWO.computeIfAbsent(s.getItem(), i -> is(i, GUNS)); }

    /** Fight Club draws a spear that is about to be thrown, but takes only the main hand from Punchy. In the other hand it gets this one too. */
    static boolean aimed(Player p, boolean main) {
        return p.isUsingItem() && main == (p.getUsedItemHand() == InteractionHand.MAIN_HAND) && BuiltInRegistries.ITEM.getKey(p.getUseItem().getItem()).equals(THROWN);
    }

    private static boolean is(Item i, Set<String> names) {
        for (Class<?> c = i.getClass(); c != null; c = c.getSuperclass()) if (names.contains(c.getName())) return true;
        return false;
    }

    /** Only what is worn or wielded: a block or food of these mods is held as any other. */
    private static boolean big(ItemStack s) { return s.getMaxStackSize() == 1 && BIG.matcher(BuiltInRegistries.ITEM.getKey(s.getItem()).toString()).matches(); }

    /** Whether the item has its own way to be held, which only Minecraft's hand asks for. */
    private static boolean turns(ItemStack s) {
        for (var m : IClientItemExtensions.of(s).getClass().getMethods())
            if (m.getName().equals("applyForgeHandTransform") && m.getDeclaringClass() != IClientItemExtensions.class) return true;
        return false;
    }

    private static final class Moon { static boolean has(Item i) { return IFirstPersonAnimationProvider.get(i) != null || IFirstPersonSpecialItemRenderer.get(i) != null; } }
    private static final class Spear { static boolean has(ItemStack s) { return KineticWeapon.has(s); } }
    private static final class Attached { static boolean has(ItemStack s) { return Attachable.candidatesForItem(s).length > 0; } }
}
