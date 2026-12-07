-- Ganti GANTI_PASSWORD_KLINIK dengan password kuat sebelum menjalankan skrip.
-- Host '%' diperlukan jika aplikasi terhubung ke MySQL melalui jaringan.
-- Untuk penggunaan produksi, batasi host ke alamat IP komputer aplikasi.
CREATE USER IF NOT EXISTS 'klinik_app'@'%'
  IDENTIFIED BY 'GANTI_PASSWORD_KLINIK';

GRANT SELECT, INSERT, UPDATE
  ON db_antrean_klinik.*
  TO 'klinik_app'@'%';

FLUSH PRIVILEGES;
