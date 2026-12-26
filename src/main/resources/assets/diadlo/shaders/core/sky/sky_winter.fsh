#version 150

#moj_import <diadlo:sky_common.glsl>

in vec2 TexCoord;
in vec4 FragColor;

out vec4 OutColor;

// «Зима» — атмосферное зимнее пасмурное небо в морозно-белых и серых тонах:
// Свинцово-пепельный зимний купол, морозная снежная дымка над горизонтом
// и рельефные снежные тучи с мягкими серыми тенями и белыми заснеженными гребнями.

void main() {
    vec3 dir = worldRay(gl_FragCoord.xy);

    // 1. Контрастный градиент зимнего пасмурного неба (бело-серые тона)
    float t = clamp(dir.y * 0.5 + 0.5, 0.0, 1.0);

    vec3 winterZenith = vec3(0.38, 0.42, 0.48); // Холодный свинцово-серый зенит
    vec3 upperSky     = vec3(0.52, 0.56, 0.63); // Морозно-пепельный серый свод
    vec3 midSky       = vec3(0.68, 0.72, 0.78); // Серебристо-серый зимний тон
    vec3 frostHaze    = vec3(0.82, 0.85, 0.90); // Светлая морозная дымка над горизонтом
    vec3 silverRim    = vec3(0.92, 0.94, 0.97); // Снежно-белый горизонт
    vec3 groundCold   = vec3(0.50, 0.54, 0.60); // Нижняя часть горизонта

    vec3 sky = mix(groundCold, silverRim, smoothstep(0.40, 0.49, t));
    sky = mix(sky, frostHaze, smoothstep(0.49, 0.58, t));
    sky = mix(sky, midSky, smoothstep(0.58, 0.70, t));
    sky = mix(sky, upperSky, smoothstep(0.70, 0.84, t));
    sky = mix(sky, winterZenith, smoothstep(0.84, 0.97, t));

    // 2. Рельефные снежные облака метели (объёмные белые шапки и пепельно-серые тени)
    vec2 cuv1 = skyUV(dir) * 4.2 + vec2(Time * 0.016, Time * 0.005);
    vec2 cuv2 = skyUV(dir) * 8.6 - vec2(Time * 0.025, Time * 0.009);
    float c1 = fbm(cuv1);
    float c2 = fbm(cuv2);

    float clouds = clamp((c1 * 0.68 + c2 * 0.32 - 0.28) * 1.6, 0.0, 1.0);
    clouds *= smoothstep(-0.06, 0.35, dir.y);

    // Объёмные тона туч: глубокая серая тень тучи -> снежно-белый заснеженный гребень
    vec3 cloudShadow = mix(vec3(0.28, 0.32, 0.38), vec3(0.44, 0.48, 0.54), smoothstep(0.46, 0.75, t));
    vec3 cloudMid    = vec3(0.65, 0.69, 0.75);
    vec3 cloudWhite  = vec3(0.94, 0.96, 0.98);

    vec3 cloudCol = mix(cloudShadow, cloudMid, smoothstep(0.15, 0.55, c1));
    cloudCol = mix(cloudCol, cloudWhite, smoothstep(0.50, 0.85, c1) * 0.9);

    sky = mix(sky, cloudCol, clouds * 0.80);

    // 3. Слияние с туманом на горизонте
    if (FogBlend > 0.001) {
        float fogFactor = smoothstep(0.53, 0.46, t) * FogBlend;
        sky = mix(sky, FogColor, fogFactor);
    }

    OutColor = vec4(sky * Intensity, 1.0);
}
