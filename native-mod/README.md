# DH Horizon — native + resource pack (kombinasi)

Dua lapis sekaligus:
1. **Native mod** `libdhhorizon.so` (LeviLauncher/Preloader, arm64-v8a):
   probe anchor string render-distance temuan hamzar di libminecraftpe.so
   1.26.71.1 yang sedang jalan. Hasil ke logcat tag `DHHorizon` dan
   `data/probe.txt`. Belum patch memori — patch buta tanpa verifikasi
   anchor di HP asli berisiko crash.
2. **Resource pack** `../DH-RenderDistance48.mcpack`: menimpa
   `renderer/platform_config/android/render_distance_configuration.android.json`
   dengan levels [8,12,16,20,24,32,40,48] (asli Android [2,4,6,8,12]).
   Salinan JSON-nya juga ada di `package/resources/`.

Catatan jujur: config itu jalur deferred (Vibrant Visuals). Apakah ia
mengunci jarak chunk utama atau hanya jarak efek deferred, dibuktikan
tes HP asli: aktifkan dua-duanya, nyalakan Vibrant Visuals, cek slider
render distance dan horizon di world.

## Pasang
1. LeviLauncher Android: import `DH-Horizon-0.1.0.levipack`, aktifkan.
2. Buka `DH-RenderDistance48.mcpack` dengan Minecraft, aktifkan di
   Global Resources.
3. Jalankan Minecraft 1.26.71.1 lewat LeviLauncher.

## Build
NDK r25c+, header Preloader SDK (LiteLDev/preloader-android) + fmt.
Lihat `build.sh`.
