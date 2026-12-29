package dev.convergence.nexustest;

/** The tests for the pack list, climbing and the ore glow one after the other, for one run in the whole pack. */
final class WorldAll {
    static void main() throws Exception { WorldPacks.main(); WorldClimb.main(); WorldOres.main(); }
}
