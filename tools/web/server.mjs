import http from 'node:http';
import net from 'node:net';
import crypto from 'node:crypto';
import fs from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const PUBLIC_DIR = path.join(__dirname, 'public');
const REPO_ROOT = path.resolve(__dirname, '..', '..');
const ICON_DIR = path.join(REPO_ROOT, 'data', 'icon', 'x2');

const HTTP_PORT = Number(process.env.WEB_PORT || 8080);
const GAME_HOST = process.env.GAME_HOST || '127.0.0.1';
const GAME_PORT = Number(process.env.GAME_PORT || 2239);

const MAP_NAMES = {
  0: 'Bãi biển hoang sơ',
  1: 'Làng Cối Xay Gió',
  2: '1-1 Rừng làng',
  9: 'Thị trấn Vỏ Sò',
  17: 'Thị trấn Orange',
  25: 'Làng Syrup',
  33: 'Nhà hàng Baratie',
  41: 'Làng Hạt Dẻ',
  49: 'Thị trấn Khởi Đầu',
  66: 'Mỏm Sinh Đôi',
  69: 'Thị trấn Whiskey',
  79: 'Đảo Little Garden'
};

const FOUR_BYTE_CMDS = new Set([-39, -101, -93, 76]);

class DataWriter {
  constructor() { this.chunks = []; }
  writeByte(v) { const b = Buffer.alloc(1); b.writeInt8(v, 0); this.chunks.push(b); }
  writeShort(v) { const b = Buffer.alloc(2); b.writeInt16BE(v, 0); this.chunks.push(b); }
  writeUTF(str) { const u = Buffer.from(str, 'utf8'); this.writeShort(u.length); this.chunks.push(u); }
  toBuffer() { return Buffer.concat(this.chunks); }
}

class DataReader {
  constructor(buf) { this.buf = buf; this.off = 0; }
  remaining() { return this.buf.length - this.off; }
  readByte() { const v = this.buf.readInt8(this.off); this.off += 1; return v; }
  readUByte() { const v = this.buf.readUInt8(this.off); this.off += 1; return v; }
  readShort() { const v = this.buf.readInt16BE(this.off); this.off += 2; return v; }
  readInt() { const v = this.buf.readInt32BE(this.off); this.off += 4; return v; }
  readLong() { const v = this.buf.readBigInt64BE(this.off); this.off += 8; return Number(v); }
  readUTF() {
    const len = this.buf.readUInt16BE(this.off);
    this.off += 2;
    const s = this.buf.subarray(this.off, this.off + len).toString('utf8');
    this.off += len;
    return s;
  }
}

// Minimal RFC 6455 WebSocket frame encoder/decoder (zero external npm dependencies)
function wsSendJson(socket, obj) {
  if (socket.destroyed) return;
  const payload = Buffer.from(JSON.stringify(obj), 'utf8');
  let header;
  if (payload.length < 126) {
    header = Buffer.from([0x81, payload.length]);
  } else if (payload.length < 65536) {
    header = Buffer.alloc(4);
    header[0] = 0x81;
    header[1] = 126;
    header.writeUInt16BE(payload.length, 2);
  } else {
    header = Buffer.alloc(10);
    header[0] = 0x81;
    header[1] = 127;
    header.writeBigUInt64BE(BigInt(payload.length), 2);
  }
  socket.write(Buffer.concat([header, payload]));
}

function createWsDecoder(onMessage, onClose) {
  let buf = Buffer.alloc(0);
  return (chunk) => {
    buf = Buffer.concat([buf, chunk]);
    while (buf.length >= 2) {
      const opcode = buf[0] & 0x0f;
      const masked = (buf[1] & 0x80) !== 0;
      let len = buf[1] & 0x7f;
      let offset = 2;
      if (len === 126) {
        if (buf.length < 4) return;
        len = buf.readUInt16BE(2);
        offset = 4;
      } else if (len === 127) {
        if (buf.length < 10) return;
        len = Number(buf.readBigUInt64BE(2));
        offset = 10;
      }
      const maskLen = masked ? 4 : 0;
      if (buf.length < offset + maskLen + len) return;
      const mask = masked ? buf.subarray(offset, offset + 4) : null;
      const data = Buffer.from(buf.subarray(offset + maskLen, offset + maskLen + len));
      buf = buf.subarray(offset + maskLen + len);
      if (masked && mask) {
        for (let i = 0; i < data.length; i++) data[i] ^= mask[i & 3];
      }
      if (opcode === 0x8) { onClose(); return; }
      if (opcode === 0x1) {
        try { onMessage(JSON.parse(data.toString('utf8'))); } catch {}
      }
    }
  };
}

function bridgeClient(wsSocket) {
  const tcp = net.createConnection({ host: GAME_HOST, port: GAME_PORT });
  let keys = null;
  let curR = 0;
  let curW = 0;
  let recvBuf = Buffer.alloc(0);
  let pendingLogin = null;
  let lastCharList = [];

  const writeKey = (b) => { const v = (keys[curW] ^ (b & 0xff)) & 0xff; curW = (curW + 1) % keys.length; return v; };
  const readKey = (b) => { const v = (keys[curR] ^ (b & 0xff)) & 0xff; curR = (curR + 1) % keys.length; return v; };

  function sendGame(cmd, payload = Buffer.alloc(0)) {
    if (tcp.destroyed) return;
    const size = payload.length;
    if (!keys) {
      const out = Buffer.alloc(3 + size);
      out.writeInt8(cmd, 0);
      out.writeUInt16BE(size, 1);
      payload.copy(out, 3);
      tcp.write(out);
      return;
    }
    const out = Buffer.alloc(3 + size);
    out[0] = writeKey(cmd & 0xff);
    out[1] = writeKey((size >> 8) & 0xff);
    out[2] = writeKey(size & 0xff);
    for (let i = 0; i < size; i++) out[3 + i] = writeKey(payload[i]);
    tcp.write(out);
  }

  function handleGamePacket(cmd, payload) {
    try {
      if (cmd === -27 && !keys) {
        const r = new DataReader(payload);
        const len = r.readUByte();
        const k = Buffer.alloc(len);
        k[0] = r.readUByte();
        for (let i = 1; i < len; i++) k[i] = (r.readUByte() ^ k[i - 1]) & 0xff;
        keys = k;
        wsSendJson(wsSocket, { type: 'handshake', ok: true });
        if (pendingLogin) {
          const req = pendingLogin;
          pendingLogin = null;
          const w = new DataWriter();
          w.writeByte(req.guest ? 1 : 0);
          w.writeUTF(req.user || '');
          w.writeUTF(req.pass || '');
          w.writeByte(2);
          w.writeUTF('1.2.7');
          w.writeByte(0);
          w.writeByte(-1);
          sendGame(-2, w.toBuffer());
        }
        return;
      }
      if (cmd === -57) {
        const r = new DataReader(payload);
        wsSendJson(wsSocket, { type: 'guest_account', user: r.readUTF() });
      } else if (cmd === -2) {
        wsSendJson(wsSocket, { type: 'login_ok', chars: lastCharList });
      } else if (cmd === -4) {
        // Character list
        const r = new DataReader(payload);
        const count = r.remaining() > 0 ? r.readUByte() : 0;
        const chars = [];
        for (let i = 0; i < count && r.remaining() > 4; i++) {
          const id = r.readShort();
          const name = r.readUTF();
          const clazz = r.readByte();
          const level = r.readShort();
          const head = r.readShort();
          const hair = r.readShort();
          const hat = r.readShort();
          const wearCount = r.readUByte();
          for (let j = 0; j < wearCount; j++) r.readShort();
          if (r.remaining() >= 2) r.readShort();
          chars.push({ index: i, id, name, clazz, level, head, hair, hat });
        }
        lastCharList = chars;
        wsSendJson(wsSocket, { type: 'char_list', chars });
      } else if (cmd === 0) {
        const r = new DataReader(payload);
        const mapId = r.readShort();
        const zone = r.readByte();
        r.readByte(); // type_view_p
        const x = r.readShort();
        const y = r.readShort();
        const hpMax = r.readInt();
        const hp = r.readInt();
        const mpMax = r.readInt();
        const mp = r.readInt();
        wsSendJson(wsSocket, {
          type: 'map',
          mapId,
          mapName: MAP_NAMES[mapId] || `Đảo #${mapId}`,
          zone,
          x,
          y,
          hp,
          hpMax,
          mp,
          mpMax
        });
        const ack = new DataWriter();
        ack.writeShort(mapId);
        ack.writeByte(0);
        sendGame(0, ack.toBuffer());
      } else if (cmd === 16) {
        const r = new DataReader(payload);
        const count = r.readUByte();
        const npcs = [];
        for (let i = 0; i < count && r.remaining() > 0; i++) {
          const id = r.readShort();
          const name = r.readUTF();
          const title = r.readUTF();
          const chat = r.readUTF();
          const x = r.readShort();
          const y = r.readShort();
          const isPerson = r.readByte();
          const typeIcon = r.readByte();
          r.readByte(); // wBlock
          r.readByte(); // hBlock
          const b3 = r.readByte();
          if (b3 === 0) {
            r.readByte(); // dataFrame[0]
            r.readByte(); // dataFrame[1]
          } else {
            r.readShort(); // head
            r.readShort(); // hair
            const wLen = r.readUByte();
            for (let k = 0; k < wLen; k++) {
              const flag = r.readByte();
              if (flag !== -1) r.readShort();
            }
          }
          npcs.push({ id, name: name.trim() || title.replace(/\n/g, ' '), title: title.replace(/\n/g, ' '), chat, x, y, isPerson, typeIcon });
        }
        wsSendJson(wsSocket, { type: 'npcs', npcs });
      } else if (cmd === -10) {
        const r = new DataReader(payload);
        const indexMap = r.readShort();
        const name = r.readUTF();
        const hpMax = r.readInt();
        const mpMax = r.readInt();
        const hp = r.readInt();
        const mp = r.readInt();
        const level = r.readShort();
        const levelPct = r.readShort();
        const thongthao = r.readShort();
        r.readShort(); // ttPct
        const rankWanted = r.readInt();
        const clazz = r.readByte();
        const pointPk = r.readInt();
        const pointAttribute = r.readShort();
        wsSendJson(wsSocket, {
          type: 'player_stats',
          indexMap, name, hp, hpMax, mp, mpMax, level, levelPct, thongthao, rankWanted, clazz, pointPk, pointAttribute
        });
      } else if (cmd === -12) {
        const r = new DataReader(payload);
        if (r.remaining() >= 2) {
          const b1 = r.readByte();
          const b2 = r.readByte();
          if (b1 === 3 && b2 === 6 && r.remaining() >= 12) {
            const beri = r.readLong();
            const ruby = r.readInt();
            wsSendJson(wsSocket, { type: 'currency', beri, ruby });
          } else if (b1 === 6 && b2 === 3 && r.remaining() >= 2) {
            const maxBag = r.readShort();
            wsSendJson(wsSocket, { type: 'storage', maxBag });
          }
        }
      } else if (cmd === -32) {
        const r = new DataReader(payload);
        if (r.remaining() >= 4) {
          const b1 = r.readByte();
          const b2 = r.readByte();
          if (b1 === 6 && b2 === 3) {
            const maxBox = r.readShort();
            wsSendJson(wsSocket, { type: 'storage', maxBox });
          }
        }
      } else if (cmd === -20) {
        const r = new DataReader(payload);
        const style = r.readByte();
        const npcId = r.readShort();
        const idMenu = r.readByte();
        const title = r.readUTF();
        const count = r.readUByte();
        const options = [];
        for (let i = 0; i < count; i++) {
          const text = r.readUTF();
          let icon = -1;
          if (style === 5 || style === 4 || style === 3) icon = r.readShort();
          if (style === 3) r.readByte();
          options.push({ index: i, text, icon });
        }
        wsSendJson(wsSocket, { type: 'npc_menu', npcId, idMenu, title, options });
      } else if (cmd === -11) {
        const r = new DataReader(payload);
        if (r.remaining() >= 5) {
          r.readShort();
          r.readByte();
          const title = r.readUTF();
          const text = r.readUTF();
          wsSendJson(wsSocket, { type: 'notice', title, text });
        }
      } else if (cmd === -31) {
        const r = new DataReader(payload);
        r.readByte();
        const text = r.readUTF();
        wsSendJson(wsSocket, { type: 'chat', from: 'Thế giới', text });
      } else if (cmd === -7) {
        const r = new DataReader(payload);
        if (r.remaining() >= 2) {
          const sub = r.readByte();
          if (sub === 3) {
            const skillCount = r.readUByte();
            wsSendJson(wsSocket, { type: 'skills_synced', count: skillCount });
          }
        }
      }
    } catch {
      // Ignore partial/optional packet structures
    }
  }

  tcp.on('connect', () => {
    sendGame(-27);
  });

  tcp.on('data', (chunk) => {
    recvBuf = Buffer.concat([recvBuf, chunk]);
    while (true) {
      if (!keys) {
        if (recvBuf.length < 3) return;
        const cmd = recvBuf.readInt8(0);
        const size = ((recvBuf[1] & 0xff) << 8) | (recvBuf[2] & 0xff);
        if (recvBuf.length < 3 + size) return;
        const payload = recvBuf.subarray(3, 3 + size);
        recvBuf = recvBuf.subarray(3 + size);
        handleGamePacket(cmd, payload);
        continue;
      }
      if (recvBuf.length < 1) return;
      const saved = curR;
      const rawCmd = readKey(recvBuf[0]);
      const cmd = rawCmd > 127 ? rawCmd - 256 : rawCmd;
      const lenBytes = FOUR_BYTE_CMDS.has(cmd) ? 4 : 2;
      if (recvBuf.length < 1 + lenBytes) { curR = saved; return; }
      let size = 0;
      for (let i = 0; i < lenBytes; i++) size = (size << 8) | readKey(recvBuf[1 + i]);
      size = size >>> 0;
      if (recvBuf.length < 1 + lenBytes + size) { curR = saved; return; }
      const payload = Buffer.alloc(size);
      for (let i = 0; i < size; i++) payload[i] = readKey(recvBuf[1 + lenBytes + i]);
      recvBuf = recvBuf.subarray(1 + lenBytes + size);
      handleGamePacket(cmd, payload);
    }
  });

  tcp.on('error', (err) => {
    wsSendJson(wsSocket, { type: 'error', message: `Không kết nối được server Java (${GAME_HOST}:${GAME_PORT}): ${err.message}` });
  });

  tcp.on('close', () => {
    wsSendJson(wsSocket, { type: 'disconnected' });
  });

  const decodeWs = createWsDecoder(
    (msg) => {
      if (msg.type === 'login') {
        if (!keys) {
          pendingLogin = msg;
        } else {
          const w = new DataWriter();
          w.writeByte(msg.guest ? 1 : 0);
          w.writeUTF(msg.user || '');
          w.writeUTF(msg.pass || '');
          w.writeByte(2);
          w.writeUTF('1.2.7');
          w.writeByte(0);
          w.writeByte(-1);
          sendGame(-2, w.toBuffer());
        }
      } else if (msg.type === 'create_char') {
        const w = new DataWriter();
        w.writeUTF(String(msg.name || 'htth1234').toLowerCase().replace(/[^a-z0-9]/g, '').slice(0, 10));
        w.writeByte(Number(msg.clazz || 1));
        w.writeShort(0);
        w.writeShort(5);
        sendGame(-8, w.toBuffer());
      } else if (msg.type === 'select_char') {
        const w = new DataWriter();
        w.writeShort(Number(msg.index || 0));
        w.writeByte(0);
        w.writeShort(0);
        sendGame(-9, w.toBuffer());
      } else if (msg.type === 'move') {
        const w = new DataWriter();
        w.writeShort(Math.max(20, Math.min(1200, Math.round(msg.x))));
        w.writeShort(Math.max(80, Math.min(400, Math.round(msg.y))));
        sendGame(1, w.toBuffer());
      } else if (msg.type === 'open_npc') {
        const w = new DataWriter();
        w.writeShort(Number(msg.npcId));
        sendGame(-19, w.toBuffer());
      } else if (msg.type === 'select_menu') {
        const w = new DataWriter();
        w.writeShort(Number(msg.npcId));
        w.writeByte(Number(msg.idMenu || 0));
        w.writeByte(Number(msg.index || 0));
        sendGame(-20, w.toBuffer());
      }
    },
    () => { tcp.destroy(); wsSocket.destroy(); }
  );

  wsSocket.on('data', decodeWs);
  wsSocket.on('close', () => tcp.destroy());
  wsSocket.on('error', () => tcp.destroy());
}

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.png': 'image/png',
  '.svg': 'image/svg+xml'
};

const server = http.createServer(async (req, res) => {
  const urlPath = (req.url || '/').split('?')[0];
  if (urlPath === '/health') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify({ ok: true, gameServer: `${GAME_HOST}:${GAME_PORT}` }));
    return;
  }
  if (urlPath.startsWith('/assets/icon/')) {
    const file = path.basename(urlPath);
    if (!/^[0-9]+\.png$/.test(file)) { res.writeHead(400); res.end('bad icon'); return; }
    try {
      const data = await fs.readFile(path.join(ICON_DIR, file));
      res.writeHead(200, { 'Content-Type': 'image/png', 'Cache-Control': 'public, max-age=3600' });
      res.end(data);
    } catch {
      res.writeHead(404); res.end('not found');
    }
    return;
  }
  const rel = urlPath === '/' ? 'index.html' : urlPath.replace(/^\/+/, '');
  const full = path.resolve(PUBLIC_DIR, rel);
  if (!full.startsWith(PUBLIC_DIR)) { res.writeHead(403); res.end('forbidden'); return; }
  try {
    const data = await fs.readFile(full);
    res.writeHead(200, { 'Content-Type': MIME[path.extname(full)] || 'application/octet-stream' });
    res.end(data);
  } catch {
    res.writeHead(404); res.end('not found');
  }
});

server.on('upgrade', (req, socket) => {
  const key = req.headers['sec-websocket-key'];
  if (!key) { socket.destroy(); return; }
  const accept = crypto
    .createHash('sha1')
    .update(key + '258EAFA5-E914-47DA-95CA-C5AB0DC85B11')
    .digest('base64');
  socket.write(
    'HTTP/1.1 101 Switching Protocols\r\n'
    + 'Upgrade: websocket\r\n'
    + 'Connection: Upgrade\r\n'
    + `Sec-WebSocket-Accept: ${accept}\r\n\r\n`
  );
  bridgeClient(socket);
});

server.listen(HTTP_PORT, '0.0.0.0', () => {
  console.log(`HTTH Web/Android Client listening on http://0.0.0.0:${HTTP_PORT} -> TCP ${GAME_HOST}:${GAME_PORT}`);
});
