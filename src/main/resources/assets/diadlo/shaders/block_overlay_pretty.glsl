#version 120

varying vec3 vWorldDir;

uniform vec4 u_Color;
uniform float u_Scale;
uniform float u_Time;
uniform float u_Alpha;

#define TAU 6.28318530718
#define PI 3.14159265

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
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p = p * 2.0 + vec2(1.7, 9.2);
        a *= 0.5;
    }
    return v;
}

void main() {
    vec3 ray = normalize(vWorldDir);
    vec2 uv = vec2(atan(ray.x, ray.z) / TAU, asin(clamp(ray.y, -1.0, 1.0)) / PI) * u_Scale * 3.0;

    float t = u_Time * 0.8;
    vec2 drift = vec2(t * 0.25, -t * 0.18);
    vec2 warp = vec2(fbm(uv + drift), fbm(uv - drift + vec2(5.2, 1.3)));
    vec2 q = uv + (warp - 0.5) * 2.0;

    float wave1 = sin(q.x * 3.0 + t + sin(q.y * 2.0));
    float wave2 = cos(q.y * 3.5 - t * 0.8 + cos(q.x * 2.5));
    float lines = 1.0 - abs(wave1 * wave2);
    lines = pow(clamp(lines, 0.0, 1.0), 3.0);

    float n = fbm(q * 1.5);
    vec3 col1 = u_Color.rgb;
    vec3 col2 = mix(u_Color.rgb, vec3(1.0, 0.4, 0.8), 0.5);
    vec3 finalCol = mix(col1, col2, clamp(lines * 0.7 + n * 0.3, 0.0, 1.0)) + vec3(lines * 0.4);

    gl_FragColor = vec4(finalCol, u_Alpha * (0.4 + lines * 0.6));
}
