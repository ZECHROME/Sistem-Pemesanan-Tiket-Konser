package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Semua method memakai Connection dari luar karena dipanggil di dalam satu transaksi
public class PemesananDao {

    public int insertHeader(Connection con, int idUser, int idPelanggan, int totalBayar)
            throws SQLException {
        String sql = "INSERT INTO pemesanan (id_user, id_pelanggan, total_bayar) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idUser);
            ps.setInt(2, idPelanggan);
            ps.setInt(3, totalBayar); // tgl_pesan diisi otomatis (DEFAULT CURRENT_TIMESTAMP)
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("ID pemesanan tidak berhasil dibuat");
    }

    public void insertDetail(Connection con, int idPemesanan, int idTiket, int jumlah,
                             int hargaSatuan, int subtotal) throws SQLException {
        String sql = "INSERT INTO detail_pemesanan (id_pemesanan, id_tiket, jumlah, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPemesanan);
            ps.setInt(2, idTiket);
            ps.setInt(3, jumlah);
            ps.setInt(4, hargaSatuan);
            ps.setInt(5, subtotal);
            ps.executeUpdate();
        }
    }
}
