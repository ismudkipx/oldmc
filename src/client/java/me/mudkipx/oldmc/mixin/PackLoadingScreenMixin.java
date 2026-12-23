package me.mudkipx.oldmc.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.mudkipx.oldmc.config.ClientCompat;
import me.mudkipx.oldmc.config.OldMCOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
abstract class PackLoadingScreenMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private boolean fadeIn;
    @Shadow private long fadeInStart;
    @Shadow private long fadeOutStart;

    @Unique
    private boolean oldmc$skipPackScreen() {
        // Vanilla enables fade-in only for normal reloads, not startup or recovery.
        return fadeIn && OldMCOptions.REMOVE_PACK_LOADING_SCREEN.enabled();
    }

    @Inject(method = RenderTargets.SCREEN_RENDER, at = @At("HEAD"))
    private void oldmc$keepCurrentScreen(CallbackInfo ci) {
        // Vanilla draws the underlying screen only while the fade-in is starting.
        if (oldmc$skipPackScreen()) fadeInStart = -1L;
    }

    @Inject(method = RenderTargets.SCREEN_RENDER, at = @At(value = "INVOKE",
            target = RenderTargets.NEXT_STRATUM), cancellable = true)
    private void oldmc$skipMojangLayer(CallbackInfo ci) {
        if (oldmc$skipPackScreen()) ci.cancel();
    }

    @ModifyReturnValue(method = "isReadyToFadeOut", at = @At("RETURN"))
    private boolean oldmc$skipFadeDelay(boolean ready) {
        return ready || oldmc$skipPackScreen();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void oldmc$finishPackReload(CallbackInfo ci) {
        // Wait for vanilla's completion callback and screen reinitialization.
        if (fadeOutStart != -1L && oldmc$skipPackScreen()) {
            ClientCompat.dismissReload(minecraft, (LoadingOverlay) (Object) this);
        }
    }
}
