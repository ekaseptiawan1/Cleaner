# Android Booster Cleaner

Aplikasi Android untuk memeriksa cache milik Cleaner sendiri dan membantu pengguna mengelola penyimpanan perangkat melalui halaman Pengaturan Android.

## Fitur

- Memindai ukuran cache privat milik aplikasi Cleaner.
- Menghapus cache milik Cleaner sendiri, dengan proses pemindaian/penghapusan di thread latar belakang.
- Membuka daftar seluruh aplikasi di Pengaturan Android agar pengguna dapat memilih aplikasi dan membersihkan cache-nya secara manual.
- Membuka halaman pengaturan penyimpanan Android.
- Memeriksa jenis koneksi Wi-Fi/data seluler, status internet terverifikasi, dan resolusi DNS sederhana.

## Batasan Android yang wajib dipahami

Cleaner **tidak dapat menghapus seluruh cache privat aplikasi lain secara langsung** pada perangkat Android biasa. Android mengisolasi direktori internal dan direktori khusus aplikasi lain untuk melindungi data pengguna. Karena itu, Cleaner tidak meminta izin akses semua file dan tidak menghapus foto, video, dokumen, atau data aplikasi secara massal.

Untuk membersihkan cache aplikasi lain:
1. Tekan **KELOLA CACHE SEMUA APLIKASI** di Cleaner.
2. Pilih aplikasi yang ingin dibersihkan pada Pengaturan Android.
3. Buka **Penyimpanan** atau **Storage**.
4. Pilih **Hapus cache / Clear cache** jika tersedia.
5. Jangan pilih **Hapus data / Clear data** kecuali memang ingin menghapus data lokal dan sesi aplikasi tersebut.

Nama menu dapat berbeda tergantung merek HP dan versi Android. Beberapa aplikasi juga akan membuat ulang cache setelah digunakan.

## Build APK

1. Buka repository ini di Android Studio.
2. Pilih **Sync Project with Gradle Files**.
3. Pastikan Android SDK Platform 35 dan JDK 17 terpasang.
4. Pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK debug tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

Persyaratan: Android 8.0 (API 26) atau lebih baru.

## Build otomatis

Setiap push ke branch `main` menjalankan GitHub Actions untuk membangun APK debug dan mengunggahnya sebagai artifact bernama `Android-Booster-Cleaner-debug`.
