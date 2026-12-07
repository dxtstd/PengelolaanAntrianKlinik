CREATE DATABASE IF NOT EXISTS db_antrean_klinik
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_antrean_klinik;

CREATE TABLE IF NOT EXISTS petugas (
  id_petugas INT AUTO_INCREMENT PRIMARY KEY,
  nama_petugas VARCHAR(50) NOT NULL,
  username VARCHAR(30) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS pasien (
  id_pasien INT AUTO_INCREMENT PRIMARY KEY,
  nama_pasien VARCHAR(50) NOT NULL,
  umur INT NOT NULL,
  jenis_kelamin VARCHAR(20) NOT NULL,
  no_telepon VARCHAR(20) NOT NULL,
  alamat VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS poli (
  id_poli INT AUTO_INCREMENT PRIMARY KEY,
  nama_poli VARCHAR(50) NOT NULL,
  lokasi VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS dokter (
  id_dokter INT AUTO_INCREMENT PRIMARY KEY,
  id_poli INT NOT NULL,
  nama_dokter VARCHAR(50) NOT NULL,
  spesialisasi VARCHAR(50) NOT NULL,
  CONSTRAINT fk_dokter_poli
    FOREIGN KEY (id_poli) REFERENCES poli (id_poli)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS antrean (
  id_antrean INT AUTO_INCREMENT PRIMARY KEY,
  id_pasien INT NOT NULL,
  id_dokter INT NOT NULL,
  id_petugas INT NOT NULL,
  nomor_antrean INT NOT NULL,
  tanggal_antrean DATE NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'Menunggu',
  CONSTRAINT fk_antrean_pasien
    FOREIGN KEY (id_pasien) REFERENCES pasien (id_pasien)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT fk_antrean_dokter
    FOREIGN KEY (id_dokter) REFERENCES dokter (id_dokter)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT fk_antrean_petugas
    FOREIGN KEY (id_petugas) REFERENCES petugas (id_petugas)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  INDEX idx_antrean_tanggal_dokter (tanggal_antrean, id_dokter),
  INDEX idx_antrean_tanggal_status (tanggal_antrean, status)
);

INSERT INTO petugas (nama_petugas, username, password)
VALUES ('Administrator Klinik', 'admin', SHA2('admin123', 256))
ON DUPLICATE KEY UPDATE nama_petugas = VALUES(nama_petugas);

INSERT INTO poli (nama_poli, lokasi)
SELECT 'Poli Umum', 'Lantai 1'
WHERE NOT EXISTS (
  SELECT 1 FROM poli WHERE nama_poli = 'Poli Umum'
);

INSERT INTO poli (nama_poli, lokasi)
SELECT 'Poli Gigi', 'Lantai 1'
WHERE NOT EXISTS (
  SELECT 1 FROM poli WHERE nama_poli = 'Poli Gigi'
);

INSERT INTO poli (nama_poli, lokasi)
SELECT 'Poli Anak', 'Lantai 2'
WHERE NOT EXISTS (
  SELECT 1 FROM poli WHERE nama_poli = 'Poli Anak'
);

INSERT INTO dokter (id_poli, nama_dokter, spesialisasi)
SELECT p.id_poli, 'Dr. Andi Pratama', 'Dokter Umum'
FROM poli p
WHERE p.nama_poli = 'Poli Umum'
  AND NOT EXISTS (
    SELECT 1 FROM dokter d WHERE d.nama_dokter = 'Dr. Andi Pratama'
  );

INSERT INTO dokter (id_poli, nama_dokter, spesialisasi)
SELECT p.id_poli, 'Drg. Siti Rahma', 'Dokter Gigi'
FROM poli p
WHERE p.nama_poli = 'Poli Gigi'
  AND NOT EXISTS (
    SELECT 1 FROM dokter d WHERE d.nama_dokter = 'Drg. Siti Rahma'
  );

INSERT INTO dokter (id_poli, nama_dokter, spesialisasi)
SELECT p.id_poli, 'Dr. Budi Santoso', 'Dokter Anak'
FROM poli p
WHERE p.nama_poli = 'Poli Anak'
  AND NOT EXISTS (
    SELECT 1 FROM dokter d WHERE d.nama_dokter = 'Dr. Budi Santoso'
  );
