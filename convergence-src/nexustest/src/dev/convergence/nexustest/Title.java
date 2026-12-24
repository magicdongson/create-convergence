package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import org.lwjgl.glfw.GLFW;

/** The pack's title screen: pictures at several sizes, nothing overlaps or leaves the window, every button still does its job. */
final class Title {
    private static List<AbstractWidget> widgets() { return client(() -> mc.screen.children().stream().filter(c -> c instanceof AbstractWidget).map(c -> (AbstractWidget) c).toList()); }
    private static void size(int w, int h, int scale) {
        run(() -> { GLFW.glfwSetWindowSize(mc.getWindow().getWindow(), w, h); }); sleep(500);
        run(() -> { mc.options.guiScale().set(scale); mc.resizeDisplay(); }); sleep(500);
        String n = mc.getWindow().getWidth() + "x" + mc.getWindow().getHeight() + "_" + scale; List<AbstractWidget> l = widgets(); boolean in = true, apart = true;
        for (var a : l) {
            in &= a.getX() >= 0 && a.getY() >= 0 && a.getRight() <= mc.screen.width && a.getBottom() <= mc.screen.height;
            for (var b : l) if (a != b && a.getX() < b.getRight() && b.getX() < a.getRight() && a.getY() < b.getBottom() && b.getY() < a.getBottom()) { apart = false; log("overlap " + a.getMessage().getString() + " / " + b.getMessage().getString()); }
        }
        check("inside the window " + n, in); check("nothing overlaps " + n, apart); shot("title_" + n);
    }
    static void main() {
        sleep(2500);
        for (var w : widgets()) log("button " + w.getClass().getName() + " \"" + w.getMessage().getString() + "\" " + w.getX() + "," + w.getY() + " " + w.getWidth() + "x" + w.getHeight());
        size(1920, 1080, 3); size(1920, 1080, 4); size(854, 480, 2); size(640, 480, 2); size(3840, 1080, 2); size(1280, 720, 2);
        int fps = client(() -> mc.getFps()); log("fps " + fps);
        for (String name : List.of("Singleplayer", "Multiplayer", "Mods", "Options...")) {
            var b = widgets().stream().filter(w -> w.getMessage().getString().equals(name)).findFirst();
            check("has " + name, b.isPresent()); if (b.isEmpty()) continue;
            hover(b.get().getX() + 20, b.get().getY() + 9); sleep(300); if (name.equals("Multiplayer")) shot("hover");
            click(b.get().getX() + 20, b.get().getY() + 9, 0); sleep(900);
            check(name + " opens " + client(() -> mc.screen.getClass().getSimpleName()), client(() -> !(mc.screen instanceof TitleScreen))); shot("opens_" + name.replace(".", ""));
            run(() -> mc.setScreen(new TitleScreen())); sleep(500);
        }
        check("has Quit", widgets().stream().anyMatch(w -> w instanceof Button && w.getMessage().getString().equals("Quit Game")));
    }
}
