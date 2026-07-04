# WisataApp

A simple Android tourism app in Kotlin for the "Aplikasi Informasi Wisata" case.

## Fitur utama
- Daftar destinasi wisata menggunakan `RecyclerView`
- Detail halaman destinasi
- Pencarian destinasi
- Filter kategori destinasi
- Memuat data dari API eksternal (Retrofit)

## Struktur
- `app/src/main/java/com/example/wisata` - kode sumber Kotlin
- `app/src/main/res/layout` - layout XML
- `app/build.gradle.kts` - konfigurasi Gradle modul
- `build.gradle.kts` dan `settings.gradle.kts` - root Gradle

## Cara menjalankan
1. Buka Android Studio.
2. Pilih `Open` dan arahkan ke folder `c:\Users\ASUS\Downloads\uas`.
3. Tunggu Android Studio menyelesaikan sinkronisasi Gradle.
4. Jika diminta, perbarui plugin Gradle dan Android Gradle Plugin.
5. Pilih target emulator atau perangkat.
6. Klik tombol `Run` (ikon segitiga hijau) atau tekan `Shift+F10`.

## Catatan penting
- Aplikasi menggunakan Retrofit untuk memanggil API eksternal.
- Jika koneksi internet tidak tersedia, aplikasi otomatis memuat data offline sehingga dapat tetap berjalan.
- Detail destinasi menampilkan gambar menggunakan Glide.
