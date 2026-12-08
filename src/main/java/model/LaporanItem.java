package model;

public class LaporanItem {
    private final int idDetail;
    private final int idPemesanan;
    private final int idTiket;
    private final String tanggal;
    private final String namaPelanggan;
    private final String noHp;
    private final String email;
    private final int jumlah;
    private final String jenis;
    private final String statusMember;
    private final int hargaSatuan;
    private final int totalHarga;  // subtotal baris detail
    private final int totalBayar;  // total nota setelah diskon (untuk menghitung pendapatan)

    public LaporanItem(int idDetail, int idPemesanan, int idTiket, String tanggal, String namaPelanggan,
                       String noHp, String email, int jumlah, String jenis, String statusMember,
                       int hargaSatuan, int totalHarga, int totalBayar) {
        this.idDetail = idDetail;
        this.idPemesanan = idPemesanan;
        this.idTiket = idTiket;
        this.tanggal = tanggal;
        this.namaPelanggan = namaPelanggan;
        this.noHp = noHp;
        this.email = email;
        this.jumlah = jumlah;
        this.jenis = jenis;
        this.statusMember = statusMember;
        this.hargaSatuan = hargaSatuan;
        this.totalHarga = totalHarga;
        this.totalBayar = totalBayar;
    }

    public int getIdDetail() { return idDetail; }
    public int getIdPemesanan() { return idPemesanan; }
    public int getIdTiket() { return idTiket; }
    public String getTanggal() { return tanggal; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getNoHp() { return noHp; }
    public String getEmail() { return email; }
    public int getJumlah() { return jumlah; }
    public String getJenis() { return jenis; }
    public String getStatusMember() { return statusMember; }
    public int getHargaSatuan() { return hargaSatuan; }
    public int getTotalHarga() { return totalHarga; }
    public int getTotalBayar() { return totalBayar; }
}
