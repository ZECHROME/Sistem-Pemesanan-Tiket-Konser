package exception;

public class DataAksesException extends RuntimeException {
    public DataAksesException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
