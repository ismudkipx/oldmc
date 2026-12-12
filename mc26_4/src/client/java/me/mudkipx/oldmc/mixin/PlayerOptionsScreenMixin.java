package me.mudkipx.oldmc.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.mudkipx.oldmc.config.OldMCOptions;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.PlayerOptionsScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerOptionsScreen.class)
abstract class PlayerOptionsScreenMixin {
    @Shadow @Final private Screen lastScreen;
    @Shadow @Final private SpriteIconButton reportButton;

    @WrapOperation(method = "init", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"))
    private LayoutElement oldmc$filterReportButton(LinearLayout layout, LayoutElement item, Operation<LayoutElement> original) {
        // Friends also uses this screen. Only change the Other Players path.
        if (item == reportButton && lastScreen instanceof SocialInteractionsScreen && OldMCOptions.REMOVE_PLAYER_REPORTING.enabled()) {
            return item;
        }
        return original.call(layout, item);
    }
}
