package model;

import java.time.LocalDate;

public class Konser {
    private int idKonser;
    private String namaKonser;
    private String artis;
    private String venue;
    private LocalDate tglKonser;
    private int hargaDasar;
    private int stokReguler;
    private int stokVip;
    private int stokVvip;

    public Konser(int idKonser, String namaKonser, String artis, String venue,
                  LocalDate tglKonser, int hargaDasar,
                  int stokReguler, int stokVip, int stokVvip) {
        this.idKonser = idKonser;
        this.namaKonser = namaKonser;
        this.artis = artis;
        this.venue = venue;
        this.tglKonser = tglKonser;
        this.hargaDasar = hargaDasar;
        this.stokReguler = stokReguler;
        this.stokVip = stokVip;
        this.stokVvip = stokVvip;
    }

    public int getIdKonser() { return idKonser; }
    public String getNamaKonser() { return namaKonser; }
    public String getArtis() { return artis; }
    public String getVenue() { return venue; }
    public LocalDate getTglKonser() { return tglKonser; }
    public int getHargaDasar() { return hargaDasar; }
    public int getStokReguler() { return stokReguler; }
    public int getStokVip() { return stokVip; }
    public int getStokVvip() { return stokVvip; }
    public int getStokTotal() { return stokReguler + stokVip + stokVvip; }

    public void setIdKonser(int idKonser) { this.idKonser = idKonser; }
    public void setStokReguler(int stokReguler) { this.stokReguler = stokReguler; }
    public void setStokVip(int stokVip) { this.stokVip = stokVip; }
    public void setStokVvip(int stokVvip) { this.stokVvip = stokVvip; }
}
