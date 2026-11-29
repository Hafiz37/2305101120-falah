# MODUL 7 — Database Android (SQLite & Migrasi Room)

Aplikasi praktikum **Database Android (SQLite)** menggunakan **Java dan XML View**, mengimplementasikan CRUD data mahasiswa dengan `RecyclerView` dan Material 3, serta migrasi dari `SQLiteOpenHelper` ke **Room Persistence Library**.

- **Package:** `com.example.modul_7`
- **Bahasa:** Java dengan kompatibilitas Java 11
- **Antarmuka:** XML View, Material Components (Material 3), dan `RecyclerView`
- **Android minimum:** API 24 (Android 7.0)
- **Compile SDK / Target SDK:** 37
- **Penyimpanan:**
  - Referensi SQLite murni: `student.db` (`MyDatabaseHelper`, `StudentDAO`)
  - Implementasi aktif (Room): `student_room.db` (`AppDatabase`, `StudentRoomDao`, `StudentEntity`)

---

## 1. Tujuan dan Kesesuaian Modul

Implementasi mengikuti materi **MODUL 7 — Database Android (SQLite)** yang diadaptasi ke bahasa **Java**:

- `MyDatabaseHelper` mewarisi `SQLiteOpenHelper` untuk mengelola pembuatan dan pembaruan skema database `student.db`.
- `StudentDAO` menyediakan operasi CRUD (`insertStudent`, `getAllStudents`, `updateStudent`, `deleteStudent`).
- `StudentAdapter` menghubungkan data `Student` ke `RecyclerView` dengan aksi **Edit** dan **Hapus**.
- `MainActivity` mengelola input form, menampilkan daftar mahasiswa, serta membuka `AlertDialog` untuk edit dan konfirmasi hapus.
- Sebagai pemenuhan **Tugas Modul 7**, aplikasi dimigrasikan ke **Room Persistence Library** (`StudentEntity`, `StudentRoomDao`, `AppDatabase`) dengan eksekusi background thread menggunakan `ExecutorService`.

---

## 2. Tampilan Aplikasi

Screenshot berikut berasal dari folder [`../screanshoot/`](../screanshoot/) dengan awalan `MODUL_7`.

### 2.1 Dashboard & Tambah Data — Create & Read

<p>
  <img src="../screanshoot/MODUL_7-dashboard.jpeg" alt="Tampilan utama Data Mahasiswa dengan form input Nama dan Usia serta daftar RecyclerView" width="300">
</p>

Halaman utama menampilkan header **Data Mahasiswa**, kartu form input **Nama Mahasiswa** dan **Usia**, tombol **Simpan Data**, serta daftar mahasiswa pada `RecyclerView`. Setiap item menampilkan nama, umur, serta tombol **Edit** dan **Hapus**.

### 2.2 Mengubah Data — Update

<p>
  <img src="../screanshoot/MODUL_7-edit.jpeg" alt="Dialog Edit Mahasiswa untuk memperbarui nama dan usia" width="300">
</p>

Menekan tombol **Edit** pada salah satu item akan memunculkan `AlertDialog` **Edit Mahasiswa** yang sudah terisi data sebelumnya untuk diperbarui ke database.

### 2.3 Menghapus Data — Delete

<p>
  <img src="../screanshoot/MODUL_7-delete.jpeg" alt="Dialog konfirmasi Hapus Mahasiswa sebelum data dihapus" width="300">
</p>

Menekan tombol **Hapus** akan menampilkan dialog konfirmasi **Hapus Mahasiswa** sebelum data dihapus dari database.

---

## 3. Struktur Project

```text
MODUL-7/app/src/main/
├── java/com/example/modul_7/
│   ├── MainActivity.java
│   ├── adapter/
│   │   └── StudentAdapter.java
│   ├── db/
│   │   ├── MyDatabaseHelper.java
│   │   └── StudentDAO.java
│   ├── model/
│   │   └── Student.java
│   └── room/
│       ├── AppDatabase.java
│       ├── StudentEntity.java
│       └── StudentRoomDao.java
└── res/layout/
    ├── activity_main.xml
    └── item_student.xml
```

---

## 4. Tugas: Perbandingan SQLite (`SQLiteOpenHelper`) vs Room

| Aspek | SQLite (`SQLiteOpenHelper`) | Room Persistence Library |
| :--- | :--- | :--- |
| **Boilerplate Kode** | Banyak; perlu menulis query `CREATE TABLE`, `ContentValues`, dan parsing `Cursor` secara manual. | Minimal; cukup anotasi `@Entity`, `@Dao`, `@Database`, dan `@Insert`/`@Query`/`@Update`/`@Delete`. |
| **Verifikasi Query** | Query SQL berbentuk `String` biasa, error baru terdeteksi saat runtime. | Query SQL diverifikasi pada saat **compile-time** oleh annotation processor. |
| **Mapping Objek** | Harus memetakan kolom `Cursor` ke objek Java secara manual (`getColumnIndexOrThrow`). | Otomatis memetakan baris tabel ke objek Java (`StudentEntity`). |
| **Keamanan Thread** | Mengizinkan query di main thread secara default (berisiko ANR jika data besar). | Melarang query di main thread secara default, mendorong eksekusi background (`ExecutorService`). |
| **Migrasi Skema** | Mengelola `onUpgrade()` dengan `DROP TABLE` atau `ALTER TABLE` manual. | Menyediakan mekanisme `Migration(oldVersion, newVersion)` yang terstruktur. |

---

## 5. Cara Build & Menjalankan

```bash
cd MODUL-7
./gradlew assembleDebug
```
