package id.PesanTiket.tiket.util;
 
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
 
/** Format tampilan: rupiah, tanggal, dan kode ID. */
public final class Format {
 
    public static final DateTimeFormatter TGL_ADMIN =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter TGL_LAPORAN =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter TGL_ISO = DateTimeFormatter.ISO_LOCAL_DATE;
 
    private static final String[] BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
 
    private Format() { }
 
    /** 300000 -> "300.000" */
    public static String angka(long nilai) {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        return new DecimalFormat("#,##0", s).format(nilai);
    }
 
    /** 300000 -> "Rp 300.000" */
    public static String rupiah(long nilai) {
        return "Rp " + angka(nilai);
    }
 
    public static String kodeKonser(int id)    { return String.format("%04d", id); }
    public static String kodeDetail(int id)    { return String.format("%04d", id); }
    public static String kodePemesanan(int id) { return String.format("PMS%03d", id); }
    public static String kodeTiket(int id)     { return String.format("TKT%03d", id); }
 
    public static String namaBulan(int bulan) {
        return BULAN[bulan - 1];
    }
 
    /** Nama file laporan, mis. Laporan_JMK48_01-27_Oktober_2026.pdf */
    public static String namaFileLaporan(LocalDate dari, LocalDate sampai) {
        String isi;
        if (dari.getYear() == sampai.getYear() && dari.getMonth() == sampai.getMonth()) {
            isi = String.format("%02d-%02d_%s_%d", dari.getDayOfMonth(), sampai.getDayOfMonth(),
                    namaBulan(dari.getMonthValue()), dari.getYear());
        } else {
            isi = dari.format(DateTimeFormatter.ofPattern("dd-MM-uuuu")) + "_sd_"
                    + sampai.format(DateTimeFormatter.ofPattern("dd-MM-uuuu"));
        }
        return "Laporan_JMK48_" + isi + ".pdf";
    }
}
