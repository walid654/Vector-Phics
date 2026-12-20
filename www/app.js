(function () {
  'use strict';

  var $ = function (id) { return document.getElementById(id); };
  var ph = $('ph');
  var homeScreen = $('home-screen');
  var editorScreen = $('editor-screen');

  /* ==================== 1. BUILD HOME TEMPLATE GRID (SINGLE innerHTML) ==================== */
  var W = 'stroke="#fff" stroke-width="2" fill="none"';
  var I = {
    ig: '<rect x="4" y="4" width="16" height="16" rx="5" ' + W + '/><circle cx="12" cy="12" r="3.6" ' + W + '/><circle cx="17" cy="7" r="1.3" fill="#fff"/>',
    fb: '<path d="M13.5 21v-7.5H16l.5-3h-3V8.7c0-.9.3-1.5 1.6-1.5h1.5V4.5c-.3 0-1.2-.1-2.2-.1-2.3 0-3.9 1.4-3.9 4v2.1H7.5v3H10V21z" fill="#fff"/>',
    yt: '<rect x="3" y="6" width="18" height="12" rx="4" fill="#fff"/><path d="M10 9.5v5l4.5-2.5z" fill="var(--c)"/>',
    x: '<path d="M5 4l14 16M19 4L5 20" stroke="#fff" stroke-width="2.6" stroke-linecap="round"/>',
    li: '<text x="12" y="17.5" text-anchor="middle" font-size="14" font-weight="700" font-family="Space Grotesk" fill="#fff">in</text>',
    tt: '<path d="M13 4v10.5a3 3 0 1 1-3-3M13 4c.4 2.4 2 3.8 4.5 4" stroke="#fff" stroke-width="2.6" stroke-linecap="round" fill="none"/>',
    pi: '<text x="12" y="18" text-anchor="middle" font-size="17" font-weight="700" font-family="Space Grotesk" fill="#fff">P</text>',
    wa: '<path d="M12 4a8 8 0 0 0-6.9 12L4 20l4.1-1.1A8 8 0 1 0 12 4z" ' + W + ' stroke-linejoin="round"/><path d="M9.5 9c0 3 2.5 5.5 5.5 5.5" ' + W + ' stroke-linecap="round"/>',
    me: '<circle cx="12" cy="8.5" r="3.5" fill="#fff"/><path d="M5 20c0-4 3-6 7-6s7 2 7 6z" fill="#fff"/>',
    pr: '<path d="M7 3h7l4 4v14H7z" ' + W + ' stroke-linejoin="round"/>'
  };

  var G = [
    ['Instagram', [['Post', '1080×1080', '1:1', '#ff4f7b', 'ig'], ['Portrait', '1080×1350', '4:5', '#ff4f7b', 'ig'], ['Story / Reel', '1080×1920', '9:16', '#ff4f7b', 'ig'], ['Profile photo', '320×320', '1:1', '#ff4f7b', 'me']]],
    ['Facebook', [['Post', '1200×630', '1.91:1', '#1877f2', 'fb'], ['Cover photo', '820×312', '2.6:1', '#1877f2', 'fb'], ['Profile photo', '170×170', '1:1', '#1877f2', 'me'], ['Story', '1080×1920', '9:16', '#1877f2', 'fb']]],
    ['YouTube', [['Thumbnail', '1280×720', '16:9', '#ff2d2d', 'yt'], ['Channel banner', '2560×1440', '16:9', '#ff2d2d', 'yt'], ['Profile photo', '800×800', '1:1', '#ff2d2d', 'me']]],
    ['More platforms', [['X post', '1600×900', '16:9', '#111', 'x'], ['LinkedIn post', '1200×627', '1.91:1', '#0a66c2', 'li'], ['Pinterest pin', '1000×1500', '2:3', '#e60023', 'pi'], ['TikTok video', '1080×1920', '9:16', '#00b8ad', 'tt'], ['WhatsApp status', '1080×1920', '9:16', '#25d366', 'wa'], ['A4 print', '2480×3508', '1:1.41', '#7b61ff', 'pr']]]
  ];

  var gridContainer = $('g');
  var gridHtml = '';
  for (var gi = 0; gi < G.length; gi++) {
    var grp = G[gi];
    gridHtml += '<div class="grp" data-group="' + grp[0].toLowerCase() + '">' + grp[0] + '</div><div class="grid">';
    for (var ti = 0; ti < grp[1].length; ti++) {
      var t = grp[1][ti];
      var title = grp[0] === 'More platforms' ? t[0] : grp[0] + ' ' + t[0].toLowerCase();
      var ppi = t[4] === 'pr' ? 300 : 72;
      gridHtml += '<button class="card" type="button" data-s="' + t[1] + '" data-p="' + ppi + '" data-n="' + title + '" data-q="' + (title + ' ' + t[1] + ' ' + grp[0]).toLowerCase() + '" style="--c:' + t[3] + '">' +
        '<div class="top-card"><div class="tile"><svg viewBox="0 0 24 24" aria-hidden="true">' + I[t[4]] + '</svg></div><span class="ratio">' + t[2] + '</span></div>' +
        '<b>' + title + '</b><span class="s">' + t[1] + ' px</span></button>';
    }
    gridHtml += '</div>';
  }
  gridContainer.innerHTML = gridHtml;

  /* ==================== 2. APP NAVIGATION & BACK BUTTON ==================== */
  var currentScreen = 'home';

  function navigateTo(screen, pushHistory) {
    if (screen === currentScreen) return;
    currentScreen = screen;
    if (screen === 'editor') {
      closeS(false);
      homeScreen.classList.remove('is-active');
      homeScreen.setAttribute('aria-hidden', 'true');
      editorScreen.classList.add('is-active');
      editorScreen.setAttribute('aria-hidden', 'false');
      if (pushHistory !== false && window.history && history.pushState) {
        history.pushState({ screen: 'editor' }, '');
      }
      scheduleCanvasResize();
    } else {
      shut();
      menu(null);
      tools_(false);
      editorScreen.classList.remove('is-active');
      editorScreen.setAttribute('aria-hidden', 'true');
      homeScreen.classList.add('is-active');
      homeScreen.setAttribute('aria-hidden', 'false');
    }
  }

  if (window.history && history.replaceState) {
    history.replaceState({ screen: 'home' }, '');
  }

  function handleBackPress() {
    if (currentScreen === 'home') {
      if (homeScreen.classList.contains('open')) {
        closeS(true);
        return true;
      }
      return false;
    }
    if (editorScreen.classList.contains('sh-text') || editorScreen.classList.contains('sh-dl')) {
      shut();
      return true;
    }
    if (curMenu) {
      menu(null);
      return true;
    }
    if (tr.classList.contains('show')) {
      tools_(false);
      return true;
    }
    navigateTo('home', false);
    return true;
  }

  window.addEventListener('popstate', function () {
    if (currentScreen === 'editor') {
      if (!handleBackPress() || currentScreen === 'editor') {
        navigateTo('home', false);
      }
    } else if (homeScreen.classList.contains('open')) {
      closeS(false);
    }
  });

  if (window.Capacitor && window.Capacitor.Plugins && window.Capacitor.Plugins.App) {
    window.Capacitor.Plugins.App.addListener('backButton', function (info) {
      if (!handleBackPress() && info && info.canGoBack && window.Capacitor.Plugins.App.exitApp) {
        window.Capacitor.Plugins.App.exitApp();
      }
    });
  }

  /* ==================== 3. HOME NEW ARTBOARD SHEET & SEARCH ==================== */
  var sheetState = { w: 1080, h: 1080, u: 'px', p: 72, title: 'Custom Artboard' };
  var homeSheetEl = $('sh');
  var unitBtns = $('un-seg').querySelectorAll('button');
  var chipBtns = $('ch').querySelectorAll('button');
  var lastFocused = null;
  var sheetDrawRaf = 0;

  function r2(v) { return Math.round(v * 100) / 100; }

  function renderHomeSheet() {
    sheetDrawRaf = 0;
    var px = sheetState.u === 'px' ? [sheetState.w, sheetState.h] : [sheetState.w * sheetState.p, sheetState.h * sheetState.p];
    var inn = [px[0] / sheetState.p, px[1] / sheetState.p];
    var active = document.activeElement;
    if (active !== $('iw')) $('iw').value = sheetState.w;
    if (active !== $('ih')) $('ih').value = sheetState.h;
    $('pp').value = sheetState.p;
    $('pv2').textContent = sheetState.p + ' ppi';

    for (var i = 0; i < unitBtns.length; i++) {
      unitBtns[i].classList.toggle('on', unitBtns[i].dataset.u === sheetState.u);
    }
    for (var j = 0; j < chipBtns.length; j++) {
      chipBtns[j].classList.toggle('on', +chipBtns[j].dataset.p === sheetState.p);
    }

    var maxDim = Math.max(px[0], px[1]) || 1;
    var scale = 64 / maxDim;
    var pv = $('pv');
    pv.style.width = Math.max(8, Math.round(px[0] * scale)) + 'px';
    pv.style.height = Math.max(8, Math.round(px[1] * scale)) + 'px';
    $('inf-home').innerHTML = Math.round(px[0]) + ' × ' + Math.round(px[1]) + ' px<br>' +
      r2(inn[0]) + ' × ' + r2(inn[1]) + ' in at ' + sheetState.p + ' ppi';
  }

  function scheduleHomeDraw() {
    if (!sheetDrawRaf) sheetDrawRaf = requestAnimationFrame(renderHomeSheet);
  }

  function openS(w, h, p, title) {
    lastFocused = document.activeElement;
    sheetState = { w: w, h: h, u: 'px', p: p, title: title || 'Custom Artboard' };
    $('st').textContent = title || 'New artboard';
    homeScreen.classList.add('open');
    homeSheetEl.setAttribute('aria-hidden', 'false');
    homeSheetEl.style.transform = '';
    renderHomeSheet();
    $('go').focus();
  }

  function closeS(restoreFocus) {
    homeScreen.classList.remove('open');
    homeSheetEl.setAttribute('aria-hidden', 'true');
    homeSheetEl.style.transform = '';
    if (restoreFocus && lastFocused && lastFocused.focus) lastFocused.focus();
  }

  $('un-seg').addEventListener('click', function (e) {
    var btn = e.target.closest('button[data-u]');
    if (!btn) return;
    var u = btn.dataset.u;
    if (!u || u === sheetState.u) return;
    if (u === 'in') {
      sheetState.w = r2(sheetState.w / sheetState.p);
      sheetState.h = r2(sheetState.h / sheetState.p);
    } else {
      sheetState.w = Math.round(sheetState.w * sheetState.p);
      sheetState.h = Math.round(sheetState.h * sheetState.p);
    }
    sheetState.u = u;
    scheduleHomeDraw();
  });

  $('iw').addEventListener('input', function () {
    sheetState.w = parseFloat(this.value) || 0;
    scheduleHomeDraw();
  });

  $('ih').addEventListener('input', function () {
    sheetState.h = parseFloat(this.value) || 0;
    scheduleHomeDraw();
  });

  $('pp').addEventListener('input', function () {
    sheetState.p = +this.value;
    scheduleHomeDraw();
  });

  $('ch').addEventListener('click', function (e) {
    var btn = e.target.closest('[data-p]');
    if (btn) {
      sheetState.p = +btn.dataset.p;
      scheduleHomeDraw();
    }
  });

  $('cl').addEventListener('click', function () { closeS(true); });
  $('ov').addEventListener('click', function () { closeS(true); });

  $('go').addEventListener('click', function () {
    var pxW = Math.max(1, Math.round(sheetState.u === 'px' ? sheetState.w : sheetState.w * sheetState.p));
    var pxH = Math.max(1, Math.round(sheetState.u === 'px' ? sheetState.h : sheetState.h * sheetState.p));
    var title = sheetState.title && sheetState.title !== 'New artboard' ? sheetState.title : 'Custom Artboard';
    openEditorWithSize(pxW, pxH, sheetState.p, title);
  });

  // Event delegation on template cards grid (single listener)
  gridContainer.addEventListener('click', function (e) {
    var card = e.target.closest('.card');
    if (!card) return;
    var parts = card.dataset.s.split('×');
    openS(+parts[0], +parts[1], +card.dataset.p, card.dataset.n);
  });

  $('btn-home-sq').addEventListener('click', function () { openS(1080, 1080, 72, 'New artboard'); });
  $('btn-custom-new').addEventListener('click', function () { openS(1080, 1080, 72, 'New artboard'); });
  $('btn-dock-plus').addEventListener('click', function () { openS(1080, 1080, 72, 'New artboard'); });
  $('btn-custom-import').addEventListener('click', function () {
    pendingImportOpensEditor = true;
    $('fi').click();
  });

  // Home search filter batched in rAF
  var searchRaf = 0;
  var allCards = gridContainer.querySelectorAll('.card');
  var allGroups = gridContainer.querySelectorAll('.grp');
  var allGrids = gridContainer.querySelectorAll('.grid');

  $('home-search').addEventListener('input', function () {
    var q = this.value.trim().toLowerCase();
    if (searchRaf) cancelAnimationFrame(searchRaf);
    searchRaf = requestAnimationFrame(function () {
      searchRaf = 0;
      for (var i = 0; i < allCards.length; i++) {
        var match = !q || allCards[i].dataset.q.indexOf(q) !== -1;
        allCards[i].classList.toggle('is-hidden', !match);
      }
      for (var gIdx = 0; gIdx < allGrids.length; gIdx++) {
        var hasVisible = allGrids[gIdx].querySelector('.card:not(.is-hidden)') !== null;
        allGroups[gIdx].style.display = hasVisible ? '' : 'none';
        allGrids[gIdx].style.display = hasVisible ? '' : 'none';
      }
    });
  });

  // Home dock tabs
  $('tab-home').addEventListener('click', function () {
    $('tab-home').classList.add('on');
    $('tab-projects').classList.remove('on');
  });
  $('tab-projects').addEventListener('click', function () {
    $('tab-projects').classList.add('on');
    $('tab-home').classList.remove('on');
  });

  // Passive drag-down-to-dismiss on New artboard sheet grabber
  var sheetDragStartY = 0;
  var sheetDragY = 0;
  var sheetDragging = false;
  var sheetDragRaf = 0;
  var grabHandle = homeSheetEl.querySelector('.grab');

  grabHandle.addEventListener('touchstart', function (e) {
    if (!e.touches || !e.touches[0]) return;
    sheetDragging = true;
    sheetDragStartY = e.touches[0].clientY;
    sheetDragY = 0;
    homeSheetEl.style.transition = 'none';
  }, { passive: true });

  grabHandle.addEventListener('touchmove', function (e) {
    if (!sheetDragging || !e.touches || !e.touches[0]) return;
    sheetDragY = Math.max(0, e.touches[0].clientY - sheetDragStartY);
    if (!sheetDragRaf) {
      sheetDragRaf = requestAnimationFrame(function () {
        sheetDragRaf = 0;
        if (sheetDragging) homeSheetEl.style.transform = 'translate3d(0,' + sheetDragY + 'px,0)';
      });
    }
  }, { passive: true });

  grabHandle.addEventListener('touchend', function () {
    if (!sheetDragging) return;
    sheetDragging = false;
    homeSheetEl.style.transition = '';
    if (sheetDragY > 90) closeS(true);
    else homeSheetEl.style.transform = '';
  }, { passive: true });

  /* ==================== 4. EDITOR STATE, CANVAS & HISTORY ==================== */
  var ed = {
    w: 1080,
    h: 1080,
    ppi: 72,
    name: 'Custom Artboard',
    tool: 'Select',
    zoom: 1,
    panX: 0,
    panY: 0,
    // Document state (snapshot-based for clean Undo/Redo)
    imageLayer: null, // { url, bitmap, natW, natH }
    strokes: [],
    texts: [],
    undoStack: [],
    redoStack: []
  };

  var stageEl = $('stage');
  var artEl = $('art');
  var canvas = $('art-canvas');
  var ctx = canvas.getContext('2d', { alpha: true });
  var pendingImportOpensEditor = false;
  var customFontFamily = "'Space Grotesk', system-ui, sans-serif";
  var loadedFonts = [];

  function cloneDocState() {
    return {
      imageLayer: ed.imageLayer,
      strokes: ed.strokes.map(function (s) {
        return { color: s.color, width: s.width, points: s.points.slice() };
      }),
      texts: ed.texts.map(function (t) {
        return { text: t.text, x: t.x, y: t.y, sizeRatio: t.sizeRatio, weight: t.weight, color: t.color, font: t.font };
      })
    };
  }

  function releaseUnusedUrl(layer) {
    if (!layer || !layer.url) return;
    var used = (ed.imageLayer && ed.imageLayer.url === layer.url);
    if (!used) {
      for (var i = 0; i < ed.undoStack.length; i++) {
        if (ed.undoStack[i].imageLayer && ed.undoStack[i].imageLayer.url === layer.url) { used = true; break; }
      }
    }
    if (!used) {
      for (var j = 0; j < ed.redoStack.length; j++) {
        if (ed.redoStack[j].imageLayer && ed.redoStack[j].imageLayer.url === layer.url) { used = true; break; }
      }
    }
    if (!used) URL.revokeObjectURL(layer.url);
  }

  function pushUndoSnapshot() {
    var prevRedo = ed.redoStack.splice(0, ed.redoStack.length);
    ed.undoStack.push(cloneDocState());
    if (ed.undoStack.length > 30) {
      var dropped = ed.undoStack.shift();
      if (dropped && dropped.imageLayer) releaseUnusedUrl(dropped.imageLayer);
    }
    for (var i = 0; i < prevRedo.length; i++) {
      if (prevRedo[i].imageLayer) releaseUnusedUrl(prevRedo[i].imageLayer);
    }
    syncUndoRedoButtons();
  }

  function applyDocSnapshot(snap) {
    ed.imageLayer = snap.imageLayer;
    ed.strokes = snap.strokes.map(function (s) { return { color: s.color, width: s.width, points: s.points.slice() }; });
    ed.texts = snap.texts.map(function (t) { return Object.assign({}, t); });
    scheduleCanvasDraw();
    syncUndoRedoButtons();
  }

  function undo() {
    if (!ed.undoStack.length) return;
    ed.redoStack.push(cloneDocState());
    var prev = ed.undoStack.pop();
    applyDocSnapshot(prev);
  }

  function redo() {
    if (!ed.redoStack.length) return;
    ed.undoStack.push(cloneDocState());
    var next = ed.redoStack.pop();
    applyDocSnapshot(next);
  }

  function syncUndoRedoButtons() {
    $('un').classList.toggle('dim', ed.undoStack.length === 0);
    $('re').classList.toggle('dim', ed.redoStack.length === 0);
  }

  $('un').addEventListener('click', undo);
  $('re').addEventListener('click', redo);

  function openEditorWithSize(w, h, ppi, title) {
    ed.w = Math.max(1, w);
    ed.h = Math.max(1, h);
    ed.ppi = ppi || 72;
    ed.name = title || 'Custom Artboard';
    ed.zoom = 1;
    ed.panX = 0;
    ed.panY = 0;
    $('ed-title').textContent = ed.name;
    $('fnm').value = ed.name;
    applyArtTransform();
    fd();
    navigateTo('editor', true);
    scheduleCanvasResize();
  }

  /* ==================== 5. CANVAS LAYOUT & rAF RENDERER ==================== */
  var stageRect = { width: 320, height: 320 };
  var resizeRaf = 0;
  var drawRaf = 0;

  function scheduleCanvasResize() {
    if (!resizeRaf) resizeRaf = requestAnimationFrame(updateCanvasBoxSize);
  }

  function updateCanvasBoxSize() {
    resizeRaf = 0;
    var sw = stageEl.clientWidth || 320;
    var sh = stageEl.clientHeight || 360;
    stageRect.width = sw;
    stageRect.height = sh;

    var maxW = Math.round(sw * 0.78);
    var maxH = Math.round(sh * 0.92);
    var ratio = ed.w / ed.h;
    var boxW = maxW;
    var boxH = Math.round(boxW / ratio);
    if (boxH > maxH) {
      boxH = maxH;
      boxW = Math.round(boxH * ratio);
    }
    boxW = Math.max(80, boxW);
    boxH = Math.max(80, boxH);

    artEl.style.width = boxW + 'px';
    artEl.style.height = boxH + 'px';
    artEl.style.aspectRatio = ed.w + ' / ' + ed.h;

    var dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.max(1, Math.round(boxW * dpr));
    canvas.height = Math.max(1, Math.round(boxH * dpr));
    drawCanvasNow();
  }

  if (typeof ResizeObserver !== 'undefined') {
    new ResizeObserver(scheduleCanvasResize).observe(stageEl);
  } else {
    window.addEventListener('resize', scheduleCanvasResize, { passive: true });
  }

  function scheduleCanvasDraw() {
    if (!drawRaf) drawRaf = requestAnimationFrame(drawCanvasNow);
  }

  function drawCanvasNow() {
    drawRaf = 0;
    var cw = canvas.width;
    var ch = canvas.height;
    if (!cw || !ch) return;

    ctx.clearRect(0, 0, cw, ch);
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(0, 0, cw, ch);

    if (ed.imageLayer && ed.imageLayer.img) {
      var img = ed.imageLayer.img;
      var iw = ed.imageLayer.natW;
      var ih = ed.imageLayer.natH;
      var scale = Math.min(cw / iw, ch / ih);
      var dw = iw * scale;
      var dh = ih * scale;
      var dx = (cw - dw) / 2;
      var dy = (ch - dh) / 2;
      ctx.drawImage(img, dx, dy, dw, dh);
    }

    var minSide = Math.min(cw, ch);
    ctx.lineCap = 'round';
    ctx.lineJoin = 'round';

    for (var i = 0; i < ed.strokes.length; i++) {
      var st = ed.strokes[i];
      if (!st.points || st.points.length < 2) continue;
      ctx.strokeStyle = st.color || '#000000';
      ctx.lineWidth = Math.max(1.5, (st.width || 0.006) * minSide);
      ctx.beginPath();
      ctx.moveTo(st.points[0].x * cw, st.points[0].y * ch);
      for (var j = 1; j < st.points.length; j++) {
        ctx.lineTo(st.points[j].x * cw, st.points[j].y * ch);
      }
      ctx.stroke();
    }

    if (activeStroke && activeStroke.points.length >= 2) {
      ctx.strokeStyle = activeStroke.color;
      ctx.lineWidth = Math.max(1.5, activeStroke.width * minSide);
      ctx.beginPath();
      ctx.moveTo(activeStroke.points[0].x * cw, activeStroke.points[0].y * ch);
      for (var k = 1; k < activeStroke.points.length; k++) {
        ctx.lineTo(activeStroke.points[k].x * cw, activeStroke.points[k].y * ch);
      }
      ctx.stroke();
    }

    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    for (var ti = 0; ti < ed.texts.length; ti++) {
      var t = ed.texts[ti];
      var pxSize = Math.max(10, Math.round((t.sizeRatio || 0.05) * minSide));
      ctx.font = (t.weight || 700) + ' ' + pxSize + 'px ' + (t.font || customFontFamily);
      ctx.fillStyle = t.color || '#000000';
      ctx.fillText(t.text, t.x * cw, t.y * ch, cw * 0.9);
    }
  }

  /* ==================== 6. POINTER EVENTS: DRAWING + PINCH/PAN (rAF + transform ONLY) ==================== */
  var activePointers = new Map();
  var activeStroke = null;
  var transformRaf = 0;
  var pinchStartDist = 0;
  var pinchStartZoom = 1;
  var panStartCenter = null;
  var panStartOffset = { x: 0, y: 0 };

  function applyArtTransform() {
    transformRaf = 0;
    artEl.style.transform = 'translate3d(' + ed.panX.toFixed(1) + 'px,' + ed.panY.toFixed(1) + 'px,0) scale(' + ed.zoom.toFixed(3) + ')';
  }

  function scheduleArtTransform() {
    if (!transformRaf) transformRaf = requestAnimationFrame(applyArtTransform);
  }

  function pointerDistance(p1, p2) {
    var dx = p1.x - p2.x;
    var dy = p1.y - p2.y;
    return Math.sqrt(dx * dx + dy * dy);
  }

  function pointerMidpoint(p1, p2) {
    return { x: (p1.x + p2.x) * 0.5, y: (p1.y + p2.y) * 0.5 };
  }

  var cachedCanvasRect = null;

  stageEl.addEventListener('pointerdown', function (e) {
    activePointers.set(e.pointerId, { x: e.clientX, y: e.clientY });
    if (stageEl.setPointerCapture) {
      try { stageEl.setPointerCapture(e.pointerId); } catch (_) {}
    }

    if (activePointers.size === 2) {
      // Cancel single-finger stroke if second finger lands for pinch/pan
      activeStroke = null;
      var pts = Array.from(activePointers.values());
      pinchStartDist = pointerDistance(pts[0], pts[1]) || 1;
      pinchStartZoom = ed.zoom;
      panStartCenter = pointerMidpoint(pts[0], pts[1]);
      panStartOffset = { x: ed.panX, y: ed.panY };
      return;
    }

    if (activePointers.size === 1 && (ed.tool === 'Pen') && e.target === canvas) {
      cachedCanvasRect = canvas.getBoundingClientRect();
      var nx = (e.clientX - cachedCanvasRect.left) / (cachedCanvasRect.width || 1);
      var ny = (e.clientY - cachedCanvasRect.top) / (cachedCanvasRect.height || 1);
      if (nx >= 0 && nx <= 1 && ny >= 0 && ny <= 1) {
        activeStroke = {
          color: '#000000',
          width: 0.008,
          points: [{ x: nx, y: ny }]
        };
      }
    }
  });

  stageEl.addEventListener('pointermove', function (e) {
    if (!activePointers.has(e.pointerId)) return;
    activePointers.set(e.pointerId, { x: e.clientX, y: e.clientY });

    if (activePointers.size === 2 && panStartCenter) {
      var pts = Array.from(activePointers.values());
      var dist = pointerDistance(pts[0], pts[1]);
      var mid = pointerMidpoint(pts[0], pts[1]);
      ed.zoom = Math.max(0.5, Math.min(4, pinchStartZoom * (dist / pinchStartDist)));
      ed.panX = panStartOffset.x + (mid.x - panStartCenter.x);
      ed.panY = panStartOffset.y + (mid.y - panStartCenter.y);
      scheduleArtTransform();
      return;
    }

    if (activePointers.size === 1 && activeStroke && cachedCanvasRect) {
      var nx = Math.max(0, Math.min(1, (e.clientX - cachedCanvasRect.left) / (cachedCanvasRect.width || 1)));
      var ny = Math.max(0, Math.min(1, (e.clientY - cachedCanvasRect.top) / (cachedCanvasRect.height || 1)));
      activeStroke.points.push({ x: nx, y: ny });
      scheduleCanvasDraw();
    }
  });

  function endPointer(e) {
    activePointers.delete(e.pointerId);
    if (activePointers.size < 2) {
      panStartCenter = null;
    }
    if (activePointers.size === 0 && activeStroke) {
      if (activeStroke.points.length >= 2) {
        pushUndoSnapshot();
        ed.strokes.push(activeStroke);
      }
      activeStroke = null;
      cachedCanvasRect = null;
      scheduleCanvasDraw();
    }
  }

  stageEl.addEventListener('pointerup', endPointer);
  stageEl.addEventListener('pointercancel', endPointer);

  /* ==================== 7. EDITOR TOOLS TRAY, TEXT SHEET, MENUS ==================== */
  var tools = [
    ['Select', 'M4 3l16 7-7 3-3 7z'],
    ['Direct', 'M9 3v10l3-2 3 6 2-1-3-6h4z'],
    ['Wand', 'M4 20L15 9M15 4v4M13 6h4M19 12v3M17.5 13.5h3'],
    ['Pen', 'M4 20l1-5L16 4l4 4L9 19z']
  ];
  var tr = $('tr');
  var trHtml = '';
  for (var tri = 0; tri < tools.length; tri++) {
    var tl = tools[tri];
    trHtml += '<button class="b' + (tri ? '' : ' on') + '" type="button" data-tool="' + tl[0] + '">' +
      '<svg width="18" height="18" viewBox="0 0 24 24" fill="' + (tri ? 'none' : 'currentColor') + '" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="' + tl[1] + '"/></svg>' +
      tl[0] + '</button>';
  }
  tr.innerHTML = trHtml + '<button class="b" id="tc" type="button" aria-label="Close tools">✕</button>';

  tr.addEventListener('click', function (e) {
    var b = e.target.closest('button');
    if (!b || b.id === 'tc') return;
    ed.tool = b.dataset.tool || 'Select';
    var btns = tr.querySelectorAll('.b');
    for (var i = 0; i < btns.length; i++) {
      btns[i].classList.toggle('on', btns[i] === b);
    }
    toast(ed.tool + ' tool');
  });

  function tools_(on) {
    tr.classList.toggle('show', on);
    $('bt').classList.toggle('on', on);
  }

  $('bt').addEventListener('click', function () {
    tools_(!tr.classList.contains('show'));
  });
  $('tc').addEventListener('click', function () {
    tools_(false);
  });

  function shut() {
    editorScreen.classList.remove('sh-text', 'sh-dl');
    $('bx').classList.remove('on');
  }

  $('bx').addEventListener('click', function () {
    tools_(false);
    editorScreen.classList.add('sh-text');
    $('bx').classList.add('on');
  });

  var closeEls = editorScreen.querySelectorAll('[data-x]');
  for (var ci = 0; ci < closeEls.length; ci++) {
    closeEls[ci].addEventListener('click', shut);
  }
  $('o1').addEventListener('click', shut);
  $('o2').addEventListener('click', shut);

  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
      if (currentScreen === 'home') closeS(true);
      else { shut(); menu(null); }
    }
  });

  var L = {
    en: ['Import downloaded English fonts', 'Default English text styles', 'Add a heading', 'Add a subheading', 'Add a little bit of body text'],
    bn: ['ডাউনলোড করা বাংলা ফন্ট ইমপোর্ট করুন', 'ডিফল্ট বাংলা টেক্সট স্টাইল', 'শিরোনাম যোগ করুন', 'উপশিরোনাম যোগ করুন', 'এখানে সামান্য লেখা যোগ করুন']
  };
  var currentLang = 'en';

  function lang(l) {
    currentLang = l;
    var a = L[l];
    $('us').textContent = 'TTF • OTF • WOFF  ' + a[0];
    $('dl2').textContent = a[1];
    $('s1').textContent = a[2];
    $('s2').textContent = a[3];
    $('s3').textContent = a[4];
    var lgBtns = $('lg').querySelectorAll('.b');
    for (var i = 0; i < lgBtns.length; i++) {
      lgBtns[i].classList.toggle('on', lgBtns[i].dataset.l === l);
    }
  }

  $('lg').addEventListener('click', function (e) {
    if (e.target.dataset.l) lang(e.target.dataset.l);
  });
  lang('en');

  function addTextToCanvas(text, sizeRatio, weight) {
    pushUndoSnapshot();
    var offsetY = 0.5 + ((ed.texts.length % 5) - 2) * 0.08;
    ed.texts.push({
      text: text,
      x: 0.5,
      y: Math.max(0.15, Math.min(0.85, offsetY)),
      sizeRatio: sizeRatio,
      weight: weight,
      color: '#000000',
      font: customFontFamily
    });
    scheduleCanvasDraw();
    shut();
    toast('Added text');
  }

  $('s1').addEventListener('click', function () { addTextToCanvas($('s1').textContent, 0.09, 700); });
  $('s2').addEventListener('click', function () { addTextToCanvas($('s2').textContent, 0.065, 700); });
  $('s3').addEventListener('click', function () { addTextToCanvas($('s3').textContent, 0.045, 500); });
  $('btn-add-textbox').addEventListener('click', function () {
    addTextToCanvas(currentLang === 'bn' ? 'নতুন টেক্সট' : 'Your text here', 0.06, 700);
  });

  $('btn-upload-font').addEventListener('click', function () { $('fi-font').click(); });
  $('fi-font').addEventListener('change', function () {
    var file = this.files[0];
    this.value = '';
    if (!file) return;
    var fontUrl = URL.createObjectURL(file);
    var famName = 'CustomFont_' + Date.now();
    if (typeof FontFace !== 'undefined') {
      var face = new FontFace(famName, 'url(' + fontUrl + ')');
      face.load().then(function (loaded) {
        document.fonts.add(loaded);
        loadedFonts.push(fontUrl);
        customFontFamily = '"' + famName + '", "Space Grotesk", sans-serif';
        toast('Font loaded: ' + file.name);
      }).catch(function () {
        URL.revokeObjectURL(fontUrl);
        toast('Could not load font');
      });
    } else {
      URL.revokeObjectURL(fontUrl);
      toast('Font selected: ' + file.name);
    }
  });

  /* ==================== 8. MENUS & IMAGE IMPORT (DOWNSCALE TO <= 2048px, OBJECT URL) ==================== */
  var M = {
    Home: ['New', 'Open recent', 'Templates', 'Projects'],
    File: ['New', 'Open', 'Import*', 'Save', 'Save as', 'Export**', 'Share'],
    Edit: ['Undo', 'Redo', 'Cut', 'Copy', 'Paste', 'Duplicate', 'Delete', 'Select all'],
    Object: ['Group', 'Ungroup', 'Arrange', 'Align', 'Rotate', 'Flip', 'Lock', 'Hide'],
    Effect: ['Drop shadow', 'Blur', 'Glow', 'Opacity', 'Blend mode', 'Gradient']
  };
  var mn = $('mn');
  var pn = $('pn');
  var curMenu = null;

  mn.innerHTML = Object.keys(M).map(function (k) {
    return '<button class="b" type="button" role="tab" data-m="' + k + '">' + k + '</button>';
  }).join('');

  var toastTimer = 0;
  function toast(text) {
    var e = $('ts');
    e.textContent = text;
    e.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { e.classList.remove('show'); }, 1400);
  }

  function menu(k) {
    curMenu = k;
    var tabs = mn.querySelectorAll('.b');
    for (var i = 0; i < tabs.length; i++) {
      tabs[i].classList.toggle('on', tabs[i].dataset.m === k);
    }
    if (!k) {
      pn.classList.remove('show');
      return;
    }
    pn.innerHTML = M[k].map(function (o) {
      var c = o.indexOf('**') > 0 ? ' pu' : o.indexOf('*') > 0 ? ' hi' : '';
      return '<button class="b' + c + '" type="button">' + o.replace(/\*/g, '') + '</button>';
    }).join('');
    pn.classList.add('show');
  }

  mn.addEventListener('click', function (e) {
    var b = e.target.closest('[data-m]');
    if (b) menu(curMenu === b.dataset.m ? null : b.dataset.m);
  });

  pn.addEventListener('click', function (e) {
    var b = e.target.closest('.b');
    if (!b) return;
    var t = b.textContent;
    var fromMenu = curMenu;
    menu(null);

    if (fromMenu === 'Home') {
      if (t === 'Templates' || t === 'Projects') {
        navigateTo('home', false);
        return;
      }
      if (t === 'New') {
        navigateTo('home', false);
        openS(1080, 1080, 72, 'New artboard');
        return;
      }
    }

    if (t === 'Import') {
      pendingImportOpensEditor = false;
      $('fi').click();
    } else if (t === 'Export') {
      tools_(false);
      fd();
      editorScreen.classList.add('sh-dl');
    } else if (t === 'New') {
      navigateTo('home', false);
      openS(1080, 1080, 72, 'New artboard');
    } else if (t === 'Undo') {
      undo();
    } else if (t === 'Redo') {
      redo();
    } else if (t === 'Delete') {
      if (ed.imageLayer || ed.strokes.length || ed.texts.length) {
        pushUndoSnapshot();
        ed.imageLayer = null;
        ed.strokes = [];
        ed.texts = [];
        scheduleCanvasDraw();
        toast('Cleared canvas');
      } else {
        toast('Nothing to delete');
      }
    } else if (t === 'Rotate') {
      ed.zoom = 1;
      ed.panX = 0;
      ed.panY = 0;
      scheduleArtTransform();
      toast('Reset view');
    } else {
      toast(t);
    }
  });

  document.addEventListener('click', function (e) {
    if (curMenu && !e.target.closest('#pn,#mn')) menu(null);
  });

  function downscaleImageToObjectUrl(file, maxSide) {
    return new Promise(function (resolve, reject) {
      var rawUrl = URL.createObjectURL(file);
      var img = new Image();
      img.onload = function () {
        var iw = img.naturalWidth || img.width || 1;
        var ih = img.naturalHeight || img.height || 1;
        var longest = Math.max(iw, ih);
        if (longest <= maxSide) {
          resolve({ url: rawUrl, img: img, natW: iw, natH: ih });
          return;
        }
        var ratio = maxSide / longest;
        var tw = Math.max(1, Math.round(iw * ratio));
        var th = Math.max(1, Math.round(ih * ratio));
        var off = document.createElement('canvas');
        off.width = tw;
        off.height = th;
        var octx = off.getContext('2d');
        octx.drawImage(img, 0, 0, tw, th);
        URL.revokeObjectURL(rawUrl);
        off.toBlob(function (blob) {
          if (!blob) {
            reject(new Error('Image downscale failed'));
            return;
          }
          var scaledUrl = URL.createObjectURL(blob);
          var scaledImg = new Image();
          scaledImg.onload = function () {
            resolve({ url: scaledUrl, img: scaledImg, natW: tw, natH: th });
          };
          scaledImg.onerror = function () {
            URL.revokeObjectURL(scaledUrl);
            reject(new Error('Scaled image decode failed'));
          };
          scaledImg.src = scaledUrl;
        }, 'image/png');
      };
      img.onerror = function () {
        URL.revokeObjectURL(rawUrl);
        reject(new Error('Image load failed'));
      };
      img.src = rawUrl;
    });
  }

  $('fi').addEventListener('change', function () {
    var file = this.files[0];
    this.value = '';
    if (!file) return;
    var shouldOpenEditor = pendingImportOpensEditor;
    pendingImportOpensEditor = false;

    if (file.type.indexOf('image') === 0) {
      downscaleImageToObjectUrl(file, 2048).then(function (layer) {
        if (shouldOpenEditor) {
          openEditorWithSize(layer.natW, layer.natH, 72, file.name.replace(/\.[^.]+$/, '') || 'Imported');
        }
        pushUndoSnapshot();
        ed.imageLayer = layer;
        scheduleCanvasDraw();
        toast('Imported ' + file.name);
      }).catch(function () {
        toast('Could not import ' + file.name);
      });
    } else {
      if (shouldOpenEditor) openEditorWithSize(1080, 1080, 72, 'Custom Artboard');
      toast('Imported ' + file.name);
    }
  });

  /* ==================== 9. DOWNLOAD SHEET & NON-BLOCKING WEB WORKER EXPORT ==================== */
  var F = ['PNG', 'JPG', 'PDF', 'SVG', 'EPS'];
  var fIdx = 0;
  var qIdx = 1;

  try {
    var savedPrefs = localStorage.getItem('vp_dl_prefs');
    if (savedPrefs) {
      var parsedPrefs = JSON.parse(savedPrefs);
      if (typeof parsedPrefs.fIdx === 'number') fIdx = Math.max(0, Math.min(4, parsedPrefs.fIdx));
      if (typeof parsedPrefs.qIdx === 'number') qIdx = Math.max(0, Math.min(2, parsedPrefs.qIdx));
      if (parsedPrefs.saveOn) $('sv').classList.add('on');
    }
  } catch (_) {}

  function fd() {
    var n = F[fIdx];
    var s = +$('sz').value;
    var pxW = Math.round(ed.w * s);
    var pxH = Math.round(ed.h * s);
    $('ft').innerHTML = F.map(function (x, i) {
      return '<button class="b' + (i === fIdx ? ' on' : '') + '" type="button" data-f="' + i + '">' + x + (i === 0 ? '<small>Suggested</small>' : '') + '</button>';
    }).join('');
    $('ext').textContent = '.' + n.toLowerCase();
    $('gd').textContent = 'Download ' + n;
    $('sz').disabled = (n === 'SVG' || n === 'EPS');
    $('inf').textContent = (n === 'SVG' || n === 'EPS')
      ? 'Vector · scales to any size'
      : pxW + ' × ' + pxH + ' px · ' + s + 'x · ' + ed.ppi + ' DPI · ' + (n === 'JPG' ? ['Smaller file', 'High quality', 'Fits size limit'][qIdx] : 'Lossless');
    $('tp').disabled = (n === 'JPG');
    if (n === 'JPG') $('tp').classList.remove('on');
    var qBtns = $('ql').querySelectorAll('.b');
    for (var i = 0; i < qBtns.length; i++) {
      qBtns[i].classList.toggle('on', i === qIdx);
    }
  }

  $('ft').addEventListener('click', function (e) {
    var b = e.target.closest('[data-f]');
    if (b) { fIdx = +b.dataset.f; saveDlPrefs(); fd(); }
  });

  $('ql').addEventListener('click', function (e) {
    var b = e.target.closest('.b');
    if (!b) return;
    var idx = Array.prototype.indexOf.call($('ql').children, b);
    if (idx >= 0) { qIdx = idx; saveDlPrefs(); fd(); }
  });

  $('sz').addEventListener('input', fd);
  ['tp', 'sv'].forEach(function (id) {
    $(id).addEventListener('click', function () {
      this.classList.toggle('on');
      saveDlPrefs();
    });
  });

  function saveDlPrefs() {
    if (!$('sv').classList.contains('on')) return;
    try {
      localStorage.setItem('vp_dl_prefs', JSON.stringify({ fIdx: fIdx, qIdx: qIdx, saveOn: true }));
    } catch (_) {}
  }

  var exportWorker = null;
  var workerSeq = 0;
  var pendingWorkerJobs = new Map();

  function getExportWorker() {
    if (exportWorker) return exportWorker;
    try {
      exportWorker = new Worker('export-worker.js');
      exportWorker.onmessage = function (ev) {
        var job = pendingWorkerJobs.get(ev.data.id);
        if (!job) return;
        pendingWorkerJobs.delete(ev.data.id);
        if (ev.data.ok) job.resolve(ev.data.blob);
        else job.reject(new Error(ev.data.error || 'fallback'));
      };
      exportWorker.onerror = function () {
        exportWorker = null;
      };
    } catch (_) {
      exportWorker = null;
    }
    return exportWorker;
  }

  function renderExportOffscreenCanvas(outW, outH, transparent, forceOpaqueBg) {
    var oc = document.createElement('canvas');
    oc.width = outW;
    oc.height = outH;
    var octx = oc.getContext('2d');
    if (!transparent || forceOpaqueBg) {
      octx.fillStyle = '#ffffff';
      octx.fillRect(0, 0, outW, outH);
    }
    if (ed.imageLayer && ed.imageLayer.img) {
      var img = ed.imageLayer.img;
      var scale = Math.min(outW / ed.imageLayer.natW, outH / ed.imageLayer.natH);
      var dw = ed.imageLayer.natW * scale;
      var dh = ed.imageLayer.natH * scale;
      octx.drawImage(img, (outW - dw) / 2, (outH - dh) / 2, dw, dh);
    }
    var minSide = Math.min(outW, outH);
    octx.lineCap = 'round';
    octx.lineJoin = 'round';
    for (var i = 0; i < ed.strokes.length; i++) {
      var st = ed.strokes[i];
      if (!st.points || st.points.length < 2) continue;
      octx.strokeStyle = st.color || '#000000';
      octx.lineWidth = Math.max(2, (st.width || 0.006) * minSide);
      octx.beginPath();
      octx.moveTo(st.points[0].x * outW, st.points[0].y * outH);
      for (var j = 1; j < st.points.length; j++) {
        octx.lineTo(st.points[j].x * outW, st.points[j].y * outH);
      }
      octx.stroke();
    }
    octx.textAlign = 'center';
    octx.textBaseline = 'middle';
    for (var ti = 0; ti < ed.texts.length; ti++) {
      var t = ed.texts[ti];
      var pxSize = Math.max(12, Math.round((t.sizeRatio || 0.05) * minSide));
      octx.font = (t.weight || 700) + ' ' + pxSize + 'px ' + (t.font || customFontFamily);
      octx.fillStyle = t.color || '#000000';
      octx.fillText(t.text, t.x * outW, t.y * outH, outW * 0.9);
    }
    return oc;
  }

  function triggerBlobDownload(blob, filename) {
    var url = URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setTimeout(function () { URL.revokeObjectURL(url); }, 4000);
  }

  function runExport() {
    var format = F[fIdx];
    var scale = +$('sz').value;
    var outW = Math.max(1, Math.round(ed.w * scale));
    var outH = Math.max(1, Math.round(ed.h * scale));
    var transparent = $('tp').classList.contains('on');
    var quality = [0.65, 0.92, 0.8][qIdx] || 0.92;
    var baseName = ($('fnm').value || 'Custom Artboard').trim();
    var fileName = baseName + '.' + format.toLowerCase();

    toast('Exporting ' + format + '…');

    // Yield frame so UI stays responsive before export work
    setTimeout(function () {
      var worker = getExportWorker();

      if (format === 'SVG' || format === 'EPS') {
        var payload = {
          width: ed.w,
          height: ed.h,
          ppi: ed.ppi,
          transparent: transparent,
          strokes: ed.strokes,
          texts: ed.texts,
          rasterDataUrl: null
        };
        if (worker) {
          var id = ++workerSeq;
          new Promise(function (resolve, reject) {
            pendingWorkerJobs.set(id, { resolve: resolve, reject: reject });
            worker.postMessage({ id: id, format: format, payload: payload });
          }).then(function (blob) {
            triggerBlobDownload(blob, fileName);
            shut();
            toast('Saved ' + fileName);
          }).catch(function () {
            shut();
            toast('Export failed');
          });
        } else {
          var fallbackBlob = new Blob(['<svg xmlns="http://www.w3.org/2000/svg" width="' + ed.w + '" height="' + ed.h + '"></svg>'], { type: 'image/svg+xml' });
          triggerBlobDownload(fallbackBlob, fileName);
          shut();
          toast('Saved ' + fileName);
        }
        return;
      }

      var oc = renderExportOffscreenCanvas(outW, outH, transparent, format === 'JPG' || format === 'PDF');
      if (format === 'PDF') {
        oc.toBlob(function (jpegBlob) {
          if (!jpegBlob) { toast('Export failed'); return; }
          jpegBlob.arrayBuffer().then(function (buf) {
            if (worker) {
              var id = ++workerSeq;
              pendingWorkerJobs.set(id, {
                resolve: function (pdfBlob) {
                  triggerBlobDownload(pdfBlob, fileName);
                  shut();
                  toast('Saved ' + fileName);
                },
                reject: function () { toast('PDF export failed'); }
              });
              worker.postMessage({ id: id, format: 'PDF', payload: { width: outW, height: outH, ppi: ed.ppi, jpegBuffer: buf } }, [buf]);
            }
          });
        }, 'image/jpeg', quality);
        return;
      }

      var mime = format === 'JPG' ? 'image/jpeg' : 'image/png';
      if (worker && typeof createImageBitmap !== 'undefined' && typeof OffscreenCanvas !== 'undefined') {
        createImageBitmap(oc).then(function (bmp) {
          var id = ++workerSeq;
          pendingWorkerJobs.set(id, {
            resolve: function (blob) {
              triggerBlobDownload(blob, fileName);
              shut();
              toast('Saved ' + fileName);
            },
            reject: function () {
              oc.toBlob(function (blob) {
                if (blob) triggerBlobDownload(blob, fileName);
                shut();
                toast('Saved ' + fileName);
              }, mime, quality);
            }
          });
          worker.postMessage({ id: id, format: format, payload: { width: outW, height: outH, transparent: transparent, quality: quality, bitmap: bmp } }, [bmp]);
        }).catch(function () {
          oc.toBlob(function (blob) {
            if (blob) triggerBlobDownload(blob, fileName);
            shut();
            toast('Saved ' + fileName);
          }, mime, quality);
        });
      } else {
        oc.toBlob(function (blob) {
          if (blob) triggerBlobDownload(blob, fileName);
          shut();
          toast('Saved ' + fileName);
        }, mime, quality);
      }
    }, 0);
  }

  $('gd').addEventListener('click', runExport);
  $('btn-share-dl').addEventListener('click', function () {
    toast('Preparing ' + F[fIdx] + ' share…');
    runExport();
  });

  fd();
  syncUndoRedoButtons();
})();
