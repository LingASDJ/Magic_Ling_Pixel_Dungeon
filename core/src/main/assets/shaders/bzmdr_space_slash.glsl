uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;

float ssHash(float n) {
  return fract(sin(n * 12.9898) * 43758.5453);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 size = max(uSize, vec2(1.0));
  float minDim = max(min(size.x, size.y), 1.0);
  vec2 q = (local - size * 0.5) / minDim;

  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.88, 1.0, t));
  float open = smoothstep(0.30, 0.72, t) * (1.0 - smoothstep(0.84, 1.0, t));

  vec3 acc = vec3(0.0);
  float alpha = 0.0;

  for (int i = 0; i < 14; i += 1) {
    float fi = float(i);
    float h1 = ssHash(fi + 1.7);
    float h2 = ssHash(fi + 9.3);
    float h3 = ssHash(fi + 23.1);

    // 14 道不同角度、不同中心的斩击线
    float ang = -1.35 + 2.70 * h1;
    vec2 dir = vec2(cos(ang), sin(ang));
    vec2 nrm = vec2(-dir.y, dir.x);
    float off = (h2 - 0.5) * 0.62;
    float d = dot(q, nrm) - off;
    float along = dot(q, dir);

    float segLen = 0.38 + 0.42 * h3;
    float seg = 1.0 - smoothstep(segLen * 0.72, segLen, abs(along));

    // 斩击依次亮起
    float start = 0.035 + fi * 0.022;
    float show = smoothstep(start, start + 0.05, t);

    // 冷白刀芯 + 紫色外发光
    float wc = 0.0024 + 0.0014 * h1;
    float core = exp(-(d * d) / (wc * wc));
    float gw = 0.017 + 0.018 * h2;
    float glow = exp(-(d * d) / (gw * gw));

    // 沿刀线撕开的空间裂隙：黑紫色核心 + 冷白/紫色边缘
    float rw = 0.0015 + 0.0065 * open * (0.55 + 0.45 * h1);
    float ew = 0.0040 + 0.0090 * open;
    float rift = exp(-(d * d) / (rw * rw));
    float edge = exp(-((abs(d) - rw) * (abs(d) - rw)) / (ew * ew));

    float slashA = clamp((core * 1.15 + glow * 0.35) * show * seg, 0.0, 1.0) * fade;
    float darkA = clamp(rift * open * 0.85 * seg, 0.0, 1.0) * fade;
    float edgeA = clamp(edge * open * 0.80 * seg, 0.0, 1.0) * fade;

    vec3 darkCol = vec3(0.015, 0.0, 0.035);
    vec3 glowCol = vec3(0.48, 0.22, 0.95);
    vec3 coreCol = vec3(0.74, 0.88, 1.0);
    vec3 slashCol = mix(glowCol, coreCol, clamp(core * 1.4, 0.0, 1.0));

    acc += darkCol * darkA;
    alpha += darkA;

    acc += slashCol * slashA;
    alpha += slashA;

    acc += mix(glowCol, coreCol, 0.55) * edgeA;
    alpha += edgeA;
  }

  // 冷紫暗角
  float vig = smoothstep(0.42, 0.95, length(q)) * 0.06;
  acc += vec3(0.14, 0.04, 0.26) * vig;
  alpha += vig;

  alpha = clamp(alpha, 0.0, 1.0);
  if (alpha < 0.004) return vec4(0.0);
  vec3 col = acc / max(alpha, 0.001);
  return vec4(clamp(col, 0.0, 1.0), alpha);
}
