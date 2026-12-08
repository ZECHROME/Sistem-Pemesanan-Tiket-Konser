package service;

import dao.UserDao;
import model.User;

import java.util.Optional;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public Optional<User> login(String username, String password) {
        return userDao.findByUsername(username)
                .filter(u -> u.getPassword().equals(password));
    }

    public void register(String nama, String username, String password) {
        if (nama.isBlank() || username.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Semua kolom wajib diisi");
        }
        if (userDao.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username sudah dipakai");
        }
        userDao.insert(new User(0, username, password, nama, "PETUGAS"));
    }
}
