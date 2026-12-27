# DH Horizon standalone .so

Native .so arm64-v8a mandiri: tanpa API LeviLauncher/Preloader, tanpa
ketergantungan loader tertentu. Constructor-nya jalan begitu .so dimuat
ke proses Minecraft oleh pemuat apa pun, lalu probe anchor
render-distance (temuan hamzar, 1.26.71.1) dan lapor ke logcat tag
`DHHorizon` (+ coba tulis /sdcard/DHHorizon-probe.txt).

Catatan: .so tidak bisa masuk sendiri ke proses game; tetap butuh
pemuat di dalam proses itu. DH Loader tahap 1 hanya Launch dari luar.

Dikombinasikan dengan resource pack `../DH-RenderDistance48.mcpack`
(levels sampai 48). Belum patch memori — anchor harus COCOK dulu.
