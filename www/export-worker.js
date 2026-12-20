/* Vectorphic off-thread export worker (PNG, JPG, PDF, SVG, EPS) */

function escXml(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function buildSvg(payload) {
  const { width, height, transparent, strokes, texts, rasterDataUrl } = payload;
  const parts = [];
  parts.push(
    `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}">`
  );
  if (!transparent) {
    parts.push(`<rect width="100%" height="100%" fill="#ffffff"/>`);
  }
  if (rasterDataUrl) {
    parts.push(
      `<image href="${rasterDataUrl}" x="0" y="0" width="${width}" height="${height}" preserveAspectRatio="xMidYMid meet"/>`
    );
  }
  for (let i = 0; i < strokes.length; i++) {
    const s = strokes[i];
    if (!s.points || s.points.length < 2) continue;
    let d = `M ${(s.points[0].x * width).toFixed(2)} ${(s.points[0].y * height).toFixed(2)}`;
    for (let j = 1; j < s.points.length; j++) {
      d += ` L ${(s.points[j].x * width).toFixed(2)} ${(s.points[j].y * height).toFixed(2)}`;
    }
    const sw = ((s.width || 0.006) * Math.min(width, height)).toFixed(2);
    parts.push(
      `<path d="${d}" fill="none" stroke="${escXml(s.color || '#000000')}" stroke-width="${sw}" stroke-linecap="round" stroke-linejoin="round"/>`
    );
  }
  for (let i = 0; i < texts.length; i++) {
    const t = texts[i];
    const tx = (t.x * width).toFixed(2);
    const ty = (t.y * height).toFixed(2);
    const fs = ((t.sizeRatio || 0.05) * Math.min(width, height)).toFixed(2);
    parts.push(
      `<text x="${tx}" y="${ty}" text-anchor="middle" font-family="${escXml(t.font || 'Space Grotesk, sans-serif')}" font-weight="${t.weight || 700}" font-size="${fs}" fill="${escXml(t.color || '#000000')}">${escXml(t.text || '')}</text>`
    );
  }
  parts.push('</svg>');
  return new Blob([parts.join('\n')], { type: 'image/svg+xml;charset=utf-8' });
}

function buildEps(payload) {
  const { width, height, ppi, transparent, strokes, texts } = payload;
  const ptW = Math.max(1, Math.round((width / (ppi || 72)) * 72));
  const ptH = Math.max(1, Math.round((height / (ppi || 72)) * 72));
  const lines = [
    '%!PS-Adobe-3.0 EPSF-3.0',
    `%%BoundingBox: 0 0 ${ptW} ${ptH}`,
    '%%Creator: Vectorphic',
    '%%EndComments',
    'gsave',
  ];
  if (!transparent) {
    lines.push('1 1 1 setrgbcolor');
    lines.push(`0 0 ${ptW} ${ptH} rectfill`);
  }
  lines.push('1 setlinecap 1 setlinejoin');
  for (let i = 0; i < strokes.length; i++) {
    const s = strokes[i];
    if (!s.points || s.points.length < 2) continue;
    const sw = Math.max(0.5, (s.width || 0.006) * Math.min(ptW, ptH));
    lines.push(`0 0 0 setrgbcolor ${sw.toFixed(2)} setlinewidth newpath`);
    lines.push(`${(s.points[0].x * ptW).toFixed(2)} ${(ptH - s.points[0].y * ptH).toFixed(2)} moveto`);
    for (let j = 1; j < s.points.length; j++) {
      lines.push(`${(s.points[j].x * ptW).toFixed(2)} ${(ptH - s.points[j].y * ptH).toFixed(2)} lineto`);
    }
    lines.push('stroke');
  }
  for (let i = 0; i < texts.length; i++) {
    const t = texts[i];
    const fs = Math.max(6, (t.sizeRatio || 0.05) * Math.min(ptW, ptH));
    const tx = (t.x * ptW).toFixed(2);
    const ty = (ptH - t.y * ptH).toFixed(2);
    const safeText = String(t.text || '').replace(/[()\\]/g, '\\$&');
    lines.push(`/Helvetica-Bold findfont ${fs.toFixed(1)} scalefont setfont`);
    lines.push(`0 0 0 setrgbcolor ${tx} ${ty} moveto (${safeText}) show`);
  }
  lines.push('grestore', 'showpage', '%%EOF');
  return new Blob([lines.join('\n')], { type: 'application/postscript' });
}

function buildPdfFromJpeg(jpegBytes, pxW, pxH, ppi) {
  const ptW = Math.max(1, Math.round((pxW / (ppi || 72)) * 72));
  const ptH = Math.max(1, Math.round((pxH / (ppi || 72)) * 72));
  const enc = new TextEncoder();
  const chunks = [];
  const offsets = [0];
  let byteLen = 0;

  function pushStr(str) {
    const b = enc.encode(str);
    chunks.push(b);
    byteLen += b.length;
  }
  function pushBytes(b) {
    chunks.push(b);
    byteLen += b.length;
  }
  function markObj() {
    offsets.push(byteLen);
  }

  pushStr('%PDF-1.4\n%\xFF\xFF\xFF\xFF\n');

  markObj();
  pushStr('1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n');

  markObj();
  pushStr('2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n');

  markObj();
  pushStr(
    `3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 ${ptW} ${ptH}] /Resources << /XObject << /Im0 4 0 R >> >> /Contents 5 0 R >>\nendobj\n`
  );

  markObj();
  pushStr(
    `4 0 obj\n<< /Type /XObject /Subtype /Image /Width ${pxW} /Height ${pxH} /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length ${jpegBytes.length} >>\nstream\n`
  );
  pushBytes(jpegBytes);
  pushStr('\nendstream\nendobj\n');

  const contentStream = `q\n${ptW} 0 0 ${ptH} 0 0 cm\n/Im0 Do\nQ\n`;
  markObj();
  pushStr(`5 0 obj\n<< /Length ${contentStream.length} >>\nstream\n${contentStream}endstream\nendobj\n`);

  const xrefPos = byteLen;
  pushStr(`xref\n0 ${offsets.length}\n`);
  pushStr('0000000000 65535 f \n');
  for (let i = 1; i < offsets.length; i++) {
    pushStr(String(offsets[i]).padStart(10, '0') + ' 00000 n \n');
  }
  pushStr(`trailer\n<< /Size ${offsets.length} /Root 1 0 R >>\nstartxref\n${xrefPos}\n%%EOF`);

  return new Blob(chunks, { type: 'application/pdf' });
}

self.onmessage = async function (ev) {
  const { id, format, payload } = ev.data;
  try {
    if (format === 'SVG') {
      const blob = buildSvg(payload);
      self.postMessage({ id, ok: true, blob });
      return;
    }
    if (format === 'EPS') {
      const blob = buildEps(payload);
      self.postMessage({ id, ok: true, blob });
      return;
    }
    if (format === 'PDF' && payload.jpegBuffer) {
      const blob = buildPdfFromJpeg(new Uint8Array(payload.jpegBuffer), payload.width, payload.height, payload.ppi);
      self.postMessage({ id, ok: true, blob });
      return;
    }
    if ((format === 'PNG' || format === 'JPG') && payload.bitmap && typeof OffscreenCanvas !== 'undefined') {
      const oc = new OffscreenCanvas(payload.width, payload.height);
      const ctx = oc.getContext('2d');
      if (!payload.transparent || format === 'JPG') {
        ctx.fillStyle = '#ffffff';
        ctx.fillRect(0, 0, payload.width, payload.height);
      }
      ctx.drawImage(payload.bitmap, 0, 0, payload.width, payload.height);
      payload.bitmap.close();
      const mime = format === 'JPG' ? 'image/jpeg' : 'image/png';
      const blob = await oc.convertToBlob({ type: mime, quality: payload.quality || 0.92 });
      self.postMessage({ id, ok: true, blob });
      return;
    }
    self.postMessage({ id, ok: false, fallback: true });
  } catch (err) {
    self.postMessage({ id, ok: false, error: err && err.message ? err.message : 'Export error' });
  }
};
