package me.mudkipx.oldmc.render;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;

public final class ClassicPanorama implements AutoCloseable {
    private static float ticks;
    private RenderTargetDescriptor descriptor;
    private RenderTarget skybox;
    private RenderTarget screen;
    private PostChain blur;

    public static void setTime(float elapsedTicks) {
        ticks = elapsedTicks;
    }

    public static float pitch() {
        // Match the float index of the 1.12.2 sine table, including its truncation.
        int index = (int) (ticks / 400.0f * 10430.378f) & 65535;
        return (float) Math.sin(index * Math.PI * 2.0 / 65536.0) * 25.0f + 20.0f;
    }

    public static float yaw() {
        return -ticks * 0.1f;
    }

    public RenderTarget begin(RenderTarget main) {
        if (!ClassicTitlePack.usePanorama()) {
            close();
            return main;
        }
        blur = Minecraft.getInstance().getShaderManager().getPostChain(
                ClassicTitlePack.PANORAMA_EFFECT, LevelTargetBundle.OUTLINE_TARGETS);
        if (blur == null) return main;
        if (skybox == null) {
            descriptor = PanoramaTarget.create(256);
            skybox = descriptor.allocate();
        }
        descriptor.prepare(skybox);
        screen = main;
        return skybox;
    }

    public void finish() {
        if (blur == null) return;
        var frame = new FrameGraphBuilder();
        // A private two-target bundle. The second slot holds the skybox, never the world's outline buffer.
        var targets = new LevelTargetBundle();
        targets.main = frame.importExternal("screen", screen);
        targets.entityOutline = frame.importExternal("panorama", skybox);
        blur.addToFrame(frame, screen.width, screen.height, targets);
        frame.execute(GraphicsResourceAllocator.UNPOOLED);
        blur = null;
        screen = null;
    }

    @Override
    public void close() {
        if (skybox != null) skybox.destroyBuffers();
        skybox = null;
        screen = null;
        blur = null;
    }
}
