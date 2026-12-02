package model;

public class Pelanggan {
    private int idPelanggan;
    private String nama;
    private String noHp;
    private String email;
    private String membership;   // "MEMBER" atau "NON_MEMBER"

    public Pelanggan(int idPelanggan, String nama, String noHp, String email, String membership) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
        this.noHp = noHp;
        this.email = email;
        this.membership = membership;
    }

    public int getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
    public String getEmail() { return email; }
    public String getMembership() { return membership; }
}
