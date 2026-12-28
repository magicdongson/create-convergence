package dev.convergence.nexustest;

/** Sorting, the HUD beside the hotbar, "Clear Items" and the question before a skill is bought, in one game. */
final class Polish {
    static void main() {
        NexusTest.create();
        for (Runnable r : new Runnable[]{SkillAsk::main, ClearGrid::main, HudRoom::main, Worn::main, Sorting::main})
            try { r.run(); } catch (RuntimeException e) { NexusTest.check("stopped by " + e, false); e.printStackTrace(); }
    }
}
