const CACHE="albaz-prayer-v0.8.0-embedded-de440-web";
const ASSETS=["./","./index.html","./styles.css","./manifest.webmanifest","./assets/icons/icon-192.png","./assets/icons/icon-512.png","./assets/maps/world-texture.png","./assets/maps/globe-fallback.png","./js/countries.js","./js/cities.js","./js/world-geo.js","./js/astro-fast.js","./js/spk-de440.js","./js/de440-adapter.js","./js/prayer-engine.js","./js/qibla.js","./js/app.js"];
self.addEventListener("install",e=>e.waitUntil(caches.open(CACHE).then(c=>c.addAll(ASSETS)).then(()=>self.skipWaiting())));
self.addEventListener("activate",e=>e.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim())));
self.addEventListener("fetch",e=>{
  if(e.request.method!=="GET")return;
  const u=new URL(e.request.url);
  if(u.pathname.toLowerCase().endsWith(".bsp")){e.respondWith(fetch(e.request,{cache:"no-store"}));return;}
  e.respondWith(caches.match(e.request).then(r=>r||fetch(e.request).then(resp=>{const copy=resp.clone();caches.open(CACHE).then(c=>c.put(e.request,copy));return resp}).catch(()=>caches.match("./index.html"))));
});
