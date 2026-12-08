package model;

public class TiketVIP extends Tiket {
    public TiketVIP(int idTiket, int idKonser, int hargaDasar, int stok) {
        super(idTiket, idKonser, hargaDasar, stok);
    }

    @Override
    public int hitungHarga() {
        return (int) Math.round(1.8 * getHargaDasar());
    }

    @Override
    public String getFasilitas() {
        return "Kursi dekat stage dan merchandise";
    }

    @Override
    public String getJenis() {
        return "VIP";
    }
}
