package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.worldrules.SummonedSteed;
import icy.betterhorses.net.HorseTracker;
import java.util.List;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.GameType;

/** The horse of the Summon Horse spell after leaving the world and coming back, on foot and in the saddle: still one, still a summon. */
final class WorldSteed {
    private static List<AbstractHorse> horses(ServerPlayer p) { return p.serverLevel().getEntitiesOfClass(AbstractHorse.class, p.getBoundingBox().inflate(60)); }

    private static void relog() {
        run(() -> { mc.level.disconnect(); mc.disconnect(new GenericMessageScreen(Component.empty())); mc.setScreen(new TitleScreen()); });
        sleep(4000);
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {}));
        inWorld("back in the world");
        close(); sleep(3000);
    }

    private static void look(String when) {
        log(when + ": " + server(p -> horses(p).stream().map(h -> BuiltInRegistries.ENTITY_TYPE.getKey(h.getType()) + " of " + h.getOwnerUUID() + " tags " + h.getTags()).toList()));
        check(when + ": one horse, the summoned one", server(p -> horses(p).size() == 1 && horses(p).get(0) instanceof SummonedSteed));
        check(when + ": the caster's, saddled, in no herd list", server(p -> horses(p).stream().allMatch(h -> h instanceof SummonedSteed s && s.getSummoner() == p && p.getUUID().equals(s.getOwnerUUID()) && s.isSaddled())
            && HorseTracker.getAll().stream().noneMatch(h -> h instanceof SummonedSteed)));
    }

    static void main() {
        if (mc.player == null) create();
        close();
        srv(p -> { p.setInvulnerable(true); p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); });
        World2.cast(1);
        look("called");
        String saved = server(p -> { CompoundTag t = new CompoundTag(); horses(p).get(0).save(t); var e = EntityType.create(t, p.serverLevel()).orElse(null); return t.getString("id") + ", " + t.getString("BH_EntityId") + ", loaded " + (e == null ? null : e.getClass().getSimpleName()); });
        check("saved as itself: " + saved, saved.equals("worldrules:summoned_steed, , loaded SummonedSteed"));
        relog();
        look("after a relog");
        srv(p -> p.startRiding(horses(p).get(0), true));
        sleep(800);
        check("in the saddle", server(p -> p.getVehicle() instanceof AbstractHorse));
        relog();
        look("after a relog in the saddle");
        log("in the saddle again: " + server(p -> p.getVehicle() != null));
        srv(ServerPlayer::stopRiding); sleep(500);
        World2.cast(1);
        check("casting again sends it away", server(p -> horses(p).isEmpty()));
    }
}
