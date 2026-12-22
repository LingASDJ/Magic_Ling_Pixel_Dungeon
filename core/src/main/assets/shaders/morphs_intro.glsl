uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;

// 墨菲斯（墨菲厄斯 / Morpheus · 梦神 / 梦境的剧团长）开场底幕：
// “梦雾入梦 → 梦境剧场开幕 → 梦神在聚光灯下显形 → 谢幕醒来”。
//
// 主题：墨菲斯是游戏中唯一的外神级 Boss，也是希腊神话中的梦神；在本作中祂是古堡剧院的剧团长。
// 因此这场出场是一场“在梦中开演的戏剧”：
//   - 开场是剧场的厚重梦幕（紫绒幕布 + 金色滚边 + 梦月徽记），而不是 BZMDR 的死亡纺轮/魂流；
//   - 幕布向两侧拉开，露出星海、弯月、梦泡、星云与梦涡构成的“梦境舞台”；
//   - 舞台有台口帷幔、追光、脚灯与星海地板；墨菲斯从舞台中央的梦窗/聚光中由虚到实显形；
//   - 结束后幕布合拢谢幕，梦幕褪去，回到古堡星系背景与正式战斗。
// 保留的星海/弯月/梦泡/星云/梦涡与关卡现有的 GalaxyBackGround 星空调色一致，不替换现有梦境玩法与背景。
//
// 时间线（与 MorphsIntroFx 的时间比例对齐）：
//   0.00~0.10：现实场景 → 紫色梦雾涌起，闭合的梦幕/台口淡入（未开幕）；
//   0.10~0.30：梦幕向两侧拉开（演出开幕），星海舞台、弯月、梦泡、星云与梦涡亮起；
//   0.28~0.48：标题 PNG 由星尘凝聚（MorphsTitleShader），副标题淡入；
//   0.46~0.58：舞台中央梦窗/聚光打开，梦神墨菲斯由虚到实显形（0.48~0.62）；
//   0.64~0.86：梦幕合拢谢幕，梦境淡出；标题散作星尘（0.64~0.80）；
//   0.86~0.99：梦幕/梦雾淡去，回到现实场景（Boss 已在场）；1.0 结束。

float mpHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

vec2 mpHash2(vec2 p) {
  return vec2(mpHash(p), mpHash(p + 37.7));
}

// 闪烁星点：按格子随机放置，阈值筛掉一部分，按时间明灭。
float mpStar(vec2 q, float scale, float seed, float threshold, float tm) {
  vec2 gp = q * scale;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float h = mpHash(gi + seed);
  vec2 sp = (mpHash2(gi + seed + 3.1) - 0.5) * 0.55;
  vec2 d = gf - sp;
  float dd = dot(d, d);
  float core = 1.0 - smoothstep(0.0, 0.0045, dd);
  float tw = 0.40 + 0.60 * sin(tm * (1.1 + 1.9 * h) + h * 31.0);
  return core * tw * step(threshold, h);
}

vec2 mpNorm(vec2 local, vec2 size) {
  vec2 q = (local / max(size, vec2(1.0)) - 0.5) * 2.0;
  // 以屏幕长边为 1.0，保证圆/弯月/梦泡/梦窗在横竖屏都不被拉扁。
  q *= size / max(size.x, size.y);
  return q;
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float t = clamp(uProgress, 0.0, 1.0);
  float tm = uTime;
  vec2 size = max(uSize, vec2(1.0));
  vec2 s = local / size;                                   // 0..1 屏幕坐标（幕布/台口用）
  vec2 q = mpNorm(local, size);                            // 以长边归一化的中心坐标
  float r = length(q);
  float ang = atan(q.y, q.x);

  // ============================================================
  // 1) 时间线
  // ============================================================
  // 幕布开合：0 = 闭合，1 = 完全拉开；开场拉开，谢幕合拢。
  float openT = smoothstep(0.10, 0.30, t);
  float closeT = smoothstep(0.66, 0.86, t);
  float opening = openT * (1.0 - closeT);
  // 整层底幕的显隐：梦雾中淡入，谢幕时淡出回到现实。
  float layerAlpha = smoothstep(0.0, 0.10, t) * (1.0 - smoothstep(0.86, 0.99, t));
  // 梦境元素的显隐：随开幕亮起，谢幕前淡出。
  float dreamFade = smoothstep(0.10, 0.30, t) * (1.0 - smoothstep(0.68, 0.88, t));

  // 调色：紫绒/金色台口 + 与 GalaxyBackGround 一致的蓝紫金星空。
  vec3 cNight = vec3(0.012, 0.014, 0.050);
  vec3 cIndigo = vec3(0.09, 0.10, 0.33);
  vec3 cViolet = vec3(0.32, 0.18, 0.58);
  vec3 cPink = vec3(0.72, 0.35, 0.86);
  vec3 cMoon = vec3(0.96, 0.91, 0.78);
  vec3 cGold = vec3(0.96, 0.78, 0.42);
  vec3 cStarBlue = vec3(0.78, 0.84, 1.00);
  vec3 cStarGold = vec3(1.00, 0.84, 0.55);
  vec3 cStarViolet = vec3(0.88, 0.66, 1.00);
  vec3 cCurtDark = vec3(0.10, 0.020, 0.12);
  vec3 cCurt = vec3(0.34, 0.07, 0.28);
  vec3 cCurtHi = vec3(0.62, 0.20, 0.46);
  vec3 cValDark = vec3(0.09, 0.018, 0.11);
  vec3 cVal = vec3(0.28, 0.06, 0.24);
  vec3 cMist = vec3(0.20, 0.12, 0.36);

  // ============================================================
  // 2) 梦境星海：星点 / 弯月 / 星云 / 梦涡 / 梦泡
  // ============================================================
  vec2 sq = q + vec2(tm * 0.004, tm * 0.002);
  float s1 = mpStar(sq, 6.0, 1.7, 0.55, tm) * 0.85;
  float s2 = mpStar(sq * 1.37 + vec2(0.23, 0.41), 9.0, 5.3, 0.62, tm) * 0.55;
  float s3 = mpStar(sq * 1.91 + vec2(0.61, 0.17), 13.0, 9.9, 0.70, tm) * 0.38;
  vec3 starCol = (cStarBlue * s1 + cStarGold * s2 + cStarViolet * s3) * dreamFade;

  // 右上弯月（月牙为两圆相减）；竖屏时下移并略向内收，避免被幕布裁切或压到标题。
  float moonScreenX = (size.x < size.y) ? 0.77 : 0.805;
  float moonScreenY = (size.x < size.y) ? 0.36 : 0.31;
  vec2 moonPos = (vec2(moonScreenX, moonScreenY) - 0.5) * 2.0 * (size / max(size.x, size.y));
  vec2 mq = q - moonPos;
  float mr = length(mq);
  float moonDisc = 1.0 - smoothstep(0.118, 0.128, mr);
  vec2 bitePos = mq - vec2(0.058, -0.020);
  float moonBite = 1.0 - smoothstep(0.106, 0.116, length(bitePos));
  float crescent = max(0.0, moonDisc - moonBite) * dreamFade;
  float moonHalo = exp(-(mr * mr) / 0.060) * 0.38 * dreamFade;

  // 星云
  float nebA = 0.5 + 0.5 * sin(q.x * 2.6 + tm * 0.14 + sin(q.y * 2.1 - tm * 0.09));
  float nebB = 0.5 + 0.5 * sin(q.x * 4.3 - q.y * 3.0 - tm * 0.20);
  float neb = nebA * 0.65 + nebB * 0.35;

  // 双旋臂梦涡（柔和，无刻度）
  float armA = 0.5 + 0.5 * sin(ang * 2.0 + r * 5.0 - tm * 0.35);
  float armB = 0.5 + 0.5 * sin(ang * 3.0 - r * 4.0 + tm * 0.25);
  float swirl = armA * armB;
  swirl *= smoothstep(0.10, 0.45, r) * (1.0 - smoothstep(0.80, 1.20, r));
  swirl *= dreamFade;

  // 上升的梦泡（7 个循环，缓慢上浮并左右摇摆）
  float bubbles = 0.0;
  for (int i = 0; i < 7; i++) {
    float fi = float(i);
    vec2 seed = mpHash2(vec2(fi * 3.7 + 1.0, fi * 7.1 + 2.0));
    float bx = mix(-0.75, 0.75, seed.x) + 0.06 * sin(tm * 0.6 + fi * 2.1);
    float yBase = fract(seed.y + tm * (0.035 + 0.015 * fi));
    float by = mix(0.95, -0.95, yBase);
    float rad = 0.040 + 0.055 * fract(seed.x * 7.3 + seed.y * 3.1);
    float d = length(q - vec2(bx, by));
    float rim = 1.0 - smoothstep(0.0, rad * 0.28, abs(d - rad));
    float fill = (1.0 - smoothstep(0.0, rad, d)) * 0.30;
    float hi = 1.0 - smoothstep(0.0, rad * 0.28,
        length(q - vec2(bx - rad * 0.35, by - rad * 0.35)));
    float fade = smoothstep(0.0, 0.15, yBase) * (1.0 - smoothstep(0.85, 1.0, yBase));
    bubbles += (rim * 0.85 + fill + hi * 0.55) * fade;
  }
  bubbles *= dreamFade * 1.15;

  // ============================================================
  // 3) 梦境舞台：星海 / 星海地板 / 脚灯 / 追光
  // ============================================================
  // 舞台地平线（略低于画面中心，Boss 显形于其上方中央）。
  float horizon = 0.665 + 0.012 * sin(s.x * 5.0 + tm * 0.3);
  float floorMask = smoothstep(horizon - 0.010, horizon + 0.035, s.y);
  float depth = clamp((s.y - horizon) / (1.0 - horizon), 0.0, 1.0);
  vec3 floorCol = mix(vec3(0.055, 0.030, 0.11), vec3(0.16, 0.07, 0.22), depth);
  // 地板木纹/星纹
  float plank = 0.5 + 0.5 * sin(s.x * 38.0 + sin(s.y * 6.0 + tm * 0.2) * 1.5);
  floorCol *= 0.80 + 0.20 * plank;
  // 舞台前沿金边
  float lipD = (s.y - horizon) / 0.008;
  floorCol += cGold * exp(-(lipD * lipD)) * 0.55;
  // 舞台中央聚光池
  float poolX = (s.x - 0.5) / 0.30;
  float poolY = (s.y - 0.70) / 0.15;
  float pool = exp(-(poolX * poolX + poolY * poolY));
  pool *= 0.75 + 0.25 * sin(tm * 0.8 + s.y * 7.0);
  floorCol += vec3(0.95, 0.78, 0.56) * pool * 0.30;
  // 脚灯：舞台前沿一排暖金色小灯
  float fxs = s.x * 10.0;
  float fxf = fract(fxs) - 0.5;
  float fy = (s.y - 0.945) / 0.020;
  float bulb = exp(-(fxf * fxf * 110.0 + fy * fy * 4.0));
  float bulbGlow = exp(-(fxf * fxf * 18.0 + fy * fy * 1.4)) * 0.35;

  // 梦境合成
  vec3 dream = cNight;
  dream += mix(cIndigo, cViolet, nebB) * (0.20 + 0.34 * neb);
  dream += mix(cViolet, cPink, 0.5) * swirl * 0.30;
  dream += starCol * 1.25;
  dream += mix(cMoon, cPink, 0.20) * crescent * 1.05;
  dream += cMoon * moonHalo * (0.30 + 0.70 * dreamFade);
  dream += mix(vec3(0.72, 0.80, 0.98), cPink, 0.40) * bubbles * 0.95;
  // 星海地板覆盖下半屏；保留上方星海/弯月/梦泡
  dream = dream * (1.0 - floorMask) + floorCol * floorMask;
  // 脚灯只在舞台亮起时可见
  dream += vec3(1.0, 0.82, 0.48) * ((bulb * 0.90 + bulbGlow) * floorMask * dreamFade);

  // 追光：主光柱从舞台顶中央落到中央，两侧交叉光柱营造剧场舞台感。
  float beamW = 0.045 + 0.20 * s.y;
  float beam = 1.0 - smoothstep(0.0, beamW, abs(s.x - 0.5));
  beam *= smoothstep(-0.02, 0.14, s.y) * (1.0 - smoothstep(0.62, 0.95, s.y));
  beam *= 0.55 + 0.45 * (0.5 + 0.5 * sin(tm * 0.6 + s.y * 7.0));
  float sb1 = abs((s.x - 0.5) - (0.33 - 0.52 * s.y));
  float sb2 = abs((s.x - 0.5) + (0.33 - 0.52 * s.y));
  float sideW = 0.035 + 0.08 * s.y;
  float side = (exp(-(sb1 / sideW) * (sb1 / sideW))
              + exp(-(sb2 / sideW) * (sb2 / sideW))) * 0.5;
  side *= smoothstep(0.0, 0.18, s.y) * (1.0 - smoothstep(0.55, 0.90, s.y));
  dream += vec3(0.96, 0.84, 0.66) * ((beam * 0.22 + side * 0.13) * dreamFade);

  // ============================================================
  // 4) 梦神显形：中央梦窗（月窗/聚光圈）
  // ============================================================
  float rev = smoothstep(0.46, 0.58, t);
  float holeFade = 1.0 - smoothstep(0.72, 0.86, t);
  float holeOpen = smoothstep(0.455, 0.50, t);
  float holeR = 0.26 * rev;
  float hR = max(holeR, 0.002);
  // 透明梦窗：让底下的 Boss 与真实星系背景透出来（MorphsIntroFx 在 0.48 后显示 Boss）。
  float hole = (1.0 - smoothstep(holeR - 0.10, holeR + 0.025, r)) * holeOpen * holeFade;
  hole = clamp(hole, 0.0, 1.0);
  // 梦窗边缘的旋转月弧与放射星芒
  float rimD = (r - hR) / 0.035;
  float gateRim = exp(-(rimD * rimD)) * holeFade * smoothstep(0.46, 0.52, t);
  float gateArc = 0.55 + 0.45 * sin(ang * 6.0 - r * 7.0 - tm * 1.2);
  float rayA = 0.5 + 0.5 * cos(ang * 12.0 - tm * 0.9 + sin(r * 9.0));
  float rays = rayA * rayA;
  rays *= rays;
  rays *= rays;
  rays *= smoothstep(hR * 0.7, hR * 1.3, r) * (1.0 - smoothstep(hR * 1.4, hR * 2.4, r));
  dream += vec3(1.0, 0.84, 0.58) * ((gateRim * (0.45 + 0.55 * gateArc) + rays * 0.35) * dreamFade);

  // ============================================================
  // 5) 梦幕 / 台口：紫绒幕布 + 金色滚边 + 星纹 + 梦月徽记
  // ============================================================
  // 幕布内缘：闭合时盖满全屏，开幕时向两侧收拢，谢幕时重新合拢。
  float gapHalf = mix(-0.04, 0.37, opening);
  float foldWave = 0.012 * sin(s.y * 11.0 + tm * 0.8)
                 + 0.006 * sin(s.y * 23.0 - tm * 0.5);
  float edge = gapHalf + foldWave;
  float dc = abs(s.x - 0.5);
  float curtain = smoothstep(edge - 0.010, edge + 0.012, dc);
  // 闭合态补满中间，避免幕布正中漏缝
  float closedCover = 1.0 - smoothstep(0.0, 0.12, opening);
  curtain = max(curtain, closedCover);
  // 绒布褶皱明暗
  float pan = min(s.x, 1.0 - s.x);
  float fa = 0.5 + 0.5 * sin(pan * 54.0 + s.y * 3.0 + tm * 0.35);
  float fb = 0.5 + 0.5 * sin(pan * 21.0 - s.y * 2.0 + tm * 0.20);
  float shade = 0.45 + 0.38 * fa + 0.17 * fb;
  vec3 curtainCol = mix(cCurtDark, cCurt, shade);
  curtainCol = mix(curtainCol, cCurtHi, clamp((shade - 0.62) / 0.38, 0.0, 1.0) * 0.55);
  // 内缘金色滚边
  float trimD = (dc - edge) / 0.012;
  curtainCol += cGold * exp(-(trimD * trimD)) * 0.85;
  // 幕布金线星纹
  float emb = mpStar(sq, 8.0, 23.0, 0.86, tm)
            + 0.6 * mpStar(sq * 1.63 + vec2(0.13, 0.57), 12.0, 41.0, 0.90, tm);
  curtainCol += cGold * (emb * dreamFade * 0.75);
  // 闭合时的梦月徽记（开幕后随幕布分开，谢幕合拢时重新出现）
  vec2 ep = q - vec2(0.0, -0.08);
  float emDisc = 1.0 - smoothstep(0.115, 0.125, length(ep));
  vec2 eb = ep - vec2(0.055, -0.035);
  float emBite = 1.0 - smoothstep(0.100, 0.110, length(eb));
  float emblem = max(0.0, emDisc - emBite);
  vec2 sp = q - vec2(0.0, -0.12);
  float emStar = exp(-(dot(sp, sp)) / 0.00035);
  float emblemVis = curtain * (1.0 - smoothstep(0.0, 0.35, opening));
  curtainCol += vec3(1.0, 0.86, 0.55) * ((emblem * 0.55 + emStar * 0.90) * emblemVis);

  // 幕布覆盖梦境舞台
  vec3 col = dream * (1.0 - curtain) + curtainCol * curtain;

  // 台口上方帷幔（金色波浪边 + 褶皱）
  float valEdge = 0.075 + 0.012 * sin(s.x * 18.0 + 1.0) + 0.006 * sin(s.x * 37.0);
  float valance = 1.0 - smoothstep(valEdge - 0.006, valEdge + 0.006, s.y);
  float vfold = 0.5 + 0.5 * sin(s.x * 47.0 + tm * 0.25) + 0.25 * sin(s.x * 19.0 - tm * 0.15);
  float vshade = 0.45 + 0.40 * vfold;
  vec3 valCol = mix(cValDark, cVal, vshade);
  float vt = (s.y - valEdge) / 0.008;
  valCol += cGold * exp(-(vt * vt)) * 0.85;
  col = col * (1.0 - valance) + valCol * valance;

  // 梦雾：为舞台/幕布边缘罩上一层流动的紫雾（与现有梦境紫调一致）
  float mistD = 0.35 + 0.65 * smoothstep(0.35, 1.05, r);
  float mistN = 0.55 + 0.45 * sin(q.x * 4.0 + tm * 0.35) * sin(q.y * 3.3 - tm * 0.25);
  col = mix(col, cMist, 0.16 * mistD * mistN);

  col = clamp(col, 0.0, 1.0);

  // 透明梦窗处让 Boss 透出；其余区域铺满梦幕/梦境舞台；开场淡入、谢幕淡出。
  float alpha = layerAlpha * (1.0 - 0.96 * hole);
  alpha = clamp(alpha, 0.0, 1.0);

  return vec4(col, alpha);
}
