uniform float uTime;
uniform vec2 uSize;
uniform vec2 uTexSize;
uniform vec4 uFrame;
uniform float uFlip;
uniform float uRot;
uniform float uAlpha;
uniform float uProgress;
uniform float uMode;

#if __VERSION__ >= 300
#define DW_SAMPLE texture
#else
#define DW_SAMPLE texture2D
#endif

// 点到线段的距离
float dwSeg(vec2 p, vec2 a, vec2 b) {
  vec2 pa = p - a;
  vec2 ba = b - a;
  float h = clamp(dot(pa, ba) / max(0.0001, dot(ba, ba)), 0.0, 1.0);
  return length(pa - ba * h);
}

// 读取当前帧里的某个像素（p 为帧内像素坐标，越界视为透明）
vec4 dwPixel(vec2 p) {
  vec2 q = floor(p);
  if (q.x < 0.0 || q.y < 0.0 || q.x >= uSize.x || q.y >= uSize.y) {
    return vec4(0.0);
  }
  // 角色朝左时，屏幕上的 x 对应图集里该帧镜像后的位置
  float x = (uFlip > 0.5) ? (uSize.x - 1.0 - q.x) : q.x;
  vec2 uv = uFrame.xy + (vec2(x, q.y) + 0.5) / uTexSize;
  return DW_SAMPLE(uTex, uv);
}

// 被侵蚀的怪物：立绘本体不重绘，只在轮廓外画一圈红色发光描边
vec4 dwOutline(vec2 local) {
  vec2 p = floor(local);
  vec4 self = dwPixel(p);

  // 立绘本体保持透明，露出原本的角色
  if (self.a > 0.1) {
    return vec4(0.0);
  }

  // 立绘外围：找离当前像素最近的立绘像素
  float dist = 99.0;
  for (int dy = -2; dy <= 2; dy += 1) {
    for (int dx = -2; dx <= 2; dx += 1) {
      vec2 d = vec2(float(dx), float(dy));
      if (dwPixel(p + d).a > 0.1) {
        dist = min(dist, length(d));
      }
    }
  }

  if (dist > 2.0) {
    return vec4(0.0);
  }

  // 紧贴立绘的一圈实心红描边，外侧再带一点很淡的光晕
  float core = 1.0 - smoothstep(1.1, 1.5, dist);
  float glow = 1.0 - smoothstep(1.5, 2.1, dist);
  float pulse = 0.85 + 0.15 * sin(uTime * 4.0);

  vec3 red = vec3(0.95, 0.14, 0.12);
  vec3 light = vec3(1.00, 0.62, 0.48);
  vec3 col = mix(red, light, 0.35 * core) * pulse;

  float alpha = max(core, glow * 0.30);
  alpha *= uAlpha;

  return vec4(col, alpha);
}

// 诅咒法阵：蓝白像素雪花（六重对称）
vec4 dwSigil(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  if (r > 1.0) {
    return vec4(0.0);
  }

  // 把角度折叠到 60° 扇区，只算半边
  float ang = atan(p.y, p.x) + uRot;
  float seg = 1.0471976;
  float a = mod(ang + seg * 0.5, seg) - seg * 0.5;
  vec2 s = vec2(r * cos(a), abs(r * sin(a)));

  float d = 1e5;

  // 中心六边形轮廓
  float hx = abs(r * cos(a));
  float hy = abs(r * sin(a));
  float hex = max(hx, hx * 0.5 + hy * 0.8660254);
  d = min(d, abs(hex - 0.20) - 0.020);

  // 主枝
  d = min(d, dwSeg(s, vec2(0.0, 0.0), vec2(0.80, 0.0)) - 0.022);

  // 两组侧枝
  d = min(d, dwSeg(s, vec2(0.34, 0.0), vec2(0.46, 0.19)) - 0.016);
  d = min(d, dwSeg(s, vec2(0.56, 0.0), vec2(0.68, 0.16)) - 0.016);

  // 侧枝末端菱形
  vec2 qa = s - vec2(0.52, 0.22);
  d = min(d, abs(abs(qa.x) + abs(qa.y) - 0.10) - 0.016);
  vec2 qb = s - vec2(0.75, 0.19);
  d = min(d, abs(abs(qb.x) + abs(qb.y) - 0.08) - 0.015);

  // 主枝末端菱形
  vec2 qe = s - vec2(0.82, 0.0);
  d = min(d, abs(abs(qe.x) + abs(qe.y) - 0.12) - 0.018);

  // 内部小菱形
  vec2 qc = s - vec2(0.32, 0.0);
  d = min(d, abs(abs(qc.x) + abs(qc.y) - 0.14) - 0.016);

  float body = 1.0 - smoothstep(0.006, 0.024, d);
  float glow = 1.0 - smoothstep(0.020, 0.075, d);

  float pulse = 0.85 + 0.15 * sin(uTime * 2.5);
  float alpha = (body * 0.90 + glow * 0.15) * pulse * uAlpha;

  // 由中心的白/冰白向外过渡到蓝
  vec3 white = vec3(1.00, 1.00, 1.00);
  vec3 ice = vec3(0.82, 0.95, 1.00);
  vec3 blue = vec3(0.35, 0.70, 1.00);

  float grad = smoothstep(0.0, 0.9, r);
  vec3 col = mix(ice, blue, grad);
  col = mix(col, white, body * (1.0 - grad) * 0.5);
  col += blue * glow * 0.18;

  return vec4(col, clamp(alpha, 0.0, 1.0));
}

// 一次性寒气冲击波
vec4 dwBurst(vec2 uv) {
  vec2 p = (uv - 0.5) * 2.0;
  float r = length(p);
  if (r > 1.0) {
    return vec4(0.0);
  }

  float ringR = mix(0.06, 0.94, uProgress);
  float width = mix(0.16, 0.03, uProgress);
  float band = 1.0 - smoothstep(width * 0.3, width, abs(r - ringR));

  float ang = atan(p.y, p.x);
  float jag = abs(sin(ang * 9.0 + uTime * 3.0));
  band *= mix(0.6, 1.0, jag);

  float glow = (1.0 - smoothstep(0.0, 0.9, r)) * (1.0 - smoothstep(0.2, 0.9, uProgress)) * 0.35;
  float alpha = band * 0.85 + glow;
  alpha *= uAlpha;

  vec3 col = mix(vec3(0.10, 0.14, 0.32), vec3(0.50, 0.85, 1.00), band * 0.8);
  return vec4(col, clamp(alpha, 0.0, 1.0));
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  if (uMode < 0.5) {
    return dwOutline(local);
  }
  if (uMode < 2.5) {
    return dwBurst(uv);
  }
  return dwSigil(uv);
}
