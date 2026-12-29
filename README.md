# Local Video Player
Aplikasi Android portrait, daftar video lokal, pemutar di atas dan antrean di bawah. Pemutaran otomatis berlanjut menurut urutan nama file. Tidak membutuhkan internet.

## Build melalui GitHub
1. Buat repository GitHub baru.
2. Ekstrak ZIP ini lalu unggah **seluruh isi folder LocalVideoPlayer**, termasuk folder tersembunyi `.github`, ke root repository (bukan ZIP saja).
3. Buka tab Actions > Build Android APK > Run workflow (atau build otomatis saat push).
4. Setelah workflow sukses, buka run > Artifacts > LocalVideoPlayer-APK. Unduh ZIP artifact, ekstrak, lalu instal `app-debug.apk`.

Catatan: Android 13+ meminta izin video. Pada Android 14+ akses dapat dibatasi pada video pilihan jika izin penuh tidak diberikan. Video hanya yang terindeks oleh MediaStore. APK debug untuk penggunaan pribadi, bukan rilis Play Store. Proyek belum diuji pada perangkat fisik.
