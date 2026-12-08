package view;

import exception.DataAksesException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import model.LaporanItem;
import service.LaporanService;
import util.AlertUtil;
import util.TabelUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanView extends Tab {
    private final LaporanService service = new LaporanService();
    private final ObservableList<LaporanItem> data = FXCollections.observableArrayList();
    private final TableView<LaporanItem> tabel = new TableView<>(data);
    private final DatePicker dpAwal = new DatePicker(LocalDate.now().withDayOfMonth(1));
    private final DatePicker dpAkhir = new DatePicker(LocalDate.now());
    private final TextField txtNama = new TextField();
    private final Label lblTransaksi = new Label("Total Transaksi: 0");
    private final Label lblTiket = new Label("Tiket Terjual: 0");
    private final Label lblPendapatan = new Label("Total Pendapatan: Rp0");
    private List<LaporanItem> hasilTampil = new ArrayList<>();

    public LaporanView() {
        super("Laporan");
        setClosable(false);

        tabel.getColumns().addAll(
                TabelUtil.kolom("ID Detail", "idDetail"),
                TabelUtil.kolom("ID Pemesanan", "idPemesanan"),
                TabelUtil.kolom("ID Tiket", "idTiket"),
                TabelUtil.kolom("Nama Pelanggan", "namaPelanggan"),
                TabelUtil.kolom("No. HP", "noHp"),
                TabelUtil.kolom("Email", "email"),
                TabelUtil.kolom("Jumlah", "jumlah"),
                TabelUtil.kolom("Jenis Tiket", "jenis"),
                TabelUtil.kolom("Status Member", "statusMember"),
                TabelUtil.kolom("Harga Satuan", "hargaSatuan"),
                TabelUtil.kolom("Total Harga", "totalHarga"));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnTampil = new Button("Tampilkan");
        Button btnExport = new Button("Export Laporan");
        btnTampil.setOnAction(e -> tampilkan());
        btnExport.setOnAction(e -> export());

        HBox filter = new HBox(10, new Label("Dari"), dpAwal, new Label("Sampai"), dpAkhir,
                new Label("Nama atau No. HP"), txtNama, btnTampil, btnExport);
        filter.setPadding(new Insets(10));

        HBox ringkasan = new HBox(30, lblTransaksi, lblTiket, lblPendapatan);
        ringkasan.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(new VBox(filter, ringkasan));
        root.setCenter(tabel);
        setContent(root);

        tampilkan();
    }

    private void tampilkan() {
        try {
            hasilTampil = service.ambil(dpAwal.getValue(), dpAkhir.getValue(), txtNama.getText());
            data.setAll(hasilTampil);
            lblTransaksi.setText("Total Transaksi: " + service.totalTransaksi(hasilTampil));
            lblTiket.setText("Tiket Terjual: " + service.totalTiket(hasilTampil));
            lblPendapatan.setText(String.format("Total Pendapatan: Rp%,d", service.totalPendapatan(hasilTampil)));
        } catch (IllegalArgumentException | DataAksesException ex) {
            AlertUtil.error("Gagal Menampilkan Laporan", ex.getMessage());
        }
    }

    private void export() {
        if (hasilTampil.isEmpty()) {
            AlertUtil.error("Gagal", "Tidak ada data untuk diexport. Klik Tampilkan terlebih dahulu");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setInitialFileName("laporan_penjualan.csv");
        File file = fc.showSaveDialog(getTabPane().getScene().getWindow());
        if (file == null) return;
        try {
            service.exportCsv(hasilTampil, dpAwal.getValue(), dpAkhir.getValue(), file);
            AlertUtil.info("Berhasil", "Laporan disimpan di " + file.getAbsolutePath());
        } catch (IOException ex) {
            AlertUtil.error("Export Gagal", ex.getMessage());
        }
    }
}
