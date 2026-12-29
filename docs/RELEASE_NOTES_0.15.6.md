## Rizumu v0.15.6

### Yang baru

- Halaman Beranda ditata ulang dengan identitas glass yang tetap sama, tetapi tiap bagian sekarang punya bentuk yang berbeda:
  - **Baru diputar** menjadi rail kartu horizontal yang ringkas (cover + judul + artis), bukan deretan kartu persegi.
  - **Trending di wilayahmu** menampilkan lagu #1 sebagai kartu utama, lalu peringkat 2–6 sebagai baris ringkas tanpa durasi agar judul lebih lega.
  - **Tangga Global** memakai kartu 16:9 sesuai format video musik global, lengkap dengan badge peringkat.
  - **Jelajahi Genre** menjadi kartu genre dengan ikon dan deskripsi singkat (Lofi, Pop Indonesia, Rock, Jazz, Dangdut, Acoustic).
  - **Rekomendasi untukmu** menampilkan sumber rekomendasi ("Berdasarkan ..."), punya state kosong yang mengarahkan ke pencarian, dan error state dengan tombol coba lagi.
- Pintasan cepat (Pop, Rilis Baru, Akustik, Fokus) dipadatkan menjadi chip horizontal agar Beranda lebih cepat sampai ke konten.
- Sapaan di header tidak lagi memakai huruf kapital semua.

### Perbaikan

- Rekomendasi yang sudah tidak sesuai dibersihkan ketika riwayat pengguna dikosongkan, sehingga state kosong muncul dengan benar.
- Tidak ada perubahan pada EQ, pemrosesan audio, atau data pengguna.

**APK:** `Rizumu-0.15.6.apk` (`17208810` bytes)

- SHA-256: `8382ab00f17db9ab72b374e0651e1b3d29c4bc5f4f22f079e60898f924837758`
- MD5: `c596de997e690ae406133c8255276bdf`
- Package `com.rizumu.music`, versionCode 47, minSdk 26, targetSdk 34; signing cert unchanged.
