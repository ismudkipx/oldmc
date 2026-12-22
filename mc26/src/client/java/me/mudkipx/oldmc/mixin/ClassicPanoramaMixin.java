package me.mudkipx.oldmc.mixin;

import me.mudkipx.oldmc.render.ClassicPanorama;
import me.mudkipx.oldmc.render.ClassicTitlePack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
abstract class ClassicPanoramaMixin {
    @Unique private float oldmc$panoramaTicks;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void oldmc$classicPanorama(CallbackInfo ci) {
        if (!ClassicTitlePack.usePanorama()) return;
        var timer = Minecraft.getInstance().getDeltaTracker();
        oldmc$panoramaTicks += timer instanceof PanoramaTimerAccessor raw
                ? raw.oldmc$frameTicks() : timer.getRealtimeDeltaTicks();
        ClassicPanorama.setTime(oldmc$panoramaTicks);
    }
}
