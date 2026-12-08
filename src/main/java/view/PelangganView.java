package view;

import dao.PelangganDao;
import exception.DataAksesException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import model.Pelanggan;
import util.AlertUtil;
import util.TabelUtil;

import java.util.List;

public class PelangganView extends Tab {
    private final PelangganDao dao = new PelangganDao();
    private final ObservableList<Pelanggan> data = FXCollections.observableArrayList();
    private final TableView<Pelanggan> tabel = new TableView<>(data);
    private final TextField txtNama = new TextField();
    private final TextField txtHp = new TextField();
    private final TextField txtEmail = new TextField();
    private final TextField txtCari = new TextField();
    private final ComboBox<String> cbMember =
            new ComboBox<>(FXCollections.observableArrayList("MEMBER", "NON-MEMBER"));
    private int idTerpilih = 0;

    public PelangganView() {
        super("Master Pelanggan");
        setClosable(false);

        tabel.getColumns().addAll(
                TabelUtil.kolom("Nama", "nama"),
                TabelUtil.kolom("No. HP", "noHp"),
                TabelUtil.kolom("Email", "email"),
                TabelUtil.kolom("Membership", "membership"));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> isiForm(baru));

        Button btnTambah = new Button("Tambah");
        Button btnUbah = new Button("Update");
        Button btnHapus = new Button("Hapus");
        Button btnBersih = new Button("Reset");
        Button btnCari = new Button("Cari");
        Button btnSemua = new Button("Tampilkan Semua");
        btnTambah.setOnAction(e -> tambah());
        btnUbah.setOnAction(e -> ubah());
        btnHapus.setOnAction(e -> hapus());
        btnBersih.setOnAction(e -> bersih());
        btnCari.setOnAction(e -> muat(dao.cari(txtCari.getText().trim())));
        btnSemua.setOnAction(e -> { txtCari.clear(); muat(dao.findAll()); });

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.setPadding(new Insets(10));
        form.addRow(0, new Label("Nama"), txtNama);
        form.addRow(1, new Label("No. HP"), txtHp);
        form.addRow(2, new Label("Email"), txtEmail);
        form.addRow(3, new Label("Membership"), cbMember);
        form.add(new HBox(8, btnTambah, btnUbah, btnHapus), 0, 4, 2, 1);
        form.add(btnBersih, 0, 5, 2, 1);

        HBox cari = new HBox(10, new Label("Cari (nama/no HP):"), txtCari, btnCari, btnSemua);
        cari.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(cari);
        root.setLeft(form);
        root.setCenter(tabel);
        setContent(root);

        muat(dao.findAll());
    }

    private void muat(List<Pelanggan> hasil) {
        data.setAll(hasil);
    }

    private void isiForm(Pelanggan p) {
        if (p == null) {
            idTerpilih = 0;
            return;
        }
        idTerpilih = p.getIdPelanggan();
        txtNama.setText(p.getNama());
        txtHp.setText(p.getNoHp());
        txtEmail.setText(p.getEmail());
        cbMember.setValue(p.getMembership());
    }

    private void bersih() {
        idTerpilih = 0;
        txtNama.clear();
        txtHp.clear();
        txtEmail.clear();
        cbMember.setValue(null);
        tabel.getSelectionModel().clearSelection();
    }

    private Pelanggan bacaForm(int id) {
        String nama = txtNama.getText().trim();
        String hp = txtHp.getText().trim();
        if (nama.isEmpty() || hp.isEmpty() || cbMember.getValue() == null) {
            throw new IllegalArgumentException("Nama, No. HP, dan membership wajib diisi");
        }
        if (!hp.matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No. HP harus berupa angka (8-15 digit)");
        }
        return new Pelanggan(id, nama, hp, txtEmail.getText().trim(), cbMember.getValue());
    }

    private void tambah() {
        try {
            dao.insert(bacaForm(0));
            muat(dao.findAll());
            bersih();
            AlertUtil.info("Berhasil", "Pelanggan berhasil ditambahkan");
        } catch (IllegalArgumentException | DataAksesException ex) {
            AlertUtil.error("Gagal Menambah", ex.getMessage());
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            AlertUtil.error("Gagal", "Pilih pelanggan pada tabel terlebih dahulu");
            return;
        }
        try {
            dao.update(bacaForm(idTerpilih));
            muat(dao.findAll());
            bersih();
            AlertUtil.info("Berhasil", "Pelanggan berhasil diubah");
        } catch (IllegalArgumentException | DataAksesException ex) {
            AlertUtil.error("Gagal Mengubah", ex.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            AlertUtil.error("Gagal", "Pilih pelanggan pada tabel terlebih dahulu");
            return;
        }
        if (!AlertUtil.konfirmasi("Hapus pelanggan terpilih?")) return;
        try {
            dao.delete(idTerpilih);
            muat(dao.findAll());
            bersih();
        } catch (DataAksesException ex) {
            AlertUtil.error("Gagal Menghapus", "Pelanggan sudah memiliki riwayat pemesanan atau terjadi kesalahan database");
        }
    }
}
