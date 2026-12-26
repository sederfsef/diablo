#version 120

uniform sampler2D originalTexture;
uniform sampler2D trailTexture;
uniform vec4 trailColor;
uniform float fadeAmount;
uniform vec2 resolution;

void main() {
    vec4 srcColor = texture2D(originalTexture, gl_TexCoord[0].xy);
    vec2 screenCoord = gl_FragCoord.xy / resolution;
    vec4 trail = texture2D(trailTexture, screenCoord);
    
    // Если это рука (не прозрачный пиксель)
    if (srcColor.a > 0.01) {
        // Смешиваем руку с цветом trail
        vec4 coloredHand = mix(srcColor, trailColor, 0.3);
        gl_FragColor = coloredHand;
    } else {
        // Показываем затухающий trail
        trail.a *= (1.0 - fadeAmount);
        gl_FragColor = trail;
    }
}
