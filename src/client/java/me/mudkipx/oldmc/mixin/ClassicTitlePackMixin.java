package me.mudkipx.oldmc.mixin;

import me.mudkipx.oldmc.render.ClassicTitlePack;
import me.mudkipx.oldmc.render.ClassicTitleResources;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(ReloadableResourceManager.class)
abstract class ClassicTitlePackMixin {
    @Shadow @Final private PackType type;

    @ModifyVariable(method = "createReload", at = @At("HEAD"), argsOnly = true)
    private List<PackResources> oldmc$addTitleTextures(List<PackResources> packs) {
        if (type != PackType.CLIENT_RESOURCES) return packs;
        for (int i = packs.size() - 1; i >= 0; i--) {
            if (!packs.get(i).packId().equals("vanilla")) continue;
            if (!ClassicTitlePack.prepare(packs.subList(i + 1, packs.size()))) return packs;
            var info = new PackLocationInfo("oldmc:classic_panorama", Component.literal("OldMC"),
                    PackSource.BUILT_IN, Optional.empty());
            var result = new ArrayList<>(packs);
            result.add(i + 1, new PathPackResources(info, ClassicTitleResources.PANORAMA.orElseThrow()));
            return result;
        }
        return packs;
    }
}
