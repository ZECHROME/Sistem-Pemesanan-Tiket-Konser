-- Database Sistem Pemesanan Tiket Konser (MySQL / MariaDB)
CREATE DATABASE IF NOT EXISTS tiket_konser;
USE tiket_konser;

DROP TABLE IF EXISTS detail_pemesanan;
DROP TABLE IF EXISTS pemesanan;
DROP TABLE IF EXISTS tiket;
DROP TABLE IF EXISTS konser;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    nama VARCHAR(60) NOT NULL,
    role VARCHAR(10) NOT NULL
);

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(60) NOT NULL,
    no_hp VARCHAR(15) NOT NULL,
    email VARCHAR(60),
    membership VARCHAR(15) NOT NULL
);

CREATE TABLE konser (
    id_konser INT AUTO_INCREMENT PRIMARY KEY,
    nama_konser VARCHAR(80) NOT NULL,
    artis VARCHAR(60) NOT NULL,
    venue VARCHAR(80) NOT NULL,
    tgl_konser DATE NOT NULL
);

CREATE TABLE tiket (
    id_tiket INT AUTO_INCREMENT PRIMARY KEY,
    id_konser INT NOT NULL,
    jenis VARCHAR(10) NOT NULL,
    harga INT NOT NULL,
    stok INT NOT NULL,
    FOREIGN KEY (id_konser) REFERENCES konser(id_konser)
);

CREATE TABLE pemesanan (
    id_pemesanan INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    id_pelanggan INT NOT NULL,
    tgl_pesan DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_bayar INT NOT NULL,
    FOREIGN KEY (id_user) REFERENCES users(id_user),
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
);

CREATE TABLE detail_pemesanan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_pemesanan INT NOT NULL,
    id_tiket INT NOT NULL,
    jumlah INT NOT NULL,
    harga_satuan INT NOT NULL,
    subtotal INT NOT NULL,
    FOREIGN KEY (id_pemesanan) REFERENCES pemesanan(id_pemesanan),
    FOREIGN KEY (id_tiket) REFERENCES tiket(id_tiket)
);

-- Data users (10)
INSERT INTO users (username, password, nama, role) VALUES
('admin','admin','Administrator','ADMIN'),
('petugas','petugas','Petugas Loket','PETUGAS'),
('wayan','wayan123','Wayan Sudarma','PETUGAS'),
('nyoman','nyoman123','Nyoman Dewi','PETUGAS'),
('ketut','ketut123','Ketut Arya','PETUGAS'),
('putu','putu123','Putu Mahendra','PETUGAS'),
('gede','gede123','Gede Pratama','PETUGAS'),
('luh','luh123','Luh Sari','PETUGAS'),
('agus','agus123','Agus Wijaya','PETUGAS'),
('rina','rina123','Rina Kartika','PETUGAS');

-- Data pelanggan (10)
INSERT INTO pelanggan (nama, no_hp, email, membership) VALUES
('Made Wirawan','081234567890','made@mail.com','MEMBER'),
('Ayu Lestari','082345678901','ayu@mail.com','NON-MEMBER'),
('Komang Putra','083456789012','komang@mail.com','MEMBER'),
('Dewi Anggraini','081111222333','dewi@mail.com','NON-MEMBER'),
('Bagus Saputra','081222333444','bagus@mail.com','MEMBER'),
('Sinta Maharani','081333444555','sinta@mail.com','NON-MEMBER'),
('Rizky Firmansyah','081444555666','rizky@mail.com','MEMBER'),
('Intan Permata','081555666777','intan@mail.com','NON-MEMBER'),
('Eka Prasetya','081666777888','eka@mail.com','MEMBER'),
('Tiara Wulandari','081777888999','tiara@mail.com','NON-MEMBER');

-- Data konser (10); konser 3 dan 8 sudah lewat (untuk uji KonserKadaluarsaException)
INSERT INTO konser (nama_konser, artis, venue, tgl_konser) VALUES
('Bali Rock Fest','Dewa Band','GWK Cultural Park','2027-03-20'),
('Jazz Sunset','Maliq Trio','Pantai Sanur','2027-06-10'),
('Konser Nostalgia','Slank Reborn','Lapangan Renon','2026-01-10'),
('Pop Night Denpasar','Raisa Live','Bali Convention Center','2027-02-14'),
('Reggae Beach Party','Steven Jam','Pantai Kuta','2027-04-05'),
('Symphony Under Stars','Orkestra Bali','Taman Budaya','2027-05-22'),
('Indie Fest','Fourtwnty','Sanur Open Stage','2027-07-18'),
('Rock Legend','Edane','Lapangan Puputan','2026-10-31'),
('EDM Island','DJ Anggun','Potato Head Beach Club','2027-08-30'),
('Akustik Senja','Hindia','Ubud Art Space','2027-09-12');

-- Data tiket (17); tiket 5 stok 2 (untuk uji StokTiketHabisException)
INSERT INTO tiket (id_konser, jenis, harga, stok) VALUES
(1,'Reguler',200000,98),
(1,'VIP',200000,49),
(1,'VVIP',200000,10),
(2,'Reguler',150000,77),
(2,'VIP',150000,2),
(3,'Reguler',175000,120),
(3,'VIP',175000,40),
(4,'Reguler',300000,198),
(4,'VVIP',300000,20),
(5,'Reguler',120000,150),
(6,'Reguler',250000,90),
(6,'VIP',250000,30),
(7,'Reguler',180000,60),
(8,'Reguler',100000,30),
(9,'Reguler',220000,70),
(9,'VIP',220000,25),
(10,'Reguler',130000,100);

-- Data transaksi awal (diskon member 5% sudah termasuk di total_bayar)
INSERT INTO pemesanan (id_user, id_pelanggan, tgl_pesan, total_bayar) VALUES
(2, 1, '2026-12-02 10:15:00', 722000),
(2, 2, '2026-12-04 14:30:00', 450000),
(3, 3, '2026-12-06 09:45:00', 570000);

INSERT INTO detail_pemesanan (id_pemesanan, id_tiket, jumlah, harga_satuan, subtotal) VALUES
(1, 1, 2, 200000, 400000),
(1, 2, 1, 360000, 360000),
(2, 4, 3, 150000, 450000),
(3, 8, 2, 300000, 600000);
