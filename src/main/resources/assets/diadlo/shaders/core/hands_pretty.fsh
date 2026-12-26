#version 150

in vec2 texCoord;
in vec2 texelSize;

out vec4 fragColor;

uniform sampler2D SceneSampler;
uniform sampler2D MaskSampler;
uniform sampler2D BlurSampler;
uniform sampler2D TrailSampler;

layout(std140) uniform HandsData {
    vec4 resolution;    // x: width, y: height, z: time, w: speed
    vec4 color1;        // rgb: color1, a: alpha
    vec4 color2;        // rgb: color2, a: fill
    vec4 settings;      // x: scale, y: outline, z: glow, w: isPretty (1.0 or 0.0)
    vec4 trailSettings; // x: trailIntensity, y: autoColor (1.0 or 0.0), z: saturation, w: outlineOnly
};

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 345.45));
    p += dot(p, p + 34.345);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);

    float a = hash(i);
    float b = hash(i + vec2(1.0, 0.0));
    float c = hash(i + vec2(0.0, 1.0));
    float d = hash(i + vec2(1.0, 1.0));

    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 5; i++) {
        value += noise(p) * amplitude;
        p = p * 2.02 + vec2(8.4, 5.7);
        amplitude *= 0.5;
    }
    return value;
}

float ridged(vec2 p) {
    float value = 0.0;
    float amplitude = 0.55;
    for (int i = 0; i < 4; i++) {
        float r = 1.0 - abs(noise(p) * 2.0 - 1.0);
        value += r * amplitude;
        p = p * 2.18 + vec2(3.1, 9.2);
        amplitude *= 0.52;
    }
    return value;
}

float sampleMask(vec2 uv) {
    return texture(MaskSampler, uv).r;
}

float getEdge(vec2 uv, float s) {
    float a0 = sampleMask(uv);
    float ax1 = sampleMask(uv + vec2(texelSize.x * s, 0.0));
    float ax2 = sampleMask(uv - vec2(texelSize.x * s, 0.0));
    float ay1 = sampleMask(uv + vec2(0.0, texelSize.y * s));
    float ay2 = sampleMask(uv - vec2(0.0, texelSize.y * s));
    float edge = abs(a0 - ax1) + abs(a0 - ax2) + abs(a0 - ay1) + abs(a0 - ay2);

    float diag1 = sampleMask(uv + vec2(texelSize.x * s, texelSize.y * s));
    float diag2 = sampleMask(uv + vec2(-texelSize.x, texelSize.y) * s);
    float diag3 = sampleMask(uv + vec2(texelSize.x, -texelSize.y) * s);
    float diag4 = sampleMask(uv + vec2(-texelSize.x, -texelSize.y) * s);
    edge += 0.7 * (abs(a0 - diag1) + abs(a0 - diag2) + abs(a0 - diag3) + abs(a0 - diag4));

    return clamp(edge * 1.9, 0.0, 1.0);
}

void main() {
    vec4 scene = texture(SceneSampler, texCoord);
    float mask = sampleMask(texCoord);

    float time = resolution.z;
    float speed = resolution.w;
    float alpha = color1.a;
    float fill = color2.a;
    float scale = settings.x;
    float outline = settings.y;
    float glow = settings.z;
    float isPretty = settings.w;
    float trailIntensity = trailSettings.x;
    float outlineOnly = trailSettings.w;

    vec3 baseColor = color1.rgb;
    vec3 baseColor2 = color2.rgb;

    vec3 result = scene.rgb;

    // 1. Kawase Glow (Additive outside mask)
    vec4 blur = texture(BlurSampler, texCoord);
    float blurVal = blur.r;
    float outerGlow = blurVal * (1.0 - mask);
    float glowExposure = 1.0 + glow * 1.8;
    float glowIntensity = clamp(outerGlow * glowExposure, 0.0, 1.0);

    if (glowIntensity > 0.001) {
        vec3 glowCol = mix(baseColor, baseColor2, texCoord.y);
        result += glowCol * glowIntensity;
    }

    // 2. Trail Glow (Additive)
    if (trailIntensity > 0.001) {
        vec4 trail = texture(TrailSampler, texCoord);
        float trailVal = trail.r;
        float trailA = clamp(trailVal * trailIntensity, 0.0, 1.0);
        if (trailA > 0.001) {
            vec3 trailCol = mix(baseColor, baseColor2, texCoord.y);
            result += trailCol * trailA;
        }
    }

    // 3. Hand Surface Rendering
    if (mask > 0.001) {
        if (isPretty > 0.5) {
            float edge = getEdge(texCoord, outline);
            float edgeBand = smoothstep(0.02, 0.42, edge);

            if (outlineOnly > 0.5) {
                float edgeAlpha = clamp(edgeBand * alpha, 0.0, 1.0) * mask;
                vec3 edgeCol = mix(baseColor, baseColor2, 0.35);
                result = mix(result, edgeCol, edgeAlpha);
            } else {
                float t = time * max(speed, 0.001);
                vec2 flow = texCoord * mix(1.2, 3.2, clamp(scale / 3.0, 0.0, 1.0));
                vec2 drift = vec2(t * 0.20, -t * 0.15);

                vec2 warp = vec2(
                    fbm(flow * 0.90 + drift * 0.75 + vec2(0.0, 4.1)),
                    fbm(flow * 0.78 - drift * 0.48 + vec2(3.7, 1.8))
                );
                vec2 q = flow + (warp - 0.5) * 1.8;

                float mist = fbm(q * 0.72 - drift * 0.24 + vec2(4.2, 8.1));
                float veins = ridged(q * 1.85 + vec2(mist * 2.5, mist * 1.6) - drift * 0.55);
                veins = pow(clamp(veins, 0.0, 1.0), 2.4);

                float stripeA = 1.0 - abs(sin((q.x * 1.08 + q.y * 0.42) * 1.7 + time * 0.85 + mist * 4.3));
                float stripeB = 1.0 - abs(sin((q.x * -0.58 + q.y * 1.12) * 1.45 - time * 0.65 - mist * 2.9));
                stripeA = pow(clamp(stripeA, 0.0, 1.0), 4.8);
                stripeB = pow(clamp(stripeB, 0.0, 1.0), 5.4);

                float energy = clamp(mist * 0.22 + veins * 0.88 + stripeA * 0.55 + stripeB * 0.32, 0.0, 1.0);
                float core = smoothstep(0.18, 0.98, energy);
                float accent = pow(clamp(max(veins, stripeA), 0.0, 1.0), 1.25);

                vec3 outlineColor = mix(baseColor, baseColor2, 0.35);
                vec3 shaderColor = mix(baseColor, baseColor2, clamp(core * 0.75 + stripeB * 0.25, 0.0, 1.0));

                float innerMask = clamp(mask - edgeBand * 0.58, 0.0, 1.0);
                float fillStrength = fill * innerMask * (0.26 + core * 0.82 + accent * 0.28);
                float edgeStrength = edgeBand * (0.34 + glow * 0.12);

                vec3 surfaceRgb = shaderColor * fillStrength + outlineColor * edgeStrength;
                float outAlpha = clamp(alpha * (fillStrength * 0.92 + edgeBand * 0.48) * mask, 0.0, 1.0);

                result = mix(result, result + surfaceRgb, outAlpha);
            }
        } else {
            // "Свечение" mode (Overlay)
            float inside = smoothstep(0.05, 0.95, mask);
            float a = clamp(alpha * inside * fill, 0.0, 1.0);
            if (a > 0.001) {
                result = mix(result, baseColor, a);
            }
        }
    }

    fragColor = vec4(clamp(result, vec3(0.0), vec3(1.0)), 1.0);
}
