package dev.convergence.packpolish;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

/**
 * Which resource packs the screen shows. Mods bring more than twenty of their own: parts that are always on and cannot be moved to any use,
 * and other looks for a single block. They keep working; the screen leaves them out until "Show all" is pressed.
 */
public final class PackList {
    public static boolean all;

    public static boolean ours(PackRepository r) { return r == Minecraft.getInstance().getResourcePackRepository(); }

    /** The game's own, whatever lies in the folder, and every pack from a mod that somebody can switch off. */
    public static boolean shown(String id, boolean required, boolean on) {
        return all || id.equals("vanilla") || id.equals("programmer_art") || id.equals("high_contrast") || id.startsWith("file/") || on && !required;
    }

    public static boolean shown(Pack p, boolean on) { return shown(p.getId(), p.isRequired(), on); }
}
