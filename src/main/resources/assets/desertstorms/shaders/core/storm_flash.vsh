#version 150

in vec3 Position;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec2 ScreenSize;

out vec2 vUv;

void main() {
    vUv =
        Position.xy
        / ScreenSize;

    gl_Position =
        ProjMat
        * ModelViewMat
        * vec4(
            Position,
            1.0
        );
}
