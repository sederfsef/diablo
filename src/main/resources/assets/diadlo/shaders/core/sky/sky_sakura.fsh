#version 150

#moj_import <diadlo:sky_common.glsl>

in vec2 TexCoord;
in vec4 FragColor;

out vec4 OutColor;

// «Сакура» — живописное японское весеннее небо в нежно-розовых и пастельных тонах:
// Мягкий градиент от лавандово-фиалкового зенита к пудрово-розовому и персиковому горизонту,
// воздушные облака с тёплой подсветкой и полная поддержка слияния с туманом.

void main() {
    vec3 dir = worldRay(gl_FragCoord.xy);

    // 1. Градиент японского весеннего неба Сакуры
    float t = clamp(dir.y * 0.5 + 0.5, 0.0, 1.0);

    vec3 sakuraZenith = vec3(0.55, 0.46, 0.72); // Мягкий лавандово-фиалковый зенит
    vec3 upperSky     = vec3(0.72, 0.58, 0.78); // Пастельный сиренево-розовый
    vec3 midSky       = vec3(0.92, 0.70, 0.82); // Нежно-розовый цвет лепестков сакуры
    vec3 lowerSky     = vec3(0.98, 0.82, 0.86); // Тёплый пудровый оттенок
    vec3 horizonRim   = vec3(1.00, 0.90, 0.92); // Светлый перламутрово-розовый горизонт
    vec3 groundFade   = vec3(0.78, 0.65, 0.72); // Нижняя часть под горизонтом

    vec3 sky = mix(groundFade, horizonRim, smoothstep(0.40, 0.49, t));
    sky = mix(sky, lowerSky, smoothstep(0.49, 0.58, t));
    sky = mix(sky, midSky, smoothstep(0.58, 0.70, t));
    sky = mix(sky, upperSky, smoothstep(0.70, 0.84, t));
    sky = mix(sky, sakuraZenith, smoothstep(0.84, 0.97, t));

    // 2. Рельефные весенние облака (многослойный FBM-шум с мягкими полутонами)
    vec2 cuv1 = skyUV(dir) * 3.8 + vec2(Time * 0.015, Time * 0.005);
    vec2 cuv2 = skyUV(dir) * 7.6 - vec2(Time * 0.022, Time * 0.008);
    float c1 = fbm(cuv1);
    float c2 = fbm(cuv2);

    float clouds = clamp((c1 * 0.68 + c2 * 0.32 - 0.28) * 1.5, 0.0, 1.0);
    clouds *= smoothstep(-0.06, 0.38, dir.y);

    // Палитра облаков: розовато-лиловая тень -> тёплый розовый полутон -> кремово-белый гребень
    vec3 cloudShadow = mix(vec3(0.60, 0.48, 0.62), vec3(0.75, 0.60, 0.72), smoothstep(0.46, 0.75, t));
    vec3 cloudMid    = vec3(0.96, 0.82, 0.88);
    vec3 cloudWhite  = vec3(1.00, 0.96, 0.98);

    vec3 cloudCol = mix(cloudShadow, cloudMid, smoothstep(0.15, 0.55, c1));
    cloudCol = mix(cloudCol, cloudWhite, smoothstep(0.50, 0.85, c1) * 0.85);

    sky = mix(sky, cloudCol, clouds * 0.75);

    // 3. Слияние с туманом на горизонте
    if (FogBlend > 0.001) {
        float fogFactor = smoothstep(0.52, 0.46, t) * FogBlend;
        sky = mix(sky, FogColor, fogFactor);
    }

    OutColor = vec4(sky * Intensity, 1.0);
}
