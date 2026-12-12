package me.mudkipx.oldmc.debug;

import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;

public final class DebugEntryLookup {
    private static final Map<DebugScreenEntry, DebugItem> ITEMS = new IdentityHashMap<>();

    static {
        DebugScreenEntries.allEntries().forEach((id, entry) -> {
            DebugItem item = DebugItem.find(id.getNamespace(), id.getPath());
            if (item != null) {
                ITEMS.put(entry, item);
            }
        });
    }

    public static DebugItem get(DebugScreenEntry entry) {
        return ITEMS.get(entry);
    }

    public static void forEach(BiConsumer<Object, DebugItem> consumer) {
        for (var id : DebugScreenEntries.allEntries().keySet()) {
            var item = DebugItem.find(id.getNamespace(), id.getPath());
            if (item != null) consumer.accept(id, item);
        }
    }

    public static boolean matches(DebugScreenEntryList entries, DebugScreenEntryList defaults) {
        for (var id : DebugScreenEntries.allEntries().keySet()) {
            if (entries.getStatus(id) != defaults.getStatus(id)) return false;
        }
        return true;
    }

    private DebugEntryLookup() {}
}
