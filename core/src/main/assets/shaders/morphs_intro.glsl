uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;

// 墨菲斯（墨菲厄斯 / Morpheus · 梦神 · 古堡东道主）开场全屏遮罩：
// “宇宙剧场开幕式”——星海为幕、金紫帷幕向两侧拉开，中央睁开的巨眼是剧场的“开幕之眼”。
// ----
// 画面结构：
//   - 星海舞台：星点、星云、双旋臂星系与金色聚光灯束；
//   - 开场之眼：一只被优化过的宇宙巨眼（巩膜/虹膜/竖瞳、角膜高光、虹膜星屑、眼睑边缘光）；
//     开幕阶段瞳孔在眼眶内左右上下乱转（saccade），像在打量剧场与观众；
//   - 剧院帷幕：左右丝绒幕布 + 顶部金边帷幔 + 底部脚灯；帷幕拉开后露出巨眼与星海舞台；
//   - 演出段落：0.42~0.86 由四塔依次登场（塔本体由 MorphsIntroFx 按序生成并推镜），
//     0.86~0.94 梦神墨菲斯登场；巨眼瞳孔在 0.405~0.435 放大成圆形“舞台窗口”
//     （露出现实场景/塔/墨菲斯），其余时间保持不透明；最后眼睛闭合、整层淡出。
// ----
// 竖屏适配：眼睛、帷幕、帷幔、脚灯与舞台关系均按横/竖屏分别取值，瞳孔乱转与圆形窗口在两种比例下都保持圆形。
// ----
// 时间线（与 MorphsIntroFx 对齐，总时长 9.6s）：
//   0.00~0.08：现实暗下，星海舞台与金紫帷幕渐入；
//   0.08~0.26：左右帷幕向两侧拉开，露出星海舞台与巨眼；
//   0.10~0.24：巨眼睁开；0.15~0.415 瞳孔乱转；
//   0.42~0.86：四塔依次登场（瞳孔成为圆形舞台窗口，交由相机推近每座塔）；
//   0.86~0.94：梦神墨菲斯在窗口中央登场；
//   0.94~1.00：巨眼闭合、舞台淡出，回到正式战斗场景。
// ----
// 实现约束：GLSL 1.20 / GLSL ES 1.00+ 兼容，只实现 textEffect(vec4 texel, vec2 uv, vec2 local)。
// 维护注意：Script.compile 会按 "//" + 换行分割顶点/片元源码；本文件不要出现只含 "//" 的空注释行，
// 否则片元着色器会被截断，整层会链接失败而不显示（标题着色器不经过同一分割，仍会正常显示）。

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
  // 以屏幕长边为 1.0，保证圆/眼睛/瞳孔窗口在横竖屏都不被拉扁
  q *= size / max(size.x, size.y);
  return q;
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float t = clamp(uProgress, 0.0, 1.0);
  float tm = uTime;
  vec2 size = max(uSize, vec2(1.0));
  vec2 s = local / size;                                   // 0..1 屏幕坐标
  vec2 q = mpNorm(local, size);
  float r = length(q);
  float ang = atan(q.y, q.x);
  float portrait = step(size.x, size.y);                   // 竖屏 1 / 横屏 0

  // ============================================================
  // 1) 时间线
  // ============================================================
  float layerAlpha = smoothstep(0.0, 0.07, t) * (1.0 - smoothstep(0.95, 1.0, t));
  float curtainOpen = smoothstep(0.08, 0.26, t);
  float eyeOpen = smoothstep(0.10, 0.24, t) * (1.0 - smoothstep(0.95, 1.0, t));
  float stageVis = smoothstep(0.05, 0.20, t);
  // 瞳孔乱转：巨眼睁开后、四塔登场前
  float dartEnv = smoothstep(0.15, 0.21, t) * (1.0 - smoothstep(0.38, 0.415, t));
  // 圆形舞台窗口：四塔 + 墨菲斯登场期间打开
  float portal = smoothstep(0.405, 0.435, t) * (1.0 - smoothstep(0.945, 0.975, t));

  // 调色：深空靛蓝底 + 紫罗兰/暗洋红 + 星月光 + 剧院金。
  vec3 cVoid = vec3(0.006, 0.004, 0.018);
  vec3 cNight = vec3(0.012, 0.012, 0.045);
  vec3 cIndigo = vec3(0.055, 0.065, 0.21);
  vec3 cViolet = vec3(0.28, 0.16, 0.48);
  vec3 cMagenta = vec3(0.62, 0.20, 0.48);
  vec3 cCrimson = vec3(0.82, 0.12, 0.22);
  vec3 cGold = vec3(0.95, 0.72, 0.34);
  vec3 cPale = vec3(0.95, 0.91, 0.80);
  vec3 cStarBlue = vec3(0.65, 0.78, 1.00);
  vec3 cStarGold = vec3(1.00, 0.84, 0.52);
  vec3 cStarViolet = vec3(0.82, 0.62, 1.00);

  // ============================================================
  // 2) 星海舞台：星云 / 星系旋臂 / 星点 / 金色聚光灯
  // ============================================================
  float vig = smoothstep(0.35, 1.22, r);
  vec3 stage = mix(vec3(0.050, 0.030, 0.125), cVoid, vig);

  float nebA = 0.5 + 0.5 * sin(q.x * 2.2 + tm * 0.15 + sin(q.y * 1.9 - tm * 0.11));
  float nebB = 0.5 + 0.5 * sin(q.x * 4.7 - q.y * 2.8 - tm * 0.27 + sin(r * 2.3));
  float neb = nebA * 0.62 + nebB * 0.38;
  stage += mix(cIndigo, cViolet, neb) * (0.16 + 0.28 * nebB) * stageVis;
  stage += cMagenta * (neb * nebB) * 0.10 * stageVis;

  // 星系旋臂（被舞台上的巨眼吸引）
  float armA = 0.5 + 0.5 * sin(ang * 2.0 - r * 5.6 + tm * 0.60);
  float armB = 0.5 + 0.5 * sin(ang * 3.0 + r * 4.8 - tm * 0.78);
  float swirl = armA * armB;
  swirl *= smoothstep(0.10, 0.52, r) * (1.0 - smoothstep(0.86, 1.38, r));
  stage += mix(cViolet, cGold, 0.22) * swirl * stageVis * 0.20;

  // 柔和星云带
  float nebC = 0.5 + 0.5 * sin(q.y * 5.0 + q.x * 1.8 + tm * 0.22);
  stage += mix(cStarBlue, cViolet, 0.5) * nebC * 0.05 * stageVis;

  // 三层星点，随梦涡缓缓旋转
  float rot = 0.14 * (1.15 - r * 0.5);
  float ca = cos(rot);
  float sa = sin(rot);
  vec2 rq = vec2(q.x * ca - q.y * sa, q.x * sa + q.y * ca);
  vec2 sq = rq + vec2(tm * 0.003, tm * 0.0015);
  float s1 = mpStar(sq, 6.0, 1.7, 0.54, tm) * 0.80;
  float s2 = mpStar(sq * 1.37 + vec2(0.23, 0.41), 9.0, 5.3, 0.61, tm) * 0.50;
  float s3 = mpStar(sq * 1.91 + vec2(0.61, 0.17), 13.0, 9.9, 0.69, tm) * 0.36;
  stage += (cStarBlue * s1 + cStarGold * s2 + cStarViolet * s3) * 1.05 * stageVis;

  // 剧场聚光灯：三束金色光柱自顶部斜向舞台中央，缓慢摆动
  float beams = 0.0;
  for (int i = 0; i < 3; i++) {
    float fi = float(i);
    float baseX = 0.5 + (fi - 1.0) * (0.27 + 0.05 * portrait);
    float sweep = 0.15 * sin(tm * 0.45 + fi * 1.7);
    float cx = mix(baseX, 0.5 + (fi - 1.0) * 0.13, s.y) + sweep * (0.35 + s.y);
    float w = 0.020 + s.y * 0.11;
    float bd = (s.x - cx) / w;
    float b = exp(-(bd * bd));
    b *= smoothstep(0.0, 0.14, s.y) * (1.0 - smoothstep(0.80, 0.99, s.y));
    beams += b * (0.55 + 0.45 * sin(tm * 0.8 + fi * 2.1));
  }
  stage += mix(cGold, cStarBlue, 0.28) * beams * 0.13 * stageVis;

  // ============================================================
  // 3) 开场之眼（优化版）：杏仁眼眶 / 虹膜星屑 / 挪动竖瞳 / 角膜高光
  // ============================================================
  vec2 ec = vec2(0.5, 0.5);
  // 竖屏时眼睛更高、略窄；横屏时更扁长，均保证中央圆形窗口能完整落在眼眶内
  float EW = mix(0.300, 0.355, portrait);
  float EH = mix(0.185, 0.155, portrait);
  vec2 ep = vec2((s.x - ec.x) / EW, (s.y - ec.y) / EH);

  // 眼睛睁开程度：上/下眼睑由一条杏仁形缝隙撑开
  float xN = clamp(ep.x, -1.0, 1.0);
  float lidH = sqrt(max(0.0, 1.0 - xN * xN));
  float aperture = eyeOpen * lidH;
  float eyeMask = (1.0 - smoothstep(aperture * 0.86, aperture + 0.012, abs(ep.y)))
                * (1.0 - smoothstep(0.94, 1.0, abs(ep.x)))
                * smoothstep(0.0, 0.06, eyeOpen);

  // 眼周柔光（金紫光晕）
  float auraD = length(vec2(ep.x / 1.28, ep.y / 1.55));
  float aura = exp(-(auraD * auraD)) * eyeOpen;
  stage += mix(cViolet, cGold, 0.38) * aura * 0.22;

  // ---------- 瞳孔乱转：定时随机注视目标 + 短促扫视 ----------
  float seg = tm * 2.8;
  float segI = floor(seg);
  float segF = seg - segI;
  vec2 ta = (mpHash2(vec2(segI, 7.3)) - 0.5) * 2.0;
  vec2 tb = (mpHash2(vec2(segI + 1.0, 7.3)) - 0.5) * 2.0;
  vec2 look = mix(ta, tb, smoothstep(0.72, 0.97, segF));
  // 细小的眼球震颤，让注视看起来更“活”
  look += vec2(sin(tm * 7.0), sin(tm * 5.6 + 1.2)) * 0.08;
  look = clamp(look, vec2(-1.0, -1.0), vec2(1.0, 1.0)) * dartEnv;
  vec2 pupilCenter = look * vec2(0.22, 0.34);

  // ---------- 虹膜：紫蓝星云/放射纤维/暗金星环/星屑 ----------
  float IR = 0.30;
  float ir = r / IR;
  float f1 = 0.5 + 0.5 * sin(ang * 25.0 + ir * 11.0 - tm * 2.0 + look.x * 2.0);
  float f2 = 0.5 + 0.5 * sin(ir * 19.0 - tm * 1.5 + look.y * 2.0);
  float f3 = 0.5 + 0.5 * sin(ang * 13.0 - ir * 16.0 + tm * 1.1);
  vec3 irisCol = mix(vec3(0.020, 0.012, 0.070), mix(cViolet, cStarBlue, 0.38), 0.28 + 0.50 * f2);
  irisCol += mix(cMagenta, cGold, 0.35) * (f1 * f1 * 0.30 + f2 * 0.08);
  irisCol += mix(cViolet, cGold, 0.45) * f3 * 0.13;
  float lim = (ir - 0.86) / 0.08;
  irisCol += cGold * exp(-(lim * lim)) * 0.36;
  irisCol = mix(irisCol, cVoid, smoothstep(0.95, 1.08, ir));
  irisCol += cStarGold * mpStar(q * 1.6 + look * 0.2, 9.0, 23.0, 0.84, tm) * 0.80;
  float irisMask = 1.0 - smoothstep(0.94, 1.06, ir);

  // ---------- 巩膜：深空紫黑 + 微血管 + 细小星点 ----------
  vec3 sclera = mix(vec3(0.020, 0.014, 0.060),
      mix(cIndigo, cViolet, 0.45), 0.28 + 0.26 * sin(ang * 8.0 + ir * 6.0 + tm * 0.5));
  sclera += cCrimson * (0.5 + 0.5 * sin(ang * 11.0 - ir * 16.0 + tm * 0.9)) * 0.05;
  sclera += cStarBlue * mpStar(q * 2.2 + vec2(0.2, 0.1), 11.0, 37.0, 0.84, tm) * 0.45;
  vec3 eyeCol = mix(sclera, irisCol, irisMask);

  // ---------- 竖瞳（可随注视移动）：黑瞳 + 猩红/金瞳缘 ----------
  vec2 pd = ep - pupilCenter;
  float pr = length(vec2(pd.x / 0.16, pd.y / 0.60));
  float pupilSacc = 1.0 - smoothstep(0.55, 0.90, pr);
  vec3 pupilCol = vec3(0.004, 0.003, 0.012);
  float rimS = exp(-((pr - 1.0) * (pr - 1.0)) / 0.05);
  eyeCol = mix(eyeCol, pupilCol, pupilSacc);
  eyeCol += mix(cCrimson, cGold, 0.45) * rimS * 0.50;

  // ---------- 舞台窗口：四塔/墨菲斯登场时瞳孔放大成圆形窗口 ----------
  float portalMask = 1.0 - smoothstep(0.155, 0.200, r);
  float portalRimD = (r - 0.215) / 0.022;
  eyeCol += mix(cGold, cPale, 0.35) * exp(-(portalRimD * portalRimD)) * portal * 0.95;

  // ---------- 角膜高光：随瞳孔移动的两点反光 ----------
  vec2 g1 = pupilCenter + vec2(-0.16, -0.26);
  float gd1 = length(vec2((ep.x - g1.x) / 0.16, (ep.y - g1.y) / 0.20));
  float glint1 = 1.0 - smoothstep(0.0, 0.9, gd1);
  vec2 g2 = pupilCenter + vec2(0.10, 0.34);
  float gd2 = length(vec2((ep.x - g2.x) / 0.07, (ep.y - g2.y) / 0.10));
  float glint2 = 1.0 - smoothstep(0.0, 1.0, gd2);
  eyeCol += cPale * glint1 * 0.72;
  eyeCol += cStarBlue * glint2 * 0.35;

  // ---------- 眼睑边缘光与上睑压暗 ----------
  float lidEdgeD = (abs(ep.y) - aperture) / 0.065;
  float lidGlow = exp(-(lidEdgeD * lidEdgeD))
                * (1.0 - smoothstep(0.78, 1.0, abs(ep.x)))
                * smoothstep(0.02, 0.18, eyeOpen);
  eyeCol += mix(cGold, cViolet, 0.35) * lidGlow * 0.60;
  float lidShadow = smoothstep(0.0, 0.45, abs(ep.y) - aperture)
                  * (1.0 - smoothstep(0.8, 1.4, abs(ep.y)))
                  * (1.0 - smoothstep(0.72, 1.2, abs(ep.x)));
  eyeCol *= 1.0 - 0.35 * lidShadow * smoothstep(0.03, 0.25, eyeOpen);

  vec3 col = stage;
  col = mix(col, eyeCol, eyeMask);

  // ============================================================
  // 4) 剧院帷幕 / 顶部帷幔 / 底部脚灯（压在星海与巨眼之上）
  // ============================================================
  // 左右丝绒幕布：闭合时在屏幕中线相接，随后滑向两侧成为侧幕
  float curW = mix(0.105, 0.135, portrait);
  float edgeX = mix(0.5, curW, curtainOpen);
  float leftMask = 1.0 - smoothstep(edgeX - 0.004, edgeX + 0.008, s.x);
  float rightMask = smoothstep(1.0 - edgeX - 0.008, 1.0 - edgeX + 0.004, s.x);
  float curtainMask = max(leftMask, rightMask);
  float fold = 0.5 + 0.5 * sin(s.x * 78.0 + 2.2 * sin(s.y * 5.5 + tm * 0.5));
  vec3 curtainCol = mix(vec3(0.030, 0.010, 0.075),
      mix(cViolet, cMagenta, 0.38), 0.30 + 0.35 * fold);
  curtainCol *= 0.62 + 0.38 * fold;
  curtainCol += cStarGold * mpStar(q + vec2(0.37, 0.21), 10.0, 47.0, 0.86, tm) * 0.85;
  // 幕布内侧金边
  float teL = (s.x - edgeX) / 0.008;
  float teR = (s.x - (1.0 - edgeX)) / 0.008;
  float trim = exp(-(teL * teL)) + exp(-(teR * teR));
  curtainCol += cGold * trim * 0.90;
  col = mix(col, curtainCol, curtainMask);

  // 顶部金边帷幔（舞台台口）
  float valH = mix(0.072, 0.060, portrait);
  float scallop = valH + 0.010 * (0.5 + 0.5 * sin(s.x * 56.0 + 0.7));
  float valMask = 1.0 - smoothstep(scallop - 0.004, scallop + 0.002, s.y);
  float vfold = 0.5 + 0.5 * sin(s.x * 42.0 + 1.5);
  vec3 valCol = mix(vec3(0.030, 0.010, 0.075),
      mix(cViolet, cMagenta, 0.30), 0.28 + 0.25 * vfold);
  valCol *= 0.65 + 0.35 * vfold;
  float vTrimD = (s.y - scallop) / 0.007;
  valCol += cGold * exp(-(vTrimD * vTrimD)) * 0.85;
  col = mix(col, valCol, valMask);

  // 底部舞台台唇与一排脚灯
  float apronY = mix(0.958, 0.945, portrait);
  float apron = smoothstep(apronY, apronY + 0.006, s.y);
  vec3 apronCol = mix(vec3(0.028, 0.010, 0.060), cVoid, 0.45);
  col = mix(col, apronCol, apron);
  float lamps = 0.0;
  for (int i = 0; i < 7; i++) {
    float fi = float(i);
    float lx = (fi + 0.5) / 7.0;
    vec2 lpos = (vec2(lx, apronY - 0.006) - 0.5) * 2.0 * (size / max(size.x, size.y));
    float ld = length(q - lpos) / 0.020;
    float lamp = 1.0 - smoothstep(0.55, 1.0, ld);
    float tw = 0.55 + 0.45 * sin(tm * 1.8 + fi * 1.9);
    lamps += lamp * tw;
  }
  col += cStarGold * lamps * 0.90;
  float apronGlowD = (s.y - apronY) / 0.010;
  col += mix(cGold, cViolet, 0.35) * exp(-(apronGlowD * apronGlowD)) * 0.25;

  col = clamp(col, 0.0, 1.0);

  // ============================================================
  // 5) 透明度：整层覆盖；仅在圆形舞台窗口（瞳孔放大）处透出下方场景
  // ============================================================
  float hole = portal * portalMask * eyeMask;
  float alpha = layerAlpha * (1.0 - 0.97 * hole);
  alpha = clamp(alpha, 0.0, 1.0);
  return vec4(col, alpha);
}
