package model;

public class TicketVIP extends Tiket {

    public TicketVIP() {
        super("VIP");
    }

    @Override
    public int hitungHarga(int hargaDasar) {
        return hargaDasar + hargaDasar * 80 / 100;   // harga dasar + 80%
    }

    @Override
    public String getFasilitas() {
        return "Kursi dekat stage dan merchandise";
    }
}
