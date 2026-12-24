uniform float uTime;
uniform vec2 uSize;
uniform float uReveal;
uniform float uDissolve;
uniform float uFade;

// 墨菲斯（墨菲厄斯 / Morpheus · 梦神）开场标题 PNG 的“星辉凝聚 / 散作星尘”着色器：
// 适配宇宙剧场开幕式：
//  - 凝聚（uReveal 0→1）：标题由星海中的细碎星辉与金紫柔光凝聚成清晰文字；
//  - 消散（uDissolve 0→1）：谢幕时标题自下而上化作金色/月白星尘飘散（不切片、不斩裂，与 BZMDR 区分）。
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

  // ---------- 星辉微颤：缓慢、细小的星幕波动 ----------
  float wob = 0.0012 + 0.0020 * (1.0 - rev) + 0.0018 * dis;
  vec2 baseUv = uv + vec2(
      sin(tm * 4.2 + uv.y * 12.0) * wob + sin(tm * 2.1 - uv.x * 5.0) * wob * 0.6,
      sin(tm * 3.6 + uv.x * 10.0) * wob * 0.5);

  // ---------- 晶格颗粒（星屑） ----------
  vec2 cellUv = uv * vec2(uSize.x / 2.6, uSize.y / 2.6);
  vec2 cell = floor(cellUv);
  vec2 cellF = fract(cellUv) - 0.5;
  float cellHash = mtHash(cell);

  // ---------- 由星辉凝聚：多点柔化 + 金紫光晕 ----------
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

  // 星辉光晕：标题周围的紫金星幕
  vec4 h1 = mtSample(baseUv + vec2(0.020, 0.012));
  vec4 h2 = mtSample(baseUv - vec2(0.020, 0.012));
  vec4 h3 = mtSample(baseUv + vec2(0.0, 0.024));
  vec4 h4 = mtSample(baseUv - vec2(0.0, 0.024));
  float halo = (h1.a + h2.a + h3.a + h4.a) * 0.25;
  float haloMix = 0.5 + 0.5 * sin(tm * 1.3 + uv.x * 7.0 + uv.y * 5.0);
  rgb += mix(vec3(0.30, 0.16, 0.52), vec3(0.96, 0.76, 0.40), haloMix) * halo * (0.42 + 0.38 * rev);
  alpha = max(alpha, halo * 0.20 * (0.35 + 0.65 * rev));

  // ---------- 双影：金边与星紫残像（轻微，不破坏可读性） ----------
  vec2 ghost = vec2(0.0035 * sin(tm * 3.1), 0.0022 * cos(tm * 2.7)) * (0.6 + 0.8 * dis);
  vec4 gR = mtSample(baseUv + ghost);
  vec4 gB = mtSample(baseUv - ghost);
  rgb += vec3(1.00, 0.82, 0.46) * gR.a * 0.12;
  rgb += vec3(0.55, 0.45, 0.98) * gB.a * 0.10;

  // ---------- 星辉呼吸：标题边缘泛起金/紫微光 ----------
  float pulse = 0.5 + 0.5 * sin(tm * 2.0 + uv.x * 11.0 + uv.y * 9.0);
  rgb += mix(vec3(0.95, 0.72, 0.36), vec3(0.55, 0.44, 0.98), pulse) * body.a * (0.06 + 0.08 * pulse) * rev;

  // ---------- 凝聚：星屑向标题聚拢 ----------
  float dots = (1.0 - smoothstep(0.0, 0.32, length(cellF))) * step(0.84, cellHash);
  float dotPhase = smoothstep(0.0, 0.14, rev) * (1.0 - smoothstep(0.42, 0.82, rev));
  float dotTw = 0.55 + 0.45 * sin(tm * 4.0 + cellHash * 29.0 + rev * 24.0);
  rgb += mix(vec3(0.96, 0.82, 0.50), vec3(0.72, 0.78, 1.0), cellHash) * dots * dotPhase * dotTw * 1.15;
  alpha = max(alpha, dots * dotPhase * dotTw * 0.80);

  // ---------- 谢幕：自下而上化作星尘飘散 ----------
  float bias = (1.0 - uv.y) * 0.34 + uv.x * 0.10;
  float noise = mtHash(cell + 17.0);
  float wave = 0.5 + 0.5 * sin(uv.x * 12.0 - uv.y * 8.0 + tm * 1.7);
  float m = noise * 0.55 + wave * 0.10 + bias;
  float front = dis * 1.38 - 0.10;
  float keep = smoothstep(front - 0.055, front + 0.055, m);
  float edge = (1.0 - smoothstep(0.0, 0.11, abs(m - front)))
             * smoothstep(0.05, 0.16, dis) * (1.0 - smoothstep(0.90, 1.0, dis));
  float spark = (1.0 - smoothstep(0.0, 0.30, length(cellF))) * step(0.52, cellHash);

  // 星尘边缘：金白 → 月蓝
  rgb += mix(vec3(1.00, 0.84, 0.50), vec3(0.82, 0.86, 1.0),
      0.5 + 0.5 * sin(tm * 4.0 + cellHash * 21.0)) * edge * 1.00;
  rgb += mix(vec3(0.95, 0.78, 0.45), vec3(0.70, 0.75, 1.0), cellHash) * spark * edge * 1.35;
  alpha = max(alpha * keep, edge * 0.58 + spark * edge * 0.90);

  alpha *= clamp(uFade, 0.0, 1.0);
  rgb = clamp(rgb, 0.0, 1.0);
  alpha = clamp(alpha, 0.0, 1.0);
  return vec4(rgb, alpha);
}
