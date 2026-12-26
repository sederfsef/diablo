#version 150

#define DOUBLE_GLOW 4

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec2 oneTexel;

layout(std140) uniform GlowHData {
    vec4 params;     // x: noAlphaMode, y: glowQuality, z: glowRadius, w: unused
    vec4 screenSize; // xy: resolution, zw: unused
};

out vec4 fragColor;

void main() {
    int noAlphaMode = int(params.x);
    int glowQuality = max(1, int(params.y));
    float glowRadius = max(1.0, params.z);

    if (noAlphaMode != DOUBLE_GLOW) {
        fragColor = vec4(0.0);
        return;
    }

    int width = glowQuality * int(glowRadius);

    float hCount = 0.0;
    for (int x = -width; x <= width; x += glowQuality) {
        if (texture(DiffuseSampler, texCoord + vec2(float(x), 0.0) * oneTexel).a > 0.01) {
            hCount += 1.0;
        }
    }

    if (hCount <= 0.0) {
        fragColor = vec4(0.0);
        return;
    }

    float maxH = float(2 * int(glowRadius) + 1);
    fragColor = vec4(hCount / maxH, 0.0, 0.0, 1.0);
}
