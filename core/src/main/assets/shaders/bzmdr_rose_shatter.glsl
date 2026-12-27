uniform float uTime;
uniform float uProgress;
uniform vec2 uCenter;
uniform float uTile;

float rsHash(float n) {
  return fract(sin(n * 12.9898) * 43758.5453);
}

// 玫瑰结界被 BZMDR 直接斩碎：以英雄为中心向外炸开的花瓣/裂纹 + 粉色冲击环。
vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float t = clamp(uProgress, 0.0, 1.0);
  float tile = max(uTile, 1.0);
  vec2 p = (local - uCenter) / tile;
  float r = length(p);
  float ang = atan(p.y, p.x) + uTime * 0.35;
  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.72, 1.0, t));

  vec3 acc = vec3(0.0);
  float alpha = 0.0;

  // 冲击环
  float ringR = 0.25 + 2.35 * t;
  float rd = r - ringR;
  float ring = exp(-(rd * rd) / 0.06) * (1.0 - t * 0.75);
  acc += vec3(1.0, 0.55, 0.84) * ring * 0.95;
  alpha += ring * 0.85;

  // 放射状裂纹与飞散花瓣
  for (int i = 0; i < 18; i += 1) {
    float fi = float(i);
    float a0 = (fi / 18.0) * 6.2831853 + (rsHash(fi + 2.1) - 0.5) * 0.28;
    float da = abs(atan(sin(ang - a0), cos(ang - a0)));
    float r0 = 0.20 + rsHash(fi + 5.7) * 0.35;
    float r1 = 1.10 + rsHash(fi + 9.3) * 1.70;
    float along = smoothstep(r0, r0 + 0.18, r) * (1.0 - smoothstep(r1 - 0.18, r1, r));
    float w = 0.018 + 0.020 * rsHash(fi + 13.4);
    float crack = exp(-(da * da) / (w * w)) * along;

    float shardR = 0.45 + 0.55 * rsHash(fi + 17.2) + 1.35 * t;
    float sd = r - shardR;
    float shard = exp(-(sd * sd) / 0.010) * exp(-(da * da) / 0.035);
    shard = shard * (1.0 - smoothstep(0.62, 0.96, t));

    vec3 rose = mix(vec3(1.0, 0.30, 0.62), vec3(1.0, 0.86, 0.96), rsHash(fi + 4.4));
    acc += rose * (crack * 1.25 + shard * 1.10);
    alpha += crack * 1.05 + shard * 0.90;
  }

  // 中心余辉
  float glow = exp(-(r * r) / 1.1) * 0.16 * (1.0 - t);
  acc += vec3(0.95, 0.35, 0.72) * glow;
  alpha += glow;

  alpha = clamp(alpha * fade, 0.0, 0.92);
  if (alpha < 0.004) return vec4(0.0);
  return vec4(clamp(acc / max(alpha, 0.001), 0.0, 1.0), alpha);
}
