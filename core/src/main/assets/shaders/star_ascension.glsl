uniform float uTime;
uniform float uLife;
uniform float uMode;

float saHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

// 爆发闪光：白心 + 青蓝辉光
vec4 saFlash(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  float core = 1.0 - smoothstep(0.0, 0.30, r);
  float glow = 1.0 - smoothstep(0.0, 1.00, r);

  vec3 col = mix(vec3(0.45, 0.72, 1.0), vec3(1.0), core);
  float alpha = (core + glow * 0.45) * uLife;
  return vec4(col, clamp(alpha, 0.0, 1.0));
}

// 星尘粒子：金白星心 + 蓝色光晕
vec4 saParticle(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  float core = 1.0 - smoothstep(0.0, 0.50, r);
  float halo = 1.0 - smoothstep(0.0, 1.00, r);
  float twinkle = 0.60 + 0.40 * sin(uTime * 9.0 + saHash(floor(p * 8.0)) * 6.2831);

  vec3 col = mix(vec3(0.45, 0.68, 1.0), vec3(1.0, 0.96, 0.78), core);
  float alpha = (core + halo * 0.55) * twinkle * uLife;
  return vec4(col, clamp(alpha, 0.0, 1.0));
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  if (uMode > 0.5) {
    return saParticle(uv);
  }
  return saFlash(uv);
}
