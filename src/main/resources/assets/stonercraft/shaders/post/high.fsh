#version 330
#extension GL_ARB_separate_shader_objects : require

// StonerCraft strain effects in one pass. Strength: x mellow, y couch-lock, z rush, w trip (0..1,
// already scaled by level, fade and the Distortion Effects slider). Everything moves slowly, nothing flashes.

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform HighConfig {
    vec4 Strength;
    float Time;
};

layout(location = 0) out vec4 fragColor;

const vec3 LUMA = vec3(0.299, 0.587, 0.114);
const float TAU = 6.2831853;

// Rotates a color around the gray axis
vec3 hueShift(vec3 color, float angle) {
    const vec3 k = vec3(0.57735);
    float c = cos(angle);
    return color * c + cross(k, color) * sin(angle) + k * dot(k, color) * (1.0 - c);
}

vec3 adjustSaturation(vec3 color, float amount) {
    return mix(vec3(dot(color, LUMA)), color, amount);
}

void main() {
    float mellow = Strength.x;
    float couchLock = Strength.y;
    float rush = Strength.z;
    float trip = Strength.w;

    vec2 centered = texCoord - 0.5;
    float edge = dot(centered, centered) * 2.0; // 0 in the middle, 1 in the corners

    // Trip: the world breathes in slow waves, colors split toward the edges
    vec2 uv = texCoord + trip * 0.006 * vec2(
        sin(texCoord.y * 9.0 + Time * 1.3),
        cos(texCoord.x * 7.0 + Time * 1.1));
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

    // Mellow: warm golden grade
    color = mix(color, color * vec3(1.08, 1.0, 0.84) + vec3(0.03, 0.02, 0.0), mellow * 0.8);

    // Rush: vivid colors, a bit more contrast
    color = adjustSaturation(color, 1.0 + 0.6 * rush);
    color = (color - 0.5) * (1.0 + 0.12 * rush) + 0.5;

    // Trip: hues drift slowly and differ a little across the screen
    float hue = trip * (0.6 * sin(Time * 0.25) + 0.3 * sin(texCoord.x * 3.0 + texCoord.y * 2.0 + Time * 0.4));
    color = adjustSaturation(hueShift(color, hue), 1.0 + 0.3 * trip);

    // Couch-lock: heavy eyelids slowly sinking and lifting, plus a dim vignette
    float lid = couchLock * (0.1 + 0.06 * (0.5 + 0.5 * sin(Time * 0.8)));
    float fromLid = min(texCoord.y, 1.0 - texCoord.y) - couchLock * 0.08 * (4.0 * centered.x * centered.x);
    float closed = 1.0 - smoothstep(lid, lid + 0.12, fromLid);
    color *= (1.0 - 0.85 * closed * step(0.001, couchLock));
    color *= 1.0 - couchLock * (0.1 + 0.35 * edge);

    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
