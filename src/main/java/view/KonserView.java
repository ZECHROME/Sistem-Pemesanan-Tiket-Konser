package view;

import dao.KonserDao;
import exception.DataAksesException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import model.Konser;
import util.AlertUtil;
import util.TabelUtil;

import java.time.LocalDate;
import java.util.List;

public class KonserView extends Tab {
    private final KonserDao dao = new KonserDao();
    private final ObservableList<Konser> data = FXCollections.observableArrayList();
    private final TableView<Konser> tabel = new TableView<>(data);
    private final TextField txtNama = new TextField();
    private final TextField txtArtis = new TextField();
    private final TextField txtVenue = new TextField();
    private final TextField txtCari = new TextField();
    private final DatePicker dpTgl = new DatePicker();
    private int idTerpilih = 0;

    public KonserView() {
        super("Master Konser");
        setClosable(false);

        tabel.getColumns().addAll(
                TabelUtil.kolom("Nama Konser", "namaKonser"),
                TabelUtil.kolom("Artis", "artis"),
                TabelUtil.kolom("Venue", "venue"),
                TabelUtil.kolom("Tanggal", "tglKonser"));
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
        form.addRow(0, new Label("Nama Konser"), txtNama);
        form.addRow(1, new Label("Artis"), txtArtis);
        form.addRow(2, new Label("Venue"), txtVenue);
        form.addRow(3, new Label("Tanggal"), dpTgl);
        form.add(new HBox(8, btnTambah, btnUbah, btnHapus), 0, 4, 2, 1);
        form.add(btnBersih, 0, 5, 2, 1);

        HBox cari = new HBox(10, new Label("Cari (nama/artis):"), txtCari, btnCari, btnSemua);
        cari.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(cari);
        root.setLeft(form);
        root.setCenter(tabel);
        setContent(root);

        muat(dao.findAll());
    }

    private void muat(List<Konser> hasil) {
        data.setAll(hasil);
    }

    private void isiForm(Konser k) {
        if (k == null) {
            idTerpilih = 0;
            return;
        }
        idTerpilih = k.getIdKonser();
        txtNama.setText(k.getNamaKonser());
        txtArtis.setText(k.getArtis());
        txtVenue.setText(k.getVenue());
        dpTgl.setValue(LocalDate.parse(k.getTglKonser()));
    }

    private void bersih() {
        idTerpilih = 0;
        txtNama.clear();
        txtArtis.clear();
        txtVenue.clear();
        dpTgl.setValue(null);
        tabel.getSelectionModel().clearSelection();
    }

    private Konser bacaForm(int id) {
        String nama = txtNama.getText().trim();
        String artis = txtArtis.getText().trim();
        String venue = txtVenue.getText().trim();
        if (nama.isEmpty() || artis.isEmpty() || venue.isEmpty() || dpTgl.getValue() == null) {
            throw new IllegalArgumentException("Semua kolom wajib diisi");
        }
        return new Konser(id, nama, artis, venue, dpTgl.getValue().toString());
    }

    private void tambah() {
        try {
            dao.insert(bacaForm(0));
            muat(dao.findAll());
            bersih();
            AlertUtil.info("Berhasil", "Konser berhasil ditambahkan");
        } catch (IllegalArgumentException | DataAksesException ex) {
            AlertUtil.error("Gagal Menambah", ex.getMessage());
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            AlertUtil.error("Gagal", "Pilih konser pada tabel terlebih dahulu");
            return;
        }
        try {
            dao.update(bacaForm(idTerpilih));
            muat(dao.findAll());
            bersih();
            AlertUtil.info("Berhasil", "Konser berhasil diubah");
        } catch (IllegalArgumentException | DataAksesException ex) {
            AlertUtil.error("Gagal Mengubah", ex.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            AlertUtil.error("Gagal", "Pilih konser pada tabel terlebih dahulu");
            return;
        }
        if (!AlertUtil.konfirmasi("Hapus konser terpilih?")) return;
        try {
            dao.delete(idTerpilih);
            muat(dao.findAll());
            bersih();
        } catch (DataAksesException ex) {
            AlertUtil.error("Gagal Menghapus", "Konser masih memiliki tiket/pemesanan atau terjadi kesalahan database");
        }
    }
}
