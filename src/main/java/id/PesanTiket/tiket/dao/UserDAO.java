package id.PesanTiket.tiket.dao;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import id.PesanTiket.tiket.db.Database;
import id.PesanTiket.tiket.model.Role;
import id.PesanTiket.tiket.model.User;
import id.PesanTiket.tiket.util.AppException;
import id.PesanTiket.tiket.util.PasswordUtil;
 
public class UserDAO {
 
    /** @return User bila username/password cocok, null bila salah. */
    public User login(String username, String password) throws AppException {
        String sql = "SELECT id_user, username, salt, password_hash, role FROM users WHERE username = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                if (!PasswordUtil.cocok(rs.getString("salt"), password, rs.getString("password_hash"))) {
                    return null;
                }
                return new User(rs.getInt("id_user"), rs.getString("username"),
                        Role.valueOf(rs.getString("role")));
            }
        } catch (SQLException e) {
            throw Database.bungkus(e);
        }
    }
 
    /** Mendaftarkan akun baru dengan role USER. */
    public void register(String username, String password) throws AppException {
        String salt = PasswordUtil.buatSalt();
        String sql = "INSERT INTO users (username, salt, password_hash, role) VALUES (?, ?, ?, 'USER')";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, salt);
            ps.setString(3, PasswordUtil.hash(salt, password));
            ps.executeUpdate();
        } catch (SQLException e) {
            if (Database.duplikat(e)) {
                throw new AppException("Username \"" + username + "\" sudah digunakan. Pilih username lain.");
            }
            throw Database.bungkus(e);
        }
    }
}
