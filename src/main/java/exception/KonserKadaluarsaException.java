package exception;

public class KonserKadaluarsaException extends Exception {
    public KonserKadaluarsaException(String namaKonser, String tglKonser) {
        super("Konser " + namaKonser + " sudah berlalu (tanggal " + tglKonser + "), tiket tidak dapat dipesan");
    }
}
