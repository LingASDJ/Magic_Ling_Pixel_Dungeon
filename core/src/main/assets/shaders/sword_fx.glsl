uniform float uTime;
uniform float uProgress;
uniform float uMode;
uniform vec2 uSize;

// 把 uv 吸附到游戏像素中心，保持像素画风
vec2 swordPixel(vec2 uv) {
  return (floor(uv * uSize) + 0.5) / uSize;
}

// 月牙：外圆减去向左偏移的内圆，形成开口朝后（朝向 +x 飞行）的月牙
vec4 swordMoon(vec2 uv) {
  vec2 q = swordPixel(uv);
  vec2 p = (q - 0.5) * 2.0;
  float outer = length(p) - 0.88;
  float inner = 0.80 - length(p + vec2(0.30, 0.0));
  float sd = max(outer, inner);
  float body = 1.0 - smoothstep(-0.03, 0.015, sd);
  float glow = 1.0 - smoothstep(0.0, 0.32, sd);

  // 靠近内凹弧边的部分更亮，像刀刃的高光
  float innerDist = length(p + vec2(0.30, 0.0)) - 0.80;
  float core = 1.0 - smoothstep(0.0, 0.16, innerDist);
  vec3 cyan = vec3(0.22, 0.76, 1.00);
  vec3 light = vec3(0.92, 0.99, 1.00);
  vec3 col = mix(cyan, light, core);
  col *= 0.90 + 0.10 * sin(uTime * 18.0 + p.y * 4.0);

  float alpha = max(body, glow * 0.30);
  return vec4(col, clamp(alpha, 0.0, 1.0));
}

// 蓝紫色斩击：两端收尖的弧形光刃
vec4 swordSlash(vec2 uv) {
  vec2 q = swordPixel(uv);
  vec2 p = (q - 0.5) * 2.0;
  float x = p.x;
  float y = p.y;

  float curve = 0.30 * (1.0 - x * x);
  float d = abs(y - curve);
  float taper = clamp(1.0 - x * x, 0.0, 1.0);
  float halfW = 0.08 + 0.24 * taper;

  float body = 1.0 - smoothstep(halfW * 0.55, halfW, d);
  float glow = 1.0 - smoothstep(0.0, halfW * 2.8, d);
  float core = 1.0 - smoothstep(0.0, halfW * 0.8, d);

  // 从左到右快速挥出
  float sweep = mix(-1.2, 1.2, clamp(uProgress * 1.8, 0.0, 1.0));
  float reveal = 1.0 - smoothstep(sweep - 0.15, sweep + 0.15, x);
  body *= reveal;
  glow *= reveal;

  vec3 violet = vec3(0.40, 0.14, 0.95);
  vec3 blue = vec3(0.16, 0.42, 1.00);
  vec3 white = vec3(0.95, 0.93, 1.00);
  vec3 col = mix(violet, blue, 0.5 + 0.5 * x);
  col = mix(col, white, core * 0.65);
  col *= 0.85 + 0.15 * (0.5 + 0.5 * sin(x * 14.0));

  float alpha = max(body, glow * 0.50);
  return vec4(col, clamp(alpha, 0.0, 1.0));
}

// 红色冲击波（霜烬）
vec4 swordBurst(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  if (r > 1.0) {
    return vec4(0.0);
  }

  float ringR = mix(0.08, 0.96, uProgress);
  float width = mix(0.20, 0.035, uProgress);
  float band = 1.0 - smoothstep(width * 0.35, width, abs(r - ringR));
  float ang = atan(p.y, p.x);
  float jag = 0.65 + 0.35 * abs(sin(ang * 7.0 + uTime * 2.5));
  band *= jag;

  float glow = (1.0 - smoothstep(0.0, 0.95, r))
      * (1.0 - smoothstep(0.25, 0.95, uProgress)) * 0.55;
  float core = 1.0 - smoothstep(0.0, width, abs(r - ringR));

  vec3 deep = vec3(0.35, 0.00, 0.02);
  vec3 red = vec3(0.90, 0.06, 0.10);
  vec3 bright = vec3(1.00, 0.55, 0.35);
  vec3 col = mix(deep, red, band);
  col = mix(col, bright, core * core * 0.6);

  float alpha = clamp(band * 0.9 + glow, 0.0, 1.0);
  return vec4(col, alpha);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  if (uMode < 0.5) {
    return swordMoon(uv);
  }
  if (uMode < 1.5) {
    return swordSlash(uv);
  }
  return swordBurst(uv);
}
