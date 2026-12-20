uniform float uTime;
uniform vec2 uSize;
uniform vec2 uTexSize;
uniform vec4 uFrame;
uniform float uFlip;
uniform float uMorph;
uniform float uAlpha;

#if __VERSION__ >= 300
#define OW_SAMPLE texture
#else
#define OW_SAMPLE texture2D
#endif

// 读取当前帧里的某个像素（p 为帧内像素坐标，越界视为透明）
vec4 owPixel(vec2 p) {
  vec2 q = floor(p);
  if (q.x < 0.0 || q.y < 0.0 || q.x >= uSize.x || q.y >= uSize.y) {
    return vec4(0.0);
  }
  // 角色朝左时，屏幕上的 x 对应图集里该帧镜像后的位置
  float x = (uFlip > 0.5) ? (uSize.x - 1.0 - q.x) : q.x;
  vec2 uv = uFrame.xy + (vec2(x, q.y) + 0.5) / uTexSize;
  return OW_SAMPLE(uTex, uv);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  // local 以原帧像素为单位，0..uSize 正好是立绘本身
  vec2 p = floor(local);
  vec4 self = owPixel(p);

  // 立绘本体不重绘（保持透明），这里只画外围描边
  if (self.a > 0.1) {
    return vec4(0.0);
  }

  // 立绘外围：找离当前像素最近的立绘像素
  float dist = 99.0;
  for (int dy = -2; dy <= 2; dy += 1) {
    for (int dx = -2; dx <= 2; dx += 1) {
      vec2 d = vec2(float(dx), float(dy));
      if (owPixel(p + d).a > 0.1) {
        dist = min(dist, length(d));
      }
    }
  }

  if (dist > 2.0) {
    return vec4(0.0);
  }

  // 紧贴立绘的一圈实心亮青描边，外侧再带一点很淡的光晕
  float core = 1.0 - smoothstep(1.1, 1.5, dist);
  float glow = 1.0 - smoothstep(1.5, 2.1, dist);
  float pulse = 0.85 + 0.15 * sin(uTime * 4.0);

  vec3 cyan = vec3(0.18, 0.96, 1.00);
  vec3 light = vec3(0.82, 1.00, 1.00);
  vec3 col = mix(cyan, light, 0.35 * core) * pulse;

  float alpha = max(core, glow * 0.30);
  alpha *= uMorph * uAlpha;

  return vec4(col, alpha);
}
