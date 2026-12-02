package id.PesanTiket.tiket.dao;
 
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import id.PesanTiket.tiket.db.Database;
import id.PesanTiket.tiket.model.JenisTiket;
import id.PesanTiket.tiket.model.Konser;
import id.PesanTiket.tiket.model.Tiket;
import id.PesanTiket.tiket.util.AppException;
 
public class KonserDAO {
 
    private static final String SQL_SEMUA =
            "SELECT k.id_konser, k.nama_konser, k.artis, k.tanggal, k.venue, k.harga_dasar, "
          + "  COALESCE(SUM(CASE WHEN t.jenis = 'REGULER' THEN t.stok END), 0) AS stok_reguler, "
          + "  COALESCE(SUM(CASE WHEN t.jenis = 'VIP'     THEN t.stok END), 0) AS stok_vip, "
          + "  COALESCE(SUM(CASE WHEN t.jenis = 'VVIP'    THEN t.stok END), 0) AS stok_vvip "
          + "FROM konser k LEFT JOIN tiket t ON t.id_konser = k.id_konser "
          + "GROUP BY k.id_konser, k.nama_konser, k.artis, k.tanggal, k.venue, k.harga_dasar "
          + "ORDER BY k.id_konser";
 
    public List<Konser> semua() throws AppException {
        List<Konser> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_SEMUA)) {
            while (rs.next()) {
                Konser k = new Konser();
                k.setId(rs.getInt("id_konser"));
                k.setNama(rs.getString("nama_konser"));
                k.setArtis(rs.getString("artis"));
                k.setTanggal(rs.getDate("tanggal").toLocalDate());
                k.setVenue(rs.getString("venue"));
                k.setHargaDasar(rs.getInt("harga_dasar"));
                k.setStokReguler(rs.getInt("stok_reguler"));
                k.setStokVip(rs.getInt("stok_vip"));
                k.setStokVvip(rs.getInt("stok_vvip"));
                hasil.add(k);
            }
        } catch (SQLException e) {
            throw Database.bungkus(e);
        }
        return hasil;
    }
 
    /** Daftar jenis tiket sebuah konser, urut Reguler, VIP, VVIP. */
    public List<Tiket> tiketUntuk(int idKonser) throws AppException {
        String sql = "SELECT id_tiket, id_konser, jenis, harga, stok FROM tiket "
                   + "WHERE id_konser = ? ORDER BY harga";
        List<Tiket> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idKonser);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Tiket(rs.getInt("id_tiket"), rs.getInt("id_konser"),
                            JenisTiket.valueOf(rs.getString("jenis")),
                            rs.getInt("harga"), rs.getInt("stok")));
                }
            }
        } catch (SQLException e) {
            throw Database.bungkus(e);
        }
        return hasil;
    }
 
    /** Menambah konser + 3 jenis tiket. Bila k.getId() > 0, ID dipakai apa adanya. */
    public int tambah(Konser k) throws AppException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id;
                if (k.getId() > 0) {
                    String sql = "INSERT INTO konser (id_konser, nama_konser, artis, tanggal, venue, harga_dasar) "
                               + "VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setInt(1, k.getId());
                        isiKonser(ps, 2, k);
                        ps.executeUpdate();
                    }
                    id = k.getId();
                } else {
                    String sql = "INSERT INTO konser (nama_konser, artis, tanggal, venue, harga_dasar) "
                               + "VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        isiKonser(ps, 1, k);
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            rs.next();
                            id = rs.getInt(1);
                        }
                    }
                }
                sisipTiket(c, id, JenisTiket.REGULER, k.getHargaDasar(), k.getStokReguler());
                sisipTiket(c, id, JenisTiket.VIP, k.getHargaDasar(), k.getStokVip());
                sisipTiket(c, id, JenisTiket.VVIP, k.getHargaDasar(), k.getStokVvip());
                c.commit();
                return id;
            } catch (SQLException e) {
                c.rollback();
                if (Database.duplikat(e)) {
                    throw new AppException("ID konser " + k.getId() + " sudah digunakan.");
                }
                throw Database.bungkus(e);
            }
        } catch (SQLException e) {
            throw Database.bungkus(e);
        }
    }
 
    /** Mengubah data konser, harga tiket, dan stok tiket. */
    public void update(Konser k) throws AppException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                String sql = "UPDATE konser SET nama_konser = ?, artis = ?, tanggal = ?, venue = ?, "
                           + "harga_dasar = ? WHERE id_konser = ?";
                int baris;
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    isiKonser(ps, 1, k);
                    ps.setInt(6, k.getId());
                    baris = ps.executeUpdate();
                }
                if (baris == 0) {
                    c.rollback();
                    throw new AppException("Konser dengan ID " + k.getId() + " tidak ditemukan.");
                }
                ubahTiket(c, k.getId(), JenisTiket.REGULER, k.getHargaDasar(), k.getStokReguler());
                ubahTiket(c, k.getId(), JenisTiket.VIP, k.getHargaDasar(), k.getStokVip());
                ubahTiket(c, k.getId(), JenisTiket.VVIP, k.getHargaDasar(), k.getStokVvip());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw Database.bungkus(e);
            }
        } catch (SQLException e) {
            throw Database.bungkus(e);
        }
    }
 
    public void hapus(int idKonser) throws AppException {
        String sql = "DELETE FROM konser WHERE id_konser = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idKonser);
            if (ps.executeUpdate() == 0) {
                throw new AppException("Konser dengan ID " + idKonser + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            if (Database.dipakaiTabelLain(e)) {
                throw new AppException("Konser tidak dapat dihapus karena sudah memiliki transaksi pemesanan.");
            }
            throw Database.bungkus(e);
        }
    }
 
    // ---- helper ----
 
    private void isiKonser(PreparedStatement ps, int mulai, Konser k) throws SQLException {
        ps.setString(mulai, k.getNama());
        ps.setString(mulai + 1, k.getArtis());
        ps.setDate(mulai + 2, Date.valueOf(k.getTanggal()));
        ps.setString(mulai + 3, k.getVenue());
        ps.setInt(mulai + 4, k.getHargaDasar());
    }
 
    private void sisipTiket(Connection c, int idKonser, JenisTiket jenis, int hargaDasar, int stok)
            throws SQLException {
        String sql = "INSERT INTO tiket (id_konser, jenis, harga, stok) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idKonser);
            ps.setString(2, jenis.name());
            ps.setInt(3, jenis.hargaDari(hargaDasar));
            ps.setInt(4, stok);
            ps.executeUpdate();
        }
    }
 
    private void ubahTiket(Connection c, int idKonser, JenisTiket jenis, int hargaDasar, int stok)
            throws SQLException {
        String sql = "UPDATE tiket SET harga = ?, stok = ? WHERE id_konser = ? AND jenis = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jenis.hargaDari(hargaDasar));
            ps.setInt(2, stok);
            ps.setInt(3, idKonser);
            ps.setString(4, jenis.name());
            ps.executeUpdate();
        }
    }
}
