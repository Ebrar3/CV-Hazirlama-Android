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
import java.util.List;
import java.util.Locale;

/**
 * Uygulama içinde daha önce oluşturulan ve kaydedilen CV PDF dosyalarını
 * listeleyen, açma / paylaşma / silme işlemleri sunan geçmiş ekranı.
 */
public class PdfHistoryActivity extends AppCompatActivity {

    private ListView lvPdfGecmisi;
    private TextView tvBosGecmis;
    private final List<File> pdfDosyalari = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Kayıtlı CV PDF Geçmişi");
        }

        lvPdfGecmisi = findViewById(R.id.lvPdfGecmisi);
        tvBosGecmis = findViewById(R.id.tvBosGecmis);

        listeyiYenile();

        lvPdfGecmisi.setOnItemClickListener((parent, view, position, id) -> {
            File secilenDosya = pdfDosyalari.get(position);
            islemMenusuGoster(secilenDosya);
        });
    }

    private void listeyiYenile() {
        pdfDosyalari.clear();
        File pdfDir = new File(getFilesDir(), "pdfs");
        if (pdfDir.exists() && pdfDir.isDirectory()) {
            File[] dosyalar = pdfDir.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".pdf"));
            if (dosyalar != null) {
                // En yeniden en eskiye sırala
                Arrays.sort(dosyalar, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));
                pdfDosyalari.addAll(Arrays.asList(dosyalar));
            }
        }

        if (pdfDosyalari.isEmpty()) {
            tvBosGecmis.setVisibility(View.VISIBLE);
            lvPdfGecmisi.setVisibility(View.GONE);
            return;
        }

        tvBosGecmis.setVisibility(View.GONE);
        lvPdfGecmisi.setVisibility(View.VISIBLE);

        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", new Locale("tr", "TR"));
        List<String> gorunenListe = new ArrayList<>();
        for (File f : pdfDosyalari) {
            long kb = Math.max(1, f.length() / 1024);
            String tarih = sdf.format(new Date(f.lastModified()));
            gorunenListe.add(f.getName() + "\n" + tarih + "  •  " + kb + " KB");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                gorunenListe
        );
        lvPdfGecmisi.setAdapter(adapter);
    }

    private void islemMenusuGoster(File dosya) {
        String[] secenekler = {"PDF Görüntüle", "Paylaş", "Sil"};
        new AlertDialog.Builder(this)
                .setTitle(dosya.getName())
                .setItems(secenekler, (dialog, which) -> {
                    if (which == 0) {
                        pdfAc(dosya);
                    } else if (which == 1) {
                        pdfPaylas(dosya);
                    } else if (which == 2) {
                        if (dosya.delete()) {
                            Toast.makeText(this, "PDF silindi.", Toast.LENGTH_SHORT).show();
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
