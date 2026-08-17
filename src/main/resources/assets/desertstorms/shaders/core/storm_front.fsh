#version 150

uniform float Phase;
uniform float Distance;
uniform float Flash;
uniform float StormStrength;

in vec2 vUv;
in float vDepth;

out vec4 fragColor;

float hash21(vec2 p) {
    p =
        fract(
            p
            * vec2(
                123.34,
                456.21
            )
        );

    p +=
        dot(
            p,
            p + 34.45
        );

    return fract(
        p.x * p.y
    );
}

float noise2(vec2 p) {
    vec2 i =
        floor(p);

    vec2 f =
        fract(p);

    f =
        f * f
        * (
        3.0 - 2.0 * f
    );

    float a =
        hash21(i);

    float b =
        hash21(
            i
            + vec2(
                1.0,
                0.0
            )
        );

    float c =
        hash21(
            i
            + vec2(
                0.0,
                1.0
            )
        );

    float d =
        hash21(
            i
            + vec2(
                1.0,
                1.0
            )
        );

    return mix(
        mix(
            a,
            b,
            f.x
        ),
        mix(
            c,
            d,
            f.x
        ),
        f.y
    );
}

float fbm(vec2 p) {
    float value =
        0.0;

    float amplitude =
        0.5;

    for (
        int i = 0;
        i < 3;
        i++
    ) {
        value +=
            noise2(p)
            * amplitude;

        p =
            p * 2.03
            + vec2(
                8.1,
                13.7
            );

        amplitude *=
            0.5;
    }

    return value;
}

void main() {
    float phaseT =
        clamp(
            (Phase - 1.0) / 4.0,
            0.0,
            1.0
        );

    vec2 p =
        vUv * 2.0 - 1.0;

    p.x *=
        0.90;

    float radial =
        length(p);

    float edgeNoise =
        fbm(
            vUv
            * vec2(
                3.8,
                3.2
            )
            + vec2(
                11.7,
                4.3
            )
        );

    float shapeRadius =
        0.78
                + (
                edgeNoise - 0.5
        ) * 0.26;

    float softBlob =
        1.0
                - smoothstep(
                shapeRadius - 0.20,
                shapeRadius + 0.12,
                radial
        );

    float inner =
        fbm(
            vUv
            * vec2(
                6.4,
                5.2
            )
            + vec2(
                2.8,
                17.1
            )
        );

    float dense =
        smoothstep(
            0.30,
            0.82,
            inner
        );

    float wisps =
        noise2(
            vUv
            * vec2(
                11.0,
                6.5
            )
            + vec2(
                23.4,
                7.9
            )
        );

    wisps =
        smoothstep(
            0.58,
            0.90,
            wisps
        );

    float distanceFade =
        1.0
                - smoothstep(
                max(
                    96.0,
                    Distance * 0.62
                ),
                max(
                    128.0,
                    Distance * 0.98
                ),
                vDepth
        );

    float alpha =
        softBlob
        * (
        0.18
                + phaseT * 0.13
                + dense
                * (
                0.16
                        + phaseT * 0.18
                )
                + wisps
                * (
                0.05
                        + phaseT * 0.08
                )
        );

    alpha *=
        distanceFade;

    vec3 dark =
        mix(
            vec3(
                0.42,
                0.28,
                0.13
            ),
            vec3(
                0.17,
                0.082,
                0.028
            ),
            phaseT
        );

    vec3 light =
        mix(
            vec3(
                0.65,
                0.45,
                0.20
            ),
            vec3(
                0.44,
                0.26,
                0.085
            ),
            phaseT
        );

    vec3 color =
        mix(
            dark,
            light,
            dense * 0.52
                    + wisps * 0.18
        );

    float flash =
        clamp(
            Flash,
            0.0,
            1.0
        )
        * (
        0.20
                + dense * 0.80
        );

    color =
        mix(
            color,
            vec3(
                0.95,
                0.95,
                0.93
            ),
            flash * 0.42
        );

    alpha =
        clamp(
            alpha
                    + flash * 0.10,
            0.0,
            0.72
        );

    if (alpha < 0.008) {
        discard;
    }

    alpha *= clamp(StormStrength, 0.0, 1.0);

    fragColor =
        vec4(
            color,
            alpha
        );
}
