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
 * İki farklı sayfa düzenini destekler:
 *  - duzenIndex == 0: Klasik Tek Sütunlu Kurumsal Düzen
 *  - duzenIndex == 1: Modern İki Sütunlu (Sidebar) Düzen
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

        if (cv.duzenIndex == 1) {
            cizModernIkiSutunDuzen(canvas, cv);
        } else {
            cizKlasikTekSutunDuzen(canvas, cv);
        }

        document.finishPage(page);
        document.writeTo(outputStream);
        document.close();
    }

    /**
     * Düzen 0: Klasik Tek Sütunlu Kurumsal A4 CV
     */
    private static void cizKlasikTekSutunDuzen(Canvas canvas, CvModel cv) {
        int temaRengi = getirTemaRengi(cv.sablonIndex);

        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, A4_WIDTH, A4_HEIGHT, bgPaint);

        // Üst Başlık Bandı (Header)
        Paint headerPaint = new Paint();
        headerPaint.setColor(temaRengi);
        int headerHeight = 132;
        canvas.drawRect(0, 0, A4_WIDTH, headerHeight, headerPaint);

        // Sol Üst: Profil Fotoğrafı veya Baş Harf Monogram Avatarı
        Bitmap avatarBmp = getirAvatarBitmap(cv, temaRengi);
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
            canvas.drawText(cv.ingilizceCikti ? "DIGITAL VERIFY" : "DİJİTAL KAREKOD", A4_WIDTH - MARGIN - 37, 109, qrLabelPaint);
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
        String unvanMetni = cv.unvan.isEmpty() ? "Bilgisayar Mühendisi" : cv.unvan;
        if (!cv.calismaTipi.isEmpty()) {
            unvanMetni += "  •  " + cv.calismaTipi;
        }
        canvas.drawText(unvanMetni, textStartX, 66, titlePaint);

        // İletişim Bilgileri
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
        boolean en = cv.ingilizceCikti;

        if (!cv.ozet.trim().isEmpty()) {
            currentY = cizBolumBasligi(canvas, en ? "PROFESSIONAL SUMMARY" : "PROFESYONEL ÖZET", temaRengi, MARGIN, A4_WIDTH - MARGIN, currentY);
            currentY = cizParagraf(canvas, cv.ozet, MARGIN, currentY, contentWidth, 10.5f, Color.parseColor("#1E293B"), false);
            currentY += 14;
        }

        currentY = cizBolumBasligi(canvas, en ? "EDUCATION" : "EĞİTİM BİLGİLERİ", temaRengi, MARGIN, A4_WIDTH - MARGIN, currentY);
        currentY = cizEgitimIcerigi(canvas, cv, MARGIN, currentY, contentWidth);
        currentY += 14;

        if (!cv.deneyimKurum.trim().isEmpty() || !cv.deneyimAciklama.trim().isEmpty()) {
            currentY = cizBolumBasligi(canvas, en ? "WORK & INTERNSHIP EXPERIENCE" : "İŞ VE STAJ DENEYİMİ", temaRengi, MARGIN, A4_WIDTH - MARGIN, currentY);
            currentY = cizDeneyimIcerigi(canvas, cv, MARGIN, currentY, contentWidth);
            currentY += 14;
        }

        if (!cv.projeler.trim().isEmpty()) {
            currentY = cizBolumBasligi(canvas, en ? "PROJECTS & CERTIFICATIONS" : "PROJELER VE SERTİFİKALAR", temaRengi, MARGIN, A4_WIDTH - MARGIN, currentY);
            currentY = cizParagraf(canvas, cv.projeler, MARGIN, currentY, contentWidth, 10f, Color.parseColor("#1E293B"), false);
            currentY += 14;
        }

        currentY = cizBolumBasligi(canvas, en ? "TECHNICAL SKILLS & LANGUAGES" : "TEKNİK YETENEKLER VE YABANCI DİL", temaRengi, MARGIN, A4_WIDTH - MARGIN, currentY);
        if (!cv.yetenekler.trim().isEmpty()) {
            currentY = cizParagraf(canvas, (en ? "Technical Skills: " : "Teknik Yetenekler: ") + cv.yetenekler, MARGIN, currentY, contentWidth, 10f, Color.parseColor("#0F172A"), false);
            currentY += 3;
        }
        if (!cv.yabanciDil.trim().isEmpty()) {
            currentY = cizParagraf(canvas, (en ? "Languages: " : "Yabancı Dil: ") + cv.yabanciDil, MARGIN, currentY, contentWidth, 10f, Color.parseColor("#0F172A"), false);
            currentY += 3;
        }
        if (!cv.calismaTipi.trim().isEmpty()) {
            currentY = cizParagraf(canvas, (en ? "Work Preference: " : "Çalışma Tercihi: ") + cv.calismaTipi, MARGIN, currentY, contentWidth, 10f, Color.parseColor("#475569"), false);
        }
        currentY += 14;

        currentY = cizBolumBasligi(canvas, en ? "REFERENCES" : "REFERANSLAR", temaRengi, MARGIN, A4_WIDTH - MARGIN, currentY);
        String refMetni = cv.referanslar.trim().isEmpty()
                ? (en ? "References available upon request." : "Talep edilmesi halinde referans bilgileri paylaşılacaktır.")
                : cv.referanslar;
        cizParagraf(canvas, refMetni, MARGIN, currentY, contentWidth, 10f, Color.parseColor("#1E293B"), false);

        cizAltBilgi(canvas, cv, MARGIN);
    }

    /**
     * Düzen 1: Modern İki Sütunlu (Sol Renkli Sidebar + Sağ Beyaz İçerik) A4 CV
     */
    private static void cizModernIkiSutunDuzen(Canvas canvas, CvModel cv) {
        int temaRengi = getirTemaRengi(cv.sablonIndex);
        int sidebarWidth = 195;

        // Arka plan beyaz
        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, A4_WIDTH, A4_HEIGHT, bgPaint);

        // Sol Sidebar Bandı
        Paint sidebarPaint = new Paint();
        sidebarPaint.setColor(temaRengi);
        canvas.drawRect(0, 0, sidebarWidth, A4_HEIGHT, sidebarPaint);

        int sideMargin = 18;
        int sideContentWidth = sidebarWidth - (sideMargin * 2);
        int sideY = 32;

        // Sidebar: Ortalanmış Avatar
        Bitmap avatarBmp = getirAvatarBitmap(cv, temaRengi);
        Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        float avatarSize = 86f;
        float avatarLeft = (sidebarWidth - avatarSize) / 2f;
        canvas.drawBitmap(avatarBmp, null, new RectF(avatarLeft, sideY, avatarLeft + avatarSize, sideY + avatarSize), imgPaint);
        sideY += (int) avatarSize + 20;

        boolean en = cv.ingilizceCikti;

        // Sidebar: İletişim
        sideY = cizSidebarBaslik(canvas, en ? "CONTACT" : "İLETİŞİM", sideMargin, sidebarWidth - sideMargin, sideY);
        if (!cv.email.isEmpty()) {
            sideY = cizParagraf(canvas, (en ? "Email:\n" : "E-posta:\n") + cv.email, sideMargin, sideY, sideContentWidth, 9.2f, Color.parseColor("#E2E8F0"), false);
            sideY += 4;
        }
        if (!cv.telefon.isEmpty()) {
            sideY = cizParagraf(canvas, (en ? "Phone:\n" : "Telefon:\n") + cv.telefon, sideMargin, sideY, sideContentWidth, 9.2f, Color.parseColor("#E2E8F0"), false);
            sideY += 4;
        }
        if (!cv.konum.isEmpty()) {
            sideY = cizParagraf(canvas, (en ? "Location:\n" : "Konum:\n") + cv.konum, sideMargin, sideY, sideContentWidth, 9.2f, Color.parseColor("#E2E8F0"), false);
            sideY += 4;
        }
        if (!cv.linkler.isEmpty()) {
            sideY = cizParagraf(canvas, (en ? "Links:\n" : "Bağlantılar:\n") + cv.linkler, sideMargin, sideY, sideContentWidth, 9f, Color.parseColor("#CBD5E1"), false);
        }
        sideY += 16;

        // Sidebar: Teknik Yetenekler
        if (!cv.yetenekler.trim().isEmpty()) {
            sideY = cizSidebarBaslik(canvas, en ? "TECHNICAL SKILLS" : "TEKNİK YETENEKLER", sideMargin, sidebarWidth - sideMargin, sideY);
            String[] yetenekler = cv.yetenekler.split(",");
            StringBuilder maddeYetenek = new StringBuilder();
            for (String y : yetenekler) {
                String t = y.trim();
                if (!t.isEmpty()) {
                    if (maddeYetenek.length() > 0) maddeYetenek.append("\n");
                    maddeYetenek.append("• ").append(t);
                }
            }
            sideY = cizParagraf(canvas, maddeYetenek.toString(), sideMargin, sideY, sideContentWidth, 9.5f, Color.WHITE, false);
            sideY += 16;
        }

        // Sidebar: Yabancı Diller ve Çalışma Tercihi
        if (!cv.yabanciDil.trim().isEmpty()) {
            sideY = cizSidebarBaslik(canvas, en ? "LANGUAGES" : "YABANCI DİL", sideMargin, sidebarWidth - sideMargin, sideY);
            sideY = cizParagraf(canvas, cv.yabanciDil, sideMargin, sideY, sideContentWidth, 9.5f, Color.parseColor("#E2E8F0"), false);
            sideY += 14;
        }

        if (!cv.calismaTipi.trim().isEmpty()) {
            sideY = cizSidebarBaslik(canvas, en ? "WORK PREFERENCE" : "ÇALIŞMA TERCİHİ", sideMargin, sidebarWidth - sideMargin, sideY);
            cizParagraf(canvas, cv.calismaTipi, sideMargin, sideY, sideContentWidth, 9.5f, Color.parseColor("#E2E8F0"), false);
        }

        // Sidebar Alt: Dijital Karekod
        if (cv.karekodGoster) {
            Bitmap qrBmp = CvBadgeGenerator.olusturDijitalKarekod(cv.getirKarekodVerisi(), 200, temaRengi);
            float qrSize = 76f;
            float qrLeft = (sidebarWidth - qrSize) / 2f;
            float qrTop = A4_HEIGHT - 118f;
            canvas.drawBitmap(qrBmp, null, new RectF(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), imgPaint);

            TextPaint qrLabel = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            qrLabel.setColor(Color.parseColor("#CBD5E1"));
            qrLabel.setTextSize(8f);
            qrLabel.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(en ? "DIGITAL VERIFY" : "DİJİTAL DOĞRULAMA", sidebarWidth / 2f, qrTop + qrSize + 14, qrLabel);
        }

        // Sağ Ana Sütun
        int rightX = sidebarWidth + 24;
        int rightEnd = A4_WIDTH - 28;
        int rightWidth = rightEnd - rightX;
        int rightY = 44;

        // İsim & Ünvan
        String adSoyad = cv.adSoyad.isEmpty() ? "AD SOYAD" : cv.adSoyad.toUpperCase();
        rightY = cizParagraf(canvas, adSoyad, rightX, rightY, rightWidth, 21f, temaRengi, true);

        String unvanMetni = cv.unvan.isEmpty() ? (en ? "Computer Engineer" : "Bilgisayar Mühendisi") : cv.unvan;
        rightY = cizParagraf(canvas, unvanMetni, rightX, rightY + 2, rightWidth, 12f, Color.parseColor("#475569"), false);

        // Vurgu çizgisi
        Paint accentLine = new Paint();
        accentLine.setColor(temaRengi);
        accentLine.setStrokeWidth(2.5f);
        canvas.drawLine(rightX, rightY + 6, rightX + 64, rightY + 6, accentLine);
        rightY += 24;

        // Özet
        if (!cv.ozet.trim().isEmpty()) {
            rightY = cizBolumBasligi(canvas, en ? "PROFESSIONAL SUMMARY" : "PROFESYONEL ÖZET", temaRengi, rightX, rightEnd, rightY);
            rightY = cizParagraf(canvas, cv.ozet, rightX, rightY, rightWidth, 10f, Color.parseColor("#1E293B"), false);
            rightY += 14;
        }

        // Eğitim
        rightY = cizBolumBasligi(canvas, en ? "EDUCATION" : "EĞİTİM BİLGİLERİ", temaRengi, rightX, rightEnd, rightY);
        rightY = cizEgitimIcerigi(canvas, cv, rightX, rightY, rightWidth);
        rightY += 14;

        // İş ve Staj Deneyimi
        if (!cv.deneyimKurum.trim().isEmpty() || !cv.deneyimAciklama.trim().isEmpty()) {
            rightY = cizBolumBasligi(canvas, en ? "WORK & INTERNSHIP EXPERIENCE" : "İŞ VE STAJ DENEYİMİ", temaRengi, rightX, rightEnd, rightY);
            rightY = cizDeneyimIcerigi(canvas, cv, rightX, rightY, rightWidth);
            rightY += 14;
        }

        // Projeler ve Sertifikalar
        if (!cv.projeler.trim().isEmpty()) {
            rightY = cizBolumBasligi(canvas, en ? "PROJECTS & CERTIFICATIONS" : "PROJELER VE SERTİFİKALAR", temaRengi, rightX, rightEnd, rightY);
            rightY = cizParagraf(canvas, cv.projeler, rightX, rightY, rightWidth, 9.8f, Color.parseColor("#1E293B"), false);
            rightY += 14;
        }

        // Referanslar
        rightY = cizBolumBasligi(canvas, en ? "REFERENCES" : "REFERANSLAR", temaRengi, rightX, rightEnd, rightY);
        String refMetni = cv.referanslar.trim().isEmpty()
                ? (en ? "References available upon request." : "Talep edilmesi halinde referans bilgileri paylaşılacaktır.")
                : cv.referanslar;
        cizParagraf(canvas, refMetni, rightX, rightY, rightWidth, 9.8f, Color.parseColor("#1E293B"), false);

        cizAltBilgi(canvas, cv, rightX);
    }

    private static Bitmap getirAvatarBitmap(CvModel cv, int temaRengi) {
        if (cv.fotoYolu != null && !cv.fotoYolu.isEmpty()) {
            File f = new File(cv.fotoYolu);
            if (f.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(cv.fotoYolu);
                if (bmp != null) return bmp;
            }
        }
        return CvBadgeGenerator.olusturBasHarfAvatari(cv.adSoyad, 180, temaRengi);
    }

    private static int cizEgitimIcerigi(Canvas canvas, CvModel cv, int x, int y, int width) {
        StringBuilder egitimBaslik = new StringBuilder();
        if (!cv.okul.isEmpty()) egitimBaslik.append(cv.okul);
        if (!cv.egitimSeviyesi.isEmpty()) egitimBaslik.append(" (").append(cv.egitimSeviyesi).append(")");
        y = cizParagraf(canvas, egitimBaslik.toString(), x, y, width, 10.8f, Color.parseColor("#0F172A"), true);

        StringBuilder egitimAlt = new StringBuilder();
        if (!cv.bolum.isEmpty()) egitimAlt.append(cv.bolum);
        if (!cv.mezuniyetYili.isEmpty()) {
            if (egitimAlt.length() > 0) egitimAlt.append("  |  ");
            egitimAlt.append(cv.mezuniyetYili);
        }
        if (!cv.gano.isEmpty()) {
            if (egitimAlt.length() > 0) egitimAlt.append("  |  ");
            egitimAlt.append(cv.ingilizceCikti ? "GPA: " : "GANO: ").append(cv.gano);
        }
        if (egitimAlt.length() > 0) {
            y = cizParagraf(canvas, egitimAlt.toString(), x, y, width, 9.8f, Color.parseColor("#475569"), false);
        }
        return y;
    }

    private static int cizDeneyimIcerigi(Canvas canvas, CvModel cv, int x, int y, int width) {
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
            y = cizParagraf(canvas, deneyimBaslik.toString(), x, y, width, 10.8f, Color.parseColor("#0F172A"), true);
        }
        if (!cv.deneyimAciklama.trim().isEmpty()) {
            y = cizParagraf(canvas, cv.deneyimAciklama, x, y + 2, width, 9.8f, Color.parseColor("#334155"), false);
        }
        return y;
    }

    private static void cizAltBilgi(Canvas canvas, CvModel cv, int startX) {
        TextPaint footerPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        footerPaint.setColor(Color.parseColor("#94A3B8"));
        footerPaint.setTextSize(8f);
        String metin = cv.ingilizceCikti
                ? "Generated with CV Builder Android App • Quality Score: %" + cv.hesaplaCvSkoru()
                : "CV Hazırlama Android Uygulaması • Kalite Skoru: %" + cv.hesaplaCvSkoru();
        canvas.drawText(metin, startX, A4_HEIGHT - 20, footerPaint);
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

    /**
     * Uygulama içi "Kayıtlı PDF Geçmişi" için dahili hafızaya (files/pdfs) kalıcı kopya kaydeder.
     */
    public static File kaydetGecmisPdfDosyasi(File filesDir, CvModel cv, String dosyaAdi) throws IOException {
        File pdfDir = new File(filesDir, "pdfs");
        if (!pdfDir.exists()) {
            pdfDir.mkdirs();
        }
        File pdfFile = new File(pdfDir, dosyaAdi);
        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
            olusturPdf(cv, fos);
        }
        return pdfFile;
    }

    private static int cizBolumBasligi(Canvas canvas, String baslik, int renk, int startX, int endX, int y) {
        TextPaint sectionPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        sectionPaint.setColor(renk);
        sectionPaint.setTextSize(11.2f);
        sectionPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(baslik, startX, y, sectionPaint);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#CBD5E1"));
        linePaint.setStrokeWidth(1f);
        canvas.drawLine(startX, y + 5, endX, y + 5, linePaint);

        return y + 16;
    }

    private static int cizSidebarBaslik(Canvas canvas, String baslik, int startX, int endX, int y) {
        TextPaint sectionPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        sectionPaint.setColor(Color.WHITE);
        sectionPaint.setTextSize(10f);
        sectionPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(baslik, startX, y, sectionPaint);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#93C5FD"));
        linePaint.setAlpha(140);
        linePaint.setStrokeWidth(0.8f);
        canvas.drawLine(startX, y + 4, endX, y + 4, linePaint);

        return y + 14;
    }

    private static int cizParagraf(Canvas canvas, String metin, int x, int y, int width, float textSize, int color, boolean bold) {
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
        canvas.translate(x, y);
        staticLayout.draw(canvas);
        canvas.restore();

        return y + staticLayout.getHeight() + 3;
    }
}
