package dev.convergence.nexus.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import dev.convergence.nexus.mixin.KeyMappingAccess;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.KeyMapping;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.slf4j.Logger;

/**
 * Keys that survive updates. For each key, the first of these that knows it decides:
 * 1. the player's options.txt;
 * 2. config/nexus-keys.txt, what the player last had. It is written whenever the game saves its options, and keeps keys of mods that are
 *    missing right now, so neither a lost options.txt nor a mod that was away for a while resets anything;
 * 3. config/nexus-default-keys.txt, the pack's own choice, which also is what the Reset buttons go back to;
 * 4. the mod the key belongs to.
 * A line is written as in options.txt without its "key_" (name:key:MODIFIER). In the pack's file "old.name > new.name" carries a renamed key over.
 */
public final class KeyMemory {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Path PACK = FMLPaths.CONFIGDIR.get().resolve("nexus-default-keys.txt"), OWN = FMLPaths.CONFIGDIR.get().resolve("nexus-keys.txt");
    private static boolean loaded;

    private KeyMemory() {}

    /** @return whether all keys are there: when only keys are read, and whenever options are read after that */
    public static boolean time(boolean onlyKeys) { return onlyKeys || loaded; }

    /** Before options.txt is read: every key starts from the pack's choice. */
    public static void before(KeyMapping[] keys) {
        Map<String, String> pack = read(PACK, "");
        for (KeyMapping k : keys) {
            String v = pack.get(k.getName());
            if (v == null) continue;
            var a = (KeyMappingAccess) k;
            var was = new String[]{a.nexus$defaultKey().getName(), k.getDefaultKeyModifier().name()};
            try {
                a.nexus$defaultKey(key(v));
                a.nexus$defaultModifier(modifier(v));
                k.setKeyModifierAndCode(modifier(v), key(v));
            } catch (RuntimeException e) { LOG.warn("nexus-default-keys.txt: {}:{} is no key, it stays {}", k.getName(), v, was[0]); }
        }
    }

    /** After options.txt was read: what it did not mention comes from the player's own list. */
    public static void after(KeyMapping[] keys, Path options) {
        Map<String, String> saved = read(options, "key_"), own = read(OWN, "");
        Map<String, String> renamed = renamed();
        int n = 0;
        for (KeyMapping k : keys) {
            if (saved.containsKey(k.getName())) continue;
            String old = renamed.get(k.getName()), v = own.get(k.getName());
            if (v == null && old != null) v = saved.getOrDefault(old, own.get(old));
            if (v == null) continue;
            try { k.setKeyModifierAndCode(modifier(v), key(v)); n++; } catch (RuntimeException e) { LOG.warn("nexus-keys.txt: {}:{} is no key", k.getName(), v); }
        }
        if (n > 0) LOG.info("{} keys were not in options.txt and are back as the player had them", n);
        KeyMapping.resetMapping();
        loaded = true;
    }

    /** After the game saved its options. */
    public static void saved(KeyMapping[] keys) {
        if (!loaded) return; // not all keys are known yet
        Map<String, String> own = new TreeMap<>(read(OWN, "")), now = new TreeMap<>(own);
        for (KeyMapping k : keys) now.put(k.getName(), k.saveString() + (k.getKeyModifier() != KeyModifier.NONE ? ":" + k.getKeyModifier() : ""));
        if (now.equals(own)) return;
        List<String> l = new ArrayList<>(List.of("# Your keys, remembered by Nexus so an update cannot reset them. Written by the game: change keys in its Controls screen."));
        now.forEach((a, b) -> l.add(a + ":" + b));
        try {
            Path part = OWN.resolveSibling("nexus-keys.txt.part");
            Files.write(part, l);
            Files.move(part, OWN, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) { LOG.warn("Could not write {}", OWN, e); }
    }

    private static InputConstants.Key key(String v) { return InputConstants.getKey(v.split(":")[0]); }
    private static KeyModifier modifier(String v) { int i = v.indexOf(':'); return i < 0 ? KeyModifier.NONE : KeyModifier.valueFromString(v.substring(i + 1)); }

    private static List<String> lines(Path p) {
        if (!Files.isRegularFile(p)) return List.of();
        try { return Files.readAllLines(p); } catch (IOException e) { LOG.warn("Could not read {}", p, e); return List.of(); }
    }

    private static Map<String, String> read(Path p, String prefix) {
        Map<String, String> m = new HashMap<>();
        for (String s : lines(p)) {
            int i = s.indexOf(':');
            if (i > 0 && s.startsWith(prefix) && !s.startsWith("#")) m.put(s.substring(prefix.length(), i), s.substring(i + 1).strip());
        }
        return m;
    }

    /** New name to old name. */
    private static Map<String, String> renamed() {
        Map<String, String> m = new HashMap<>();
        for (String s : lines(PACK)) if (!s.startsWith("#") && s.contains(" > ")) { String[] w = s.split(" > "); m.put(w[1].strip(), w[0].strip()); }
        return m;
    }
}
