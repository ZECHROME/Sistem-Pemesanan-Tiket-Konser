package id.PesanTiket.tiket.dao;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import id.PesanTiket.tiket.AppConfig;
import id.PesanTiket.tiket.db.Database;
import id.PesanTiket.tiket.model.Konser;
import id.PesanTiket.tiket.model.Pesanan;
import id.PesanTiket.tiket.model.Tiket;
import id.PesanTiket.tiket.model.User;
import id.PesanTiket.tiket.util.AppException;
 
public class PemesananDAO {
 
    /** Menyusun ringkasan pesanan (belum disimpan) termasuk diskon member. */
    public Pesanan buatRingkasan(Konser k, Tiket t, String nama, String noHp, String email, int jumlah)
            throws AppException {
        Pesanan p = new Pesanan();
        p.setIdTiket(t.getId());
        p.setNamaKonser(k.getNama());
        p.setArtis(k.getArtis());
        p.setVenue(k.getVenue());
        p.setTanggalKonser(k.getTanggal());
        p.setJenis(t.getJenis());
        p.setNama(nama);
        p.setNoHp(noHp);
        p.setEmail(email);
        p.setHargaSatuan(t.getHarga());
        p.setJumlah(jumlah);
        try (Connection c = Database.getConnection()) {
            boolean member = adalahMember(c, noHp);
            p.setMember(member);
            p.setDiskon(hitungDiskon(member, p.subtotal()));
        } catch (SQLException e) {
            throw Database.bungkus(e);
        }
        return p;
    }
 
    /**
     * Menyimpan pesanan secara atomik (transaksi):
     * kunci baris tiket, cek stok, simpan pemesanan + detail, kurangi stok.
     * Harga dan diskon dihitung ulang dari database, bukan dari layar.
     */
    public Pesanan simpan(User user, Pesanan draft) throws AppException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int hargaDb;
                int stokDb;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT harga, stok FROM tiket WHERE id_tiket = ? FOR UPDATE")) {
                    ps.setInt(1, draft.getIdTiket());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new AppException("Tiket tidak ditemukan. Muat ulang halaman pemesanan.");
                        }
                        hargaDb = rs.getInt("harga");
                        stokDb = rs.getInt("stok");
                    }
                }
                if (draft.getJumlah() > stokDb) {
                    throw new AppException("Stok tidak mencukupi. Sisa stok tiket ini: " + stokDb);
                }
 
                boolean member = adalahMember(c, draft.getNoHp());
                int subtotal = hargaDb * draft.getJumlah();
                int diskon = hitungDiskon(member, subtotal);
                int total = subtotal - diskon;
 
                int idPemesanan;
                String sqlP = "INSERT INTO pemesanan (id_user, nama, no_hp, email, is_member, diskon, total_bayar) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, user.getId());
                    ps.setString(2, draft.getNama());
                    ps.setString(3, draft.getNoHp());
                    ps.setString(4, draft.getEmail());
                    ps.setBoolean(5, member);
                    ps.setInt(6, diskon);
                    ps.setInt(7, total);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idPemesanan = rs.getInt(1);
                    }
                }
 
                int idDetail;
                String sqlD = "INSERT INTO detail_pemesanan (id_pemesanan, id_tiket, jumlah, harga_satuan, subtotal) "
                            + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sqlD, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idPemesanan);
                    ps.setInt(2, draft.getIdTiket());
                    ps.setInt(3, draft.getJumlah());
                    ps.setInt(4, hargaDb);
                    ps.setInt(5, subtotal);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idDetail = rs.getInt(1);
                    }
                }
 
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE tiket SET stok = stok - ? WHERE id_tiket = ?")) {
                    ps.setInt(1, draft.getJumlah());
                    ps.setInt(2, draft.getIdTiket());
                    ps.executeUpdate();
                }
                c.commit();
 
                draft.setIdPemesanan(idPemesanan);
                draft.setIdDetail(idDetail);
                draft.setHargaSatuan(hargaDb);
                draft.setMember(member);
                draft.setDiskon(diskon);
                return draft;
            } catch (AppException e) {
                c.rollback();
                throw e;
            } catch (SQLException e) {
                c.rollback();
                throw Database.bungkus(e);
            }
        } catch (SQLException e) {
            throw Database.bungkus(e);
        }
    }
 
    private boolean adalahMember(Connection c, String noHp) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM member WHERE no_hp = ?")) {
            ps.setString(1, noHp);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
 
    private int hitungDiskon(boolean member, int subtotal) {
        return member ? Math.min(AppConfig.DISKON_MEMBER, subtotal) : 0;
    }
}
