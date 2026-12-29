package dev.convergence.builderlinks;

import net.minecraft.nbt.CompoundTag;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;

/** What a Copycat Casing knows about the framed block it looks like. */
public interface Framed {
    /** The framed block as it would stand here with its camos, in no world; null when the casing looks like anything else. */
    FramedBlockEntity links$frame();

    /** What the framed block saves about itself. Set it before the material. */
    void links$setFrame(CompoundTag tag);
}
