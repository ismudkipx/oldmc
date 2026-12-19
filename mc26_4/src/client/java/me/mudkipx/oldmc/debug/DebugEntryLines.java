package me.mudkipx.oldmc.debug;

import me.mudkipx.oldmc.version.VersionLabels;
import net.minecraft.ChatFormatting;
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
        if ((item == DebugItem.IRIS_INFO || item == DebugItem.IRIS_DEBUG) && !line.startsWith("[Iris] ")) {
            line = "[Iris] " + line;
        }
        lines.add(line);
    }

    @Override
    public void addToGroup(DebugGroup group, Collection<String> groupLines) {
        // ImmediatelyFast moved its version from the first line to the group title in 26.4.
        if (item == DebugItem.IMMEDIATELY_FAST && lines.isEmpty()) {
            String title = group.title().getString();
            if (title.startsWith("ImmediatelyFast ")) lines.add(VersionLabels.immediatelyFastDebugVersion(title));
        }
        lines.addAll(groupLines);
    }

    @Override
    public void addFactToGroup(DebugGroup group, String name, Consumer<DebugFact> builder) {
        var fact = new DebugFact();
        builder.accept(fact);
        String value = fact.result().getString();
        // 26.4 emits individual facts where older versions used a single line.
        switch (item) {
            case SODIUM_RENDERER -> lines.add(name.equals("Version") ? sodiumTitle(value) : name + ": " + value);
            case IRIS_INFO, IRIS_DEBUG -> addIrisFact(name, value);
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

    private void addIrisFact(String name, String value) {
        // Sodium supplies Iris's shadow statistics separately, with the cull type last.
        if (!lines.isEmpty() && lines.getLast().startsWith("[Iris] Shadows: C: ")) {
            String shadows = lines.getLast();
            String updated = switch (name) {
                case "Culling" -> shadows + " Culling: " + value;
                case "View Distance" -> shadows + " D: " + value;
                case "Cull Type" -> {
                    int distance = shadows.indexOf(" D: ");
                    int end = distance < 0 ? shadows.length() : distance;
                    yield shadows.substring(0, end) + " (" + value + ")" + shadows.substring(end);
                }
                default -> null;
            };
            if (updated != null) {
                lines.set(lines.size() - 1, updated);
                return;
            }
        }
        lines.add("[Iris] " + switch (name) {
            case "Version" -> "Version: " + VersionLabels.irisDebugVersion(value);
            case "Shader Pack" -> "Shaderpack: " + value;
            case "Color Space" -> "Color space: " + value;
            case "Chunk Sections" -> "Shadows: C: " + value.replace(" / ", "/");
            case "Rendered Entities" -> "E: " + value;
            case "Rendered Block Entities" -> "BE: " + value;
            default -> name + ": " + value;
        });
    }

    private static String sodiumTitle(String value) {
        // Keep Sodium's version color in front of the entire title.
        int start = value.length() >= 2 && value.charAt(0) == ChatFormatting.PREFIX_CODE ? 2 : 0;
        return value.substring(0, start) + "Sodium Renderer (" + value.substring(start) + ")";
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
