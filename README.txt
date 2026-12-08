Sistem Pemesanan Tiket Konser (JavaFX + MySQL/MariaDB)

1. Jalankan XAMPP: start Apache dan MySQL.
2. Buka http://localhost/phpmyadmin -> tab Import -> pilih sql/tiket_konser.sql -> Go.
3. Pastikan MySQL memakai user root tanpa password, port 3306 (ubah di util/Koneksi.java jika berbeda).
4. Jalankan: mvn clean javafx:run   (butuh JDK 21 + Maven)
5. Login: admin/admin (ADMIN) atau petugas/petugas (PETUGAS).
