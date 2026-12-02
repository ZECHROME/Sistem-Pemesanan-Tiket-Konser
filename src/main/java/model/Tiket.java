package model;

// Abstract class: tidak bisa dibuat objeknya langsung, hanya lewat subclass
public abstract class Tiket {
    protected int idTiket;
    protected int idKonser;
    protected String jenis;
    protected int harga;
    protected int stok;

    public Tiket(String jenis) {
        this.jenis = jenis;
    }

    // Wajib diisi oleh setiap subclass
    public abstract int hitungHarga(int hargaDasar);
    public abstract String getFasilitas();

    public int getIdTiket() { return idTiket; }
    public int getIdKonser() { return idKonser; }
    public String getJenis() { return jenis; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }

    public void setIdTiket(int idTiket) { this.idTiket = idTiket; }
    public void setIdKonser(int idKonser) { this.idKonser = idKonser; }
    public void setHarga(int harga) { this.harga = harga; }
    public void setStok(int stok) { this.stok = stok; }
}
