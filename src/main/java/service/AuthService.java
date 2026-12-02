package service;

import dao.UserDao;
import model.User;
import util.PasswordUtil;

// Aturan login dan register
public class AuthService {
    private UserDao userDao = new UserDao();

    // Mengembalikan User kalau cocok, null kalau salah
    public User login(String username, String password) {
        User user = userDao.cariByUsername(username);
        if (user == null) {
            return null;
        }
        if (user.getPassword().equals(PasswordUtil.hash(password))) {
            return user;
        } else {
            return null;
        }
    }

    // Mengembalikan "OK" kalau berhasil, selain itu pesan error
    public String register(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            return "Semua data wajib diisi";
        }
        User sudahAda = userDao.cariByUsername(username);
        if (sudahAda != null) {
            return "Username sudah terdaftar";
        }
        // Akun hasil register selalu berperan PETUGAS
        User baru = new User(0, username, PasswordUtil.hash(password), username, "PETUGAS");
        userDao.insert(baru);
        return "OK";
    }
}
