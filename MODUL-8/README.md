# MODUL 8 — Campus Connect (Web Service Android)

Aplikasi **Web Service Android** untuk mengelola data mahasiswa, menggunakan **Java + XML View**, Retrofit + Gson, serta REST API **Node.js + Express**. Tampilan Material 3 memakai warna teal/navy, kartu mahasiswa, inisial profil, dialog form, dan tema terang/gelap.

- **Package:** `com.example.modul_8`
- **Bahasa:** Java (kompatibilitas Java 11) & JavaScript (Node.js 18+)
- **Antarmuka:** XML View, Material Components (Material 3), dan `RecyclerView`
- **Networking:** Retrofit 2 + Gson Converter
- **Android minimum:** API 24 (Android 7.0)
- **Compile SDK / Target SDK:** 37
- **Backend:** Node.js + Express dengan penyimpanan file JSON (`node-api/data/students.json`)

---

## 1. Kesesuaian Modul

- Praktik: GET dan POST `/api/data` melalui Retrofit asynchronous.
- Latihan: objek mahasiswa berisi `id`, `name`, `nim`, `prodi`, `age`; dilengkapi PUT dan DELETE.
- Tugas: data disimpan permanen pada file JSON di **server**, bukan hanya RAM atau database lokal Android.
- Contoh Kotlin di materi diadaptasi ke Java dengan pola Activity, model, adapter, `findViewById`, dan callback.

## 2. Menjalankan Server

Memerlukan Node.js 18 atau lebih baru.

```bash
cd MODUL-8/node-api
npm ci
npm start
```

Server berjalan pada port 3000 dan mendengarkan jaringan lokal. Data awal kosong. File `data/students.json` dibaca saat startup; setiap perubahan ditulis ke file sementara lalu diganti secara atomik. Jangan jalankan beberapa proses server pada file yang sama. Penyimpanan sinkron ini ditujukan untuk data praktikum kecil.

```bash
curl http://localhost:3000/api/data
curl -X POST http://localhost:3000/api/data \
  -H 'Content-Type: application/json' \
  -d '{"name":"Falah","nim":"2305101120","prodi":"Teknik Informatika","age":21}'
```

GET mengembalikan `{ "message": "...", "data": [] }`. POST, PUT, dan DELETE mengembalikan daftar terbaru dengan bentuk respons yang sama. POST sukses memakai status 201, GET/PUT/DELETE 200, validasi 400, ID tidak ditemukan 404, dan kegagalan penyimpanan 500.

- `GET /api/data`: daftar mahasiswa.
- `POST /api/data`: tambah mahasiswa.
- `PUT /api/data/:id`: ubah semua atribut mahasiswa, selain ID.
- `DELETE /api/data/:id`: hapus mahasiswa.

Nama dan prodi wajib diisi, maksimal 100 karakter. NIM unik berupa teks 5–20 digit (nol awal dipertahankan); usia bilangan bulat 1–120. ID UUID dibuat server.

## 3. Menjalankan Android

Buka folder `MODUL-8` di Android Studio dan lakukan Gradle Sync. Konfigurasi dasar proyek dipertahankan: Java 11, minimum API 24, compile/target API 37.

Alamat server berada di `app/src/main/java/com/example/modul_8/network/ApiClient.java`:

- Android Emulator: `http://10.0.2.2:3000/`.
- HP fisik melalui Wi-Fi: default saat ini `http://192.168.1.11:3000/`. HP dan komputer harus satu jaringan. Jika IP komputer berubah, sesuaikan base URL.
- HP melalui USB: jalankan `adb reverse tcp:3000 tcp:3000`, lalu gunakan `http://127.0.0.1:3000/`.

Base URL harus diakhiri `/`. Setelah mengubah alamat, build dan jalankan ulang aplikasi. HTTP lokal hanya diizinkan pada build debug; build release perlu server HTTPS. API ini untuk praktikum jaringan lokal dan belum menggunakan autentikasi.

```bash
cd MODUL-8
./gradlew assembleDebug lintDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## 4. Alur dan Struktur

Halaman utama otomatis mengambil data. **Ambil data** memuat ulang daftar; **Tambah mahasiswa** membuka form. **Edit** membuka form dengan data sebelumnya; **Hapus** meminta konfirmasi. Daftar diperbarui dari respons server setelah mutasi berhasil. Form tetap terbuka ketika gagal; draft dipulihkan saat rotasi. Request dibatalkan ketika Activity dihancurkan, tetapi pembatalan tidak menjamin server membatalkan perubahan yang sudah diterima. Ambil data kembali sebelum mengulangi kiriman yang statusnya tidak pasti.

```text
app/src/main/java/com/example/modul_8/
├── MainActivity.java          # Form, validasi, callback, dan status UI
├── adapter/StudentAdapter.java
├── model/
│   ├── Student.java
│   ├── StudentRequest.java
│   └── ApiResponse.java
└── network/
    ├── ApiClient.java         # Base URL dan timeout
    └── ApiService.java        # Deklarasi GET/POST/PUT/DELETE
app/src/main/res/layout/
├── activity_main.xml
├── item_student.xml
└── dialog_student.xml
node-api/
├── server.js
├── server.test.js
└── data/students.json
```

## 5. Pengujian

```bash
cd MODUL-8/node-api
npm test
```

Tes menggunakan direktori sementara, terpisah dari data pengguna: tambah/baca/ubah/hapus, validasi input, NIM duplikat, ID tidak ditemukan, persistensi sesudah server dibuat ulang, serta kegagalan tulis tanpa kehilangan data RAM/file.

Pemeriksaan manual:

1. Tambahkan mahasiswa dan periksa informasi pada kartu.
2. Coba input kosong, usia tidak valid, serta NIM duplikat.
3. Edit data, lalu periksa hasil setelah Ambil data.
4. Batalkan dan konfirmasikan penghapusan.
5. Restart server; periksa data tetap tersedia.
6. Matikan server; periksa pesan gagal dan draft form tetap ada.
7. Periksa tema gelap, layar kecil, keyboard, dan rotasi saat mengisi form.

Referensi: [materi Retrofit](https://square.github.io/retrofit/) dan [routing Express](https://expressjs.com/en/guide/routing.html), disesuaikan dengan lampiran MODUL 8.

## 6. Tampilan Aplikasi

Screenshot berikut berasal dari folder [`../screanshoot/`](../screanshoot/) dengan awalan `MODUL_8`.

### 6.1 Dashboard — Tampilan Utama

<p>
  <img src="../screanshoot/MODUL_8-dashboard.jpeg" alt="Tampilan utama Campus Connect dengan daftar mahasiswa" width="280">
</p>

Halaman utama menampilkan status koneksi ke server, tombol **Ambil data** dan **Tambah mahasiswa**, serta daftar mahasiswa pada `RecyclerView` lengkap dengan inisial profil, nama, NIM, prodi, usia, dan tombol aksi **Edit** serta **Hapus**.

### 6.2 Ambil Data — Read (`GET /api/data`)

<p>
  <img src="../screanshoot/MODUL_8-ambilData.jpeg" alt="Mengambil data mahasiswa terbaru dari server" width="280">
</p>

Menekan tombol **Ambil data** akan memuat ulang daftar mahasiswa terbaru dari REST API server.

### 6.3 Tambah Mahasiswa — Create (`POST /api/data`)

<p>
  <img src="../screanshoot/MODUL_8-create.jpeg" alt="Dialog form tambah mahasiswa" width="280">
</p>

Menekan tombol **Tambah mahasiswa** membuka dialog form dengan empat kolom input (Nama, NIM, Prodi, dan Usia) untuk dikirim ke server.

### 6.4 Edit Mahasiswa — Update (`PUT /api/data/:id`)

<p>
  <img src="../screanshoot/MODUL_8-edit.jpeg" alt="Dialog form edit data mahasiswa" width="280">
</p>

Menekan tombol **Edit** pada kartu mahasiswa membuka dialog form yang sudah terisi data sebelumnya untuk diperbarui ke server.

### 6.5 Hapus Mahasiswa — Delete (`DELETE /api/data/:id`)

<p>
  <img src="../screanshoot/MODUL_8-delete.jpeg" alt="Dialog konfirmasi hapus mahasiswa" width="280">
</p>

Menekan tombol **Hapus** akan menampilkan dialog konfirmasi sebelum data mahasiswa dihapus dari server.

---

## 7. Hasil Verifikasi

- `assembleDebug` berhasil; `lintDebug`: 0 error, 4 peringatan ketersediaan versi lebih baru.
- `npm test` lulus untuk CRUD, validasi, persistensi, dan kegagalan penulisan.
- Pengujian UI emulator: mengambil data dari API, mengirim mahasiswa, mengubah usia 21 menjadi 22 dengan ID tetap sama, membatalkan hapus, dan mengonfirmasi hapus.
- Tampilan terang, gelap, form, dan dialog hapus diperiksa secara visual.

Koneksi pada HP fisik juga sudah diverifikasi melalui Wi-Fi ke `http://192.168.1.11:3000/`; aplikasi menampilkan **Terhubung • data terbaru**. API perlu tetap berjalan ketika aplikasi digunakan.
