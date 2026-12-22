#version 330
#extension GL_ARB_separate_shader_objects : enable

layout(std140) uniform DynamicTransforms { mat4 ModelViewMat; };
layout(std140) uniform Projection { mat4 ProjMat; };

#ifdef GL_ARB_separate_shader_objects
#define SLOT(i) layout(location = i)
#else
#define SLOT(i)
#endif

SLOT(0) in vec3 Position;
SLOT(0) out vec3 ray;
SLOT(1) flat out vec3 right;
SLOT(2) flat out vec3 down;

void main() {
    vec4 eye = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * eye;
    // 120 degree square frustum, including the old 90 degree roll.
    gl_Position.xy = vec2(eye.y, -eye.x) * sign(vec2(ProjMat[0][0], ProjMat[1][1])) / sqrt(3.0);
    ray = Position;
    mat3 inverseView = transpose(mat3(ModelViewMat));
    right = inverseView[0];
    down = -inverseView[1];
}
