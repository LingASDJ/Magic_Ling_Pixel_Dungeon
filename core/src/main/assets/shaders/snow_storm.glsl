uniform float uTime;
uniform float uLife;

float xh(vec2 p) {
  p = fract(p * vec2(127.1, 311.7));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  // 暴风雪拖尾：横向椭圆雪雾 + 流动风雪条纹 + 亮雪点（蓝白）
  vec2 p = vec2(uv.x * 2.0 - 1.0, 1.0 - uv.y * 2.0);
  float r = length(p * vec2(1.0, 2.4));
  float base = 1.0 - smoothstep(0.15, 0.95, r);

  // 流动风雪条纹
  float f = uv.x * 5.0 + uTime * 2.6 + p.y * 2.0;
  float streak = smoothstep(0.35, 0.9, 0.5 + 0.5 * sin(f * 3.2)) * 0.55;

  // 雪点
  vec2 g = floor(uv * vec2(18.0, 8.0) + vec2(uTime * 9.0, 0.0));
  float sp = step(0.86, xh(g)) * base;

  vec3 col = mix(vec3(0.52, 0.74, 1.0), vec3(0.96, 0.99, 1.0),
                 clamp(base * 0.6 + streak * 0.5, 0.0, 1.0));
  float a = base * (0.48 + streak * 0.42) + sp * 0.60;
  a *= clamp(uLife, 0.0, 1.0);
  return vec4(col, clamp(a, 0.0, 0.92));
}
