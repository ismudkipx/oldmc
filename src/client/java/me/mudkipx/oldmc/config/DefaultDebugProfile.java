package me.mudkipx.oldmc.config;

import me.mudkipx.oldmc.debug.DebugEntryLookup;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;

import java.util.HashMap;
import java.util.Map;

public final class DefaultDebugProfile {
    private static Map<?, DebugScreenEntryStatus> selected(Map<?, DebugScreenEntryStatus> vanilla) {
        if (OldMCOptions.debugLayout() != DebugLayout.MC_1_21_8) return vanilla;

        var defaults = new HashMap<Object, DebugScreenEntryStatus>(vanilla);
        var overlayOnly = vanilla.get(DebugScreenEntries.GAME_VERSION);
        DebugEntryLookup.forEach((id, item) -> {
            if (item.classicDefault) defaults.putIfAbsent(id, overlayOnly);
        });
        return defaults;
    }

    public static Map<DebugScreenProfile, Map<?, DebugScreenEntryStatus>> resolve(
            Map<DebugScreenProfile, Map<?, DebugScreenEntryStatus>> profiles) {
        var vanilla = profiles.get(DebugScreenProfile.DEFAULT);
        var target = selected(vanilla);
        if (target == vanilla) return profiles;
        var result = new HashMap<>(profiles);
        result.put(DebugScreenProfile.DEFAULT, target);
        return result;
    }

    public static boolean matches(DebugScreenEntryList entries) {
        // Compare what pressing Default actually loads, including entries added during a mod's rebuild hook.
        var defaults = new DefaultProfileEntries();
        return DebugEntryLookup.matches(entries, defaults);
    }

    private DefaultDebugProfile() {}
}
