package me.mudkipx.oldmc.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.mudkipx.oldmc.render.ClassicMojangScreen;
import me.mudkipx.oldmc.render.ClassicTitlePack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
abstract class ClassicMojangMixin {
    @Shadow private float currentProgress;

    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Ljava/util/function/IntSupplier;getAsInt()I"))
    private int oldmc$background(int color) {
        return ClassicMojangScreen.enabled() ? 0xFFFFFFFF : color;
    }

    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V"))
    private void oldmc$mojangLogo(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier texture,
                                  int x, int y, float u, float v, int width, int height, int srcWidth, int srcHeight,
                                  int textureWidth, int textureHeight, int color, Operation<Void> original) {
        if (!ClassicMojangScreen.enabled() || !LoadingOverlay.MOJANG_STUDIOS_LOGO_LOCATION.equals(texture)) {
            original.call(graphics, pipeline, texture, x, y, u, v, width, height, srcWidth, srcHeight, textureWidth, textureHeight, color);
        } else if (v == 0.0f) {
            // Replace the two halves of the modern logo with one centered image.
            original.call(graphics, GuiPipeline.TEXTURED, ClassicTitlePack.MOJANG,
                    (graphics.guiWidth() - 256) / 2, (graphics.guiHeight() - 256) / 2,
                    0.0f, 0.0f, 256, 256, 256, 256, 256, 256, color);
        }
    }

    @Inject(method = "extractProgressBar", at = @At("HEAD"), cancellable = true)
    private void oldmc$progress(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, float fade, CallbackInfo ci) {
        if (!ClassicMojangScreen.enabled()) return;
        ClassicMojangScreen.drawBar(graphics::fill, graphics.guiWidth(), graphics.guiHeight(), currentProgress, fade);
        ci.cancel();
    }
}
