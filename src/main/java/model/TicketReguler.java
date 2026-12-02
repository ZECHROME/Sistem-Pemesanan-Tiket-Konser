package model;

public class TicketReguler extends Tiket {

    public TicketReguler() {
        super("REGULER");
    }

    @Override
    public int hitungHarga(int hargaDasar) {
        return hargaDasar;
    }

    @Override
    public String getFasilitas() {
        return "Kursi standar";
    }
}
