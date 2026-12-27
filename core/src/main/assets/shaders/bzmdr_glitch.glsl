uniform float uTime;
uniform vec2 uSize;
uniform float uGlitch;
uniform float uCut;
uniform float uFade;

#if __VERSION__ >= 300
#define BZ_SAMPLE texture
#else
#define BZ_SAMPLE texture2D
#endif

float glHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

vec4 glSample(vec2 uv) {
  if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) return vec4(0.0);
  return BZ_SAMPLE(uTex, uv);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float tm = uTime;
  float g = clamp(uGlitch, 0.0, 1.0);
  float cut = clamp(uCut, 0.0, 1.0);

  // ---------- 赛博故障：水平切片错位 ----------
  float rows = max(4.0, uSize.y / 12.0);
  float row = floor(uv.y * rows);
  float frame = floor(tm * 16.0);
  // 复用切片行/帧向量，避免重复构造与 glHash 入参重复相加
  vec2 rowFrame = vec2(row, frame);
  float rnd = glHash(rowFrame);
  float sliceOn = step(1.0 - 0.55 * g, rnd);
  float sliceShift = (glHash(rowFrame + vec2(17.0, 0.0)) - 0.5) * 0.10 * g * sliceOn;

  // ---------- 被斩开：沿斜线分两半并分离 ----------
  vec2 n = normalize(vec2(0.62, 0.78));
  float cv = dot(uv - 0.5, n);
  float side = (cv > 0.0) ? 1.0 : -1.0;
  float sep = smoothstep(0.12, 0.70, cut) * 0.30;
  // side * sep 只算一次，再与法线相乘
  float sepSide = side * sep;
  vec2 baseUv = uv + vec2(sliceShift + n.x * sepSide, n.y * sepSide);

  // ---------- RGB 错位采样 ----------
  float split = 0.003 + 0.014 * g + 0.010 * smoothstep(0.0, 0.3, cut);
  // 复用横向偏移向量，减少重复 vec2 构造
  vec2 splitVec = vec2(split, 0.0);
  vec4 c = glSample(baseUv);
  float rr = glSample(baseUv + splitVec).r;
  float gg = c.g;
  float bb = glSample(baseUv - splitVec).b;
  vec3 rgb = vec3(rr, gg, bb);

  // ---------- 扫描线 / 颗粒 ----------
  float scan = 0.82 + 0.18 * sin(local.y * 1.5 + tm * 38.0);
  float grain = 0.88 + 0.12 * glHash(floor(local / 2.0) + floor(tm * 20.0));
  rgb *= scan * grain;

  // ---------- 斩击刀光 ----------
  float lineW = 0.010 + 0.014 * (1.0 - smoothstep(0.0, 0.35, cut));
  float slash = exp(-(cv * cv) / (lineW * lineW))
              * smoothstep(0.0, 0.18, cut)
              * (1.0 - smoothstep(0.70, 1.0, cut));
  rgb += vec3(0.88, 0.74, 1.0) * slash * 1.6;

  // 故障扫描亮带（偶发）
  // 两条亮带共用同一个时间帧，只做一次 floor
  float bandFrame = floor(tm * 12.0);
  float bandPos = glHash(vec2(bandFrame, 9.0));
  float bandD = (uv.y - bandPos) / 0.06;
  float band = step(0.92, glHash(vec2(bandFrame, 3.0)))
             * exp(-bandD * bandD) * 0.35 * g;
  rgb += vec3(0.7, 0.55, 1.0) * band;

  float alpha = c.a * scan;
  alpha = max(alpha, slash);
  alpha *= 1.0 - smoothstep(0.62, 1.0, cut);
  alpha *= clamp(uFade, 0.0, 1.0);
  return vec4(clamp(rgb, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}
