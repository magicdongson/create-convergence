package dev.convergence.nexustest;

import static dev.convergence.nexustest.KitchenByHand.*;
import static dev.convergence.nexustest.NexusTest.*;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;

/** Every kitchen knife cuts on the chopping board close up. Without the mod kitchenhands World2 tries them with plain clicks. */
final class KitchenKnives {
    static List<String> knives() {
        List<String> ids = new ArrayList<>(List.of("kaleidoscope_cookery:iron_kitchen_knife"));
        for (var id : BuiltInRegistries.ITEM.keySet()) if (List.of("betterend", "betternether", "farmersdelight").contains(id.getNamespace()) && id.getPath().endsWith("_knife")) ids.add(id.toString());
        return ids;
    }
    private static boolean cut() { return be(x -> x instanceof ChoppingBoardBlockEntity c && (c.getCurrentCutCount() > 0 || c.getCurrentCutStack().isEmpty())); }

    static void main() throws Exception {
        Kitchen.start();
        b = server(p -> p.blockPosition().offset(0, 1, 6));
        check("there are knives to try: " + knives(), knives().size() > 6);
        for (String id : knives()) station("cutting with " + id, "chopping_board", false, () -> {
            with("minecraft:chicken", 1);
            if (cut()) return "the chicken is not on the board";
            cursor(id, 1);
            work(() -> cut(), 20);
            String r = cut() ? "" : "does not cut";
            cursor("", 0);
            return r;
        });
    }
}
