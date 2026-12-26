#version 150

layout(std140) uniform GlowHData {
    vec4 params;     // x: noAlphaMode, y: glowQuality, z: glowRadius, w: unused
    vec4 screenSize; // xy: resolution, zw: unused
};

out vec2 texCoord;
out vec2 oneTexel;

void main() {
    vec2 positions[6] = vec2[](
        vec2(-1.0, -1.0),
        vec2( 1.0, -1.0),
        vec2( 1.0,  1.0),
        vec2(-1.0, -1.0),
        vec2( 1.0,  1.0),
        vec2(-1.0,  1.0)
    );

    vec2 uvs[6] = vec2[](
        vec2(0.0, 0.0),
        vec2(1.0, 0.0),
        vec2(1.0, 1.0),
        vec2(0.0, 0.0),
        vec2(1.0, 1.0),
        vec2(0.0, 1.0)
    );

    gl_Position = vec4(positions[gl_VertexID], 0.0, 1.0);
    texCoord = uvs[gl_VertexID];
    oneTexel = 1.0 / max(screenSize.xy, vec2(1.0));
}
