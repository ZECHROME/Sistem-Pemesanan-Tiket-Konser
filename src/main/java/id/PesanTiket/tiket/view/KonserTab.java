package id.PesanTiket.tiket.view;
 
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Function;

import id.PesanTiket.tiket.dao.KonserDAO;
import id.PesanTiket.tiket.model.Konser;
import id.PesanTiket.tiket.util.Alerts;
import id.PesanTiket.tiket.util.AppException;
import id.PesanTiket.tiket.util.Format;
import id.PesanTiket.tiket.util.Validator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
 
/** Tab "Konser" (khusus ADMIN): Tambah, Update, Hapus data konser. */
public class KonserTab extends VBox {
 
    private final KonserDAO dao = new KonserDAO();
    private final java.util.function.Consumer<String> setSubjudul;
 
    private final TextField tfId = kolomInput("ID", 70);
    private final TextField tfNama = kolomInput("Nama konser", 190);
    private final TextField tfArtis = kolomInput("Artis", 130);
    private final TextField tfTanggal = kolomInput("dd-MM-yyyy", 110);
    private final TextField tfVenue = kolomInput("Venue", 150);
    private final TextField tfHarga = kolomInput("Harga", 90);
    private final TextField tfStokReg = kolomInput("Stok Reguler", 105);
    private final TextField tfStokVip = kolomInput("Stok VIP", 90);
    private final TextField tfStokVvip = kolomInput("Stok VVIP", 95);
 
    private final ObservableList<Konser> data = FXCollections.observableArrayList();
    private final TableView<Konser> tabel = new TableView<>(data);
 
    public KonserTab(java.util.function.Consumer<String> setSubjudul) {
        this.setSubjudul = setSubjudul;
 
        Label judul = new Label("Data Konser");
        judul.getStyleClass().add("page-title");
        Label sub = new Label("Tambah konser, ubah data konser, atau hapus data.");
        sub.getStyleClass().add("subtitle");
 
        FlowPane form = new FlowPane(10, 10, tfId, tfNama, tfArtis, tfTanggal, tfVenue,
                tfHarga, tfStokReg, tfStokVip, tfStokVvip);
 
        Button btnTambah = new Button("Tambah");
        Button btnUpdate = new Button("Update");
        Button btnHapus = new Button("Hapus");
        Button btnBersih = new Button("Bersihkan");
        btnTambah.setOnAction(e -> tambah());
        btnUpdate.setOnAction(e -> update());
        btnHapus.setOnAction(e -> hapus());
        btnBersih.setOnAction(e -> bersihkanForm());
        FlowPane tombol = new FlowPane(10, 10, btnTambah, btnUpdate, btnHapus, btnBersih);
 
        tabel.getColumns().add(kolom("ID", 60, k -> Format.kodeKonser(k.getId())));
        tabel.getColumns().add(kolom("Nama konser", 170, Konser::getNama));
        tabel.getColumns().add(kolom("Artis", 110, Konser::getArtis));
        tabel.getColumns().add(kolom("Tanggal", 95, k -> k.getTanggal().format(Format.TGL_ADMIN)));
        tabel.getColumns().add(kolom("Venue", 140, Konser::getVenue));
        tabel.getColumns().add(kolom("Harga Dasar Tiket", 145, k -> String.valueOf(k.getHargaDasar())));
        tabel.getColumns().add(kolom("Stok Reguler", 110, k -> String.valueOf(k.getStokReguler())));
        tabel.getColumns().add(kolom("Stok VIP", 80, k -> String.valueOf(k.getStokVip())));
        tabel.getColumns().add(kolom("Stok VVIP", 85, k -> String.valueOf(k.getStokVvip())));
        tabel.getColumns().add(kolom("Stock Total", 100, k -> String.valueOf(k.getStokTotal())));
        tabel.setPlaceholder(new Label("Belum ada data konser."));
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                isiForm(baru);
            }
        });
        VBox.setVgrow(tabel, Priority.ALWAYS);
 
        setSpacing(12);
        setPadding(new Insets(20, 24, 24, 24));
        getChildren().addAll(judul, sub, form, tombol, tabel);
        muatUlang();
    }
 
    public void muatUlang() {
        try {
            data.setAll(dao.semua());
        } catch (AppException ex) {
            Alerts.error("Kesalahan", ex.getMessage());
        }
    }
 
    // ---- tombol ----
 
    private void tambah() {
        try {
            Konser k = bacaForm(false);
            if (k == null) {
                return;
            }
            int id = dao.tambah(k);
            Alerts.info("Tambah konser", "Konser \"" + k.getNama() + "\" berhasil ditambahkan (ID "
                    + Format.kodeKonser(id) + ").");
            bersihkanForm();
            muatUlang();
        } catch (AppException ex) {
            Alerts.error("Tambah konser gagal", ex.getMessage());
        }
    }
 
    private void update() {
        try {
            Konser k = bacaForm(true);
            if (k == null) {
                return;
            }
            dao.update(k);
            Alerts.info("Update konser", "Data konser ID " + Format.kodeKonser(k.getId()) + " berhasil diubah.");
            muatUlang();
        } catch (AppException ex) {
            Alerts.error("Update konser gagal", ex.getMessage());
        }
    }
 
    private void hapus() {
        Integer id = bacaId(true);
        if (id == null) {
            return;
        }
        if (!Alerts.konfirmasi("Hapus konser",
                "Hapus konser dengan ID " + Format.kodeKonser(id) + "?\nTindakan ini tidak dapat dibatalkan.")) {
            return;
        }
        try {
            dao.hapus(id);
            Alerts.info("Hapus konser", "Konser berhasil dihapus.");
            bersihkanForm();
            muatUlang();
        } catch (AppException ex) {
            Alerts.error("Hapus konser gagal", ex.getMessage());
        }
    }
 
    private void bersihkanForm() {
        for (TextField tf : new TextField[]{tfId, tfNama, tfArtis, tfTanggal, tfVenue,
                tfHarga, tfStokReg, tfStokVip, tfStokVvip}) {
            tf.clear();
        }
        tabel.getSelectionModel().clearSelection();
    }
 
    // ---- baca & validasi form ----
 
    /** @param idWajib true untuk Update (ID harus diisi). */
    private Konser bacaForm(boolean idWajib) {
        Konser k = new Konser();
        Integer id = bacaId(idWajib);
        if (idWajib && id == null) {
            return null;
        }
        if (id != null) {
            k.setId(id);
        }
        if (Validator.kosong(tfNama.getText())) {
            return gagal("Nama konser wajib diisi.");
        }
        if (Validator.kosong(tfVenue.getText())) {
            return gagal("Venue wajib diisi.");
        }
        k.setNama(tfNama.getText().trim());
        k.setArtis(Validator.kosong(tfArtis.getText()) ? "Indie Band" : tfArtis.getText().trim());
        k.setVenue(tfVenue.getText().trim());
        try {
            LocalDate tgl = LocalDate.parse(tfTanggal.getText().trim(), Format.TGL_ADMIN);
            k.setTanggal(tgl);
        } catch (DateTimeParseException ex) {
            return gagal("Tanggal tidak valid. Gunakan format dd-MM-yyyy, contoh 15-11-2026.");
        }
        Integer harga = angka(tfHarga, "Harga", 1);
        Integer reg = angka(tfStokReg, "Stok Reguler", 0);
        Integer vip = angka(tfStokVip, "Stok VIP", 0);
        Integer vvip = angka(tfStokVvip, "Stok VVIP", 0);
        if (harga == null || reg == null || vip == null || vvip == null) {
            return null;
        }
        k.setHargaDasar(harga);
        k.setStokReguler(reg);
        k.setStokVip(vip);
        k.setStokVvip(vvip);
        return k;
    }
 
    private Integer bacaId(boolean wajib) {
        String s = tfId.getText().trim();
        if (s.isEmpty()) {
            if (wajib) {
                Alerts.peringatan("ID kosong", "Isi ID konser atau pilih satu baris pada tabel.");
            }
            return null;
        }
        try {
            int id = Integer.parseInt(s);
            if (id < 1) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            Alerts.peringatan("ID tidak valid", "ID harus berupa angka bulat positif.");
            return null;
        }
    }
 
    private Integer angka(TextField tf, String nama, int min) {
        try {
            int v = Integer.parseInt(tf.getText().trim());
            if (v < min) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException e) {
            Alerts.peringatan("Data tidak valid", nama + " harus berupa angka bulat >= " + min + ".");
            return null;
        }
    }
 
    private Konser gagal(String pesan) {
        Alerts.peringatan("Data belum lengkap", pesan);
        return null;
    }
 
    private void isiForm(Konser k) {
        tfId.setText(String.valueOf(k.getId()));
        tfNama.setText(k.getNama());
        tfArtis.setText(k.getArtis());
        tfTanggal.setText(k.getTanggal().format(Format.TGL_ADMIN));
        tfVenue.setText(k.getVenue());
        tfHarga.setText(String.valueOf(k.getHargaDasar()));
        tfStokReg.setText(String.valueOf(k.getStokReguler()));
        tfStokVip.setText(String.valueOf(k.getStokVip()));
        tfStokVvip.setText(String.valueOf(k.getStokVvip()));
        setSubjudul.accept(k.getArtis() + " | " + k.getVenue() + " | " + k.getTanggal().format(Format.TGL_ISO));
    }
 
    // ---- helper UI ----
 
    private static TextField kolomInput(String prompt, double lebar) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefWidth(lebar);
        return tf;
    }
 
    private static TableColumn<Konser, String> kolom(String judul, double lebar, Function<Konser, String> f) {
        TableColumn<Konser, String> c = new TableColumn<>(judul);
        c.setPrefWidth(lebar);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        return c;
    }
}
