package id.PesanTiket.tiket.model;
 
import java.time.LocalDate;
 
/** Data satu pesanan: dipakai untuk ringkasan (belum dibayar) dan struk (sudah dibayar). */
public class Pesanan {
    private int idPemesanan;
    private int idDetail;
    private int idTiket;
    private String namaKonser;
    private String artis;
    private String venue;
    private LocalDate tanggalKonser;
    private JenisTiket jenis;
    private String nama;
    private String noHp;
    private String email;
    private int hargaSatuan;
    private int jumlah;
    private boolean member;
    private int diskon;
 
    public int subtotal() { return hargaSatuan * jumlah; }
    public int total() { return subtotal() - diskon; }
 
    public int getIdPemesanan() { return idPemesanan; }
    public void setIdPemesanan(int v) { this.idPemesanan = v; }
    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int v) { this.idDetail = v; }
    public int getIdTiket() { return idTiket; }
    public void setIdTiket(int v) { this.idTiket = v; }
    public String getNamaKonser() { return namaKonser; }
    public void setNamaKonser(String v) { this.namaKonser = v; }
    public String getArtis() { return artis; }
    public void setArtis(String v) { this.artis = v; }
    public String getVenue() { return venue; }
    public void setVenue(String v) { this.venue = v; }
    public LocalDate getTanggalKonser() { return tanggalKonser; }
    public void setTanggalKonser(LocalDate v) { this.tanggalKonser = v; }
    public JenisTiket getJenis() { return jenis; }
    public void setJenis(JenisTiket v) { this.jenis = v; }
    public String getNama() { return nama; }
    public void setNama(String v) { this.nama = v; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String v) { this.noHp = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public int getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(int v) { this.hargaSatuan = v; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int v) { this.jumlah = v; }
    public boolean isMember() { return member; }
    public void setMember(boolean v) { this.member = v; }
    public int getDiskon() { return diskon; }
    public void setDiskon(int v) { this.diskon = v; }
}
