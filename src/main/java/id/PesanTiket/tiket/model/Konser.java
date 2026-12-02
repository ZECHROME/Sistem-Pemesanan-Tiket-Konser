package id.PesanTiket.tiket.model;
 
import java.time.LocalDate;
 
public class Konser {
    private int id;
    private String nama;
    private String artis;
    private LocalDate tanggal;
    private String venue;
    private int hargaDasar;
    private int stokReguler;
    private int stokVip;
    private int stokVvip;
 
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getArtis() { return artis; }
    public void setArtis(String artis) { this.artis = artis; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public int getHargaDasar() { return hargaDasar; }
    public void setHargaDasar(int hargaDasar) { this.hargaDasar = hargaDasar; }
    public int getStokReguler() { return stokReguler; }
    public void setStokReguler(int s) { this.stokReguler = s; }
    public int getStokVip() { return stokVip; }
    public void setStokVip(int s) { this.stokVip = s; }
    public int getStokVvip() { return stokVvip; }
    public void setStokVvip(int s) { this.stokVvip = s; }
 
    public int getStokTotal() { return stokReguler + stokVip + stokVvip; }
 
    /** Teks yang tampil di ComboBox. */
    @Override
    public String toString() { return nama; }
}
