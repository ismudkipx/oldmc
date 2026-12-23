package me.mudkipx.oldmc.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.mudkipx.oldmc.render.ClassicPanorama;
import me.mudkipx.oldmc.render.ClassicTitlePack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.PanoramaRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PanoramaRenderer.class)
abstract class ClassicPanoramaMixin {
    @Unique private float oldmc$panoramaTicks;

    // Advance once whenever vanilla spins the panorama, including in submenus.
    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;getDeltaTracker()Lnet/minecraft/client/DeltaTracker;"))
    private DeltaTracker oldmc$classicPanorama(DeltaTracker timer) {
        if (ClassicTitlePack.usePanorama()) {
            oldmc$panoramaTicks += timer instanceof PanoramaTimerAccessor raw
                    ? raw.oldmc$frameTicks() : timer.getRealtimeDeltaTicks();
            ClassicPanorama.setTime(oldmc$panoramaTicks);
        }
        return timer;
    }
}
