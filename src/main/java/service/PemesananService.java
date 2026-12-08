package service;

import dao.KonserDao;
import dao.PemesananDao;
import dao.TiketDao;
import exception.DataAksesException;
import exception.KonserKadaluarsaException;
import exception.StokTiketHabisException;
import model.*;
import util.Koneksi;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PemesananService {
    private final TiketDao tiketDao = new TiketDao();
    private final KonserDao konserDao = new KonserDao();
    private final PemesananDao pemesananDao = new PemesananDao();

    // Pilih strategi diskon sesuai membership pelanggan
    public StrategiDiskon pilihDiskon(Pelanggan pelanggan) {
        if (pelanggan != null && "MEMBER".equals(pelanggan.getMembership())) {
            return new DiskonMember();
        }
        return new DiskonNonMember();
    }

    public String simpanPemesanan(User user, Pelanggan pelanggan, List<ItemKeranjang> keranjang)
            throws StokTiketHabisException, KonserKadaluarsaException {
        if (keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang masih kosong");
        }
        StrategiDiskon strategi = pilihDiskon(pelanggan);

        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false); // mulai transaksi
            try {
                // 1. Validasi tanggal konser & stok
                for (ItemKeranjang it : keranjang) {
                    Tiket t = tiketDao.findByIdForUpdate(con, it.getTiket().getIdTiket())
                            .orElseThrow(() -> new IllegalStateException("Tiket tidak ditemukan"));
                    Konser k = konserDao.findById(con, t.getIdKonser())
                            .orElseThrow(() -> new IllegalStateException("Konser tidak ditemukan"));
                    if (LocalDate.parse(k.getTglKonser()).isBefore(LocalDate.now())) {
                        throw new KonserKadaluarsaException(k.getNamaKonser(), k.getTglKonser());
                    }
                    if (it.getJumlah() > t.getStok()) {
                        throw new StokTiketHabisException(k.getNamaKonser() + " " + t.getJenis(),
                                it.getJumlah(), t.getStok());
                    }
                }

                int totalBelanja = keranjang.stream().mapToInt(ItemKeranjang::getSubtotal).sum();
                int diskon = strategi.hitungDiskon(totalBelanja);
                int totalBayar = totalBelanja - diskon;

                // 2. Simpan header
                int idPemesanan = pemesananDao.insertHeader(con, user.getIdUser(),
                        pelanggan.getIdPelanggan(), totalBayar);

                // 3. Simpan detail & kurangi stok
                for (ItemKeranjang it : keranjang) {
                    pemesananDao.insertDetail(con, idPemesanan, it.getTiket().getIdTiket(),
                            it.getJumlah(), it.getHargaSatuan(), it.getSubtotal());
                    if (tiketDao.kurangiStok(con, it.getTiket().getIdTiket(), it.getJumlah()) == 0) {
                        throw new StokTiketHabisException(it.getNamaKonser() + " " + it.getJenis(),
                                it.getJumlah(), 0);
                    }
                }

                con.commit(); // 4. semua sukses -> permanenkan
                return buatStruk(idPemesanan, user, pelanggan, keranjang, totalBelanja, diskon, totalBayar);
            } catch (Exception e) {
                con.rollback(); // gagal di tengah jalan -> batalkan semua
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan pemesanan", e);
        }
    }

    private String buatStruk(int id, User user, Pelanggan pelanggan, List<ItemKeranjang> keranjang,
                             int totalBelanja, int diskon, int totalBayar) {
        StringBuilder sb = new StringBuilder();
        sb.append("No. Pemesanan : ").append(id).append("\n");
        sb.append("Tanggal       : ").append(LocalDate.now()).append("\n");
        sb.append("Petugas       : ").append(user.getNama()).append("\n");
        sb.append("Pelanggan     : ").append(pelanggan).append("\n");
        sb.append("--------------------------------------\n");
        for (ItemKeranjang it : keranjang) {
            sb.append(String.format("%s %s x%d = Rp%,d%n", it.getNamaKonser(), it.getJenis(),
                    it.getJumlah(), it.getSubtotal()));
        }
        sb.append("--------------------------------------\n");
        sb.append(String.format("Total Belanja : Rp%,d%n", totalBelanja));
        sb.append(String.format("Diskon        : Rp%,d%n", diskon));
        sb.append(String.format("TOTAL BAYAR   : Rp%,d%n", totalBayar));
        return sb.toString();
    }
}
