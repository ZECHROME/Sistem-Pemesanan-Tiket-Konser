package view;

import dao.KonserDao;
import dao.PelangganDao;
import dao.TiketDao;
import exception.DataAksesException;
import exception.KonserKadaluarsaException;
import exception.StokTiketHabisException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;
import service.PemesananService;
import util.AlertUtil;
import util.TabelUtil;

import java.util.ArrayList;

public class TransaksiView extends Tab {
    private final User user;
    private final PelangganDao pelangganDao = new PelangganDao();
    private final KonserDao konserDao = new KonserDao();
    private final TiketDao tiketDao = new TiketDao();
    private final PemesananService service = new PemesananService();

    private final ObservableList<ItemKeranjang> keranjang = FXCollections.observableArrayList();
    private final TableView<ItemKeranjang> tabel = new TableView<>(keranjang);
    private final ComboBox<Pelanggan> cbPelanggan = new ComboBox<>();
    private final ComboBox<Konser> cbKonser = new ComboBox<>();
    private final ComboBox<Tiket> cbTiket = new ComboBox<>();
    private final TextField txtJumlah = new TextField("1");
    private final Label lblInfo = new Label("Pilih tiket untuk melihat fasilitas dan harga");
    private final Label lblTotal = new Label();
    private final Label lblDiskon = new Label();
    private final Label lblBayar = new Label();

    public TransaksiView(User user) {
        super("Pesan Tiket (Transaksi)");
        this.user = user;
        setClosable(false);

        cbPelanggan.setPrefWidth(250);
        cbKonser.setPrefWidth(250);
        cbTiket.setPrefWidth(250);
        cbPelanggan.setOnAction(e -> hitungRingkasan());
        cbKonser.setOnAction(e -> muatTiket());
        cbTiket.setOnAction(e -> tampilInfo());

        Button btnTambah = new Button("Tambah ke Keranjang");
        Button btnHapusItem = new Button("Hapus Item");
        Button btnBayar = new Button("Bayar / Simpan Pesanan");
        btnTambah.setOnAction(e -> tambahItem());
        btnHapusItem.setOnAction(e -> hapusItem());
        btnBayar.setOnAction(e -> bayar());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.setPadding(new Insets(10));
        form.addRow(0, new Label("Pelanggan"), cbPelanggan);
        form.addRow(1, new Label("Konser"), cbKonser);
        form.addRow(2, new Label("Jenis Tiket"), cbTiket);
        form.addRow(3, new Label("Jumlah"), txtJumlah);
        form.add(lblInfo, 0, 4, 2, 1);
        form.add(new HBox(8, btnTambah, btnHapusItem), 0, 5, 2, 1);

        tabel.getColumns().addAll(
                TabelUtil.kolom("Konser", "namaKonser"),
                TabelUtil.kolom("Jenis", "jenis"),
                TabelUtil.kolom("Harga Satuan", "hargaSatuan"),
                TabelUtil.kolom("Jumlah", "jumlah"),
                TabelUtil.kolom("Subtotal", "subtotal"));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox bawah = new VBox(8, lblTotal, lblDiskon, lblBayar, btnBayar);
        bawah.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(form);
        root.setCenter(tabel);
        root.setBottom(bawah);
        setContent(root);

        setOnSelectionChanged(e -> {
            if (isSelected()) muatData();
        });
        muatData();
        hitungRingkasan();
    }

    private void muatData() {
        cbPelanggan.setItems(FXCollections.observableArrayList(pelangganDao.findAll()));
        cbKonser.setItems(FXCollections.observableArrayList(konserDao.findAll()));
        muatTiket();
    }

    private void muatTiket() {
        Konser k = cbKonser.getValue();
        if (k == null) {
            cbTiket.setItems(FXCollections.observableArrayList());
        } else {
            cbTiket.setItems(FXCollections.observableArrayList(
                    tiketDao.findAll().stream().filter(t -> t.getIdKonser() == k.getIdKonser()).toList()));
        }
        cbTiket.setValue(null);
        lblInfo.setText("Pilih tiket untuk melihat fasilitas dan harga");
    }

    // Polimorfisme: hitungHarga() dan getFasilitas() memberi hasil berbeda sesuai subclass tiket
    private void tampilInfo() {
        Tiket t = cbTiket.getValue();
        if (t == null) return;
        lblInfo.setText("Harga Satuan: Rp" + t.hitungHarga() + " | Fasilitas: " + t.getFasilitas()
                + " | Sisa Stok: " + t.getStok());
    }

    private void tambahItem() {
        Tiket t = cbTiket.getValue();
        Konser k = cbKonser.getValue();
        if (t == null || k == null) {
            AlertUtil.error("Gagal", "Pilih konser dan jenis tiket terlebih dahulu");
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
        } catch (NumberFormatException ex) {
            AlertUtil.error("Gagal", "Jumlah harus berupa angka");
            return;
        }
        if (jumlah <= 0) {
            AlertUtil.error("Gagal", "Jumlah harus lebih dari 0");
            return;
        }
        for (ItemKeranjang it : keranjang) {
            if (it.getTiket().getIdTiket() == t.getIdTiket()) {
                it.tambahJumlah(jumlah);
                tabel.refresh();
                hitungRingkasan();
                return;
            }
        }
        keranjang.add(new ItemKeranjang(t, k.getNamaKonser(), jumlah));
        hitungRingkasan();
    }

    private void hapusItem() {
        ItemKeranjang it = tabel.getSelectionModel().getSelectedItem();
        if (it == null) {
            AlertUtil.error("Gagal", "Pilih item keranjang yang akan dihapus");
            return;
        }
        keranjang.remove(it);
        hitungRingkasan();
    }

    private void hitungRingkasan() {
        int total = keranjang.stream().mapToInt(ItemKeranjang::getSubtotal).sum();
        StrategiDiskon strategi = service.pilihDiskon(cbPelanggan.getValue());
        int diskon = strategi.hitungDiskon(total);
        lblTotal.setText(String.format("Subtotal : Rp%,d", total));
        lblDiskon.setText(String.format("Diskon Membership (%s) : Rp%,d", diskon > 0 ? "5%" : "Rp 0", diskon));
        lblBayar.setText(String.format("Total Pembayaran : Rp%,d", total - diskon));
    }

    private void bayar() {
        Pelanggan p = cbPelanggan.getValue();
        if (p == null) {
            AlertUtil.error("Gagal", "Pilih pelanggan terlebih dahulu");
            return;
        }
        try {
            String struk = service.simpanPemesanan(user, p, new ArrayList<>(keranjang));
            AlertUtil.info("Struk Pemesanan Tiket", struk);
            keranjang.clear();
            hitungRingkasan();
            muatTiket();
        } catch (StokTiketHabisException ex) {
            AlertUtil.error("Stok Tiket Habis", ex.getMessage());
        } catch (KonserKadaluarsaException ex) {
            AlertUtil.error("Konser Kadaluarsa", ex.getMessage());
        } catch (IllegalArgumentException | DataAksesException ex) {
            AlertUtil.error("Transaksi Gagal", ex.getMessage());
        }
    }
}
