package dao;

import exception.DataAksesException;
import model.Pelanggan;
import util.Koneksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PelangganDao implements Dao<Pelanggan, Integer> {

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        return new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama"),
                rs.getString("no_hp"), rs.getString("email"), rs.getString("membership"));
    }

    @Override
    public List<Pelanggan> findAll() {
        return cari("");
    }

    public List<Pelanggan> cari(String keyword) {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan WHERE nama LIKE ? OR no_hp LIKE ? ORDER BY nama";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca data pelanggan", e);
        }
        return list;
    }

    @Override
    public Optional<Pelanggan> findById(Integer id) {
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca pelanggan", e);
        }
        return Optional.empty();
    }

    @Override
    public void insert(Pelanggan p) {
        String sql = "INSERT INTO pelanggan (nama, no_hp, email, membership) VALUES (?, ?, ?, ?)";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getMembership());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan pelanggan " + p.getNama(), e);
        }
    }

    @Override
    public boolean update(Pelanggan p) {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, email = ?, membership = ? WHERE id_pelanggan = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getMembership());
            ps.setInt(5, p.getIdPelanggan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah pelanggan", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus pelanggan", e);
        }
    }
}
