#version 330

layout(std140) uniform ZenRect {
    vec4 HalfSize;
    vec4 Radii;
    vec4 Color1;
    vec4 Color2;
    vec4 Params;
} zen;

in vec2 uv;
out vec4 fragColor;

void main() {
    vec2 halfSize = zen.HalfSize.xy;
    vec2 p = (uv - 0.5) * 2.0 * halfSize;
    float stroke = zen.Params.x;
    float gradient = zen.Params.y;

    float r;
    if (p.x < 0.0) {
        r = (p.y < 0.0) ? zen.Radii.x : zen.Radii.w;
    } else {
        r = (p.y < 0.0) ? zen.Radii.y : zen.Radii.z;
    }

    vec2 q = abs(p) - halfSize + r;
    float d = length(max(q, vec2(0.0))) + min(max(q.x, q.y), 0.0) - r;

    float alpha;
    if (stroke > 0.0) {
        float halfStroke = stroke * 0.5;
        alpha = 1.0 - smoothstep(halfStroke - 0.5, halfStroke + 0.5, abs(d));
    } else {
        alpha = 1.0 - smoothstep(-0.5, 0.5, d);
    }

    vec4 col;
    if (gradient > 0.5) {
        float t = clamp((p.y + halfSize.y) / max(2.0 * halfSize.y, 0.0001), 0.0, 1.0);
        col = mix(zen.Color1, zen.Color2, t);
    } else {
        col = zen.Color1;
    }

    fragColor = vec4(col.rgb, col.a * alpha);
}