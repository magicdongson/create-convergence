package dev.convergence.nexustest;

/** One start of the whole pack for both: tool heads and their repair, tool slots on the body and before a mob. */
final class EquipFull {
    static void main() {
        ModularTools.main();
        NexusTest.close();
        ToolBody.main();
    }
}
