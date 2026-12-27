uniform float uTime;

float sdSeg(vec2 p, vec2 a, vec2 b) {
  vec2 pa = p - a, ba = b - a;
  float h = clamp(dot(pa, ba) / max(dot(ba, ba), 1e-5), 0.0, 1.0);
  return length(pa - ba * h);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  // 六角冰晶雪花：6 重对称 + 羽状分枝 + 动态蓝白渐变
  vec2 p = vec2(uv.x * 2.0 - 1.0, 1.0 - uv.y * 2.0);
  float r = length(p);
  float a = atan(p.y, p.x);
  float sector = 3.14159265 / 3.0;
  float m = abs(mod(a, sector) - sector * 0.5);
  vec2 q = vec2(cos(m), sin(m)) * r;

  // 主臂
  float arm = smoothstep(0.034, 0.018, q.y) * smoothstep(0.96, 0.86, q.x) * step(0.0, q.x);

  // 羽状分枝
  float branches = 0.0;
  for (int i = 0; i < 6; i++) {
    float t = 0.20 + float(i) * 0.115;
    float len = 0.24 - float(i) * 0.025;
    vec2 a0 = vec2(t, 0.0);
    vec2 a1 = vec2(t + len * 0.55, len);
    branches = max(branches, smoothstep(0.024, 0.010, sdSeg(q, a0, a1)));

    vec2 a2 = vec2(t + len * 0.85, len * 0.65);
    vec2 a3 = vec2(t + len * 1.30, len * 0.95);
    branches = max(branches, smoothstep(0.016, 0.007, sdSeg(q, a2, a3)));

    vec2 a4 = vec2(t + len * 0.55, len);
    vec2 a5 = vec2(t + len * 0.35, len * 1.35);
    branches = max(branches, smoothstep(0.014, 0.006, sdSeg(q, a4, a5)));
  }

  float core = smoothstep(0.11, 0.055, r);
  float shape = max(max(arm, branches), core);

  // 基础形状色：淡蓝 -> 白
  vec3 base = mix(vec3(0.58, 0.76, 0.98), vec3(0.96, 0.99, 1.0), shape);

  // 动态蓝白渐变：随时间在蓝/白之间流动
  float flow = 0.5 + 0.5 * sin(uTime * 4.0 + r * 8.0 + m * 2.0);
  vec3 dyn = mix(vec3(0.48, 0.72, 1.0), vec3(0.99, 1.0, 1.0), flow);
  vec3 col = mix(base, dyn, 0.55 + 0.25 * shape);

  return vec4(col, clamp(shape, 0.0, 1.0));
}
