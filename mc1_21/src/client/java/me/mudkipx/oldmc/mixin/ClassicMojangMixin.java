package me.mudkipx.oldmc.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import me.mudkipx.oldmc.render.ClassicMojangScreen;
import me.mudkipx.oldmc.render.ClassicTitlePack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
abstract class ClassicMojangMixin {
    @Shadow private float currentProgress;

    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE",
            target = "Ljava/util/function/IntSupplier;getAsInt()I"))
    private int oldmc$background(int color) {
        return ClassicMojangScreen.enabled() ? 0xFFFFFFFF : color;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIFFIIIIIII)V"))
    private void oldmc$mojangLogo(GuiGraphics graphics, RenderPipeline pipeline, ResourceLocation texture,
                                  int x, int y, float u, float v, int width, int height, int srcWidth, int srcHeight,
                                  int textureWidth, int textureHeight, int color, Operation<Void> original) {
        if (!ClassicMojangScreen.enabled() || !LoadingOverlay.MOJANG_STUDIOS_LOGO_LOCATION.equals(texture)) {
            original.call(graphics, pipeline, texture, x, y, u, v, width, height, srcWidth, srcHeight, textureWidth, textureHeight, color);
        } else if (v == 0.0f) {
            // Replace the two halves of the modern logo with one centered image.
            original.call(graphics, RenderPipelines.GUI_TEXTURED, ClassicTitlePack.MOJANG,
                    (graphics.guiWidth() - 256) / 2, (graphics.guiHeight() - 256) / 2,
                    0.0f, 0.0f, 256, 256, 256, 256, 256, 256, color);
        }
    }

    @Inject(method = "drawProgressBar", at = @At("HEAD"), cancellable = true)
    private void oldmc$progress(GuiGraphics graphics, int x0, int y0, int x1, int y1, float fade, CallbackInfo ci) {
        if (!ClassicMojangScreen.enabled()) return;
        ClassicMojangScreen.drawBar(graphics::fill, graphics.guiWidth(), graphics.guiHeight(), currentProgress, fade);
        ci.cancel();
    }
}
