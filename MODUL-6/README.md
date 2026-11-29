# MODUL 6 — Ruang Catatan

Aplikasi praktikum **Fragment Android** menggunakan **Java dan XML View**, dengan CRUD catatan berbasis SQLite dan dua fragment yang dimasukkan secara terprogram.

- **Nama aplikasi:** Ruang Catatan.
- **Package:** `com.example.modul_6`.
- **Bahasa:** Java dengan kompatibilitas Java 11.
- **Antarmuka:** XML View dan Material Components.
- **Android minimum:** API 24 (Android 7.0).
- **Compile SDK / Target SDK:** 37.
- **Penyimpanan:** SQLite lokal, database `notes.db`.
- **Tema:** terang dan gelap mengikuti pengaturan sistem.

## 1. Tujuan dan Kesesuaian Modul

Implementasi mengikuti pola AndroidX pada lampiran praktikum:

- `MainActivity` menjadi satu-satunya activity dan menyediakan `FragmentContainerView`.
- `FirstFragment.java` dan `SecondFragment.java` mewarisi `androidx.fragment.app.Fragment` dan menggunakan layout XML masing-masing.
- Fragment pertama ditambahkan menggunakan `add` hanya ketika `savedInstanceState == null`.
- Tombol menggunakan `findViewById` dan `new View.OnClickListener()`.
- Perpindahan memakai `getParentFragmentManager()`, `setReorderingAllowed(true)`, `replace`, `addToBackStack`, dan `commit`.
- Kembali menggunakan `popBackStack`, termasuk Back perangkat.

CRUD merupakan pengembangan isi dua fragment; tidak memerlukan fragment ketiga atau activity tambahan.

## 2. Tampilan Aplikasi

Screenshot berikut berasal dari folder [`../screanshoot/`](../screanshoot/) dengan awalan `MODUL_6`. Seluruh gambar menampilkan aplikasi dalam tema gelap. Nama file dipertahankan sesuai sumber, termasuk `MODUL_6-dashborad-2.jpeg`.

### 2.1 Dashboard awal — FirstFragment

<p>
  <img src="../screanshoot/MODUL_6-DASHBOARD.jpeg" alt="Dashboard Ruang Catatan saat belum ada catatan, dengan tombol Tambah catatan dan pesan keadaan kosong" width="300">
</p>

Halaman pertama menampilkan header **Ide kecil. Cerita berarti.**, tombol **+ Tambah catatan**, jumlah catatan tersimpan, dan pesan **Ruang untuk ide pertamamu** ketika daftar masih kosong. Tombol tambah membuka `SecondFragment` secara terprogram.

### 2.2 Menambah catatan — Create

<p>
  <img src="../screanshoot/MODUL_6-tambah_catatan.jpeg" alt="Form tambah catatan pada SecondFragment dengan kolom judul, isi, tombol Simpan catatan, dan Batal" width="300">
</p>

Form **Tulis cerita barumu.** menyediakan kolom judul dengan batas 100 karakter dan isi dengan batas 2.000 karakter. Tombol **Simpan catatan** memvalidasi input, memasukkan data ke SQLite, lalu kembali ke daftar. **Batal** kembali tanpa menyimpan.

### 2.3 Daftar catatan — Read

<p>
  <img src="../screanshoot/MODUL_6-dashborad-2.jpeg" alt="Dashboard FirstFragment berisi tiga catatan tersimpan, masing-masing dengan tombol Edit dan Hapus" width="300">
</p>

Screenshot menunjukkan **3 catatan tersimpan**. Setiap kartu menampilkan judul, isi catatan, serta tombol **Edit** dan **Hapus**. Data dibaca dari SQLite dan daftar dimuat ulang ketika pengguna kembali dari form.

### 2.4 Mengubah catatan — Update

<p>
  <img src="../screanshoot/MODUL_6-edit.jpeg" alt="Form edit catatan pada SecondFragment dengan judul dan isi yang sudah terisi" width="300">
</p>

Tombol **Edit** membuka `SecondFragment` yang sama dengan membawa ID catatan melalui `Bundle`. Judul halaman berubah menjadi **Rapikan ceritamu.** dan form diisi dengan data yang dipilih. Menyimpan form memperbarui catatan tersebut, bukan membuat catatan baru.

### 2.5 Konfirmasi menghapus catatan — Delete

<p>
  <img src="../screanshoot/MODUL_6-delete.jpeg" alt="Dialog Hapus catatan dengan nama catatan terpilih serta tombol Batal dan Hapus" width="300">
</p>

Dialog **Hapus catatan?** menampilkan judul catatan yang akan dihapus. **Batal** menutup dialog tanpa perubahan; **Hapus** menghapus data secara permanen dari SQLite dan memperbarui daftar serta jumlah catatan.

## 3. Fitur

- **Create:** tambah judul dan isi catatan.
- **Read:** tampilkan daftar catatan, terbaru dibuat di atas, termasuk keadaan kosong dan jumlah catatan.
- **Update:** tombol Edit membuka form berisi data catatan terpilih.
- **Delete:** tombol Hapus meminta konfirmasi sebelum menghapus permanen.
- Data tersimpan di SQLite lokal, tidak memerlukan internet.
- Judul dan isi wajib diisi setelah spasi awal/akhir dibuang. Batas judul 100 karakter dan isi 2.000 karakter.
- Draf form dipulihkan saat rotasi melalui state view Android. Batal atau Back meninggalkan perubahan tanpa menyimpan.
- Tampilan kartu, header gradien, tema terang/gelap, scroll, serta insets untuk system bar dan keyboard.

## 4. Alur Aplikasi

```text
MainActivity
└── FirstFragment — daftar catatan
    ├── Tambah catatan → SecondFragment — form kosong
    ├── Edit → SecondFragment — form dengan data terpilih
    │   ├── Simpan → insert/update SQLite → kembali dan muat ulang daftar
    │   └── Batal / Back → kembali tanpa menyimpan
    └── Hapus → dialog konfirmasi → delete SQLite → muat ulang daftar
```

## 5. Struktur dan Penjelasan Kode

- `MainActivity.java`: memasukkan fragment pertama secara terprogram dan mengatur insets.
- `FirstFragment.java`: membaca database, mengisi daftar kartu, membuka form, dan mengonfirmasi penghapusan. Daftar dimuat ulang saat view dibuat kembali setelah navigasi kembali.
- `SecondFragment.java`: membaca ID dari `Bundle`, mengisi form edit, memvalidasi data, menyimpan, dan kembali.
- `NoteDatabase.java`: `SQLiteOpenHelper` untuk tabel `notes` dengan kolom `_id`, `title`, dan `body`. `ContentValues` dan selection arguments digunakan untuk penulisan dan pencarian data. Cursor serta database helper ditutup setelah digunakan.
- `layout/activity_main.xml`: wadah fragment.
- `layout/fragment_first.xml`: beranda dan daftar catatan.
- `layout/fragment_second.xml`: form tambah/edit.
- `layout/item_note.xml`: kartu judul, isi, serta tombol Edit/Hapus.
- `values/strings.xml`, `colors.xml`, `styles.xml`, `themes.xml`, `values-night/`, dan drawable latar: resource tampilan.

Contoh transaksi dari fragment pertama:

```java
Bundle arguments = new Bundle();
arguments.putLong(SecondFragment.ARG_NOTE_ID, id);
getParentFragmentManager().beginTransaction()
        .setReorderingAllowed(true)
        .replace(R.id.fragment_container_view, SecondFragment.class, arguments)
        .addToBackStack("form_catatan")
        .commit();
```

ID `-1` berarti catatan baru; ID lain menunjuk catatan yang akan diperbarui. Fragment ditambahkan dari Java, bukan lewat atribut `android:name` di XML. AndroidX Fragment tersedia melalui AppCompat proyek.

Aplikasi ini ditujukan untuk data praktikum berukuran kecil: akses SQLite sinkron dan daftar menggunakan LinearLayout. Untuk data besar, pindahkan akses database ke executor dan gunakan RecyclerView dengan pagination.

## 6. Menjalankan

Buka `MODUL-6` di Android Studio, sinkronkan Gradle, lalu jalankan pada perangkat/emulator API 24 atau lebih tinggi.

```bash
./gradlew assembleDebug lintDebug
./gradlew connectedDebugAndroidTest
```

APK debug berada di `app/build/outputs/apk/debug/app-debug.apk`.

## 7. Pengujian

`NoteDatabaseTest` menguji tambah, baca, edit, persistensi setelah database ditutup/dibuka kembali, hapus, serta ID yang sudah dihapus. Database pengujian bernama `notes_instrumentation_test.db`, terpisah dari `notes.db` pengguna.

Pemeriksaan manual UI:

1. Tambah catatan; pastikan tampil di daftar.
2. Coba simpan kolom kosong atau hanya spasi; periksa pesan validasi.
3. Edit catatan; simpan dan periksa perubahan.
4. Edit lalu Batal/Back; pastikan perubahan tidak disimpan.
5. Putar layar saat menulis; periksa draf dan halaman aktif.
6. Batalkan dialog Hapus; data harus tetap ada. Konfirmasi Hapus; data harus hilang.
7. Tutup dan buka aplikasi; catatan tersimpan tetap ada.
8. Periksa layar kecil, keyboard terbuka, font besar, dan tema gelap.
