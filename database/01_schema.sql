-- =====================================================
-- JMK48 - Sistem Pemesanan Tiket Konser
-- File 01: Skema database (MySQL 8.x)
-- =====================================================
DROP DATABASE IF EXISTS db_tiket_konser;
CREATE DATABASE db_tiket_konser
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE db_tiket_konser;
 
-- Akun aplikasi (ADMIN mengelola konser, USER memesan tiket)
CREATE TABLE users (
    id_user        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(30) NOT NULL UNIQUE,
    salt           CHAR(32)    NOT NULL,
    password_hash  CHAR(64)    NOT NULL,
    role           ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER',
    created_at     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
 
-- Daftar member: pemesan dengan No. HP terdaftar mendapat diskon
CREATE TABLE member (
    id_member  INT AUTO_INCREMENT PRIMARY KEY,
    no_hp      VARCHAR(15)  NOT NULL UNIQUE,
    nama       VARCHAR(100) NOT NULL
) ENGINE=InnoDB;
 
CREATE TABLE konser (
    id_konser    INT AUTO_INCREMENT PRIMARY KEY,
    nama_konser  VARCHAR(100) NOT NULL,
    artis        VARCHAR(100) NOT NULL DEFAULT 'Indie Band',
    tanggal      DATE         NOT NULL,
    venue        VARCHAR(100) NOT NULL,
    harga_dasar  INT          NOT NULL,
    CONSTRAINT ck_konser_harga CHECK (harga_dasar > 0)
) ENGINE=InnoDB;
 
-- Satu konser punya 3 jenis tiket (REGULER, VIP, VVIP)
CREATE TABLE tiket (
    id_tiket   INT AUTO_INCREMENT PRIMARY KEY,
    id_konser  INT NOT NULL,
    jenis      ENUM('REGULER','VIP','VVIP') NOT NULL,
    harga      INT NOT NULL,
    stok       INT NOT NULL,
    CONSTRAINT uq_tiket UNIQUE (id_konser, jenis),
    CONSTRAINT ck_tiket_stok CHECK (stok >= 0),
    CONSTRAINT fk_tiket_konser FOREIGN KEY (id_konser)
        REFERENCES konser (id_konser) ON DELETE CASCADE
) ENGINE=InnoDB;
 
CREATE TABLE pemesanan (
    id_pemesanan  INT AUTO_INCREMENT PRIMARY KEY,
    id_user       INT          NOT NULL,
    nama          VARCHAR(100) NOT NULL,
    no_hp         VARCHAR(15)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    is_member     TINYINT(1)   NOT NULL DEFAULT 0,
    diskon        INT          NOT NULL DEFAULT 0,
    total_bayar   INT          NOT NULL,
    tgl_pesan     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pemesanan_user FOREIGN KEY (id_user)
        REFERENCES users (id_user)
) ENGINE=InnoDB;
 
CREATE TABLE detail_pemesanan (
    id_detail     INT AUTO_INCREMENT PRIMARY KEY,
    id_pemesanan  INT NOT NULL,
    id_tiket      INT NOT NULL,
    jumlah        INT NOT NULL,
    harga_satuan  INT NOT NULL,
    subtotal      INT NOT NULL,
    CONSTRAINT ck_detail_jumlah CHECK (jumlah > 0),
    CONSTRAINT fk_detail_pemesanan FOREIGN KEY (id_pemesanan)
        REFERENCES pemesanan (id_pemesanan) ON DELETE CASCADE,
    CONSTRAINT fk_detail_tiket FOREIGN KEY (id_tiket)
        REFERENCES tiket (id_tiket) ON DELETE RESTRICT
) ENGINE=InnoDB;
 
CREATE INDEX idx_pemesanan_tgl ON pemesanan (tgl_pesan);
 
-- View untuk tab Laporan (1 baris = 1 detail pemesanan)
CREATE OR REPLACE VIEW v_laporan AS
SELECT d.id_detail,
       p.id_pemesanan,
       t.id_tiket,
       p.id_user,
       k.nama_konser,
       p.nama,
       p.no_hp,
       p.email,
       d.jumlah,
       t.jenis,
       p.is_member,
       d.harga_satuan,
       (d.subtotal - p.diskon) AS total_harga,
       p.tgl_pesan
FROM detail_pemesanan d
JOIN pemesanan p ON p.id_pemesanan = d.id_pemesanan
JOIN tiket     t ON t.id_tiket     = d.id_tiket
JOIN konser    k ON k.id_konser    = t.id_konser;

