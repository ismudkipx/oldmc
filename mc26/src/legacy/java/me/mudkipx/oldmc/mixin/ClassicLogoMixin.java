package me.mudkipx.oldmc.mixin;

import me.mudkipx.oldmc.render.ClassicLogo;
import me.mudkipx.oldmc.render.ClassicTitlePack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LogoRenderer.class)
abstract class ClassicLogoMixin {
    @Shadow @Final private boolean showEasterEgg;
    @Shadow @Final private boolean keepLogoThroughFade;

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V", at = @At("HEAD"), cancellable = true)
    private void oldmc$classicLogo(GuiGraphicsExtractor graphics, int width, float alpha, int y, CallbackInfo ci) {
        if (!ClassicTitlePack.useLogo()) return;
        int x = width / 2 - 137;
        int color = ARGB.white(keepLogoThroughFade ? 1.0f : alpha);
        ClassicLogo.draw((left, top, u, v, w, tint) -> graphics.blit(RenderPipelines.GUI_TEXTURED,
                ClassicTitlePack.LOGO, left, top, u, v, w, 44, 256, 256, tint), x, y, showEasterEgg, color);
        graphics.blit(RenderPipelines.GUI_TEXTURED, ClassicTitlePack.EDITION, x + 88, y + 37, 0, 0, 98, 14, 128, 16, color);
        ci.cancel();
    }
}
