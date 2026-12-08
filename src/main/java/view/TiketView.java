package view;

import dao.KonserDao;
import dao.TiketDao;
import exception.DataAksesException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import model.Konser;
import model.Tiket;
import util.AlertUtil;
import util.TabelUtil;

import java.util.List;

public class TiketView extends Tab {
    private final TiketDao dao = new TiketDao();
    private final KonserDao konserDao = new KonserDao();
    private final ObservableList<Tiket> data = FXCollections.observableArrayList();
    private final TableView<Tiket> tabel = new TableView<>(data);
    private final ComboBox<Konser> cbKonser = new ComboBox<>();
    private final ComboBox<String> cbJenis =
            new ComboBox<>(FXCollections.observableArrayList("Reguler", "VIP", "VVIP"));
    private final TextField txtHarga = new TextField();
    private final TextField txtStok = new TextField();
    private final TextField txtCari = new TextField();
    private final Label lblHargaJual = new Label("Harga Jual Otomatis: -");
    private final Label lblFasilitas = new Label("Fasilitas: -");
    private int idTerpilih = 0;

    public TiketView() {
        super("Master Tiket");
        setClosable(false);

        tabel.getColumns().addAll(
                TabelUtil.kolom("Konser", "namaKonser"),
                TabelUtil.kolom("Jenis", "jenis"),
                TabelUtil.kolom("Harga Dasar", "hargaDasar"),
                TabelUtil.kolom("Harga Akhir", "hargaAkhir"),
                TabelUtil.kolom("Fasilitas", "fasilitas"),
                TabelUtil.kolom("Stok", "stok"));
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
        cbJenis.setOnAction(e -> tampilInfo());
        txtHarga.textProperty().addListener((obs, lama, baru) -> tampilInfo());

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.setPadding(new Insets(10));
        form.addRow(0, new Label("Konser"), cbKonser);
        form.addRow(1, new Label("Jenis Tiket"), cbJenis);
        form.addRow(2, new Label("Harga Dasar (Rp)"), txtHarga);
        form.addRow(3, new Label("Stok"), txtStok);
        form.add(lblHargaJual, 0, 4, 2, 1);
        form.add(lblFasilitas, 0, 5, 2, 1);
        form.add(new HBox(8, btnTambah, btnUbah, btnHapus), 0, 6, 2, 1);
        form.add(btnBersih, 0, 7, 2, 1);

        HBox cari = new HBox(10, new Label("Cari (konser/jenis):"), txtCari, btnCari, btnSemua);
        cari.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(cari);
        root.setLeft(form);
        root.setCenter(tabel);
        setContent(root);

        // Muat ulang saat tab dibuka agar daftar konser selalu terbaru
        setOnSelectionChanged(e -> {
            if (isSelected()) {
                muatKonser();
                muat(dao.findAll());
            }
        });
        muatKonser();
        muat(dao.findAll());
    }

    // Polimorfisme: harga jual dan fasilitas dihitung oleh subclass Tiket sesuai jenis yang dipilih
    private void tampilInfo() {
        try {
            int harga = Integer.parseInt(txtHarga.getText().trim());
            if (cbJenis.getValue() == null) throw new IllegalArgumentException();
            Tiket t = TiketDao.buat(cbJenis.getValue(), 0, 0, harga, 0);
            lblHargaJual.setText(String.format("Harga Jual Otomatis: Rp%,d", t.hitungHarga()));
            lblFasilitas.setText("Fasilitas: " + t.getFasilitas());
        } catch (IllegalArgumentException e) {
            lblHargaJual.setText("Harga Jual Otomatis: -");
            lblFasilitas.setText("Fasilitas: -");
        }
    }

    private void muatKonser() {
        cbKonser.setItems(FXCollections.observableArrayList(konserDao.findAll()));
    }

    private void muat(List<Tiket> hasil) {
        data.setAll(hasil);
    }

    private void isiForm(Tiket t) {
        if (t == null) {
            idTerpilih = 0;
            return;
        }
        idTerpilih = t.getIdTiket();
        for (Konser k : cbKonser.getItems()) {
            if (k.getIdKonser() == t.getIdKonser()) cbKonser.setValue(k);
        }
        cbJenis.setValue(t.getJenis());
        txtHarga.setText(String.valueOf(t.getHargaDasar()));
        txtStok.setText(String.valueOf(t.getStok()));
    }

    private void bersih() {
        idTerpilih = 0;
        cbKonser.setValue(null);
        cbJenis.setValue(null);
        txtHarga.clear();
        txtStok.clear();
        tabel.getSelectionModel().clearSelection();
    }

    private Tiket bacaForm(int id) {
        if (cbKonser.getValue() == null || cbJenis.getValue() == null) {
            throw new IllegalArgumentException("Konser dan jenis tiket wajib dipilih");
        }
        try {
            int harga = Integer.parseInt(txtHarga.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());
            return TiketDao.buat(cbJenis.getValue(), id, cbKonser.getValue().getIdKonser(), harga, stok);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga dan stok harus berupa angka");
        }
    }

    private void tambah() {
        try {
            dao.insert(bacaForm(0));
            muat(dao.findAll());
            bersih();
            AlertUtil.info("Berhasil", "Tiket berhasil ditambahkan");
        } catch (IllegalArgumentException | DataAksesException ex) {
            AlertUtil.error("Gagal Menambah", ex.getMessage());
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            AlertUtil.error("Gagal", "Pilih tiket pada tabel terlebih dahulu");
            return;
        }
        try {
            dao.update(bacaForm(idTerpilih));
            muat(dao.findAll());
            bersih();
            AlertUtil.info("Berhasil", "Tiket berhasil diubah");
        } catch (IllegalArgumentException | DataAksesException ex) {
            AlertUtil.error("Gagal Mengubah", ex.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            AlertUtil.error("Gagal", "Pilih tiket pada tabel terlebih dahulu");
            return;
        }
        if (!AlertUtil.konfirmasi("Hapus tiket terpilih?")) return;
        try {
            dao.delete(idTerpilih);
            muat(dao.findAll());
            bersih();
        } catch (DataAksesException ex) {
            AlertUtil.error("Gagal Menghapus", "Tiket sudah pernah dipesan atau terjadi kesalahan database");
        }
    }
}
