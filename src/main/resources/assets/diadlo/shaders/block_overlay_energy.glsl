#version 120

varying vec3 vWorldDir;

uniform vec4 u_Color;
uniform float u_Scale;
uniform float u_Time;
uniform float u_Alpha;

#define TAU 6.28318530718
#define PI 3.14159265

void main() {
    vec3 ray = normalize(vWorldDir);
    vec2 uv = vec2(atan(ray.x, ray.z) / TAU, asin(clamp(ray.y, -1.0, 1.0)) / PI) * u_Scale * 5.0;

    float t = u_Time * 1.5;
    float d = length(uv);
    float angle = atan(uv.y, uv.x);

    float pulse = sin(uv.x * 8.0 + t) * cos(uv.y * 8.0 - t * 0.7);
    float ring = sin(d * 12.0 - t * 2.0 + sin(angle * 4.0));
    float energy = pow(abs(pulse * ring), 0.6);

    vec3 col = u_Color.rgb * (0.8 + energy * 0.8) + vec3(energy * 0.35);
    gl_FragColor = vec4(col, u_Alpha * clamp(0.3 + energy * 0.7, 0.0, 1.0));
}
