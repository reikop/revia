#!/usr/bin/env node
// REVIA © 2026 reikop — https://github.com/reikop/revia
// PolyForm Strict License 1.0.0 and ADDITIONAL_PERMISSION.md: see LICENSE / ADDITIONAL_PERMISSION.md.
// LG/Teruten upgrade.lgk AES-128-CTR helper.
// counter = block_index LE32 || 12 zero bytes. Uses only Node built-in crypto.
import crypto from 'node:crypto';
import fs from 'node:fs';

const TRAILER_SIZE = 0x804;

function deriveSessionKey(trailer) {
  if (trailer.subarray(0, 3).toString('ascii') !== 'TER') throw new Error('bad LGK trailer magic');
  const m1 = trailer.readUInt32LE(0x204) % 27;
  const key1 = Buffer.alloc(16);
  for (let i = 0; i < 16; i++) key1[i] = trailer[0x20c + m1 + i * (m1 + 4)];
  const m2 = trailer.readUInt32LE(4) % 27;
  const key2 = Buffer.alloc(16);
  for (let i = 0; i < 16; i++) key2[i] = trailer[m2 + 12 + i * (m2 + 4)];
  const cipher = crypto.createCipheriv('aes-128-ecb', key1, null);
  cipher.setAutoPadding(false);
  const enc = Buffer.concat([cipher.update(Buffer.alloc(16)), cipher.final()]);
  if (enc.length !== 16) throw new Error('AES ECB key derivation failed');
  const session = Buffer.alloc(16);
  for (let i = 0; i < 16; i++) session[i] = key2[i] ^ enc[i];
  return session;
}

function transformBody({input, output, sessionKey, inputOffset=0, bodySize, fnv}) {
  const inFd = fs.openSync(input, 'r');
  const outFd = fs.openSync(output, 'w');
  try {
    const chunkSize = 4 * 1024 * 1024; // multiple of 16
    const inputBuf = Buffer.allocUnsafe(chunkSize);
    let done = 0;
    let h = 0x811c9dc5;
    while (done < bodySize) {
      const want = Math.min(chunkSize, bodySize - done);
      let got = 0;
      while (got < want) {
        const n = fs.readSync(inFd, inputBuf, got, want - got, inputOffset + done + got);
        if (n <= 0) throw new Error('unexpected EOF');
        got += n;
      }
      const blocks = Math.ceil(got / 16);
      if (!Number.isInteger(done / 16)) throw new Error('internal alignment error');
      const counters = Buffer.alloc(blocks * 16);
      const startBlock = done / 16;
      for (let b = 0; b < blocks; b++) counters.writeUInt32LE((startBlock + b) >>> 0, b * 16);
      const cipher = crypto.createCipheriv('aes-128-ecb', sessionKey, null);
      cipher.setAutoPadding(false);
      const ks = Buffer.concat([cipher.update(counters), cipher.final()]);
      const out = Buffer.allocUnsafe(got);
      for (let i = 0; i < got; i++) {
        const v = inputBuf[i] ^ ks[i];
        out[i] = v;
        if (fnv) h = Math.imul(h ^ v, 0x01000193) >>> 0;
      }
      let written = 0;
      while (written < got) written += fs.writeSync(outFd, out, written, got - written);
      done += got;
    }
    if (fnv) return h >>> 0;
    return null;
  } finally {
    fs.closeSync(inFd);
    fs.closeSync(outFd);
  }
}

function readTrailer(path) {
  const fd = fs.openSync(path, 'r');
  try {
    const size = fs.fstatSync(fd).size;
    if (size <= TRAILER_SIZE) throw new Error('file too short');
    const trailer = Buffer.alloc(TRAILER_SIZE);
    fs.readSync(fd, trailer, 0, TRAILER_SIZE, size - TRAILER_SIZE);
    return {trailer, bodySize: size - TRAILER_SIZE, size};
  } finally {
    fs.closeSync(fd);
  }
}


function verifyLgk(path, expectedDecryptedSha256) {
  const {trailer, bodySize} = readTrailer(path);
  const key = deriveSessionKey(trailer);
  const hiddenIdx = trailer.readUInt32LE(0x404) % 1000;
  const hiddenOff = 0x40a + hiddenIdx;
  if (hiddenOff + 4 > trailer.length) throw new Error('FNV slot out of trailer');
  const expectedFnv = trailer.readUInt32LE(hiddenOff) >>> 0;
  const inFd = fs.openSync(path, 'r');
  const hash = crypto.createHash('sha256');
  try {
    const chunkSize = 4 * 1024 * 1024;
    const buf = Buffer.allocUnsafe(chunkSize);
    let done = 0;
    let h = 0x811c9dc5;
    while (done < bodySize) {
      const want = Math.min(chunkSize, bodySize - done);
      let got = 0;
      while (got < want) {
        const n = fs.readSync(inFd, buf, got, want - got, done + got);
        if (n <= 0) throw new Error('unexpected EOF');
        got += n;
      }
      const blocks = Math.ceil(got / 16);
      const counters = Buffer.alloc(blocks * 16);
      const startBlock = done / 16;
      for (let b = 0; b < blocks; b++) counters.writeUInt32LE((startBlock + b) >>> 0, b * 16);
      const cipher = crypto.createCipheriv('aes-128-ecb', key, null);
      cipher.setAutoPadding(false);
      const ks = Buffer.concat([cipher.update(counters), cipher.final()]);
      const plain = Buffer.allocUnsafe(got);
      for (let i = 0; i < got; i++) {
        const cipherByte = buf[i];
        h = Math.imul(h ^ cipherByte, 0x01000193) >>> 0;
        plain[i] = cipherByte ^ ks[i];
      }
      hash.update(plain);
      done += got;
    }
    const actualFnv = h >>> 0;
    const decryptedSha = hash.digest('hex');
    if (actualFnv !== expectedFnv) throw new Error(`FNV mismatch: trailer=${expectedFnv.toString(16)} actual=${actualFnv.toString(16)}`);
    if (expectedDecryptedSha256 && decryptedSha !== expectedDecryptedSha256) {
      throw new Error(`decrypted SHA256 mismatch: expected=${expectedDecryptedSha256} actual=${decryptedSha}`);
    }
    return {bodySize, fnv: actualFnv, decryptedSha256: decryptedSha};
  } finally {
    fs.closeSync(inFd);
  }
}

const [mode, a, b, c] = process.argv.slice(2);
if (mode === 'decrypt') {
  if (!a || !b) throw new Error('usage: decrypt <in.lgk> <out.decrypted>');
  const {trailer, bodySize} = readTrailer(a);
  const key = deriveSessionKey(trailer);
  transformBody({input: a, output: b, sessionKey: key, bodySize, fnv: false});
  console.log(JSON.stringify({mode, bodySize, trailerMagic: trailer.subarray(0,3).toString('ascii')}));
} else if (mode === 'encrypt') {
  if (!a || !b || !c) throw new Error('usage: encrypt <decrypted_body> <template.lgk> <out.lgk>');
  const {trailer} = readTrailer(b);
  const key = deriveSessionKey(trailer);
  const bodySize = fs.statSync(a).size;
  const outTrailer = Buffer.from(trailer);
  const tmpOut = c + '.body.tmp';
  const fnv = transformBody({input: a, output: tmpOut, sessionKey: key, bodySize, fnv: true});
  const idx = outTrailer.readUInt32LE(0x404) % 1000;
  const off = 0x40a + idx;
  if (off + 4 > outTrailer.length) throw new Error('FNV slot out of trailer');
  outTrailer.writeUInt32LE(fnv >>> 0, off);
  // sanity: patch must not overlap key seed regions used above (already derived)
  const outFd = fs.openSync(c, 'w');
  try {
    const inFd = fs.openSync(tmpOut, 'r');
    try {
      const buf = Buffer.allocUnsafe(4 * 1024 * 1024);
      let offIn = 0;
      while (offIn < bodySize) {
        const n = fs.readSync(inFd, buf, 0, Math.min(buf.length, bodySize - offIn), offIn);
        if (n <= 0) throw new Error('copy EOF');
        let w = 0;
        while (w < n) w += fs.writeSync(outFd, buf, w, n - w);
        offIn += n;
      }
    } finally { fs.closeSync(inFd); }
    fs.writeSync(outFd, outTrailer, 0, outTrailer.length);
  } finally { fs.closeSync(outFd); }
  fs.unlinkSync(tmpOut);
  console.log(JSON.stringify({mode, bodySize, fnv: fnv.toString(16).padStart(8,'0'), fnvOffset: '0x'+off.toString(16)}));
} else if (mode === 'verify') {
  if (!a) throw new Error('usage: verify <in.lgk> [expected_decrypted_sha256]');
  const r = verifyLgk(a, b);
  console.log(JSON.stringify({mode, bodySize: r.bodySize, fnv: r.fnv.toString(16).padStart(8,'0'), decryptedSha256: r.decryptedSha256}));
} else {
  throw new Error('usage: decrypt <in.lgk> <out.decrypted> | encrypt <decrypted_body> <template.lgk> <out.lgk> | verify <in.lgk> [expected_decrypted_sha256]');
}
