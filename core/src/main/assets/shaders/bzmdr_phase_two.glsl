uniform float uTime;
uniform float uProgress;
uniform vec2 uSize;
uniform float uCell;
uniform vec4 uColors;
uniform vec4 uColors2;
uniform vec4 uColors3;

float ptHash(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float tm = uTime;
  float t = clamp(uProgress, 0.0, 1.0);
  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);
  float rE = length(q);
  float ang = atan(q.y, q.x);
  float up = -q.y;

  // 1) 向外扩散的细环（3 圈错开）
  float ring = 0.0;
  for (int i = 0; i < 3; i += 1) {
    float fi = float(i);
    float tt = clamp(t * 1.4 - fi * 0.18, 0.0, 1.0);
    float R = 0.8 + 4.6 * tt;
    float w = 0.16 + 0.10 * (1.0 - tt);
    float d = rE - R;
    ring += exp(-(d * d) / (w * w)) * (1.0 - smoothstep(0.75, 1.0, tt)) * (1.0 - fi * 0.22);
  }

  // 2) 中心光柱：从 Boss 脚下向上升起
  float beamW = 0.22 + 0.10 * t;
  float beam = exp(-(q.x * q.x) / (beamW * beamW));
  beam *= smoothstep(-0.2, 0.6, up) * (1.0 - smoothstep(2.2, 5.4, up));
  beam *= 0.55 + 0.45 * smoothstep(0.0, 0.35, t);

  // 3) 向上升腾的魂流（环绕 Boss）
  float s1 = max(0.0, 0.5 + 0.5 * sin(ang * 7.0 + rE * 3.5 - tm * 4.0 + up * 2.2));
  float s2 = max(0.0, 0.5 + 0.5 * sin(ang * 13.0 - rE * 2.0 + tm * 3.0 - up * 3.0));
  float stream = s1 * s1 * s1 + 0.6 * s2 * s2 * s2 * s2;
  stream *= smoothstep(0.5, 1.4, rE) * (1.0 - smoothstep(2.8, 4.2, rE));
  stream *= smoothstep(-3.8, 0.5, up) * (1.0 - smoothstep(1.2, 3.5, up));
  stream *= 0.55 + 0.45 * smoothstep(0.15, 0.55, t);

  // 4) 地面柔环 + 中心核 + 转场爆闪
  float g1 = exp(-((rE - 2.6) * (rE - 2.6)) / 0.16);
  float g2 = exp(-((rE - 4.0) * (rE - 4.0)) / 0.20);
  float ground = (g1 * 0.55 + g2 * 0.35);
  float core = exp(-(rE * rE) / 0.55);
  float fd = (t - 0.62) / 0.10;
  float flash = exp(-fd * fd);

  float fadeIn = smoothstep(0.0, 0.10, t);
  float fadeOut = 1.0 - smoothstep(0.80, 1.0, t);
  float warm = smoothstep(0.45, 0.80, t);

  vec3 base = mix(uColors.rgb, uColors3.rgb, warm * 0.55);
  vec3 light = mix(uColors2.rgb, vec3(1.0, 0.86, 0.95), warm * 0.5);
  vec3 col = base * (ring * 0.75 + stream * 0.55 + ground * 0.40 + beam * 0.55 + core * 0.40 * flash)
           + light * (beam * 0.35 + core * 0.90 * flash + ring * 0.25 * flash + stream * 0.25);
  float a = clamp(ring * 0.85 + stream * 0.60 + ground * 0.35 + beam * 0.55 + core * 0.45
                  + flash * (ring * 0.40 + core * 0.70), 0.0, 1.0);
  a *= fadeIn * fadeOut;
  a *= 0.90 + 0.10 * ptHash(floor(local / 2.0));
  return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));
}
