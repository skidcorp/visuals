#version 120

uniform sampler2D image;
uniform sampler2D lightmap;
uniform int first;
uniform int second;
uniform int blending;
uniform float strength;
uniform float time;
uniform float scale;
uniform vec2 screen;
uniform vec3 colorA;
uniform vec3 colorB;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(41.3, 289.1))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 cell = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(cell), hash(cell + vec2(1.0, 0.0)), f.x),
               mix(hash(cell + vec2(0.0, 1.0)), hash(cell + vec2(1.0, 1.0)), f.x), f.y);
}

float clouds(vec2 p) {
    float sum = 0.0;
    float weight = 0.5;
    for (int i = 0; i < 4; i++) {
        sum += noise(p) * weight;
        p = p * 2.03 + 17.0;
        weight *= 0.5;
    }
    return sum;
}

vec3 rainbow(float t) {
    return clamp(abs(fract(t + vec3(0.0, 0.667, 0.333)) * 6.0 - 3.0) - 1.0, 0.0, 1.0);
}

// Color and opacity of one effect
vec4 effect(int kind, vec3 base, vec2 p) {
    if (kind == 0) return vec4(colorA, 1.0);
    if (kind == 1) return vec4(mix(colorA, colorB, 0.5 + 0.5 * sin((p.x + p.y) * 3.0 + time)), 1.0);
    if (kind == 2) return vec4(rainbow((p.x + p.y) * 0.4 + time * 0.2), 1.0);
    if (kind == 3) {
        vec2 q = p * 2.0;
        for (int i = 1; i < 4; i++) q += vec2(sin(q.y * 1.7 + time), cos(q.x * 1.5 - time * 0.8)) / float(i);
        return vec4(mix(colorA, colorB, 0.5 + 0.5 * sin(q.x + q.y)), 1.0);
    }
    if (kind == 4) {
        float drift = clouds(p * 3.0 - vec2(0.0, time * 0.5));
        float smoke = smoothstep(0.25, 0.75, clouds(p * 3.0 + drift * 2.0 - vec2(0.0, time * 0.3)));
        return vec4(mix(colorB * 0.35, colorA, smoke), 1.0);
    }
    if (kind == 5) return vec4(mix(colorA, colorB, smoothstep(0.45, 0.55, abs(fract((p.x + p.y) * 3.0 - time * 0.4) * 2.0 - 1.0))), 1.0);
    if (kind == 6) return vec4(mix(base, colorA, 0.35), 0.35);
    if (kind == 7) return vec4(1.0 - base, 1.0);

    // Snow: one flake per cell, in three layers
    float flakes = 0.0;
    for (int i = 0; i < 3; i++) {
        vec2 q = p * (8.0 + float(i) * 5.0) + vec2(float(i) * 3.7 + sin(time + float(i)) * 0.3, time * (1.5 - float(i) * 0.3));
        vec2 center = 0.3 + 0.4 * vec2(hash(floor(q)), hash(floor(q) + 9.0));
        flakes += smoothstep(0.18, 0.05, length(fract(q) - center));
    }
    return vec4(mix(colorA * 0.6, vec3(1.0), clamp(flakes, 0.0, 1.0)), 1.0);
}

vec3 combine(vec3 a, vec3 b) {
    if (blending == 0) return mix(a, b, 0.5);
    if (blending == 1) return min(a + b, 1.0);
    if (blending == 2) return a * b;
    return 1.0 - (1.0 - a) * (1.0 - b);
}

void main() {
    vec4 texel = texture2D(image, gl_TexCoord[0].st);
    vec2 p = gl_FragCoord.xy / screen.y * 2.0 / scale;

    vec4 paint = effect(first, texel.rgb, p);
    if (second >= 0) {
        vec4 over = effect(second, texel.rgb, p);
        paint = vec4(combine(paint.rgb, over.rgb), min(paint.a, over.a));
    }

    // Black stays black. That keeps some of the item's detail, and the enchantment glint is drawn
    // in a second additive pass, where the dark parts of its texture must stay invisible.
    float brightness = dot(texel.rgb, vec3(0.299, 0.587, 0.114));
    if (first != 7) paint.rgb *= sqrt(brightness) * 0.8 + min(brightness * 4.0, 1.0) * 0.2;

    vec3 light = texture2D(lightmap, gl_TexCoord[1].st).rgb;
    gl_FragColor = vec4(mix(texel.rgb, paint.rgb, strength) * gl_Color.rgb * light, texel.a * gl_Color.a * mix(1.0, paint.a, strength));
}
