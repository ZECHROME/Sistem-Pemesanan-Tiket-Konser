package model;

public class User {
    private final int idUser;
    private final String username;
    private final String password;
    private final String nama;
    private final String role;

    public User(int idUser, String username, String password, String nama, String role) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.nama = nama;
        this.role = role;
    }

    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getNama() { return nama; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
