package com.ebrar.cvhazirlama;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Android'in yerleşik SQLite veritabanını (SQLiteOpenHelper) kullanarak
 * oluşturulan CV PDF kayıtlarının geçmişini (Ad Soyad, Şablon, Düzen, Kalite Skoru,
 * ATS Skoru, Dosya Adı, Dosya Yolu ve Tarih) cihazda kalıcı olarak saklayan sınıf.
 */
public class CvDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "cv_hazirlama.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_PDF_HISTORY = "pdf_gecmisi";
    public static final String COL_ID = "id";
    public static final String COL_AD_SOYAD = "ad_soyad";
    public static final String COL_UNVAN = "unvan";
    public static final String COL_SABLON = "sablon";
    public static final String COL_KALITE_SKORU = "kalite_skoru";
    public static final String COL_ATS_SKORU = "ats_skoru";
    public static final String COL_DOSYA_ADI = "dosya_adi";
    public static final String COL_DOSYA_YOLU = "dosya_yolu";
    public static final String COL_TARIH = "tarih";

    public static class PdfRecord {
        public long id;
        public String adSoyad;
        public String unvan;
        public String sablon;
        public int kaliteSkoru;
        public int atsSkoru;
        public String dosyaAdi;
        public String dosyaYolu;
        public long tarih;
    }

    public CvDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableSql = "CREATE TABLE " + TABLE_PDF_HISTORY + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_AD_SOYAD + " TEXT, "
                + COL_UNVAN + " TEXT, "
                + COL_SABLON + " TEXT, "
                + COL_KALITE_SKORU + " INTEGER, "
                + COL_ATS_SKORU + " INTEGER, "
                + COL_DOSYA_ADI + " TEXT, "
                + COL_DOSYA_YOLU + " TEXT, "
                + COL_TARIH + " INTEGER)";
        db.execSQL(createTableSql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PDF_HISTORY);
        onCreate(db);
    }

    /**
     * Oluşturulan bir PDF CV kaydını SQLite veritabanına ekler (INSERT).
     */
    public long kayitEkle(String adSoyad, String unvan, String sablon,
                          int kaliteSkoru, int atsSkoru,
                          String dosyaAdi, String dosyaYolu) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_AD_SOYAD, adSoyad);
        values.put(COL_UNVAN, unvan);
        values.put(COL_SABLON, sablon);
        values.put(COL_KALITE_SKORU, kaliteSkoru);
        values.put(COL_ATS_SKORU, atsSkoru);
        values.put(COL_DOSYA_ADI, dosyaAdi);
        values.put(COL_DOSYA_YOLU, dosyaYolu);
        values.put(COL_TARIH, System.currentTimeMillis());
        return db.insert(TABLE_PDF_HISTORY, null, values);
    }

    /**
     * Tüm kayıtlı PDF geçmişini en yeniden en eskiye sıralı olarak getirir (SELECT).
     */
    public List<PdfRecord> tumKayitlariGetir() {
        List<PdfRecord> liste = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_PDF_HISTORY,
                null,
                null,
                null,
                null,
                null,
                COL_TARIH + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                PdfRecord r = new PdfRecord();
                r.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
                r.adSoyad = cursor.getString(cursor.getColumnIndexOrThrow(COL_AD_SOYAD));
                r.unvan = cursor.getString(cursor.getColumnIndexOrThrow(COL_UNVAN));
                r.sablon = cursor.getString(cursor.getColumnIndexOrThrow(COL_SABLON));
                r.kaliteSkoru = cursor.getInt(cursor.getColumnIndexOrThrow(COL_KALITE_SKORU));
                r.atsSkoru = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ATS_SKORU));
                r.dosyaAdi = cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSYA_ADI));
                r.dosyaYolu = cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSYA_YOLU));
                r.tarih = cursor.getLong(cursor.getColumnIndexOrThrow(COL_TARIH));
                liste.add(r);
            }
            cursor.close();
        }
        return liste;
    }

    /**
     * Belirli bir PDF kaydını ID'sine göre SQLite veritabanından siler (DELETE).
     */
    public void kayitSil(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PDF_HISTORY, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /**
     * Veritabanındaki toplam kayıtlı PDF sayısını döndürür.
     */
    public int toplamKayitSayisi() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PDF_HISTORY, null);
        int sayi = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                sayi = cursor.getInt(0);
            }
            cursor.close();
        }
        return sayi;
    }
}
