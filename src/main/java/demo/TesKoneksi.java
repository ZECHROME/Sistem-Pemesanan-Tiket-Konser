package demo;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import util.Koneksi;

// Jalankan ini lebih dulu untuk memastikan database siap
public class TesKoneksi {
    public static void main(String[] args) {
        String[] tabel = { "users", "pelanggan", "konser", "tiket", "pemesanan", "detail_pemesanan" };
        try (Connection con = Koneksi.getConnection();
             Statement st = con.createStatement()) {
            System.out.println("Terhubung ke database: " + con.getCatalog());
            for (int i = 0; i < tabel.length; i++) {
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabel[i]);
                rs.next();
                System.out.println(tabel[i] + " : " + rs.getInt(1) + " baris");
                rs.close();
            }
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}
