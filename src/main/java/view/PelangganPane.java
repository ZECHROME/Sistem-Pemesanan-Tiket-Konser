package view;

import dao.DataAksesException;
import dao.PelangganDao;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Pelanggan;

// Panel CRUD data pelanggan (dipakai Admin dan Petugas)
public class PelangganPane extends VBox {
    private PelangganDao dao = new PelangganDao();
    private int idTerpilih = 0;   // 0 = belum ada baris yang dipilih

    private TextField txtCari = new TextField();
    private TextField txtNama = new TextField();
    private TextField txtNoHp = new TextField();
    private TextField txtEmail = new TextField();
    private ComboBox<String> cbMembership = new ComboBox<>();
    private TableView<Pelanggan> tabel = new TableView<>();

    public PelangganPane() {
        setSpacing(10);
        setPadding(new Insets(10));

        // --- pencarian ---
        txtCari.setPromptText("Cari nama atau No HP");
        Button btnCari = new Button("Cari");
        btnCari.setOnAction(e -> cari());
        HBox barisCari = new HBox(10, txtCari, btnCari);

        // --- form ---
        txtNama.setPromptText("Nama");
        txtNoHp.setPromptText("No HP");
        txtEmail.setPromptText("Email");
        cbMembership.getItems().addAll("NON_MEMBER", "MEMBER");
        cbMembership.setValue("NON_MEMBER");

        Button btnTambah = new Button("Tambah");
        Button btnUbah = new Button("Update");
        Button btnHapus = new Button("Hapus");
        Button btnBersih = new Button("Bersihkan");
        btnTambah.setOnAction(e -> tambah());
        btnUbah.setOnAction(e -> ubah());
        btnHapus.setOnAction(e -> hapus());
        btnBersih.setOnAction(e -> kosongkanForm());

        HBox barisForm = new HBox(10, txtNama, txtNoHp, txtEmail, cbMembership);
        HBox barisTombol = new HBox(10, btnTambah, btnUbah, btnHapus, btnBersih);

        // --- tabel ---
        tabel.getColumns().add(kolom("ID", "idPelanggan"));
        tabel.getColumns().add(kolom("Nama", "nama"));
        tabel.getColumns().add(kolom("No HP", "noHp"));
        tabel.getColumns().add(kolom("Email", "email"));
        tabel.getColumns().add(kolom("Membership", "membership"));
        tabel.setOnMouseClicked(e -> isiFormDariTabel());

        getChildren().addAll(barisCari, barisForm, barisTombol, tabel);
        muatData();
    }

    private TableColumn<Pelanggan, Object> kolom(String judul, String properti) {
        TableColumn<Pelanggan, Object> k = new TableColumn<>(judul);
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
        Pelanggan p = tabel.getSelectionModel().getSelectedItem();
        if (p != null) {
            idTerpilih = p.getIdPelanggan();
            txtNama.setText(p.getNama());
            txtNoHp.setText(p.getNoHp());
            txtEmail.setText(p.getEmail());
            cbMembership.setValue(p.getMembership());
        }
    }

    private void kosongkanForm() {
        idTerpilih = 0;
        txtNama.clear();
        txtNoHp.clear();
        txtEmail.clear();
        cbMembership.setValue("NON_MEMBER");
        tabel.getSelectionModel().clearSelection();
    }

    // Membaca isi form, mengembalikan null kalau tidak valid
    private Pelanggan bacaForm() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String email = txtEmail.getText().trim();

        if (nama.isEmpty() || noHp.isEmpty()) {
            Pesan.error("Nama dan No HP wajib diisi");
            return null;
        }
        return new Pelanggan(idTerpilih, nama, noHp, email, cbMembership.getValue());
    }

    private void tambah() {
        Pelanggan p = bacaForm();
        if (p == null) {
            return;
        }
        try {
            dao.insert(p);
            muatData();
            kosongkanForm();
            Pesan.info("Pelanggan berhasil ditambahkan");
        } catch (DataAksesException e) {
            Pesan.error(e.getMessage());
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            Pesan.error("Pilih data di tabel dulu");
            return;
        }
        Pelanggan p = bacaForm();
        if (p == null) {
            return;
        }
        try {
            dao.update(p);
            muatData();
            kosongkanForm();
            Pesan.info("Pelanggan berhasil diubah");
        } catch (DataAksesException e) {
            Pesan.error(e.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            Pesan.error("Pilih data di tabel dulu");
            return;
        }
        if (Pesan.konfirmasi("Yakin hapus pelanggan ini?")) {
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
