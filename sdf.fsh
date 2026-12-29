#version 330
#extension GL_ARB_separate_shader_objects : require

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    mat4 TextureMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
};

uniform sampler2D Sampler0;

layout(location = 0) in vec2 vUv;
layout(location = 1) in vec4 vColor;

layout(location = 0) out vec4 fragColor;

void main() {
    float d = texture(Sampler0, vUv).a;
    float w = max(fwidth(d) * 0.7, 0.001);
    vec4 c = vec4(vColor.rgb, vColor.a * smoothstep(0.5 - w, 0.5 + w, d));
    if (c.a <= 0.002) discard;
    fragColor = c * ColorModulator;
}
