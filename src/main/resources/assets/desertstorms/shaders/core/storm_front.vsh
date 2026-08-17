#version 150

in vec3 Position;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 vUv;
out float vDepth;

void main() {
    vUv = UV0;

    vec4 viewPos =
        ModelViewMat
        * vec4(
            Position,
            1.0
        );

    vDepth =
        max(
            0.0,
            -viewPos.z
        );

    gl_Position =
        ProjMat
        * viewPos;
}
