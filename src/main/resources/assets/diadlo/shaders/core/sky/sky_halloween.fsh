#version 150

#moj_import <diadlo:sky_common.glsl>

in vec2 TexCoord;
in vec4 FragColor;

out vec4 OutColor;

// «Хеллоуин» — стилизованное контрастное небо: глубокая чёрная ночь,
// пылающий оранжевый горизонт, яркая белоснежная луна с огненным ореолом,
// чёрные силуэты туч с оранжевой каймой и мерцающие белые звёзды.

// Процедурные белые звёзды в глубоком чёрном зените
float renderStars(vec3 dir) {
    if (dir.y < 0.18) return 0.0;
    vec2 suv = (dir.xz / (dir.y + 0.35)) * 95.0;
    vec2 grid = fract(suv) - 0.5;
    vec2 id = floor(suv);
    float h = hash12(id);
    if (h > 0.972) {
        float d = length(grid);
        float twinkle = sin(Time * 3.0 + h * 6.28318) * 0.5 + 0.5;
        float star = smoothstep(0.14, 0.01, d) * (0.6 + 0.4 * twinkle);
        return star * smoothstep(0.18, 0.50, dir.y);
    }
    return 0.0;
}

void main() {
    vec3 dir = worldRay(gl_FragCoord.xy);

    // 1. Чёрно-оранжевый градиент неба (глубокий чёрный верх, горящий оранжевый горизонт)
    float t = clamp(dir.y * 0.5 + 0.5, 0.0, 1.0);

    vec3 blackZenith  = vec3(0.005, 0.005, 0.006);     // Глубокий чёрный космос
    vec3 darkAmber    = vec3(0.20, 0.08, 0.01);        // Тёмный жжёный янтарь
    vec3 brightOrange = vec3(1.00, 0.48, 0.03);       // Пылающий тыквенно-оранжевый горизонт
    vec3 groundBlack  = vec3(0.008, 0.005, 0.004);    // Чёрный под горизонтом

    // Плавный переход от чёрного верха к пылающему оранжевому закату
    vec3 skyBase = mix(groundBlack, brightOrange, smoothstep(0.44, 0.50, t));
    skyBase = mix(skyBase, darkAmber, smoothstep(0.50, 0.64, t));
    skyBase = mix(skyBase, blackZenith, smoothstep(0.64, 0.85, t));

    // 2. Мерцающие белые звёзды в чёрном зените
    float starBrightness = renderStars(dir);
    skyBase += vec3(1.0, 1.0, 1.0) * starBrightness;

    // 3. Хеллоуинская Луна: ослепительно белое ядро + сочный оранжевый ореол
    vec3 moonDir = normalize(vec3(cos(Time * 0.012 + 1.2), 0.38, sin(Time * 0.012 + 1.2)));
    float d = max(dot(dir, moonDir), 0.0);

    // Лунный диск
    float disc = smoothstep(0.9965, 0.9982, d);

    // Чёрно-белая текстура лунных морей и кратеров
    float craterNoise = fbm(dir.xz * 32.0 + vec2(14.2, 7.8));
    vec3 moonSurface = mix(vec3(0.02, 0.02, 0.02), vec3(1.0, 0.97, 0.92), smoothstep(0.32, 0.65, craterNoise));

    // Ореолы луны: огненный оранжевый блум и белый светящийся контур
    float innerGlow = pow(d, 120.0) * 2.2;
    float orangeCorona = pow(d, 35.0) * 1.6;
    float outerAura = pow(d, 12.0) * 0.45;

    vec3 moonGlow = (moonSurface * disc * 3.5)
                  + (vec3(1.0, 0.95, 0.85) * innerGlow)
                  + (vec3(1.0, 0.48, 0.04) * orangeCorona)
                  + (vec3(0.90, 0.36, 0.02) * outerAura);

    // 4. Тёмные силуэтные облака с яркой оранжевой и белой окантовкой
    vec2 cuv = skyUV(dir) * 4.0 + vec2(Time * 0.026, Time * 0.008);
    float c1 = fbm(cuv);
    float c2 = fbm(cuv * 2.2 + 8.5);
    float cloudMask = clamp((c1 * 0.70 + c2 * 0.30 - 0.37) * 1.8, 0.0, 1.0);
    cloudMask *= smoothstep(-0.02, 0.42, dir.y);

    // Цвет облаков: угольно-чёрная масса с подсветкой краёв
    vec3 cloudBody = vec3(0.012, 0.010, 0.010);
    // Края облака горят оранжевым от горизонта и белым от диска луны
    vec3 edgeHighlight = mix(vec3(1.00, 0.45, 0.04), vec3(1.00, 0.95, 0.88), disc + innerGlow * 0.6);
    vec3 cloudFinal = mix(cloudBody, edgeHighlight, pow(c1, 3.2) * 0.90);

    // 5. Композитинг: небо + луна + тучи
    vec3 finalSky = skyBase + moonGlow;
    finalSky = mix(finalSky, cloudFinal, cloudMask * 0.86);

    // Слияние с туманом горизонта (если включён в настройках)
    if (FogBlend > 0.001) {
        float fogFactor = smoothstep(0.53, 0.46, t) * FogBlend;
        finalSky = mix(finalSky, FogColor, fogFactor);
    }

    OutColor = vec4(finalSky * Intensity, 1.0);
}
