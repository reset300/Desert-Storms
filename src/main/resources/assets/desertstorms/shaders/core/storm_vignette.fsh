#version 150

uniform vec2 ScreenSize;
uniform vec2 Wind;
uniform float Time;
uniform float Phase;
uniform float Proximity;
uniform float Gust;

in vec2 vUv;

out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 34.45);
    return fract(p.x * p.y);
}

float noise2(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);

    f =
        f * f
        * (3.0 - 2.0 * f);

    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));

    return mix(
        mix(a, b, f.x),
        mix(c, d, f.x),
        f.y
    );
}

void main() {
    float phaseT =
        clamp(
            (Phase - 1.0) / 4.0,
            0.0,
            1.0
        );

    float aspect =
        ScreenSize.x
        / max(ScreenSize.y, 1.0);

    vec2 centered =
        vUv * 2.0 - 1.0;

    centered.x *= aspect;

    float radial =
        length(centered);

    float edge =
        max(
            abs(centered.x) / max(aspect, 0.001),
            abs(centered.y)
        );

    float vignetteStart =
        mix(
            0.80,
            0.56,
            phaseT
        );

    float vignetteEnd =
        mix(
            1.34,
            1.08,
            phaseT
        );

    float vignette =
        smoothstep(
            vignetteStart,
            vignetteEnd,
            radial
        );

    float corner =
        smoothstep(
            0.86,
            1.36,
            radial
        );

    float edgeSoft =
        smoothstep(
            mix(0.83, 0.70, phaseT),
            1.0,
            edge
        );

    vec2 wind =
        Wind;

    float windLength =
        length(wind);

    if (windLength < 0.001) {
        wind = vec2(1.0, 0.0);
    } else {
        wind /= windLength;
    }

    vec2 tangent =
        vec2(
            -wind.y,
            wind.x
        );

    vec2 pixel =
        vUv * ScreenSize;

    float along =
        dot(
            pixel / 42.0,
            wind
        );

    float across =
        dot(
            pixel / 42.0,
            tangent
        );

    float gustBand =
        noise2(
            vec2(
                across * 0.20,
                along * 0.045
                    - Time
                    * (
                    1.8
                    + Gust * 5.0
                    )
            )
        );

    gustBand =
        smoothstep(
            0.76,
            0.94,
            gustBand
        )
        * Gust
        * (
            0.25
            + phaseT * 0.75
        );

    float fineGrain =
        hash21(
            floor(
                pixel
                + vec2(
                    Time * 37.0,
                    -Time * 23.0
                )
            )
        );

    fineGrain =
        (fineGrain - 0.5)
        * (
            0.018
            + phaseT * 0.022
        )
        * Proximity;

    float dustVeil =
        noise2(
            vUv
            * vec2(
                5.7,
                4.1
            )
            + vec2(
                Time * 0.024,
                -Time * 0.011
            )
        );

    dustVeil =
        smoothstep(
            0.38,
            0.82,
            dustVeil
        );

    float breathing =
        0.5
        + 0.5
        * sin(
            Time * 0.42
            + dustVeil * 2.4
        );

    float baseTint =
        (
            0.010
            + phaseT * 0.022
        )
        * Proximity;

    float vignetteAlpha =
        vignette
        * (
            0.12
            + phaseT * 0.34
            + Gust * 0.08
        )
        * Proximity;

    vignetteAlpha +=
        corner
        * (
            0.04
            + phaseT * 0.18
        )
        * Proximity;

    vignetteAlpha +=
        edgeSoft
        * (
            0.02
            + phaseT * 0.09
        )
        * Proximity;

    float movingDust =
        gustBand
        * (
            0.035
            + phaseT * 0.055
        )
        * Proximity;

    float atmosphericPulse =
        dustVeil
        * breathing
        * (
            0.008
            + phaseT * 0.020
        )
        * Proximity;

    float alpha =
        baseTint
        + vignetteAlpha
        + movingDust
        + atmosphericPulse
        + abs(fineGrain);

    alpha =
        clamp(
            alpha,
            0.0,
            0.80
        );

    vec3 darkBrown =
        mix(
            vec3(
                0.105,
                0.058,
                0.027
            ),
            vec3(
                0.070,
                0.036,
                0.016
            ),
            phaseT
        );

    vec3 dustBrown =
        mix(
            vec3(
                0.30,
                0.17,
                0.075
            ),
            vec3(
                0.20,
                0.105,
                0.040
            ),
            phaseT
        );

    vec3 color =
        mix(
            darkBrown,
            dustBrown,
            clamp(
                movingDust * 4.0
                + atmosphericPulse * 8.0
                + max(fineGrain, 0.0) * 2.0,
                0.0,
                1.0
            )
        );

    fragColor =
        vec4(
            color,
            alpha
        );
}
