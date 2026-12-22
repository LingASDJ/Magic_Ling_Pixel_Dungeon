uniform float uTime;
uniform vec2 uSize;
uniform float uReveal;
uniform float uDissolve;
uniform float uFade;

// 墨菲斯（墨菲厄斯 / Morpheus · 古堡的东道主 / 梦神）开场标题 PNG 的“梦魇凝聚 / 墨焰燃尽”着色器：
//  - 凝聚（uReveal 0→1）：标题从翻涌的黑雾与暗红余烬中凝成，伴随不稳定的震颤、猩红/紫影错位与墨气；
//  - 燃尽（uDissolve 0→1）：梦醒时标题从下向上被墨焰烧蚀，边缘发红金光并散作余烬（不切片、不斩开，与 BZMDR 区分）。
// 只实现 textEffect(vec4 texel, vec2 uv, vec2 local)。

#if __VERSION__ >= 300
#define MT_SAMPLE texture
#else
#define MT_SAMPLE texture2D
#endif

float mtHash(vec2 p) {
  p = fract(p * vec2(127.1, 311.7));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

vec4 mtSample(vec2 uv) {
  if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) return vec4(0.0);
  return MT_SAMPLE(uTex, uv);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float tm = uTime;
  float rev = clamp(uReveal, 0.0, 1.0);
  float dis = clamp(uDissolve, 0.0, 1.0);

  // ---------- 外神扰动：不稳定的震颤（不是温柔水波） ----------
  float trem = 0.0016 + 0.0026 * (1.0 - rev) + 0.0032 * dis;
  vec2 baseUv = uv + vec2(sin(tm * 37.0 + uv.y * 29.0) * trem,
                          sin(tm * 31.0 + uv.x * 23.0) * trem * 0.55);

  // ---------- 晶格颗粒（黑雾/余烬） ----------
  vec2 cellUv = uv * vec2(uSize.x / 2.6, uSize.y / 2.6);
  vec2 cell = floor(cellUv);
  vec2 cellF = fract(cellUv) - 0.5;
  float cellHash = mtHash(cell);

  // ---------- 由黑雾凝成：多点柔化 + 暗影晕 ----------
  float blur = 0.034 * (1.0 - rev) + 0.008;
  vec4 soft = mtSample(baseUv) * 0.36;
  soft += mtSample(baseUv + vec2(blur, 0.0)) * 0.16;
  soft += mtSample(baseUv - vec2(blur, 0.0)) * 0.16;
  soft += mtSample(baseUv + vec2(0.0, blur)) * 0.16;
  soft += mtSample(baseUv - vec2(0.0, blur)) * 0.16;
  vec4 sharp = mtSample(baseUv);
  vec4 body = mix(soft, sharp, smoothstep(0.28, 0.86, rev));
  vec3 rgb = body.rgb;
  float alpha = body.a;

  // 墨气晕：标题周围的暗紫/黑红烟
  vec4 h1 = mtSample(baseUv + vec2(0.020, 0.012));
  vec4 h2 = mtSample(baseUv - vec2(0.020, 0.012));
  vec4 h3 = mtSample(baseUv + vec2(0.0, 0.024));
  vec4 h4 = mtSample(baseUv - vec2(0.0, 0.024));
  float halo = (h1.a + h2.a + h3.a + h4.a) * 0.25;
  rgb += mix(vec3(0.22, 0.03, 0.08), vec3(0.26, 0.12, 0.42), 0.55) * halo * (0.55 + 0.45 * rev);
  alpha = max(alpha, halo * 0.22 * (0.35 + 0.65 * rev));

  // ---------- 双影错位：猩红与紫黑的残像 ----------
  vec2 ghost = vec2(0.0045 * sin(tm * 23.0), 0.0025 * cos(tm * 19.0)) * (0.6 + 0.8 * dis);
  vec4 gR = mtSample(baseUv + ghost);
  vec4 gB = mtSample(baseUv - ghost);
  rgb += vec3(0.95, 0.16, 0.24) * gR.a * 0.18;
  rgb += vec3(0.44, 0.24, 0.86) * gB.a * 0.14;

  // ---------- 梦魇呼吸：标题边缘随脉动泛起血红/紫光 ----------
  float pulse = 0.5 + 0.5 * sin(tm * 2.3 + uv.x * 11.0 + uv.y * 9.0);
  rgb += mix(vec3(0.92, 0.18, 0.30), vec3(0.50, 0.28, 0.90), pulse) * body.a * (0.08 + 0.10 * pulse) * rev;

  // ---------- 凝聚：黑雾中的暗红余烬向上飘散 ----------
  float dots = (1.0 - smoothstep(0.0, 0.32, length(cellF))) * step(0.84, cellHash);
  float dotPhase = smoothstep(0.0, 0.14, rev) * (1.0 - smoothstep(0.42, 0.82, rev));
  float dotTw = 0.55 + 0.45 * sin(tm * 4.0 + cellHash * 29.0 + rev * 24.0);
  rgb += mix(vec3(0.96, 0.22, 0.20), vec3(0.90, 0.62, 0.30), cellHash) * dots * dotPhase * dotTw * 1.20;
  alpha = max(alpha, dots * dotPhase * dotTw * 0.80);

  // ---------- 燃尽：从下向上被墨焰烧蚀成余烬 ----------
  float bias = (1.0 - uv.y) * 0.34 + uv.x * 0.10;
  float noise = mtHash(cell + 17.0);
  float wave = 0.5 + 0.5 * sin(uv.x * 12.0 - uv.y * 8.0 + tm * 1.7);
  float m = noise * 0.55 + wave * 0.10 + bias;
  float front = dis * 1.38 - 0.10;
  float keep = smoothstep(front - 0.055, front + 0.055, m);
  float edge = (1.0 - smoothstep(0.0, 0.11, abs(m - front)))
             * smoothstep(0.05, 0.16, dis) * (1.0 - smoothstep(0.90, 1.0, dis));
  float ember = (1.0 - smoothstep(0.0, 0.30, length(cellF))) * step(0.52, cellHash);

  // 燃烧边缘：猩红→暗金；飞散的余烬
  rgb += mix(vec3(1.0, 0.24, 0.16), vec3(0.98, 0.66, 0.28), 0.5 + 0.5 * sin(tm * 5.0 + cellHash * 21.0)) * edge * 1.05;
  rgb += mix(vec3(0.95, 0.22, 0.20), vec3(0.92, 0.68, 0.34), cellHash) * ember * edge * 1.45;
  alpha = max(alpha * keep, edge * 0.62 + ember * edge * 0.92);

  alpha *= clamp(uFade, 0.0, 1.0);
  rgb = clamp(rgb, 0.0, 1.0);
  alpha = clamp(alpha, 0.0, 1.0);
  return vec4(rgb, alpha);
}
