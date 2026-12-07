# Aplikasi Pengelolaan Antrean Klinik

Aplikasi desktop Java Swing sederhana untuk mencatat pasien dan antrean klinik
menggunakan MySQL dan JDBC.

## Persiapan database

1. Pastikan MySQL Server berjalan.
2. Jalankan `db_antrean_klinik.sql` melalui MySQL Workbench atau klien MySQL.
3. (Disarankan) Ganti password contoh di `db_user_antrean_klinik.sql`, lalu jalankan
   skrip tersebut sebagai user administrator MySQL.
   `CREATE USER IF NOT EXISTS` tidak mengubah password jika user sudah ada; untuk
   menggantinya, jalankan `ALTER USER 'klinik_app'@'%' IDENTIFIED BY 'password-baru';`.
4. Atur environment variable sebelum membuka IDE agar aplikasi menggunakan user
   database tersebut:
   - `DB_USERNAME=klinik_app`
   - `DB_PASSWORD` (password yang ditetapkan pada skrip user)
5. Jika konfigurasi alamat server berbeda, atur environment variable:
   - `DB_URL` (opsional; default URL sudah mengarah ke `db_antrean_klinik`)

Jika environment variable tidak diatur, aplikasi memakai URL dan kredensial default
yang tertulis di `DatabaseConnection.java`.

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
