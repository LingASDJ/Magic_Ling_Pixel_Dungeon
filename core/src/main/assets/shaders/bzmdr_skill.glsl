uniform float uMode;
uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uParams;
uniform float uAim;
uniform vec4 uColors;
uniform vec4 uColors2;
uniform vec4 uRays;
uniform vec4 uRayLens;

float bzHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float bzRiftNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = bzHash(i);
  float b = bzHash(i + vec2(1.0, 0.0));
  float c = bzHash(i + vec2(0.0, 1.0));
  float d = bzHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

// 1.2 十方斩：强魔裂空（DimensionalRiftShader.riftTear）风格的紫色空间裂缝
// along=裂缝延伸方向（格），across=垂直裂缝方向（格），halfLen=臂长（格），seed=随机种子
vec4 bzRiftTear(float along, float across, float halfLen, float seed, float t, float tm) {
  float x = clamp(along / max(halfLen, 0.001), -1.0, 1.0);
  float taper = sqrt(max(0.0, 1.0 - x * x));
  float open = sin(clamp(t, 0.0, 1.0) * 3.14159);
  if (open < 0.02) return vec4(0.0);
  // 裂缝中心线摆动 + 分段抖动
  float wobble = sin(along * 4.5 + seed * 5.0 + tm * 3.0) * 0.06
               + sin(along * 11.0 - seed * 3.0 - tm * 4.5) * 0.03;
  float seg = floor((x + 1.0) * 10.0);
  float jag = (bzHash(vec2(seg, seed + floor(tm * 16.0))) - 0.5) * 0.12;
  float ad = abs(across - (wobble + jag));
  float w = 0.22 * taper * (0.12 + 0.88 * open);
  // 暗核、星屑
  float core = 1.0 - smoothstep(w * 0.45, w, ad);
  float dust = bzHash(vec2(floor(along * 9.0 + seed * 3.0), floor(across * 18.0 - tm * 6.0)));
  dust = smoothstep(0.86, 1.0, dust) * core;
  // 亮边、外缘柔光、白色裂口边
  float edge = smoothstep(w * 0.45, w, ad) * (1.0 - smoothstep(w, w * 2.0 + 0.03, ad));
  float halo = (1.0 - smoothstep(0.0, 0.60, ad)) * taper * open;
  float rim = smoothstep(w * 0.92, w * 1.04, ad)
            * (1.0 - smoothstep(w * 1.04, w * 1.28, ad)) * taper * open;
  // 两侧被撕开的空间条纹
  float sn = bzRiftNoise(vec2((across + seed) * 3.0, along * 1.6 + tm * 2.5));
  float streak = smoothstep(0.56, 0.9, sn);
  float side = smoothstep(w, w * 1.5 + 0.02, ad)
             * (1.0 - smoothstep(w * 3.2, w * 5.2 + 0.05, ad)) * taper * open;
  float flow = 0.6 + 0.4 * sin(along * 6.0 - tm * 9.0 + seed * 6.0);
  // 紫色配色（与 Bzmdr 一致，亮边/高光偏淡紫白）
  vec3 deep = vec3(0.015, 0.0, 0.05);
  vec3 purple = uColors.rgb;
  vec3 bright = uColors2.rgb;
  vec3 white = vec3(1.0, 0.95, 1.0);
  vec3 col = mix(deep, purple, smoothstep(w * 0.5, w * 0.95, ad));
  col += vec3(0.55, 0.35, 1.0) * dust * 0.9;
  col = mix(col, bright, edge * 0.85);
  col += white * (edge * edge * 0.55 * flow + rim * 1.1);
  col += purple * streak * side * 0.9;
  col += bright * halo * 0.22;
  float alpha = core * 0.96 + dust * 0.8 + edge * 0.72 + rim * 0.7
              + halo * 0.20 + streak * side * 0.5;
  alpha = clamp(alpha, 0.0, 1.0) * (1.0 - smoothstep(0.72, 1.0, t)) * open;
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 命中处紫色重斩（Roger SwordSlashFx 风格强化版）：主斩 + 交叉副斩 + 刀锋拖尾 + 中心冲击 + 扩散环 + 放射碎光
vec4 bzSlashImpact(vec2 q, float ang, float t) {
  float fade = 1.0 - smoothstep(0.62, 1.0, t);
  if (fade <= 0.001) return vec4(0.0);
  float r = length(q);

  // ---------- 主斩（第一刀，快速从一侧扫到另一侧，刀锋处最亮） ----------
  vec2 dir1 = vec2(cos(ang), sin(ang));
  float x1 = dot(q, dir1) / 1.10;
  float y1 = dot(q, vec2(-dir1.y, dir1.x)) / 0.62;
  float taper1 = clamp(1.0 - x1 * x1, 0.0, 1.0);
  float curve1 = 0.32 * taper1;
  float d1 = abs(y1 - curve1);
  float hw1 = 0.10 + 0.30 * taper1;
  float b1 = 1.0 - smoothstep(hw1 * 0.50, hw1, d1);
  float c1 = 1.0 - smoothstep(0.0, hw1 * 0.55, d1);
  float g1 = 1.0 - smoothstep(0.0, hw1 * 2.2, d1);
  float sw1 = mix(-1.25, 1.25, clamp(t * 2.4, 0.0, 1.0));
  float rv1 = 1.0 - smoothstep(sw1 - 0.18, sw1 + 0.10, x1);
  float ld1 = (x1 - sw1) / 0.07;
  float lead1 = exp(-ld1 * ld1) * rv1;
  b1 *= rv1; c1 *= rv1; g1 *= rv1;

  // ---------- 副斩（第二刀，交叉角，稍晚出现，构成 X 形斩击） ----------
  float ang2 = ang + 0.95;
  vec2 dir2 = vec2(cos(ang2), sin(ang2));
  float x2 = dot(q, dir2) / 0.95;
  float y2 = dot(q, vec2(-dir2.y, dir2.x)) / 0.55;
  float taper2 = clamp(1.0 - x2 * x2, 0.0, 1.0);
  float curve2 = 0.28 * taper2;
  float d2 = abs(y2 - curve2);
  float hw2 = 0.08 + 0.26 * taper2;
  float b2 = 1.0 - smoothstep(hw2 * 0.50, hw2, d2);
  float c2 = 1.0 - smoothstep(0.0, hw2 * 0.55, d2);
  float g2 = 1.0 - smoothstep(0.0, hw2 * 2.0, d2);
  float sw2 = mix(-1.25, 1.25, clamp((t - 0.20) * 2.6, 0.0, 1.0));
  float rv2 = 1.0 - smoothstep(sw2 - 0.16, sw2 + 0.10, x2);
  float ld2 = (x2 - sw2) / 0.06;
  float lead2 = exp(-ld2 * ld2) * rv2;
  b2 *= rv2; c2 *= rv2; g2 *= rv2;

  float body = max(b1, b2);
  float core = max(c1, c2);
  float glow = max(g1, g2);
  float lead = max(lead1, lead2);
  float trail = max(smoothstep(sw1 - 0.70, sw1, x1) * rv1,
                    smoothstep(sw2 - 0.60, sw2, x2) * rv2);

  // ---------- 中心冲击闪 + 扩散冲击环 + 放射碎光 ----------
  float fd = (t - 0.10) / 0.10;
  float flash = exp(-fd * fd) * exp(-(r * r) / (0.70 * 0.70));
  float ringR = mix(0.22, 1.20, clamp(t * 1.7, 0.0, 1.0));
  float ring = (1.0 - smoothstep(0.0, 0.055, abs(r - ringR))) * (1.0 - smoothstep(0.50, 0.95, t));
  float angP = atan(q.y, q.x);
  float spokes = 0.5 + 0.5 * sin(angP * 9.0 + ang * 2.0);
  float rays = smoothstep(0.93, 1.0, spokes) * smoothstep(0.12, 0.32, r)
             * (1.0 - smoothstep(0.70, 1.20, r)) * (1.0 - smoothstep(0.35, 0.85, t));

  // ---------- 配色：深紫暗边 + 主紫 + 淡紫白刀锋 ----------
  vec3 deep = vec3(0.020, 0.0, 0.060);
  vec3 purple = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 white = vec3(1.0, 0.94, 1.0);
  vec3 col = deep;
  col = mix(col, purple, body);
  col = mix(col, light, core * 0.92);
  col += purple * (trail * 0.35 + ring * 0.85 + rays * 0.75);
  col += light * (glow * 0.22 + flash * 0.95);
  col += white * (core * core * 0.45 + lead * 1.0 + flash * 0.35);

  float a = body * 0.98 + core * 0.10 + glow * 0.32 + lead * 0.65
          + ring * 0.55 + rays * 0.55 + flash * 0.85 + trail * 0.18;
  a = clamp(a, 0.0, 1.0) * fade;
  return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));
}

// 1.4 剑气：水波状弧形剑气——一簇月牙波纹从 Boss 一路飞到地图边缘才消失
//（不是原地显示的直光束/竖线；长度 len 为到地图边缘的实际距离）
vec4 bzQiSlash(vec2 q, float ang, float len, float t) {
  if (len < 0.4) return vec4(0.0);
  vec2 dir = vec2(cos(ang), sin(ang));
  float s = dot(q, dir);
  float v = dot(q, vec2(-dir.y, dir.x));
  if (s < 0.05 || s > len + 0.5) return vec4(0.0);
  // 波前横向半宽（格）与弯曲程度
  float arcHalf = 0.72;
  float vn = v / arcHalf;
  if (abs(vn) > 1.0) return vec4(0.0);
  float bow = 0.55;
  float sBend = s - bow * (1.0 - vn * vn); // 中间向前凸出，形成月牙波前
  // 剑气球头：0~0.72 生命周期内从 Boss 飞到地图边缘（len 格），之后在边缘消失
  float head = len * smoothstep(0.0, 0.72, t);
  float trail = min(2.8, len);
  float d = sBend - head; // 负数在球头后方；0 为球头
  // 拖尾宽度：从球头向后尾逐渐淡出
  float trailMask = smoothstep(-trail, -trail + 0.45, d) * (1.0 - smoothstep(-0.10, 0.12, d));
  // 波前随球头一起飞：多个月牙波纹依次拖在球头后面
  float dist = abs(fract(d + 0.5) - 0.5);
  float lateral = 1.0 - smoothstep(0.70, 1.0, abs(vn));
  float along = smoothstep(0.06, 0.30, s) * trailMask;
  float w = 0.17 * (0.45 + 0.55 * lateral);
  float body = 1.0 - smoothstep(w * 0.55, w, dist);
  float core = 1.0 - smoothstep(0.0, w * 0.55, dist);
  float glow = 1.0 - smoothstep(0.0, w * 2.6, dist);
  body *= lateral * along; core *= lateral * along; glow *= lateral * along;
  // 到达边缘后消失；进场短暂淡入
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.72, 1.0, t));
  // 紫色系：外暗紫 → 主紫 → 波峰淡紫高光
  vec3 cDark = uColors.rgb * 0.52;
  vec3 cMid = uColors.rgb;
  vec3 cLight = mix(uColors2.rgb, vec3(1.0), 0.10);
  vec3 col = mix(cDark, cMid, body);
  col = mix(col, cLight, core * 0.85);
  col *= 0.86 + 0.14 * (0.5 + 0.5 * sin(s * 9.0 - t * 18.0));
  float alpha = max(body, glow * 0.38) * fade;
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.0 劲爆开头杀：5x5 方形死亡法阵 + 向外冲击波 + 中心砸落 + 裂地 + 亡魂鬼火
vec4 bzIntroSlam(vec2 q, float R, float t, float tm) {
  float r = length(q);
  float ax = abs(q.x);
  float ay = abs(q.y);
  float sq = max(ax, ay);
  float ang = atan(q.y, q.x);
  vec3 base = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 bone = vec3(0.96, 0.90, 1.0);

  // 5x5 方形边界（落点范围）
  float edgeD = abs(sq - R);
  float edge = exp(-(edgeD * edgeD) / 0.012);
  float edgeSoft = exp(-(edgeD * edgeD) / 0.12);
  float edgeTick = step(0.48, fract(ang * 13.0 + tm * 2.4));
  float edgeRune = edge * edgeTick;

  // 内圈旋转死亡符环
  float ringR = R * 0.66;
  float ringD = abs(r - ringR);
  float ring = exp(-(ringD * ringD) / 0.010);
  float ringTick = step(0.52, fract(ang * 20.0 - tm * 3.0));
  float rune = ring * ringTick;

  // 向外扩散的圆形 + 方形双冲击波
  float wave = clamp(t / 0.62, 0.0, 1.0);
  float shockR = R * (0.08 + 0.92 * wave);
  float shock = exp(-((r - shockR) * (r - shockR)) / 0.035)
               * (1.0 - smoothstep(0.62, 1.0, t));
  float sqShock = exp(-((sq - shockR) * (sq - shockR)) / 0.040)
                * (1.0 - smoothstep(0.62, 1.0, t));

  // 中心砸落爆闪
  float fd = (t - 0.05) / 0.11;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.22) * flash;

  // 中心十字（死亡权能印记）
  float crossArm = (exp(-(q.y * q.y) / 0.018) + exp(-(q.x * q.x) / 0.018))
      * (1.0 - smoothstep(R * 0.86, R * 1.02, sq))
      * smoothstep(0.02, 0.30, t) * (1.0 - smoothstep(0.48, 0.92, t));

  // 地面放射裂纹
  float crackLine = 1.0 - smoothstep(0.0, 0.055,
      abs(sin(ang * 7.0 + 0.35 * sin(ang * 15.0 + tm * 3.0))));
  float cracks = crackLine
      * smoothstep(0.15, 0.45, r) * (1.0 - smoothstep(R * 0.86, R, r))
      * (1.0 - smoothstep(0.35, 0.95, t));

  // 亡魂鬼火（稀疏像素点阵）
  vec2 gp = q * 3.2;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = bzHash(gi + vec2(floor(tm * 7.0), floor(tm * 4.0)));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.80, eh);
  ember *= smoothstep(0.15, 0.40, r) * (1.0 - smoothstep(R * 0.80, R, sq));
  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);

  // 向上魂柱
  float pillar = exp(-(q.x * q.x) / 0.030)
      * smoothstep(-R, -R * 0.25, q.y)
      * (1.0 - smoothstep(-0.05, 0.30, q.y));
  pillar *= (1.0 - smoothstep(0.55, 0.95, t));

  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.64, 1.0, t));
  vec3 col = base * (edge * 0.65 + edgeSoft * 0.18 + rune * 0.55
      + ring * 0.50 + shock * 0.55 + sqShock * 0.45 + crossArm * 0.45
      + cracks * 0.42 + ember * 0.30 + pillar * 0.35 + core * 0.35);
  col += light * (edgeRune * 0.65 + rune * 0.40 + shock * 0.55
      + sqShock * 0.45 + cracks * 0.30 + ember * 0.45 + core * 0.85);
  col += bone * (core * 0.45 + crossArm * 0.35 + shock * 0.18);
  float alpha = clamp(edge * 0.85 + edgeSoft * 0.22 + edgeRune * 0.55
      + rune * 0.45 + ring * 0.40 + shock * 0.70 + sqShock * 0.55
      + core * 0.95 + crossArm * 0.55 + cracks * 0.45 + ember * 0.45
      + pillar * 0.30, 0.0, 1.0);
  alpha *= fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.1 巡视：四象限闪现的传送特效，appear=0 消散 / appear=1 出现；紫色裂口 + 收缩/扩散环 + 符文 + 故障条 + 鬼火
vec4 bzPatrolWarp(vec2 q, float appear, float R, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  vec3 base = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 bone = vec3(0.95, 0.90, 1.0);
  // appear=1：环向外扩散；appear=0：环向中心收缩消散
  float k = mix(1.0 - t, t, step(0.5, appear));
  float rr = R * (0.12 + 0.88 * k);
  float d = abs(r - rr);
  float ring = exp(-(d * d) / 0.025);
  float innerD = abs(r - rr * 0.55);
  float ring2 = exp(-(innerD * innerD) / 0.020) * 0.55;
  // 垂直裂口（闪现的裂缝）
  float slit = exp(-(q.x * q.x) / 0.012) * (1.0 - smoothstep(R * 0.75, R, abs(q.y)));
  // 旋转死亡符文环（巡视的权柄印记）
  float ringRune = exp(-((r - R * 0.58) * (r - R * 0.58)) / 0.008)
                 * step(0.55, fract(ang * 12.0 + tm * 3.0));
  // 像素故障横条（呼应 Bzmdr 赛博故障风）
  float bars = 0.0;
  float slice = floor(q.y * 6.0 + tm * 12.0);
  float bar = step(0.78, bzHash(vec2(slice, floor(tm * 20.0))));
  bars = bar * exp(-(q.x * q.x) / 0.09) * (1.0 - smoothstep(R * 0.80, R, abs(q.y)));
  // 中心传送爆闪
  float fd = (t - 0.06) / 0.10;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.14) * flash;
  // 稀疏鬼火
  vec2 gp = q * 3.0;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = bzHash(gi + floor(tm * 7.0));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.84, eh);
  ember *= smoothstep(0.12, 0.30, r) * (1.0 - smoothstep(R * 0.80, R, r));
  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);

  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.64, 1.0, t));
  vec3 col = base * (ring * 0.55 + ring2 * 0.45 + slit * 0.65 + ringRune * 0.45
      + bars * 0.35 + core * 0.30);
  col += light * (ring * 0.45 + slit * 0.55 + ringRune * 0.35 + bars * 0.25
      + ember * 0.35 + core * 0.85);
  col += bone * (core * 0.30 + slit * 0.15);
  float alpha = clamp(ring * 0.75 + ring2 * 0.50 + slit * 0.65 + ringRune * 0.40
      + bars * 0.30 + core * 0.90 + ember * 0.40, 0.0, 1.0);
  alpha *= fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.2 气爆斩：目标位置 3x5 矩形区域（横竖随机）的交叉气刃 + 矩形冲击波 + 长轴气浪 + 鬼火
vec4 bzQiBurst(vec2 q, float hx, float hy, float t, float tm) {
  hx = max(hx, 1.0);
  hy = max(hy, 1.0);
  vec2 n = q / vec2(hx, hy);
  float rn = max(abs(n.x), abs(n.y));
  float ang = atan(q.y, q.x);
  float r = length(q);
  vec3 base = uColors.rgb;
  vec3 light = uColors2.rgb;
  vec3 bone = vec3(0.95, 0.90, 1.0);
  float inside = 1.0 - smoothstep(0.96, 1.04, rn);

  // 3x5 矩形边界（横竖随机由 hx/hy 决定）
  float edgeD = rn - 1.0;
  float edge = exp(-(edgeD * edgeD) / 0.006);
  float edgeSoft = exp(-(edgeD * edgeD) / 0.06) * 0.35;
  float ticks = edge * step(0.55, fract(ang * 14.0 - tm * 2.6));

  // 交叉双气刃（矩形内 X 形斩击）
  float d1 = abs(n.x - n.y);
  float d2 = abs(n.x + n.y);
  float blade = max(exp(-(d1 * d1) / 0.005), exp(-(d2 * d2) / 0.005)) * inside;
  float crossBand = (exp(-(n.x * n.x) / 0.020) + exp(-(n.y * n.y) / 0.020)) * inside * 0.55;

  // 沿长轴推进的气浪
  float wave = clamp(t / 0.62, 0.0, 1.0);
  float longPos = mix(n.y, n.x, step(hy, hx));
  float sweepPos = mix(-0.95, 0.95, wave);
  float sweep = exp(-((longPos - sweepPos) * (longPos - sweepPos)) / 0.035) * inside;

  // 矩形 + 圆形冲击波
  float sr = 0.18 + 0.88 * wave;
  float rectShock = exp(-((rn - sr) * (rn - sr)) / 0.022)
                  * (1.0 - smoothstep(0.62, 1.0, t));
  float maxHalf = max(hx, hy);
  float circleShock = exp(-((r - maxHalf * sr) * (r - maxHalf * sr)) / 0.025)
                    * (1.0 - smoothstep(0.62, 1.0, t)) * 0.55;

  // 中心气爆闪
  float fd = (t - 0.05) / 0.11;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.35) * flash * inside;

  // 稀疏鬼火微粒
  vec2 gp = q * 3.0;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = bzHash(gi + floor(tm * 7.0));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.82, eh);
  ember *= smoothstep(0.12, 0.30, r) * inside;
  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);

  float slashFade = smoothstep(0.0, 0.06, t) * (1.0 - smoothstep(0.38, 0.78, t));
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.64, 1.0, t));
  vec3 col = base * (edge * 0.60 + edgeSoft * 0.35 + blade * 0.75 * slashFade
      + crossBand * 0.55 * slashFade + sweep * 0.55 + rectShock * 0.55
      + circleShock * 0.35 + core * 0.25);
  col += light * (edge * 0.25 + ticks * 0.50 + blade * 0.65 * slashFade
      + crossBand * 0.40 * slashFade + sweep * 0.45 + rectShock * 0.50
      + circleShock * 0.30 + ember * 0.35 + core * 0.85);
  col += bone * (blade * 0.22 * slashFade + core * 0.35);
  float alpha = clamp(edge * 0.85 + edgeSoft * 0.35 + ticks * 0.50
      + blade * 0.85 * slashFade + crossBand * 0.50 * slashFade + sweep * 0.55
      + rectShock * 0.70 + circleShock * 0.35 + core * 0.90 + ember * 0.40,
      0.0, 1.0);
  alpha *= fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.3 流星：小陨石风格，屏幕空间从左上角斜向飞向目标点（local/size/target 均为屏幕 UI 像素）
// 不规则小型岩块 + 熔融裂纹 + 白热边缘 + 短尾焰 + 碎屑，全部由代码生成
vec4 bzMeteorFall(vec2 local, vec2 size, vec2 target, float t, float tm) {
  vec2 start = vec2(0.0, 0.0);
  vec2 d = target - start;
  float L = max(length(d), 1.0);
  vec2 dir = d / L;
  vec2 perp = vec2(-dir.y, dir.x);
  vec2 rel = local - start;
  float along = dot(rel, dir);
  float vRaw = dot(rel, perp);
  float headPos = L * clamp(t, 0.0, 1.0);
  float tailLen = min(L * 0.46, 150.0);
  float dHead = along - headPos; // 负值在头部后方
  // 正常直线陨石尾焰（不左右扭动）
  float v = abs(vRaw);
  float trail = smoothstep(-tailLen, -tailLen * 0.28, dHead)
              * (1.0 - smoothstep(-0.3, 0.5, dHead));
  float width = mix(1.2, 6.5, smoothstep(-tailLen, 0.0, dHead));
  float body = exp(-(v * v) / (width * width)) * trail;
  float flame = exp(-(v * v) / (width * width * 0.40)) * trail;
  float glow = exp(-(v * v) / (width * width * 9.0)) * trail;
  // 陨石头部：小型不规则岩块 + 熔融裂纹 + 白热边缘（不再用星形头部）
  vec2 hv = local - (start + dir * headPos);
  float hd = length(hv);
  float hang = atan(hv.y, hv.x);
  float rockR = 8.0 * (0.86 + 0.10 * sin(hang * 3.0)
               + 0.04 * sin(hang * 7.0));
  float rock = 1.0 - smoothstep(rockR * 0.82, rockR, hd);
  float rockEdge = smoothstep(rockR * 0.68, rockR * 0.95, hd)
                 * (1.0 - smoothstep(rockR * 0.95, rockR * 1.10, hd));
  float crack = 1.0 - smoothstep(0.0, 0.10,
               abs(sin(hv.x * 1.5 + hv.y * 0.7)));
  crack *= rock * smoothstep(rockR * 0.15, rockR * 0.60, hd);
  float halo = exp(-(hd * hd) / 70.0);
  float hotCore = exp(-(hd * hd) / 9.0);
  // 尾随小陨石碎块（不规则发光碎屑，不再是大星形流星）
  float fragments = 0.0;
  for (int i = 0; i < 3; i += 1) {
    float fi = float(i);
    float pos = headPos - tailLen * (0.22 + 0.18 * fi);
    float lat = (fi - 1.0) * 3.0;
    vec2 fp = start + dir * pos + perp * lat;
    float fd = length(local - fp);
    float fr = 1.8 + 0.7 * fi;
    float chunk = 1.0 - smoothstep(fr * 0.55, fr, fd);
    float edge = smoothstep(fr * 0.55, fr * 0.95, fd)
               * (1.0 - smoothstep(fr * 0.95, fr * 1.15, fd));
    fragments += chunk * (0.55 - 0.10 * fi) + edge * 0.35;
  }
  // 尾焰火花/碎屑（像素点阵）
  vec2 gp = local * 0.14;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float sh = bzHash(gi + floor(tm * 22.0));
  float sparks = (1.0 - smoothstep(0.0, 0.24, length(gf))) * step(0.80, sh);
  sparks *= exp(-(v * v) / (width * width * 4.0)) * trail;
  // 起点闪光与终点预热
  float startFlash = exp(-(dot(rel, rel)) / 180.0) * (1.0 - smoothstep(0.0, 0.22, t));
  vec2 gv = local - target;
  float targetGlow = exp(-(dot(gv, gv)) / 120.0) * smoothstep(0.72, 1.0, t) * 0.40;
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.90, 1.0, t));
  // 完全参考示例图的青绿色流星配色：深青外晕、薄荷绿尾焰、白热星头
  vec3 rockDark = vec3(0.025, 0.10, 0.085);
  vec3 base = vec3(0.06, 0.46, 0.38);
  vec3 light = vec3(0.36, 1.0, 0.80);
  vec3 bone = vec3(1.0, 1.0, 1.0);
  vec3 hot = vec3(0.72, 1.0, 0.90);
  vec3 col = rockDark * rock
      + base * (body * 0.70 + glow * 0.35 + halo * 0.30
      + fragments * 0.20 + targetGlow * 0.50);
  col += light * (flame * 0.65 + body * 0.35 + halo * 0.45 + rockEdge * 0.75
      + crack * 0.70 + fragments * 0.45 + sparks * 0.55 + startFlash * 0.45);
  col += bone * (hotCore * 0.85 + crack * 0.45 + rockEdge * 0.40 + flame * 0.15
      + fragments * 0.30);
  col += hot * (flame * 0.22 + hotCore * 0.20 + crack * 0.25);
  float alpha = clamp(rock * 0.95 + body * 0.70 + flame * 0.35 + glow * 0.25
      + halo * 0.45 + hotCore * 0.85 + crack * 0.55 + rockEdge * 0.55
      + fragments * 0.55 + sparks * 0.50 + startFlash * 0.35 + targetGlow * 0.25,
      0.0, 1.0) * fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.3 流星落地冲击：紫色/骨白爆闪 + 冲击波 + 放射火花 + 裂地 + 鬼火
vec4 bzMeteorImpact(vec2 q, float R, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  vec3 base = vec3(0.06, 0.46, 0.38);
  vec3 light = vec3(0.38, 1.0, 0.82);
  vec3 bone = vec3(1.0, 1.0, 1.0);
  float wave = clamp(t / 0.65, 0.0, 1.0);
  float sr = R * (0.12 + 0.95 * wave);
  float shock = exp(-((r - sr) * (r - sr)) / 0.020)
              * (1.0 - smoothstep(0.60, 1.0, t));
  float shock2 = exp(-((r - sr * 0.55) * (r - sr * 0.55)) / 0.016)
               * (1.0 - smoothstep(0.60, 1.0, t)) * 0.60;
  float fd = (t - 0.04) / 0.09;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.16) * flash;
  // 放射火星/裂地
  float spokes = 1.0 - smoothstep(0.0, 0.07, abs(sin(ang * 9.0 + 0.25 * sin(tm * 6.0))));
  spokes *= smoothstep(0.10, 0.28, r) * (1.0 - smoothstep(R * 0.85, R, r))
          * (1.0 - smoothstep(0.30, 0.90, t));
  // 星形冲击
  float star = (exp(-(q.y * q.y) / 0.024) + exp(-(q.x * q.x) / 0.024))
             * (1.0 - smoothstep(R * 0.80, R * 1.02, max(abs(q.x), abs(q.y))))
             * smoothstep(0.02, 0.18, t) * (1.0 - smoothstep(0.38, 0.85, t));
  // 鬼火微粒
  vec2 gp = q * 3.2;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float eh = bzHash(gi + floor(tm * 9.0));
  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.80, eh);
  ember *= smoothstep(0.10, 0.30, r) * (1.0 - smoothstep(R * 0.82, R, r));
  ember *= 0.5 + 0.5 * sin(tm * 12.0 + eh * 25.0);
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.68, 1.0, t));
  vec3 col = base * (shock * 0.55 + shock2 * 0.40 + spokes * 0.55 + star * 0.45
      + core * 0.30 + ember * 0.30);
  col += light * (shock * 0.55 + shock2 * 0.35 + spokes * 0.50 + star * 0.40
      + ember * 0.40 + core * 0.85);
  col += bone * (core * 0.45 + star * 0.30);
  float alpha = clamp(shock * 0.75 + shock2 * 0.50 + spokes * 0.60 + star * 0.55
      + core * 0.95 + ember * 0.40, 0.0, 1.0) * fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.6-2.9：强魔裂空风格紫色空间裂隙（基于 bzRiftTear）
vec4 bzMixRift(vec4 a, vec4 b) {
  float sum = a.a + b.a;
  if (sum < 0.001) return vec4(0.0);
  return vec4((a.rgb * a.a + b.rgb * b.a) / sum, clamp(sum, 0.0, 1.0));
}

// 四芒星闪光：沿 dir 的长芒 + 垂直方向的短芒（用于妖星头部 / 星源）
float bzStar4(vec2 p, vec2 dir, float longA, float shortA) {
  float u = abs(dot(p, dir));
  float v = abs(dot(p, vec2(-dir.y, dir.x)));
  return exp(-sqrt(u / max(longA, 0.001)) * 1.35 - sqrt(v / max(shortA, 0.001)) * 1.35);
}

// 2.6 上行妖星：150° 扇形 5 颗带紫色星轨的妖星（白热四芒星头 + 尾迹 + 星尘）
vec4 bzStarVolley(vec2 q, float len, float spread, float count, float aim, float t, float tm) {
  vec4 acc = vec4(0.0);
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.72, 1.0, t));
  for (int i = 0; i < 5; i += 1) {
    float fi = float(i);
    if (fi < count) {
      // 每条星轨的实际长度：前 4 条在 uRayLens，第 5 条在 uParams.z；缺省回退 len
      float rl = len;
      if (i == 0) rl = uRayLens.x;
      if (i == 1) rl = uRayLens.y;
      if (i == 2) rl = uRayLens.z;
      if (i == 3) rl = uRayLens.w;
      if (i == 4) rl = uParams.z;
      if (rl < 0.6) rl = max(len, 0.6);
      float head = rl * smoothstep(0.0, 0.72, t);
      float a = aim - spread * 0.5 + spread * fi / max(count - 1.0, 1.0);
      vec2 dir = vec2(cos(a), sin(a));
      float along = dot(q, dir);
      float across = dot(q, vec2(-dir.y, dir.x));
      if (along > 0.05 && along < rl + 0.4) {
        float hd = along - head;
        float tailLen = rl * 0.75;
        float tail = smoothstep(-tailLen, -0.20, hd) * (1.0 - smoothstep(-0.05, 0.35, hd));
        float width = mix(0.10, 0.30, smoothstep(-tailLen, 0.0, hd));
        float beam = exp(-(across * across) / (width * width)) * tail;
        float star = bzStar4(vec2(hd, across), vec2(1.0, 0.0), 0.62, 0.34);
        float ray = exp(-(across * across) / 0.0025)
                  * smoothstep(0.05, 0.35, along)
                  * (1.0 - smoothstep(rl - 0.3, rl + 0.2, along));
        float dust = step(0.82, bzHash(vec2(floor(along * 5.0 + fi * 3.0),
                        floor(across * 12.0 + tm * 6.0 + fi))))
                   * exp(-(across * across) / (width * width * 3.0));
        float a0 = clamp((beam * 0.65 + star * 0.95 + ray * 0.30 + dust * 0.35) * fade,
                        0.0, 1.0);
        vec3 c0 = uColors.rgb * (beam * 0.55 + ray * 0.45 + dust * 0.25)
                + uColors2.rgb * (beam * 0.35 + star * 0.75 + dust * 0.45 + ray * 0.15)
                + vec3(1.0) * (star * 0.45);
        acc = bzMixRift(acc, vec4(c0, a0));
      }
    }
  }
  // Boss 脚下的妖星源
  float rr = length(q);
  float originFade = (1.0 - smoothstep(0.35, 0.95, t)) * fade;
  float originStar = bzStar4(q, vec2(0.0, 1.0), 1.0, 0.55);
  float originCore = exp(-(rr * rr) / 0.12) * originFade;
  vec3 originCol = mix(uColors.rgb, uColors2.rgb, 0.5) * originStar
                 + vec3(1.0) * originCore;
  float originA = clamp(originStar * 0.55 * originFade + originCore * 0.90, 0.0, 1.0);
  acc = bzMixRift(acc, vec4(originCol, originA));
  return acc;
}

// 2.7 祸不单行：连续三次错位落下的 3x3 方形灾厄 + 中心十字震爆
vec4 bzAftershock(vec2 q, float R, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  float rn = max(abs(q.x), abs(q.y)) / max(R, 0.001);
  vec4 acc = vec4(0.0);
  for (int i = 0; i < 3; i += 1) {
    float fi = float(i);
    float tt = clamp((t - fi * 0.13) / 0.56, 0.0, 1.0);
    if (t > fi * 0.13 && tt < 1.0) {
      float rad = mix(0.50, 1.10, tt);
      float edge = exp(-((rn - rad) * (rn - rad)) / 0.020)
                  * (1.0 - smoothstep(0.55, 1.0, tt));
      float ticks = edge * step(0.52, fract(ang * (14.0 + fi * 5.0) + tm * 2.4 + fi * 0.7));
      float fd = (tt - 0.07) / 0.12;
      float flash = exp(-fd * fd);
      float core = exp(-(r * r) / (0.20 + fi * 0.04)) * flash;
      float armW = 0.045 + 0.015 * fi;
      float cross = (exp(-(q.y * q.y) / (armW * armW)) + exp(-(q.x * q.x) / (armW * armW)))
                  * (1.0 - smoothstep(R * 0.75, R * 1.05, max(abs(q.x), abs(q.y))))
                  * (1.0 - smoothstep(0.35, 0.9, tt));
      float a0 = clamp((edge * 0.85 + ticks * 0.40 + cross * 0.45 + core * 0.85)
                  * (1.0 - smoothstep(0.6, 1.0, tt)), 0.0, 1.0);
      vec3 c0 = uColors.rgb * (edge * 0.60 + ticks * 0.35 + cross * 0.30)
              + uColors2.rgb * (edge * 0.35 + ticks * 0.45 + cross * 0.55 + core * 0.85)
              + vec3(1.0) * (core * 0.35);
      acc = bzMixRift(acc, vec4(c0, a0));
    }
  }
  return acc;
}

// 2.8 最终审判：5x5 大范围四向空间裂隙 + 方形符文边界 + 冲击波
// 2.8 最终审判：紫色审判之剑自上而下落进 5x5 法阵，符文边界与冲击波环绕
vec4 bzFinalJudgment(vec2 q, float R, float t, float tm) {
  float fall = smoothstep(0.0, 0.34, t);
  float y = q.y - mix(-R * 0.95, 0.0, fall);
  float bx = abs(q.x);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.68, 1.0, t));
  // 审判之剑剑身（下端收尖）
  float bladeHalf = R * 0.15 * (1.0 - smoothstep(R * 0.20, R * 0.92, y));
  float bladeMask = smoothstep(-R * 0.95, -R * 0.72, y)
                  * (1.0 - smoothstep(R * 0.82, R * 1.0, y));
  float blade = (1.0 - smoothstep(bladeHalf * 0.70, bladeHalf, bx)) * bladeMask;
  float bladeCore = (1.0 - smoothstep(bladeHalf * 0.10, bladeHalf * 0.45, bx)) * bladeMask;
  // 护手与剑柄
  float gy = y + R * 0.55;
  float guardW = R * 0.62;
  float guard = (1.0 - smoothstep(R * 0.045, R * 0.10, abs(gy)))
              * (1.0 - smoothstep(guardW * 0.72, guardW, bx));
  float hilt = (1.0 - smoothstep(R * 0.045, R * 0.075, bx))
             * smoothstep(-R * 1.05, -R * 0.90, y)
             * (1.0 - smoothstep(-R * 0.62, -R * 0.50, y));
  float aura = (1.0 - smoothstep(0.0, R * 0.38, bx)) * bladeMask * 0.35;
  // 5x5 审判法阵边界 + 旋转符文
  float rn = max(abs(q.x), abs(q.y)) / max(R, 0.001);
  float edge = exp(-((rn - 1.0) * (rn - 1.0)) / 0.014);
  float ticks = edge * step(0.55, fract(ang * 16.0 - tm * 2.8));
  float ringR = R * 0.82;
  float ring = exp(-((r - ringR) * (r - ringR)) / 0.025);
  float rune = ring * step(0.50, fract(ang * 20.0 + tm * 2.4));
  // 落剑冲击波
  float wave = clamp(t / 0.65, 0.0, 1.0);
  float sr = R * (0.12 + 0.94 * wave);
  float shock = exp(-((r - sr) * (r - sr)) / 0.030)
              * (1.0 - smoothstep(0.58, 1.0, t)) * 0.60;
  float fd = (t - 0.05) / 0.10;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.28) * flash;
  vec3 deep = vec3(0.015, 0.0, 0.05);
  vec3 col = deep * blade * 0.85
           + uColors.rgb * (blade * 0.35 + aura * 0.45 + guard * 0.55 + hilt * 0.45
               + edge * 0.35 + ring * 0.30 + shock * 0.35 + rune * 0.25)
           + uColors2.rgb * (bladeCore * 0.95 + guard * 0.35 + hilt * 0.30
               + ticks * 0.45 + rune * 0.40 + shock * 0.35 + core * 0.85)
           + vec3(1.0) * (bladeCore * 0.45 + core * 0.40);
  float alpha = clamp(blade * 0.95 + aura * 0.40 + guard * 0.75 + hilt * 0.65
      + edge * 0.55 + ticks * 0.35 + ring * 0.30 + rune * 0.35 + shock * 0.50
      + core * 0.85, 0.0, 1.0) * fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.8 最终审判锁定打击：半径 2 的紫色审判刀光（十字 / X 形斩击）
vec4 bzFinalStrike(vec2 q, float R, float isX, float t, float tm) {
  vec2 a = q;
  if (isX > 0.5) {
    a = vec2(q.x + q.y, q.x - q.y) * 0.70710678;
  }
  float u = abs(a.x);
  float v = abs(a.y);
  float w = R * 0.11;
  float armH = exp(-(v * v) / (w * w))
             * (1.0 - smoothstep(R * 0.78, R * 1.03, u))
             * smoothstep(0.0, 0.25, u);
  float armV = exp(-(u * u) / (w * w))
             * (1.0 - smoothstep(R * 0.78, R * 1.03, v))
             * smoothstep(0.0, 0.25, v);
  float blade = max(armH, armV);
  float wc = R * 0.035;
  float coreH = exp(-(v * v) / (wc * wc)) * (1.0 - smoothstep(R * 0.72, R * 1.0, u));
  float coreV = exp(-(u * u) / (wc * wc)) * (1.0 - smoothstep(R * 0.72, R * 1.0, v));
  float bladeCore = max(coreH, coreV);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float ring = exp(-((r - R * 0.85) * (r - R * 0.85)) / 0.020);
  float rune = ring * step(0.52, fract(ang * 18.0 - tm * 2.6));
  float wave = clamp(t / 0.60, 0.0, 1.0);
  float sr = R * (0.15 + 0.92 * wave);
  float shock = exp(-((r - sr) * (r - sr)) / 0.020)
              * (1.0 - smoothstep(0.55, 1.0, t));
  float fd = (t - 0.05) / 0.10;
  float flash = exp(-fd * fd);
  float center = exp(-(r * r) / 0.14) * flash;
  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.62, 1.0, t));
  vec3 col = uColors.rgb * (blade * 0.55 + ring * 0.25 + shock * 0.35)
           + uColors2.rgb * (blade * 0.45 + bladeCore * 0.85 + rune * 0.35
               + shock * 0.35 + center * 0.80)
           + vec3(1.0) * (bladeCore * 0.55 + center * 0.40);
  float alpha = clamp(blade * 0.85 + bladeCore * 0.75 + ring * 0.30 + rune * 0.30
      + shock * 0.45 + center * 0.80, 0.0, 1.0) * fade;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.9 末日：紫色蚀日（黑日 + 日冕）+ 从天而降的末日光柱 + 冲击波 + 裂地
vec4 bzDoomsday(vec2 q, float hx, float hy, float t, float tm) {
  hx = max(hx, 0.5);
  hy = max(hy, 0.5);
  float nx = q.x / hx;
  float ny = q.y / hy;
  float rn = max(abs(nx), abs(ny));
  float inside = 1.0 - smoothstep(0.94, 1.01, rn);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float R = min(hx, hy);
  // 紫蚀黑日
  float er = r / max(R * 0.58, 0.001);
  float blackSun = (1.0 - smoothstep(0.32, 0.62, er)) * inside;
  float eclipse = exp(-((er - 1.0) * (er - 1.0)) / 0.045) * inside;
  float coronaA = 0.5 + 0.5 * sin(ang * 9.0 + tm * 4.0);
  float corona = coronaA * coronaA * coronaA
               * exp(-((er - 1.18) * (er - 1.18)) / 0.22) * inside;
  // 三根末日光柱从上方落下
  float pillars = 0.0;
  for (int i = 0; i < 3; i += 1) {
    float fi = float(i);
    float xoff = (fi - 1.0) * hx * 0.58;
    float w = hx * (0.085 + 0.025 * fi);
    float fall = fract(t * 0.75 + fi * 0.23);
    float beam = exp(-((q.x - xoff) * (q.x - xoff)) / (w * w))
               * smoothstep(-hy, -hy * 0.35, q.y)
               * (1.0 - smoothstep(hy * 0.15, hy * 0.75, q.y));
    pillars += beam * (0.55 + 0.45 * fall);
  }
  pillars *= inside;
  // 末日冲击波
  float wave = clamp(t / 0.65, 0.0, 1.0);
  float sr = 0.12 + 0.95 * wave;
  float rr = length(vec2(nx, ny));
  float shock = exp(-((rr - sr) * (rr - sr)) / 0.025)
              * (1.0 - smoothstep(0.55, 1.0, t)) * 0.55;
  // 裂地
  float crack = 1.0 - smoothstep(0.0, 0.075,
      abs(sin(ang * 8.0 + 0.35 * sin(ang * 17.0 + tm * 2.5))));
  crack *= smoothstep(0.18, 0.42, r) * (1.0 - smoothstep(R * 0.75, R * 1.05, r))
         * (1.0 - smoothstep(0.38, 0.92, t)) * inside;
  float fd = (t - 0.05) / 0.10;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / (0.40 * R * R)) * flash;
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.68, 1.0, t));
  vec3 deep = vec3(0.015, 0.0, 0.05);
  vec3 col = deep * blackSun * 0.90
           + uColors.rgb * (blackSun * 0.25 + eclipse * 0.65 + corona * 0.80
               + pillars * 0.55 + shock * 0.35 + crack * 0.35)
           + uColors2.rgb * (eclipse * 0.45 + corona * 0.55 + pillars * 0.65
               + shock * 0.40 + crack * 0.30 + core * 0.85);
  float alpha = clamp(blackSun * 0.85 + eclipse * 0.75 + corona * 0.60
      + pillars * 0.65 + shock * 0.45 + crack * 0.45 + core * 0.85,
      0.0, 1.0) * fade * inside;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 2.9 末日蓄力：原地死灵符环 + 向心魂流 + 上升魂柱
vec4 bzDoomsdayCharge(vec2 q, float R, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  float ringR = R * 0.72;
  float ring = exp(-((r - ringR) * (r - ringR)) / 0.015);
  float rune = ring * step(0.55, fract(ang * 16.0 + tm * 3.0));
  float pillar = exp(-(q.x * q.x) / 0.05)
      * smoothstep(-R, -R * 0.20, q.y)
      * (1.0 - smoothstep(-0.05, 0.35, q.y));
  float stream = max(0.0, 0.5 + 0.5 * sin(ang * 8.0 + r * 5.0 + tm * 4.0));
  stream = stream * stream * stream
      * smoothstep(0.10, 0.25, r) * (1.0 - smoothstep(R * 0.60, R * 0.95, r));
  float core = exp(-(r * r) / 0.10) * (0.5 + 0.5 * sin(tm * 8.0));
  float fade = smoothstep(0.0, 0.08, t) * (1.0 - smoothstep(0.85, 1.0, t));
  vec3 col = uColors.rgb * (ring * 0.50 + stream * 0.60 + pillar * 0.40 + core * 0.30)
      + uColors2.rgb * (rune * 0.50 + stream * 0.35 + pillar * 0.35 + core * 0.80);
  float alpha = clamp(ring * 0.55 + rune * 0.45 + stream * 0.55 + pillar * 0.40
      + core * 0.80, 0.0, 1.0) * fade;
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

// 3.0 临终礼物：整场一个巨大的紫红警告区域；仅安全点所在格保持透明（无绿色高亮、无倒计时点）
vec4 bzLastGiftWarning(vec2 local, vec2 size, vec2 safePos, float safeHalf, float turns, float t, float tm) {
  // 安全点：按格子正方形挖空，整格不显示预警，也不做任何高亮
  vec2 sd = abs(local - safePos);
  float safeIn = 1.0 - smoothstep(safeHalf * 0.88, safeHalf * 1.04, max(sd.x, sd.y));

  // 整张地图铺一层大警告色，带缓慢呼吸与轻微扫描，避免看起来像分散小格
  float pulse = 0.5 + 0.5 * sin(tm * 3.2);
  float scan = 0.5 + 0.5 * sin(local.y * 0.11 + tm * 5.0);
  vec2 c = local - size * 0.5;
  vec2 n = c / max(size.y, 1.0);
  float edge = max(abs(n.x), abs(n.y)) * 2.0;
  float alpha = (0.30 + 0.07 * pulse + 0.03 * scan + 0.07 * smoothstep(0.60, 1.0, edge)) * (1.0 - safeIn);
  vec3 dangerCol = mix(vec3(0.28, 0.02, 0.20), vec3(0.55, 0.08, 0.56), pulse);

  if (alpha < 0.003) return vec4(0.0);
  return vec4(dangerCol, clamp(alpha, 0.0, 1.0));
}

// 3.0 临终礼物结算：9x9 紫红死亡波 + 安全点绿色屏障
vec4 bzLastGiftBlast(vec2 q, float R, float sx, float sy, float t, float tm) {
  float r = length(q);
  float ang = atan(q.y, q.x);
  float rn = max(abs(q.x), abs(q.y)) / max(R, 0.001);
  float inside = 1.0 - smoothstep(0.96, 1.04, rn);
  float wave = clamp(t / 0.65, 0.0, 1.0);
  float sr = R * (0.10 + 0.92 * wave);
  float shock = exp(-((r - sr) * (r - sr)) / 0.06)
              * (1.0 - smoothstep(0.55, 1.0, t));
  float shock2 = exp(-((r - sr * 0.62) * (r - sr * 0.62)) / 0.04)
               * (1.0 - smoothstep(0.55, 1.0, t)) * 0.55;
  float fd = (t - 0.05) / 0.10;
  float flash = exp(-fd * fd);
  float core = exp(-(r * r) / 0.60) * flash;
  float deathWave = smoothstep(0.0, 0.5, wave)
                  * (1.0 - smoothstep(0.60, 1.0, t)) * inside * 0.18;
  float ring = exp(-((r - R * 0.78) * (r - R * 0.78)) / 0.04)
             * (1.0 - smoothstep(0.60, 1.0, t));
  float ticks = ring * step(0.55, fract(ang * 18.0 + tm * 2.0));
  // 安全点屏障
  vec2 s = q - vec2(sx, sy);
  float sd = length(s);
  float ward = exp(-((sd - 0.62) * (sd - 0.62)) / 0.04);
  float wardCore = exp(-(sd * sd) / 0.24);
  float wardTick = ward * step(0.50, fract(atan(s.y, s.x) * 8.0 - tm * 2.5));
  float safeMask = 1.0 - smoothstep(0.55, 0.95, sd);
  vec3 dangerCol = mix(vec3(0.35, 0.05, 0.30), vec3(0.55, 0.12, 0.75),
                       0.5 + 0.5 * sin(tm * 5.0));
  vec3 safeCol = mix(vec3(0.30, 1.0, 0.60), vec3(0.95, 1.0, 0.95), ward);
  float dAlpha = clamp(shock * 0.70 + shock2 * 0.45 + core * 0.75
      + deathWave + ticks * 0.35, 0.0, 1.0) * (1.0 - safeMask * 0.80);
  float sAlpha = clamp(ward * 0.90 + wardCore * 0.35 + wardTick * 0.35, 0.0, 1.0);
  vec3 col = dangerCol * dAlpha + vec3(1.0) * core * 0.20 + safeCol * sAlpha;
  float alpha = clamp(dAlpha + sAlpha + core * 0.15, 0.0, 1.0);
  if (alpha < 0.004) return vec4(0.0);
  col /= max(alpha, 0.001);
  return vec4(clamp(col, 0.0, 1.0), alpha);
}

// 3.0 临终礼物：全屏终结冲击（不白屏、不闪屏；紫黑暗角 + 冲击波 + 符文 + 安全点绿盾）
vec4 bzLastGiftBlastScreen(vec2 local, vec2 size, vec2 center, vec2 safePos, float safeR, float t, float tm) {
  vec2 c = local - center;
  float r = length(c);
  float maxR = length(size) * 0.65;
  vec2 n = (local - size * 0.5) / max(size.y, 1.0);
  float edge = max(abs(n.x), abs(n.y)) * 2.0;
  float wave = clamp(t, 0.0, 1.0);
  float sr = maxR * (0.05 + 0.95 * wave);
  float ring = exp(-((r - sr) * (r - sr)) / (maxR * maxR * 0.008))
             * (1.0 - smoothstep(0.60, 1.0, t));
  float ring2 = exp(-((r - sr * 0.62) * (r - sr * 0.62)) / (maxR * maxR * 0.005))
              * (1.0 - smoothstep(0.60, 1.0, t)) * 0.55;
  float glow = exp(-(r * r) / (maxR * maxR * 0.18))
              * (1.0 - smoothstep(0.55, 1.0, t)) * 0.65;
  float vignette = smoothstep(0.30, 1.05, edge) * (0.30 + 0.14 * sin(tm * 5.0));
  float ang = atan(c.y, c.x);
  float runes = smoothstep(0.55, 1.0, sin(ang * 12.0 + r * 0.08 + tm * 3.0) * 0.5 + 0.5)
              * exp(-(r * r) / (maxR * maxR * 0.25))
              * (1.0 - smoothstep(0.60, 1.0, t)) * 0.25;
  // 安全点绿色屏障
  vec2 s = local - safePos;
  float sd = length(s);
  safeR = max(safeR, 6.0);
  float safeMask = 1.0 - smoothstep(safeR * 0.55, safeR * 0.95, sd);
  float ward = exp(-((sd - safeR * 0.70) * (sd - safeR * 0.70)) / (safeR * safeR * 0.020));
  float wardCore = exp(-(sd * sd) / (safeR * safeR * 0.18));
  float wardTick = ward * step(0.50, fract(atan(s.y, s.x) * 8.0 + tm * 2.0));
  vec3 dangerCol = mix(vec3(0.28, 0.03, 0.24), vec3(0.55, 0.12, 0.78),
                       0.5 + 0.5 * sin(tm * 5.0));
  vec3 safeCol = mix(vec3(0.30, 1.0, 0.60), vec3(0.95, 1.0, 0.95), ward);
  float dAlpha = clamp(ring * 0.80 + ring2 * 0.50 + glow * 0.55 + vignette + runes,
      0.0, 1.0) * (1.0 - safeMask * 0.80) * (1.0 - smoothstep(0.78, 1.0, t));
  float sAlpha = clamp(ward * 0.90 + wardCore * 0.35 + wardTick * 0.35, 0.0, 1.0);
  float coreA = exp(-(r * r) / (maxR * maxR * 0.02))
              * (1.0 - smoothstep(0.20, 0.70, t)) * 0.50;
  vec3 col = dangerCol * dAlpha + vec3(0.55, 0.20, 0.80) * coreA + safeCol * sAlpha;
  float alpha = clamp(dAlpha + sAlpha + coreA * 0.40, 0.0, 1.0);
  if (alpha < 0.004) return vec4(0.0);
  col /= max(alpha, 0.001);
  return vec4(clamp(col, 0.0, 1.0), alpha);
}

// 3.0 临终礼物：与地图融为一体的半透明全地图时钟（紫黑暗色背景、仅 5 个倒计时点）
vec4 bzLastGiftClock(vec2 local, vec2 size, float turns, float tm) {
  vec2 c = local - size * 0.5;
  float r = length(c);
  float R = min(size.x, size.y) * 0.40;
  float ang = atan(c.y, c.x);
  float ring = exp(-((r - R) * (r - R)) / (R * R * 0.0018));
  float inner = exp(-((r - R * 0.86) * (r - R * 0.86)) / (R * R * 0.0012)) * 0.50;
  // 只有 5 个倒计时点；随剩余回合变暗
  float dots = 0.0;
  for (int i = 0; i < 5; i += 1) {
    float fi = float(i);
    float a = -1.5707963 + fi * 1.25663706;
    vec2 dp = vec2(cos(a), sin(a)) * R * 0.72;
    float d = length(c - dp);
    float lit = (fi < turns - 0.5) ? 1.0 : 0.20;
    dots += exp(-(d * d) / (R * R * 0.0030)) * lit;
  }
  // 半透明表针（不是点，仅线条）
  float handA = -1.5707963 + turns * 1.25663706;
  vec2 hd = vec2(cos(handA), sin(handA));
  float along = dot(c, hd);
  float across = abs(dot(c, vec2(-hd.y, hd.x)));
  float hand = exp(-(across * across) / (R * R * 0.0006))
             * smoothstep(R * 0.05, R * 0.25, along)
             * (1.0 - smoothstep(R * 0.55, R * 0.62, along));
  float handA2 = -1.5707963 + turns * 0.6283185;
  vec2 hd2 = vec2(cos(handA2), sin(handA2));
  float along2 = dot(c, hd2);
  float across2 = abs(dot(c, vec2(-hd2.y, hd2.x)));
  float hand2 = exp(-(across2 * across2) / (R * R * 0.0007))
              * smoothstep(R * 0.04, R * 0.20, along2)
              * (1.0 - smoothstep(R * 0.34, R * 0.40, along2));
  // 像地图背景一样的暗紫色半透明表盘
  float face = (1.0 - smoothstep(R * 0.90, R, r)) * 0.16;
  float rune = ring * step(0.55, fract(ang * 20.0 + tm * 0.6)) * 0.35;
  vec3 mapDark = vec3(0.050, 0.030, 0.100);
  vec3 mapPurple = vec3(0.30, 0.19, 0.46);
  vec3 mapLight = vec3(0.58, 0.43, 0.82);
  vec3 col = mapDark * face
           + mapPurple * (ring * 0.55 + inner * 0.30 + rune * 0.30
               + hand * 0.45 + hand2 * 0.32)
           + mapLight * (dots * 0.55);
  float alpha = clamp(face * 0.55 + ring * 0.30 + inner * 0.18 + rune * 0.18
      + dots * 0.38 + hand * 0.22 + hand2 * 0.16, 0.0, 1.0) * 0.62;
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  float rE = length(q);
  float ang = atan(q.y, q.x);

  if (uMode > 23.5) {
    // 3.0 全地图半透明时钟
    return bzLastGiftClock(local, uSize, uParams.x, t);
  }
  if (uMode > 22.5) {
    // 3.0 临终礼物全屏终结冲击
    return bzLastGiftBlastScreen(local, uSize, vec2(uParams.x, uParams.y),
        vec2(uParams.z, uParams.w), uAim, t, tm);
  }
  if (uMode > 21.5) {
    // 3.0 临终礼物：9x9 死亡波 + 安全点屏障
    return bzLastGiftBlast(q, max(uParams.x, 1.0), uParams.y, uParams.z, t, tm);
  }
  if (uMode > 20.5) {
    // 3.0 临终礼物：全屏预警 + 安全点
    return bzLastGiftWarning(local, uSize, vec2(uParams.x, uParams.y),
        uParams.z, uParams.w, t, tm);
  }
  if (uMode > 19.5) {
    // 2.9 末日蓄力
    return bzDoomsdayCharge(q, max(uParams.x, 0.8), t, tm);
  }
  if (uMode > 18.5) {
    // 2.9 末日范围裂隙风暴
    return bzDoomsday(q, max(uParams.x, 0.5), max(uParams.y, 0.5), t, tm);
  }
  if (uMode > 17.5) {
    // 2.8 最终审判锁定十字/X 打击
    return bzFinalStrike(q, max(uParams.x, 0.5), uParams.y, t, tm);
  }
  if (uMode > 16.5) {
    // 2.8 最终审判 5x5 大裂隙
    return bzFinalJudgment(q, max(uParams.x, 0.5), t, tm);
  }
  if (uMode > 15.5) {
    // 2.7 祸不单行 3x3 十字裂隙
    return bzAftershock(q, max(uParams.x, 0.5), t, tm);
  }
  if (uMode > 14.5) {
    // 2.6 上行妖星 5 条裂隙射线
    return bzStarVolley(q, max(uParams.x, 0.5), uParams.y, uParams.w, uAim, t, tm);
  }
  if (uMode > 13.5) {
    // 2.3 流星落地冲击
    return bzMeteorImpact(q, max(uParams.x, 0.8), t, tm);
  }
  if (uMode > 12.5) {
    // 2.3 流星下落（屏幕空间，从左上角到目标点）
    return bzMeteorFall(local, uSize, vec2(uParams.x, uParams.y), t, tm);
  }
  if (uMode > 11.5) {
    // 2.2 气爆斩：3x5 矩形区域交叉气刃 + 冲击波
    return bzQiBurst(q, max(uParams.x, 1.0), max(uParams.y, 1.0), t, tm);
  }
  if (uMode > 10.5) {
    // 2.1 巡视：四象限轮巡闪现（消散/出现）
    return bzPatrolWarp(q, uParams.y, max(uParams.x, 1.0), t, tm);
  }
  if (uMode > 9.5) {
    // 2.0 劲爆开头杀：5x5 范围震荡专用大阵（方形边界 + 冲击波 + 裂地 + 亡魂）
    return bzIntroSlam(q, max(uParams.x, 2.0), t, tm);
  }
  if (uMode > 8.5) {
    // 1.2 十方斩：强魔裂空风格紫色空间撕裂十字（横/竖两道裂缝）
    vec2 pqR = floor(local - uSize * 0.5) / max(uCell, 1.0);
    float armHalf = max(uParams.x, 0.5);
    vec4 hR = bzRiftTear(pqR.x, pqR.y, armHalf, uAim + 1.7, t, tm);
    vec4 vR = bzRiftTear(pqR.y, pqR.x, armHalf, uAim + 4.3, t, tm);
    float aR = max(hR.a, vR.a);
    if (aR < 0.01) return vec4(0.0);
    vec3 colR = (hR.rgb * hR.a + vR.rgb * vR.a) / max(hR.a + vR.a, 0.001);
    return vec4(clamp(colR, 0.0, 1.0), clamp(aR, 0.0, 1.0));
  }
  if (uMode > 7.5) {
    // 命中处短促紫色斩击弧光（Roger SwordSlashFx 风格）
    vec2 pq0 = (floor(q * uCell) + 0.5) / uCell;
    return bzSlashImpact(pq0, uAim, t);
  }
  if (uMode > 6.5) {
    // 1.4 剑气：3 道像素对齐的紫色弧形光刃，沿预警格的实际角度/长度
    // 像素对齐（1px 中心）与 Roger 的 SwordFxShader.swordPixel 一致
    vec2 pq = (floor(q * uCell) + 0.5) / uCell;
    vec4 q0 = bzQiSlash(pq, uRays.x, uRayLens.x, t);
    vec4 q1 = bzQiSlash(pq, uRays.y, uRayLens.y, t);
    vec4 q2 = bzQiSlash(pq, uRays.z, uRayLens.z, t);
    vec4 q3 = bzQiSlash(pq, uRays.w, uRayLens.w, t);
    float a = max(max(q0.a, q1.a), max(q2.a, q3.a));
    if (a < 0.01) return vec4(0.0);
    float sum = q0.a + q1.a + q2.a + q3.a;
    vec3 col = (q0.rgb * q0.a + q1.rgb * q1.a + q2.rgb * q2.a + q3.rgb * q3.a) / max(sum, 0.001);
    return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));
  }

  // line/line2 = 细光痕（高斯核）；soft = 外围柔光；R = 该模式的爆发半径（格）
  float line = 0.0;
  float line2 = 0.0;
  float soft = 0.0;
  float R = 1.0;
  if (uMode < 0.5) {
    // 十字：横/竖两条细光（穿过中心，臂长 uParams.x）
    float h = uParams.x;
    float w = 0.06;
    float dH = max(abs(q.y) - w, abs(q.x) - h);
    float dV = max(abs(q.x) - w, abs(q.y) - h);
    float d = min(dH, dV);
    line = exp(-(d * d) / 0.0400);
    soft = exp(-(d * d) / 0.2000);
    R = h;
  } else if (uMode < 1.5) {
    // X：两条对角细光（穿过中心）
    float h = uParams.x * 1.42;
    float w = 0.06;
    vec2 a = vec2(q.x + q.y, q.x - q.y) * 0.70710678;
    float d1 = max(abs(a.y) - w, abs(a.x) - h);
    float d2 = max(abs(a.x) - w, abs(a.y) - h);
    float d = min(d1, d2);
    line = exp(-(d * d) / 0.0400);
    soft = exp(-(d * d) / 0.2000);
    R = h;
  } else if (uMode < 2.5) {
    // 矩形范围：改为圆形爆裂（不画矩形框）；半径取包围区域最大半宽
    R = max(uParams.x, uParams.y);
    float d = rE - R;
    line = exp(-(d * d) / 0.0900) * 0.65;
    soft = exp(-(d * d) / 0.3000) * 0.40;
  } else if (uMode < 3.5) {
    // 环：外环 + 一淡内环
    R = uParams.y;
    float d = rE - R;
    float d2 = rE - mix(uParams.x, uParams.y, 0.55);
    line = exp(-(d * d) / 0.0225);
    line2 = exp(-(d2 * d2) / 0.0225) * 0.55;
    soft = exp(-(d * d) / 0.3000) * 0.35;
  } else if (uMode < 4.5) {
    // 扇形（预留）：外弧细线 + 中心爆
    R = uParams.x;
    float d = rE - R;
    line = exp(-(d * d) / 0.0225);
  } else if (uMode < 5.5) {
    // 射线：细紫射线（宽度约 0.12 格）
    R = uParams.x;
    float best = 1000.0;
    float n = max(uParams.w, 1.0);
    float stepA = uParams.y / max(n - 1.0, 1.0);
    for (int i = 0; i < 8; i += 1) {
      float fi = float(i);
      if (fi < n) {
        float a = uAim - uParams.y * 0.5 + fi * stepA;
        float da = abs(mod(ang - a + 3.14159265, 6.2831853) - 3.14159265);
        best = min(best, da * max(rE, 0.35) - 0.06);
      }
    }
    float d = max(best, rE - uParams.x);
    line = exp(-(d * d) / 0.0400);
    soft = exp(-(d * d) / 0.2000);
  } else {
    // 大阵：外环 + 内环 + 中心爆（不填充整个圆）
    R = uParams.x;
    float d = rE - R;
    float d2 = rE - R * 0.55;
    line = exp(-(d * d) / 0.0225);
    line2 = exp(-(d2 * d2) / 0.0225) * 0.65;
    soft = exp(-(d * d) / 0.3000) * 0.35;
  }

  // 向外扩散的细环（仅爆裂/环/大阵）
  float shock = 0.0;
  if ((uMode > 1.5 && uMode < 3.5) || uMode > 5.5) {
    float sr = R * (0.30 + 0.85 * t);
    float sd = rE - sr;
    shock = exp(-(sd * sd) / 0.0225) * (1.0 - smoothstep(0.35, 1.0, t));
  }

  // 中心爆闪 + 淡入淡出 + 轻微像素颗粒
  float fd = (t - 0.08) / 0.12;
  float flash = exp(-fd * fd);
  float center = exp(-(rE * rE) / 0.4900) * flash;
  float fadeOut = 1.0 - smoothstep(0.40, 1.0, t);
  float fadeIn = smoothstep(0.0, 0.03, t);
  float pulse = 0.85 + 0.15 * sin(tm * 6.0 + rE * 2.0);
  float grain = 0.88 + 0.12 * bzHash(floor(local / 2.0));

  // 紫色为主：lines/shock/soft 为紫，center 为淡紫白；无填充色块
  vec3 col = uColors.rgb * (line * 0.75 + line2 * 0.55 + shock * 0.45 + soft * 0.15)
           + uColors2.rgb * (line * 0.35 + center * 1.0 + shock * 0.15);
  float a = clamp((line * 0.95 + line2 * 0.65 + shock * 0.55 + soft * 0.15 + center * 0.95) * pulse, 0.0, 1.0);
  a *= fadeIn * fadeOut * grain;
  return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));
}
