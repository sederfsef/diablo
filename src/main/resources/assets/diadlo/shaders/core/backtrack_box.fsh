#version 150
#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec4 vertexColor;
in vec2 trailUv;
out vec4 fragColor;
void main() {
    vec2 inset = min(trailUv, 1.0 - trailUv);
    float edge = min(inset.x, inset.y);
    float halfWidth = max(0.08, fwidth(edge));
    float rim = 1.0 - smoothstep(0.08 - halfWidth, 0.08 + halfWidth, edge);
    vec3 rgb = mix(vertexColor.rgb, vec3(1.0), 0.35 * rim * rim);
    vec4 color = vec4(rgb, vertexColor.a * (0.28 + 0.72 * rim)) * ColorModulator;
    if (color.a < 0.003) discard;
    color.a *= 1.0 - total_fog_value(sphericalVertexDistance, cylindricalVertexDistance,
            FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd);
    fragColor = color;
}
