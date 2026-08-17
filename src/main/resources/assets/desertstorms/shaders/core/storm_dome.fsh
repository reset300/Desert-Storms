#version 150

uniform float Time;
uniform vec2 Wind;
uniform float Phase;
uniform float Proximity;
uniform float Gust;
uniform vec3 CameraPos;

in vec3 vLocalPos;
in vec3 vDirection;

out vec4 fragColor;

float hash31(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

float noise3(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);

    float a = hash31(i);
    float b = hash31(i + vec3(1.0, 0.0, 0.0));
    float c = hash31(i + vec3(0.0, 1.0, 0.0));
    float d = hash31(i + vec3(1.0, 1.0, 0.0));
    float e = hash31(i + vec3(0.0, 0.0, 1.0));
    float f1 = hash31(i + vec3(1.0, 0.0, 1.0));
    float g = hash31(i + vec3(0.0, 1.0, 1.0));
    float h = hash31(i + vec3(1.0, 1.0, 1.0));

    float x00 = mix(a, b, f.x);
    float x10 = mix(c, d, f.x);
    float x01 = mix(e, f1, f.x);
    float x11 = mix(g, h, f.x);

    return mix(
        mix(x00, x10, f.y),
        mix(x01, x11, f.y),
        f.z
    );
}

float fbm3(vec3 p) {
    float n = 0.0;
    float a = 0.5;

    for (int i = 0; i < 3; i++) {
        n += noise3(p) * a;
        p = p * 2.02 + vec3(13.1, 7.7, 19.3);
        a *= 0.5;
    }

    return n;
}

void main() {
    vec3 dir = normalize(vDirection);

    vec2 wind = Wind;
    float windLen = length(wind);

    if (windLen < 0.001) {
        wind = vec2(1.0, 0.0);
    } else {
        wind /= windLen;
    }

    float phaseT =
            clamp(
                    (Phase - 1.0) / 4.0,
                    0.0,
                    1.0
            );

    vec3 worldSample =
            CameraPos
                    + dir * 62.0
                    - vec3(wind.x, 0.02, wind.y)
                    * Time
                    * (
                    mix(2.0, 8.0, phaseT)
                            + Gust * 7.0
            );

    float cloud =
            fbm3(
                    worldSample
                            * vec3(
                            0.025,
                            0.034,
                            0.025
                    )
            );

    float detail =
            noise3(
                    worldSample
                            * vec3(
                            0.090,
                            0.055,
                            0.090
                    )
                    + vec3(
                            wind.x,
                            0.0,
                            wind.y
                    )
                    * Time
                    * 0.25
            );

    float horizon =
            1.0
                    - clamp(
                    abs(dir.y),
                    0.0,
                    1.0
            );

    float body =
            smoothstep(
                    0.34,
                    0.76,
                    cloud
            );

    float bands =
            smoothstep(
                    0.72,
                    0.94,
                    detail
            )
                    * horizon
                    * (
                    0.25
                            + Gust * 0.75
            );

    vec3 phaseOneSky =
            vec3(
                    0.42,
                    0.35,
                    0.28
            );

    vec3 phaseFiveSky =
            vec3(
                    0.20,
                    0.135,
                    0.078
            );

    vec3 color =
            mix(
                    phaseOneSky,
                    phaseFiveSky,
                    phaseT
            );

    color =
            mix(
                    color,
                    vec3(
                            0.49,
                            0.31,
                            0.14
                    ),
                    horizon * 0.48
            );

    color *=
            1.0
                    - body
                    * mix(
                    0.08,
                    0.24,
                    phaseT
            );

    color *=
            1.0
                    - bands
                    * 0.16;

    color *=
            1.0
                    - Gust
                    * mix(
                    0.05,
                    0.17,
                    phaseT
            );

    float alpha =
            mix(
                    0.28,
                    0.42,
                    phaseT
            )
                    + body
                    * mix(
                    0.07,
                    0.16,
                    phaseT
            )
                    + horizon
                    * mix(
                    0.07,
                    0.14,
                    phaseT
            )
                    + bands
                    * 0.07;

    alpha *= Proximity;

    alpha =
            clamp(
                    alpha,
                    0.0,
                    0.66
            );

    fragColor =
            vec4(
                    color,
                    alpha
            );
}
