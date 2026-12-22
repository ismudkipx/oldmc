package me.mudkipx.oldmc.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import me.mudkipx.oldmc.render.ClassicPanorama;
import me.mudkipx.oldmc.render.ClassicTitlePack;
import net.minecraft.client.renderer.CubeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CubeMap.class)
abstract class ClassicCubeMapMixin {
    @Unique private ClassicPanorama oldmc$skybox;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void oldmc$identifyPanorama(@Coerce Object texture, CallbackInfo ci) {
        if ("minecraft:textures/gui/title/background/panorama".equals(texture.toString())) {
            oldmc$skybox = new ClassicPanorama();
        }
    }

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float oldmc$pitch(float pitch) {
        return oldmc$skybox != null && ClassicTitlePack.usePanorama() ? ClassicPanorama.pitch() : pitch;
    }

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float oldmc$yaw(float yaw) {
        return oldmc$skybox != null && ClassicTitlePack.usePanorama() ? ClassicPanorama.yaw() : yaw;
    }

    @ModifyVariable(method = "render", at = @At("STORE"), ordinal = 0)
    private RenderTarget oldmc$renderOffscreen(RenderTarget main) {
        return oldmc$skybox == null ? main : oldmc$skybox.begin(main);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void oldmc$blurAndDisplay(CallbackInfo ci) {
        if (oldmc$skybox != null) oldmc$skybox.finish();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void oldmc$releasePanorama(CallbackInfo ci) {
        if (oldmc$skybox != null) oldmc$skybox.close();
    }
}
