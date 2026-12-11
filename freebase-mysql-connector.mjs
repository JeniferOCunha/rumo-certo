#!/usr/bin/env node
// Standalone Node.js 22+ MySQL TLS-to-WSS bridge. OpenSSL creates the local certificate; no npm packages.
import net from "node:net";
import { once } from "node:events";
import { pathToFileURL } from "node:url";
import tls from "node:tls";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { spawnSync } from "node:child_process";
import { X509Certificate } from "node:crypto";

// Created on the user's computer, never on Freebase. Only the PUBLIC
// certificate is selected in the GUI; the private key stays in this directory.
export function localTLS(directory) {
  fs.mkdirSync(directory, { recursive: true, mode: 0o700 });
  const dir = fs.lstatSync(directory);
  if (!dir.isDirectory() || (dir.mode & 0o077)) throw new Error("The TLS directory must be a private directory (chmod 700).");
  const certFile = path.join(directory, "server-cert.pem");
  const keyFile = path.join(directory, "server-key.pem");
  if (fs.existsSync(certFile) !== fs.existsSync(keyFile)) throw new Error("Incomplete local TLS certificate/key pair; use a new --tls-dir.");
  if (!fs.existsSync(certFile)) {
    const lock = path.join(directory, ".initializing");
    const fd = fs.openSync(lock, "wx", 0o600);
    let temporary;
    try {
      temporary = fs.mkdtempSync(path.join(directory, ".new-"));
      const config = path.join(temporary, "openssl.cnf");
      fs.writeFileSync(config, "[req]\nprompt=no\ndistinguished_name=dn\nx509_extensions=v3\n[dn]\nCN=localhost\n[v3]\nbasicConstraints=critical,CA:FALSE\nkeyUsage=critical,digitalSignature,keyEncipherment\nextendedKeyUsage=serverAuth\nsubjectAltName=DNS:localhost,IP:127.0.0.1\n", { mode: 0o600 });
      const result = spawnSync("openssl", ["req", "-x509", "-newkey", "rsa:2048", "-sha256", "-nodes", "-days", "365",
        "-keyout", path.join(temporary, "key.pem"), "-out", path.join(temporary, "cert.pem"), "-config", config], {
        encoding: "utf8", timeout: 30_000, maxBuffer: 64 * 1024
      });
      if (result.error || result.status !== 0) throw new Error("Cannot create local TLS certificate. Install OpenSSL, then restart the connector.");
      fs.chmodSync(path.join(temporary, "key.pem"), 0o600);
      fs.renameSync(path.join(temporary, "key.pem"), keyFile);
      fs.renameSync(path.join(temporary, "cert.pem"), certFile);
    } finally {
      if (temporary) fs.rmSync(temporary, { recursive: true, force: true });
      fs.closeSync(fd); fs.unlinkSync(lock);
    }
  }
  if (!fs.lstatSync(certFile).isFile() || !fs.lstatSync(keyFile).isFile() || (fs.statSync(keyFile).mode & 0o077)) {
    throw new Error("Use regular certificate files and a private key with permissions 600.");
  }
  const cert = fs.readFileSync(certFile);
  const parsed = new X509Certificate(cert);
  if (Date.parse(parsed.validTo) <= Date.now() || Date.parse(parsed.validFrom) > Date.now() || !parsed.checkIP("127.0.0.1")) {
    throw new Error("Local certificate expired, is not yet valid, or does not cover 127.0.0.1. Use a new --tls-dir and update the GUI CA certificate.");
  }
  return { certFile, context: tls.createSecureContext({ cert, key: fs.readFileSync(keyFile), minVersion: "TLSv1.2" }) };
}

// Only handshake packets are adapted. After authentication all SQL/result
// bytes are forwarded unchanged, and are never logged or replayed.
export class MySQLTLSHandshake {
  constructor() { this.greeted = false; this.authenticated = false; this.firstAuth = true; this.upBuffer = Buffer.alloc(0); this.downBuffer = Buffer.alloc(0); }
  packets(direction, chunk, callback) {
    const key = direction === "up" ? "upBuffer" : "downBuffer";
    this[key] = Buffer.concat([this[key], chunk]);
    if (this[key].length > 4 * 1024 * 1024) throw new Error("Handshake exceeds buffer limit.");
    while (this[key].length >= 4) {
      const size = this[key].readUIntLE(0, 3) + 4;
      if (size > 4 * 1024 * 1024) throw new Error("Handshake packet exceeds limit.");
      if (this[key].length < size) return;
      const packet = Buffer.from(this[key].subarray(0, size));
      this[key] = this[key].length === size ? Buffer.alloc(0) : this[key].subarray(size);
      callback(packet);
    }
  }
  fromServer(chunk, send, ready) {
    if (this.authenticated) { send(chunk); return; }
    this.packets("down", chunk, packet => {
      if (!this.greeted) {
        if (packet[4] !== 10) throw new Error("Unsupported upstream greeting.");
        const end = packet.indexOf(0, 5), flags = end + 1 + 4 + 8 + 1;
        if (end < 0 || flags + 2 > packet.length) throw new Error("Invalid MySQL greeting.");
        packet.writeUInt16LE(packet.readUInt16LE(flags) | 0x0800, flags);
        this.greeted = true;
      } else {
        // The local SSLRequest adds one handshake sequence number. It is not
        // forwarded to the raw, loopback-only upstream MySQL listener.
        packet[3] = (packet[3] + 1) & 255;
        if (packet[4] === 0) { this.authenticated = true; ready(); }
      }
      send(packet);
    });
  }
  fromClient(chunk, send) {
    if (this.authenticated) { send(chunk); return; }
    this.packets("up", chunk, packet => {
      if (this.firstAuth) {
        if (packet.length < 36) throw new Error("Invalid MySQL login.");
        packet.writeUInt32LE((packet.readUInt32LE(4) & ~0x0800) >>> 0, 4);
        this.firstAuth = false;
      }
      packet[3] = (packet[3] - 1) & 255;
      send(packet);
    });
  }
}

export function runConnector(args = process.argv.slice(2)) {
  if (args.includes("--help")) {
    console.log("node freebase-mysql-connector.mjs [--url wss://freebase.cloud/api/mysql-tunnel] [--port 13306] [--tls-dir ~/.freebase/mysql-tls]");
    console.log("Loopback only. Enter the API key in the GUI password field, never the URL or terminal.");
    return;
  }
  if (typeof WebSocket === "undefined" || Number(process.versions.node.split(".")[0]) < 22) throw new Error("Node.js 22 or newer is required.");
  if (process.env.NODE_TLS_REJECT_UNAUTHORIZED === "0") throw new Error("TLS certificate verification must not be disabled.");
  function option(name, fallback) {
    const index = args.indexOf(name);
    if (index < 0) return fallback;
    if (!args[index + 1] || args[index + 1].startsWith("--")) throw new Error(`${name} requires a value`);
    return args[index + 1];
  }
  const endpoint = new URL(option("--url", "wss://freebase.cloud/api/mysql-tunnel"));
  if (endpoint.protocol !== "wss:" || endpoint.username || endpoint.password || endpoint.search || endpoint.hash) {
    throw new Error("Use wss:// without credentials, query parameters or fragments. TLS verification is mandatory.");
  }
  const port = Number(option("--port", "13306"));
  if (!Number.isInteger(port) || port < 1024 || port > 65535) throw new Error("Choose a port between 1024 and 65535.");
  const credentials = localTLS(path.resolve(option("--tls-dir", path.join(os.homedir(), ".freebase", "mysql-tls"))));
  const sessions = new Set();
  let nextId = 0;
  const server = net.createServer({ allowHalfOpen: false }, socket => {
    const id = ++nextId;
    const log = message => console.log(`[${new Date().toISOString()}] [connection ${id}] ${message}`);
    log("Local MySQL client connected; opening encrypted tunnel.");
    socket.pause();
    socket.setNoDelay(true);
    let local = socket, request = Buffer.alloc(0), upgraded = false;
    const handshake = new MySQLTLSHandshake();
    const ws = new WebSocket(endpoint, "freebase-mysql-v1");
    ws.binaryType = "arraybuffer";
    const session = { socket, ws };
    sessions.add(session);
    let closed = false;
    const timer = setTimeout(() => close("Encrypted connection timed out."), 15_000);
    function close(reason = "Connection closed.") {
      if (closed) return;
      closed = true;
      log(reason);
      clearTimeout(timer);
      clearTimeout(authTimer);
      sessions.delete(session);
      socket.destroy();
      if (local !== socket) local.destroy();
      ws.close();
    }
    const authTimer = setTimeout(() => close("MySQL TLS/authentication timed out."), 30_000);
    socket.setTimeout(10 * 60_000, () => close("Idle timeout."));
    ws.addEventListener("open", () => {
      clearTimeout(timer);
      log("Encrypted tunnel connected. The GUI must still authenticate.");
      socket.resume();
    });
    function forward(chunk) {
      if (ws.readyState !== WebSocket.OPEN) { close(); return; }
      ws.send(chunk);
      if (ws.bufferedAmount > 1024 * 1024) {
        local.pause();
        const drain = setInterval(() => {
          if (closed || ws.readyState !== WebSocket.OPEN) { clearInterval(drain); close(); return; }
          if (ws.bufferedAmount < 256 * 1024) { clearInterval(drain); local.resume(); }
        }, 10);
        drain.unref();
      }
    }
    function requireTLS(chunk) {
      request = Buffer.concat([request, chunk]);
      if (request.length > 64 * 1024) { close("Local TLS request exceeds limit."); return; }
      if (request.length < 4) return;
      const size = request.readUIntLE(0, 3) + 4;
      if (size !== 36) { close("Local MySQL TLS is required. Enable SSL in the GUI."); return; }
      if (request.length < size) return;
      if (request[3] !== 1 || !(request.readUInt32LE(4) & 0x0800)) { close("Invalid MySQL SSLRequest."); return; }
      socket.pause();
      socket.removeListener("data", requireTLS);
      if (request.length > size) socket.unshift(request.subarray(size));
      request = Buffer.alloc(0);
      upgraded = true;
      local = new tls.TLSSocket(socket, { isServer: true, secureContext: credentials.context });
      local.on("secure", () => log(`Local MySQL TLS established (${local.getProtocol()}).`));
      local.on("error", () => close("Local TLS failed. Select the connector's public certificate in the GUI SSL CA field."));
      local.on("data", data => {
        try { handshake.fromClient(data, forward); }
        catch { close("Invalid MySQL authentication handshake."); }
      });
      local.resume();
    }
    socket.on("data", requireTLS);
    let pending = Promise.resolve(), queuedBytes = 0;
    function queueResponse(chunk) {
      queuedBytes += chunk.length;
      if (queuedBytes > 8 * 1024 * 1024) { close("Response buffer limit exceeded."); return; }
      pending = pending.then(async () => {
        if (!closed && !local.write(chunk)) await once(local, "drain");
        queuedBytes -= chunk.length;
      }).catch(() => close("Local response forwarding failed."));
    }
    ws.addEventListener("message", event => {
      if (!(event.data instanceof ArrayBuffer)) { close("Unsupported tunnel frame."); return; }
      try {
        handshake.fromServer(Buffer.from(event.data), queueResponse, () => {
          if (!upgraded) throw new Error("Authentication before TLS");
          clearTimeout(authTimer);
          log("Authenticated MySQL session ready.");
        });
      } catch { close("Invalid upstream MySQL handshake."); }
    });
    ws.addEventListener("error", () => close("Secure connection failed; check network and published tunnel."));
    ws.addEventListener("close", event => {
      if (!closed) log(`Tunnel closed (${event.code}); reconnect in your GUI. Queries are never retried.`);
      clearTimeout(timer);
      sessions.delete(session);
      clearTimeout(authTimer);
      pending.finally(() => local.end()).catch(() => close());
    });
    socket.on("error", () => close("Local socket error."));
    socket.on("close", () => close("Local MySQL connection closed."));
  });
  server.on("error", error => { console.error(`Cannot start connector: ${error.code}`); process.exitCode = 1; });
  server.listen(port, "127.0.0.1", () => {
    console.log(`Freebase MySQL connector listening at 127.0.0.1:${port}`);
    console.log(`Encrypted upstream: ${endpoint.origin}${endpoint.pathname}`);
    console.log("Keep this terminal open. GUI: TCP/IP, username freebase, password your full Freebase API key.");
    console.log("Local MySQL TLS is REQUIRED. Enable the cleartext plugin and Require SSL in Sequel Ace.");
    console.log(`GUI SSL CA certificate: ${credentials.certFile}`);
    console.log("Choose only server-cert.pem in the GUI. Never share server-key.pem or install this certificate as a system-wide CA.");
    console.log("Both hops are encrypted: local MySQL TLS, then verified upstream WSS.");
    console.log("Use autocommit. Passwords, queries and result values are never logged.");
  });
  function stop() {
    server.close();
    for (const { socket, ws } of sessions) { socket.destroy(); ws.close(); }
    process.off("SIGINT", stop); process.off("SIGTERM", stop);
  }
  process.on("SIGINT", stop); process.on("SIGTERM", stop);
  return { server, stop };
}
if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) runConnector();
