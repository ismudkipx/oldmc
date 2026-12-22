package me.mudkipx.oldmc.mixin;

import me.mudkipx.oldmc.config.DebugLayout;
import me.mudkipx.oldmc.config.OldMCOptions;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugGroupContents.class)
abstract class DebugGroupContentsMixin {
    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void oldmc$drawLines(GuiGraphicsExtractor graphics, int top, Font font, DebugColumn.Side side,
                                 int screenWidth, CallbackInfoReturnable<Rect2i> cir) {
        var group = (DebugGroupContents) (Object) this;
        if (group.group() != DebugGroups.PRIORITY || OldMCOptions.debugLayout() == DebugLayout.OFF
                || !group.facts().isEmpty() || !group.customRenderers().isEmpty()) return;
        boolean left = side == DebugColumn.Side.LEFT;
        int y = top;
        int width = 0;
        for (String line : group.lines()) {
            if (!line.isEmpty()) {
                int length = font.width(line);
                int x = left ? 2 : screenWidth - 2 - length;
                graphics.fill(x - 1, y - 1, x + length + 1, y + font.lineHeight - 1, 0x90505050);
                graphics.text(font, line, x, y, 0xFFE0E0E0, false);
                width = Math.max(width, length);
            }
            y += font.lineHeight;
        }
        cir.setReturnValue(new Rect2i(left ? 2 : screenWidth - 2 - width, top, width, y - top));
    }
}
