package dao;

import exception.DataAksesException;
import model.LaporanItem;
import util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LaporanDao {

    public List<LaporanItem> findByPeriode(String tglAwal, String tglAkhir) {
        List<LaporanItem> list = new ArrayList<>();
        String sql = "SELECT d.id_detail, p.id_pemesanan, d.id_tiket, "
                + "DATE_FORMAT(p.tgl_pesan, '%Y-%m-%d %H:%i') AS tgl_pesan, "
                + "pl.nama, pl.no_hp, pl.email, pl.membership, t.jenis, "
                + "d.jumlah, d.harga_satuan, d.subtotal, p.total_bayar "
                + "FROM pemesanan p "
                + "JOIN pelanggan pl ON p.id_pelanggan = pl.id_pelanggan "
                + "JOIN detail_pemesanan d ON d.id_pemesanan = p.id_pemesanan "
                + "JOIN tiket t ON d.id_tiket = t.id_tiket "
                + "WHERE DATE(p.tgl_pesan) BETWEEN ? AND ? ORDER BY p.id_pemesanan, d.id_detail";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tglAwal);
            ps.setString(2, tglAkhir);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new LaporanItem(rs.getInt("id_detail"), rs.getInt("id_pemesanan"),
                            rs.getInt("id_tiket"), rs.getString("tgl_pesan"), rs.getString("nama"),
                            rs.getString("no_hp"), rs.getString("email"), rs.getInt("jumlah"),
                            rs.getString("jenis"), rs.getString("membership"), rs.getInt("harga_satuan"),
                            rs.getInt("subtotal"), rs.getInt("total_bayar")));
                }
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca data laporan", e);
        }
        return list;
    }
}
