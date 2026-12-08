package model;

public class Pelanggan {
    private final int idPelanggan;
    private final String nama;
    private final String noHp;
    private final String email;
    private final String membership;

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

    @Override
    public String toString() {
        return nama + " - " + noHp + " (" + membership + ")";
    }
}
