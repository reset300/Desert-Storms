#version 150

uniform float Flash;

in vec2 vUv;

out vec4 fragColor;

void main() {
    float strength =
        clamp(
            Flash,
            0.0,
            1.0
        );

    float edge =
        smoothstep(
            0.0,
            0.12,
            vUv.x
        )
        * smoothstep(
            0.0,
            0.12,
            1.0 - vUv.x
        )
        * smoothstep(
            0.0,
            0.12,
            vUv.y
        )
        * smoothstep(
            0.0,
            0.12,
            1.0 - vUv.y
        );

    float alpha =
        strength
        * mix(
            0.94,
            1.0,
            edge
        );

    fragColor =
        vec4(
            1.0,
            1.0,
            1.0,
            alpha
        );
}
