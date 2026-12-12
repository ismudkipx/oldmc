package me.mudkipx.oldmc.debug;

import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.resources.Identifier;

import java.util.function.BiConsumer;

import static net.minecraft.client.core.registries.BuiltInClientRegistries.DEBUG_SCREEN_ENTRY;

public final class DebugEntryLookup {
    private DebugEntryLookup() {}

    public static DebugItem get(DebugScreenEntry entry) {
        Identifier id = DEBUG_SCREEN_ENTRY.getKey(entry);
        return id == null ? null : DebugItem.find(id.getNamespace(), id.getPath());
    }

    public static void forEach(BiConsumer<Object, DebugItem> consumer) {
        for (var key : DEBUG_SCREEN_ENTRY.registryKeySet()) {
            var id = key.identifier();
            var item = DebugItem.find(id.getNamespace(), id.getPath());
            if (item != null) consumer.accept(key, item);
        }
    }

    public static boolean matches(DebugScreenEntryList entries, DebugScreenEntryList defaults) {
        for (var key : DEBUG_SCREEN_ENTRY.registryKeySet()) {
            if (entries.getStatus(key) != defaults.getStatus(key)) return false;
        }
        return true;
    }
}
