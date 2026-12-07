# Aplikasi Pengelolaan Antrean Klinik

Aplikasi desktop Java Swing sederhana untuk mencatat pasien dan antrean klinik
menggunakan MySQL dan JDBC.

## Persiapan database

1. Pastikan MySQL Server berjalan.
2. Jalankan file `db_antrean_klinik.sql` melalui MySQL Workbench atau klien MySQL.
3. Secara default aplikasi memakai URL `jdbc:mysql://localhost:3306/db_antrean_klinik`,
   username `root`, dan password kosong.
4. Jika konfigurasi MySQL berbeda, atur environment variable sebelum membuka IDE:
   - `DB_URL` (opsional; default URL sudah mengarah ke `db_antrean_klinik`)
   - `DB_USERNAME`
   - `DB_PASSWORD`

Data login awal:

- Username: `admin`
- Password: `admin123`

## Menjalankan aplikasi

1. Buka folder project sebagai project Maven di IDE.
2. Tunggu Maven mengunduh dependency MySQL Connector/J.
3. Jalankan class `com.klinik.Main`.

Untuk memeriksa kompilasi dan membuat JAR:

```text
mvn clean package
```

## Fitur

- Login petugas dan logout.
- Pendaftaran pasien baru serta pembuatan nomor antrean otomatis per tanggal dan poli.
- Melihat antrean hari ini dan mengubah status menjadi Dipanggil atau Selesai.
- Pratinjau dan cetak bukti antrean menggunakan `JEditorPane`.
- Filter laporan antrean selesai berdasarkan tanggal dan poli, lalu cetak dengan `JTable`.
