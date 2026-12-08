package model;

public class Konser {
    private final int idKonser;
    private final String namaKonser;
    private final String artis;
    private final String venue;
    private final String tglKonser; // format YYYY-MM-DD

    public Konser(int idKonser, String namaKonser, String artis, String venue, String tglKonser) {
        this.idKonser = idKonser;
        this.namaKonser = namaKonser;
        this.artis = artis;
        this.venue = venue;
        this.tglKonser = tglKonser;
    }

    public int getIdKonser() { return idKonser; }
    public String getNamaKonser() { return namaKonser; }
    public String getArtis() { return artis; }
    public String getVenue() { return venue; }
    public String getTglKonser() { return tglKonser; }

    @Override
    public String toString() {
        return namaKonser + " (" + tglKonser + ")";
    }
}
