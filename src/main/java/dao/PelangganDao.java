package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Pelanggan;
import util.Koneksi;

public class PelangganDao implements Dao<Pelanggan> {

    @Override
    public List<Pelanggan> findAll() {
        return cari("");   // kata kosong = cocok dengan semua data
    }

    public List<Pelanggan> cari(String kata) {
        List<Pelanggan> hasil = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan WHERE nama LIKE ? OR no_hp LIKE ? ORDER BY id_pelanggan";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pelanggan p = new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama"),
                            rs.getString("no_hp"), rs.getString("email"),
                            rs.getString("membership"));
                    hasil.add(p);
                }
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memuat data pelanggan", e);
        }
        return hasil;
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
            throw new DataAksesException("Gagal menyimpan pelanggan (No HP mungkin sudah terdaftar)", e);
        }
    }

    @Override
    public void update(Pelanggan p) {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, email = ?, membership = ? WHERE id_pelanggan = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getMembership());
            ps.setInt(5, p.getIdPelanggan());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah pelanggan (No HP mungkin sudah terdaftar)", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus pelanggan (mungkin sudah punya pemesanan)", e);
        }
    }
}
