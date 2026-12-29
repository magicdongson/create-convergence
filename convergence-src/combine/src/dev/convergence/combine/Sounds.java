package dev.convergence.combine;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** The mod's own sounds. tools/sounds.py makes the files and sounds.json; every name in there becomes a sound here. */
final class Sounds {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Combine.ID);
    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> ALL = new HashMap<>();

    static void register(IEventBus bus) {
        try (var in = new InputStreamReader(Sounds.class.getResourceAsStream("/assets/combine/sounds.json"), StandardCharsets.UTF_8)) {
            JsonObject all = JsonParser.parseReader(in).getAsJsonObject();
            for (String name : all.keySet()) ALL.put(name, SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Combine.id(name))));
        } catch (java.io.IOException e) { throw new IllegalStateException("combine: sounds.json", e); }
        SOUNDS.register(bus);
    }

    /** Never twice at the same pitch. */
    static void play(ServerLevel l, Vec3 at, String name, double volume, double pitch) {
        var s = ALL.get(name);
        if (s == null) { Combine.LOG.warn("No sound called {}", name); return; }
        l.playSound(null, at.x, at.y, at.z, s.get(), SoundSource.PLAYERS, (float) volume, (float) (pitch * (0.94 + l.random.nextDouble() * 0.12)));
    }
    static void play(ServerLevel l, Vec3 at, String name, double volume) { play(l, at, name, volume, 1); }

    private Sounds() {}
}
