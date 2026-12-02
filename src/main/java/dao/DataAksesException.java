package dao;

// Pembungkus SQLException agar layar cukup menangkap satu jenis error
public class DataAksesException extends RuntimeException {
    public DataAksesException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
