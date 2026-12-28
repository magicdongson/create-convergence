package dev.convergence.shaderfixes;

/**
 * Ars Nouveau draws the sky a second time in every frame, into a picture for its sky blocks. The cloud layers of Create Atmospherics keep
 * their meshes from frame to frame and leave out what the camera does not see. In the second sky the view of the camera is not set yet: a
 * mesh made there was cut for a wrong direction and then stayed on the screen for up to half a second. That was the clouds popping in and
 * out without a shader pack. The layers now sit out the second sky (they would lie turned wrong in it); the sky and the low cloud deck stay.
 */
public final class SecondSky {
    public static boolean now;
    private SecondSky() {}
}
