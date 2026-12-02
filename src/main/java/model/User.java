package model;

public class User {
    private int idUser;
    private String username;
    private String password;
    private String nama;
    private String role;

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
}
