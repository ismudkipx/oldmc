package me.mudkipx.oldmc.render;

import me.mudkipx.oldmc.config.OldMCOptions;

public final class ClassicMojangScreen {
    private ClassicMojangScreen() {}

    public static boolean enabled() {
        return ClassicTitleResources.HAS_MOJANG && OldMCOptions.CLASSIC_MOJANG_SCREEN.enabled();
    }

    @FunctionalInterface
    public interface Fill {
        void draw(int left, int top, int right, int bottom, int color);
    }

    public static void drawBar(Fill fill, int width, int height, float progress, float fade) {
        if (OldMCOptions.HIDE_MOJANG_PROGRESS_BAR.enabled()) return;
        int x = width / 2 - 150;
        int y = height / 4 * 3;
        // 1.15.2 fades the black border and red fill to white before fading out the logo.
        float t = 1.0f - fade;
        int border = Math.round(t * 255.0f);
        int red = (int) (226 + 29 * t);
        int green = (int) (40 + 215 * t);
        int blue = (int) (55 + 200 * t);
        fill.draw(x - 1, y - 1, x + 301, y + 11, 0xFF000000 | border * 0x010101);
        fill.draw(x, y, x + 300, y + 10, 0xFFFFFFFF);
        int end = (int) Math.ceil(299 * progress);
        if (end > 1) {
            fill.draw(x + 1, y + 1, x + end, y + 9, 0xFF000000 | red << 16 | green << 8 | blue);
        }
    }
}
