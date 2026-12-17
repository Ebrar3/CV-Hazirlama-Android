package com.ebrar.cvhazirlama;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Uygulama içinde daha önce oluşturulan ve SQLite veritabanına (cv_hazirlama.db)
 * kaydedilen CV PDF kayıtlarını ListView ile listeleyen, açma / paylaşma / silme
 * işlemleri sunan geçmiş ekranı.
 */
public class PdfHistoryActivity extends AppCompatActivity {

    private static class GecmisOgesi {
        long dbId; // -1 ise yalnızca diskte bulunan eski dosya
        File dosya;
        String gorunenMetin;
    }

    private ListView lvPdfGecmisi;
    private TextView tvBosGecmis;
    private CvDatabaseHelper dbHelper;
    private final List<GecmisOgesi> ogeler = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Kayıtlı CV PDF Geçmişi");
        }

        dbHelper = new CvDatabaseHelper(this);
        lvPdfGecmisi = findViewById(R.id.lvPdfGecmisi);
        tvBosGecmis = findViewById(R.id.tvBosGecmis);

        listeyiYenile();

        lvPdfGecmisi.setOnItemClickListener((parent, view, position, id) -> {
            GecmisOgesi secilen = ogeler.get(position);
            islemMenusuGoster(secilen);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private void listeyiYenile() {
        ogeler.clear();
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", new Locale("tr", "TR"));
        Set<String> eklenenYollar = new HashSet<>();

        // 1. Öncelikle SQLite veritabanından zengin kayıtları çek
        List<CvDatabaseHelper.PdfRecord> dbKayitlari = dbHelper.tumKayitlariGetir();
        for (CvDatabaseHelper.PdfRecord rec : dbKayitlari) {
            File f = new File(rec.dosyaYolu);
            if (f.exists()) {
                long kb = Math.max(1, f.length() / 1024);
                String tarih = sdf.format(new Date(rec.tarih));
                GecmisOgesi oge = new GecmisOgesi();
                oge.dbId = rec.id;
                oge.dosya = f;
                oge.gorunenMetin = rec.adSoyad + " (" + rec.sablon + ")\n"
                        + "CV Skoru: %" + rec.kaliteSkoru + "  •  ATS: %" + rec.atsSkoru + "  •  " + kb + " KB\n"
                        + tarih + "  •  " + rec.dosyaAdi;
                ogeler.add(oge);
                eklenenYollar.add(f.getAbsolutePath());
            } else {
                // Diskten silinmiş kaydı veritabanından da temizle
                dbHelper.kayitSil(rec.id);
            }
        }

        // 2. Veritabanı eklenmeden önce kaydedilmiş dahili PDF dosyaları varsa onları da listele
        File pdfDir = new File(getFilesDir(), "pdfs");
        if (pdfDir.exists() && pdfDir.isDirectory()) {
            File[] dosyalar = pdfDir.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".pdf"));
            if (dosyalar != null) {
                Arrays.sort(dosyalar, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
                for (File f : dosyalar) {
                    if (!eklenenYollar.contains(f.getAbsolutePath())) {
                        long kb = Math.max(1, f.length() / 1024);
                        String tarih = sdf.format(new Date(f.lastModified()));
                        GecmisOgesi oge = new GecmisOgesi();
                        oge.dbId = -1;
                        oge.dosya = f;
                        oge.gorunenMetin = f.getName() + "\n" + tarih + "  •  " + kb + " KB";
                        ogeler.add(oge);
                    }
                }
            }
        }

        if (ogeler.isEmpty()) {
            tvBosGecmis.setVisibility(View.VISIBLE);
            lvPdfGecmisi.setVisibility(View.GONE);
            return;
        }

        tvBosGecmis.setVisibility(View.GONE);
        lvPdfGecmisi.setVisibility(View.VISIBLE);

        List<String> gorunenListe = new ArrayList<>();
        for (GecmisOgesi o : ogeler) {
            gorunenListe.add(o.gorunenMetin);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                gorunenListe
        );
        lvPdfGecmisi.setAdapter(adapter);
    }

    private void islemMenusuGoster(GecmisOgesi oge) {
        String[] secenekler = {"PDF Görüntüle", "Paylaş", "Sil"};
        new AlertDialog.Builder(this)
                .setTitle(oge.dosya.getName())
                .setItems(secenekler, (dialog, which) -> {
                    if (which == 0) {
                        pdfAc(oge.dosya);
                    } else if (which == 1) {
                        pdfPaylas(oge.dosya);
                    } else if (which == 2) {
                        if (oge.dbId != -1) {
                            dbHelper.kayitSil(oge.dbId);
                        }
                        if (oge.dosya.delete() || !oge.dosya.exists()) {
                            Toast.makeText(this, "PDF kaydı silindi.", Toast.LENGTH_SHORT).show();
                            listeyiYenile();
                        }
                    }
                })
                .show();
    }

    private void pdfAc(File dosya) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", dosya);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "PDF Görüntüleyici Seçin"));
        } catch (Exception e) {
            Toast.makeText(this, "PDF açılamadı: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void pdfPaylas(File dosya) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", dosya);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "CV PDF Paylaş"));
        } catch (Exception e) {
            Toast.makeText(this, "PDF paylaşılamadı: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
