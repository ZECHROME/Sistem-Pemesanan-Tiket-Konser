-- =====================================================================
-- Database  : tiket_konser
-- Proyek    : Sistem Pemesanan Tiket Konser (Kelompok 1)
-- Kompatibel: MySQL 8.0.16+ / MariaDB 10.2+ (XAMPP)
-- PERHATIAN : Script ini bisa dijalankan ulang. Semua tabel akan
--             di-drop lalu dibuat lagi (data lama hilang).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS tiket_konser
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tiket_konser;

-- Drop dari tabel anak ke tabel induk
DROP VIEW  IF EXISTS v_laporan;
DROP TABLE IF EXISTS detail_pemesanan;
DROP TABLE IF EXISTS pemesanan;
DROP TABLE IF EXISTS tiket;
DROP TABLE IF EXISTS konser;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS users;

-- ---------------------------------------------------------------------
-- 1. users : akun Admin dan Petugas
--    password berisi HASH (SHA-256 hex, 64 karakter), bukan plaintext
-- ---------------------------------------------------------------------
CREATE TABLE users (
  id_user   INT AUTO_INCREMENT PRIMARY KEY,
  username  VARCHAR(50)  NOT NULL UNIQUE,
  password  VARCHAR(255) NOT NULL,
  nama      VARCHAR(100) NOT NULL,
  role      ENUM('ADMIN','PETUGAS') NOT NULL DEFAULT 'PETUGAS'
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. pelanggan
-- ---------------------------------------------------------------------
CREATE TABLE pelanggan (
  id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
  nama         VARCHAR(100) NOT NULL,
  no_hp        VARCHAR(20)  NOT NULL UNIQUE,
  email        VARCHAR(100),
  membership   ENUM('MEMBER','NON_MEMBER') NOT NULL DEFAULT 'NON_MEMBER'
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. konser
-- ---------------------------------------------------------------------
CREATE TABLE konser (
  id_konser   INT AUTO_INCREMENT PRIMARY KEY,
  nama_konser VARCHAR(100) NOT NULL,
  artis       VARCHAR(100) NOT NULL,
  venue       VARCHAR(100) NOT NULL,
  tgl_konser  DATE         NOT NULL,
  harga_dasar INT          NOT NULL CHECK (harga_dasar > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 4. tiket : satu konser punya 3 kategori (REGULER, VIP, VVIP)
--    harga = harga final kategori (sudah termasuk markup)
-- ---------------------------------------------------------------------
CREATE TABLE tiket (
  id_tiket  INT AUTO_INCREMENT PRIMARY KEY,
  id_konser INT NOT NULL,
  jenis     ENUM('REGULER','VIP','VVIP') NOT NULL,
  harga     INT NOT NULL CHECK (harga > 0),
  stok      INT NOT NULL DEFAULT 0 CHECK (stok >= 0),
  CONSTRAINT uq_tiket_konser_jenis UNIQUE (id_konser, jenis),
  CONSTRAINT fk_tiket_konser FOREIGN KEY (id_konser)
    REFERENCES konser(id_konser) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5. pemesanan (MASTER)
-- ---------------------------------------------------------------------
CREATE TABLE pemesanan (
  id_pemesanan INT AUTO_INCREMENT PRIMARY KEY,
  tgl_pesan    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_pelanggan INT NOT NULL,
  id_user      INT NOT NULL,
  diskon       INT NOT NULL DEFAULT 0 CHECK (diskon >= 0),
  total_bayar  INT NOT NULL DEFAULT 0 CHECK (total_bayar >= 0),
  CONSTRAINT fk_pemesanan_pelanggan FOREIGN KEY (id_pelanggan)
    REFERENCES pelanggan(id_pelanggan),
  CONSTRAINT fk_pemesanan_user FOREIGN KEY (id_user)
    REFERENCES users(id_user),
  INDEX idx_pemesanan_tgl (tgl_pesan)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 6. detail_pemesanan (DETAIL)
--    harga_satuan = snapshot harga saat transaksi
-- ---------------------------------------------------------------------
CREATE TABLE detail_pemesanan (
  id_detail    INT AUTO_INCREMENT PRIMARY KEY,
  id_pemesanan INT NOT NULL,
  id_tiket     INT NOT NULL,
  jumlah       INT NOT NULL CHECK (jumlah > 0),
  harga_satuan INT NOT NULL CHECK (harga_satuan > 0),
  total_harga  INT NOT NULL CHECK (total_harga > 0),
  CONSTRAINT fk_detail_pemesanan FOREIGN KEY (id_pemesanan)
    REFERENCES pemesanan(id_pemesanan) ON DELETE CASCADE,
  CONSTRAINT fk_detail_tiket FOREIGN KEY (id_tiket)
    REFERENCES tiket(id_tiket)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- VIEW untuk menu Laporan (filter tanggal / nama / no HP dilakukan
-- lewat WHERE di DAO dengan PreparedStatement)
-- ---------------------------------------------------------------------
CREATE VIEW v_laporan AS
SELECT d.id_detail, d.id_pemesanan, d.id_tiket,
       p.tgl_pesan, k.nama_konser,
       c.nama, c.no_hp, c.email, c.membership,
       t.jenis, d.jumlah, d.harga_satuan, d.total_harga
FROM detail_pemesanan d
JOIN pemesanan p ON p.id_pemesanan = d.id_pemesanan
JOIN pelanggan c ON c.id_pelanggan = p.id_pelanggan
JOIN tiket     t ON t.id_tiket     = d.id_tiket
JOIN konser    k ON k.id_konser    = t.id_konser;

-- =====================================================================
-- DATA AWAL
-- =====================================================================

-- Akun login (hash SHA-256)
--   admin    / admin123
--   petugas1 / petugas123
INSERT INTO users (username, password, nama, role) VALUES
('admin',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator', 'ADMIN'),
('petugas1', '2dad904f71aa0dcf6ea1addaa084a5865ffe448e4d3f900668e1cc7e7b6153d7', 'Petugas Loket 1', 'PETUGAS');

INSERT INTO pelanggan (nama, no_hp, email, membership) VALUES
('Andi Pratama',   '081234567801', 'andi@gmail.com',  'MEMBER'),
('Siti Rahmawati', '081234567802', 'siti@gmail.com',  'NON_MEMBER'),
('Budi Santoso',   '081234567803', 'budi@gmail.com',  'NON_MEMBER'),
('Lambok Semok',   '081234567804', 'lambok@gmail.com','MEMBER');

-- Konser: 5 konser mendatang + 1 konser yang sudah lewat
-- (untuk menguji KonserKadaluarsaException)
INSERT INTO konser (nama_konser, artis, venue, tgl_konser, harga_dasar) VALUES
('NICOFEST 2027',    'Indie Band',  'Lapangan Renon',    '2027-01-15', 100000),
('LAMBOKFEST 2027',  'Indie Band',  'Monas',             '2027-01-22', 100000),
('JEROMEFEST 2027',  'Indie Band',  'Papua Art Centre',  '2027-02-15', 100000),
('MARBUNFEST 2027',  'Indie Band',  'Medan City',        '2027-02-22', 100000),
('GURNINGFEST 2027', 'Indie Band',  'Marbun Hall',       '2027-03-15', 100000),
('FESTFEST 2026',    'Indie Band',  'Manado Centre',     '2026-11-22', 100000);

-- Tiket: tiap konser punya 3 kategori
-- REGULER = 100000, VIP = 180000 (+80%), VVIP = 300000 (+200%)
INSERT INTO tiket (id_konser, jenis, harga, stok) VALUES
(1, 'REGULER', 100000, 100),
(1, 'VIP', 180000, 98),
(1, 'VVIP', 300000, 100),
(2, 'REGULER', 100000, 97),
(2, 'VIP', 180000, 100),
(2, 'VVIP', 300000, 100),
(3, 'REGULER', 100000, 100),
(3, 'VIP', 180000, 100),
(3, 'VVIP', 300000, 99),
(4, 'REGULER', 100000, 100),
(4, 'VIP', 180000, 100),
(4, 'VVIP', 300000, 100),
(5, 'REGULER', 100000, 100),
(5, 'VIP', 180000, 100),
(5, 'VVIP', 300000, 100),
(6, 'REGULER', 100000, 100),
(6, 'VIP', 180000, 100),
(6, 'VVIP', 300000, 100);

-- Contoh transaksi (diskon member 5%)
-- id_tiket: konser n punya tiket 3n-2 (REGULER), 3n-1 (VIP), 3n (VVIP)
INSERT INTO pemesanan (tgl_pesan, id_pelanggan, id_user, diskon, total_bayar) VALUES
('2026-11-20 10:00:00', 1, 2, 18000, 342000),
('2026-11-25 14:30:00', 2, 2, 0, 300000),
('2026-12-01 09:15:00', 4, 2, 15000, 285000);

INSERT INTO detail_pemesanan (id_pemesanan, id_tiket, jumlah, harga_satuan, total_harga) VALUES
(1, 2, 2, 180000, 360000),
(2, 4, 3, 100000, 300000),
(3, 9, 1, 300000, 300000);
