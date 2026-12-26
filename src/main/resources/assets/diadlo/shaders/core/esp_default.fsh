#version 150

#define THIN_OUTLINE 3
#define DOUBLE_GLOW 4

#define SINGLE_COLOR 1
#define RAINBOW 2
#define TWO_COLORS 3

uniform sampler2D DiffuseSampler; // bufMid (horizontal pass)
uniform sampler2D PrevSampler;    // entity silhouette from captureFramebuffer

in vec2 texCoord;
in vec2 oneTexel;

layout(std140) uniform EspCompositeData {
    vec4 params1; // x: GameTime, y: timeMult, zw: ScreenSize
    vec4 color1;  // rgba
    vec4 color2;  // rgba
    vec4 params2; // x: noAlphaMode, y: colorMode, z: glowQuality, w: glowRadius
    vec4 params3; // x: glowAlphaMult, y: glowThinOutline, z: fillAlphaMult, w: colorRadius
    vec4 params4; // x: centred, y: saturation, z: brightness, w: unused
};

out vec4 fragColor;

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

vec4 computeColor() {
    int colorMode = int(params2.y);
    float GameTime = params1.x;
    float timeMult = params1.y;
    vec2 ScreenSize = params1.zw;
    float colorRadius = params3.w;
    bool centred = params4.x > 0.5;
    float saturation = params4.y;
    float brightness = params4.z;

    if (colorMode == SINGLE_COLOR) return color1;

    float time = GameTime * timeMult;

    if (colorMode == RAINBOW) {
        vec2 offset = centred ? -ScreenSize / 2.0 : vec2(0.0);
        float dist = (length((texCoord + offset) * 0.01) + time) / colorRadius;
        return vec4(hsv2rgb(vec3(fract(dist) / colorRadius, saturation, brightness)), 1.0);
    }

    float percent = (sin((length(texCoord) + time * 200.0) * colorRadius * colorRadius * 1000.0) + 1.0) * 0.5;
    return mix(color2, color1, percent);
}

void main() {
    int noAlphaMode = int(params2.x);
    int glowQuality = max(1, int(params2.z));
    float glowRadius = max(1.0, params2.w);
    float glowAlphaMult = params3.x;
    bool glowThinOutline = params3.y > 0.5;
    float fillAlphaMult = params3.z;

    vec4 prevColor = texture(PrevSampler, texCoord);

    // Off-entity without outline/glow: skip immediately
    if (prevColor.a < 0.01 && noAlphaMode != THIN_OUTLINE && noAlphaMode != DOUBLE_GLOW) {
        discard;
    }

    // On-entity fill without glow
    if (prevColor.a > 0.01 && noAlphaMode != DOUBLE_GLOW) {
        if (fillAlphaMult <= 0.001) discard;
        vec4 oc = computeColor();
        fragColor = vec4(oc.rgb, oc.a * fillAlphaMult);
        return;
    }

    // --- Thin outline (5x5 kernel) ---
    if (noAlphaMode == THIN_OUTLINE) {
        float alpha = 0.0;
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                if (texture(PrevSampler, texCoord + vec2(float(x), float(y)) * oneTexel).a > 0.01) {
                    alpha += max(0.0, 2.0 - sqrt(float(x * x + y * y)));
                }
            }
        }
        if (alpha <= 0.001) {
            if (prevColor.a > 0.01 && fillAlphaMult > 0.001) {
                vec4 oc = computeColor();
                fragColor = vec4(oc.rgb, oc.a * fillAlphaMult);
                return;
            }
            discard;
        }
        float outlineAlpha = clamp(alpha / 4.0, 0.0, 1.0);
        if (prevColor.a > 0.01) {
            outlineAlpha = max(outlineAlpha, fillAlphaMult);
        }
        vec4 oc = computeColor();
        fragColor = vec4(oc.rgb, oc.a * outlineAlpha);
        return;
    }

    // --- Double glow: vertical pass ---
    if (noAlphaMode == DOUBLE_GLOW) {
        // Thin outline sub-effect on top of glow
        if (glowThinOutline && prevColor.a < 0.01) {
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    if ((x != 0 || y != 0) && texture(PrevSampler, texCoord + vec2(float(x), float(y)) * oneTexel).a > 0.01) {
                        fragColor = vec4(computeColor().rgb, 1.0);
                        return;
                    }
                }
            }
        }

        int width = glowQuality * int(glowRadius);

        // Vertical summation of horizontal counts from pass 1
        float totalCount = 0.0;
        for (int y = -width; y <= width; y += glowQuality) {
            totalCount += texture(DiffuseSampler, texCoord + vec2(0.0, float(y)) * oneTexel).r;
        }

        float maxH = float(2 * int(glowRadius) + 1);
        float j = totalCount * maxH;
        int count = int(glowRadius * glowRadius + glowRadius);
        float glowAlpha = count > 0 ? (j / float(count * 4)) : 0.0;
        float alpha;

        vec4 outputColor = computeColor();

        if (prevColor.a > 0.01) {
            alpha = max((1.0 - glowAlpha) * glowAlphaMult, outputColor.a * fillAlphaMult);
        } else {
            alpha = glowAlpha * glowAlphaMult;
        }

        if (alpha < 0.005) discard;
        fragColor = vec4(outputColor.rgb, alpha);
        return;
    }

    discard;
}
