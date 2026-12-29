## Rizumu v0.15.3

### Perbaikan

- Batas 500 artis pada statistik mendengarkan sekarang mempertahankan artis dengan durasi dengar terbanyak, bukan urutan alfabet nama. Sebelumnya, saat artis melewati 500, artis dengan nama di awal alfabet bisa terbuang meskipun paling sering didengar.
- Batas 365 hari tetap mempertahankan hari-hari terbaru.
- Ditambahkan test regresi untuk kedua batas tersebut; tidak ada perubahan pada EQ atau pemrosesan audio.

**APK:** `Rizumu-0.15.3.apk` (`17208810` bytes)

- SHA-256: `b71418114d44f0f53c8f8ab7c255c758e12f876c86a2a1287066774d32f4d5e5`
- MD5: `2211a04e03411bf18649687351a9ae21`
- Package `com.rizumu.music`, versionCode 44, minSdk 26, targetSdk 34; signing cert unchanged.
