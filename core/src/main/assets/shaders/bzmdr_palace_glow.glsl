uniform float uTime;
uniform vec2 uTexSize;

#if __VERSION__ >= 300
#define PG_SAMPLE texture
#else
#define PG_SAMPLE texture2D
#endif

// 紫色/品红区域判定：min(R,B)-G 越大越紫；alpha 极低处不算
float pgPurple(vec4 c) {
  return smoothstep(0.02, 0.16, min(c.r, c.b) - c.g) * smoothstep(0.0, 0.08, c.a);
}

// 采样某处是否为紫色（用于光晕外溢）；uv 越界时夹紧
float pgPurpleAt(vec2 uv) {
  return pgPurple(PG_SAMPLE(uTex, clamp(uv, vec2(0.0), vec2(1.0))));
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float tm = uTime;
  vec2 ip = local; // Tilemap 顶点本地像素坐标（整张背景图 400x480，贴图有效 400x464）
  float purple = pgPurple(texel);

  // 周围紫色外溢（4 个斜向邻居，5px）
  vec2 off = vec2(5.0) / max(uTexSize, vec2(1.0));
  float m1 = pgPurpleAt(uv + vec2( off.x,  off.y));
  float m2 = pgPurpleAt(uv + vec2(-off.x,  off.y));
  float m3 = pgPurpleAt(uv + vec2( off.x, -off.y));
  float m4 = pgPurpleAt(uv + vec2(-off.x, -off.y));
  float halo = (m1 + m2 + m3 + m4) * 0.25;
  if (purple <= 0.001 && halo <= 0.001) return texel;

  // 呼吸（全局 + 空间波）+ 两套斜向流光带（约 2~3 秒周期）
  float pulse = 0.5 + 0.5 * sin(tm * 2.0 + ip.x * 0.012 + ip.y * 0.016);
  float w1 = 0.5 + 0.5 * sin(ip.x * 0.055 + ip.y * 0.045 - tm * 3.2);
  float w2 = 0.5 + 0.5 * sin(ip.x * 0.032 - ip.y * 0.058 + tm * 2.4);
  float b1 = w1 * w1; b1 *= b1;
  float b2 = w2 * w2; b2 *= b2;
  float band = b1 * 0.80 + b2 * 0.60;

  // 紫色在“暗紫 ↔ 原亮度紫红”间切换：亮端不超过原图亮度，避免整片洗白
  vec3 darkTint = texel.rgb * vec3(0.58, 0.46, 0.78);
  vec3 lightTint = mix(texel.rgb, vec3(0.92, 0.55, 1.0), 0.15);
  float level = clamp(0.12 + 0.38 * pulse + 0.38 * band, 0.0, 1.0);
  vec3 purpleCol = mix(darkTint, lightTint, level);

  // 光晕颜色
  vec3 glowCol = mix(vec3(0.42, 0.14, 0.85), vec3(0.78, 0.42, 1.0), w1);

  vec3 col = mix(texel.rgb, purpleCol, purple);
  // 外溢光晕：只在紫色区域外侧加，低幅度呼吸紫光
  float haloOut = halo * (1.0 - purple);
  col += glowCol * haloOut * (0.10 + 0.18 * pulse);

  float alpha = max(texel.a, clamp(haloOut * (0.10 + 0.20 * pulse), 0.0, 1.0));
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
