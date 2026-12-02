package id.PesanTiket.tiket.view;
 
import id.PesanTiket.tiket.AppConfig;
import id.PesanTiket.tiket.MainApp;
import id.PesanTiket.tiket.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
 
/** Kerangka halaman utama: header + TabPane (tab bergantung pada role). */
public class MainView extends BorderPane {
 
    private final Label lblSubjudul = new Label("Pilih konser untuk melihat detailnya");
 
    public MainView(MainApp app, User user) {
        Label judul = new Label(AppConfig.APP_NAME);
        judul.getStyleClass().add("app-title");
        lblSubjudul.getStyleClass().add("subtitle");
        VBox kiri = new VBox(6, judul, lblSubjudul);
 
        Label lblUser = new Label(user.getUsername() + " (" + user.getRole() + ")");
        lblUser.getStyleClass().add("muted");
        Button btnLogout = new Button("Keluar");
        btnLogout.setOnAction(e -> app.tampilkanLogin(null));
        VBox kanan = new VBox(6, lblUser, btnLogout);
        kanan.setAlignment(Pos.CENTER_RIGHT);
 
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        HBox header = new HBox(kiri, pengisi, kanan);
        header.getStyleClass().add("header-box");
        header.setAlignment(Pos.CENTER_LEFT);
 
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
 
        LaporanTab laporan = new LaporanTab(user);
        Tab tabLaporan = new Tab("Laporan", laporan);
 
        if (user.isAdmin()) {
            KonserTab konser = new KonserTab(this::setSubjudul);
            Tab tabKonser = new Tab("Konser", konser);
            tabs.getTabs().addAll(tabKonser, tabLaporan);
            tabKonser.setOnSelectionChanged(e -> { if (tabKonser.isSelected()) konser.muatUlang(); });
        } else {
            PesanTiketTab pesan = new PesanTiketTab(user, this::setSubjudul);
            Tab tabPesan = new Tab("Pesan Tiket", pesan);
            tabs.getTabs().addAll(tabPesan, tabLaporan);
            tabPesan.setOnSelectionChanged(e -> { if (tabPesan.isSelected()) pesan.muatUlang(); });
        }
        tabLaporan.setOnSelectionChanged(e -> { if (tabLaporan.isSelected()) laporan.muatOtomatis(); });
 
        setTop(header);
        setCenter(tabs);
        BorderPane.setMargin(tabs, new Insets(8, 0, 0, 0));
    }
 
    public void setSubjudul(String teks) {
        lblSubjudul.setText(teks);
    }
}
