# KampusCare — Aplikasi Catatan Fasilitas Kampus

Proyek UTS **Pemrograman Mobile** (20261), Program Studi Teknologi Informasi, UIN Antasari Banjarmasin.
Dosen pengampu: Muhayat, M.IT.

## Identitas

| | |
|---|---|
| Nama | **ISI NAMA LENGKAP** |
| NIM | **ISI NIM** |
| Kelas | **TI24A / TI24B (pilih salah satu)** |

> Identitas yang sama juga tampil di layar **Pengaturan** aplikasi (diatur di `app/src/main/res/values/identity.xml`).

## Deskripsi

KampusCare adalah aplikasi Android untuk mencatat dan mengelola temuan fasilitas kampus (lampu padam, kursi rusak,
ruangan kurang bersih, LCD Projector tidak tersedia, jaringan bermasalah) langsung di perangkat pengguna.
Data disimpan lokal dengan Room (SQLite) dan tetap ada setelah aplikasi dihentikan dan dibuka ulang.

## Versi alat

| Komponen | Versi |
|---|---|
| Bahasa / UI | Kotlin 1.9.24, XML Views + ViewBinding, Material Components 1.12.0 |
| Android Gradle Plugin | 8.5.2 |
| Gradle (wrapper) | 8.7 |
| JDK | 17 |
| compileSdk / targetSdk / minSdk | 34 / 34 / 26 (Android 8.0+) |
| Room | 2.6.1 (KSP 1.9.24-1.0.20) |
| Lifecycle / Coroutines | 2.8.4 / 1.8.1 |
| Pengujian | JUnit 4.13.2, Robolectric 4.12.2, kotlinx-coroutines-test |

## Cara menjalankan

**Opsi A — Android Studio**
1. Buka folder proyek di Android Studio (Koala atau lebih baru, JDK 17).
2. Tunggu *Gradle Sync* selesai, pilih emulator/perangkat, tekan **Run**.

**Opsi B — Tanpa Android Studio (build di cloud)**
1. Unggah proyek ini ke repository GitHub.
2. Buka tab **Actions** → run terbaru *Build KampusCare*.
3. Unduh artifact `KampusCare-debug-apk`, ekstrak, lalu pasang `app-debug.apk` ke ponsel Android.

**Opsi C — Command line:** `./gradlew assembleDebug` (APK di `app/build/outputs/apk/debug/`),
`./gradlew testDebugUnitTest` untuk menjalankan unit test.

Filter Logcat yang berguna: `KampusCareLifecycle` (siklus hidup) dan `KampusCareDb` (operasi data).

## Fitur

- **Beranda**: nama aplikasi, penjelasan singkat, jumlah catatan dari database, tombol *Tambah Catatan*.
- **Daftar Catatan**: RecyclerView (judul, kategori, lokasi, waktu dibuat); kondisi memuat / kosong / gagal; tombol tambah.
- **Rincian Catatan**: seluruh data, keterangan *Tersimpan di perangkat*, tombol *Ubah* dan *Hapus* (dengan dialog konfirmasi).
- **Formulir Tambah/Ubah** (`FormActivity`, explicit Intent membawa ID): validasi, pesan kesalahan per field, input tidak hilang saat validasi gagal atau rotasi, tombol *Simpan ke Perangkat*.
- **Pengaturan**: urutan terbaru/terlama (SharedPreferences), identitas pengembang, dan (hanya build debug) alat uji ID tidak ditemukan.

Kategori: Penerangan, Kebersihan, Perabot, Jaringan, Lainnya.

Aturan validasi: judul 5–100, lokasi 3–80, deskripsi 20–500 karakter (setelah spasi tepi dihapus), kategori wajib dipilih.

## Struktur aplikasi

```
app/src/main/java/com/kampuscare/app/
├── KampusCareApp.kt            Application: database, repository, factory ViewModel
├── data/
│   ├── Note.kt                 Entity Room (id otomatis, judul, kategori, lokasi, deskripsi, waktuDibuat)
│   ├── NoteDao.kt              DAO: operasi CRUD + query terurut + hitung
│   ├── AppDatabase.kt          Database Room (SQLite berbasis file)
│   ├── NoteValidator.kt        Aturan validasi + kategori
│   ├── NoteRepository.kt       Validasi + akses DAO (satu-satunya pintu data)
│   └── SettingsRepository.kt   SharedPreferences (urutan daftar)
├── viewmodel/
│   ├── NotesViewModel.kt       State daftar (memuat/kosong/gagal/berhasil), jumlah, urutan
│   ├── DetailViewModel.kt      Mengamati satu catatan, hapus
│   ├── FormViewModel.kt        Simpan, pemuatan mode Ubah, anti-ketukan ganda
│   └── AppViewModelFactory.kt
└── ui/
    ├── MainActivity.kt         Induk Fragment + bottom navigation + back stack
    ├── FormActivity.kt         Formulir Tambah/Ubah
    ├── HomeFragment / NoteListFragment / DetailFragment / SettingsFragment
    ├── ConfirmDeleteDialogFragment.kt
    ├── NoteAdapter.kt, LifecycleLogger.kt, UiUtils.kt
app/schemas/                    Skema Room (JSON, dihasilkan saat build)
app/src/test/                   Unit test (validator, repository + Room, SharedPreferences, ViewModel)
```

Alur data: `Fragment/Activity → ViewModel → Repository → DAO → Room (SQLite)`. Operasi database berjalan di luar main thread
(suspend/Flow) dan tidak ditulis langsung pada listener tombol. Daftar otomatis diperbarui karena Room mengalirkan perubahan lewat `Flow`.

## Hasil uji

- **Unit test otomatis** (`./gradlew testDebugUnitTest`): validator (batas 4/5/100/101 dst.), repository + Room in-memory
  (U01–U09, U15), SharedPreferences (U09/U10), ViewModel (U02, U14).
- **Uji manual di perangkat** (U10–U15 dan tampilan): hasil aktual, status, dan bukti screenshot ada di **Laporan Singkat Proyek (PDF)**.

## Keterbatasan

- Data hanya tersimpan lokal; tidak ada sinkronisasi/cloud, tidak ada pencarian atau filter kategori.
- Tidak ada lampiran foto pada catatan.
- Hanya satu versi skema database (v1); belum ada migrasi.
- Bahasa antarmuka hanya Indonesia.
- Alat uji ID tidak ditemukan hanya tampil pada build debug.
