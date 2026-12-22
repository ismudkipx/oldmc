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
    // The seventh copy is displayed before the seventh blur draw, with linear filtering.
    vec2 p = (uv - 0.5) * OutSize * (240.0 / max(OutSize.x, OutSize.y));
    vec3 rgb = texture(InSampler, 0.5 + vec2(p.y, -p.x) / InSize).rgb;
    // The old GUI blended white, then black, into an 8-bit framebuffer.
    float white = round(uv.y * 128.0);
    float black = round((1.0 - uv.y) * 128.0);
    rgb = round(round(rgb * 255.0) * ((255.0 - white) / 255.0)) + white;
    fragColor = vec4(round(rgb * ((255.0 - black) / 255.0)) / 255.0, 1.0);
}
