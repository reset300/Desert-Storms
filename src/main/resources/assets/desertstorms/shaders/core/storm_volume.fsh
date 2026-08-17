#version 150

uniform vec3 CameraPos;
uniform vec2 Wind;
uniform float Time;
uniform float Density;
uniform float Opacity;
uniform float VisibilityRadius;
uniform float ParticleScale;
uniform float WindSpeed;
uniform float Phase;
uniform float Shelter;

in vec3 vWorldPos;
in float vCameraDistance;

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
    float n000 = hash31(i + vec3(0.0, 0.0, 0.0));
    float n100 = hash31(i + vec3(1.0, 0.0, 0.0));
    float n010 = hash31(i + vec3(0.0, 1.0, 0.0));
    float n110 = hash31(i + vec3(1.0, 1.0, 0.0));
    float n001 = hash31(i + vec3(0.0, 0.0, 1.0));
    float n101 = hash31(i + vec3(1.0, 0.0, 1.0));
    float n011 = hash31(i + vec3(0.0, 1.0, 1.0));
    float n111 = hash31(i + vec3(1.0, 1.0, 1.0));
    float nx00 = mix(n000, n100, f.x);
    float nx10 = mix(n010, n110, f.x);
    float nx01 = mix(n001, n101, f.x);
    float nx11 = mix(n011, n111, f.x);
    float nxy0 = mix(nx00, nx10, f.y);
    float nxy1 = mix(nx01, nx11, f.y);
    return mix(nxy0, nxy1, f.z);
}

float fbm(vec3 p) {
    float sum = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        sum += noise3(p) * amp;
        p = p * 2.03 + vec3(17.1, 9.2, 13.7);
        amp *= 0.5;
    }
    return sum;
}

float dustParticles(vec3 p, vec2 wind) {
    vec2 tangent = vec2(-wind.y, wind.x);
    float along = dot(p.xz, wind);
    float across = dot(p.xz, tangent);
    vec3 q = vec3(across * 0.22, p.y * 0.30, along * 0.045 - Time * (3.5 + Phase));
    float grain = noise3(q * ParticleScale * 2.4);
    return smoothstep(0.75, 0.96, grain);
}

void main() {
    vec2 wind = Wind;
    float windLength = length(wind);
    wind = windLength < 0.001 ? vec2(1.0, 0.0) : wind / windLength;

    vec3 flow = vec3(wind.x, 0.05, wind.y) * Time * (8.0 + 80.0 * WindSpeed);
    vec3 p = vWorldPos * vec3(0.035, 0.055, 0.035) - flow;
    float warpA = fbm(p * 0.65 + vec3(0.0, Time * 0.015, 0.0));
    float warpB = fbm(p * 1.15 + vec3(19.7, 3.1, -11.4));
    vec3 warped = p + vec3(warpA - 0.5, warpB - 0.5, warpA - warpB) * 2.4;

    float cloud = fbm(warped);
    float detail = noise3(warped * 3.3 + flow * 0.03);
    float grains = dustParticles(vWorldPos, wind);
    float phaseMix = clamp((Phase - 1.0) / 4.0, 0.0, 1.0);

    float shape = smoothstep(0.12 - phaseMix * 0.05, 0.78, cloud);
    shape = max(shape, 0.10 + detail * 0.11);
    shape *= 0.78 + detail * 0.42;
    shape += grains * mix(0.08, 0.26, phaseMix);

    float nearClear = mix(2.0, 0.8, phaseMix);
    float visibility = smoothstep(nearClear, max(4.0, VisibilityRadius), vCameraDistance);
    visibility = max(visibility, smoothstep(1.0, 6.0, vCameraDistance) * 0.24);
    float indoorMask = mix(1.0, smoothstep(1.5, 8.0, vCameraDistance), clamp(Shelter, 0.0, 1.0));
    float farBoost = mix(0.85, 1.30, smoothstep(VisibilityRadius * 0.35, VisibilityRadius * 1.4, vCameraDistance));
    float alpha = shape * Density * Opacity * visibility * indoorMask * farBoost;
    alpha = clamp(alpha, 0.0, 0.88);

    if (alpha < 0.004) {
        discard;
    }

    vec3 lightDust = vec3(0.89, 0.69, 0.37);
    vec3 darkDust = vec3(0.34, 0.20, 0.09);
    float shade = clamp(cloud * 0.75 + detail * 0.25, 0.0, 1.0);
    vec3 color = mix(lightDust, darkDust, shade * mix(0.42, 0.82, phaseMix));
    color *= mix(1.06, 0.70, phaseMix);

    fragColor = vec4(color, alpha);
}
