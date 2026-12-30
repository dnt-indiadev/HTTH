(() => {
  const canvas = document.getElementById('gameCanvas');
  const ctx = canvas.getContext('2d');
  const state = {
    connected: false,
    inWorld: false,
    player: { name: 'Hải Tặc', clazz: 1, level: 1, hp: 100, hpMax: 100, mp: 100, mpMax: 100, x: 300, y: 210, beri: 0, ruby: 0, maxBag: 60, maxBox: 60, pointAttribute: 0 },
    mapId: 0,
    mapName: 'Bãi biển hoang sơ',
    npcs: [],
    selectedClazz: 1,
    dir: { dx: 0, dy: 0 },
    lastMoveSent: 0,
    buffAura: false
  };

  const CLASS_COLORS = { 1: '#ef4444', 2: '#22c55e', 3: '#f59e0b', 4: '#a855f7', 5: '#38bdf8' };
  const CLASS_LABELS = { 1: 'Võ Sĩ', 2: 'Kiếm Khách', 3: 'Đầu Bếp', 4: 'Hoa Tiêu', 5: 'Xạ Thủ' };

  const wsProto = location.protocol === 'https:' ? 'wss:' : 'ws:';
  const ws = new WebSocket(`${wsProto}//${location.host}/ws`);

  function addLog(msg) {
    const box = document.getElementById('logBox');
    const div = document.createElement('div');
    div.className = 'log-line';
    div.textContent = msg;
    box.appendChild(div);
    while (box.children.length > 4) box.removeChild(box.firstChild);
    setTimeout(() => div.remove(), 8000);
  }

  function send(obj) {
    if (ws.readyState === WebSocket.OPEN) ws.send(JSON.stringify(obj));
  }

  function updateHud() {
    const p = state.player;
    document.getElementById('hudName').textContent = `${p.name} (${CLASS_LABELS[p.clazz] || 'Hải Tặc'})`;
    document.getElementById('hudLv').textContent = `Lv.${p.level}`;
    const hpPct = p.hpMax > 0 ? Math.min(100, Math.round((p.hp / p.hpMax) * 100)) : 100;
    const mpPct = p.mpMax > 0 ? Math.min(100, Math.round((p.mp / p.mpMax) * 100)) : 100;
    document.getElementById('hpFill').style.width = `${hpPct}%`;
    document.getElementById('mpFill').style.width = `${mpPct}%`;
    document.getElementById('hpText').textContent = `HP ${p.hp.toLocaleString('vi-VN')} / ${p.hpMax.toLocaleString('vi-VN')}`;
    document.getElementById('mpText').textContent = `MP ${p.mp.toLocaleString('vi-VN')} / ${p.mpMax.toLocaleString('vi-VN')}`;
    document.getElementById('hudBeri').textContent = p.beri.toLocaleString('vi-VN');
    document.getElementById('hudRuby').textContent = p.ruby.toLocaleString('vi-VN');
    document.getElementById('hudBag').textContent = p.maxBag;
    document.getElementById('hudBox').textContent = p.maxBox;
    document.getElementById('hudMap').textContent = state.mapName;
  }

  function showNotice(title, text) {
    document.getElementById('noticeTitle').textContent = title || 'Thông Báo';
    document.getElementById('noticeText').textContent = text || '';
    document.getElementById('noticeModal').classList.remove('hidden');
    if ((text || '').includes('BUFF FULL') || (text || '').includes('Buff Chiến Đấu')) {
      state.buffAura = true;
    }
  }

  function showNpcMenu(msg) {
    document.getElementById('npcModalTitle').textContent = msg.title || `NPC #${msg.npcId}`;
    const list = document.getElementById('npcMenuList');
    list.innerHTML = '';
    for (const opt of msg.options) {
      const btn = document.createElement('button');
      btn.className = 'menu-item' + (opt.index === 0 && msg.npcId === -200 ? ' highlight' : '');
      btn.textContent = opt.text;
      btn.onclick = () => {
        document.getElementById('npcModal').classList.add('hidden');
        send({ type: 'select_menu', npcId: msg.npcId, idMenu: msg.idMenu, index: opt.index });
      };
      list.appendChild(btn);
    }
    document.getElementById('npcModal').classList.remove('hidden');
  }

  ws.onopen = () => {
    state.connected = true;
    document.getElementById('hudStatus').textContent = 'Đã nối WebSocket -> TCP 2239';
  };

  ws.onclose = () => {
    state.connected = false;
    document.getElementById('hudStatus').textContent = 'Mất kết nối server';
  };

  ws.onmessage = (ev) => {
    const msg = JSON.parse(ev.data);
    if (msg.type === 'handshake') {
      document.getElementById('hudStatus').textContent = 'Server HTTH sẵn sàng';
    } else if (msg.type === 'guest_account') {
      addLog(`Tài khoản nhanh: ${msg.user}`);
    } else if (msg.type === 'char_list') {
      if (msg.chars.length > 0 && !state.inWorld) {
        send({ type: 'select_char', index: 0 });
      }
    } else if (msg.type === 'login_ok') {
      if (msg.chars && msg.chars.length > 0) {
        send({ type: 'select_char', index: 0 });
      } else {
        document.getElementById('loginStep').classList.add('hidden');
        document.getElementById('createStep').classList.remove('hidden');
        document.getElementById('inpCharName').value = `htth${Math.floor(1000 + Math.random() * 8999)}`;
      }
    } else if (msg.type === 'map') {
      state.inWorld = true;
      document.getElementById('loginModal').classList.add('hidden');
      state.mapId = msg.mapId;
      state.mapName = msg.mapName;
      state.player.x = msg.x || 300;
      state.player.y = msg.y || 200;
      state.player.hp = msg.hp;
      state.player.hpMax = msg.hpMax;
      state.player.mp = msg.mp;
      state.player.mpMax = msg.mpMax;
      addLog(`Đã tới ${msg.mapName} (Khu ${msg.zone})`);
      updateHud();
    } else if (msg.type === 'npcs') {
      state.npcs = msg.npcs || [];
      addLog(`Tải ${state.npcs.length} NPC trên bản đồ`);
    } else if (msg.type === 'player_stats') {
      Object.assign(state.player, {
        name: msg.name,
        clazz: msg.clazz,
        level: msg.level,
        hp: msg.hp,
        hpMax: msg.hpMax,
        mp: msg.mp,
        mpMax: msg.mpMax,
        pointAttribute: msg.pointAttribute
      });
      updateHud();
    } else if (msg.type === 'currency') {
      state.player.beri = msg.beri;
      state.player.ruby = msg.ruby;
      updateHud();
    } else if (msg.type === 'storage') {
      if (msg.maxBag) state.player.maxBag = msg.maxBag;
      if (msg.maxBox) state.player.maxBox = msg.maxBox;
      updateHud();
    } else if (msg.type === 'npc_menu') {
      showNpcMenu(msg);
    } else if (msg.type === 'notice') {
      showNotice(msg.title, msg.text);
      addLog(msg.text.split('\n')[0]);
    } else if (msg.type === 'error') {
      showNotice('Lỗi kết nối', msg.message);
    }
  };

  // UI handlers
  document.getElementById('btnGuestPlay').onclick = () => send({ type: 'login', guest: true });
  document.getElementById('btnLogin').onclick = () => {
    const user = document.getElementById('inpUser').value.trim();
    const pass = document.getElementById('inpPass').value.trim();
    if (!user || !pass) return showNotice('Thiếu thông tin', 'Nhập tên đăng nhập và mật khẩu, hoặc bấm Chơi Ngay.');
    send({ type: 'login', guest: false, user, pass });
  };
  document.querySelectorAll('#classGrid .class-btn').forEach((btn) => {
    btn.onclick = () => {
      document.querySelectorAll('#classGrid .class-btn').forEach((b) => b.classList.remove('active'));
      btn.classList.add('active');
      state.selectedClazz = Number(btn.dataset.clazz);
    };
  });
  document.getElementById('btnCreateChar').onclick = () => {
    const name = document.getElementById('inpCharName').value.trim();
    send({ type: 'create_char', name, clazz: state.selectedClazz });
  };
  document.getElementById('btnCloseNpc').onclick = () => document.getElementById('npcModal').classList.add('hidden');
  document.getElementById('btnCloseNotice').onclick = () => document.getElementById('noticeModal').classList.add('hidden');
  document.getElementById('btnFullscreen').onclick = () => {
    if (!document.fullscreenElement) document.documentElement.requestFullscreen?.().catch(() => {});
    else document.exitFullscreen?.().catch(() => {});
  };
  document.getElementById('btnThanBuff').onclick = () => {
    const hasBuffNpc = state.npcs.some((n) => n.id === -200);
    if (hasBuffNpc) send({ type: 'open_npc', npcId: -200 });
    else showNotice('Gợi ý', 'NPC Thần Buff đứng ở Bãi biển hoang sơ (Map 0), Làng Cối Xay Gió (Map 1) và Thị trấn Vỏ Sò (Map 9).');
  };
  document.getElementById('btnTeleport').onclick = () => {
    send({ type: 'select_menu', npcId: -200, idMenu: 0, index: 7 });
  };
  document.getElementById('btnNearNpc').onclick = () => {
    if (!state.npcs.length) return;
    let best = state.npcs[0], bestDist = Infinity;
    for (const n of state.npcs) {
      const d = Math.hypot(n.x - state.player.x, n.y - state.player.y);
      if (d < bestDist) { bestDist = d; best = n; }
    }
    send({ type: 'open_npc', npcId: best.id });
  };

  // Touch & keyboard movement
  const dirMap = { up: [0, -1], down: [0, 1], left: [-1, 0], right: [1, 0], center: [0, 0] };
  document.querySelectorAll('.dpad button').forEach((btn) => {
    const [dx, dy] = dirMap[btn.dataset.dir];
    const start = (e) => { e.preventDefault(); state.dir.dx = dx; state.dir.dy = dy; };
    const stop = (e) => { e.preventDefault(); state.dir.dx = 0; state.dir.dy = 0; };
    btn.addEventListener('pointerdown', start);
    btn.addEventListener('pointerup', stop);
    btn.addEventListener('pointercancel', stop);
    btn.addEventListener('pointerleave', stop);
  });
  const keysDown = new Set();
  window.addEventListener('keydown', (e) => { keysDown.add(e.key.toLowerCase()); syncKeys(); });
  window.addEventListener('keyup', (e) => { keysDown.delete(e.key.toLowerCase()); syncKeys(); });
  function syncKeys() {
    let dx = 0, dy = 0;
    if (keysDown.has('a') || keysDown.has('arrowleft')) dx -= 1;
    if (keysDown.has('d') || keysDown.has('arrowright')) dx += 1;
    if (keysDown.has('w') || keysDown.has('arrowup')) dy -= 1;
    if (keysDown.has('s') || keysDown.has('arrowdown')) dy += 1;
    state.dir.dx = dx;
    state.dir.dy = dy;
  }

  // Tap on canvas to walk or open tapped NPC
  canvas.addEventListener('pointerdown', (e) => {
    if (!state.inWorld) return;
    const rect = canvas.getBoundingClientRect();
    const cx = e.clientX - rect.left;
    const cy = e.clientY - rect.top;
    const worldX = state.player.x + (cx - rect.width / 2);
    const worldY = state.player.y + (cy - rect.height * 0.62);
    for (const n of state.npcs) {
      if (Math.hypot(n.x - worldX, n.y - worldY) < 42) {
        send({ type: 'open_npc', npcId: n.id });
        return;
      }
    }
    state.player.x = Math.max(40, Math.min(1000, Math.round(worldX)));
    state.player.y = Math.max(120, Math.min(300, Math.round(worldY)));
    send({ type: 'move', x: state.player.x, y: state.player.y });
  });

  function resize() {
    const dpr = window.devicePixelRatio || 1;
    canvas.width = Math.floor(canvas.clientWidth * dpr);
    canvas.height = Math.floor(canvas.clientHeight * dpr);
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  window.addEventListener('resize', resize);
  resize();

  function tick(ts) {
    if (state.inWorld && (state.dir.dx !== 0 || state.dir.dy !== 0)) {
      state.player.x = Math.max(40, Math.min(1000, state.player.x + state.dir.dx * 3.5));
      state.player.y = Math.max(120, Math.min(300, state.player.y + state.dir.dy * 2.5));
      if (ts - state.lastMoveSent > 220) {
        state.lastMoveSent = ts;
        send({ type: 'move', x: state.player.x, y: state.player.y });
      }
    }

    const w = canvas.clientWidth;
    const h = canvas.clientHeight;
    ctx.clearRect(0, 0, w, h);

    // Sky & sea horizon
    const grad = ctx.createLinearGradient(0, 0, 0, h);
    grad.addColorStop(0, '#0ea5e9');
    grad.addColorStop(0.45, '#38bdf8');
    grad.addColorStop(0.55, '#0284c7');
    grad.addColorStop(0.68, '#eab676');
    grad.addColorStop(1, '#c58940');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);

    // Camera transform centered on player
    const camX = w / 2 - state.player.x;
    const camY = h * 0.62 - state.player.y;

    // Ground path
    ctx.fillStyle = 'rgba(255,248,220,0.22)';
    ctx.fillRect(camX, camY + 135, 1100, 165);

    // Draw NPCs
    for (const n of state.npcs) {
      const nx = n.x + camX;
      const ny = n.y + camY;
      const isBuff = n.id === -200;
      if (isBuff) {
        const pulse = 26 + Math.sin(ts / 220) * 4;
        ctx.beginPath();
        ctx.arc(nx, ny - 16, pulse, 0, Math.PI * 2);
        ctx.fillStyle = 'rgba(250, 204, 21, 0.28)';
        ctx.fill();
      }
      ctx.fillStyle = isBuff ? '#f59e0b' : '#6366f1';
      ctx.beginPath();
      ctx.roundRect(nx - 14, ny - 34, 28, 34, 8);
      ctx.fill();
      ctx.fillStyle = '#fde68a';
      ctx.beginPath();
      ctx.arc(nx, ny - 42, 11, 0, Math.PI * 2);
      ctx.fill();
      ctx.font = 'bold 12px system-ui';
      ctx.textAlign = 'center';
      ctx.fillStyle = isBuff ? '#fef08a' : '#ffffff';
      ctx.strokeStyle = 'rgba(0,0,0,0.8)';
      ctx.lineWidth = 3;
      const label = isBuff ? '⚡ Thần Buff' : n.name;
      ctx.strokeText(label, nx, ny - 58);
      ctx.fillText(label, nx, ny - 58);
    }

    // Draw Player
    const px = state.player.x + camX;
    const py = state.player.y + camY;
    if (state.buffAura) {
      const r = 28 + Math.sin(ts / 150) * 5;
      ctx.beginPath();
      ctx.arc(px, py - 18, r, 0, Math.PI * 2);
      ctx.strokeStyle = 'rgba(250, 204, 21, 0.85)';
      ctx.lineWidth = 3;
      ctx.stroke();
    }
    ctx.fillStyle = CLASS_COLORS[state.player.clazz] || '#ef4444';
    ctx.beginPath();
    ctx.roundRect(px - 14, py - 34, 28, 34, 8);
    ctx.fill();
    ctx.fillStyle = '#fed7aa';
    ctx.beginPath();
    ctx.arc(px, py - 42, 11, 0, Math.PI * 2);
    ctx.fill();
    // Straw hat accent
    ctx.fillStyle = '#facc15';
    ctx.fillRect(px - 15, py - 52, 30, 5);
    ctx.fillStyle = '#dc2626';
    ctx.fillRect(px - 10, py - 55, 20, 3);
    ctx.font = 'bold 12px system-ui';
    ctx.textAlign = 'center';
    ctx.strokeStyle = 'rgba(0,0,0,0.85)';
    ctx.lineWidth = 3;
    ctx.strokeText(state.player.name, px, py - 60);
    ctx.fillStyle = '#86efac';
    ctx.fillText(state.player.name, px, py - 60);

    requestAnimationFrame(tick);
  }
  requestAnimationFrame(tick);
})();
