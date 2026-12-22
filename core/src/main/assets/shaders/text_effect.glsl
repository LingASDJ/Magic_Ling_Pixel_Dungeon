uniform float uEffect;
uniform float uTime;
uniform float uSeed;
uniform vec2 uLocalSize;
uniform float uScale;
uniform vec2 uOffset;

float effectHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

float effectNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = effectHash(i);
  float b = effectHash(i + vec2(1.0, 0.0));
  float c = effectHash(i + vec2(0.0, 1.0));
  float d = effectHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float effectStar(vec2 p, float density, float seed) {
  vec2 cell = floor(p);
  vec2 f = fract(p) - 0.5;
  float h = effectHash(cell + seed);
  vec2 o = vec2(fract(h * 13.73), fract(h * 7.31)) - 0.5;
  float d = length(f - o * 0.62);
  float on = step(1.0 - density, h);
  float twinkle = 0.55 + 0.45 * sin(uTime * (1.6 + h * 2.4) + h * 6.2831);
  float core = 1.0 - smoothstep(0.0, 0.24, d);
  float halo = 1.0 - smoothstep(0.0, 0.42, d);
  return (core + halo * 0.30) * on * twinkle;
}

vec3 effectGalaxy(vec2 local) {
  float h = max(1.0, uLocalSize.y);
  vec2 p = ((local + uOffset) * uScale + vec2(uSeed * 37.1, uSeed * 19.7)) / h * 4.0;
  p += vec2(uTime * 0.05, -uTime * 0.035);
  float t = clamp(local.y * uScale / h, 0.0, 1.0);

  // keep the whole glyph bright, only shift the hue
  vec3 col = mix(vec3(1.0, 0.90, 1.0), vec3(0.80, 0.76, 1.0), smoothstep(0.0, 0.55, t));
  col = mix(col, vec3(0.62, 0.84, 1.0), smoothstep(0.55, 1.0, t));

  // very light nebula, never eat the glyph
  float nebula = effectNoise(p * 0.65 + vec2(uTime * 0.02, 0.0));
  col += vec3(0.04, 0.03, 0.07) * nebula;

  // white stars are highlights only
  float stars = effectStar(p, 0.14, 0.0)
              + effectStar(p * 1.9, 0.18, 3.1);
  col += stars * vec3(1.0, 1.0, 1.0);

  return col;
}

vec3 effectFire(vec2 local) {
  float h = max(1.0, uLocalSize.y);
  vec2 p = ((local + uOffset) * uScale + vec2(uSeed * 41.3, uSeed * 23.7)) / h * 4.0;
  float t = clamp(local.y * uScale / h, 0.0, 1.0);

  float n1 = effectNoise(p + vec2(0.0, -uTime * 0.85));
  float n2 = effectNoise(p * 2.3 + vec2(uTime * 0.35, -uTime * 1.7));
  float flame = n1 * 0.6 + n2 * 0.4;
  float heat = clamp(flame * (0.70 + 0.45 * t), 0.0, 1.0);

  vec3 col = mix(vec3(1.0, 0.52, 0.10), vec3(1.0, 0.72, 0.22), smoothstep(0.10, 0.60, heat));
  col = mix(col, vec3(1.0, 0.97, 0.78), smoothstep(0.70, 1.0, heat));

  float ember = step(0.95, effectNoise(p * 3.1 + vec2(0.0, -uTime * 1.2)));
  col += ember * vec3(0.20, 0.08, 0.01);

  return col;
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  vec3 rgb = texel.rgb;
  // font texture is white glyph + black border; recolor only the white glyph
  // and keep the black border untouched so the glyph stays readable
  float glyph = clamp(max(texel.r, max(texel.g, texel.b)), 0.0, 1.0);
  if (uEffect > 1.5) {
    rgb = mix(texel.rgb, effectFire(local), glyph);
  } else if (uEffect > 0.5) {
    rgb = mix(texel.rgb, effectGalaxy(local), glyph);
  }
  return vec4(rgb, texel.a);
}
