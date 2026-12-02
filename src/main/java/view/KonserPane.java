package view;

import dao.DataAksesException;
import dao.KonserDao;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Konser;

// Panel CRUD konser + stok tiket (khusus Admin)
public class KonserPane extends VBox {
    private KonserDao dao = new KonserDao();
    private int idTerpilih = 0;   // 0 = belum ada baris yang dipilih

    private TextField txtCari = new TextField();
    private TextField txtNama = new TextField();
    private TextField txtArtis = new TextField();
    private TextField txtVenue = new TextField();
    private DatePicker dpTanggal = new DatePicker();
    private TextField txtHarga = new TextField();
    private TextField txtStokReguler = new TextField();
    private TextField txtStokVip = new TextField();
    private TextField txtStokVvip = new TextField();
    private TableView<Konser> tabel = new TableView<>();

    public KonserPane() {
        setSpacing(10);
        setPadding(new Insets(10));

        // --- pencarian ---
        txtCari.setPromptText("Cari nama konser, artis, atau venue");
        Button btnCari = new Button("Cari");
        btnCari.setOnAction(e -> cari());
        HBox barisCari = new HBox(10, txtCari, btnCari);

        // --- form ---
        txtNama.setPromptText("Nama konser");
        txtArtis.setPromptText("Artis");
        txtVenue.setPromptText("Venue");
        dpTanggal.setPromptText("Tanggal");
        txtHarga.setPromptText("Harga dasar");
        txtStokReguler.setPromptText("Stok Reguler");
        txtStokVip.setPromptText("Stok VIP");
        txtStokVvip.setPromptText("Stok VVIP");

        Button btnTambah = new Button("Tambah");
        Button btnUbah = new Button("Update");
        Button btnHapus = new Button("Hapus");
        Button btnBersih = new Button("Bersihkan");
        btnTambah.setOnAction(e -> tambah());
        btnUbah.setOnAction(e -> ubah());
        btnHapus.setOnAction(e -> hapus());
        btnBersih.setOnAction(e -> kosongkanForm());

        HBox baris1 = new HBox(10, txtNama, txtArtis, txtVenue, dpTanggal);
        HBox baris2 = new HBox(10, txtHarga, txtStokReguler, txtStokVip, txtStokVvip);
        HBox barisTombol = new HBox(10, btnTambah, btnUbah, btnHapus, btnBersih);

        // --- tabel ---
        tabel.getColumns().add(kolom("ID", "idKonser"));
        tabel.getColumns().add(kolom("Nama Konser", "namaKonser"));
        tabel.getColumns().add(kolom("Artis", "artis"));
        tabel.getColumns().add(kolom("Venue", "venue"));
        tabel.getColumns().add(kolom("Tanggal", "tglKonser"));
        tabel.getColumns().add(kolom("Harga Dasar", "hargaDasar"));
        tabel.getColumns().add(kolom("Stok Reguler", "stokReguler"));
        tabel.getColumns().add(kolom("Stok VIP", "stokVip"));
        tabel.getColumns().add(kolom("Stok VVIP", "stokVvip"));
        tabel.getColumns().add(kolom("Stok Total", "stokTotal"));
        tabel.setOnMouseClicked(e -> isiFormDariTabel());

        getChildren().addAll(barisCari, baris1, baris2, barisTombol, tabel);
        muatData();
    }

    private TableColumn<Konser, Object> kolom(String judul, String properti) {
        TableColumn<Konser, Object> k = new TableColumn<>(judul);
        k.setCellValueFactory(new PropertyValueFactory<>(properti));
        return k;
    }

    private void muatData() {
        try {
            tabel.setItems(FXCollections.observableArrayList(dao.findAll()));
        } catch (DataAksesException e) {
            Pesan.error(e.getMessage());
        }
    }

    private void cari() {
        try {
            tabel.setItems(FXCollections.observableArrayList(dao.cari(txtCari.getText().trim())));
        } catch (DataAksesException e) {
            Pesan.error(e.getMessage());
        }
    }

    private void isiFormDariTabel() {
        Konser k = tabel.getSelectionModel().getSelectedItem();
        if (k != null) {
            idTerpilih = k.getIdKonser();
            txtNama.setText(k.getNamaKonser());
            txtArtis.setText(k.getArtis());
            txtVenue.setText(k.getVenue());
            dpTanggal.setValue(k.getTglKonser());
            txtHarga.setText("" + k.getHargaDasar());
            txtStokReguler.setText("" + k.getStokReguler());
            txtStokVip.setText("" + k.getStokVip());
            txtStokVvip.setText("" + k.getStokVvip());
        }
    }

    private void kosongkanForm() {
        idTerpilih = 0;
        txtNama.clear();
        txtArtis.clear();
        txtVenue.clear();
        dpTanggal.setValue(null);
        txtHarga.clear();
        txtStokReguler.clear();
        txtStokVip.clear();
        txtStokVvip.clear();
        tabel.getSelectionModel().clearSelection();
    }

    // Membaca isi form, mengembalikan null kalau tidak valid
    private Konser bacaForm() {
        String nama = txtNama.getText().trim();
        String artis = txtArtis.getText().trim();
        String venue = txtVenue.getText().trim();
        LocalDate tanggal = dpTanggal.getValue();

        if (nama.isEmpty() || artis.isEmpty() || venue.isEmpty() || tanggal == null) {
            Pesan.error("Nama, artis, venue, dan tanggal wajib diisi");
            return null;
        }

        try {
            int harga = Integer.parseInt(txtHarga.getText().trim());
            int stokReguler = Integer.parseInt(txtStokReguler.getText().trim());
            int stokVip = Integer.parseInt(txtStokVip.getText().trim());
            int stokVvip = Integer.parseInt(txtStokVvip.getText().trim());

            if (harga <= 0) {
                Pesan.error("Harga dasar harus lebih dari 0");
                return null;
            }
            if (stokReguler < 0 || stokVip < 0 || stokVvip < 0) {
                Pesan.error("Stok tidak boleh minus");
                return null;
            }
            return new Konser(idTerpilih, nama, artis, venue, tanggal, harga,
                    stokReguler, stokVip, stokVvip);
        } catch (NumberFormatException e) {
            Pesan.error("Harga dan stok harus berupa angka");
            return null;
        }
    }

    private void tambah() {
        Konser k = bacaForm();
        if (k == null) {
            return;
        }
        try {
            dao.insert(k);
            muatData();
            kosongkanForm();
            Pesan.info("Konser berhasil ditambahkan");
        } catch (DataAksesException e) {
            Pesan.error(e.getMessage());
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            Pesan.error("Pilih data di tabel dulu");
            return;
        }
        Konser k = bacaForm();
        if (k == null) {
            return;
        }
        try {
            dao.update(k);
            muatData();
            kosongkanForm();
            Pesan.info("Konser berhasil diubah");
        } catch (DataAksesException e) {
            Pesan.error(e.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            Pesan.error("Pilih data di tabel dulu");
            return;
        }
        if (Pesan.konfirmasi("Yakin hapus konser ini beserta tiketnya?")) {
            try {
                dao.delete(idTerpilih);
                muatData();
                kosongkanForm();
            } catch (DataAksesException e) {
                Pesan.error(e.getMessage());
            }
        }
    }
}
