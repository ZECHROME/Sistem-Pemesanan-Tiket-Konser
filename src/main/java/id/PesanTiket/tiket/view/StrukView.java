package id.PesanTiket.tiket.view;
 
import java.io.File;
import java.util.Objects;

import id.PesanTiket.tiket.model.Pesanan;
import id.PesanTiket.tiket.util.Alerts;
import id.PesanTiket.tiket.util.AppException;
import id.PesanTiket.tiket.util.Format;
import id.PesanTiket.tiket.util.PdfExporter;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
 
/** Kartu ringkasan pesanan (dipakai sebelum bayar) dan jendela struk (setelah bayar). */
public final class StrukView {
 
    private StrukView() { }
 
    /** Kartu "Ringkasan pesanan". Bila denganNomor true, No. Pesanan ikut ditampilkan. */
    public static VBox buatKartu(Pesanan p, boolean denganNomor) {
        Label judul = new Label("Ringkasan pesanan");
        judul.getStyleClass().add("section-title");
 
        Label konser = new Label(p.getNamaKonser());
        konser.getStyleClass().add("page-title");
        Label l1 = new Label(p.getArtis());
        Label l2 = new Label(p.getVenue());
        Label l3 = new Label(p.getTanggalKonser().format(Format.TGL_ISO));
        l1.getStyleClass().add("subtitle");
        l2.getStyleClass().add("subtitle");
        l3.getStyleClass().add("subtitle");
 
        GridPane grid = new GridPane();
        grid.setVgap(12);
        ColumnConstraints kiri = new ColumnConstraints();
        kiri.setHgrow(Priority.ALWAYS);
        ColumnConstraints kanan = new ColumnConstraints();
        kanan.setHalignment(HPos.RIGHT);
        grid.getColumnConstraints().addAll(kiri, kanan);
 
        int r = 0;
        if (denganNomor) {
            baris(grid, r++, "No. Pesanan", Format.kodePemesanan(p.getIdPemesanan()));
        }
        baris(grid, r++, "Jenis tiket", p.getJenis().getLabel());
        baris(grid, r++, "Nama", p.getNama());
        baris(grid, r++, "No. HP", p.getNoHp());
        baris(grid, r++, "Email", p.getEmail());
        baris(grid, r++, "Harga satuan", Format.rupiah(p.getHargaSatuan()));
        baris(grid, r++, "Jumlah tiket", String.valueOf(p.getJumlah()));
        baris(grid, r++, "Diskon Membership", Format.rupiah(p.getDiskon()));
 
        Label lblTotal = new Label("Total pembayaran");
        lblTotal.getStyleClass().add("summary-line");
        Label nilaiTotal = new Label(Format.rupiah(p.total()));
        nilaiTotal.getStyleClass().add("total-value");
        HBox total = new HBox(lblTotal, spasi(), nilaiTotal);
        total.setAlignment(Pos.CENTER_LEFT);
 
        VBox kartu = new VBox(10, judul, konser, new VBox(2, l1, l2, l3),
                new Separator(), grid, new Separator(), total);
        kartu.getStyleClass().add("card");
        return kartu;
    }
 
    /** Jendela struk setelah pembayaran berhasil, berisi tombol Print. */
    public static void tampilkan(Window pemilik, Pesanan p) {
        Stage st = new Stage();
        st.initOwner(pemilik);
        st.initModality(Modality.WINDOW_MODAL);
        st.setTitle("PEMESANAN TIKET KONSER");
 
        VBox kartu = buatKartu(p, true);
        kartu.setMaxWidth(560);
 
        Button btnPrint = new Button("Print");
        btnPrint.setPrefWidth(110);
        btnPrint.setOnAction(e -> cetak(st, kartu, p));
        Button btnTutup = new Button("Tutup");
        btnTutup.setPrefWidth(110);
        btnTutup.setOnAction(e -> st.close());
        HBox tombol = new HBox(10, btnPrint, btnTutup);
        tombol.setAlignment(Pos.CENTER_RIGHT);
        tombol.setMaxWidth(560);
 
        VBox root = new VBox(14, tombol, kartu);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(24));
        Scene scene = new Scene(root, 640, 640);
        scene.getStylesheets().add(
                Objects.requireNonNull(StrukView.class.getResource("/style.css")).toExternalForm());
        st.setScene(scene);
        st.showAndWait();
    }
 
    /** Cetak ke printer; bila tidak ada printer, tawarkan simpan sebagai PDF. */
    private static void cetak(Stage st, Node kartu, Pesanan p) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            if (Alerts.konfirmasi("Print",
                    "Printer tidak tersedia.\nSimpan struk sebagai file PDF?")) {
                simpanPdf(st, p);
            }
            return;
        }
        if (!job.showPrintDialog(st)) {
            return; // pengguna membatalkan dialog cetak
        }
        PageLayout layout = job.getJobSettings().getPageLayout();
        double skala = Math.min(1.0, layout.getPrintableWidth() / kartu.getBoundsInParent().getWidth());
        Scale scale = new Scale(skala, skala);
        kartu.getTransforms().add(scale);
        boolean ok = job.printPage(kartu);
        kartu.getTransforms().remove(scale);
        if (ok) {
            job.endJob();
            Alerts.info("Print", "Struk dikirim ke printer.");
        } else {
            Alerts.error("Print", "Pencetakan gagal.");
        }
    }
 
    private static void simpanPdf(Stage st, Pesanan p) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan struk");
        fc.setInitialFileName("Struk_" + Format.kodePemesanan(p.getIdPemesanan()) + ".pdf");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File f = fc.showSaveDialog(st);
        if (f == null) {
            return;
        }
        try {
            PdfExporter.eksporStruk(f, p);
            Alerts.info("Print", "Struk disimpan di:\n" + f.getAbsolutePath());
        } catch (AppException ex) {
            Alerts.error("Print", ex.getMessage());
        }
    }
 
    // ---- helper ----
 
    private static void baris(GridPane g, int r, String label, String nilai) {
        Label a = new Label(label);
        a.getStyleClass().add("muted");
        Label b = new Label(nilai);
        g.add(a, 0, r);
        g.add(b, 1, r);
    }
 
    private static javafx.scene.layout.Region spasi() {
        javafx.scene.layout.Region r = new javafx.scene.layout.Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
