uniform float uTime;
uniform float uLife;

float xh(vec2 p) {
  p = fract(p * vec2(127.1, 311.7));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

// 20x20 像素网格：每个格子一个纯色块，硬边、描边，贴近游戏像素画风
vec2 pix(vec2 uv, float g) {
  vec2 q = floor(uv * g) + 0.5;
  return vec2(q.x / g * 2.0 - 1.0, 1.0 - q.y / g * 2.0);
}

float segD(vec2 p, vec2 a, vec2 b) {
  vec2 pa = p - a, ba = b - a;
  float h = clamp(dot(pa, ba) / max(dot(ba, ba), 1e-5), 0.0, 1.0);
  return length(pa - ba * h);
}

float triD(vec2 p, float top, float bottom, float halfW) {
  float t = clamp((top - p.y) / (top - bottom), 0.0, 1.0);
  float w = halfW * t;
  return max(max(abs(p.x) - w, p.y - top), bottom - p.y);
}

float boxD(vec2 p, vec2 c, vec2 h) {
  return max(abs(p.x - c.x) - h.x, abs(p.y - c.y) - h.y);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  // 雪夜猎礼转场（像素风）：圣诞树 + 鹿角 + 飘雪 + 装饰球 + 礼物盒
  vec2 p = pix(uv, 20.0);
  float life = clamp(uLife, 0.0, 1.0);

  vec3 col = vec3(0.0);
  float alpha = 0.0;
  vec3 ink = vec3(0.10, 0.08, 0.10);

  // 飘雪（像素块，跳帧下落）
  vec2 sg = floor(uv * 12.0) + vec2(0.0, floor(uTime * 3.0));
  float sn = xh(sg);
  float snow = step(0.88, sn);
  vec3 snowC = mix(vec3(0.92, 0.96, 1.0), vec3(0.62, 0.82, 1.0), step(0.5, xh(sg + 7.0)));
  col = mix(col, snowC, snow);
  alpha = max(alpha, snow);

  // 圣诞树（三层）
  float dTree = min(min(triD(p, 0.70, 0.28, 0.20), triD(p, 0.40, 0.02, 0.33)),
                    triD(p, 0.12, -0.42, 0.46));
  float dTrunk = boxD(p, vec2(0.0, -0.54), vec2(0.06, 0.10));

  // 鹿角（金色头饰）
  float dAnt = min(
      min(segD(p, vec2(-0.10, 0.62), vec2(-0.36, 0.92)),
          segD(p, vec2(-0.20, 0.78), vec2(-0.46, 0.82))),
      min(segD(p, vec2(0.10, 0.62), vec2(0.36, 0.92)),
          segD(p, vec2(0.20, 0.78), vec2(0.46, 0.82))));

  // 树 + 树干（黑色像素描边）
  float oTree = max(step(dTree, 0.06), step(dTrunk, 0.06));
  float inTree = step(dTree, 0.0);
  float inTrunk = step(dTrunk, 0.0);
  col = mix(col, ink, oTree);
  alpha = max(alpha, oTree);
  if (inTree > 0.5) {
    vec3 pine = p.y > 0.30 ? vec3(0.24, 0.58, 0.28)
              : p.y > 0.0 ? vec3(0.20, 0.52, 0.25) : vec3(0.17, 0.46, 0.22);
    col = mix(col, pine, inTree);
  }
  if (inTrunk > 0.5) {
    col = mix(col, vec3(0.35, 0.22, 0.12), inTrunk);
  }

  // 鹿角（描边 + 填色）
  float oAnt = step(dAnt, 0.05);
  float inAnt = step(dAnt, 0.0);
  col = mix(col, ink, oAnt);
  alpha = max(alpha, oAnt);
  if (inAnt > 0.5) {
    col = mix(col, vec3(0.72, 0.55, 0.32), inAnt);
  }

  // 树顶星（十字像素 + 金）
  vec2 qs = abs(p - vec2(0.0, 0.82));
  float st = 0.0;
  if (qs.x < 0.08 && qs.y < 0.22) st = 1.0;
  if (qs.y < 0.08 && qs.x < 0.22) st = 1.0;
  if (qs.x + qs.y < 0.20) st = 1.0;
  float tw = 0.75 + 0.25 * step(0.0, sin(uTime * 6.0));
  col = mix(col, vec3(1.0, 0.86, 0.35) * tw, st);
  alpha = max(alpha, st);

  // 装饰球 / 浆果（红/金像素点）
  for (int i = 0; i < 6; i++) {
    float fi = float(i);
    vec2 bc = vec2(sin(fi * 2.1 + 0.4) * 0.26, 0.46 - fi * 0.11);
    float b = step(length(p - bc), 0.08);
    vec3 colr = mod(fi, 2.0) < 0.5 ? vec3(0.80, 0.16, 0.16) : vec3(0.98, 0.80, 0.30);
    col = mix(col, colr, b);
    alpha = max(alpha, b);
  }

  // 礼物盒（底部，黑描边 + 金带）
  for (int i = 0; i < 3; i++) {
    float fi = float(i);
    vec2 gc = vec2(-0.32 + fi * 0.32, -0.64);
    vec2 gh = vec2(0.11, 0.08);
    float dg = boxD(p, gc, gh);
    float og = step(dg, 0.05);
    float ig = step(dg, 0.0);
    col = mix(col, ink, og);
    alpha = max(alpha, og);
    vec3 bc = mod(fi, 2.0) < 0.5 ? vec3(0.78, 0.18, 0.16) : vec3(0.16, 0.52, 0.26);
    col = mix(col, bc, ig);
    if (ig > 0.5) {
      if (abs(p.x - gc.x) < 0.04 || abs(p.y - gc.y) < 0.04) {
        col = mix(col, vec3(1.0, 0.84, 0.40), 1.0);
      }
    }
  }

  alpha *= life;
  return vec4(col, clamp(alpha, 0.0, 1.0));
}
