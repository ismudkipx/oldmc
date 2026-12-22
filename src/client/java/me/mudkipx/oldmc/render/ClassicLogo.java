package me.mudkipx.oldmc.render;

public final class ClassicLogo {
    @FunctionalInterface
    public interface Blit {
        void draw(int x, int y, int u, int v, int width, int color);
    }

    private ClassicLogo() {}

    public static void draw(Blit blit, int x, int y, boolean easterEgg, int color) {
        // The pre-1.20 renderer drew a one-pixel black outline on all four sides.
        int outline = color & 0xFF000000;
        drawParts(blit, x - 1, y, easterEgg, outline);
        drawParts(blit, x + 1, y, easterEgg, outline);
        drawParts(blit, x, y - 1, easterEgg, outline);
        drawParts(blit, x, y + 1, easterEgg, outline);
        drawParts(blit, x, y, easterEgg, color);
    }

    private static void drawParts(Blit blit, int x, int y, boolean easterEgg, int color) {
        if (easterEgg) {
            blit.draw(x, y, 0, 0, 99, color);
            blit.draw(x + 99, y, 129, 0, 27, color);
            blit.draw(x + 125, y, 126, 0, 3, color);
            blit.draw(x + 128, y, 99, 0, 26, color);
        } else {
            blit.draw(x, y, 0, 0, 155, color);
        }
        blit.draw(x + 155, y, 0, 45, 155, color);
    }
}
