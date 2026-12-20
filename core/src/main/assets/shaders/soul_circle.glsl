uniform float uTime;
uniform vec2 uSize;
uniform float uRefined;

float scBand(float value, float target, float width) {
  return 1.0 - smoothstep(width, width + 0.012, abs(value - target));
}

float scHash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

float scNoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = scHash(i);
  float b = scHash(i + vec2(1.0, 0.0));
  float c = scHash(i + vec2(0.0, 1.0));
  float d = scHash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  float aspect = uSize.x / max(1.0, uSize.y);
  vec2 p = (uv - 0.5) * vec2(aspect, 1.0) * 2.0;
  float r = length(p);
  float angle = atan(p.y, p.x);

  float outer = scBand(r, 0.92, 0.018);
  float inner = scBand(r, 0.56, 0.012);
  float middle = scBand(r, 0.73, 0.008);

  float spikes = smoothstep(0.88, 1.0, abs(sin(angle * 8.0 + uTime * 0.38)));
  spikes *= smoothstep(0.58, 0.65, r) * (1.0 - smoothstep(0.82, 0.90, r));

  float runes = smoothstep(0.86, 1.0, abs(sin(angle * 18.0 - uTime * 0.62)));
  runes *= smoothstep(0.76, 0.79, r) * (1.0 - smoothstep(0.86, 0.89, r));

  float brokenArc = smoothstep(0.80, 1.0,
      abs(sin(angle * 3.0 + uTime * 0.21)));
  brokenArc *= scBand(r, 0.43, 0.022);

  float ember = (1.0 - smoothstep(0.0, 0.30, r));
  ember *= 0.18 + 0.10 * sin(uTime * 1.7 + r * 18.0);

  float ghostCloud = scNoise(p * 4.0 + vec2(uTime * 0.13, -uTime * 0.27));
  ghostCloud = smoothstep(0.58, 0.92, ghostCloud);
  ghostCloud *= smoothstep(0.12, 0.50, r) * (1.0 - smoothstep(0.82, 1.08, r));

  float wanderingSoul = sin(angle * 5.0 - uTime * 0.55
      + scNoise(p * 5.0 + uTime * 0.11) * 5.0);
  wanderingSoul = smoothstep(0.72, 1.0, wanderingSoul);
  wanderingSoul *= smoothstep(0.30, 0.68, r)
      * (1.0 - smoothstep(0.88, 1.04, r));

  vec3 rawColor = vec3(0.31, 0.025, 0.055);
  vec3 servantColor = vec3(0.24, 0.055, 0.36);
  vec3 ghostColor = vec3(0.16, 0.18, 0.23);
  vec3 color = mix(rawColor, servantColor, uRefined);
  color = mix(color, ghostColor, ghostCloud * 0.38 + wanderingSoul * 0.26);

  float alpha = outer * 0.72 + inner * 0.52 + middle * 0.36;
  alpha += spikes * 0.28 + runes * 0.46 + brokenArc * 0.30 + ember * 0.20;
  alpha += ghostCloud * 0.20 + wanderingSoul * 0.16;
  alpha *= 1.0 - smoothstep(0.98, 1.10, r);

  return vec4(color * (0.68 + alpha * 0.22), clamp(alpha, 0.0, 0.72));
}
