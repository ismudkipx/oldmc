package me.mudkipx.oldmc.render;

import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.RenderTargetDescriptor.TextureProperties;
import com.mojang.renderpearl.api.GpuFormat;
import org.joml.Vector4f;

final class PanoramaTarget {
    private PanoramaTarget() {}

    static RenderTargetDescriptor create(int size) {
        return new RenderTargetDescriptor(size, size,
                new TextureProperties(new Vector4f(), GpuFormat.RGBA8_UNORM), null);
    }
}
