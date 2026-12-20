uniform float uTime;
uniform float uFlip;
uniform float uLife;
uniform float uFormA;
uniform float uFormB;
uniform float uMode;
uniform vec2 uSize;

float thHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

float thNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = thHash(i);
  float b = thHash(i + vec2(1.0, 0.0));
  float c = thHash(i + vec2(0.0, 1.0));
  float d = thHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float thStar(vec2 p, float density, float seed) {
  vec2 cell = floor(p);
  vec2 f = fract(p) - 0.5;
  float h = thHash(cell + seed);
  vec2 o = vec2(fract(h * 13.73), fract(h * 7.31)) - 0.5;
  float d = length(f - o * 0.55);
  float on = step(1.0 - density, h);
  float tw = 0.55 + 0.45 * sin(uTime * (2.0 + h * 3.0) + h * 6.2831);
  float core = 1.0 - smoothstep(0.0, 0.20, d);
  float halo = 1.0 - smoothstep(0.0, 0.38, d);
  return (core + halo * 0.30) * on * tw;
}

// 圆角矩形线框（inset 控制内缩，避免线正好落在纹理边缘上）
float thRoundBox(vec2 uv, float inset, float radius, float width) {
  vec2 q = abs(uv - 0.5) * 2.0;
  vec2 d = q - vec2(inset - radius);
  float sdf = length(max(d, 0.0)) + min(max(d.x, d.y), 0.0) - radius;
  return 1.0 - smoothstep(0.0, width, abs(sdf));
}

// 等边三角形线框（三条边的距离场取最小）
float thTriFrame(vec2 p, float R, float rot) {
  float a0 = rot + 1.5708;
  float a1 = a0 + 2.0944;
  float a2 = a0 + 4.1888;
  vec2 n0 = vec2(cos(a0), sin(a0));
  vec2 n1 = vec2(cos(a1), sin(a1));
  vec2 n2 = vec2(cos(a2), sin(a2));
  float d0 = dot(p, n0) - 0.5 * R;
  float d1 = dot(p, n1) - 0.5 * R;
  float d2 = dot(p, n2) - 0.5 * R;
  float d = min(abs(d0), min(abs(d1), abs(d2)));
  float inside = step(d0, 0.03) * step(d1, 0.03) * step(d2, 0.03);
  return (1.0 - smoothstep(0.0, 0.020, d)) * inside;
}

// 正反两个三角形叠成六角星
float thHexagram(vec2 p, float R) {
  return max(thTriFrame(p, R, 0.0), thTriFrame(p, R, 1.0472));
}

// 弯月：大圆内、偏移小圆外
float thCrescent(vec2 p, float R) {
  float outer = length(p) - R;
  float inner = R * 0.75 - length(p - vec2(0.10, 0.02));
  float sdf = max(outer, inner);
  return 1.0 - smoothstep(0.0, 0.022, abs(sdf));
}

vec3 thCardFace(vec2 uv, float form) {
  // 蓝色星空底
  vec2 p = uv * vec2(1.0, 1.55);
  vec3 sky = mix(vec3(0.015, 0.03, 0.12), vec3(0.05, 0.11, 0.36),
                 thNoise(p * 3.0 + vec2(uTime * 0.03, 0.0)));
  float pulse = 0.72 + 0.28 * sin(uTime * 2.1);
  float stars = thStar(p * 7.0 + uTime * 0.04, 0.30, 1.0) * pulse
              + thStar(p * 13.0, 0.16, 7.0) * 0.6
              + thStar(p * 4.0 - uTime * 0.06, 0.10, 3.0) * 1.4 * pulse;
  sky += stars * vec3(0.75, 0.90, 1.0);

  // 圆角外框 + 两个角点
  float frame = thRoundBox(uv, 0.90, 0.08, 0.045);
  float dotA = 1.0 - smoothstep(0.0, 0.032, length(uv - vec2(0.16, 0.16)));
  float dotB = 1.0 - smoothstep(0.0, 0.032, length(uv - vec2(0.84, 0.84)));

  // 中央圆
  float aspect = uSize.x / max(1.0, uSize.y);
  vec2 c = (uv - 0.5) * vec2(aspect, 1.0);
  float circle = 1.0 - smoothstep(0.0, 0.022, abs(length(c) - 0.30));

  // 形态符号：有弓 = 六角星，无弓 = 弯月
  float sig;
  if (form < 0.5) {
    sig = thHexagram(c, 0.19);
  } else {
    sig = thCrescent(c, 0.22);
  }

  // 符号的星空质感
  vec3 symSky = mix(vec3(0.22, 0.42, 1.0), vec3(0.92, 0.98, 1.0),
                    thNoise(c * 15.0 + vec2(uTime * 0.35, -uTime * 0.25)));
  float symStars = thStar(c * 18.0 + uTime * 0.4, 0.30, 11.0);
  symSky += symStars * vec3(1.0) + vec3(0.25, 0.45, 1.0) * 0.2;

  vec3 line = vec3(0.62, 0.80, 1.0);
  vec3 gold = vec3(0.92, 0.84, 0.55);

  vec3 col = sky;
  col = mix(col, line, frame * 0.95);
  col = mix(col, gold, max(dotA, dotB) * 0.9);
  col = mix(col, line, circle * 0.9);
  col = mix(col, symSky, clamp(sig, 0.0, 1.0));
  return col;
}

vec4 thCard(vec2 uv) {
  float flip = uFlip;

  // 翻面最剧烈时，牌面内容被空间扭曲
  float warp = sin(3.14159 * flip);
  vec2 p = uv;
  p.x += sin(uv.y * 14.0 + uTime * 7.0) * 0.018 * warp;
  p.y += cos(uv.x * 10.0 - uTime * 5.0) * 0.014 * warp;

  vec3 a = thCardFace(p, uFormA);
  vec3 b = thCardFace(p, uFormB);
  vec3 col = mix(a, b, step(0.5, flip));

  // 翻面侧向时压暗，模拟背光
  col *= 1.0 - 0.45 * warp;

  // 翻转边缘的冷色高光
  vec2 d = abs(uv - 0.5) * 2.0;
  float m = max(d.x, d.y);
  col += vec3(0.45, 0.75, 1.0) * smoothstep(0.88, 1.0, m) * warp * 0.8;

  return vec4(col, uLife);
}

vec4 thWarp(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  float ang = atan(p.y, p.x);

  // 同心扭曲带：模拟空间被卡牌搅动的透镜感
  float swirl = sin(r * 18.0 - uTime * 9.0 + thNoise(p * 3.0 + uTime * 0.2) * 2.4);
  float band = smoothstep(0.15, 1.0, swirl) * (1.0 - smoothstep(0.45, 1.0, r));

  // 角向拉伸的星尘条纹
  float rays = abs(sin(ang * 6.0 + uTime * 1.5));
  band += smoothstep(0.75, 1.0, rays) * (1.0 - smoothstep(0.2, 0.9, r)) * 0.35;

  vec3 col = mix(vec3(0.12, 0.30, 1.0), vec3(0.90, 0.97, 1.0), clamp(band, 0.0, 1.0));

  // 色散
  float ca = abs(sin(ang * 4.0 + uTime * 2.5)) * 0.35 * band;
  col += vec3(0.30, 0.10, 0.65) * ca;

  float alpha = clamp(band, 0.0, 1.0) * uLife * (1.0 - smoothstep(0.75, 1.0, r));
  return vec4(col, alpha);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  if (uMode > 0.5) {
    return thWarp(uv);
  }
  return thCard(uv);
}
