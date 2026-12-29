package dev.convergence.shaderfixes.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Wayland lets no program move the mouse pointer, so Minecraft's attempt each time a screen closes did nothing but write three error
 *  lines. There it is not asked for. While the pointer is held by the game GLFW only notes the position, which works everywhere. */
@Mixin(value = InputConstants.class, remap = false)
abstract class WaylandCursorMixin {
    @Redirect(method = "grabOrReleaseMouse", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwSetCursorPos(JDD)V"))
    private static void shaderfixes$notOnWayland(long window, double x, double y) {
        if (GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_WAYLAND || GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR) == GLFW.GLFW_CURSOR_DISABLED)
            GLFW.glfwSetCursorPos(window, x, y);
    }
}
