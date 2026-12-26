#version 150

layout(std140) uniform HandsData {
    vec4 resolution;    // x: width, y: height, z: time, w: speed
    vec4 color1;        // rgb: color1, a: alpha
    vec4 color2;        // rgb: color2, a: fill
    vec4 settings;      // x: scale, y: outline, z: glow, w: isPretty (1.0 or 0.0)
    vec4 trailSettings; // x: trailIntensity, y: autoColor (1.0 or 0.0), z: saturation, w: outlineOnly
};

out vec2 texCoord;
out vec2 texelSize;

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
    texelSize = 1.0 / max(resolution.xy, vec2(1.0));
}
