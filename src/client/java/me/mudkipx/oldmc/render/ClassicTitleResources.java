package me.mudkipx.oldmc.render;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ClassicTitleResources {
    private static final ModContainer MOD = FabricLoader.getInstance().getModContainer("oldmc").orElseThrow();
    static final String TITLE = "textures/gui/title/";
    static final String MOJANG = TITLE + "mojang.png";
    public static final boolean HAS_MOJANG = MOD.findPath("assets/oldmc/" + MOJANG).filter(Files::isRegularFile).isPresent();
    static final List<String> LOGOS = List.of(TITLE + "minecraft.png", TITLE + "edition.png");
    private static final List<String> FACES = IntStream.range(0, 6)
            .mapToObj(i -> TITLE + "background/panorama_" + i + ".png").toList();

    static final List<String> PANORAMA_FILES = Stream.concat(FACES.stream(),
            Stream.of("shaders/core/panorama.vsh", "shaders/core/panorama.fsh")).toList();

    public static final boolean HAS_LOGO = LOGOS.stream()
            .allMatch(path -> MOD.findPath("assets/oldmc/" + path).filter(Files::isRegularFile).isPresent());
    private static final List<String> EFFECT_FILES = List.of("post_effect/classic_panorama.json",
            "shaders/post/panorama.vsh", "shaders/post/panorama_blur.fsh", "shaders/post/panorama_display.fsh");
    public static final Optional<Path> PANORAMA = MOD.findPath("oldmc_classic_panorama")
            .filter(root -> EFFECT_FILES.stream()
                    .allMatch(path -> Files.isRegularFile(root.resolve("assets/oldmc/" + path))))
            .filter(root -> PANORAMA_FILES.stream()
                    .allMatch(path -> Files.isRegularFile(root.resolve("assets/minecraft/" + path))));

    private ClassicTitleResources() {}
}
