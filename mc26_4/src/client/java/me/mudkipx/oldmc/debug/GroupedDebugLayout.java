package me.mudkipx.oldmc.debug;

import me.mudkipx.oldmc.config.OldMCOptions;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static me.mudkipx.oldmc.debug.DebugItem.*;

/** 26.3 splits regular lines and whole groups independently, in entry display order. */
public final class GroupedDebugLayout {
    private static final List<DebugItem> MOD_ORDER = List.of(SODIUM_RENDERER, IRIS_INFO, IRIS_DEBUG, IMMEDIATELY_FAST);
    private final Map<DebugItem, List<String>> entries = new LinkedHashMap<>();

    public List<String> collect(DebugItem item) {
        var group = switch (item) {
            case PLAYER_SECTION_POSITION, PLAYER_SPEED -> PLAYER_POSITION;
            case DETAILED_MEMORY -> MEMORY;
            case LOOKING_AT_BLOCK_STATE, LOOKING_AT_BLOCK_TAGS -> LOOKING_AT_BLOCK;
            case LOOKING_AT_FLUID_STATE, LOOKING_AT_FLUID_TAGS -> LOOKING_AT_FLUID;
            case LOOKING_AT_ENTITY_TAGS -> LOOKING_AT_ENTITY;
            default -> item;
        };
        return entries.computeIfAbsent(group, ignored -> new ArrayList<>());
    }

    public void arrange(List<String> left, List<String> right, List<String> help) {
        // Vanilla has already balanced priority lines (FPS and game version).
        if (!left.isEmpty()) left.add("");
        if (!right.isEmpty()) right.add("");

        var regular = new ArrayList<String>();
        var groups = new ArrayList<List<String>>();
        entries.forEach((item, lines) -> {
            if (lines.isEmpty() || onRight(item)) return;
            boolean grouped = switch (item) {
                case PLAYER_POSITION, MEMORY, LOOKING_AT_BLOCK, LOOKING_AT_FLUID, LOOKING_AT_ENTITY,
                        HEIGHTMAP, LIGHT_LEVELS, SYSTEM_SPECS, CHUNK_GENERATION_STATS,
                        SODIUM_RENDERER, IRIS_INFO, IRIS_DEBUG, IMMEDIATELY_FAST -> true;
                case BIOME -> lines.size() > 1;
                default -> false;
            };
            if (grouped) groups.add(lines);
            else regular.addAll(lines);
        });

        int mid = (regular.size() + 1) / 2;
        append(left, regular.subList(0, mid));
        append(right, regular.subList(mid, regular.size()));
        int leftGroups = (groups.size() + 1) / 2;
        for (int i = 0; i < groups.size(); i++) append(i < leftGroups ? left : right, groups.get(i));
        for (var item : MOD_ORDER) {
            if (entries.containsKey(item) && onRight(item)) append(right, entries.get(item));
        }
        if (!help.isEmpty()) {
            left.add("");
            left.addAll(help);
        }
    }

    private static boolean onRight(DebugItem group) {
        return switch (group) {
            case SODIUM_RENDERER -> OldMCOptions.SODIUM_F3_RIGHT.enabled();
            case IRIS_INFO, IRIS_DEBUG -> OldMCOptions.IRIS_F3_RIGHT.enabled();
            case IMMEDIATELY_FAST -> OldMCOptions.IMMEDIATELY_FAST_F3_RIGHT.enabled();
            default -> false;
        };
    }

    private static void append(List<String> column, List<String> lines) {
        if (lines.isEmpty()) return;
        column.addAll(lines);
        column.add("");
    }
}
