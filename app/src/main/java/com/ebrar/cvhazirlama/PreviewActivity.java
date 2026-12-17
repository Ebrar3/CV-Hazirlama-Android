package com.ebrar.cvhazirlama;

import android.content.ContentValues;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class PreviewActivity extends AppCompatActivity {

    private CvModel cv;
    private final CvPdfBroadcastReceiver pdfReceiver = new CvPdfBroadcastReceiver();

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(CvPdfBroadcastReceiver.ACTION_PDF_OLUSTURULDU);
        ContextCompat.registerReceiver(this, pdfReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(pdfReceiver);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("CV Önizleme ve PDF");
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            cv = getIntent().getSerializableExtra("cv_data", CvModel.class);
        } else {
            @SuppressWarnings("deprecation")
            CvModel ekstra = (CvModel) getIntent().getSerializableExtra("cv_data");
            cv = ekstra;
        }
        if (cv == null) {
            cv = new CvModel();
        }

        onizlemeyiDoldur();

        Button btnDuzenle = findViewById(R.id.btnDuzenle);
        Button btnPdfIndir = findViewById(R.id.btnPdfIndir);
        Button btnPdfPaylas = findViewById(R.id.btnPdfPaylas);

        btnDuzenle.setOnClickListener(v -> finish());
        btnPdfIndir.setOnClickListener(v -> pdfIndirilenlereKaydet());
        btnPdfPaylas.setOnClickListener(v -> pdfPaylas());
    }

    private void onizlemeyiDoldur() {
        int temaRengi = PdfGenerator.getirTemaRengi(cv.sablonIndex);

        // Skor ve Şablon Etiketi
        TextView tvSkorBaslik = findViewById(R.id.tvSkorBaslik);
        TextView tvSablonEtiket = findViewById(R.id.tvSablonEtiket);
        ProgressBar pbSkor = findViewById(R.id.pbSkor);
        TextView tvSkorOneri = findViewById(R.id.tvSkorOneri);

        int skor = cv.hesaplaCvSkoru();
        tvSkorBaslik.setText("CV Tamamlanma ve Kalite Skoru: %" + skor);
        pbSkor.setProgress(skor);
        tvSkorOneri.setText(cv.getirSkorOnerisi());

        String[] sablonlar = {"Klasik Mavi", "Modern Turkuaz", "Akademik Bordo"};
        int idx = (cv.sablonIndex >= 0 && cv.sablonIndex < sablonlar.length) ? cv.sablonIndex : 0;
        String duzenKisa = (cv.duzenIndex == 1) ? "2 Sütun" : "Tek Sütun";
        String dilKisa = cv.ingilizceCikti ? "EN" : "TR";
        tvSablonEtiket.setText(sablonlar[idx] + " • " + duzenKisa + " • " + dilKisa);
        tvSablonEtiket.setTextColor(temaRengi);

        // ATS Anahtar Kelime Uyumluluk Analizi
        TextView tvAtsBaslik = findViewById(R.id.tvAtsBaslik);
        TextView tvAtsDetay = findViewById(R.id.tvAtsDetay);
        AtsAnalyzer.AtsResult ats = AtsAnalyzer.analizEt(cv);
        tvAtsBaslik.setText("ATS Uyumu (" + ats.pozisyonAdi + "): %" + ats.uyumYuzdesi);
        tvAtsBaslik.setTextColor(temaRengi);

        StringBuilder atsDetay = new StringBuilder();
        atsDetay.append(ats.ozetMesaj);
        if (!ats.eslesenler.isEmpty()) {
            atsDetay.append("\nEşleşenler: ").append(String.join(", ", ats.eslesenler));
        }
        if (!ats.eksikler.isEmpty()) {
            atsDetay.append("\nÖnerilen Eksik Kelimeler: ").append(String.join(", ", ats.eksikler));
        }
        tvAtsDetay.setText(atsDetay.toString());

        // CV Kağıdı Üst Başlık ve Tema Renkleri
        LinearLayout layoutCvHeader = findViewById(R.id.layoutCvHeader);
        layoutCvHeader.setBackgroundColor(temaRengi);

        // Avatar veya Monogram Baş Harf
        ImageView ivCvAvatar = findViewById(R.id.ivCvAvatar);
        Bitmap avatarBmp = null;
        if (cv.fotoYolu != null && !cv.fotoYolu.isEmpty()) {
            File f = new File(cv.fotoYolu);
            if (f.exists()) {
                avatarBmp = BitmapFactory.decodeFile(cv.fotoYolu);
            }
        }
        if (avatarBmp == null) {
            avatarBmp = CvBadgeGenerator.olusturBasHarfAvatari(cv.adSoyad, 160, temaRengi);
        }
        ivCvAvatar.setImageBitmap(avatarBmp);

        // Dijital Doğrulama Karekodu (Matrix Badge)
        ImageView ivCvKarekod = findViewById(R.id.ivCvKarekod);
        if (cv.karekodGoster) {
            ivCvKarekod.setVisibility(View.VISIBLE);
            Bitmap qrBmp = CvBadgeGenerator.olusturDijitalKarekod(cv.getirKarekodVerisi(), 160, temaRengi);
            ivCvKarekod.setImageBitmap(qrBmp);
        } else {
            ivCvKarekod.setVisibility(View.GONE);
        }

        TextView tvHeaderOzet = findViewById(R.id.tvHeaderOzet);
        TextView tvHeaderEgitim = findViewById(R.id.tvHeaderEgitim);
        TextView tvHeaderDeneyim = findViewById(R.id.tvHeaderDeneyim);
        TextView tvHeaderProjeler = findViewById(R.id.tvHeaderProjeler);
        TextView tvHeaderYetenekler = findViewById(R.id.tvHeaderYetenekler);
        TextView tvHeaderReferanslar = findViewById(R.id.tvHeaderReferanslar);

        tvHeaderOzet.setTextColor(temaRengi);
        tvHeaderEgitim.setTextColor(temaRengi);
        tvHeaderDeneyim.setTextColor(temaRengi);
        tvHeaderProjeler.setTextColor(temaRengi);
        tvHeaderYetenekler.setTextColor(temaRengi);
        tvHeaderReferanslar.setTextColor(temaRengi);

        if (cv.ingilizceCikti) {
            tvHeaderOzet.setText("PROFESSIONAL SUMMARY");
            tvHeaderEgitim.setText("EDUCATION");
            tvHeaderDeneyim.setText("WORK & INTERNSHIP EXPERIENCE");
            tvHeaderProjeler.setText("PROJECTS & CERTIFICATIONS");
            tvHeaderYetenekler.setText("TECHNICAL SKILLS & LANGUAGES");
            tvHeaderReferanslar.setText("REFERENCES");
        }

        // İçerik Alanları
        TextView tvCvAdSoyad = findViewById(R.id.tvCvAdSoyad);
        TextView tvCvUnvan = findViewById(R.id.tvCvUnvan);
        TextView tvCvIletisim = findViewById(R.id.tvCvIletisim);
        TextView tvCvOzet = findViewById(R.id.tvCvOzet);
        TextView tvCvEgitim = findViewById(R.id.tvCvEgitim);
        TextView tvCvDeneyim = findViewById(R.id.tvCvDeneyim);
        TextView tvCvProjeler = findViewById(R.id.tvCvProjeler);
        TextView tvCvYetenekler = findViewById(R.id.tvCvYetenekler);
        TextView tvCvReferanslar = findViewById(R.id.tvCvReferanslar);

        tvCvAdSoyad.setText(cv.adSoyad.toUpperCase());
        String unvanMetni = cv.unvan.isEmpty() ? "Bilgisayar Mühendisi" : cv.unvan;
        if (!cv.calismaTipi.isEmpty()) {
            unvanMetni += " • " + cv.calismaTipi;
        }
        tvCvUnvan.setText(unvanMetni);

        StringBuilder iletisim = new StringBuilder();
        iletisim.append(cv.email).append(" | ").append(cv.telefon);
        if (!cv.konum.isEmpty()) iletisim.append(" | ").append(cv.konum);
        if (!cv.linkler.isEmpty()) iletisim.append("\n").append(cv.linkler);
        tvCvIletisim.setText(iletisim.toString());

        tvCvOzet.setText(cv.ozet.isEmpty() ? "Belirtilmedi." : cv.ozet);

        StringBuilder egitim = new StringBuilder();
        egitim.append(cv.okul).append(" (").append(cv.egitimSeviyesi).append(")");
        if (!cv.bolum.isEmpty()) egitim.append("\nBölüm: ").append(cv.bolum);
        if (!cv.mezuniyetYili.isEmpty()) egitim.append(" | Dönem: ").append(cv.mezuniyetYili);
        if (!cv.gano.isEmpty()) egitim.append(" | GANO: ").append(cv.gano);
        tvCvEgitim.setText(egitim.toString());

        if (cv.deneyimKurum.isEmpty() && cv.deneyimAciklama.isEmpty()) {
            tvCvDeneyim.setText("Henüz iş veya staj deneyimi eklenmedi.");
        } else {
            StringBuilder deneyim = new StringBuilder();
            if (!cv.deneyimPozisyon.isEmpty()) deneyim.append(cv.deneyimPozisyon);
            if (!cv.deneyimKurum.isEmpty()) {
                if (deneyim.length() > 0) deneyim.append(" - ");
                deneyim.append(cv.deneyimKurum);
            }
            if (!cv.deneyimSure.isEmpty()) deneyim.append(" (").append(cv.deneyimSure).append(")");
            if (!cv.deneyimAciklama.isEmpty()) deneyim.append("\n").append(cv.deneyimAciklama);
            tvCvDeneyim.setText(deneyim.toString());
        }

        tvCvProjeler.setText(cv.projeler.isEmpty() ? "Henüz proje veya sertifika eklenmedi." : cv.projeler);

        StringBuilder yetenekDil = new StringBuilder();
        yetenekDil.append("Teknik Yetenekler: ").append(cv.yetenekler.isEmpty() ? "Belirtilmedi" : cv.yetenekler);
        if (!cv.yabanciDil.isEmpty()) {
            yetenekDil.append("\nYabancı Dil: ").append(cv.yabanciDil);
        }
        tvCvYetenekler.setText(yetenekDil.toString());

        tvCvReferanslar.setText(cv.referanslar.isEmpty()
                ? "Talep edilmesi halinde referans bilgileri paylaşılacaktır."
                : cv.referanslar);
    }

    private void pdfIndirilenlereKaydet() {
        String temizIsim = cv.adSoyad.replaceAll("[^a-zA-Z0-9ğüşıöçĞÜŞİÖÇ]", "_");
        if (temizIsim.isEmpty()) temizIsim = "Ozgecmis";
        String dosyaAdi = "CV_" + temizIsim + "_" + System.currentTimeMillis() + ".pdf";

        try {
            // 1. Uygulama içi geçmiş ekranı için dahili kopyayı kaydet
            File dahiliPdf = PdfGenerator.kaydetGecmisPdfDosyasi(getFilesDir(), cv, dosyaAdi);

            // 2. SQLite Veritabanına (cv_hazirlama.db) meta veriyi kaydet
            String[] sablonlar = {"Klasik Mavi", "Modern Turkuaz", "Akademik Bordo"};
            int sIdx = (cv.sablonIndex >= 0 && cv.sablonIndex < sablonlar.length) ? cv.sablonIndex : 0;
            String sablonBilgi = sablonlar[sIdx]
                    + (cv.duzenIndex == 1 ? " / 2 Sütun" : " / Tek Sütun")
                    + (cv.ingilizceCikti ? " (EN)" : " (TR)");

            int kaliteSkoru = cv.hesaplaCvSkoru();
            int atsSkoru = AtsAnalyzer.analizEt(cv).uyumYuzdesi;

            CvDatabaseHelper dbHelper = new CvDatabaseHelper(this);
            dbHelper.kayitEkle(
                    cv.adSoyad,
                    cv.unvan,
                    sablonBilgi,
                    kaliteSkoru,
                    atsSkoru,
                    dosyaAdi,
                    dahiliPdf.getAbsolutePath()
            );
            dbHelper.close();

            // 3. Cihazın Downloads (İndirilenler) klasörüne MediaStore ile kaydet
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, dosyaAdi);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                        if (os != null) {
                            PdfGenerator.olusturPdf(cv, os);
                        }
                    }
                    Toast.makeText(this, "PDF İndirilenler (Downloads) ve SQLite geçmişine kaydedildi:\n" + dosyaAdi, Toast.LENGTH_LONG).show();
                }
            } else {
                File pdfDir = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "CV_PDFs");
                if (!pdfDir.exists()) pdfDir.mkdirs();
                File pdfFile = new File(pdfDir, dosyaAdi);
                try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
                    PdfGenerator.olusturPdf(cv, fos);
                }
                Toast.makeText(this, "PDF kaydedildi:\n" + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
            }

            // 4. Dinamik BroadcastReceiver'a özel yayın gönder
            Intent broadcastIntent = new Intent(CvPdfBroadcastReceiver.ACTION_PDF_OLUSTURULDU);
            broadcastIntent.setPackage(getPackageName());
            broadcastIntent.putExtra(CvPdfBroadcastReceiver.EXTRA_DOSYA_ADI, dosyaAdi);
            sendBroadcast(broadcastIntent);
        } catch (Exception e) {
            Toast.makeText(this, "PDF kaydedilirken hata oluştu: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void pdfPaylas() {
        try {
            File pdfFile = PdfGenerator.olusturGeciciPdfDosyasi(getCacheDir(), cv);
            Uri uri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    pdfFile
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, cv.adSoyad + " - CV / Özgeçmiş");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "CV PDF Dosyasını Paylaş / Görüntüle"));
        } catch (Exception e) {
            Toast.makeText(this, "PDF paylaşılırken hata oluştu: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
