package dao;

import exception.DataAksesException;
import model.Konser;
import util.Koneksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class KonserDao implements Dao<Konser, Integer> {

    private Konser mapRow(ResultSet rs) throws SQLException {
        return new Konser(rs.getInt("id_konser"), rs.getString("nama_konser"),
                rs.getString("artis"), rs.getString("venue"), rs.getString("tgl_konser"));
    }

    @Override
    public List<Konser> findAll() {
        return cari("");
    }

    public List<Konser> cari(String keyword) {
        List<Konser> list = new ArrayList<>();
        String sql = "SELECT * FROM konser WHERE nama_konser LIKE ? OR artis LIKE ? ORDER BY tgl_konser";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca data konser", e);
        }
        return list;
    }

    @Override
    public Optional<Konser> findById(Integer id) {
        try (Connection con = Koneksi.getConnection()) {
            return findById(con, id);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca konser", e);
        }
    }

    // Versi yang memakai koneksi dari luar (dipakai di dalam transaksi)
    public Optional<Konser> findById(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM konser WHERE id_konser = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    @Override
    public void insert(Konser k) {
        String sql = "INSERT INTO konser (nama_konser, artis, venue, tgl_konser) VALUES (?, ?, ?, ?)";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKonser());
            ps.setString(2, k.getArtis());
            ps.setString(3, k.getVenue());
            ps.setString(4, k.getTglKonser());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan konser " + k.getNamaKonser(), e);
        }
    }

    @Override
    public boolean update(Konser k) {
        String sql = "UPDATE konser SET nama_konser = ?, artis = ?, venue = ?, tgl_konser = ? WHERE id_konser = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKonser());
            ps.setString(2, k.getArtis());
            ps.setString(3, k.getVenue());
            ps.setString(4, k.getTglKonser());
            ps.setInt(5, k.getIdKonser());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah konser", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM konser WHERE id_konser = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus konser", e);
        }
    }
}
