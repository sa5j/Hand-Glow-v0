#version 330

uniform sampler2D Mask;

layout(std140) uniform GlowInfo {
    vec4 GlowColor;   // rgb
    vec4 Params;      // x = radius px, y = intensity, zw = texel size
};

in vec2 texCoord;
out vec4 fragColor;

const int DIRS = 16;
const int RINGS = 6;
const float TAU = 6.2831853;

float m(vec2 uv) { return step(0.1, texture(Mask, uv).a); }

void main() {
    if (m(texCoord) > 0.5) { fragColor = vec4(0.0); return; }

    float R = Params.x;
    vec2 px = Params.zw;

    float rim = 0.0;
    for (int i = 0; i < 8; i++) {
        float a = float(i) * TAU / 8.0;
        vec2 d = vec2(cos(a), sin(a));
        rim = max(rim, m(texCoord + d * 1.0 * px));
        rim = max(rim, 0.6 * m(texCoord + d * 2.0 * px));
    }

    float acc = 0.0, wsum = 0.0;
    for (int r = 1; r <= RINGS; r++) {
        float t = float(r) / float(RINGS);
        float w = exp(-3.0 * t * t);
        for (int i = 0; i < DIRS; i++) {
            float a = (float(i) + 0.5 * float(r & 1)) * TAU / float(DIRS);
            acc += w * m(texCoord + vec2(cos(a), sin(a)) * t * R * px);
            wsum += w;
        }
    }
    float bloom = acc / wsum;

    float g = (rim * 1.25 + bloom * 1.6) * Params.y;
    fragColor = vec4(GlowColor.rgb * g, 1.0);
}
