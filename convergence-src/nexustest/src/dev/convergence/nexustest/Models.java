package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

/** Bodies and open tomes in one run; -part whole: with the foods and the voxel pack, for the whole pack. */
final class Models {
    static void main() throws Exception {
        if (System.getProperty("nexustest.part", "").equals("last")) { Bodies.main(); Larder.main(); return; }
        if (System.getProperty("nexustest.part", "").equals("rest")) { System.setProperty("nexustest.part", "voxels"); Larder.main(); System.setProperty("nexustest.part", "looks"); Bodies.shader(true); Tomebooks.main(); return; } // the end of "whole"; needs a heap of 8 GB in the whole pack
        boolean whole = System.getProperty("nexustest.part", "").equals("whole");
        System.setProperty("nexustest.part", whole ? "whole" : "armor"); Bodies.main();
        if (whole) { Larder.main(); System.setProperty("nexustest.part", "looks"); Bodies.shader(true); Tomebooks.main(); return; }
        Bodies.shader(false); System.setProperty("nexustest.part", "looks"); Tomebooks.main();
        Bodies.shader(true); Tomebooks.looks("_shader");
    }
}
