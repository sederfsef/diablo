#version 120

varying vec3 vWorldDir;

void main() {
    gl_TexCoord[0] = gl_MultiTexCoord0;
    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;
    vec4 worldPos = gl_ModelViewMatrixInverse * (gl_ModelViewMatrix * gl_Vertex);
    vWorldDir = worldPos.xyz;
}
