#version 150

in vec3 Position;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 CameraPos;

out vec3 vWorldPos;
out float vCameraDistance;

void main() {
    vWorldPos = Position + CameraPos;
    vCameraDistance = length(Position);
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
