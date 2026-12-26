#version 150
in vec2 texCoord;
out vec4 fragColor;
uniform sampler2D CurrentMaskSampler;
layout(std140) uniform MotionBlurData { vec4 params; };
void main() {
    vec3 sum = vec3(0.0);
    float total = 0.0;
    vec2 inset = 0.5 / vec2(textureSize(CurrentMaskSampler, 0));
    for (int i = -4; i <= 4; ++i) {
        float t = float(i) / 4.0;
        float weight = exp(-2.0 * t * t);
        vec2 uv = clamp(texCoord + params.xy * t, inset, vec2(1.0) - inset);
        sum += texture(CurrentMaskSampler, uv).rgb * weight;
        total += weight;
    }
    fragColor = vec4(sum / total, texture(CurrentMaskSampler, texCoord).a);
}
