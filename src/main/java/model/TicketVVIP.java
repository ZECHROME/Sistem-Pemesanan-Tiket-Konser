package model;

public class TicketVVIP extends Tiket {

    public TicketVVIP() {
        super("VVIP");
    }

    @Override
    public int hitungHarga(int hargaDasar) {
        return hargaDasar + hargaDasar * 200 / 100;   // harga dasar + 200%
    }

    @Override
    public String getFasilitas() {
        return "Di depan stage dan meet and greet";
    }
}
