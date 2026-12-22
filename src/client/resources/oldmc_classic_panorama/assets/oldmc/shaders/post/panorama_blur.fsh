#version 330
#extension GL_ARB_separate_shader_objects : enable

uniform sampler2D InSampler;
layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

#ifdef GL_ARB_separate_shader_objects
layout(location = 0)
#endif
in vec2 uv;
#ifdef GL_ARB_separate_shader_objects
layout(location = 0)
#endif
out vec4 fragColor;

void main() {
    // Each old framebuffer copy swaps the axes and blends three adjacent texels.
    vec2 stepU = vec2(1.0 / InSize.x, 0.0);
    vec3 a = texture(InSampler, fract(uv.yx - stepU)).rgb;
    vec3 b = texture(InSampler, uv.yx).rgb;
    vec3 c = texture(InSampler, fract(uv.yx + stepU)).rgb;
    vec3 ab = round(a * 128.0) + round(b * 127.0);
    fragColor = vec4((round(ab * (170.0 / 255.0)) + round(c * 85.0)) / 255.0, 1.0);
}
