#version 330
#extension GL_ARB_separate_shader_objects : enable

uniform samplerCube Sampler0;

#ifdef GL_ARB_separate_shader_objects
#define SLOT(i) layout(location = i)
#else
#define SLOT(i)
#endif

SLOT(0) in vec3 ray;
SLOT(1) flat in vec3 right;
SLOT(2) flat in vec3 down;
SLOT(0) out vec4 fragColor;

void main() {
    // Intersect the ray with each translated cube. The hit can change faces at a seam.
    vec3 inv = 1.0 / max(abs(ray), vec3(1e-8));
    vec3 side = sign(ray);
    vec3 rgb = vec3(0.0);
    for (int i = 0; i < 64; ++i) {
        vec2 shift = (vec2(i % 8, i / 8) - 4.0) / 512.0;
        vec3 origin = -(right * shift.x + down * shift.y);
        vec3 distanceToSide = (1.0 - side * origin) * inv;
        float distanceAlongRay = min(min(distanceToSide.x, distanceToSide.y), distanceToSide.z);
        vec3 hit = origin + distanceAlongRay * ray;

        // Snap to the old nearest-filtered texel centers even on a linear cube sampler.
        vec3 texel = clamp(floor(hit * 128.0) + 0.5, -127.5, 127.5);
        texel = mix(texel, side * 128.0, equal(distanceToSide, vec3(distanceAlongRay)));
        vec3 sampleRgb = round(textureLod(Sampler0, texel, 0.0).rgb * 255.0);
        float alpha = float(255 / (i + 1)) / 255.0;
        rgb = round(sampleRgb * alpha) + round(rgb * (1.0 - alpha));
    }
    fragColor = vec4(rgb / 255.0, 1.0);
}
