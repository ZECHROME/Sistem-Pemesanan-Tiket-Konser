package dao;

import exception.DataAksesException;
import model.User;
import util.Koneksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao implements Dao<User, Integer> {

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id_user"), rs.getString("username"),
                rs.getString("password"), rs.getString("nama"), rs.getString("role"));
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca data user", e);
        }
        return list;
    }

    @Override
    public Optional<User> findById(Integer id) {
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE id_user = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca user", e);
        }
        return Optional.empty();
    }

    public Optional<User> findByUsername(String username) {
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca user", e);
        }
        return Optional.empty();
    }

    @Override
    public void insert(User u) {
        String sql = "INSERT INTO users (username, password, nama, role) VALUES (?, ?, ?, ?)";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getNama());
            ps.setString(4, u.getRole());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan user " + u.getUsername(), e);
        }
    }

    @Override
    public boolean update(User u) {
        String sql = "UPDATE users SET password = ?, nama = ?, role = ? WHERE id_user = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getPassword());
            ps.setString(2, u.getNama());
            ps.setString(3, u.getRole());
            ps.setInt(4, u.getIdUser());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah user", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id_user = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus user", e);
        }
    }
}
