uniform float uTime;
uniform float uSeed;

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  // uv.x 为光束方向（柱子 -> 汇聚点/目标），uv.y 为光束宽度方向
  float across = abs(uv.y - 0.5) * 2.0;
  float core = 1.0 - smoothstep(0.0, 0.32, across);
  float halo = 1.0 - smoothstep(0.0, 1.0, across);
  halo *= halo;
  float ends = smoothstep(0.0, 0.05, uv.x) * (1.0 - smoothstep(0.95, 1.0, uv.x));

  // 沿光束向汇聚点移动的能量脉冲
  float flow1 = 0.5 + 0.5 * sin((uv.x * 7.0 - uTime * 3.2 + uSeed) * 6.2831853);
  float flow2 = 0.5 + 0.5 * sin((uv.x * 13.0 - uTime * 5.0 + uSeed * 1.7) * 6.2831853);
  float packets = pow(flow2, 4.0);

  float head = smoothstep(0.82, 1.0, uv.x);
  float breathe = 0.90 + 0.10 * sin(uTime * 4.5 + uSeed * 2.0);

  vec3 deep = vec3(0.08, 0.28, 0.72);
  vec3 glow = vec3(0.28, 0.78, 1.00);
  vec3 white = vec3(0.88, 1.00, 1.00);

  vec3 col = mix(deep, glow, halo);
  col = mix(col, white, core * (0.55 + 0.45 * flow1));
  col += white * packets * 0.55;
  col += glow * head * 0.35;

  float alpha = ends * (core * (0.65 + 0.35 * flow1) + halo * 0.30 + packets * 0.25);
  alpha = clamp(alpha + ends * core * head * 0.15, 0.0, 1.0);
  return vec4(col * breathe, alpha);
}
