package id.PesanTiket.tiket.view;
 
import java.util.List;
import java.util.function.Consumer;

import id.PesanTiket.tiket.AppConfig;
import id.PesanTiket.tiket.dao.KonserDAO;
import id.PesanTiket.tiket.dao.PemesananDAO;
import id.PesanTiket.tiket.model.Konser;
import id.PesanTiket.tiket.model.Pesanan;
import id.PesanTiket.tiket.model.Tiket;
import id.PesanTiket.tiket.model.User;
import id.PesanTiket.tiket.util.Alerts;
import id.PesanTiket.tiket.util.AppException;
import id.PesanTiket.tiket.util.Format;
import id.PesanTiket.tiket.util.Validator;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
 
/** Tab "Pesan Tiket": form pemesanan -> ringkasan -> bayar -> struk. */
public class PesanTiketTab extends ScrollPane {
 
    private final User user;
    private final Consumer<String> setSubjudul;
    private final KonserDAO konserDAO = new KonserDAO();
    private final PemesananDAO pemesananDAO = new PemesananDAO();
 
    private final ComboBox<Konser> cbKonser = new ComboBox<>();
    private final TextField tfNama = new TextField();
    private final TextField tfHp = new TextField();
    private final TextField tfEmail = new TextField();
    private final ComboBox<Tiket> cbTiket = new ComboBox<>();
    private final Spinner<Integer> spJumlah = new Spinner<>(0, AppConfig.MAKS_TIKET_PER_PESANAN, 0);
    private final Button btnPesan = new Button("Pesan Tiket");
 
    private final VBox root = new VBox(10);
    private final VBox formPane = new VBox(8);
    private boolean sedangMuat = false;
 
    public PesanTiketTab(User user, Consumer<String> setSubjudul) {
        this.user = user;
        this.setSubjudul = setSubjudul;
 
        cbKonser.setPromptText("Pilih Konser");
        cbTiket.setPromptText("Pilih jenis tiket");
        tfNama.setPromptText("Masukkan nama lengkap");
        tfHp.setPromptText("Masukkan nomor HP");
        tfEmail.setPromptText("Masukkan email");
        for (javafx.scene.layout.Region r : new javafx.scene.layout.Region[]{cbKonser, tfNama, tfHp, tfEmail, cbTiket, spJumlah}) {
            r.setPrefWidth(620);
            r.setMaxWidth(620);
        }
        spJumlah.setEditable(true);
 
        cbKonser.valueProperty().addListener((obs, lama, baru) -> { if (!sedangMuat) konserDipilih(baru); });
        btnPesan.setOnAction(e -> pesanTiket());
 
        Label judul = new Label("Pesan tiket konser");
        judul.getStyleClass().add("page-title");
        Label sub = new Label("Lengkapi data pemesan dan pilih tiket konser Anda.");
        sub.getStyleClass().add("subtitle");
        Label dp = new Label("Data pemesan");
        dp.getStyleClass().add("section-title");
        Label pt = new Label("Pilihan tiket");
        pt.getStyleClass().add("section-title");
 
        formPane.getChildren().addAll(
                new Label("Konser"), cbKonser,
                dp,
                new Label("Nama lengkap"), tfNama,
                new Label("No. HP"), tfHp,
                new Label("Email"), tfEmail,
                new Separator(),
                pt,
                new Label("Jenis tiket"), cbTiket,
                new Label("Jumlah tiket"), spJumlah,
                new HBox(btnPesan));
        ((HBox) formPane.getChildren().get(formPane.getChildren().size() - 1)).setPadding(new Insets(10, 0, 0, 0));
        formPane.setMaxWidth(620);
 
        root.setPadding(new Insets(20, 24, 24, 24));
        root.getChildren().addAll(judul, sub, formPane);
        setContent(root);
        setFitToWidth(true);
 
        muatUlang();
    }
 
    /** Memuat ulang daftar konser dan mengosongkan form. */
    public void muatUlang() {
        try {
            sedangMuat = true;
            List<Konser> daftar = konserDAO.semua();
            cbKonser.setItems(FXCollections.observableArrayList(daftar));
            cbKonser.getSelectionModel().clearSelection();
            cbKonser.setValue(null);
        } catch (AppException ex) {
            Alerts.error("Kesalahan", ex.getMessage());
        } finally {
            sedangMuat = false;
        }
        cbTiket.getItems().clear();
        cbTiket.setValue(null);
        tfNama.clear();
        tfHp.clear();
        tfEmail.clear();
        spJumlah.getValueFactory().setValue(0);
        setSubjudul.accept("Pilih konser untuk melihat detailnya");
        tampilkanForm();
    }
 
    private void konserDipilih(Konser k) {
        cbTiket.getItems().clear();
        cbTiket.setValue(null);
        spJumlah.getValueFactory().setValue(0);
        if (k == null) {
            return;
        }
        setSubjudul.accept(k.getArtis() + " | " + k.getVenue() + " | " + k.getTanggal().format(Format.TGL_ISO));
        try {
            cbTiket.setItems(FXCollections.observableArrayList(konserDAO.tiketUntuk(k.getId())));
        } catch (AppException ex) {
            Alerts.error("Kesalahan", ex.getMessage());
        }
    }
 
    // ---- tombol "Pesan Tiket" ----
 
    private void pesanTiket() {
        Konser k = cbKonser.getValue();
        Tiket t = cbTiket.getValue();
        String nama = tfNama.getText().trim();
        String hp = tfHp.getText().trim();
        String email = tfEmail.getText().trim();
        int jumlah = bacaJumlah();
 
        String salah = null;
        if (k == null) {
            salah = "Pilih konser terlebih dahulu.";
        } else if (Validator.kosong(nama)) {
            salah = "Nama lengkap wajib diisi.";
        } else if (!Validator.noHpValid(hp)) {
            salah = "No. HP tidak valid. Gunakan format 08xxxxxxxxxx (10-14 digit).";
        } else if (!Validator.emailValid(email)) {
            salah = "Format email tidak valid, contoh: nama@gmail.com";
        } else if (t == null) {
            salah = "Pilih jenis tiket.";
        } else if (jumlah < 1) {
            salah = "Jumlah tiket minimal 1.";
        } else if (jumlah > AppConfig.MAKS_TIKET_PER_PESANAN) {
            salah = "Maksimal " + AppConfig.MAKS_TIKET_PER_PESANAN + " tiket per pesanan.";
        } else if (jumlah > t.getStok()) {
            salah = "Stok tidak mencukupi. Sisa stok " + t.getJenis().getLabel() + ": " + t.getStok();
        }
        if (salah != null) {
            Alerts.peringatan("Data belum lengkap", salah);
            return;
        }
 
        try {
            Pesanan draft = pemesananDAO.buatRingkasan(k, t, nama, hp, email, jumlah);
            tampilkanRingkasan(draft);
        } catch (AppException ex) {
            Alerts.error("Kesalahan", ex.getMessage());
        }
    }
 
    private int bacaJumlah() {
        try {
            int v = Integer.parseInt(spJumlah.getEditor().getText().trim());
            spJumlah.getValueFactory().setValue(v);
            return v;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
 
    // ---- ringkasan pesanan ----
 
    private void tampilkanRingkasan(Pesanan draft) {
        Label judul = new Label("Pesan tiket konser");
        judul.getStyleClass().add("page-title");
        Label sub = new Label("Periksa ringkasan pesanan Anda, lalu tekan Bayar.");
        sub.getStyleClass().add("subtitle");
 
        VBox kartu = StrukView.buatKartu(draft, false);
        Button btnKembali = new Button("Kembali");
        Button btnBayar = new Button("Bayar");
        btnBayar.getStyleClass().add("btn-primary");
        btnBayar.setPrefWidth(130);
        btnKembali.setPrefWidth(110);
        btnKembali.setOnAction(e -> tampilkanForm());
        btnBayar.setOnAction(e -> bayar(draft, btnBayar));
 
        HBox tombol = new HBox(10, btnKembali, btnBayar);
        tombol.setAlignment(Pos.CENTER_RIGHT);
        root.getChildren().setAll(judul, sub, kartu, tombol);
    }
 
    private void tampilkanForm() {
        Label judul = new Label("Pesan tiket konser");
        judul.getStyleClass().add("page-title");
        Label sub = new Label("Lengkapi data pemesan dan pilih tiket konser Anda.");
        sub.getStyleClass().add("subtitle");
        root.getChildren().setAll(judul, sub, formPane);
    }
 
    // ---- tombol "Bayar" ----
 
    private void bayar(Pesanan draft, Button btnBayar) {
        btnBayar.setDisable(true); // cegah klik ganda
        try {
            Pesanan hasil = pemesananDAO.simpan(user, draft);
            StrukView.tampilkan(getScene().getWindow(), hasil);
            muatUlang();
        } catch (AppException ex) {
            Alerts.error("Pembayaran gagal", ex.getMessage());
            btnBayar.setDisable(false);
        }
    }
}

