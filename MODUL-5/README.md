# Warnain – Modul 5 (Intent Android)

Aplikasi kalkulator kebutuhan cat dinding menggunakan **Java dan XML View**. Package tetap `com.example.modul_5`. Dibangun di atas template MODUL-5 dengan Material Components yang sudah tersedia.

## 1. Tentang Project

**Warnain** dibuat untuk praktikum Modul 5 tentang penggunaan Intent pada Android. Aplikasi membantu memperkirakan kebutuhan cat dan jumlah kaleng berdasarkan ukuran ruangan serta spesifikasi produk.

- **Bahasa:** Java dengan kompatibilitas Java 11.
- **Antarmuka:** XML View dan Material Components.
- **Package:** `com.example.modul_5`.
- **Android minimum:** API 24 (Android 7.0).
- **Compile SDK / Target SDK:** 37.
- **Tema:** terang dan gelap mengikuti pengaturan sistem.

Activity dan layout memakai pola penamaan seperti contoh praktikum: `MainActivity.java` dengan `activity_main.xml`, serta `PaintCalculatorActivity.java` dengan `activity_paint_calculator.xml`.

## 2. Tampilan Aplikasi

Screenshot berikut diambil dari folder [`../screanshoot/`](../screanshoot/). Nama file sumber menggunakan awalan **`MOCUL_5`**. Gambar menampilkan aplikasi dalam tema gelap.

### 2.1 Halaman utama

<p>
  <img src="../screanshoot/MOCUL_5-dashboard.jpeg" alt="Dashboard Warnain dengan header gradien, tombol kalkulator, contoh kebutuhan cat, dan panduan tiga langkah" width="300">
</p>

Halaman utama menampilkan judul **Ruang baru. Warna baru.**, tombol **Hitung Kebutuhan Cat**, tombol **Baca Tips Mengecat**, kartu contoh perhitungan, dan panduan penggunaan. Desain menggunakan tipografi, warna, dan kartu tanpa gambar atau ikon dekoratif.

### 2.2 Form dan hasil kalkulator

<p>
  <img src="../screanshoot/MOCUL_5-calculator-1.jpeg" alt="Form kalkulator kebutuhan cat sebelum pengguna mengisi ukuran ruangan" width="300">
  <img src="../screanshoot/MOCUL_5-calculator-2.jpeg" alt="Hasil perhitungan kebutuhan 51,3 liter cat dan 21 kaleng ukuran 2,5 liter" width="300">
</p>

Gambar pertama menunjukkan form awal dengan contoh nilai **2 lapisan**, **10 m²/liter**, dan **2,5 liter/kaleng**. Gambar kedua menunjukkan hasil untuk ruangan panjang **10 m**, lebar **15 m**, tinggi **3,5 m**, luas bukaan **4 m²**, dan **3 lapisan**: kebutuhan **51,3 liter** atau **21 kaleng berukuran 2,5 liter**.

### 2.3 Membuka browser

<p>
  <img src="../screanshoot/MOCUL_5-tombolKeBrowser.jpeg" alt="Browser membuka artikel wikiHow tentang cara mengecat ruangan" width="300">
</p>

Tombol **Baca Tips Mengecat** membuka artikel di browser melalui implicit intent. Halaman web ditampilkan oleh browser, bukan di dalam aplikasi Warnain.

## 3. Fitur

- Halaman utama tanpa gambar atau ikon: tipografi besar, header gradien, kartu contoh perhitungan, dan panduan tiga langkah.
- Kalkulator empat dinding ruangan persegi panjang, tanpa plafon.
- Input panjang, lebar, tinggi (meter), dan total luas pintu/jendela (m², opsional).
- Jumlah lapisan, daya sebar per lapisan, serta ukuran kaleng mengikuti produk.
- Hasil luas bersih, estimasi liter, dan jumlah kaleng yang dibulatkan ke atas.
- Validasi kolom kosong, angka, nilai positif, jumlah lapisan bulat, dan luas bukaan.
- Reset, dukungan tema terang/gelap, serta pemulihan input dan hasil saat rotasi.
- Hasil lama otomatis dihapus saat input berubah.

Nilai awal 2 lapisan, 10 m²/liter, dan 2,5 liter/kaleng hanya contoh, bukan spesifikasi semua cat. Estimasi belum memasukkan cadangan, kondisi permukaan, atau pemborosan.

## 4. Alur Aplikasi dan Intent

```text
MainActivity (halaman utama)
├── Hitung Kebutuhan Cat → PaintCalculatorActivity
│   ├── Isi data → Hitung Kebutuhan → Tampilkan hasil
│   ├── Reset → Kosongkan ukuran dan pulihkan nilai awal
│   └── Kembali → MainActivity
└── Baca Tips Mengecat → Browser
```

### 4.1 Explicit intent

Tombol **Hitung Kebutuhan Cat** menentukan `PaintCalculatorActivity` secara langsung sebagai activity tujuan.

```java
// Explicit intent: nama activity tujuan ditentukan.
Intent intent = new Intent(MainActivity.this, PaintCalculatorActivity.class);
startActivity(intent);
```

### 4.2 Implicit intent

Tombol **Baca Tips Mengecat** menggunakan `ACTION_VIEW` dan URL artikel:

```java
// Implicit intent: sistem memilih aplikasi untuk membuka URL.
Intent intent = new Intent(Intent.ACTION_VIEW,
        Uri.parse("https://www.wikihow.com/Paint-a-Room"));
startActivity(intent);
```

Implementasi menangkap `ActivityNotFoundException` jika tidak ada aplikasi pembuka URL. Tidak memerlukan permission INTERNET karena halaman dimuat oleh browser. Activity kalkulator didaftarkan di manifest dengan `exported="false"`.

## 5. Rumus dan Contoh Perhitungan

```text
Luas dinding = 2 × (panjang + lebar) × tinggi
Luas bersih = luas dinding − luas pintu/jendela
Kebutuhan liter = luas bersih × jumlah lapisan / daya sebar
Jumlah kaleng = ceil(luas bersih × lapisan / (daya sebar × ukuran kaleng))
```

Contoh: ruangan 4 × 3 m, tinggi 3 m, bukaan 6 m², 2 lapisan, daya sebar 10 m²/liter, kaleng 2,5 liter → luas dinding 42 m², luas bersih 36 m², kebutuhan 7,2 liter, pembelian 3 kaleng.

`BigDecimal` menjaga ketepatan desimal pada batas pembulatan kaleng. Tampilan angka menggunakan format Indonesia, maksimal empat angka desimal; jumlah kaleng dihitung dari nilai asli.

### Contoh pada screenshot hasil

```text
Luas dinding = 2 × (10 + 15) × 3,5 = 175 m²
Luas bersih  = 175 − 4 = 171 m²
Kebutuhan   = (171 × 3) / 10 = 51,3 liter
Kaleng      = ceil(51,3 / 2,5) = ceil(20,52) = 21 kaleng
```

Luas pintu/jendela yang dikosongkan dianggap **0 m²**. Semua ukuran dan spesifikasi wajib bernilai positif, jumlah lapisan harus bulat, dan luas bukaan harus lebih kecil dari luas dinding.

## 6. Struktur File

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/modul_5/
│   ├── MainActivity.java              # Halaman utama dan kedua jenis intent
│   ├── PaintCalculatorActivity.java   # Form, validasi, hasil, dan state
│   └── PaintCalculator.java           # Rumus yang dapat diuji tanpa Android
└── res/
    ├── layout/activity_main.xml
    ├── layout/activity_paint_calculator.xml
    ├── drawable/bg_header.xml
    ├── drawable/bg_card.xml
    ├── drawable/bg_home_surface.xml
    ├── drawable/bg_home_badge.xml
    ├── values/strings.xml
    ├── values/colors.xml
    ├── values/styles.xml
    ├── values/themes.xml
    └── values-night/                  # Warna tema gelap
```

Pola activity mengikuti contoh praktikum: deklarasi view, `onCreate`, `setContentView`, `findViewById`, dan `new View.OnClickListener()`. Teks dan gaya dipisahkan ke resource seperti modul sebelumnya.

## 7. Penjelasan Kode

### `MainActivity.java`

`onCreate()` memuat `activity_main.xml`, menghubungkan tombol menggunakan `findViewById`, dan memasang `new View.OnClickListener()`. Tombol kalkulator menjalankan explicit intent, sedangkan tombol tips menjalankan implicit intent. Metode `applyInsets()` menyediakan ruang untuk status bar, navigation bar, dan keyboard; metode ini juga digunakan oleh activity kalkulator.

### `PaintCalculatorActivity.java`

- `calculatePaint()` membaca input, memvalidasi jumlah lapisan dan luas bukaan, memanggil rumus, lalu menampilkan hasil.
- `readNumber()` memeriksa input angka dan menerima pemisah desimal titik atau koma.
- `showError()` menampilkan pesan pada `TextInputLayout` dan memfokuskan kolom yang bermasalah.
- `clearErrors()` dan `clearResult()` membersihkan pesan validasi serta hasil.
- `TextWatcher` menghapus hasil lama ketika pengguna mengubah input.
- `onSaveInstanceState()` menyimpan status hasil; `onRestoreInstanceState()` menghitung kembali setelah nilai input dipulihkan.
- `onSupportNavigateUp()` memanggil `finish()` untuk kembali ke halaman utama.

### `PaintCalculator.java`

Kelas rumus menggunakan `BigDecimal` dan dipisahkan dari activity agar dapat diuji tanpa perangkat Android. Metode `wallArea()` menghitung luas dinding, `liters()` menghitung kebutuhan cat, dan `cans()` menggunakan `RoundingMode.CEILING` untuk membulatkan jumlah kaleng ke atas.

### Layout dan resource

`activity_main.xml` mengatur dashboard, sedangkan `activity_paint_calculator.xml` mengatur toolbar, form, tombol, dan kartu hasil. `strings.xml` menyimpan teks aplikasi dan nilai awal. `colors.xml`, `styles.xml`, dan `themes.xml` mengatur tampilan; resource `values-night` menyediakan warna untuk tema gelap. Drawable latar membentuk gradien dan kartu bersudut membulat.

## 8. Menjalankan Project

Buka folder **MODUL-5** di Android Studio, sinkronkan Gradle, lalu jalankan pada emulator/perangkat minimal API 24. Gunakan SDK dan versi Gradle sesuai konfigurasi proyek yang sudah ada.

Dari terminal di folder `MODUL-5`:

```bash
./gradlew assembleDebug
```

Pada Windows gunakan `gradlew.bat assembleDebug`. APK debug akan dibuat di `app/build/outputs/apk/debug/app-debug.apk`.

## 9. Pengujian

Jalankan unit test dan pemeriksaan lint:

```bash
./gradlew testDebugUnitTest lintDebug
```

Unit test `PaintCalculatorTest` memeriksa contoh ruangan, batas pas dua kaleng, kebutuhan sedikit di atas batas, dan kebutuhan kecil positif.

Uji manual pada perangkat:

1. Buka kalkulator dari halaman utama, lalu gunakan tombol kembali.
2. Coba contoh ruangan di atas dan periksa hasil 7,2 liter / 3 kaleng.
3. Coba kolom kosong, nol, dan luas bukaan yang menyamai/melebihi luas dinding.
4. Ubah input setelah menghitung; hasil lama harus hilang.
5. Putar layar setelah menghitung; input dan hasil harus kembali.
6. Tekan Reset, lalu periksa nilai awal.
7. Coba tema gelap, layar kecil, dan keyboard terbuka.
8. Tekan Baca Tips Mengecat dan periksa browser terbuka.
