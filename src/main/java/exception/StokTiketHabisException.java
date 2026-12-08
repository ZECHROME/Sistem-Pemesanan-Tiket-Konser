package exception;

public class StokTiketHabisException extends Exception {
    public StokTiketHabisException(String namaTiket, int diminta, int sisa) {
        super("Stok tiket " + namaTiket + " tidak cukup: diminta " + diminta + ", tersisa " + sisa);
    }
}
