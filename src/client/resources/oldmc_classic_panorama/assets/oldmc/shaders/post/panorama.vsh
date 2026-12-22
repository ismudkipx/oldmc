#version 330
#extension GL_ARB_separate_shader_objects : enable

#ifdef GL_ARB_separate_shader_objects
layout(location = 0)
#endif
out vec2 uv;

void main() {
#ifdef VULKAN
    int vertex = gl_VertexIndex;
#else
    int vertex = gl_VertexID;
#endif
    uv = vec2((vertex << 1) & 2, vertex & 2);
    gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);
}
