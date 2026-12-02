package id.PesanTiket.tiket.model;
 
import id.PesanTiket.tiket.util.Format;
 
public class Tiket {
    private final int id;
    private final int idKonser;
    private final JenisTiket jenis;
    private final int harga;
    private final int stok;
 
    public Tiket(int id, int idKonser, JenisTiket jenis, int harga, int stok) {
        this.id = id;
        this.idKonser = idKonser;
        this.jenis = jenis;
        this.harga = harga;
        this.stok = stok;
    }
 
    public int getId() { return id; }
    public int getIdKonser() { return idKonser; }
    public JenisTiket getJenis() { return jenis; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }
 
    /** Teks yang tampil di ComboBox jenis tiket. */
    @Override
    public String toString() {
        return jenis.getLabel() + " - " + Format.rupiah(harga) + " (sisa " + stok + ")";
    }
}
