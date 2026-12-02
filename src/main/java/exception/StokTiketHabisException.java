package exception;

// Dilempar saat jumlah pesanan lebih besar dari stok (dipakai di fitur pemesanan)
public class StokTiketHabisException extends Exception {
    public StokTiketHabisException(String pesan) {
        super(pesan);
    }
}
