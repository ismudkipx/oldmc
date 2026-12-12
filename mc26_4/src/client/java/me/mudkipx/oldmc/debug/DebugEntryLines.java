package me.mudkipx.oldmc.debug;

import net.minecraft.client.gui.components.debug.DebugCustomRenderer;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public record DebugEntryLines(DebugItem item, List<String> lines, DebugScreenDisplayer vanilla) implements DebugScreenDisplayer {
    @Override
    public void addPriorityLine(String line) {
        lines.add(line);
    }

    @Override
    public void addToGroup(DebugGroup group, String line) {
        lines.add(line);
    }

    @Override
    public void addToGroup(DebugGroup group, Collection<String> groupLines) {
        lines.addAll(groupLines);
    }

    @Override
    public void addFactToGroup(DebugGroup group, String name, Consumer<DebugFact> builder) {
        var fact = new DebugFact();
        builder.accept(fact);
        String value = fact.result().getString();
        // 26.4 emits individual facts where older versions used a single line.
        switch (item) {
            case PLAYER_SECTION_POSITION -> lines.add("Section-relative: " + value);
            case DAY_COUNT -> lines.add("Day #" + value);
            case PLAYER_POSITION -> {
                if (name.equals("Forced Chunks") && !lines.isEmpty() && lines.getLast().startsWith("Dimension: ")) {
                    lines.add(lines.removeLast().substring("Dimension: ".length()) + " FC: " + value);
                } else {
                    lines.add(name + ": " + value);
                }
            }
            case MEMORY -> lines.add(switch (name) {
                case "Used" -> "Mem: " + value;
                case "Alloc rate" -> "Allocation rate: " + value;
                default -> name + ": " + value;
            });
            case LOOKING_AT_BLOCK_STATE, LOOKING_AT_FLUID_STATE, LOOKING_AT_ENTITY -> {
                if (name.equals("Coordinates")) {
                    String target = item == DebugItem.LOOKING_AT_ENTITY ? "Entity"
                            : item == DebugItem.LOOKING_AT_BLOCK_STATE ? "Block" : "Fluid";
                    lines.add("§nTargeted " + target + ": " + value);
                } else {
                    lines.add(name.equals("Type") ? value : name + ": " + value);
                }
            }
            case HEIGHTMAP, CHUNK_RENDER_STATS, CHUNK_SOURCE_STATS, ENTITY_SPAWN_COUNTS,
                    CHUNK_GENERATION_STATS, TPS, SOUND_MOOD -> {
                if (!value.isEmpty()) appendStat(name + ": " + value);
            }
            default -> lines.add(name + ": " + value);
        }
    }

    private void appendStat(String stat) {
        if (!lines.isEmpty() && lines.getLast().length() + stat.length() + 2 <= 56) {
            lines.add(lines.removeLast() + ", " + stat);
        } else {
            lines.add(stat);
        }
    }

    @Override
    public void addToGroup(DebugGroup group, DebugCustomRenderer renderer) {
        vanilla.addToGroup(group, renderer);
    }
}
