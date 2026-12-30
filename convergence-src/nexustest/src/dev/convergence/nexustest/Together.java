package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

/**
 * Several tests in one game and one world, so that the whole pack starts only once: --part "Offgrid:looks,Shelves,Frost".
 * What stands behind a colon is that test's own part, a plus sign between several of them. A test that stops with an error does not stop the next.
 */
final class Together {
    static void main() {
        for (String s : System.getProperty("nexustest.part", "").split(",")) {
            String name = s.contains(":") ? s.substring(0, s.indexOf(':')) : s;
            System.setProperty("nexustest.part", s.contains(":") ? s.substring(s.indexOf(':') + 1).replace('+', ',') : "");
            log("==== " + s);
            try {
                var m = Class.forName("dev.convergence.nexustest." + name).getDeclaredMethod("main");
                m.setAccessible(true);
                m.invoke(null);
            } catch (java.lang.reflect.InvocationTargetException e) { check(name + " stopped: " + e.getCause(), false); e.getCause().printStackTrace(); }
            catch (ReflectiveOperationException | NoClassDefFoundError e) { check("there is a test called " + name + ": " + e, false); }
        }
    }
}
