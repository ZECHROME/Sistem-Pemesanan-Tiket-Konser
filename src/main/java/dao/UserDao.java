package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.User;
import util.Koneksi;

public class UserDao {

    // Mengembalikan null kalau username tidak ditemukan
    public User cariByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id_user"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"),
                            rs.getString("role"));
                }
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari user", e);
        }
        return null;
    }

    public void insert(User user) {
        String sql = "INSERT INTO users (username, password, nama, role) VALUES (?, ?, ?, ?)";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getNama());
            ps.setString(4, user.getRole());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan user", e);
        }
    }
}
