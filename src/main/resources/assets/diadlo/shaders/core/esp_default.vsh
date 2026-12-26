#version 150

layout(std140) uniform EspCompositeData {
    vec4 params1; // x: GameTime, y: timeMult, zw: ScreenSize
    vec4 color1;  // rgba
    vec4 color2;  // rgba
    vec4 params2; // x: noAlphaMode, y: colorMode, z: glowQuality, w: glowRadius
    vec4 params3; // x: glowAlphaMult, y: glowThinOutline, z: fillAlphaMult, w: colorRadius
    vec4 params4; // x: centred, y: saturation, z: brightness, w: unused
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
    oneTexel = 1.0 / max(params1.zw, vec2(1.0));
}
