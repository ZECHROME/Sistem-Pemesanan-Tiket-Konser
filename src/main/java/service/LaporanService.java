package service;

import dao.LaporanDao;
import model.LaporanItem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LaporanService {
    private final LaporanDao dao = new LaporanDao();

    // Filter periode di database, lalu filter nama / no HP dengan Stream
    public List<LaporanItem> ambil(LocalDate awal, LocalDate akhir, String keyword) {
        if (awal == null || akhir == null) {
            throw new IllegalArgumentException("Tanggal awal dan akhir wajib diisi");
        }
        if (akhir.isBefore(awal)) {
            throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal");
        }
        String kata = keyword == null ? "" : keyword.trim().toLowerCase();
        return dao.findByPeriode(awal.toString(), akhir.toString()).stream()
                .filter(i -> i.getNamaPelanggan().toLowerCase().contains(kata) || i.getNoHp().contains(kata))
                .collect(Collectors.toList());
    }

    public int totalTransaksi(List<LaporanItem> data) {
        return (int) data.stream().map(LaporanItem::getIdPemesanan).distinct().count();
    }

    public int totalTiket(List<LaporanItem> data) {
        return data.stream().mapToInt(LaporanItem::getJumlah).sum();
    }

    public int totalPendapatan(List<LaporanItem> data) {
        // total_bayar tersimpan per nota, jadi ambil satu nilai per id pemesanan
        Map<Integer, Integer> perNota = data.stream().collect(
                Collectors.toMap(LaporanItem::getIdPemesanan, LaporanItem::getTotalBayar, (a, b) -> a));
        return perNota.values().stream().mapToInt(Integer::intValue).sum();
    }

    // Format CSV rapi untuk Excel: baris "sep=;" memaksa pemisah kolom titik koma
    public void exportCsv(List<LaporanItem> data, LocalDate awal, LocalDate akhir, File file) throws IOException {
        try (PrintWriter w = new PrintWriter(new FileWriter(file))) {
            w.println("sep=;");
            w.println("LAPORAN PENJUALAN TIKET KONSER");
            w.println("Periode;" + awal + " s.d. " + akhir);
            w.println();
            w.println("ID Detail;ID Pemesanan;ID Tiket;Tanggal;Nama Pelanggan;No. HP;Email;Jumlah;"
                    + "Jenis Tiket;Status Member;Harga Satuan;Total Harga");
            for (LaporanItem i : data) {
                // Tanda ' di depan No. HP agar angka 0 tidak hilang di Excel
                w.println(i.getIdDetail() + ";" + i.getIdPemesanan() + ";" + i.getIdTiket() + ";"
                        + i.getTanggal() + ";" + bersih(i.getNamaPelanggan()) + ";'" + bersih(i.getNoHp()) + ";"
                        + bersih(i.getEmail()) + ";" + i.getJumlah() + ";" + i.getJenis() + ";"
                        + i.getStatusMember() + ";" + i.getHargaSatuan() + ";" + i.getTotalHarga());
            }
            w.println();
            w.println("Total Transaksi;" + totalTransaksi(data));
            w.println("Total Tiket Terjual;" + totalTiket(data));
            w.println("Total Pendapatan (Rp);" + totalPendapatan(data));
        }
    }

    // Titik koma di dalam data akan merusak kolom, jadi diganti koma
    private String bersih(String teks) {
        return teks == null ? "" : teks.replace(";", ",");
    }
}
