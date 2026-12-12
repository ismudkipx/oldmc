package me.mudkipx.oldmc.mixin;

import me.mudkipx.oldmc.render.ClassicBabyRenderers;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(EntityRenderers.class)
abstract class BabyRendererRegistryMixin {
    @Inject(method = "createEntityRenderers", at = @At("RETURN"))
    private static void oldmc$refreshBabyModels(EntityRendererProvider.Context context,
            CallbackInfoReturnable<Map<EntityType<?>, EntityRenderer<?, ?>>> cir) {
        ClassicBabyRenderers.reload(context,
                type -> BuiltInClientRegistries.ENTITY_RENDERER.getValue(BuiltInRegistries.ENTITY_TYPE.getKey(type)),
                cir.getReturnValue());
    }
}
