import { spawn } from 'node:child_process';
import { randomBytes } from 'node:crypto';
import { existsSync, writeFileSync, readFileSync, mkdirSync } from 'node:fs';
import { join } from 'node:path';
import { backend, gateway, credentials, stop } from './server.mjs';

const dir = join(process.env.LOCALAPPDATA,'FoodDeliveryLab');
mkdirSync(dir,{recursive:true});
const stopFile = join(dir,'stop.txt');
const run = randomBytes(12).toString('hex');
const code = randomBytes(12).toString('base64url');
const expiry = new Date(Date.now()+8*3600000);
let app, proxy, tunnel, timer, stopping;
async function close(exitCode = 0) {
  if (stopping) return;
  stopping=true;
  clearInterval(timer);
  proxy?.closeAllConnections();
  proxy?.close();
  await stop(tunnel);
  await stop(app);
  process.exit(Number.isInteger(exitCode) ? exitCode : 0);
}
process.once('SIGINT',close);
process.once('SIGTERM',close);
try {
  app = await backend(dir,18081);
  app.once('exit',close);
  proxy = await gateway(18081,18082,code);
  writeFileSync(stopFile,run);
  timer=setInterval(()=>{
    if (Date.now()>expiry.getTime() || !existsSync(stopFile) || readFileSync(stopFile,'utf8')!==run) close();
  },2000);
  const config=credentials(dir);
  const publish=url=>{
    const note = [
      'Food Delivery  /  SE113.R12  /  PRIVATE HOST COPY',
      'Keep this file on the host. Send each person only their own test login.',
      'Only use test data. Never reuse real passwords.',
      'Local: http://127.0.0.1:18082',
      'Online: '+url,
      'Room code: '+code,
      'Stops by '+expiry.toLocaleString('en-GB'),
      '',
      'customer    '+config.FD_CUSTOMER_PASSWORD,
      'customer2   '+config.FD_SECOND_PASSWORD,
      'owner       '+config.FD_OWNER_PASSWORD,
      'admin       '+config.FD_ADMIN_PASSWORD,
      '',
      'Close access early with Stop-Demo.cmd. A new session uses a new link and room code.'
    ];
    writeFileSync(join(dir,'Access.txt'),note.join('\r\n'),{mode:0o600});
    console.log('Demo access details: '+join(dir,'Access.txt'));
  };
  publish('Waiting for a tunnel');
  if (process.argv.includes('--local')) publish('Local only');
  else {
    tunnel=spawn(process.env.FD_TUNNEL || 'cloudflared',
      ['tunnel','--no-autoupdate','--protocol','http2','--url','http://127.0.0.1:18082'],
      {windowsHide:true,cwd:dir});
    tunnel.stderr.on('data',chunk=>{
      const line=chunk.toString();
      const url=line.match(/https:\/\/[a-z0-9-]+\.trycloudflare\.com/);
      if(url) publish(url[0]);
      console.log(line.replaceAll(/https:\/\/[a-z0-9-]+\.trycloudflare\.com/g,'[private demo link]'));
    });
    tunnel.on('exit',()=>publish('Tunnel disconnected. Stop and restart to reconnect.'));
    tunnel.on('error',e=>{ publish('Unavailable. Check cloudflared installation.'); console.error(e.message); });
  }
} catch(e) {
  console.error(e.message);
  await close(1);
}
