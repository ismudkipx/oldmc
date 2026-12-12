package me.mudkipx.oldmc.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.mudkipx.oldmc.version.VersionLabels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.gui.SodiumDebugEntry", remap = false)
abstract class SodiumDebugVersionMixin {
    // Sodium 0.9.4 on 26.4 builds the version fact inside a lambda in display.
    @ModifyExpressionValue(method = {"display", "lambda$display$0"}, at = @At(value = "INVOKE",
            target = "Lnet/caffeinemc/mods/sodium/client/SodiumClientMod;getVersion()Ljava/lang/String;"), require = 0)
    private static String oldmc$displayGameVersion(String sodiumVersion) {
        return VersionLabels.sodiumDebugVersion(sodiumVersion);
    }
}
