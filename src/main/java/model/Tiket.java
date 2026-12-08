package model;

public abstract class Tiket {
    private int idTiket;
    private int idKonser;
    private int hargaDasar;
    private int stok;
    private String namaKonser; // hanya untuk tampilan

    public Tiket(int idTiket, int idKonser, int hargaDasar, int stok) {
        this.idTiket = idTiket;
        this.idKonser = idKonser;
        setHargaDasar(hargaDasar);
        setStok(stok);
    }

    public int getIdTiket() { return idTiket; }
    public int getIdKonser() { return idKonser; }
    public int getHargaDasar() { return hargaDasar; }
    public int getStok() { return stok; }
    public String getNamaKonser() { return namaKonser; }
    public void setNamaKonser(String namaKonser) { this.namaKonser = namaKonser; }

    public void setHargaDasar(int hargaDasar) {
        if (hargaDasar < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }
        this.hargaDasar = hargaDasar;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    public abstract int hitungHarga();
    public abstract String getFasilitas();
    public abstract String getJenis();

    public int getHargaAkhir() {
        return hitungHarga();
    }

    @Override
    public String toString() {
        return getJenis() + " (Rp" + hitungHarga() + ")";
    }
}
