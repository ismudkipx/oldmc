package me.mudkipx.oldmc.mixin;

import me.mudkipx.oldmc.render.ClassicDirt;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.mudkipx.oldmc.config.OldMCOptions;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSelectionList.class)
abstract class ListBackgroundMixin {
    @ModifyExpressionValue(method = "extractListBackground",
            at = @At(value = "FIELD", target = RenderTargets.LIST_BACKGROUND))
    private Identifier oldmc$dirtTexture(Identifier vanilla) {
        return OldMCOptions.DIRT_BACKGROUND.enabled() ? ClassicDirt.LIST : vanilla;
    }
}
