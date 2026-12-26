#version 150

uniform vec2 iResolution;
uniform float iTime;
uniform vec2 iMouse;
uniform vec3 clientColor;

out vec4 fragColor;

// Classic dark fluid / wave noise
float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i + vec2(0.0, 0.0)), hash(i + vec2(1.0, 0.0)), u.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    mat2 rot = mat2(cos(0.5), sin(0.5), -sin(0.5), cos(0.5));
    for (int i = 0; i < 5; ++i) {
        v += a * noise(p);
        p = rot * p * 2.0 + vec2(100.0);
        a *= 0.5;
    }
    return v;
}

void main()
{
    vec2 uv = gl_FragCoord.xy / iResolution.xy;
    vec2 p = (gl_FragCoord.xy - 0.5 * iResolution.xy) / iResolution.y;

    // Mouse parallax offset (smoothly follows cursor movement)
    vec2 mouseOffset = (iMouse - 0.5 * iResolution.xy) / iResolution.y;
    p -= mouseOffset * 0.16;

    // Deep midnight black background
    vec3 centerColor = vec3(0.045, 0.048, 0.058);
    vec3 edgeColor   = vec3(0.012, 0.013, 0.016);

    // Smooth soft radial gradient following the cursor
    float dist = length(p);
    float vignette = smoothstep(1.3, 0.1, dist);

    // Subtle dark wave smoke with cursor parallax
    float t = iTime * 0.08;
    vec2 q = vec2(fbm(p * 1.5 + t * 0.3), fbm(p * 1.5 + vec2(3.2, 1.1) + t * 0.25));
    float wave = fbm(p * 2.0 + q * 1.2 + t * 0.2);

    vec3 col = mix(edgeColor, centerColor, vignette);
    col += vec3(0.020, 0.022, 0.028) * pow(wave, 1.8) * vignette;

    // Subtle ambient tint
    col += clientColor * 0.008 * vignette;

    fragColor = vec4(col, 1.0);
}
