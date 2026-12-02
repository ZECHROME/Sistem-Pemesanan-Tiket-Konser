package id.PesanTiket.tiket.model;
 
/** Satu baris pada tabel/PDF laporan. */
public class LaporanRow {
    private final int idDetail;
    private final int idPemesanan;
    private final int idTiket;
    private final String nama;
    private final String noHp;
    private final String email;
    private final int jumlah;
    private final JenisTiket jenis;
    private final boolean member;
    private final int hargaSatuan;
    private final int totalHarga;
 
    public LaporanRow(int idDetail, int idPemesanan, int idTiket, String nama, String noHp,
                      String email, int jumlah, JenisTiket jenis, boolean member,
                      int hargaSatuan, int totalHarga) {
        this.idDetail = idDetail;
        this.idPemesanan = idPemesanan;
        this.idTiket = idTiket;
        this.nama = nama;
        this.noHp = noHp;
        this.email = email;
        this.jumlah = jumlah;
        this.jenis = jenis;
        this.member = member;
        this.hargaSatuan = hargaSatuan;
        this.totalHarga = totalHarga;
    }
 
    public int getIdDetail() { return idDetail; }
    public int getIdPemesanan() { return idPemesanan; }
    public int getIdTiket() { return idTiket; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
    public String getEmail() { return email; }
    public int getJumlah() { return jumlah; }
    public JenisTiket getJenis() { return jenis; }
    public boolean isMember() { return member; }
    public int getHargaSatuan() { return hargaSatuan; }
    public int getTotalHarga() { return totalHarga; }
}
