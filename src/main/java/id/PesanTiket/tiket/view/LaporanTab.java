package id.PesanTiket.tiket.view;
 
import id.PesanTiket.tiket.dao.LaporanDAO;
import id.PesanTiket.tiket.model.LaporanRow;
import id.PesanTiket.tiket.model.User;
import id.PesanTiket.tiket.util.Alerts;
import id.PesanTiket.tiket.util.AppException;
import id.PesanTiket.tiket.util.Format;
import id.PesanTiket.tiket.util.PdfExporter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
 
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
 
/** Tab "Laporan": cari, tampilkan per tanggal, dan unduh PDF. */
public class LaporanTab extends VBox {
 
    private final User user;
    private final LaporanDAO dao = new LaporanDAO();
 
    private final TextField tfCari = new TextField();
    private final DatePicker dpDari = buatDatePicker();
    private final DatePicker dpSampai = buatDatePicker();
    private final Label lblRingkasan = new Label();
    private final ObservableList<LaporanRow> data = FXCollections.observableArrayList();
    private final TableView<LaporanRow> tabel = new TableView<>(data);
 
    /** Periode yang sedang ditampilkan (dipakai juga oleh Download PDF). */
    private LocalDate periodeDari;
    private LocalDate periodeSampai;
 
    public LaporanTab(User user) {
        this.user = user;
 
        Label judul = new Label(user.isAdmin() ? "Laporan" : "Laporan pemesanan");
        judul.getStyleClass().add("page-title");
        Label sub = new Label("Pilih tanggal dan ekspor laporan ke PDF.");
        sub.getStyleClass().add("subtitle");
 
        tfCari.setPromptText("Cari nama atau nomor HP...");
        tfCari.setPrefWidth(300);
        Button btnCari = new Button("Cari");
        Button btnTampil = new Button("Tampilkan");
        Button btnPdf = new Button("Download PDF");
        btnCari.setOnAction(e -> cari());
        btnTampil.setOnAction(e -> tampilkan());
        btnPdf.setOnAction(e -> unduhPdf());
        tfCari.setOnAction(e -> cari());
 
        Label lblSampai = new Label("Sampai");
        HBox kontrol = new HBox(12, tfCari, btnCari, dpDari, lblSampai, dpSampai, btnTampil, btnPdf);
        kontrol.setAlignment(Pos.CENTER_LEFT);
 
        lblRingkasan.getStyleClass().add("summary-line");
 
        tabel.getColumns().add(kolom("ID_Detail", 80, r -> Format.kodeDetail(r.getIdDetail())));
        tabel.getColumns().add(kolom("ID_Pemesanan", 110, r -> Format.kodePemesanan(r.getIdPemesanan())));
        tabel.getColumns().add(kolom("ID_Tiket", 80, r -> Format.kodeTiket(r.getIdTiket())));
        tabel.getColumns().add(kolom("Nama", 150, LaporanRow::getNama));
        tabel.getColumns().add(kolom("No. HP", 130, LaporanRow::getNoHp));
        tabel.getColumns().add(kolom("Email", 170, LaporanRow::getEmail));
        tabel.getColumns().add(kolom("Jumlah", 65, r -> String.valueOf(r.getJumlah())));
        tabel.getColumns().add(kolom("Jenis", 70, r -> r.getJenis().getLabel()));
        tabel.getColumns().add(kolom("Member", 90, r -> r.isMember() ? "Member" : "Non-Member"));
        tabel.getColumns().add(kolom("Harga Satuan", 110, r -> Format.rupiah(r.getHargaSatuan())));
        tabel.getColumns().add(kolom("Total Harga", 110, r -> Format.rupiah(r.getTotalHarga())));
        tabel.setPlaceholder(new Label("Belum ada transaksi."));
        VBox.setVgrow(tabel, Priority.ALWAYS);
 
        LocalDate hariIni = LocalDate.now();
        dpDari.setValue(hariIni.withDayOfMonth(1));
        dpSampai.setValue(hariIni);
 
        setSpacing(12);
        setPadding(new Insets(20, 24, 24, 24));
        getChildren().addAll(judul, sub, kontrol, lblRingkasan, tabel);
        perbaruiRingkasan();
    }
 
    /** Dipanggil saat tab dibuka agar data selalu terbaru. */
    public void muatOtomatis() {
        tampilkan();
    }
 
    // ---- tombol ----
 
    /** Tombol "Tampilkan": semua transaksi pada rentang tanggal. */
    private void tampilkan() {
        tfCari.clear();
        muat("");
    }
 
    /** Tombol "Cari": filter nama / No. HP di dalam rentang tanggal. */
    private void cari() {
        muat(tfCari.getText());
    }
 
    private void muat(String kata) {
        LocalDate dari = ambilTanggal(dpDari);
        LocalDate sampai = ambilTanggal(dpSampai);
        if (dari == null || sampai == null) {
            Alerts.peringatan("Tanggal", "Isi kedua tanggal dengan format dd/MM/yyyy.");
            return;
        }
        if (dari.isAfter(sampai)) {
            Alerts.peringatan("Tanggal", "Tanggal awal tidak boleh melewati tanggal akhir.");
            return;
        }
        try {
            data.setAll(dao.cari(dari, sampai, kata, user.isAdmin() ? null : user.getId()));
            periodeDari = dari;
            periodeSampai = sampai;
            perbaruiRingkasan();
        } catch (AppException ex) {
            Alerts.error("Kesalahan", ex.getMessage());
        }
    }
 
    /** Tombol "Download PDF": mengekspor baris yang sedang tampil. */
    private void unduhPdf() {
        if (data.isEmpty() || periodeDari == null) {
            Alerts.peringatan("Download PDF", "Tidak ada data untuk diekspor. Tekan Tampilkan terlebih dahulu.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan laporan PDF");
        fc.setInitialFileName(Format.namaFileLaporan(periodeDari, periodeSampai));
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File f = fc.showSaveDialog(getScene().getWindow());
        if (f == null) {
            return;
        }
        if (!f.getName().toLowerCase().endsWith(".pdf")) {
            f = new File(f.getParentFile(), f.getName() + ".pdf");
        }
        try {
            PdfExporter.eksporLaporan(f, periodeDari, periodeSampai, data);
            Alerts.info("Download PDF", "Laporan berhasil disimpan di:\n" + f.getAbsolutePath());
        } catch (AppException ex) {
            Alerts.error("Download PDF gagal", ex.getMessage());
        }
    }
 
    // ---- helper ----
 
    private void perbaruiRingkasan() {
        Set<Integer> transaksi = new HashSet<>();
        int tiket = 0;
        long pendapatan = 0;
        for (LaporanRow r : data) {
            transaksi.add(r.getIdPemesanan());
            tiket += r.getJumlah();
            pendapatan += r.getTotalHarga();
        }
        lblRingkasan.setText("Transaksi: " + transaksi.size() + "   |   Tiket terjual: " + tiket
                + "   |   Pendapatan: " + Format.rupiah(pendapatan));
    }
 
    /** Membaca tanggal, termasuk teks yang diketik tetapi belum di-commit. */
    private LocalDate ambilTanggal(DatePicker dp) {
        String teks = dp.getEditor().getText();
        if (teks != null && !teks.trim().isEmpty()) {
            try {
                return LocalDate.parse(teks.trim(), Format.TGL_LAPORAN);
            } catch (DateTimeParseException e) {
                return null;
            }
        }
        return dp.getValue();
    }
 
    private static DatePicker buatDatePicker() {
        DatePicker dp = new DatePicker();
        dp.setPrefWidth(150);
        dp.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate d) {
                return d == null ? "" : d.format(Format.TGL_LAPORAN);
            }
 
            @Override
            public LocalDate fromString(String s) {
                if (s == null || s.trim().isEmpty()) {
                    return null;
                }
                try {
                    return LocalDate.parse(s.trim(), Format.TGL_LAPORAN);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        return dp;
    }
 
    private static TableColumn<LaporanRow, String> kolom(String judul, double lebar,
                                                         Function<LaporanRow, String> f) {
        TableColumn<LaporanRow, String> c = new TableColumn<>(judul);
        c.setPrefWidth(lebar);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        return c;
    }
}
