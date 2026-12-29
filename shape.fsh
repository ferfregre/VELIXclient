#version 330
#extension GL_ARB_separate_shader_objects : require

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    mat4 TextureMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
};

layout(location = 0) in vec4 vColor;
layout(location = 1) in vec2 vLocal;
layout(location = 2) flat in vec2 vHalf;
layout(location = 3) flat in vec2 vShape;

layout(location = 0) out vec4 fragColor;

void main() {
    vec2 q = abs(vLocal) - vHalf + vShape.x;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - vShape.x;
    float a;
    if (vShape.y > 0.0) {
        float t = clamp(1.0 - d / vShape.y, 0.0, 1.0);
        a = d < 0.0 ? 1.0 : t * t;
    } else {
        a = clamp(0.5 - d / max(fwidth(d), 0.0001), 0.0, 1.0);
    }
    if (a <= 0.0) discard;
    fragColor = vec4(vColor.rgb, vColor.a * a) * ColorModulator;
}
