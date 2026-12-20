uniform float uTime;

// BZMDR 被击败后出现的紫色漩涡传送门：旋转漩涡臂 + 亮环 + 环绕光点 + 深紫核心。
vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  vec2 p = uv * 2.0 - 1.0;
  float r = length(p);
  float ang = atan(p.y, p.x);
  float t = uTime;

  // 外缘柔和透明
  float edge = 1.0 - smoothstep(0.82, 1.0, r);

  // 两套旋转的漩涡臂（角度 + 径向对数螺旋 - 时间）
  float spinA = ang * 3.0 + log(max(r, 0.06)) * 4.2 - t * 3.8;
  float spinB = ang * 5.0 - log(max(r, 0.06)) * 2.6 + t * 2.7;
  float arms = 0.5 + 0.5 * sin(spinA);
  float arms2 = 0.5 + 0.5 * sin(spinB);
  float swirl = arms * 0.70 + arms2 * 0.30;

  // 外圈亮环、内圈光环、中心核心
  float ring = exp(-((r - 0.66) * (r - 0.66)) / 0.010);
  float inner = exp(-((r - 0.34) * (r - 0.34)) / 0.020);
  float core = 1.0 - smoothstep(0.0, 0.42, r);

  // 深紫到亮紫/粉紫的漩涡色
  vec3 deep = vec3(0.05, 0.01, 0.12);
  vec3 violet = mix(vec3(0.28, 0.08, 0.75), vec3(0.86, 0.42, 1.00), swirl);
  vec3 col = mix(violet * (0.35 + 0.65 * swirl), deep, core * 0.65);
  col += vec3(0.95, 0.62, 1.00) * (ring * 1.25 + inner * 0.55);
  col += vec3(0.72, 0.22, 1.00) * (swirl * 0.20 * (1.0 - core));

  // 环绕光点
  float spark = 0.0;
  for (int i = 0; i < 10; i += 1) {
    float fi = float(i);
    float a = fi * 0.6283185 + t * (0.55 + 0.18 * mod(fi, 4.0));
    float rr = 0.28 + 0.52 * fract(fi * 0.371 + t * 0.07);
    vec2 q = vec2(cos(a), sin(a)) * rr;
    float d = length(p - q);
    spark += exp(-(d * d) / 0.0018) * (0.45 + 0.55 * sin(t * 3.4 + fi * 1.7));
  }
  col += vec3(1.00, 0.72, 1.00) * max(spark, 0.0) * 1.25;

  float alpha = edge * clamp(0.78 + 0.22 * swirl + 0.45 * ring + 0.35 * max(spark, 0.0), 0.0, 1.0);
  alpha = max(alpha, core * edge * 0.90);
  alpha = clamp(alpha, 0.0, 0.96);
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), alpha);
}
