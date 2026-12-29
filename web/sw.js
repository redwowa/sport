// Спорт: immer zuerst die neueste Version aus dem Netz, ohne Netz (oder nach 4 s) die zuletzt geladene.
const C = 'sport-v1';
self.addEventListener('install', e => { self.skipWaiting(); e.waitUntil(caches.open(C).then(c => c.addAll(['./', 'index.html', 'manifest.webmanifest', 'icon-192.png', 'icon-512.png']).catch(() => {}))); });
self.addEventListener('activate', e => e.waitUntil(self.clients.claim()));
self.addEventListener('fetch', e => {
  const r = e.request; if (r.method !== 'GET') return;
  const u = new URL(r.url), font = /fonts\.(googleapis|gstatic)\.com$/.test(u.hostname);
  if (u.origin !== location.origin && !font) return;
  if (u.pathname.endsWith('version.txt')) return; // Versionsprüfung immer direkt, nie zwischenspeichern
  const nav = r.mode === 'navigate';
  const net = nav ? fetch(r.url, { cache: 'no-cache' }) : fetch(r);
  const fresh = net.then(res => { if (res && (res.ok || res.type === 'opaque')) { const cp = res.clone(); caches.open(C).then(c => c.put(nav ? './' : r, cp)); } return res; });
  const fallback = () => caches.match(nav ? './' : r).then(m => m || (nav ? caches.match('index.html') : null));
  e.respondWith(nav
    ? Promise.race([fresh, new Promise(ok => setTimeout(() => fallback().then(m => m && ok(m)), 4000))]).catch(() => fallback().then(m => m || Response.error()))
    : fresh.catch(() => fallback().then(m => m || Response.error())));
});
