uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;

// 墨菲斯（墨菲厄斯 / Morpheus · 古堡的东道主 / 梦神）开场全屏遮罩：
// “梦魇入梦 → 古堡在梦中苏醒 → 群眼睁开、血月蚀空 → 梦神自巨眼之瞳中降临 → 梦醒收束”。
//
// 主题：墨菲斯是古堡真正的东道主、不可名状的外神、执掌梦境的梦神。
// 本场以噩梦呈现：
//   - 古堡在噩梦中苏醒：哥特尖塔、城垛与无数猩红窗眼从黑雾中升起（东道主）；
//   - 群眼在黑暗中陆续睁开，梦泡变成带瞳仁的“梦瞳”漂浮（外神 / 梦神）；
//   - 血月被蚀、星海被梦涡拖入中央，触须般的暗影在四周蠕动（不可名状）；
//   - 画面中央睁开一只巨大的“梦神之眼”：虹膜如深渊梦涡，竖瞳中是祂的化身墨菲斯；
//   - 最后巨眼闭合、古堡沉入黑雾，梦醒回到现实与正式战斗。
// 保留星海/弯月/梦泡/星云/梦涡等现有梦境语汇，并把它们异化为噩梦；不替换关卡现有 GalaxyBackGround 与梦境玩法。
//
// 时间线（与 MorphsIntroFx 对齐）：
//   0.00~0.08：现实暗下，紫黑梦雾与零星星点渗入；
//   0.08~0.30：噩梦领域成形：古堡尖塔升起、群眼睁开、血月与星海梦涡显现；
//   0.24~0.42：标题 PNG 在墨焰/暗雾中凝聚（MorphsTitleShader），副标题淡入；
//   0.46~0.62：中央巨眼睁开，竖瞳透出底下的墨菲斯（0.48~0.64 由虚到实）；
//   0.64~0.89：巨眼闭合、古堡与梦涡沉没，标题燃尽散作余烬（0.68~0.84）；
//   0.88~0.995：噩梦褪去，回到现实场景（Boss 已在场）；1.0 结束。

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
  // 以屏幕长边为 1.0，保证圆/月/巨眼/梦泡在横竖屏都不被拉扁。
  q *= size / max(size.x, size.y);
  return q;
}

// 哥特尖塔剪影：塔身 + 尖顶；sp.y 为屏幕纵向坐标（向下增大）。
float mpTower(vec2 sp, float cx, float halfW, float topY, float spireH, float bottomY) {
  float x = abs(sp.x - cx);
  float body = (1.0 - smoothstep(halfW - 0.0035, halfW + 0.0035, x))
             * smoothstep(topY - 0.0035, topY + 0.0035, sp.y)
             * (1.0 - smoothstep(bottomY - 0.0035, bottomY + 0.0035, sp.y));
  // 尖顶：从 topY-spireH 的尖端，向下展开到 topY 的塔身宽度
  float ry = clamp((sp.y - (topY - spireH)) / spireH, 0.0, 1.0);
  float roofHalf = halfW * 1.30 * ry;
  float roof = (1.0 - smoothstep(roofHalf - 0.0035, roofHalf + 0.0035, x))
             * smoothstep(topY - spireH - 0.002, topY - spireH + 0.002, sp.y)
             * (1.0 - smoothstep(topY - 0.0035, topY + 0.0035, sp.y));
  // 塔身顶部的城垛缺口
  float merlon = 1.0 - 0.55 * smoothstep(0.55, 0.85, sin(sp.x * 170.0 + cx * 23.0));
  return max(body * merlon, roof);
}

// 哥特尖拱窗：窗洞 + 可选的内部瞳点（让古堡窗眼像在注视）。
float mpWindow(vec2 sp, float cx, float cy, float halfW, float halfH) {
  float x = abs(sp.x - cx);
  float y = sp.y - cy;
  float w = halfW * (1.0 - 0.55 * smoothstep(halfH * 0.35, halfH, y));
  float arch = 1.0 - smoothstep(w - 0.0025, w + 0.0025, x);
  float vert = smoothstep(-halfH - 0.003, -halfH + 0.003, y)
             * (1.0 - smoothstep(halfH - 0.003, halfH + 0.003, y));
  return arch * vert;
}

// 黑暗中成片睁开的“群眼”：小杏仁眼 + 瞳仁；越靠近梦神苏醒越明显。
float mpEyes(vec2 q, float scale, float seed, float openAmt, float tm) {
  vec2 gp = q * scale;
  vec2 gi = floor(gp);
  vec2 gf = fract(gp) - 0.5;
  float h = mpHash(gi + seed);
  vec2 off = (mpHash2(gi + seed + 5.7) - 0.5) * 0.55;
  vec2 d = gf - off;
  float w = 0.10 + 0.06 * mpHash(gi + seed + 9.1);
  float x = d.x / w;
  float blink = 0.55 + 0.45 * sin(tm * (0.7 + 1.2 * h) + h * 23.0);
  float op = max(openAmt * blink, 0.001);
  float lid = sqrt(max(0.0, 1.0 - x * x)) * op * 0.23;
  float inside = (1.0 - smoothstep(lid * 0.72, lid, abs(d.y)))
               * (1.0 - smoothstep(0.75, 1.0, abs(x)));
  float pupil = 1.0 - smoothstep(0.0, 0.085, length(d * vec2(1.0, 1.55)));
  float rim = max(0.0, inside - pupil);
  return step(0.74, h) * openAmt * (inside * 0.55 + pupil * 0.95 + rim * 0.30);
}

// 黑暗角落里的较大“注视者之眼”：x=暗色眼窝，y=明亮眼睑/竖瞳，让外神的注视不只靠中央巨眼。
vec2 mpWatcher(vec2 sp, vec2 pos, float w, float h, float open, float tm) {
  vec2 d = sp - pos;
  float x = d.x / w;
  float y = d.y / h;
  float op = max(open, 0.001);
  float lid = sqrt(max(0.0, 1.0 - x * x)) * op;
  float inside = (1.0 - smoothstep(lid * 0.66, lid, abs(y)))
               * (1.0 - smoothstep(0.76, 1.0, abs(x)));
  float pupil = (1.0 - smoothstep(0.0, 0.26, length(vec2(x * 2.1, y * 0.85)))) * inside;
  float lidRimD = (abs(y) - lid) / 0.16;
  float lidRim = exp(-(lidRimD * lidRimD)) * (1.0 - smoothstep(0.72, 1.0, abs(x)));
  float g = 0.5 + 0.5 * sin(tm * 3.0 + x * 9.0 + y * 5.0);
  return open * vec2(inside, lidRim * (0.55 + 0.35 * g) + pupil * 0.95 + inside * 0.10 * g);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float t = clamp(uProgress, 0.0, 1.0);
  float tm = uTime;
  vec2 size = max(uSize, vec2(1.0));
  vec2 s = local / size;                                   // 0..1 屏幕坐标（古堡/巨眼/排版用）
  vec2 q = mpNorm(local, size);                            // 以长边归一化、以屏幕中心为原点
  float r = length(q);
  float ang = atan(q.y, q.x);

  // ============================================================
  // 1) 时间线
  // ============================================================
  float layerAlpha = smoothstep(0.0, 0.08, t) * (1.0 - smoothstep(0.88, 0.995, t));
  float dreamFade = smoothstep(0.08, 0.30, t) * (1.0 - smoothstep(0.72, 0.90, t));
  float rise = smoothstep(0.06, 0.30, t);
  float eyesOpen = smoothstep(0.12, 0.34, t) * (1.0 - smoothstep(0.72, 0.90, t));
  // 巨眼：0.46~0.62 睁开，0.74~0.89 闭合；竖瞳稍晚睁开/更早收拢。
  float eyeOpen = smoothstep(0.46, 0.62, t) * (1.0 - smoothstep(0.74, 0.89, t));
  float pupilOpen = smoothstep(0.48, 0.63, t) * (1.0 - smoothstep(0.74, 0.87, t));
  // 巨眼睁开前的闭合眼缝 / 闭合后的余光
  float seamVis = smoothstep(0.28, 0.42, t) * (1.0 - smoothstep(0.46, 0.53, t));

  // 调色：深空黑紫 + 瘀伤紫 + 血色洋红/猩红 + 尸白月 + 暗金。
  vec3 cVoid = vec3(0.006, 0.004, 0.016);
  vec3 cNight = vec3(0.014, 0.012, 0.045);
  vec3 cIndigo = vec3(0.06, 0.05, 0.21);
  vec3 cViolet = vec3(0.27, 0.11, 0.44);
  vec3 cMagenta = vec3(0.66, 0.12, 0.40);
  vec3 cCrimson = vec3(0.88, 0.11, 0.17);
  vec3 cBlood = vec3(0.38, 0.025, 0.075);
  vec3 cBone = vec3(0.86, 0.83, 0.72);
  vec3 cGold = vec3(0.78, 0.56, 0.28);
  vec3 cStarBlue = vec3(0.70, 0.80, 1.00);
  vec3 cStarGold = vec3(1.00, 0.80, 0.48);
  vec3 cStarViolet = vec3(0.86, 0.62, 1.00);

  // ============================================================
  // 2) 噩梦星海：暗空 / 星云 / 梦涡 / 血月 / 星点 / 梦瞳 / 群眼
  // ============================================================
  float vig = smoothstep(0.28, 1.18, r);
  vec3 dream = mix(vec3(0.055, 0.022, 0.11), cVoid, vig);

  // 猩红/紫黑星云（噩梦云团）
  float nebA = 0.5 + 0.5 * sin(q.x * 2.2 + tm * 0.16 + sin(q.y * 1.9 - tm * 0.12));
  float nebB = 0.5 + 0.5 * sin(q.x * 4.7 - q.y * 2.8 - tm * 0.30 + sin(r * 2.1));
  float neb = nebA * 0.62 + nebB * 0.38;
  dream += mix(cIndigo, cViolet, neb) * (0.18 + 0.30 * nebB);
  dream += cMagenta * (neb * nebB) * 0.12;

  // 星海梦涡：被拖向中央巨眼的两条旋臂 + 触须状暗纹
  float armA = 0.5 + 0.5 * sin(ang * 2.0 - r * 5.6 + tm * 0.65);
  float armB = 0.5 + 0.5 * sin(ang * 3.0 + r * 4.8 - tm * 0.82);
  float swirl = armA * armB;
  swirl *= smoothstep(0.10, 0.52, r) * (1.0 - smoothstep(0.86, 1.38, r));
  swirl *= dreamFade;
  dream += mix(cViolet, cCrimson, 0.32) * swirl * 0.36;
  float tendA = 0.5 + 0.5 * sin(ang * 5.0 + sin(r * 6.5 + tm * 0.7) * 2.2 - tm * 0.55);
  float tendril = tendA * tendA * tendA * tendA;
  tendril *= smoothstep(0.22, 0.60, r) * (1.0 - smoothstep(0.95, 1.32, r)) * dreamFade;
  dream += mix(cViolet, cMagenta, 0.55) * tendril * 0.18;

  // 星点：被梦涡慢慢旋卷、偏红/偏紫
  float rot = 0.18 * dreamFade * (1.15 - r * 0.5);
  float ca = cos(rot);
  float sa = sin(rot);
  vec2 rq = vec2(q.x * ca - q.y * sa, q.x * sa + q.y * ca);
  vec2 sq = rq + vec2(tm * 0.003, tm * 0.0015);
  float s1 = mpStar(sq, 6.0, 1.7, 0.54, tm) * 0.80;
  float s2 = mpStar(sq * 1.37 + vec2(0.23, 0.41), 9.0, 5.3, 0.61, tm) * 0.50;
  float s3 = mpStar(sq * 1.91 + vec2(0.61, 0.17), 13.0, 9.9, 0.69, tm) * 0.36;
  dream += (cStarBlue * s1 + cStarGold * s2 + cStarViolet * s3) * 1.05 * dreamFade;

  // 右上血月：被蚀的暗月 + 猩红月冕 + 细月牙
  float moonX = (size.x < size.y) ? 0.77 : 0.80;
  float moonY = (size.x < size.y) ? 0.34 : 0.22;
  vec2 moonPos = (vec2(moonX, moonY) - 0.5) * 2.0 * (size / max(size.x, size.y));
  vec2 mq = q - moonPos;
  float mr = length(mq);
  float moonBody = 1.0 - smoothstep(0.078, 0.088, mr);
  vec2 bitePos = mq - vec2(0.036, -0.014);
  float moonBite = 1.0 - smoothstep(0.064, 0.074, length(bitePos));
  float crescent = max(0.0, moonBody - moonBite) * dreamFade;
  float coronaD = (mr - 0.088) / 0.024;
  float corona = exp(-(coronaD * coronaD)) * dreamFade;
  float moonHalo = exp(-(mr * mr) / 0.055) * dreamFade;
  // 暗月本体吞掉背景（日蚀般的空洞）
  dream *= 1.0 - 0.94 * moonBody * dreamFade;
  dream += mix(cCrimson, cGold, 0.35) * corona * 0.90;
  dream += mix(cBone, cCrimson, 0.30) * crescent * 1.15;
  dream += mix(cBlood, cViolet, 0.35) * moonHalo * 1.00;

  // 梦泡 → 带猩红瞳仁的“梦瞳”：仍保留梦境泡泡的圆环形态，但不再温柔
  float bubRim = 0.0;
  float bubGlow = 0.0;
  float bubGlint = 0.0;
  for (int i = 0; i < 7; i++) {
    float fi = float(i);
    vec2 seed = mpHash2(vec2(fi * 3.7 + 1.0, fi * 7.1 + 2.0));
    float bx = mix(-0.78, 0.78, seed.x) + 0.07 * sin(tm * 0.55 + fi * 2.1);
    float yBase = fract(seed.y + tm * (0.028 + 0.013 * fi));
    float by = mix(0.95, -0.95, yBase);
    float rad = 0.038 + 0.050 * fract(seed.x * 7.3 + seed.y * 3.1);
    float d = length(q - vec2(bx, by));
    float rim = 1.0 - smoothstep(0.0, rad * 0.26, abs(d - rad));
    float fill = (1.0 - smoothstep(0.0, rad, d)) * 0.10;
    float hi = 1.0 - smoothstep(0.0, rad * 0.24,
        length(q - vec2(bx - rad * 0.35, by - rad * 0.35)));
    float glint = 1.0 - smoothstep(0.0, rad * 0.12, d);
    float fade = smoothstep(0.0, 0.15, yBase) * (1.0 - smoothstep(0.85, 1.0, yBase));
    bubRim += rim * fade;
    bubGlow += (fill + hi * 0.55) * fade;
    bubGlint += glint * fade;
  }
  dream += mix(cBone, cViolet, 0.55) * bubRim * 0.42 * dreamFade;
  dream += mix(cViolet, cCrimson, 0.40) * bubGlow * 0.26 * dreamFade;
  dream += cCrimson * bubGlint * 0.75 * dreamFade;

  // 群眼：黑暗中成片睁开（外神注视）
  float eyes = mpEyes(q, 3.2, 13.0, eyesOpen, tm)
             + 0.70 * mpEyes(q * 1.55 + vec2(0.31, 0.17), 5.2, 31.0, eyesOpen, tm);
  eyes *= dreamFade * (0.55 + 0.45 * smoothstep(0.18, 0.46, t));
  dream += mix(cCrimson, cBone, 0.42) * eyes * 0.78;
  // 角落里的注视者：暗色眼窝 + 明亮眼睑/竖瞳，让“外神在看着你”更明确
  float watchOpen = smoothstep(0.16, 0.42, t) * (1.0 - smoothstep(0.70, 0.88, t));
  vec2 w1 = mpWatcher(s, vec2(0.10, 0.32), 0.060, 0.040, watchOpen, tm);
  vec2 w2 = mpWatcher(s, vec2(0.90, 0.43), 0.050, 0.034, watchOpen, tm);
  vec2 w3 = mpWatcher(s, vec2(0.17, 0.13), 0.040, 0.027, watchOpen, tm) * 0.72;
  float watchDark = (w1.x + w2.x + w3.x) * dreamFade;
  float watchBright = (w1.y + w2.y + w3.y) * dreamFade;
  dream *= 1.0 - 0.72 * watchDark;
  dream += mix(cCrimson, cBone, 0.52) * watchBright * 0.92;

  // ============================================================
  // 3) 古堡（东道主）：尖塔剪影 + 猩红窗眼 + 黑雾梦海
  // ============================================================
  float riseShift = 0.13 * (1.0 - rise);
  vec2 cs = vec2(s.x, s.y + riseShift);
  float castle = 0.0;
  castle = max(castle, mpTower(cs, 0.09, 0.042, 0.66, 0.16, 1.04));
  castle = max(castle, mpTower(cs, 0.17, 0.036, 0.59, 0.19, 1.04));
  castle = max(castle, mpTower(cs, 0.26, 0.055, 0.54, 0.22, 1.04));
  castle = max(castle, mpTower(cs, 0.35, 0.032, 0.65, 0.14, 1.04));
  castle = max(castle, mpTower(cs, 0.50, 0.085, 0.56, 0.24, 1.04));
  castle = max(castle, mpTower(cs, 0.65, 0.034, 0.64, 0.14, 1.04));
  castle = max(castle, mpTower(cs, 0.74, 0.055, 0.53, 0.23, 1.04));
  castle = max(castle, mpTower(cs, 0.83, 0.036, 0.59, 0.19, 1.04));
  castle = max(castle, mpTower(cs, 0.91, 0.042, 0.66, 0.16, 1.04));
  castle *= smoothstep(0.08, 0.22, rise) * dreamFade;

  // 窗眼：古堡的“眼睛”，猩红/暗金，随呼吸明灭
  float win = 0.0;
  win += mpWindow(cs, 0.17, 0.73, 0.010, 0.020);
  win += mpWindow(cs, 0.26, 0.68, 0.012, 0.024);
  win += mpWindow(cs, 0.26, 0.80, 0.012, 0.024);
  win += mpWindow(cs, 0.35, 0.77, 0.009, 0.018);
  win += mpWindow(cs, 0.50, 0.79, 0.016, 0.032);
  win += mpWindow(cs, 0.50, 0.92, 0.032, 0.060);
  win += mpWindow(cs, 0.65, 0.77, 0.009, 0.018);
  win += mpWindow(cs, 0.74, 0.68, 0.012, 0.024);
  win += mpWindow(cs, 0.74, 0.80, 0.012, 0.024);
  win += mpWindow(cs, 0.83, 0.73, 0.010, 0.020);
  win *= castle;
  float winPulse = 0.62 + 0.38 * sin(tm * 2.1 + s.y * 17.0 + s.x * 7.0);
  vec3 castleCol = mix(vec3(0.014, 0.010, 0.030), vec3(0.080, 0.028, 0.120),
      clamp((s.y - 0.46) / 0.50, 0.0, 1.0));
  castleCol += mix(cViolet, cCrimson, 0.35) * exp(-((s.y - 0.53) / 0.20) * ((s.y - 0.53) / 0.20)) * 0.10;
  castleCol += cCrimson * win * winPulse * 0.85;
  castleCol += cGold * win * win * 0.35;

  vec3 col = mix(dream, castleCol, castle * 0.94);

  // 黑雾梦海：古堡从翻涌的黑雾/梦海中升起
  float seaWave = sin(s.x * 6.0 + tm * 0.55) * 0.025 + sin(s.x * 13.0 - tm * 0.8) * 0.012;
  float sea = smoothstep(0.80 + seaWave, 0.96 + seaWave, s.y);
  vec3 seaCol = mix(vec3(0.012, 0.006, 0.024), vec3(0.055, 0.015, 0.075),
      clamp((s.y - 0.80) / 0.20, 0.0, 1.0));
  // 海面漂浮的血色/紫色微光
  float seaGlow = smoothstep(0.60, 1.0, s.y) * (0.5 + 0.5 * sin(s.x * 12.0 - tm * 0.9));
  seaCol += mix(cBlood, cViolet, 0.45) * seaGlow * 0.40;
  col = mix(col, seaCol, sea * dreamFade);

  // ============================================================
  // 4) 巨眼：梦神睁眼，竖瞳中显露墨菲斯
  // ============================================================
  vec2 ec = vec2(0.5, 0.50);
  float EW = (size.x < size.y) ? 0.36 : 0.31;
  float EH = (size.x < size.y) ? 0.155 : 0.175;
  vec2 ep = vec2((s.x - ec.x) / EW, (s.y - ec.y) / EH);
  float xN = clamp(ep.x, -1.0, 1.0);
  float lidH = sqrt(max(0.0, 1.0 - xN * xN));
  float aperture = eyeOpen * lidH;
  // 眼眶：睁眼时是横向杏仁眼；闭合时只留一条缝
  float eyeMask = (1.0 - smoothstep(aperture * 0.84, aperture + 0.012, abs(ep.y)))
                * (1.0 - smoothstep(0.94, 1.0, abs(ep.x)));
  eyeMask *= smoothstep(0.0, 0.10, eyeOpen);

  // 竖瞳：纵向椭圆；随显形打开，随眼闭合收拢
  float pr = length(vec2(ep.x / 0.30, ep.y / 0.88));
  float pupilMask = (1.0 - smoothstep(0.60, 0.88, pr)) * pupilOpen * eyeMask;
  pupilMask = clamp(pupilMask, 0.0, 1.0);

  // 虹膜：深渊梦涡、放射纤维、暗金环、猩红瞳孔缘
  // 虹膜是圆形（以屏幕中心为心），嵌在杏仁形眼眶里；眼眶角落留出黑血色的巩膜/眼睑。
  float ia = atan(q.y, q.x);
  float ir = r / 0.265;
  float f1 = 0.5 + 0.5 * sin(ia * 26.0 + ir * 9.0 - tm * 2.4);
  float f2 = 0.5 + 0.5 * sin(ir * 17.0 - tm * 1.7 + ia * 3.0);
  float f3 = 0.5 + 0.5 * sin(ia * 13.0 - ir * 15.0 + tm * 1.2);
  vec3 irisCol = mix(vec3(0.020, 0.008, 0.040), vec3(0.19, 0.030, 0.18), 0.28 + 0.46 * f2);
  irisCol += cCrimson * (f1 * f1 * 0.26 + f2 * 0.09);
  irisCol += mix(cViolet, cMagenta, 0.5) * f3 * 0.16;
  float goldRing = (ir - 0.66) / 0.09;
  irisCol += cGold * exp(-(goldRing * goldRing)) * 0.34;
  float rimD = (pr - 0.82) / 0.065;
  irisCol += mix(cCrimson, cGold, 0.35) * exp(-(rimD * rimD)) * 0.85;
  irisCol = mix(irisCol, vec3(0.012, 0.004, 0.014), smoothstep(0.86, 1.0, ir));
  float irisMask = 1.0 - smoothstep(0.90, 1.04, ir);
  // 巩膜：黑血色，带细血丝；让巨眼从“发光椭圆”变成真正的眼
  vec3 scleraCol = mix(vec3(0.016, 0.006, 0.018), vec3(0.15, 0.016, 0.045),
      0.32 + 0.30 * sin(ia * 9.0 + ir * 8.0 + tm * 0.6));
  scleraCol += cCrimson * (0.5 + 0.5 * sin(ia * 13.0 - ir * 20.0 + tm * 1.1)) * 0.09;
  vec3 eyeCol = mix(scleraCol, irisCol, irisMask);

  // 虹膜/巩膜覆盖（竖瞳处留给现实/墨菲斯透出）
  col = mix(col, eyeCol, eyeMask * (1.0 - pupilMask));

  // 眼睑边缘的猩红/紫光 + 眼周暗影
  float lidEdgeD = (abs(ep.y) - aperture) / 0.075;
  float lidGlow = exp(-(lidEdgeD * lidEdgeD))
                * (1.0 - smoothstep(0.82, 1.0, abs(ep.x)))
                * smoothstep(0.02, 0.20, eyeOpen);
  col += mix(cCrimson, cViolet, 0.35) * lidGlow * 0.55;
  col += cGold * exp(-(lidEdgeD * lidEdgeD * 5.0)) * 0.18 * smoothstep(0.04, 0.25, eyeOpen);
  // 眼睑压暗（让巨眼像从血肉/阴影中撑开）
  float lidShadow = smoothstep(0.0, 0.55, abs(ep.y) - aperture)
                  * (1.0 - smoothstep(0.9, 1.6, abs(ep.y)))
                  * (1.0 - smoothstep(0.75, 1.3, abs(ep.x)));
  col *= 1.0 - 0.45 * lidShadow * smoothstep(0.05, 0.30, eyeOpen);

  // 睁眼前的闭合眼缝：一道猩红细缝 + 金点，像眼皮下压着光
  float seamY = abs(s.y - 0.50);
  float seam = exp(-(seamY / 0.0045) * (seamY / 0.0045))
             * (1.0 - smoothstep(0.05, 0.21, abs(s.x - 0.5)))
             * seamVis;
  float seamGlow = exp(-(seamY / 0.018) * (seamY / 0.018))
                 * (1.0 - smoothstep(0.10, 0.30, abs(s.x - 0.5)))
                 * seamVis;
  col += cCrimson * seam * 0.80;
  col += mix(cCrimson, cViolet, 0.4) * seamGlow * 0.35;
  col += cGold * exp(-(seamY / 0.0025) * (seamY / 0.0025))
       * (1.0 - smoothstep(0.03, 0.16, abs(s.x - 0.5))) * seamVis * 0.45;

  // ============================================================
  // 5) 余烬 / 黑雾 / 暗角
  // ============================================================
  // 梦神降临时的血色余烬从两侧上浮
  float ember = 0.0;
  for (int i = 0; i < 5; i++) {
    float fi = float(i);
    vec2 sd = mpHash2(vec2(fi * 5.3 + 3.0, fi * 2.9 + 7.0));
    float ex = mix(-0.95, 0.95, sd.x);
    float ey = 0.95 - fract(sd.y + tm * (0.045 + 0.02 * fi)) * 1.9;
    vec2 ed = q - vec2(ex + 0.05 * sin(tm * 0.9 + fi * 2.3), ey);
    float glow = exp(-(ed.x * ed.x * 120.0 + ed.y * ed.y * 16.0));
    ember += glow * smoothstep(0.30, 0.55, t) * dreamFade;
  }
  col += mix(cCrimson, cGold, 0.35) * ember * 0.62;

  // 黑雾：画面四周/下缘的紫黑雾气，压住画面、突出巨眼与标题
  float mistD = 0.45 + 0.55 * smoothstep(0.40, 1.15, r);
  float mistN = 0.55 + 0.45 * sin(q.x * 4.0 + tm * 0.30) * sin(q.y * 3.1 - tm * 0.22);
  col = mix(col, cVoid, 0.28 * mistD * mistN * dreamFade);
  // 血月/巨眼呼吸般的明暗
  float pulse = 0.90 + 0.10 * sin(tm * 1.25);
  col = mix(col, cCrimson, 0.045 * (1.0 - pulse) * dreamFade);

  col = clamp(col, 0.0, 1.0);

  // 竖瞳处让底下的墨菲斯与真实星系背景透出；其余铺满噩梦；开场淡入、梦醒淡出。
  float alpha = layerAlpha * (1.0 - 0.97 * pupilMask);
  alpha = clamp(alpha, 0.0, 1.0);

  return vec4(col, alpha);
}
