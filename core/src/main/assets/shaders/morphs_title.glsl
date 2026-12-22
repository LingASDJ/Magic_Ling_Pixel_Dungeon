uniform float uTime;
uniform vec2 uSize;
uniform float uReveal;
uniform float uDissolve;
uniform float uFade;

// 墨菲斯（墨菲厄斯 / Morpheus）梦境剧场开场标题 PNG 的“凝聚 / 谢幕散场”着色器：
//  - 显现（uReveal 0→1）：标题由模糊的星尘雾团逐渐凝聚成清晰文字，
//    伴随缓慢水波与月白/淡紫梦光（不做故障切片、不做斩裂）；
//  - 散场（uDissolve 0→1）：谢幕时标题从左下向右上不规则地散作星尘，
//    溶解边缘发亮并迸出星屑（不裂成两半）。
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

  // ---------- 缓慢水波：像睡梦中轻轻晃动的文字 ----------
  float wave = sin(tm * 1.3 + uv.y * 7.0) * 0.0045
             + sin(tm * 1.7 - uv.x * 6.0) * 0.0030;
  vec2 baseUv = uv + vec2(wave, 0.0);

  // ---------- 晶格颗粒（用于星尘显现/溶解） ----------
  vec2 cellUv = uv * vec2(uSize.x / 3.0, uSize.y / 3.0);
  vec2 cell = floor(cellUv);
  vec2 cellF = fract(cellUv) - 0.5;
  float cellHash = mtHash(cell);

  // ---------- 由模糊到清晰：多点柔化采样形成“星尘凝聚” ----------
  float blur = 0.030 * (1.0 - rev);
  vec4 soft = mtSample(baseUv) * 0.36;
  soft += mtSample(baseUv + vec2(blur, 0.0)) * 0.16;
  soft += mtSample(baseUv - vec2(blur, 0.0)) * 0.16;
  soft += mtSample(baseUv + vec2(0.0, blur)) * 0.16;
  soft += mtSample(baseUv - vec2(0.0, blur)) * 0.16;
  vec4 sharp = mtSample(baseUv);

  vec4 body = mix(soft, sharp, smoothstep(0.25, 0.85, rev));
  vec3 rgb = body.rgb;
  float alpha = body.a;

  // ---------- 梦光：标题边缘随呼吸泛起淡紫/月白微光 ----------
  float pulse = 0.5 + 0.5 * sin(tm * 1.4 + uv.x * 9.0 + uv.y * 5.0);
  rgb += vec3(0.55, 0.40, 0.82) * pulse * 0.10 * body.a * rev;

  // ---------- 凝聚：标题未凝聚时的四散星屑 ----------
  float dots = (1.0 - smoothstep(0.0, 0.30, length(cellF))) * step(0.86, cellHash);
  float dotPhase = smoothstep(0.0, 0.16, rev) * (1.0 - smoothstep(0.45, 0.80, rev));
  float dotTw = 0.50 + 0.50 * sin(tm * 3.0 + cellHash * 27.0 + rev * 20.0);
  rgb += vec3(0.80, 0.78, 1.0) * dots * dotPhase * dotTw * 1.30;
  alpha = max(alpha, dots * dotPhase * dotTw * 0.85);

  // ---------- 谢幕散场：从左下向右上不规则溶解成星尘 ----------
  float bias = (1.0 - uv.y) * 0.30 + uv.x * 0.15;       // 0..0.45
  float noise = mtHash(cell + 17.0);
  float wave2 = 0.5 + 0.5 * sin(uv.x * 11.0 - uv.y * 7.0 + tm * 1.4);
  float m = noise * 0.55 + wave2 * 0.10 + bias;          // 0..~1.1
  float front = dis * 1.35 - 0.10;
  float keep = smoothstep(front - 0.06, front + 0.06, m);
  float edge = (1.0 - smoothstep(0.0, 0.10, abs(m - front)))
             * smoothstep(0.05, 0.16, dis) * (1.0 - smoothstep(0.90, 1.0, dis));

  // 溶解边缘发亮 + 星尘亮点
  rgb += vec3(0.90, 0.84, 1.0) * edge * 0.90;
  rgb += vec3(0.78, 0.74, 1.0) * dots * step(0.55, cellHash) * edge * 1.40;
  alpha = max(alpha * keep, edge * 0.55 + dots * edge * 0.90);

  alpha *= clamp(uFade, 0.0, 1.0);
  rgb = clamp(rgb, 0.0, 1.0);
  alpha = clamp(alpha, 0.0, 1.0);
  return vec4(rgb, alpha);
}
