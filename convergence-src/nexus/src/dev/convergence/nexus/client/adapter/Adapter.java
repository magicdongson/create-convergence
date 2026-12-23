package dev.convergence.nexus.client.adapter;

import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.page.PageBuilder;
import net.minecraft.client.player.LocalPlayer;

/** One mod's information panel. Implementations may use their mod's classes freely: they are created only when it is installed. */
public interface Adapter {
    void build(PageBuilder b, LocalPlayer p, NexusScreen s);
}
