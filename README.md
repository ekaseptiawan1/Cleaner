# Android Booster Cleaner

Aplikasi Android sederhana untuk memindai dan membersihkan cache milik aplikasi ini, memeriksa koneksi WiFi/data seluler, status internet, dan resolusi DNS.

## Batasan keamanan Android
Aplikasi Android biasa tidak diberi izin untuk menghapus cache privat aplikasi lain. Karena itu, fitur pembersihan hanya menghapus cache aplikasi ini sendiri. Untuk cache aplikasi lain, gunakan halaman Pengaturan Penyimpanan Android dan konfirmasi sendiri.

Pemeriksaan jaringan tidak memperkuat sinyal radio, mengubah kualitas jaringan operator, atau menjamin peningkatan kecepatan internet. Hasil DNS hanya pemeriksaan konektivitas sederhana.

## Build APK
1. Buka repository ini di Android Studio.
2. Pilih Sync Project with Gradle Files.
3. Pastikan Android SDK Platform 35 dan JDK 17 terpasang.
4. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
5. APK debug akan tersedia di app/build/outputs/apk/debug/app-debug.apk.

Persyaratan: Android 8.0 (API 26) atau lebih baru.


## Build otomatis
Setiap push ke branch `main` menjalankan GitHub Actions untuk membangun APK debug dan mengunggahnya sebagai artifact bernama `Android-Booster-Cleaner-debug`.
