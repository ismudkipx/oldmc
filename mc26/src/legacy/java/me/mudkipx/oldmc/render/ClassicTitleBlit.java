package me.mudkipx.oldmc.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** The 26.1–26.3 jar spans the RenderPipeline package change in 26.3. */
public final class ClassicTitleBlit {
    public static final Object TEXTURED;
    private static final MethodHandle BLIT;

    static {
        try {
            var field = RenderPipelines.class.getField("GUI_TEXTURED");
            TEXTURED = field.get(null);
            var signature = MethodType.methodType(void.class, field.getType(), Identifier.class,
                    int.class, int.class, float.class, float.class, int.class, int.class, int.class, int.class, int.class);
            var blit = MethodHandles.publicLookup().findVirtual(GuiGraphicsExtractor.class, "blit", signature);
            BLIT = MethodHandles.insertArguments(blit, 1, TEXTURED);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ClassicTitleBlit() {}

    public static void draw(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v,
                            int width, int height, int textureWidth, int textureHeight, int color) {
        try {
            BLIT.invokeExact(graphics, texture, x, y, u, v, width, height, textureWidth, textureHeight, color);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }
}
