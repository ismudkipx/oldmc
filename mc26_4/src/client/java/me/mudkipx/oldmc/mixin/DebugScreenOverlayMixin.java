package me.mudkipx.oldmc.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.mudkipx.oldmc.config.DebugLayout;
import me.mudkipx.oldmc.config.OldMCOptions;
import me.mudkipx.oldmc.debug.ClassicDebugLayout;
import me.mudkipx.oldmc.debug.DebugEntryLines;
import me.mudkipx.oldmc.debug.DebugEntryLookup;
import me.mudkipx.oldmc.debug.DebugItem;
import me.mudkipx.oldmc.debug.F3CompatibilityWarning;
import me.mudkipx.oldmc.debug.GroupedDebugLayout;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.util.Map;

@Mixin(DebugScreenOverlay.class)
abstract class DebugScreenOverlayMixin {
    // Keep Sodium's preferred column when vanilla places the group. The first line supplies the title.
    @Unique private static final DebugGroup OLDMC_SODIUM_GROUP = DebugGroup.Builder.titleless()
            .withPreferredColumn(DebugColumn.Side.RIGHT).build();
    @Unique private static final DebugGroup OLDMC_IRIS_GROUP = DebugGroup.Builder.titleless().build();
    @Unique private static final DebugGroup OLDMC_IMMEDIATELY_FAST_GROUP = DebugGroup.Builder.titleless().build();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void oldmc$checkF3Compatibility(CallbackInfo ci) {
        F3CompatibilityWarning.check(getClass(), DebugScreenOverlay.class);
    }

    @WrapOperation(
        method = RenderTargets.DEBUG_RENDER,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntry;display("
            + "Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;Lnet/minecraft/world/level/Level;"
            + "Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/chunk/LevelChunk;)V")
    )
    private void oldmc$collectEntry(DebugScreenEntry entry, DebugScreenDisplayer displayer, Level level,
            LevelChunk clientChunk, LevelChunk serverChunk, Operation<Void> original,
            @Share("layout") LocalRef<ClassicDebugLayout> frame,
            @Share("grouped") LocalRef<GroupedDebugLayout> grouped,
            @Share("sodium") LocalRef<DebugEntryLines> sodium,
            @Local Map<DebugGroup, DebugGroupContents> groups,
            @Local(ordinal = 0) DebugGroupContents left, @Local(ordinal = 1) DebugGroupContents right) {
        var mode = OldMCOptions.debugLayout();
        DebugItem item = mode == DebugLayout.OFF ? null : DebugEntryLookup.get(entry);
        if (item == null || (mode == DebugLayout.MC_26_3 && (item == DebugItem.FPS || item == DebugItem.GAME_VERSION))) {
            original.call(entry, displayer, level, clientChunk, serverChunk);
            return;
        }
        // Sodium uses displayer identity to avoid repeating its full and reduced entries.
        if (item == DebugItem.SODIUM_RENDERER && sodium.get() != null) {
            original.call(entry, sodium.get(), level, clientChunk, serverChunk);
            return;
        }
        List<String> lines;
        if (mode == DebugLayout.MC_26_3) {
            if (grouped.get() == null) grouped.set(new GroupedDebugLayout());
            lines = grouped.get().collect(item);
        } else {
            if (frame.get() == null) frame.set(new ClassicDebugLayout());
            // Restore classic labels even when vanilla chooses the column.
            if (item == DebugItem.SODIUM_RENDERER && !OldMCOptions.SODIUM_F3_RIGHT.enabled()) {
                lines = groups.computeIfAbsent(OLDMC_SODIUM_GROUP, DebugGroupContents::new).lines();
            } else if ((item == DebugItem.IRIS_INFO || item == DebugItem.IRIS_DEBUG) && !OldMCOptions.IRIS_F3_RIGHT.enabled()) {
                lines = groups.computeIfAbsent(OLDMC_IRIS_GROUP, DebugGroupContents::new).lines();
            } else if (item == DebugItem.IMMEDIATELY_FAST && !OldMCOptions.IMMEDIATELY_FAST_F3_RIGHT.enabled()) {
                lines = groups.computeIfAbsent(OLDMC_IMMEDIATELY_FAST_GROUP, DebugGroupContents::new).lines();
            } else {
                lines = frame.get().collect(item);
            }
            if (item == DebugItem.FPS) {
                // Sodium attaches its percentile writer to vanilla's displayer. Collect the output afterwards.
                // Vanilla writes FPS to the shorter column (left on ties).
                boolean leftFirst = left.lines().size() <= right.lines().size();
                var first = leftFirst ? left.lines() : right.lines();
                var second = leftFirst ? right.lines() : left.lines();
                int firstStart = first.size();
                int secondStart = second.size();
                original.call(entry, displayer, level, clientChunk, serverChunk);
                oldmc$takeLines(first, firstStart, lines);
                oldmc$takeLines(second, secondStart, lines);
                return;
            }
        }
        var output = new DebugEntryLines(item, lines, displayer);
        if (item == DebugItem.SODIUM_RENDERER) sodium.set(output);
        original.call(entry, output, level, clientChunk, serverChunk);
    }

    @Unique
    private static void oldmc$takeLines(List<String> source, int start, List<String> target) {
        if (source.size() <= start) return;
        var added = source.subList(start, source.size());
        target.addAll(added);
        added.clear();
    }

    // Vanilla draws the two priority groups before placing the remaining groups and charts.
    @Inject(method = RenderTargets.DEBUG_RENDER, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/components/debug/DebugColumn;newFrame()V"))
    private void oldmc$positionColumns(CallbackInfo ci, @Share("layout") LocalRef<ClassicDebugLayout> frame,
            @Share("grouped") LocalRef<GroupedDebugLayout> grouped,
            @Local(ordinal = 0) DebugGroupContents left, @Local(ordinal = 1) DebugGroupContents right,
            @Local Map<DebugGroup, DebugGroupContents> groups) {
        if (OldMCOptions.debugLayout() == DebugLayout.MC_26_3) {
            var help = groups.get(DebugGroups.HELP);
            var layout = grouped.get() == null ? new GroupedDebugLayout() : grouped.get();
            layout.arrange(left.lines(), right.lines(), help == null ? List.of() : help.lines());
            if (help != null) help.lines().clear();
            return;
        }
        if (frame.get() == null) return;
        var help = groups.get(DebugGroups.HELP);
        if (help != null && !help.lines().isEmpty()) {
            left.lines().addAll(help.lines());
            help.lines().clear();
        }
        oldmc$fillColumn(left.lines(), frame.get().column(true, left.lines()));
        oldmc$fillColumn(right.lines(), frame.get().column(false, right.lines()));
    }

    @Unique
    private static void oldmc$fillColumn(List<String> target, List<String> lines) {
        if (target == lines) return;
        target.clear();
        target.addAll(lines);
    }
}
