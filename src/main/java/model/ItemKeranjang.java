package model;

public class ItemKeranjang {
    private final Tiket tiket;
    private final String namaKonser;
    private int jumlah;

    public ItemKeranjang(Tiket tiket, String namaKonser, int jumlah) {
        this.tiket = tiket;
        this.namaKonser = namaKonser;
        this.jumlah = jumlah;
    }

    public Tiket getTiket() { return tiket; }
    public String getNamaKonser() { return namaKonser; }
    public String getJenis() { return tiket.getJenis(); }
    public int getHargaSatuan() { return tiket.hitungHarga(); }
    public int getJumlah() { return jumlah; }
    public int getSubtotal() { return getHargaSatuan() * jumlah; }

    public void tambahJumlah(int tambahan) {
        this.jumlah += tambahan;
    }
}
