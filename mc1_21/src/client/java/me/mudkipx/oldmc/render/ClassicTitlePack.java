package me.mudkipx.oldmc.render;

import me.mudkipx.oldmc.config.OldMCOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;

import java.util.List;

public final class ClassicTitlePack {
    public static final ResourceLocation MOJANG = ResourceLocation.fromNamespaceAndPath("oldmc", ClassicTitleResources.MOJANG);
    public static final ResourceLocation LOGO = ResourceLocation.fromNamespaceAndPath("oldmc", ClassicTitleResources.TITLE + "minecraft.png");
    public static final ResourceLocation EDITION = ResourceLocation.fromNamespaceAndPath("oldmc", ClassicTitleResources.TITLE + "edition.png");
    public static final ResourceLocation PANORAMA_EFFECT = ResourceLocation.fromNamespaceAndPath("oldmc", "classic_panorama");
    private static volatile boolean logoOverridden;
    private static volatile boolean classicPanorama;

    private ClassicTitlePack() {}

    public static boolean useLogo() {
        return ClassicTitleResources.HAS_LOGO && !logoOverridden && OldMCOptions.CLASSIC_LOGO.enabled();
    }

    public static boolean usePanorama() {
        return classicPanorama;
    }

    public static boolean prepare(List<PackResources> higherPriority) {
        logoOverridden = overrides(higherPriority, ClassicTitleResources.LOGOS);
        // Keep the six faces and both shader stages together when another pack overrides one.
        classicPanorama = OldMCOptions.CLASSIC_PANORAMA.enabled() && ClassicTitleResources.PANORAMA.isPresent()
                && !overrides(higherPriority, ClassicTitleResources.PANORAMA_FILES);
        return classicPanorama;
    }

    private static boolean overrides(List<PackResources> packs, List<String> paths) {
        for (String path : paths) {
            var id = ResourceLocation.withDefaultNamespace(path);
            for (var pack : packs) {
                if (pack.getResource(PackType.CLIENT_RESOURCES, id) != null) return true;
            }
        }
        return false;
    }
}
