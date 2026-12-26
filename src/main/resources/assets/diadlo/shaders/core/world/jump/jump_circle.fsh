#version 150

in vec2 texCoord;
out vec4 fragColor;

uniform sampler2D SceneSampler;
uniform sampler2D DepthSampler;


layout(std140) uniform JumpCircleData {
    vec4 uParams;
    mat4 uProj;
    mat4 uView;
    mat4 uInvProj;
    mat4 uInvView;
    vec4 uCamAndSettings;
    vec4 uExtraSettings;
    vec4 uCircles[24];
};

vec3 getWorldPos(vec2 uv, float depth) {
    vec4 ndc = vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 viewPos = uInvProj * ndc;
    viewPos /= viewPos.w;
    vec4 worldRel = uInvView * vec4(viewPos.xyz, 0.0);
    return uCamAndSettings.xyz + worldRel.xyz;
}

void main() {
    float depth = texture(DepthSampler, texCoord).r;
    vec4 sceneColor = texture(SceneSampler, texCoord);

    int count = int(uParams.w);
    if (depth >= 0.9999 || count <= 0) {
        fragColor = sceneColor;
        return;
    }

    vec3 worldPos = getWorldPos(texCoord, depth);

    vec2 totalUvOffset = vec2(0.0);
    vec3 totalGlow = vec3(0.0);

    float aspect = uParams.x / max(uParams.y, 1.0);
    float distortionStr = uCamAndSettings.w;
    float showStars = uExtraSettings.x;
    int style = int(uExtraSettings.y);
    float edgeBrightness = uExtraSettings.z;

    for (int i = 0; i < 8; i++) {
        if (i >= count) break;

        vec4 pos_radius       = uCircles[i * 3 + 0];
        vec4 color1_alpha     = uCircles[i * 3 + 1];
        vec4 color2_progress  = uCircles[i * 3 + 2];

        vec3 cPos = pos_radius.xyz;
        float baseRadius = pos_radius.w;
        vec3 color1 = color1_alpha.rgb;
        float alpha = color1_alpha.a;
        vec3 color2 = color2_progress.rgb;
        float progress = color2_progress.a;

        if (alpha <= 0.001 || baseRadius <= 0.001) continue;

        float distY = abs(worldPos.y - cPos.y);
        float heightMask = exp(-distY * 3.0);
        if (heightMask <= 0.001) continue;

        float activeRadius = baseRadius;
        float wave = 0.0;

        vec2 diffXZ = worldPos.xz - cPos.xz;
        float dist = length(diffXZ);

        if (style == 2) {

            float splitTime = 0.28;

            if (progress < splitTime) {
                float tIn = progress / splitTime;
                float easeIn = 1.0 - pow(1.0 - tIn, 3.0);

                activeRadius = baseRadius * mix(1.0, 0.12, easeIn);

                float normDist = dist / max(activeRadius, 0.001);
                if (normDist <= 1.0) {
                    wave = sin(normDist * 16.0 + tIn * 22.0) * -1.3;
                }
            } else {
                float tOut = (progress - splitTime) / (1.0 - splitTime);
                float easeOut = sin(tOut * 1.5707963);

                activeRadius = baseRadius * mix(0.12, 1.05, easeOut);

                float normDist = dist / max(activeRadius, 0.001);
                if (normDist <= 1.0) {
                    wave = sin(normDist * 10.0 - tOut * 12.0) * (1.0 - tOut * 0.6);
                }
            }
        } else if (style == 1) {
            float bounce = sin(progress * 3.14159 * 2.5) * exp(-progress * 2.0);
            activeRadius = baseRadius * (0.35 + 0.65 * sqrt(progress));

            float normDist = dist / max(activeRadius, 0.001);
            if (normDist <= 1.0) {
                wave = sin(normDist * 14.0 - progress * 12.0) * (1.0 + bounce * 1.5);
            }
        } else {
            float normDist = dist / max(activeRadius, 0.001);
            if (normDist <= 1.0) {
                wave = sin(normDist * 10.0 - progress * 10.0);
            }
        }

        float normDist = dist / max(activeRadius, 0.001);

        if (normDist <= 1.0) {
            float smoothEnvelope = sin(normDist * 3.14159265);

            vec3 centerWorldRel = cPos - uCamAndSettings.xyz;
            vec4 centerView = uView * vec4(centerWorldRel, 1.0);
            vec4 centerClip = uProj * centerView;

            if (centerClip.w > 0.0) {
                vec2 centerUV = (centerClip.xy / centerClip.w) * 0.5 + 0.5;
                vec2 screenDelta = texCoord - centerUV;

                vec2 aspectCorrected = vec2(screenDelta.x * aspect, screenDelta.y);
                float screenDist = length(aspectCorrected);

                if (screenDist > 0.0001) {
                    vec2 screenDir = aspectCorrected / screenDist;
                    screenDir.x /= aspect;

                    float offsetFactor = wave * smoothEnvelope * distortionStr * alpha * heightMask * 0.05;
                    totalUvOffset += screenDir * offsetFactor;
                }
            }
        }

        float ringDist = abs(dist - activeRadius);
        float coreRing = exp(-ringDist * 20.0) * 1.2;
        float haloRing = exp(-ringDist * 4.0) * 0.4;

        float intensity = (coreRing + haloRing) * alpha * heightMask * edgeBrightness;

        vec3 ringColor = mix(color1, color2, progress);
        vec3 vibrantColor = pow(max(ringColor, vec3(0.0)), vec3(0.9)) * 1.2;
        vec3 finalRingColor = mix(vibrantColor, vec3(1.15, 1.1, 1.25), coreRing * 0.3);

        totalGlow += finalRingColor * intensity;

        if (showStars > 0.5) {
            for (int k = 0; k < 5; k++) {
                float seed = float(k) * 1.256 + float(i) * 3.14;
                float pAngle = seed + progress * 2.0;
                float pDist = activeRadius * (0.35 + 0.6 * fract(sin(seed) * 43758.54));

                vec2 pXZ = cPos.xz + vec2(cos(pAngle), sin(pAngle)) * pDist;
                vec2 pDiff = abs(worldPos.xz - pXZ);
                float diamondDist = pDiff.x + pDiff.y;

                float pGlow = exp(-diamondDist * 16.0);
                if (pGlow > 0.001) {
                    vec3 pCol = mix(vec3(1.15), vibrantColor, 0.4);
                    totalGlow += pCol * pGlow * 1.5 * alpha * heightMask * edgeBrightness;
                }
            }
        }
    }

    vec2 finalUV = clamp(texCoord + totalUvOffset, vec2(0.001), vec2(0.999));
    vec3 distortedScene = texture(SceneSampler, finalUV).rgb;

    fragColor = vec4(distortedScene + totalGlow, sceneColor.a);
}