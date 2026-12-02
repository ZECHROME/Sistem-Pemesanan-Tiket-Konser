package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Konser;
import model.TicketReguler;
import model.TicketVIP;
import model.TicketVVIP;
import model.Tiket;
import util.Koneksi;

// Satu konser selalu punya 3 tiket (REGULER, VIP, VVIP).
// Karena itu insert/update konser ikut menyimpan tiketnya dalam satu transaksi.
public class KonserDao implements Dao<Konser> {

    @Override
    public List<Konser> findAll() {
        return cari("");   // kata kosong = cocok dengan semua data
    }

    public List<Konser> cari(String kata) {
        List<Konser> hasil = new ArrayList<>();
        String sql = "SELECT * FROM konser WHERE nama_konser LIKE ? OR artis LIKE ? OR venue LIKE ? ORDER BY id_konser";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Konser k = new Konser(rs.getInt("id_konser"), rs.getString("nama_konser"),
                            rs.getString("artis"), rs.getString("venue"),
                            rs.getDate("tgl_konser").toLocalDate(),
                            rs.getInt("harga_dasar"), 0, 0, 0);
                    hasil.add(k);
                }
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memuat data konser", e);
        }
        // Setelah daftar konser selesai dibaca, isi stok tiap konser
        for (Konser k : hasil) {
            isiStok(k);
        }
        return hasil;
    }

    @Override
    public void insert(Konser k) {
        String sql = "INSERT INTO konser (nama_konser, artis, venue, tgl_konser, harga_dasar) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);   // mulai transaksi
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, k.getNamaKonser());
                ps.setString(2, k.getArtis());
                ps.setString(3, k.getVenue());
                ps.setDate(4, Date.valueOf(k.getTglKonser()));
                ps.setInt(5, k.getHargaDasar());
                ps.executeUpdate();

                // Ambil id konser yang baru dibuat
                int idBaru = 0;
                try (ResultSet kunci = ps.getGeneratedKeys()) {
                    if (kunci.next()) {
                        idBaru = kunci.getInt(1);
                    }
                }
                k.setIdKonser(idBaru);

                // Simpan 3 tiket
                Tiket[] daftar = buatDaftarTiket();
                int[] stok = { k.getStokReguler(), k.getStokVip(), k.getStokVvip() };
                for (int i = 0; i < daftar.length; i++) {
                    insertTiket(con, idBaru, daftar[i], stok[i], k.getHargaDasar());
                }
                con.commit();           // semua berhasil
            } catch (SQLException e) {
                con.rollback();         // ada yang gagal, batalkan semua
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan konser", e);
        }
    }

    @Override
    public void update(Konser k) {
        String sql = "UPDATE konser SET nama_konser = ?, artis = ?, venue = ?, tgl_konser = ?, harga_dasar = ? WHERE id_konser = ?";
        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, k.getNamaKonser());
                ps.setString(2, k.getArtis());
                ps.setString(3, k.getVenue());
                ps.setDate(4, Date.valueOf(k.getTglKonser()));
                ps.setInt(5, k.getHargaDasar());
                ps.setInt(6, k.getIdKonser());
                ps.executeUpdate();

                Tiket[] daftar = buatDaftarTiket();
                int[] stok = { k.getStokReguler(), k.getStokVip(), k.getStokVvip() };
                for (int i = 0; i < daftar.length; i++) {
                    updateTiket(con, k.getIdKonser(), daftar[i], stok[i], k.getHargaDasar());
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah konser", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM konser WHERE id_konser = ?";   // tiketnya ikut terhapus otomatis
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus konser (mungkin sudah ada pemesanan)", e);
        }
    }

    // ---------- method bantu ----------

    private Tiket[] buatDaftarTiket() {
        Tiket[] daftar = new Tiket[3];
        daftar[0] = new TicketReguler();
        daftar[1] = new TicketVIP();
        daftar[2] = new TicketVVIP();
        return daftar;
    }

    private void insertTiket(Connection con, int idKonser, Tiket t, int stok, int hargaDasar) throws SQLException {
        String sql = "INSERT INTO tiket (id_konser, jenis, harga, stok) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idKonser);
            ps.setString(2, t.getJenis());
            ps.setInt(3, t.hitungHarga(hargaDasar));
            ps.setInt(4, stok);
            ps.executeUpdate();
        }
    }

    private void updateTiket(Connection con, int idKonser, Tiket t, int stok, int hargaDasar) throws SQLException {
        String sql = "UPDATE tiket SET harga = ?, stok = ? WHERE id_konser = ? AND jenis = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, t.hitungHarga(hargaDasar));
            ps.setInt(2, stok);
            ps.setInt(3, idKonser);
            ps.setString(4, t.getJenis());
            ps.executeUpdate();
        }
    }

    private void isiStok(Konser k) {
        String sql = "SELECT jenis, stok FROM tiket WHERE id_konser = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, k.getIdKonser());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String jenis = rs.getString("jenis");
                    int stok = rs.getInt("stok");
                    if (jenis.equals("REGULER")) {
                        k.setStokReguler(stok);
                    } else if (jenis.equals("VIP")) {
                        k.setStokVip(stok);
                    } else {
                        k.setStokVvip(stok);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memuat stok tiket", e);
        }
    }
}
