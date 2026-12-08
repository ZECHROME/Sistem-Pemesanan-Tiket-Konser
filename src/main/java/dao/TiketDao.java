package dao;

import exception.DataAksesException;
import model.Tiket;
import model.TiketReguler;
import model.TiketVIP;
import model.TiketVVIP;
import util.Koneksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TiketDao implements Dao<Tiket, Integer> {

    private static final String SELECT_DASAR =
            "SELECT t.*, k.nama_konser FROM tiket t JOIN konser k ON t.id_konser = k.id_konser ";

    // Membuat objek subclass Tiket sesuai jenisnya
    public static Tiket buat(String jenis, int id, int idKonser, int harga, int stok) {
        return switch (jenis) {
            case "VIP" -> new TiketVIP(id, idKonser, harga, stok);
            case "VVIP" -> new TiketVVIP(id, idKonser, harga, stok);
            default -> new TiketReguler(id, idKonser, harga, stok);
        };
    }

    private Tiket mapRow(ResultSet rs) throws SQLException {
        Tiket t = buat(rs.getString("jenis"), rs.getInt("id_tiket"), rs.getInt("id_konser"),
                rs.getInt("harga"), rs.getInt("stok"));
        t.setNamaKonser(rs.getString("nama_konser"));
        return t;
    }

    @Override
    public List<Tiket> findAll() {
        return cari("");
    }

    public List<Tiket> cari(String keyword) {
        List<Tiket> list = new ArrayList<>();
        String sql = SELECT_DASAR + "WHERE k.nama_konser LIKE ? OR t.jenis LIKE ? ORDER BY k.nama_konser, t.harga";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca data tiket", e);
        }
        return list;
    }

    @Override
    public Optional<Tiket> findById(Integer id) {
        try (Connection con = Koneksi.getConnection()) {
            return findById(con, id);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca tiket", e);
        }
    }

    // Versi yang memakai koneksi dari luar (dipakai di dalam transaksi)
    public Optional<Tiket> findById(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_DASAR + "WHERE t.id_tiket = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    // Dipakai di dalam transaksi: baris tiket dikunci (SELECT ... FOR UPDATE)
    public Optional<Tiket> findByIdForUpdate(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_DASAR + "WHERE t.id_tiket = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    @Override
    public void insert(Tiket t) {
        String sql = "INSERT INTO tiket (id_konser, jenis, harga, stok) VALUES (?, ?, ?, ?)";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, t.getIdKonser());
            ps.setString(2, t.getJenis());
            ps.setInt(3, t.getHargaDasar());
            ps.setInt(4, t.getStok());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan tiket", e);
        }
    }

    @Override
    public boolean update(Tiket t) {
        String sql = "UPDATE tiket SET id_konser = ?, jenis = ?, harga = ?, stok = ? WHERE id_tiket = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, t.getIdKonser());
            ps.setString(2, t.getJenis());
            ps.setInt(3, t.getHargaDasar());
            ps.setInt(4, t.getStok());
            ps.setInt(5, t.getIdTiket());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah tiket", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM tiket WHERE id_tiket = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus tiket", e);
        }
    }

    // Mengurangi stok di dalam transaksi; mengembalikan jumlah baris terdampak
    public int kurangiStok(Connection con, int idTiket, int jumlah) throws SQLException {
        String sql = "UPDATE tiket SET stok = stok - ? WHERE id_tiket = ? AND stok >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idTiket);
            ps.setInt(3, jumlah);
            return ps.executeUpdate();
        }
    }
}
