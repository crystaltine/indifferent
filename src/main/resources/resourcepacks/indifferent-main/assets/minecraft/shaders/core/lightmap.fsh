#version 150 core

uniform int UseBrightLightmap;
uniform vec3 SkyLightColor;
uniform float NightVisionFactor;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    fragColor = vec4(1.0, 1.0, 1.0, 1.0);
}