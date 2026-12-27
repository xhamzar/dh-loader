# DH Horizon — Bongkar libminecraftpe.so (laporan sementara)

Tanggal: 27 Desember 2026
Status: Astra GAGAL dijalankan, laporan ini bukti triage Cia sendiri, belum selesai.

## Astra gagal: audit konten Keyruo

- Model `gpt-6.3-astra` terverifikasi ada (HTTP 200).
- Tiga percobaan Codex interaktif ditolak server Keyruo `403` audit konten,
  termasuk prompt tes polos dan sesudah MCP REA dimatikan.
- Jadi yang memblokir audit di sisi Keyruo, bukan prompt dan bukan REA.
- Astra tidak menulis apa pun.

## Bukti triage sendiri

Bahan: `libminecraftpe.so` 314 MB dari APK lama 26.52.
HP Driyan 1.26.71.1, offset bisa beda, pola yang dipakai.

Xref adrp+add ke string opsi (ditemukan scan sendiri):

| String | Xref | Fungsi memuat |
|---|---|---|
| graphics_mode | 0xac25848 | ~0xac12fd8, ukuran ~0x18d90 |
| deferred_viewdistance | 0xac264f4 | fungsi yang sama |
| graphics_mode_switch | 0xac2571c | fungsi yang sama |
| graphics_mode_switch | 0xa4a1de0 | ~0xa49ad1c, ukuran ~0x120d0 |

Batas fungsi dari `.eh_frame_hdr` (754.234 FDE).
Fungsi 0xac12fd8 sebesar ~100 KB dengan tiga string opsi sekaligus
adalah pola fungsi registrasi semua opsi, BUKAN gerbang Vibrant Visuals.

Anchor render distance dari hamzar (versi HP):
render_distance_levels, render_distance_type, render_distance_config,
renderDistance; parser kandidat 0xa1c9f08.
Config Android deferred levels [2,4,6,8,12], PC sampai 48.

options.txt: graphics_mode 0 Simple / 1 Fancy / 2 Vibrant Visuals /
3 Ray Traced; deferred_viewdistance 0-1284; gfx_viewdistance 80-1536.

## Yang belum ketemu

- Fungsi gerbang VV (penentu GPU/perangkat boleh VV atau tidak).
- Fungsi pembatas deferred_viewdistance/render distance (clamp-nya di mana).
- Apakah horizon bisa didorong 48 -> 96 -> kisaran 200 chunk (3200 blok),
  batas kerasnya apa, risiko RAM HP 4 GB.
- Pola anchor stabil lintas versi untuk patch berpengaman di .so.

## Langkah berikutnya

1. Lanjut analisis sendiri pakai REA/Ghidra lokal dari fungsi registrasi
   0xac12fd8 mengikuti call graph ke penentu mode grafis dan pembatas jarak.
2. Atau coba Astra lagi nanti kalau audit Keyruo longgar.
