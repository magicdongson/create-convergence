package dev.convergence.tetheredcam;

import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing;
import com.github.exopandora.shouldersurfing.api.client.Perspective;
import com.github.exopandora.shouldersurfing.api.event.IEventBus;
import com.github.exopandora.shouldersurfing.api.plugin.IShoulderSurfingPlugin;
import java.util.Arrays;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.fml.ModList;

/** The view over the shoulder. There the body looks where it walks, and turns to the crosshair when it hits or uses something. Shoulder Surfing sees that only by the attack and use keys,
 *  so this tells it about the other ways: a Better Combat swing hits long after the click, and spells are cast with keys of their own. Loaded only with Shoulder Surfing (shouldersurfing_plugin.json). */
public final class Shoulder implements IShoulderSurfingPlugin {
    private static final Pattern AIMS = Pattern.compile("key\\.(irons_spellbooks\\.(spellbook_cast|spell_quick_cast_\\d+)|ars_nouveau\\.qc\\d+|tyzs_skills\\.quick_cast_\\d+|cataclysm\\.(helmet_|chestplate_|boots_)?ability"
            + "|legendary_monsters\\.(mossy_chestplate_ability|fiery_boots_ability|helmet|skeloraptor_\\w+)|ntgl\\.(melee|alt))");
    /** Mods whose guns aim while the use key is down, without the game's own "uses an item". */
    private static final Set<String> GUNS = Set.of("irons_artifice", "ntgl");
    private static KeyMapping[] keys;

    @Override public void register(IEventBus bus) {
        boolean swings = ModList.get().isLoaded("bettercombat"), spells = ModList.get().isLoaded("irons_spellbooks");
        bus.register((com.github.exopandora.shouldersurfing.api.client.event.handler.ComputePlayerAttackStateEventHandler) e -> { if (swings && Swing.now()) e.setResult(true); });
        bus.register((com.github.exopandora.shouldersurfing.api.client.event.handler.ComputePlayerUseItemStateEventHandler) e -> { if (spells && Spell.now() || aims()) e.setResult(true); });
    }

    private static boolean aims() {
        if (keys == null) keys = Arrays.stream(Minecraft.getInstance().options.keyMappings).filter(k -> AIMS.matcher(k.getName()).matches()).toArray(KeyMapping[]::new);
        for (KeyMapping k : keys) if (k.isDown()) return true;
        var mc = Minecraft.getInstance();
        return mc.options.keyUse.isDown() && mc.player != null && GUNS.contains(BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getNamespace());
    }

    private static final class Swing { static boolean now() { return ((net.bettercombat.api.MinecraftClient_BetterCombat) Minecraft.getInstance()).isWeaponSwingInProgress(); } }
    private static final class Spell { static boolean now() { return io.redspace.ironsspellbooks.player.ClientMagicData.isCasting(); } }

    // ---- Freecam ----
    /** The view over the shoulder takes the mouse for itself and turns the body to it. True: it was on, and is off for the flight. */
    static boolean pause() {
        var s = IShoulderSurfing.getInstance();
        if (!s.isShoulderSurfing()) return false;
        s.changePerspective(Perspective.FIRST_PERSON);
        return true;
    }

    static void resume() { IShoulderSurfing.getInstance().changePerspective(Perspective.SHOULDER_SURFING); }
}
