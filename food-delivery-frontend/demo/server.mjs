import { createServer } from 'node:http';
import { readFileSync, existsSync, mkdirSync, writeFileSync, readdirSync } from 'node:fs';
import { join, resolve, extname } from 'node:path';
import { randomBytes } from 'node:crypto';
import { spawn } from 'node:child_process';
import { setTimeout as delay } from 'node:timers/promises';
import { once } from 'node:events';

const front = resolve(import.meta.dirname, '..');
const target = resolve(front, '../food-delivery-backend/target');
const files = join(front, 'dist');
const loop = '127.0.0.1';
const secret = (size = 16) => randomBytes(size).toString('base64url');
export function credentials(dir) {
  mkdirSync(dir, {recursive: true});
  const file = join(dir, 'private.json');
  if (!existsSync(file)) {
    const settings = {FD_CUSTOMER_PASSWORD:secret(10), FD_SECOND_PASSWORD:secret(10),
      FD_OWNER_PASSWORD:secret(10), FD_ADMIN_PASSWORD:secret(10),
      FD_DB_PASSWORD:secret(), FD_JWT_SECRET:randomBytes(32).toString('base64')};
    writeFileSync(file, JSON.stringify(settings), {flag:'wx',mode:0o600});
  }
  return JSON.parse(readFileSync(file, 'utf8'));
}

export async function backend(dir, port) {
  const jar = readdirSync(target).find(n => n.endsWith('.jar') && n.startsWith('food-delivery-backend-'));
  if (!jar) throw Error('Package the Spring Boot JAR first');
  const env = {...process.env, ...credentials(dir), FD_DB_PATH:join(dir,'orders').replaceAll('\\','/')};
  const proc = spawn(join(env.JAVA_HOME, 'bin', 'java'), ['-jar',join(target,jar),
    '--spring.profiles.active=online','--server.port='+port], {env, cwd:dir, windowsHide:true});
  let started = false;
  proc.stdout.on('data', data => {
    process.stdout.write(data);
    if (data.toString().includes('Started FoodDeliveryBackendApplication')) started = true;
  });
  proc.stderr.pipe(process.stderr);
  proc.on('error', e => console.error(e.message));
  for (let i=0; i<180; i++) {
    if (proc.exitCode !== null) throw Error('Backend stopped before it was ready');
    if (started) {
      try {
        const result = await fetch('http://'+loop+':'+port+'/api/user/login', {
          method:'POST', headers:{'Content-Type':'application/json'},
          body:JSON.stringify({username:'customer',password:env.FD_CUSTOMER_PASSWORD})});
        if (result.ok) return proc;
      } catch { /* still seeding */ }
    }
    await delay(500);
  }
  proc.kill();
  throw Error('Backend startup timed out');
}

export async function stop(proc) {
  if (proc && proc.exitCode === null && !proc.signalCode) {
    const end = once(proc,'exit');
    proc.kill();
    await end;
  }
}

const gate = '<!doctype html><html lang="vi"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">'+
  '<title>Food Delivery · Nhóm 08</title><style>body{margin:0;background:#092442;color:white;display:grid;place-items:center;min-height:100svh;font:17px/1.55 system-ui}form{max-width:360px;padding:28px}b{color:#77e7db;letter-spacing:2px;font-size:14px}h1{margin:12px 0}input,button{box-sizing:border-box;width:100%;padding:13px;border:0;border-radius:8px;font:inherit;margin:8px 0}button{background:#77e7db;color:#072342;font-weight:700;cursor:pointer}small{color:#c1d7e6}</style>'+
  '<form method="post" action="/enter"><b>SE113.R12 &nbsp; / &nbsp; NHÓM 08</b><h1>Food Delivery</h1><label>Mã vào phòng thử nghiệm<input type="password" name="code" required autocomplete="off"></label><button>Vào phòng</button><small>Chỉ dùng tài khoản thử nghiệm. Không nhập thông tin cá nhân hay mật khẩu thật.</small></form></html>';

export async function gateway(backendPort, port, code) {
  const session = secret(32);
  const types = {'.js':'text/javascript','.css':'text/css','.svg':'image/svg+xml','.png':'image/png','.ico':'image/x-icon'};
  const server = createServer(async (req,res) => {
    const send = (status,body='',type='text/plain; charset=utf-8') => {
      res.writeHead(status,{'Content-Type':type});
      res.end(body);
    };
    res.setHeader('Cache-Control','no-store');
    res.setHeader('X-Content-Type-Options','nosniff');
    res.setHeader('Referrer-Policy','same-origin');
    res.setHeader('Content-Security-Policy',"default-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; frame-ancestors 'none'; base-uri 'none'; form-action 'self'");
    try {
      const local = req.headers.host === loop+':'+port;
      const path = req.url.split('?')[0];
      if (req.method !== 'GET' && req.headers.origin &&
          req.headers.origin !== (local ? 'http://' : 'https://')+req.headers.host) return send(403);
      const allowed = (req.headers.cookie||'').split(/;\s*/).includes('fd_gate='+session);
      if (!allowed && path !== '/enter') {
        if (path.startsWith('/api/')) return send(403);
        return send(200,gate,'text/html; charset=utf-8');
      }
      let body = '';
      req.setEncoding('utf8');
      for await (const part of req) {
        body+=part;
        if (body.length>32768) return send(413);
      }
      if (path === '/enter' && req.method==='POST') {
        if (new URLSearchParams(body).get('code') !== code)
          return send(403,gate.replace('Mã vào phòng thử nghiệm','Mã chưa đúng. Vui lòng nhập lại.'),'text/html; charset=utf-8');
        res.setHeader('Set-Cookie','fd_gate='+session+'; HttpOnly; Path=/; SameSite=Strict'+(local?'':'; Secure'));
        res.setHeader('Location','/login');
        return send(303);
      }
      if (!allowed) return send(403);
      if (path.startsWith('/api/')) {
        if (!/^\/api\/(user|orders|restaurants|dishes)(\/[a-zA-Z0-9_.@-]+)*$/.test(path) ||
            path.includes('..') || !['GET','PUT','POST','DELETE'].includes(req.method)) return send(404);
        const headers = {'Content-Type':'application/json'};
        for (const name of ['authorization','if-match','idempotency-key'])
          if (req.headers[name]) headers[name]=req.headers[name];
        const result=await fetch('http://'+loop+':'+backendPort+req.url,{
          method:req.method,headers,body:body||undefined,redirect:'error',signal:AbortSignal.timeout(15000)});
        return send(result.status,Buffer.from(await result.arrayBuffer()),'application/json');
      }
      if (req.method!=='GET'|| /^\/(h2|actuator|swagger|v3)/.test(path)) return send(404);
      if (/^\/(assets\/)?[\w.-]+$/.test(path) && types[extname(path)]) {
        const asset=join(files,path);
        return existsSync(asset) ? send(200,readFileSync(asset),types[extname(path)]) : send(404);
      }
      return send(200,readFileSync(join(files,'index.html')),'text/html; charset=utf-8');
    } catch { return send(502,'Service temporarily unavailable'); }
  });
  server.listen(port,loop);
  await once(server,'listening');
  return server;
}
