#version 150

in vec2 texCoord;
out vec4 fragColor;

uniform sampler2D PrevTrailSampler;
uniform sampler2D MaskSampler;

layout(std140) uniform TrailData {
    vec4 params1; // x: offsetX, y: offsetY, z: texWidth, w: texHeight
    vec4 params2; // x: fade, y: t, z: dt, w: turb
    vec4 params3; // x: flickAmp, y: 0, z: 0, w: 0
};

float wob(float y, float tt) {
    return sin(y * 9.0 + tt * 4.3) * 0.6
         + sin(y * 17.0 - tt * 2.1) * 0.3
         + sin(y * 4.0 + tt * 1.3) * 0.4
         + sin(y * 28.0 + tt * 5.7) * 0.15;
}

vec4 blurSample(vec2 p, vec2 texSize) {
    vec2 px = 1.0 / max(texSize, vec2(1.0));
    vec4 c = texture(PrevTrailSampler, p) * 0.36;
    c += texture(PrevTrailSampler, p + vec2(px.x, 0.0)) * 0.16;
    c += texture(PrevTrailSampler, p + vec2(-px.x, 0.0)) * 0.16;
    c += texture(PrevTrailSampler, p + vec2(0.0, px.y)) * 0.16;
    c += texture(PrevTrailSampler, p + vec2(0.0, -px.y)) * 0.16;
    return c;
}

void main() {
    vec2 uv = texCoord;
    vec2 offset = params1.xy;
    vec2 texSize = params1.zw;
    float fade = params2.x;
    float t = params2.y;
    float dt = params2.z;
    float turb = params2.w;
    float flickAmp = params3.x;

    float dxTurb = (wob(uv.y, t) - wob(uv.y, t - dt)) * turb;
    float yFactor = 0.7 + uv.y * 0.8;
    vec2 disp = vec2(offset.x + dxTurb, offset.y * yFactor);
    vec4 c = blurSample(uv - disp, texSize);
    float flick = 1.0 - flickAmp + flickAmp * (0.5 + 0.5 * sin(t * 14.0) + 0.25 * sin(t * 9.3));
    float oldA = c.r;
    float newA = max(0.0, oldA * (0.985 * flick) - fade);

    vec4 maskSample = texture(MaskSampler, uv);
    float currentMask = maskSample.r;
    float finalTrail = max(newA, currentMask);

    fragColor = vec4(finalTrail, finalTrail, finalTrail, finalTrail);
}
