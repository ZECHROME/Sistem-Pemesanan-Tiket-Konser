-- =====================================================
-- File 02: Data awal
-- =====================================================
USE db_tiket_konser;
 
-- Admin bawaan: username "admin", password "admin123"
-- hash = SHA-256(salt + password), sama dengan PasswordUtil.java
INSERT INTO users (username, salt, password_hash, role) VALUES
('admin', 'a1b2c3d4e5f60718293a4b5c6d7e8f90',
  SHA2(CONCAT('a1b2c3d4e5f60718293a4b5c6d7e8f90', 'admin123'), 256), 'ADMIN');
 
-- Member (diskon Rp 50.000 per transaksi)
INSERT INTO member (no_hp, nama) VALUES
('0812456789',   'LAMBOK'),
('081234567801', 'Andi Pratama');
 
-- Konser (sesuai mockup halaman Data Konser)
INSERT INTO konser (id_konser, nama_konser, artis, tanggal, venue, harga_dasar) VALUES
(1, 'NICOFEST 2026',     'Nico Band',   '2026-11-15', 'Lapangan Renon',   100000),
(2, 'LAMBOKFEST 2026',   'Indie Band',  '2026-11-22', 'Monas',            100000),
(3, 'JEROMEFEST 2026',   'Jerome',      '2026-11-15', 'Papua Art Centre', 100000),
(4, 'MARBUNFEST 2026',   'Marbun Crew', '2026-11-22', 'Medan City',       100000),
(5, 'GURNINGFEST 2026',  'Gurning',     '2026-11-15', 'Marbun Hall',      100000),
(6, 'FESTFEST 2026',     'Indie Band',  '2026-11-22', 'Manado Centre',    100000);
 
-- Tiket: REGULER = 1x, VIP = 2x, VVIP = 3x harga dasar
INSERT INTO tiket (id_konser, jenis, harga, stok)
SELECT id_konser, 'REGULER', harga_dasar * 1, IF(MOD(id_konser,2)=1, 100, 80) FROM konser;
INSERT INTO tiket (id_konser, jenis, harga, stok)
SELECT id_konser, 'VIP',     harga_dasar * 2, 100 FROM konser;
INSERT INTO tiket (id_konser, jenis, harga, stok)
SELECT id_konser, 'VVIP',    harga_dasar * 3, 100 FROM konser;
