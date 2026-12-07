const CACHE_NAME = 'mtm-universal-vault-v43';
const APP_SHELL = [
  './',
  './index.html',
  './styles.css',
  './app.js',
  './manifest.webmanifest',
  './icons/icon.svg',
  './icons/icon-192.png',
  './icons/icon-512.png',
  './src/merkle_rfc6962.mjs',
  './src/vault_codec.mjs',
  './src/music_core.mjs',
  './src/midi_xml_writer.mjs',
  './src/phase1_pedagogy.mjs',
  './src/phase2_songwriting.mjs',
  './src/phase3_exams_braille.mjs',
  './src/phase4_global_musicology.mjs',
  './src/phase5_hardware_midi2.mjs',
  './src/phase6_dsp_curriculum.mjs',
  './src/phase7_creator_xr.mjs',
  './src/phase8_family_safe.mjs',
  './src/phase9_lifecycle_family.mjs',
  './src/phase10_studio_pedagogy.mjs',
  './src/phase11_global_studio.mjs',
  './src/phase12_global_studio.mjs',
  './src/phase13_global_studio.mjs',
  './src/phase14_global_studio.mjs',
  './src/phase15_global_studio.mjs',
  './src/phase16_global_studio.mjs',
  './src/phase17_global_studio.mjs',
  './src/phase18_global_studio.mjs',
  './src/phase19_global_studio.mjs',
  './src/phase20_global_studio.mjs',
  './src/phase21_global_studio.mjs',
  './src/phase22_global_studio.mjs',
  './src/phase23_global_studio.mjs',
  './src/phase24_global_studio.mjs',
  './src/phase25_global_studio.mjs',
  './src/phase26_global_studio.mjs',
  './src/phase27_global_studio.mjs',
  './src/phase28_global_studio.mjs',
  './src/phase29_global_studio.mjs',
  './src/phase30_global_studio.mjs',
  './src/phase31_global_studio.mjs',
  './src/phase32_global_studio.mjs',
  './src/phase33_global_studio.mjs',
  './src/phase34_global_studio.mjs',
  './src/phase35_global_studio.mjs',
  './src/phase36_global_studio.mjs',
  './src/phase37_global_studio.mjs',
  './src/phase38_global_studio.mjs',
  './src/expansion_first50.mjs',
  './src/expansion_final46.mjs',
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(APP_SHELL)).then(() => self.skipWaiting()),
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k))),
    ).then(() => self.clients.claim()),
  );
});

self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;
  const reqUrl = new URL(event.request.url);
  if (reqUrl.origin !== self.location.origin) return;

  event.respondWith(
    caches.match(event.request).then((cached) => {
      if (cached) return cached;
      return fetch(event.request).then((res) => {
        if (res && res.status === 200 && res.type === 'basic') {
          const clone = res.clone();
          caches.open(CACHE_NAME).then((cache) => cache.put(event.request, clone));
        }
        return res;
      });
    }),
  );
});
