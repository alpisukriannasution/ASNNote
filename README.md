<div align="center">

<img src="design/icons/play_store_512.png" alt="Ikon ASN Note" width="120">

# ASN Note

Aplikasi catatan Android yang minimalis, ringan, dan sepenuhnya luring.<br>
Bagian dari **ASN Suite**.

![Platform](https://img.shields.io/badge/Platform-Android-27272A)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-27272A)
![Min SDK](https://img.shields.io/badge/Min%20SDK-API%2026%2B-27272A)
![Versi](https://img.shields.io/badge/Versi-1.3.1%20Final-27272A)
![Lisensi](https://img.shields.io/badge/Lisensi-GPL--3.0-27272A)

</div>

## Tentang Aplikasi

ASN Note ditujukan bagi pengguna yang ingin mencatat dengan cepat tanpa akun, iklan, atau koneksi internet. Seluruh data tersimpan di perangkat, dan aplikasi tidak meminta izin internet.

ASN Note adalah *custom build* dari [Notally](https://github.com/OmGodse/Notally) oleh Om Godse, dikembangkan oleh Alpi Sukrian Nasution (ASN Project).

## Fitur Utama

- 📝 **Catatan teks**: format tebal, miring, monospasi, dan coret, serta tautan web, telepon, dan surel.
- ✅ **Daftar centang**: tambah, hapus, dan urutkan ulang item dengan seret.
- 📌 **Semat**: tahan catatan penting di bagian atas.
- 🔍 **Pencarian**: mencakup judul, isi, dan item daftar.
- 🗂️ **Mode pilih**: tekan lama untuk menyemat, mengekspor, atau menghapus permanen; hapus berlaku untuk banyak catatan sekaligus.
- 📤 **Ekspor**: simpan satu catatan sebagai TXT, JSON, atau HTML ke lokasi pilihan.
- 🔗 **Integrasi Android**: terima teks bagikan dari aplikasi lain dan gunakan pintasan peluncur.
- 🧹 **Tanpa catatan kosong**: catatan kosong tidak disimpan.
- 🌑 **Tema gelap**: satu tampilan gelap dengan palet netral.
- ✨ **Gerak ringan**: pudar lembut dan *masked reveal* saat aplikasi dibuka; mengikuti pengaturan animasi perangkat.

## Tech Stack & Arsitektur

| Kategori | Teknologi |
|---|---|
| Bahasa | Kotlin 2.2.10, Java 21 |
| UI | XML View dengan View Binding, Material Components 1.4.0 (tema gelap) |
| Tipografi | Poppins 400, 500, 600 |
| Arsitektur | MVVM, satu modul (`:app`) |
| Data | Room 2.7.0 (SQLite) |
| Navigasi | AndroidX Navigation 2.3.5 |
| Asynchronous | Coroutines dan LiveData |
| Dependency Injection | Tanpa framework |
| Networking | Tidak ada |
| Build | Android Gradle Plugin 9.0.1, Gradle 9.2.1, KSP 2.2.10-2.0.2 |

```
Activity / Fragment ──observe──▶ ViewModel (LiveData) ──▶ Room DAO ──▶ SQLite
```

## Memulai

### Prasyarat

- Android Studio yang mendukung Android Gradle Plugin 9.0.1
- JDK 21
- Android SDK Platform 36 (`minSdk` 26, `targetSdk` 35, `compileSdk` 36)

### Menjalankan Proyek

1. Clone atau ekstrak repositori, lalu buka foldernya di Android Studio.
2. Tunggu sinkronisasi Gradle selesai. Tidak diperlukan API key.
3. Jalankan konfigurasi `app`, atau build lewat terminal:

```bash
./gradlew clean assembleDebug     # app/build/outputs/apk/debug/ASN-Note-v1.3.1-debug.apk
./gradlew assembleRelease         # app/build/outputs/apk/release/ASN-Note-v1.3.1-release.apk
```

### Tanda Tangan Rilis

Buat `keystore.properties` di root proyek (sudah diabaikan Git):

```properties
storeFile=/jalur/ke/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Tanpa berkas ini, build `release` memakai kunci debug dan hanya cocok untuk pengujian.

## Struktur Proyek

<details>
<summary>Lihat Struktur Proyek</summary>

```
.github/workflows/build.yml      Build APK debug (push, pull request, manual)
app/src/main/
  java/com/asnproject/asnnote/
    activities/                  Layar utama dan editor
    fragments/                   Daftar catatan dan pencarian
    viewmodels/                  State dan logika tampilan
    room/                        Entity, DAO, database
    recyclerview/                Adapter dan view holder
    miscellaneous/               Ekspor, animasi, ekstensi
    view/  util/                 Komponen tampilan
  res/
    values/                      Token warna (tema gelap)
    anim/                        Transisi pudar
    font/                        Poppins
    mipmap-*/                    Ikon peluncur
design/icons/                    Ikon 512 px untuk toko aplikasi
```

</details>

## Lisensi

[GNU General Public License v3.0](LICENSE).

- © 2026 Alpi Sukrian Nasution, ASN Project: kode, aset, dan komponen yang ditambahkan.
- © Om Godse dan kontributor Notally: kode dan aset yang berasal dari Notally.

Atribusi pihak ketiga tercantum di [LICENSES.md](LICENSES.md).
