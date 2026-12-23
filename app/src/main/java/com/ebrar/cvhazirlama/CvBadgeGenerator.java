package com.ebrar.cvhazirlama;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

// Profil fotoğrafı kırpma ve baş harf avatarı yardımcısı
public class CvBadgeGenerator {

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

        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(Color.WHITE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(4f);
        canvas.drawCircle(yaricap, yaricap, yaricap - 3f, borderPaint);

        return cikti;
    }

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
