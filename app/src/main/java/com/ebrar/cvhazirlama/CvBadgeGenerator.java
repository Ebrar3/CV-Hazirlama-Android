package com.ebrar.cvhazirlama;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Harici kütüphane kullanmadan:
 * 1) Kullanıcının iletişim ve GitHub/LinkedIn bağlantılarından deterministik,
 *    SHA-256 özetleme (hash) tabanlı 21x21 Dijital Doğrulama Karekodu (Matrix Badge) üreten,
 * 2) Seçilen profil fotoğrafını dairesel çerçeveli (circular crop) hale getiren,
 * 3) Fotoğraf seçilmediğinde ad-soyad baş harflerinden profesyonel monogram avatar çizen
 * yardımcı görüntü işleme ve algoritma sınıfı.
 */
public class CvBadgeGenerator {

    private static final int MATRIX_SIZE = 21; // Standart Versiyon-1 21x21 karekod matrisi

    /**
     * Verilen metinden (Ad Soyad + E-posta + GitHub/LinkedIn) deterministik 21x21 karekod
     * matrisi hesaplar ve Bitmap olarak çizer.
     */
    public static Bitmap olusturDijitalKarekod(String veri, int boyutPx, int koyuRenk) {
        if (veri == null || veri.trim().isEmpty()) {
            veri = "https://github.com/Ebrar3/CV-Hazirlama-Android";
        }

        boolean[][] matris = hesaplaMatris(veri.trim());

        Bitmap bitmap = Bitmap.createBitmap(boyutPx, boyutPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Beyaz arka plan ve ince çerçeve
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.WHITE);
        RectF disCer = new RectF(0, 0, boyutPx, boyutPx);
        canvas.drawRoundRect(disCer, 10f, 10f, bgPaint);

        float padding = boyutPx * 0.08f;
        float icBoyut = boyutPx - (padding * 2);
        float hucreBoyutu = icBoyut / MATRIX_SIZE;

        Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cellPaint.setColor(koyuRenk);
        cellPaint.setStyle(Paint.Style.FILL);

        for (int r = 0; r < MATRIX_SIZE; r++) {
            for (int c = 0; c < MATRIX_SIZE; c++) {
                if (matris[r][c]) {
                    float left = padding + (c * hucreBoyutu);
                    float top = padding + (r * hucreBoyutu);
                    canvas.drawRect(left, top, left + hucreBoyutu + 0.4f, top + hucreBoyutu + 0.4f, cellPaint);
                }
            }
        }

        return bitmap;
    }

    /**
     * 21x21 karekod matrisi üzerinde 3 köşe odaklama karesini (Finder Patterns),
     * zamanlama çizgilerini (Timing Patterns) ve SHA-256 bitlerinden türetilen veri hücrelerini yerleştirir.
     */
    private static boolean[][] hesaplaMatris(String veri) {
        boolean[][] matris = new boolean[MATRIX_SIZE][MATRIX_SIZE];
        boolean[][] rezerve = new boolean[MATRIX_SIZE][MATRIX_SIZE];

        // 3 Köşe Odaklama Deseni (Sol-Üst, Sağ-Üst, Sol-Alt 7x7 Finder Pattern)
        yerlestirFinderPattern(matris, rezerve, 0, 0);
        yerlestirFinderPattern(matris, rezerve, 0, MATRIX_SIZE - 7);
        yerlestirFinderPattern(matris, rezerve, MATRIX_SIZE - 7, 0);

        // Zamanlama çizgileri (6. satır ve 6. sütun)
        for (int i = 8; i < MATRIX_SIZE - 8; i++) {
            matris[6][i] = (i % 2 == 0);
            rezerve[6][i] = true;
            matris[i][6] = (i % 2 == 0);
            rezerve[i][6] = true;
        }

        // SHA-256 özetinden deterministik bit dizisi üret
        byte[] hash = sha256Hesapla(veri);
        int bitIndex = 0;

        for (int r = 0; r < MATRIX_SIZE; r++) {
            for (int c = 0; c < MATRIX_SIZE; c++) {
                if (!rezerve[r][c]) {
                    int bytePos = (bitIndex / 8) % hash.length;
                    int bitPos = bitIndex % 8;
                    boolean bit = ((hash[bytePos] >> bitPos) & 1) == 1;
                    // Ek karıştırma ile görsel yoğunluğu dengele
                    boolean mask = ((r * c + r + c) % 3 == 0);
                    matris[r][c] = bit ^ mask;
                    bitIndex++;
                }
            }
        }

        return matris;
    }

    private static void yerlestirFinderPattern(boolean[][] matris, boolean[][] rezerve, int startR, int startC) {
        for (int r = -1; r <= 7; r++) {
            for (int c = -1; c <= 7; c++) {
                int rr = startR + r;
                int cc = startC + c;
                if (rr >= 0 && rr < MATRIX_SIZE && cc >= 0 && cc < MATRIX_SIZE) {
                    rezerve[rr][cc] = true;
                    if (r >= 0 && r <= 6 && c >= 0 && c <= 6) {
                        boolean disCerceve = (r == 0 || r == 6 || c == 0 || c == 6);
                        boolean icMerkez = (r >= 2 && r <= 4 && c >= 2 && c <= 4);
                        matris[rr][cc] = disCerceve || icMerkez;
                    } else {
                        matris[rr][cc] = false; // Beyaz ayırıcı koridor
                    }
                }
            }
        }
    }

    private static byte[] sha256Hesapla(String girdi) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(girdi.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            return girdi.getBytes(StandardCharsets.UTF_8);
        }
    }

    /**
     * Verilen kaynak Bitmap'i merkezden kare kırparak daire içine alır ve etrafına beyaz çerçeve çizer.
     */
    public static Bitmap olusturDaireselFotograf(Bitmap kaynak, int hedefBoyutPx) {
        if (kaynak == null) return null;

        Bitmap cikti = Bitmap.createBitmap(hedefBoyutPx, hedefBoyutPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(cikti);

        int minKenar = Math.min(kaynak.getWidth(), kaynak.getHeight());
        int cropX = (kaynak.getWidth() - minKenar) / 2;
        int cropY = (kaynak.getHeight() - minKenar) / 2;

        Path daireYolu = new Path();
        float yaricap = hedefBoyutPx / 2f;
        daireYolu.addCircle(yaricap, yaricap, yaricap - 3f, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(daireYolu);
        Rect srcRect = new Rect(cropX, cropY, cropX + minKenar, cropY + minKenar);
        RectF dstRect = new RectF(0, 0, hedefBoyutPx, hedefBoyutPx);
        Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(kaynak, srcRect, dstRect, bitmapPaint);
        canvas.restore();

        // Beyaz kenarlık
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(Color.WHITE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(4f);
        canvas.drawCircle(yaricap, yaricap, yaricap - 3f, borderPaint);

        return cikti;
    }

    /**
     * Kullanıcı fotoğraf seçmediğinde Ad ve Soyadın baş harflerinden dairesel monogram avatar üretir.
     */
    public static Bitmap olusturBasHarfAvatari(String adSoyad, int boyutPx, int temaRengi) {
        Bitmap cikti = Bitmap.createBitmap(boyutPx, boyutPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(cikti);

        float yaricap = boyutPx / 2f;

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.WHITE);
        canvas.drawCircle(yaricap, yaricap, yaricap - 2f, bgPaint);

        Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerPaint.setColor(temaRengi);
        innerPaint.setAlpha(35);
        canvas.drawCircle(yaricap, yaricap, yaricap - 6f, innerPaint);

        String basHarfler = cikarBasHarfler(adSoyad);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(temaRengi);
        textPaint.setTextSize(boyutPx * 0.38f);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);

        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = yaricap - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(basHarfler, yaricap, textY, textPaint);

        return cikti;
    }

    private static String cikarBasHarfler(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            return "CV";
        }
        String[] parcalar = adSoyad.trim().split("\\s+");
        if (parcalar.length == 1) {
            return parcalar[0].substring(0, Math.min(2, parcalar[0].length())).toUpperCase();
        }
        String ilk = parcalar[0].substring(0, 1);
        String son = parcalar[parcalar.length - 1].substring(0, 1);
        return (ilk + son).toUpperCase();
    }
}
