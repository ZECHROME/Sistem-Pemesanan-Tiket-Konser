package id.PesanTiket.tiket.util;
 
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;

import id.PesanTiket.tiket.AppConfig;
import id.PesanTiket.tiket.model.LaporanRow;
import id.PesanTiket.tiket.model.Pesanan;
 
/** Pembuat file PDF memakai OpenPDF (paket com.lowagie.text). */
public final class PdfExporter {
 
    private static final Font F_JUDUL  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
    private static final Font F_NAMA   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
    private static final Font F_BIASA  = FontFactory.getFont(FontFactory.HELVETICA, 9);
    private static final Font F_TEBAL  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
    private static final Color ABU     = new Color(0xE5, 0xE7, 0xEB);
 
    private PdfExporter() { }
 
    /** Ekspor laporan pemesanan ke PDF (A4 landscape). */
    public static void eksporLaporan(File tujuan, LocalDate dari, LocalDate sampai,
                                     List<LaporanRow> data) throws AppException {
        Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 48);
        try (FileOutputStream out = new FileOutputStream(tujuan)) {
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            writer.setPageEvent(new FooterHalaman("PesanTiket \u00b7 Laporan pemesanan tiket \u00b7 "
                    + LocalDate.now().format(Format.TGL_LAPORAN)));
            doc.open();
 
            tengah(doc, AppConfig.APP_NAME, F_NAMA, 0);
            tengah(doc, "LAPORAN PEMESANAN TIKET", F_JUDUL, 2);
            tengah(doc, "Periode: " + dari.format(Format.TGL_LAPORAN) + " sampai "
                    + sampai.format(Format.TGL_LAPORAN), F_BIASA, 12);
 
            PdfPTable tabel = new PdfPTable(new float[]{7, 12, 8, 19, 16, 7, 9, 14, 16});
            tabel.setWidthPercentage(100);
            tabel.setHeaderRows(1);
            String[] kepala = {"ID Detail", "ID Pemesanan", "ID Tiket", "Nama", "No. HP",
                               "Jumlah", "Jenis", "Harga Satuan", "Total Harga"};
            for (String h : kepala) {
                sel(tabel, h, F_TEBAL, Element.ALIGN_CENTER, ABU);
            }
 
            int tiket = 0;
            long pendapatan = 0;
            Set<Integer> transaksi = new HashSet<>();
            for (LaporanRow r : data) {
                sel(tabel, Format.kodeDetail(r.getIdDetail()), F_BIASA, Element.ALIGN_CENTER, null);
                sel(tabel, Format.kodePemesanan(r.getIdPemesanan()), F_BIASA, Element.ALIGN_CENTER, null);
                sel(tabel, Format.kodeTiket(r.getIdTiket()), F_BIASA, Element.ALIGN_CENTER, null);
                sel(tabel, r.getNama(), F_BIASA, Element.ALIGN_LEFT, null);
                sel(tabel, r.getNoHp(), F_BIASA, Element.ALIGN_CENTER, null);
                sel(tabel, String.valueOf(r.getJumlah()), F_BIASA, Element.ALIGN_CENTER, null);
                sel(tabel, r.getJenis().getLabel(), F_BIASA, Element.ALIGN_CENTER, null);
                sel(tabel, Format.rupiah(r.getHargaSatuan()), F_BIASA, Element.ALIGN_RIGHT, null);
                sel(tabel, Format.rupiah(r.getTotalHarga()), F_BIASA, Element.ALIGN_RIGHT, null);
                tiket += r.getJumlah();
                pendapatan += r.getTotalHarga();
                transaksi.add(r.getIdPemesanan());
            }
 
            // baris total
            // colspan harus diatur SEBELUM sel ditambahkan (addCell menyalin sel)
            sel(tabel, "TOTAL \u00b7 " + transaksi.size() + " TRANSAKSI", F_TEBAL,
                    Element.ALIGN_LEFT, ABU, 5);
            sel(tabel, String.valueOf(tiket), F_TEBAL, Element.ALIGN_CENTER, ABU);
            sel(tabel, "tiket", F_BIASA, Element.ALIGN_CENTER, ABU);
            sel(tabel, "", F_BIASA, Element.ALIGN_CENTER, ABU);
            sel(tabel, Format.rupiah(pendapatan), F_TEBAL, Element.ALIGN_RIGHT, ABU);
            doc.add(tabel);
 
            Paragraph cat = new Paragraph("Ringkasan dihitung dari " + data.size()
                    + " baris transaksi pada periode laporan. Seluruh nominal dalam Rupiah (IDR).",
                    FontFactory.getFont(FontFactory.HELVETICA, 7));
            cat.setSpacingBefore(8);
            doc.add(cat);
            doc.close();
        } catch (DocumentException | IOException e) {
            throw new AppException("Gagal membuat PDF: " + e.getMessage(), e);
        }
    }
 
    /** Ekspor struk satu pesanan ke PDF (A5). */
    public static void eksporStruk(File tujuan, Pesanan p) throws AppException {
        Document doc = new Document(PageSize.A5, 36, 36, 36, 36);
        try (FileOutputStream out = new FileOutputStream(tujuan)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            tengah(doc, "Ringkasan pesanan", F_NAMA, 6);
            tengah(doc, p.getNamaKonser(), F_JUDUL, 2);
            tengah(doc, p.getArtis() + " | " + p.getVenue() + " | "
                    + p.getTanggalKonser().format(Format.TGL_ISO), F_BIASA, 12);
 
            PdfPTable t = new PdfPTable(new float[]{40, 60});
            t.setWidthPercentage(100);
            baris(t, "No. Pesanan", Format.kodePemesanan(p.getIdPemesanan()));
            baris(t, "Jenis tiket", p.getJenis().getLabel());
            baris(t, "Nama", p.getNama());
            baris(t, "No. HP", p.getNoHp());
            baris(t, "Email", p.getEmail());
            baris(t, "Harga satuan", Format.rupiah(p.getHargaSatuan()));
            baris(t, "Jumlah tiket", String.valueOf(p.getJumlah()));
            baris(t, "Diskon Membership", Format.rupiah(p.getDiskon()));
            baris(t, "Total pembayaran", Format.rupiah(p.total()));
            doc.add(t);
            doc.close();
        } catch (DocumentException | IOException e) {
            throw new AppException("Gagal membuat PDF struk: " + e.getMessage(), e);
        }
    }
 
    // ---- helper ----
 
    private static void tengah(Document doc, String teks, Font f, float jarakBawah) throws DocumentException {
        Paragraph p = new Paragraph(teks, f);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(jarakBawah);
        doc.add(p);
    }
 
    private static void sel(PdfPTable t, String teks, Font f, int rata, Color latar) {
        sel(t, teks, f, rata, latar, 1);
    }
 
    private static void sel(PdfPTable t, String teks, Font f, int rata, Color latar, int colspan) {
        PdfPCell c = new PdfPCell(new Phrase(teks, f));
        c.setHorizontalAlignment(rata);
        c.setPadding(5);
        c.setColspan(colspan);
        if (latar != null) {
            c.setBackgroundColor(latar);
        }
        t.addCell(c);
    }
 
    private static void baris(PdfPTable t, String label, String nilai) {
        PdfPCell a = new PdfPCell(new Phrase(label, F_BIASA));
        PdfPCell b = new PdfPCell(new Phrase(nilai, F_TEBAL));
        a.setBorder(0);
        b.setBorder(0);
        b.setHorizontalAlignment(Element.ALIGN_RIGHT);
        a.setPadding(5);
        b.setPadding(5);
        t.addCell(a);
        t.addCell(b);
    }
 
    /** Footer: teks kiri + "Halaman x dari y" di kanan. */
    private static class FooterHalaman extends PdfPageEventHelper {
        private final String teksKiri;
        private PdfTemplate totalHalaman;
        private BaseFont bf;
 
        FooterHalaman(String teksKiri) {
            this.teksKiri = teksKiri;
        }
 
        @Override
        public void onOpenDocument(PdfWriter writer, Document document) {
            try {
                bf = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
            } catch (DocumentException | IOException e) {
                throw new IllegalStateException(e);
            }
            totalHalaman = writer.getDirectContent().createTemplate(30, 12);
        }
 
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            float y = document.bottom() - 20;
            cb.beginText();
            cb.setFontAndSize(bf, 7);
            cb.setTextMatrix(document.left(), y);
            cb.showText(teksKiri);
            cb.endText();
 
            String teks = "Halaman " + writer.getPageNumber() + " dari ";
            float lebar = bf.getWidthPoint(teks, 7);
            float x = document.right() - lebar - 8;
            cb.beginText();
            cb.setFontAndSize(bf, 7);
            cb.setTextMatrix(x, y);
            cb.showText(teks);
            cb.endText();
            cb.addTemplate(totalHalaman, x + lebar, y);
        }
 
        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            totalHalaman.beginText();
            totalHalaman.setFontAndSize(bf, 7);
            totalHalaman.setTextMatrix(0, 0);
            totalHalaman.showText(String.valueOf(writer.getPageNumber() - 1));
            totalHalaman.endText();
        }
    }
}
