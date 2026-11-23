package com.ebrar.cvhazirlama;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Android'in yerleşik PdfDocument ve Canvas sınıfını kullanarak
 * A4 boyutunda (595 x 842 pt) vektörel, yüksek çözünürlüklü PDF CV üreten yardımcı sınıf.
 */
public class PdfGenerator {

    public static final int A4_WIDTH = 595;
    public static final int A4_HEIGHT = 842;
    private static final int MARGIN = 36;

    /**
     * Seçilen şablona göre ana tema rengini döndürür.
     */
    public static int getirTemaRengi(int sablonIndex) {
        if (sablonIndex == 1) {
            return Color.parseColor("#0F766E"); // Modern Turkuaz
        } else if (sablonIndex == 2) {
            return Color.parseColor("#881337"); // Akademik Bordo
        }
        return Color.parseColor("#1E3A8A"); // Klasik Mavi
    }

    /**
     * Verilen OutputStream'e (MediaStore veya yerel dosya) A4 PDF CV yazar.
     */
    public static void olusturPdf(CvModel cv, OutputStream outputStream) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        int temaRengi = getirTemaRengi(cv.sablonIndex);

        // Arka plan beyaz
        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, A4_WIDTH, A4_HEIGHT, bgPaint);

        // Üst Başlık Bandı (Header)
        Paint headerPaint = new Paint();
        headerPaint.setColor(temaRengi);
        int headerHeight = 132;
        canvas.drawRect(0, 0, A4_WIDTH, headerHeight, headerPaint);

        // Sol Üst: Profil Fotoğrafı veya Baş Harf Monogram Avatarı
        Bitmap avatarBmp = null;
        if (cv.fotoYolu != null && !cv.fotoYolu.isEmpty()) {
            File f = new File(cv.fotoYolu);
            if (f.exists()) {
                avatarBmp = BitmapFactory.decodeFile(cv.fotoYolu);
            }
        }
        if (avatarBmp == null) {
            avatarBmp = CvBadgeGenerator.olusturBasHarfAvatari(cv.adSoyad, 180, temaRengi);
        }
        Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        RectF avatarHedef = new RectF(MARGIN, 24, MARGIN + 78, 102);
        canvas.drawBitmap(avatarBmp, null, avatarHedef, imgPaint);

        // Sağ Üst: Dijital Doğrulama Karekodu (Matrix Badge)
        if (cv.karekodGoster) {
            Bitmap qrBmp = CvBadgeGenerator.olusturDijitalKarekod(cv.getirKarekodVerisi(), 200, temaRengi);
            RectF qrHedef = new RectF(A4_WIDTH - MARGIN - 74, 22, A4_WIDTH - MARGIN, 96);
            canvas.drawBitmap(qrBmp, null, qrHedef, imgPaint);

            TextPaint qrLabelPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            qrLabelPaint.setColor(Color.parseColor("#DBEAFE"));
            qrLabelPaint.setTextSize(7.5f);
            qrLabelPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("DİJİTAL KAREKOD", A4_WIDTH - MARGIN - 37, 109, qrLabelPaint);
        }

        int textStartX = MARGIN + 92;

        // İsim Soyisim
        TextPaint namePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        namePaint.setColor(Color.WHITE);
        namePaint.setTextSize(20f);
        namePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        String adSoyad = cv.adSoyad.isEmpty() ? "AD SOYAD" : cv.adSoyad.toUpperCase();
        canvas.drawText(adSoyad, textStartX, 44, namePaint);

        // Ünvan ve Çalışma Tercihi
        TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.parseColor("#E2E8F0"));
        titlePaint.setTextSize(12f);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        String unvanMetni = cv.unvan.isEmpty() ? "Bilgisayar Mühendisi" : cv.unvan;
        if (!cv.calismaTipi.isEmpty()) {
            unvanMetni += "  •  " + cv.calismaTipi;
        }
        canvas.drawText(unvanMetni, textStartX, 66, titlePaint);

        // İletişim Bilgileri (E-posta | Telefon | Konum)
        TextPaint contactPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        contactPaint.setColor(Color.parseColor("#CBD5E1"));
        contactPaint.setTextSize(10f);

        StringBuilder iletisim1 = new StringBuilder();
        if (!cv.email.isEmpty()) iletisim1.append(cv.email);
        if (!cv.telefon.isEmpty()) {
            if (iletisim1.length() > 0) iletisim1.append("   |   ");
            iletisim1.append(cv.telefon);
        }
        if (!cv.konum.isEmpty()) {
            if (iletisim1.length() > 0) iletisim1.append("   |   ");
            iletisim1.append(cv.konum);
        }
        canvas.drawText(iletisim1.toString(), textStartX, 88, contactPaint);

        if (!cv.linkler.isEmpty()) {
            canvas.drawText(cv.linkler, textStartX, 106, contactPaint);
        }

        int currentY = headerHeight + 24;
        int contentWidth = A4_WIDTH - (MARGIN * 2);

        // Bölüm 1: Profesyonel Özet
        if (!cv.ozet.trim().isEmpty()) {
            currentY = cizBolumBasligi(canvas, "PROFESYONEL ÖZET", temaRengi, currentY);
            currentY = cizParagraf(canvas, cv.ozet, currentY, contentWidth, 10.5f, Color.parseColor("#1E293B"), false);
            currentY += 14;
        }

        // Bölüm 2: Eğitim Bilgileri
        currentY = cizBolumBasligi(canvas, "EĞİTİM BİLGİLERİ", temaRengi, currentY);
        StringBuilder egitimBaslik = new StringBuilder();
        if (!cv.okul.isEmpty()) egitimBaslik.append(cv.okul);
        if (!cv.egitimSeviyesi.isEmpty()) egitimBaslik.append(" (").append(cv.egitimSeviyesi).append(")");
        currentY = cizParagraf(canvas, egitimBaslik.toString(), currentY, contentWidth, 11f, Color.parseColor("#0F172A"), true);

        StringBuilder egitimAlt = new StringBuilder();
        if (!cv.bolum.isEmpty()) egitimAlt.append(cv.bolum);
        if (!cv.mezuniyetYili.isEmpty()) {
            if (egitimAlt.length() > 0) egitimAlt.append("  |  ");
            egitimAlt.append(cv.mezuniyetYili);
        }
        if (!cv.gano.isEmpty()) {
            if (egitimAlt.length() > 0) egitimAlt.append("  |  ");
            egitimAlt.append("GANO: ").append(cv.gano);
        }
        if (egitimAlt.length() > 0) {
            currentY = cizParagraf(canvas, egitimAlt.toString(), currentY, contentWidth, 10f, Color.parseColor("#475569"), false);
        }
        currentY += 14;

        // Bölüm 3: İş ve Staj Deneyimi
        if (!cv.deneyimKurum.trim().isEmpty() || !cv.deneyimAciklama.trim().isEmpty()) {
            currentY = cizBolumBasligi(canvas, "İŞ VE STAJ DENEYİMİ", temaRengi, currentY);
            StringBuilder deneyimBaslik = new StringBuilder();
            if (!cv.deneyimPozisyon.isEmpty()) deneyimBaslik.append(cv.deneyimPozisyon);
            if (!cv.deneyimKurum.isEmpty()) {
                if (deneyimBaslik.length() > 0) deneyimBaslik.append(" - ");
                deneyimBaslik.append(cv.deneyimKurum);
            }
            if (!cv.deneyimSure.isEmpty()) {
                deneyimBaslik.append(" (").append(cv.deneyimSure).append(")");
            }
            if (deneyimBaslik.length() > 0) {
                currentY = cizParagraf(canvas, deneyimBaslik.toString(), currentY, contentWidth, 11f, Color.parseColor("#0F172A"), true);
            }
            if (!cv.deneyimAciklama.trim().isEmpty()) {
                currentY = cizParagraf(canvas, cv.deneyimAciklama, currentY + 2, contentWidth, 10f, Color.parseColor("#334155"), false);
            }
            currentY += 14;
        }

        // Bölüm 4: Projeler ve Sertifikalar
        if (!cv.projeler.trim().isEmpty()) {
            currentY = cizBolumBasligi(canvas, "PROJELER VE SERTİFİKALAR", temaRengi, currentY);
            currentY = cizParagraf(canvas, cv.projeler, currentY, contentWidth, 10f, Color.parseColor("#1E293B"), false);
            currentY += 14;
        }

        // Bölüm 5: Teknik Yetenekler ve Yabancı Dil
        currentY = cizBolumBasligi(canvas, "TEKNİK YETENEKLER VE YABANCI DİL", temaRengi, currentY);
        if (!cv.yetenekler.trim().isEmpty()) {
            currentY = cizParagraf(canvas, "Teknik Yetenekler: " + cv.yetenekler, currentY, contentWidth, 10f, Color.parseColor("#0F172A"), false);
            currentY += 3;
        }
        if (!cv.yabanciDil.trim().isEmpty()) {
            currentY = cizParagraf(canvas, "Yabancı Dil: " + cv.yabanciDil, currentY, contentWidth, 10f, Color.parseColor("#0F172A"), false);
            currentY += 3;
        }
        if (!cv.calismaTipi.trim().isEmpty()) {
            currentY = cizParagraf(canvas, "Çalışma Tercihi: " + cv.calismaTipi, currentY, contentWidth, 10f, Color.parseColor("#475569"), false);
        }
        currentY += 14;

        // Bölüm 6: Referanslar
        currentY = cizBolumBasligi(canvas, "REFERANSLAR", temaRengi, currentY);
        String refMetni = cv.referanslar.trim().isEmpty()
                ? "Talep edilmesi halinde referans bilgileri paylaşılacaktır."
                : cv.referanslar;
        cizParagraf(canvas, refMetni, currentY, contentWidth, 10f, Color.parseColor("#1E293B"), false);

        // Alt Bilgi (Footer)
        TextPaint footerPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        footerPaint.setColor(Color.parseColor("#94A3B8"));
        footerPaint.setTextSize(8.5f);
        canvas.drawText("CV Hazırlama Android Uygulaması ile oluşturulmuştur.  •  CV Kalite Skoru: %" + cv.hesaplaCvSkoru(), MARGIN, A4_HEIGHT - 22, footerPaint);

        document.finishPage(page);
        document.writeTo(outputStream);
        document.close();
    }

    /**
     * Paylaşım için önbellekte (cache) geçici PDF dosyası oluşturur.
     */
    public static File olusturGeciciPdfDosyasi(File cacheDir, CvModel cv) throws IOException {
        File pdfDir = new File(cacheDir, "pdfs");
        if (!pdfDir.exists()) {
            pdfDir.mkdirs();
        }
        String temizIsim = cv.adSoyad.replaceAll("[^a-zA-Z0-9ğüşıöçĞÜŞİÖÇ]", "_");
        if (temizIsim.isEmpty()) temizIsim = "Ozgecmis";
        File pdfFile = new File(pdfDir, "CV_" + temizIsim + ".pdf");
        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
            olusturPdf(cv, fos);
        }
        return pdfFile;
    }

    private static int cizBolumBasligi(Canvas canvas, String baslik, int renk, int y) {
        TextPaint sectionPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        sectionPaint.setColor(renk);
        sectionPaint.setTextSize(11.5f);
        sectionPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(baslik, MARGIN, y, sectionPaint);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#CBD5E1"));
        linePaint.setStrokeWidth(1f);
        canvas.drawLine(MARGIN, y + 5, A4_WIDTH - MARGIN, y + 5, linePaint);

        return y + 16;
    }

    private static int cizParagraf(Canvas canvas, String metin, int y, int width, float textSize, int color, boolean bold) {
        TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(color);
        textPaint.setTextSize(textSize);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL));

        StaticLayout staticLayout = StaticLayout.Builder
                .obtain(metin, 0, metin.length(), textPaint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.12f)
                .setIncludePad(false)
                .build();

        canvas.save();
        canvas.translate(MARGIN, y);
        staticLayout.draw(canvas);
        canvas.restore();

        return y + staticLayout.getHeight() + 3;
    }
}
