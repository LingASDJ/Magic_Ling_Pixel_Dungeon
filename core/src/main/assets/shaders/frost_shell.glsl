uniform float uTime;
uniform vec2 uSize;

float frostHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

float frostNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = frostHash(i);
  float b = frostHash(i + vec2(1.0, 0.0));
  float c = frostHash(i + vec2(0.0, 1.0));
  float d = frostHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  // 量化到游戏像素，让冰壳边缘是像素台阶而不是平滑矢量边
  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;

  float aspect = uSize.x / max(1.0, uSize.y);
  vec2 p = (quv - 0.5) * vec2(aspect, 1.0) * 2.0;

  // 竖直略长的冰壳
  vec2 e = p / vec2(0.92, 0.98);
  float er = length(e);
  float ang = atan(e.y, e.x);

  // 六角冰晶轮廓
  float seg = 6.2831853 / 6.0;
  float aa = mod(ang + seg * 0.5, seg) - seg * 0.5;
  float hexr = 0.8660254 / cos(aa);

  // 轮廓轻微起伏，像自然长出的冰，而不是规整的六边形
  float wob = (frostNoise(e * 3.4 + 3.7) - 0.5) * 0.06;
  float shape = er / hexr + wob;
  float body = 1.0 - smoothstep(0.78, 1.00, shape);

  // 六条通向顶点的淡棱线
  float vertexLine = smoothstep(0.40, 0.52, abs(aa));
  vertexLine = vertexLine * smoothstep(0.10, 0.95, shape) * body;

  // 边缘
  float rim = smoothstep(0.74, 1.0, shape) * body;
  float inner = smoothstep(0.0, 1.0, shape);

  // 左上方照过来的高光（屏幕坐标 y 向下，所以是负的 y）
  float shine = smoothstep(0.10, 0.95, dot(e, vec2(-0.52, -0.85))) * body;

  // 细碎的霜花，主要长在外圈，不糊住中心的敌人
  float frost = frostNoise(e * 6.5 + 1.3);
  frost = smoothstep(0.60, 0.86, frost) * smoothstep(0.45, 0.90, shape) * body;

  // 缓慢呼吸，冰壳不会死板
  float pulse = 0.97 + 0.03 * sin(uTime * 1.4);

  vec3 center = vec3(0.68, 0.93, 1.00);
  vec3 deep   = vec3(0.36, 0.72, 1.00);
  vec3 white  = vec3(0.92, 1.00, 1.00);

  vec3 col = mix(center, deep, smoothstep(0.15, 1.05, shape));
  col = mix(col, white, clamp(rim * 0.45 + vertexLine * 0.35, 0.0, 1.0));
  col += white * (shine * 0.12 + frost * 0.16);

  // 薄薄一层：中心几乎透明，越靠边缘才稍微厚一点
  float alpha = body * (0.18 + 0.22 * inner * inner + rim * 0.16 + vertexLine * 0.05 + frost * 0.10);
  alpha = clamp(alpha, 0.0, 0.52);

  return vec4(col * pulse, alpha);
}
