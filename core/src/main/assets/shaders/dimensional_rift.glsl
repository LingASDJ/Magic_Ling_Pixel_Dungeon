uniform float uTime;
uniform float uLife;
uniform float uMode;
uniform float uSeed;
uniform float uProgress;
uniform vec2 uSize;

float riftHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

float riftNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = riftHash(i);
  float b = riftHash(i + vec2(1.0, 0.0));
  float c = riftHash(i + vec2(0.0, 1.0));
  float d = riftHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

vec4 riftTear(vec2 uv) {
  // 量化到游戏像素，保持像素风格
  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;
  vec2 p = quv - 0.5;
  float y = p.y * 2.0;
  float x = p.x * 2.0;

  // 裂隙中心线：多频摆动 + 分段抖动
  float wobble = sin(y * 4.5 + uSeed * 5.0 + uTime * 3.0) * 0.10
               + sin(y * 11.0 - uSeed * 3.0 - uTime * 4.5) * 0.045;
  float seg = floor((y + 1.0) * 10.0);
  float jag = (riftHash(vec2(seg, uSeed + floor(uTime * 16.0))) - 0.5) * 0.15;
  float ad = abs(x - (wobble + jag));

  // 宽度沿竖向收尖，整体随进度张开再闭合
  float taper = pow(max(0.0, 1.0 - y * y), 0.65);
  float open = sin(clamp(uProgress, 0.0, 1.0) * 3.14159);
  float w = 0.27 * taper * (0.12 + 0.88 * open);

  // 内部暗核，带一点闪烁的星屑
  float core = 1.0 - smoothstep(w * 0.45, w, ad);
  float dust = riftHash(vec2(floor(x * 12.0 + uSeed * 3.0),
                             floor(y * 24.0 - uTime * 6.0)));
  dust = smoothstep(0.86, 1.0, dust) * core;

  // 主辉光与外侧大光晕
  float edge = smoothstep(w * 0.45, w, ad)
             * (1.0 - smoothstep(w, w * 2.0 + 0.03, ad));
  float halo = (1.0 - smoothstep(0.0, 0.95, ad)) * taper * open;
  // 裂口边缘的一线极亮白光
  float rim = smoothstep(w * 0.92, w * 1.04, ad)
            * (1.0 - smoothstep(w * 1.04, w * 1.28, ad)) * taper * open;

  // 两侧被撕开的空间条纹
  float sn = riftNoise(vec2((x + uSeed) * 3.0, y * 8.0 + uTime * 2.5));
  float streak = smoothstep(0.56, 0.9, sn);
  float side = smoothstep(w, w * 1.5 + 0.02, ad)
             * (1.0 - smoothstep(w * 3.2, w * 5.2 + 0.05, ad));
  side *= taper * open;

  // 能量沿裂隙流动
  float flow = 0.6 + 0.4 * sin(y * 9.0 - uTime * 9.0 + uSeed * 6.0);

  vec3 deep   = vec3(0.015, 0.0, 0.05);
  vec3 purple = vec3(0.38, 0.14, 0.92);
  vec3 bright = vec3(0.80, 0.52, 1.0);
  vec3 white  = vec3(1.0, 0.95, 1.0);

  vec3 col = mix(deep, purple, smoothstep(w * 0.5, w * 0.95, ad));
  col += vec3(0.55, 0.35, 1.0) * dust * 0.9;
  col = mix(col, bright, edge * 0.85);
  col += white * (edge * edge * 0.55 * flow + rim * 1.1);
  col += purple * streak * side * 0.9;
  col += bright * halo * 0.22;

  float alpha = core * 0.96 + dust * 0.8 + edge * 0.72 + rim * 0.7
              + halo * 0.20 + streak * side * 0.5;
  alpha = clamp(alpha, 0.0, 1.0) * uLife;
  return vec4(col, alpha);
}

vec4 riftRing(vec2 uv, vec3 tint) {
  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;
  vec2 p = (quv - 0.5) * 2.0;
  float r = length(p);
  float ang = atan(p.y, p.x);

  float ringR = mix(0.10, 0.92, uProgress);
  float width = mix(0.15, 0.03, uProgress);
  float d = abs(r - ringR);
  float band = 1.0 - smoothstep(width * 0.3, width, d);

  // 外层柔光
  float outer = (1.0 - smoothstep(width, width * 3.5 + 0.06, d))
              * (1.0 - band) * 0.55;

  float spokes = 0.5 + 0.5 * sin(ang * 9.0 + uTime * 7.0 + uSeed * 3.0);
  float arc = smoothstep(0.55, 0.95, spokes) * band;

  // 内圈细环
  float innerR = ringR * 0.62;
  float inner = (1.0 - smoothstep(0.012, 0.03, abs(r - innerR)))
              * (1.0 - smoothstep(0.3, 0.8, uProgress));

  float glow = (1.0 - smoothstep(0.0, 0.95, r))
             * (1.0 - smoothstep(0.35, 0.85, uProgress)) * 0.35;

  float alpha = band * 0.9 + outer * 0.5 + arc * 0.5 + inner * 0.35 + glow * 0.5;
  vec3 col = mix(tint, vec3(1.0),
                 clamp(band * 0.7 + arc * 0.5 + inner * 0.45, 0.0, 1.0));
  col += tint * outer * 0.25;

  // 时间环附带旋转的螺旋刻度
  if (uMode > 1.5 && uMode < 2.5) {
    float spiral = 0.5 + 0.5 * sin(ang * 5.0 - r * 20.0 + uTime * 8.0);
    float line = smoothstep(0.75, 0.95, spiral)
               * smoothstep(0.15, 0.4, r) * (1.0 - smoothstep(0.7, 0.95, r));
    alpha += line * 0.4;
    col = mix(col, vec3(0.85, 1.0, 1.0), line * 0.5);
  }

  // 动力蓄能附带放射光线
  if (uMode > 2.5 && uMode < 3.5) {
    float rays = abs(sin(ang * 12.0 + uSeed * 2.0));
    float line = smoothstep(0.88, 1.0, rays)
               * smoothstep(0.15, 0.35, r) * (1.0 - smoothstep(0.65, 0.95, r));
    alpha += line * 0.45;
    col = mix(col, vec3(1.0, 0.95, 0.75), line * 0.5);
  }

  alpha *= uLife;
  return vec4(col, clamp(alpha, 0.0, 1.0));
}

vec4 riftFlash(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  float core = 1.0 - smoothstep(0.0, 0.35, r);
  float halo = 1.0 - smoothstep(0.0, 1.0, r);
  vec3 col = mix(vec3(0.55, 0.30, 1.0), vec3(1.0, 0.92, 1.0), core);
  float alpha = (core + halo * 0.45) * uLife;
  return vec4(col, clamp(alpha, 0.0, 1.0));
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  if (uMode < 0.5) {
    return riftTear(uv);
  }
  if (uMode < 1.5) {
    return riftRing(uv, vec3(0.62, 0.36, 1.0));
  }
  if (uMode < 2.5) {
    return riftRing(uv, vec3(0.30, 0.82, 1.0));
  }
  if (uMode < 3.5) {
    return riftRing(uv, vec3(1.0, 0.78, 0.28));
  }
  return riftFlash(uv);
}
