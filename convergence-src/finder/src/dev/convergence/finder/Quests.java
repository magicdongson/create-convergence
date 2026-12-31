package dev.convergence.finder;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** The items the quest book asks for. The book may arrive from the server after EMI is ready, so it is read when somebody asks. */
final class Quests {
    private static final boolean HERE = ModList.get().isLoaded("ftbquests");
    private static Object read;
    private static int size;
    private static volatile Set<Item> wanted = Set.of();

    static boolean wants(Item i) { return HERE && Book.items().contains(i); }

    private static final class Book {
        static synchronized Set<Item> items() {
            ClientQuestFile f = ClientQuestFile.INSTANCE;
            if (f == null) return Set.of();
            var tasks = f.getAllTasks();
            if (f != read || tasks.size() != size) {
                Set<Item> out = new HashSet<>();
                for (var t : tasks) if (t instanceof ItemTask i) for (ItemStack s : i.getValidDisplayItems()) out.add(s.getItem());
                wanted = out;
                read = f;
                size = tasks.size();
            }
            return wanted;
        }
    }

    private Quests() {}
}
