package exception;

// Dilempar saat konser yang dipesan tanggalnya sudah lewat (dipakai di fitur pemesanan)
public class KonserKadaluarsaException extends Exception {
    public KonserKadaluarsaException(String pesan) {
        super(pesan);
    }
}
