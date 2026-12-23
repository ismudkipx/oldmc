package me.mudkipx.oldmc.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.mudkipx.oldmc.config.ClientCompat;
import me.mudkipx.oldmc.config.OldMCOptions;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TitleScreen.class)
abstract class TitleAccessibilityMixin {
    @ModifyExpressionValue(method = "init()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/CommonButtons;accessibility(ILnet/minecraft/client/gui/components/Button$OnPress;Z)Lnet/minecraft/client/gui/components/SpriteIconButton;"))
    private SpriteIconButton oldmc$titleAccessibility(SpriteIconButton button) {
        // Keep the widget in the layout so the other title buttons retain their positions.
        if (OldMCOptions.HIDE_TITLE_ACCESSIBILITY.enabled()) ClientCompat.setVisible(button, false);
        return button;
    }
}
