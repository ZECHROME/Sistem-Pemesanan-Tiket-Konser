package id.PesanTiket.tiket.dao;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import id.PesanTiket.tiket.db.Database;
import id.PesanTiket.tiket.model.JenisTiket;
import id.PesanTiket.tiket.model.LaporanRow;
import id.PesanTiket.tiket.util.AppException;
 
public class LaporanDAO {
 
    /**
     * @param dari     tanggal awal (inklusif)
     * @param sampai   tanggal akhir (inklusif)
     * @param kata     kata kunci nama / No. HP (boleh kosong)
     * @param idUser   bila tidak null, hanya transaksi milik user ini (untuk role USER)
     */
    public List<LaporanRow> cari(LocalDate dari, LocalDate sampai, String kata, Integer idUser)
            throws AppException {
        StringBuilder sql = new StringBuilder(
                "SELECT id_detail, id_pemesanan, id_tiket, nama, no_hp, email, jumlah, jenis, "
              + "is_member, harga_satuan, total_harga FROM v_laporan "
              + "WHERE tgl_pesan >= ? AND tgl_pesan < ? ");
        boolean pakaiKata = kata != null && !kata.trim().isEmpty();
        if (idUser != null) {
            sql.append("AND id_user = ? ");
        }
        if (pakaiKata) {
            sql.append("AND (nama LIKE ? OR no_hp LIKE ?) ");
        }
        sql.append("ORDER BY id_detail");
 
        List<LaporanRow> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setTimestamp(i++, Timestamp.valueOf(dari.atStartOfDay()));
            ps.setTimestamp(i++, Timestamp.valueOf(sampai.plusDays(1).atStartOfDay()));
            if (idUser != null) {
                ps.setInt(i++, idUser);
            }
            if (pakaiKata) {
                String pola = "%" + escapeLike(kata.trim()) + "%";
                ps.setString(i++, pola);
                ps.setString(i++, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new LaporanRow(
                            rs.getInt("id_detail"), rs.getInt("id_pemesanan"), rs.getInt("id_tiket"),
                            rs.getString("nama"), rs.getString("no_hp"), rs.getString("email"),
                            rs.getInt("jumlah"), JenisTiket.valueOf(rs.getString("jenis")),
                            rs.getBoolean("is_member"), rs.getInt("harga_satuan"),
                            rs.getInt("total_harga")));
                }
            }
        } catch (SQLException e) {
            throw Database.bungkus(e);
        }
        return hasil;
    }
 
    private String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
