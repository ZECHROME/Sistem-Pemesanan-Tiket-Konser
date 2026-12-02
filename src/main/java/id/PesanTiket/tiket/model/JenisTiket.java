package id.PesanTiket.tiket.model;
 
/** Jenis tiket beserta pengali terhadap harga dasar konser. */
public enum JenisTiket {
    REGULER("Reguler", 1),
    VIP("VIP", 2),
    VVIP("VVIP", 3);
 
    private final String label;
    private final int pengali;
 
    JenisTiket(String label, int pengali) {
        this.label = label;
        this.pengali = pengali;
    }
 
    public String getLabel() { return label; }
 
    public int hargaDari(int hargaDasar) { return hargaDasar * pengali; }
 
    @Override
    public String toString() { return label; }
}
