uniform float uTime;
uniform float uSeed;
uniform float uLife;

float trailHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

float trailNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = trailHash(i);
  float b = trailHash(i + vec2(1.0, 0.0));
  float c = trailHash(i + vec2(0.0, 1.0));
  float d = trailHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float trailStar(vec2 p, float density, float seed) {
  vec2 cell = floor(p);
  vec2 f = fract(p) - 0.5;
  float h = trailHash(cell + seed);
  vec2 o = vec2(fract(h * 13.73), fract(h * 7.31)) - 0.5;
  float d = length(f - o * 0.6);
  float on = step(1.0 - density, h);
  float twinkle = 0.55 + 0.45 * sin(uTime * (2.0 + h * 3.0) + h * 6.2831);
  float core = 1.0 - smoothstep(0.0, 0.22, d);
  float halo = 1.0 - smoothstep(0.0, 0.40, d);
  return (core + halo * 0.32) * on * twinkle;
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  // 以 uv 中心为原点，横向拉长、纵向压扁，得到彗尾形状
  vec2 p = vec2((uv.x - 0.5) * 2.0, (uv.y - 0.5) * 3.0);
  float r = length(p);

  vec3 glow  = vec3(0.85, 0.97, 1.00);
  vec3 sky   = vec3(0.32, 0.62, 1.00);
  vec3 abyss = vec3(0.05, 0.10, 0.55);

  vec3 col = mix(glow, sky, smoothstep(0.0, 0.55, r));
  col = mix(col, abyss, smoothstep(0.55, 1.05, r));

  // 缓慢流动的星云
  vec2 nP = vec2(uv.x * 3.0 - uTime * 0.55, uv.y * 2.0 - uTime * 0.22) + uSeed * 6.0;
  float neb = trailNoise(nP) * 0.62 + trailNoise(nP * 2.1) * 0.38;
  col += vec3(0.14, 0.22, 0.55) * neb;

  // 两层闪烁星点：格子偏大，保证在 22x9 的小图上也至少占 1~2 像素
  vec2 sP = vec2(uv.x * 2.2 - uTime * 0.7, uv.y * 1.3) + uSeed * 5.0;
  float stars = trailStar(sP, 0.35, 0.0) + trailStar(sP * 1.5, 0.25, 3.7) * 0.9;
  col += stars * vec3(1.0, 1.0, 1.0);

  // 箭身附近的高光
  col += vec3(0.30, 0.55, 1.0) * (1.0 - smoothstep(0.0, 0.55, r)) * 0.85;

  // 柔和的椭圆衰减：相邻碎片能自然叠成连续的彗尾
  float alpha = (1.0 - smoothstep(0.0, 1.0, r)) * (0.30 + 0.70 * uLife);
  return vec4(col, clamp(alpha, 0.0, 1.0));
}
