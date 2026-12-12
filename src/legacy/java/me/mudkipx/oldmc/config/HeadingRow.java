package me.mudkipx.oldmc.config;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.List;

abstract class HeadingRow extends OldMCOptionList.ListEntry {
    final Font font;
    final Component name;
    private final List<NarratableEntry> narration;

    HeadingRow(Font font, Component name) {
        this.font = font;
        this.name = name;
        narration = List.of(new HeadingNarration(name));
    }

    @Override
    public List<AbstractWidget> children() {
        return List.of();
    }

    @Override
    public List<NarratableEntry> narratables() {
        return narration;
    }

    // In 1.21.x the row and the narration interface map updateNarration to different methods.
    private record HeadingNarration(Component name) implements NarratableEntry {
        @Override
        public NarrationPriority narrationPriority() {
            return NarrationPriority.HOVERED;
        }

        @Override
        public void updateNarration(NarrationElementOutput output) {
            output.add(NarratedElementType.TITLE, name);
        }
    }
}
