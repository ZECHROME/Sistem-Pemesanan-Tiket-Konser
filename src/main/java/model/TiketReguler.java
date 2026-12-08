package model;

public class TiketReguler extends Tiket {
    public TiketReguler(int idTiket, int idKonser, int hargaDasar, int stok) {
        super(idTiket, idKonser, hargaDasar, stok);
    }

    @Override
    public int hitungHarga() {
        return (int) Math.round(1.0 * getHargaDasar());
    }

    @Override
    public String getFasilitas() {
        return "Kursi standar";
    }

    @Override
    public String getJenis() {
        return "Reguler";
    }
}
