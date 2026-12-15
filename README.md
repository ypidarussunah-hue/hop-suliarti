# HPP Bawang Goreng Suliarti

Aplikasi Android (Kotlin + Jetpack Compose) untuk menghitung HPP produksi bawang goreng Suliarti.

Fitur: bahan baku, gas & listrik, tenaga kerja, kemasan & label, rendemen (susut), HPP per gram/kg/pack,
harga jual & potongan Shopee, harga minimal Shopee (impas), harga pasar offline, riwayat per batch
(naik/turun HPP), bagikan ringkasan ke WhatsApp. Data tersimpan offline di HP.

## Download APK
Buka tab **Releases** di repo ini, download `HPP-Suliarti.apk`, lalu install
(izinkan "Instal aplikasi tidak dikenal" untuk browser/File Manager).

## Build
Setiap push ke `main` otomatis: uji rumus (unit test) → build APK → terbit di Releases (GitHub Actions).
Rumus ada di `app/src/main/java/id/suliarti/hpp/Kalkulator.kt`, diuji di `app/src/test/...`.
