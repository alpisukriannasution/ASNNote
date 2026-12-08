# ASN Note

Aplikasi catatan Android yang minimalis, ringan, dan sepenuhnya luring. Bagian dari **ASN Suite**.

ASN Note adalah *custom build* dari [Notally](https://github.com/OmGodse/Notally) oleh Om Godse (GPL v3), sehingga seluruh repositori ini dilisensikan di bawah GPL v3. Lihat [Lisensi](#lisensi).

| | |
|---|---|
| Versi | 1.2 Final (versionCode 4) |
| Pengembang | Alpi Sukrian Nasution, ASN Project |
| Application ID | `com.asnproject.asnnote` |
| Android | minimum 8.0 (API 26); compileSdk 36, targetSdk 35 |

## Fitur

- **Catatan teks** dengan format tebal, miring, monospasi, dan coret, serta tautan (web, telepon, surel).
- **Daftar centang**: tambah, hapus, dan urutkan ulang dengan seret.
- **Semat** catatan dan **pencarian** pada judul, isi, dan item daftar.
- **Pilih banyak** catatan (tekan lama) untuk semat, ekspor, atau hapus permanen.
- **Ekspor** satu catatan ke TXT, JSON, atau HTML lewat pemilih lokasi penyimpanan perangkat.
- Catatan kosong tidak disimpan; catatan lama yang dikosongkan dihapus otomatis.
- Menerima teks bagikan dari aplikasi lain sebagai catatan baru; pintasan peluncur "Buat catatan" dan "Buat daftar".
- Tombol kembali: menutup mode pilih, atau dari pencarian kembali ke halaman utama.
- Animasi sentuh ringan (skala dan fade), tanpa efek ripple.
- Tanpa izin internet; data hanya tersimpan di perangkat. Tema gelap, font Manrope, antarmuka Bahasa Indonesia.

## Arsitektur

Satu modul (`:app`) dengan pola MVVM sederhana.

```
Activity / Fragment ──observe──▶ ViewModel (LiveData) ──▶ Room DAO ──▶ SQLite
```

- **UI**: `MainActivity` menampung `NavHostFragment` (`Notes` → `Search`). `TakeNote` dan `MakeList` mewarisi `NoteActivity`.
- **ViewModel**: `BaseNoteModel` (daftar, pencarian di memori, mode pilih) dan `NoteModel` (catatan yang sedang diedit).
- **Data**: Room, database `AsnNoteDatabase` versi 1 (tabel `BaseNote`); item daftar dan span format disimpan sebagai JSON lewat `Converters`.
- **Simpan otomatis**: saat activity ditutup atau state disimpan.
- **Ekspor**: `ExportHelper` menampilkan pilihan format lalu membuka pemilih dokumen (Activity Result API); `NoteExporter` menulis langsung ke lokasi pilihan pengguna.

## Teknologi

| Komponen | Versi |
|---|---|
| Kotlin | 2.2.10 |
| Android Gradle Plugin | 9.0.1 |
| Gradle | 9.2.1 |
| KSP | 2.2.10-2.0.2 |
| Room | 2.7.0 |
| AndroidX Navigation | 2.3.5 |
| Material Components for Android | 1.4.0 |
| Font Manrope (variabel) | 4.505 |

Java 21, View Binding.

## Struktur proyek

```
.github/workflows/build.yml     Build APK debug
app/
  proguard-rules.pro
  src/main/java/com/asnproject/asnnote/
    activities/ fragments/ viewmodels/ room/ recyclerview/
    miscellaneous/ view/ util/
  src/main/res/                 layout, drawable, anim, font, token desain asn_*, string
design/icons/                   sumber SVG ikon peluncur
```

## Build

Prasyarat: JDK 21 dan Android SDK Platform 36.

```bash
./gradlew clean assembleDebug     # app/build/outputs/apk/debug/ASN-Note-v1.2-debug.apk
./gradlew assembleRelease         # app/build/outputs/apk/release/ASN-Note-v1.2-release.apk
```

**Tanda tangan rilis.** Buat `keystore.properties` di root proyek (sudah diabaikan Git):

```properties
storeFile=/jalur/ke/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Tanpa berkas ini, build `release` memakai kunci debug dan hanya cocok untuk pengujian, bukan untuk dipublikasikan.

Workflow CI (`Build Debug APK`) berjalan pada *push*, *pull request*, dan pemicu manual, lalu mengunggah artifact `ASN-Note-v1.2-debug` (disimpan 30 hari).

## Lisensi

GNU General Public License v3.0 ([LICENSE](LICENSE)).

- © 2026 Alpi Sukrian Nasution, ASN Project: kode, aset, dan komponen yang ditambahkan.
- © Om Godse dan kontributor Notally: kode dan aset yang berasal dari Notally.

Atribusi dan lisensi pihak ketiga: [LICENSES.md](LICENSES.md).
