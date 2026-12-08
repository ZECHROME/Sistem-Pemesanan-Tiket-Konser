package model;

public class TiketVVIP extends Tiket {
    public TiketVVIP(int idTiket, int idKonser, int hargaDasar, int stok) {
        super(idTiket, idKonser, hargaDasar, stok);
    }

    @Override
    public int hitungHarga() {
        return 3 * getHargaDasar();
    }

    @Override
    public String getFasilitas() {
        return "Di depan stage dan meet and greet";
    }

    @Override
    public String getJenis() {
        return "VVIP";
    }
}
