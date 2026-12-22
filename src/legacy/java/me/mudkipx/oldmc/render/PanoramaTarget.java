package me.mudkipx.oldmc.render;

import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import me.mudkipx.oldmc.config.OldMCOptions;
import org.joml.Vector4f;
import org.joml.Vector4fc;

final class PanoramaTarget {
    private PanoramaTarget() {}

    static RenderTargetDescriptor create(int size) {
        if (!OldMCOptions.IS_26_2_OR_LATER) return new RenderTargetDescriptor(size, size, true, 0);
        // The 26.1-26.3 jar spans three constructor signatures. Resolve once on first use.
        try {
            Class<?> target = RenderTargetDescriptor.class;
            if (target.getRecordComponents().length == 5) {
                var format = target.getRecordComponents()[4].getType();
                return (RenderTargetDescriptor) target.getConstructor(int.class, int.class, boolean.class,
                        Vector4fc.class, format).newInstance(size, size, true, new Vector4f(),
                        format.getField("RGBA8_UNORM").get(null));
            }
            var properties = target.getRecordComponents()[2].getType();
            var format = properties.getRecordComponents()[1].getType();
            var color = properties.getConstructor(Vector4fc.class, format)
                    .newInstance(new Vector4f(), format.getField("RGBA8_UNORM").get(null));
            return (RenderTargetDescriptor) target.getConstructor(int.class, int.class, properties, properties)
                    .newInstance(size, size, color, properties.getField("DEFAULT_DEPTH").get(null));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to create the classic panorama target", e);
        }
    }
}
