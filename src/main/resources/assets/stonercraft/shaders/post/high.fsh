#version 330
#extension GL_ARB_separate_shader_objects : require

// StonerCraft strain effects in one pass. Strength: x mellow, y couch-lock, z rush, w trip (0..1,
// already scaled by level, fade and the Distortion Effects slider). Nirvana is scaled the same way;
// Trail is how much of the previous frame stays (frame-rate independent, computed in Java).
// Everything moves slowly, nothing flashes.

uniform sampler2D InSampler;
uniform sampler2D PreviousSampler;

layout(location = 0) in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform HighConfig {
    vec4 Strength;
    float Nirvana;
    float Trail;
    float Time;
};

layout(location = 0) out vec4 fragColor;

const vec3 LUMA = vec3(0.299, 0.587, 0.114);
const float TAU = 6.2831853;

// Nirvana tuning: kaleidoscope segments and rotation (radians per second), colour field speed
const float KALEIDO_SEGMENTS = 6.0;
const float KALEIDO_SPIN = 0.03;
const float KALEIDO_MIX = 0.5;
const float FLOW_HUE = 1.2;
const float FLOW_TINT = 0.25;

// Rotates a color around the gray axis
vec3 hueShift(vec3 color, float angle) {
    const vec3 k = vec3(0.57735);
    float c = cos(angle);
    return color * c + cross(k, color) * sin(angle) + k * dot(k, color) * (1.0 - c);
}

vec3 adjustSaturation(vec3 color, float amount) {
    return mix(vec3(dot(color, LUMA)), color, amount);
}

// Mirrors the screen around its centre into slowly turning wedges
vec2 kaleidoscope(vec2 centered) {
    vec2 aspect = vec2(OutSize.x / OutSize.y, 1.0);
    vec2 p = centered * aspect;
    float segment = TAU / KALEIDO_SEGMENTS;
    float angle = mod(atan(p.y, p.x) + Time * KALEIDO_SPIN, segment);
    angle = abs(angle - segment * 0.5);
    vec2 folded = vec2(cos(angle), sin(angle)) * length(p);
    return clamp(folded / aspect + 0.5, 0.0, 1.0);
}

void main() {
    float mellow = Strength.x;
    float couchLock = Strength.y;
    float rush = Strength.z;
    float trip = Strength.w;
    float nirvana = Nirvana;

    vec2 centered = texCoord - 0.5;
    float edge = dot(centered, centered) * 2.0; // 0 in the middle, 1 in the corners

    // Trip: the world breathes in slow waves; Nirvana breathes softer and slower
    vec2 uv = texCoord + trip * 0.006 * vec2(
        sin(texCoord.y * 9.0 + Time * 1.3),
        cos(texCoord.x * 7.0 + Time * 1.1));
    uv += nirvana * 0.004 * vec2(
        sin(texCoord.y * 6.0 + Time * 0.7),
        cos(texCoord.x * 5.0 + Time * 0.6));
    vec2 split = centered * trip * 0.012;
    vec3 color = vec3(
        texture(InSampler, uv + split).r,
        texture(InSampler, uv).g,
        texture(InSampler, uv - split).b);

    // Mellow: soft focus that grows toward the edges
    float blur = mellow * smoothstep(0.1, 1.0, edge);
    if (blur > 0.001) {
        vec2 offset = 4.0 * blur / InSize;
        vec3 sum = vec3(0.0);
        for (int i = 0; i < 8; i++) {
            float angle = float(i) * TAU / 8.0;
            sum += texture(InSampler, uv + vec2(cos(angle), sin(angle)) * offset).rgb;
        }
        color = mix(color, sum / 8.0, min(blur * 1.5, 1.0));
    }

    // Nirvana: mirrored wedges only near the edges, the centre stays clear
    float kaleido = nirvana * KALEIDO_MIX * smoothstep(0.45, 1.0, edge);
    if (kaleido > 0.001) {
        color = mix(color, texture(InSampler, kaleidoscope(uv - 0.5)).rgb, kaleido);
    }

    // Mellow: warm golden grade
    color = mix(color, color * vec3(1.08, 1.0, 0.84) + vec3(0.03, 0.02, 0.0), mellow * 0.8);

    // Rush: vivid colors, a bit more contrast
    color = adjustSaturation(color, 1.0 + 0.6 * rush);
    color = (color - 0.5) * (1.0 + 0.12 * rush) + 0.5;

    // Trip: hues drift slowly and differ a little across the screen
    float hue = trip * (0.6 * sin(Time * 0.25) + 0.3 * sin(texCoord.x * 3.0 + texCoord.y * 2.0 + Time * 0.4));
    color = adjustSaturation(hueShift(color, hue), 1.0 + 0.3 * trip);

    // Nirvana: a slowly flowing colour field; the pastel tint keeps brightness, so nothing pulses
    if (nirvana > 0.001) {
        float flow = (sin(texCoord.x * 2.3 + Time * 0.17)
                + sin(texCoord.y * 1.9 - Time * 0.13)
                + sin((texCoord.x - texCoord.y) * 1.4 + Time * 0.09)) / 3.0;
        color = hueShift(color, nirvana * FLOW_HUE * flow);
        vec3 tint = 0.6 + 0.4 * cos(TAU * (flow * 0.5 + Time * 0.02 + vec3(0.0, 0.33, 0.67)));
        vec3 tinted = dot(color, LUMA) * tint / dot(tint, LUMA);
        color = adjustSaturation(mix(color, tinted, nirvana * FLOW_TINT), 1.0 + 0.25 * nirvana);
    }

    // Couch-lock: heavy eyelids slowly sinking and lifting, plus a dim vignette
    float lid = couchLock * (0.1 + 0.06 * (0.5 + 0.5 * sin(Time * 0.8)));
    float fromLid = min(texCoord.y, 1.0 - texCoord.y) - couchLock * 0.08 * (4.0 * centered.x * centered.x);
    float closed = 1.0 - smoothstep(lid, lid + 0.12, fromLid);
    color *= (1.0 - 0.85 * closed * step(0.001, couchLock));
    color *= 1.0 - couchLock * (0.1 + 0.35 * edge);

    color = clamp(color, 0.0, 1.0);

    // Nirvana: light trails from the previous output frame
    if (Trail > 0.001) {
        color = mix(color, texture(PreviousSampler, texCoord).rgb, Trail);
    }

    fragColor = vec4(color, 1.0);
}
