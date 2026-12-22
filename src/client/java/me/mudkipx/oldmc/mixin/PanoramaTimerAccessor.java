package me.mudkipx.oldmc.mixin;

import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DeltaTracker.Timer.class)
public interface PanoramaTimerAccessor {
    // 1.12.2 uses the full frame duration, even after a frame longer than seven ticks.
    @Accessor("realtimeDeltaTicks")
    float oldmc$frameTicks();
}
