# DH Loader

Tahap 1 adalah launcher Android minimal untuk Minecraft Bedrock. Aplikasi memeriksa paket `com.mojang.minecraftpe`, menampilkan versi jika terpasang, membuat direktori instance privat, lalu membuka game melalui launch intent paket Android. Tahap ini tidak memuat mod dan tidak melakukan injeksi.

## Arsitektur

- `MainActivity` membuat UI native sederhana, memeriksa status instalasi, menyiapkan `files/instance/{config,logs,mods}`, dan memanggil intent launcher Minecraft.
- `InjectionPlan` hanya berisi catatan desain dan TODO. Pemuatan dex MCBE melalui `ClassLoader` dan library native milik loader belum diimplementasikan atau dibuktikan.
- Keystore debug `dh-loader-debug.keystore` berada di root proyek dan dipakai oleh signing config debug agar signature konsisten untuk build berikutnya. Password debug tersimpan di `app/build.gradle`, sehingga keystore ini hanya untuk pengembangan. Jangan dipakai untuk distribusi publik.

## Build offline

Dari root workspace, jalankan persis:

```bash
cd /home/hatch/workspace/dh-loader
export JAVA_HOME=/home/hatch/java/jdk-17
export PATH="$JAVA_HOME/bin:$PATH"
export GRADLE_USER_HOME=/home/hatch/.gradle
export JAVA_TOOL_OPTIONS=-Djava.net.preferIPv4Stack=true
/home/hatch/gradle-dist/gradle-9.3.1/bin/gradle --no-daemon --offline assembleDebug
```

APK debug dihasilkan pada `app/build/outputs/apk/debug/app-debug.apk`. Proyek menggunakan Android Gradle Plugin 9.1.1 yang mensyaratkan Gradle minimum 9.3.1 (Gradle 8.9 ditolak plugin). Build offline bersih terverifikasi 26 Des 2026 sesudah cache dependensi terisi. Pakai `--no-daemon` agar daemon Gradle tidak nyangkut mengunci cache.

## Batasan dan risiko

- Target desain saat ini Minecraft Bedrock Android 1.26.71.1, tetapi launcher hanya membaca versi yang terpasang. Belum ada validasi kompatibilitas versi ataupun penguncian versi otomatis. Pembaruan MCBE dapat mengubah paket, struktur APK, dex, ABI, atau simbol native.
- Instance `files/instance` terpisah milik DH Loader. Tahap 1 tidak menyambungkannya ke penyimpanan atau proses Minecraft.
- Launch intent biasa mempertahankan alur login resmi, tetapi login Xbox, izin, atau perpindahan antar aplikasi belum diuji dan belum tentu mulus di semua perangkat.
- Injeksi lintas aplikasi berhadapan dengan sandbox Android, signing, linker namespace, ABI, dan perubahan versi game. Belum ada bukti teknis bahwa pendekatan dex/native yang direncanakan dapat bekerja.

## Rencana tahap 2–4

2. Riset kompatibilitas dan buat prototipe minimal yang memuat library native milik sendiri, dengan pemeriksaan versi/ABI serta jalur gagal yang jelas. Investigasi pemuatan dex MCBE dan `ClassLoader` secara terpisah. Belum diasumsikan berhasil.
3. Uji hook render yang hanya menggambar segitiga berwarna sebagai bukti konsep, lalu ukur stabilitas dan kompatibilitas perangkat.
4. Riset integrasi data LOD dan bangun mod native Distant Horizons secara bertahap. Halo LOD sederhana menjadi milestone awal. Belum ada implementasi pada tahap ini.
