float sdBox(vec2 p, vec2 c, vec2 h) {
  return max(abs(p.x - c.x) - h.x, abs(p.y - c.y) - h.y);
}

vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {
  // 像素风圣诞雪橇车（约 22x13 像素格）：雪橇 + 红色车身金边 + 礼物 + 铃铛
  vec2 g = floor(uv * vec2(22.0, 13.0)) + 0.5;
  vec2 p = vec2(g.x / 22.0 * 2.0 - 1.0, 1.0 - g.y / 13.0 * 2.0);

  vec3 ink = vec3(0.10, 0.08, 0.10);

  // 各部分 SDF
  float dBody = sdBox(p, vec2(-0.06, -0.12), vec2(0.52, 0.24));
  float dBack = sdBox(p, vec2(-0.60, -0.02), vec2(0.07, 0.34));
  float dGift = sdBox(p, vec2(-0.28, 0.30), vec2(0.20, 0.16));
  float dBell = sdBox(p, vec2(0.40, -0.20), vec2(0.09, 0.08));
  float dRunner = sdBox(p, vec2(-0.04, -0.48), vec2(0.72, 0.06));
  float dCurl = sdBox(p, vec2(0.64, -0.30), vec2(0.06, 0.20));
  float dCurl2 = sdBox(p, vec2(-0.74, -0.32), vec2(0.05, 0.12));

  float dAll = min(min(min(dBody, dBack), min(dGift, dBell)),
                   min(min(dRunner, dCurl), dCurl2));

  vec3 col = vec3(0.0);
  float alpha = 0.0;

  // 黑色描边
  float o = step(dAll, 0.08);
  col = mix(col, ink, o);
  alpha = max(alpha, o);

  // 滑板（深棕 / 金色）
  float runner = step(dRunner, 0.0);
  col = mix(col, vec3(0.45, 0.28, 0.14), runner);
  float curl = max(step(dCurl, 0.0), step(dCurl2, 0.0));
  col = mix(col, vec3(0.78, 0.58, 0.28), curl);

  // 车身（红 + 金边）
  float body = step(dBody, 0.0);
  float bodyEdge = step(dBody, 0.0) * step(-0.07, dBody);
  col = mix(col, vec3(0.82, 0.18, 0.16), body);
  col = mix(col, vec3(1.0, 0.84, 0.38), bodyEdge);

  // 靠背
  float back = step(dBack, 0.0);
  col = mix(col, vec3(0.72, 0.14, 0.14), back);

  // 礼物盒（绿 + 金丝带）
  float gift = step(dGift, 0.0);
  col = mix(col, vec3(0.16, 0.52, 0.27), gift);
  if (gift > 0.5) {
    if (abs(p.x + 0.28) < 0.05 || abs(p.y - 0.30) < 0.05) {
      col = mix(col, vec3(1.0, 0.84, 0.40), 1.0);
    }
  }

  // 铃铛
  float bell = step(dBell, 0.0);
  col = mix(col, vec3(1.0, 0.86, 0.36), bell);

  // 车身下的雪影（白）
  float snow = sdBox(p, vec2(-0.04, -0.58), vec2(0.70, 0.04));
  float sn = step(snow, 0.0) * step(o, 0.5);
  col = mix(col, vec3(0.92, 0.96, 1.0), sn);
  alpha = max(alpha, sn);

  return vec4(col, alpha);
}
