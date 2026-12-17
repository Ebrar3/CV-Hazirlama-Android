package com.ebrar.cvhazirlama;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_BASE_NAME = "CvTaslakPrefs_Profil_";

    private Spinner spProfilSecimi;
    private ImageView ivProfilFoto;
    private EditText etAdSoyad, etUnvan, etEmail, etTelefon, etKonum, etLinkler, etOzet;
    private Spinner spEgitimSeviyesi, spSablon, spDuzen, spHedefPozisyon;
    private EditText etOkul, etBolum, etMezuniyetYili, etGano;
    private EditText etDeneyimKurum, etDeneyimPozisyon, etDeneyimSure, etDeneyimAciklama, etProjeler, etReferanslar;
    private CheckBox cbJava, cbAndroid, cbPython, cbSqlGit, cbKarekodGoster;
    private ToggleButton tbCiktiDili;
    private EditText etEkYetenekler, etYabanciDil, etOzelAnahtarKelimeler;
    private RadioGroup rgCalismaTipi;

    private int aktifProfilIndex = 0;
    private String aktifFotoYolu = "";
    private boolean profilDegisimiYukleniyor = false;

    private final ActivityResultLauncher<String> fotoSeciciLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            this::secilenFotografiKaydetVeGoster
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bilesenleriBagla();
        spinnerlariHazirla();
        taslakYukle(aktifProfilIndex);

        Button btnFotoSec = findViewById(R.id.btnFotoSec);
        Button btnFotoKaldir = findViewById(R.id.btnFotoKaldir);
        Button btnOrnekDoldur = findViewById(R.id.btnOrnekDoldur);
        Button btnTemizle = findViewById(R.id.btnTemizle);
        Button btnPdfGecmisi = findViewById(R.id.btnPdfGecmisi);
        Button btnOnizleVeOlustur = findViewById(R.id.btnOnizleVeOlustur);

        btnPdfGecmisi.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PdfHistoryActivity.class)));

        btnFotoSec.setOnClickListener(v -> fotoSeciciLauncher.launch("image/*"));

        btnFotoKaldir.setOnClickListener(v -> {
            aktifFotoYolu = "";
            guncelleProfilFotoGorunumu();
            taslakKaydet(aktifProfilIndex);
            Toast.makeText(this, "Profil fotoğrafı kaldırıldı.", Toast.LENGTH_SHORT).show();
        });

        btnOrnekDoldur.setOnClickListener(v -> {
            ornekVeriDoldur(aktifProfilIndex);
            taslakKaydet(aktifProfilIndex);
            Toast.makeText(this, "Seçili profil için örnek CV verileri dolduruldu!", Toast.LENGTH_SHORT).show();
        });

        btnTemizle.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Formu Temizle")
                    .setMessage("Aktif profildeki tüm girilen bilgiler temizlenecek. Emin misiniz?")
                    .setPositiveButton("Evet, Temizle", (dialog, which) -> {
                        formuTemizle();
                        taslakKaydet(aktifProfilIndex);
                        Toast.makeText(this, "Aktif profil formu temizlendi.", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("İptal", null)
                    .show();
        });

        btnOnizleVeOlustur.setOnClickListener(v -> cvOnizlemeyeGec());
    }

    private void bilesenleriBagla() {
        spProfilSecimi = findViewById(R.id.spProfilSecimi);
        ivProfilFoto = findViewById(R.id.ivProfilFoto);

        etAdSoyad = findViewById(R.id.etAdSoyad);
        etUnvan = findViewById(R.id.etUnvan);
        etEmail = findViewById(R.id.etEmail);
        etTelefon = findViewById(R.id.etTelefon);
        etKonum = findViewById(R.id.etKonum);
        etLinkler = findViewById(R.id.etLinkler);
        etOzet = findViewById(R.id.etOzet);

        spEgitimSeviyesi = findViewById(R.id.spEgitimSeviyesi);
        etOkul = findViewById(R.id.etOkul);
        etBolum = findViewById(R.id.etBolum);
        etMezuniyetYili = findViewById(R.id.etMezuniyetYili);
        etGano = findViewById(R.id.etGano);

        etDeneyimKurum = findViewById(R.id.etDeneyimKurum);
        etDeneyimPozisyon = findViewById(R.id.etDeneyimPozisyon);
        etDeneyimSure = findViewById(R.id.etDeneyimSure);
        etDeneyimAciklama = findViewById(R.id.etDeneyimAciklama);
        etProjeler = findViewById(R.id.etProjeler);
        etReferanslar = findViewById(R.id.etReferanslar);

        cbJava = findViewById(R.id.cbJava);
        cbAndroid = findViewById(R.id.cbAndroid);
        cbPython = findViewById(R.id.cbPython);
        cbSqlGit = findViewById(R.id.cbSqlGit);
        cbKarekodGoster = findViewById(R.id.cbKarekodGoster);
        tbCiktiDili = findViewById(R.id.tbCiktiDili);

        tbCiktiDili.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!profilDegisimiYukleniyor) {
                String dilMesaj = isChecked ? "CV başlık dili: English (EN)" : "CV başlık dili: Türkçe (TR)";
                Toast.makeText(MainActivity.this, dilMesaj, Toast.LENGTH_SHORT).show();
            }
        });

        etEkYetenekler = findViewById(R.id.etEkYetenekler);
        etYabanciDil = findViewById(R.id.etYabanciDil);
        etOzelAnahtarKelimeler = findViewById(R.id.etOzelAnahtarKelimeler);
        rgCalismaTipi = findViewById(R.id.rgCalismaTipi);
        spSablon = findViewById(R.id.spSablon);
        spDuzen = findViewById(R.id.spDuzen);
        spHedefPozisyon = findViewById(R.id.spHedefPozisyon);
    }

    private void spinnerlariHazirla() {
        ArrayAdapter<CharSequence> profilAdapter = ArrayAdapter.createFromResource(
                this, R.array.cv_profilleri, android.R.layout.simple_spinner_item);
        profilAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProfilSecimi.setAdapter(profilAdapter);

        spProfilSecimi.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (profilDegisimiYukleniyor || position == aktifProfilIndex) {
                    return;
                }
                taslakKaydet(aktifProfilIndex);
                aktifProfilIndex = position;
                taslakYukle(aktifProfilIndex);
                Toast.makeText(MainActivity.this,
                        parent.getItemAtPosition(position).toString() + " yüklendi.",
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        ArrayAdapter<CharSequence> egitimAdapter = ArrayAdapter.createFromResource(
                this, R.array.egitim_seviyeleri, android.R.layout.simple_spinner_item);
        egitimAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEgitimSeviyesi.setAdapter(egitimAdapter);

        ArrayAdapter<CharSequence> sablonAdapter = ArrayAdapter.createFromResource(
                this, R.array.sablon_listesi, android.R.layout.simple_spinner_item);
        sablonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSablon.setAdapter(sablonAdapter);

        ArrayAdapter<CharSequence> duzenAdapter = ArrayAdapter.createFromResource(
                this, R.array.duzen_listesi, android.R.layout.simple_spinner_item);
        duzenAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDuzen.setAdapter(duzenAdapter);

        ArrayAdapter<CharSequence> hedefAdapter = ArrayAdapter.createFromResource(
                this, R.array.hedef_pozisyonlar, android.R.layout.simple_spinner_item);
        hedefAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spHedefPozisyon.setAdapter(hedefAdapter);
    }

    private void secilenFotografiKaydetVeGoster(Uri uri) {
        if (uri == null) return;
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            Bitmap hamBitmap = BitmapFactory.decodeStream(is);
            if (hamBitmap == null) return;

            Bitmap dairesel = CvBadgeGenerator.olusturDaireselFotograf(hamBitmap, 260);
            File fotoDir = new File(getFilesDir(), "avatars");
            if (!fotoDir.exists()) {
                fotoDir.mkdirs();
            }
            File hedefDosya = new File(fotoDir, "avatar_profil_" + aktifProfilIndex + ".png");
            try (FileOutputStream fos = new FileOutputStream(hedefDosya)) {
                dairesel.compress(Bitmap.CompressFormat.PNG, 95, fos);
            }
            aktifFotoYolu = hedefDosya.getAbsolutePath();
            ivProfilFoto.setImageBitmap(dairesel);
            taslakKaydet(aktifProfilIndex);
            Toast.makeText(this, "Profil fotoğrafı eklendi!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Fotoğraf yüklenemedi: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void guncelleProfilFotoGorunumu() {
        if (aktifFotoYolu != null && !aktifFotoYolu.isEmpty()) {
            File f = new File(aktifFotoYolu);
            if (f.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(aktifFotoYolu);
                if (bmp != null) {
                    ivProfilFoto.setImageBitmap(bmp);
                    return;
                }
            }
        }
        String adSoyad = etAdSoyad.getText().toString().trim();
        int renk = PdfGenerator.getirTemaRengi(spSablon.getSelectedItemPosition());
        ivProfilFoto.setImageBitmap(CvBadgeGenerator.olusturBasHarfAvatari(adSoyad, 160, renk));
    }

    private void cvOnizlemeyeGec() {
        String adSoyad = etAdSoyad.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telefon = etTelefon.getText().toString().trim();
        String okul = etOkul.getText().toString().trim();

        if (adSoyad.isEmpty()) {
            etAdSoyad.setError("Lütfen Ad Soyad giriniz");
            etAdSoyad.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("Lütfen E-posta adresinizi giriniz");
            etEmail.requestFocus();
            return;
        }
        if (telefon.isEmpty()) {
            etTelefon.setError("Lütfen Telefon numaranızı giriniz");
            etTelefon.requestFocus();
            return;
        }
        if (okul.isEmpty()) {
            etOkul.setError("Lütfen Okul/Üniversite adını giriniz");
            etOkul.requestFocus();
            return;
        }

        taslakKaydet(aktifProfilIndex);

        CvModel cv = modeliOlustur();
        Intent intent = new Intent(MainActivity.this, PreviewActivity.class);
        intent.putExtra("cv_data", cv);
        startActivity(intent);
    }

    private CvModel modeliOlustur() {
        CvModel cv = new CvModel();
        cv.adSoyad = etAdSoyad.getText().toString().trim();
        cv.unvan = etUnvan.getText().toString().trim();
        cv.email = etEmail.getText().toString().trim();
        cv.telefon = etTelefon.getText().toString().trim();
        cv.konum = etKonum.getText().toString().trim();
        cv.linkler = etLinkler.getText().toString().trim();
        cv.ozet = etOzet.getText().toString().trim();

        cv.egitimSeviyesi = spEgitimSeviyesi.getSelectedItem().toString();
        cv.okul = etOkul.getText().toString().trim();
        cv.bolum = etBolum.getText().toString().trim();
        cv.mezuniyetYili = etMezuniyetYili.getText().toString().trim();
        cv.gano = etGano.getText().toString().trim();

        cv.deneyimKurum = etDeneyimKurum.getText().toString().trim();
        cv.deneyimPozisyon = etDeneyimPozisyon.getText().toString().trim();
        cv.deneyimSure = etDeneyimSure.getText().toString().trim();
        cv.deneyimAciklama = etDeneyimAciklama.getText().toString().trim();
        cv.projeler = etProjeler.getText().toString().trim();
        cv.referanslar = etReferanslar.getText().toString().trim();

        List<String> secilenYetenekler = new ArrayList<>();
        if (cbJava.isChecked()) secilenYetenekler.add("Java / Kotlin");
        if (cbAndroid.isChecked()) secilenYetenekler.add("Android SDK");
        if (cbPython.isChecked()) secilenYetenekler.add("Python & AI");
        if (cbSqlGit.isChecked()) secilenYetenekler.add("Git & SQL");

        String ekYetenek = etEkYetenekler.getText().toString().trim();
        if (!ekYetenek.isEmpty()) {
            secilenYetenekler.add(ekYetenek);
        }
        cv.yetenekler = String.join(", ", secilenYetenekler);
        cv.yabanciDil = etYabanciDil.getText().toString().trim();

        int seciliRadioId = rgCalismaTipi.getCheckedRadioButtonId();
        if (seciliRadioId != -1) {
            RadioButton rb = findViewById(seciliRadioId);
            cv.calismaTipi = rb.getText().toString();
        }

        cv.fotoYolu = aktifFotoYolu;
        cv.karekodGoster = cbKarekodGoster.isChecked();
        cv.ingilizceCikti = tbCiktiDili.isChecked();
        cv.sablonIndex = spSablon.getSelectedItemPosition();
        cv.duzenIndex = spDuzen.getSelectedItemPosition();
        cv.hedefPozisyonIndex = spHedefPozisyon.getSelectedItemPosition();
        cv.ozelAnahtarKelimeler = etOzelAnahtarKelimeler.getText().toString().trim();
        return cv;
    }

    private void ornekVeriDoldur(int profilIndex) {
        etAdSoyad.setText("Ebrar");
        etEmail.setText("ebrar@ankara.edu.tr");
        etTelefon.setText("+90 555 123 45 67");
        etKonum.setText("Ankara, Türkiye");
        etLinkler.setText("github.com/Ebrar3 | linkedin.com/in/ebrar");

        spEgitimSeviyesi.setSelection(0); // Lisans
        etOkul.setText("Ankara Üniversitesi");
        etBolum.setText("Bilgisayar Mühendisliği");
        etMezuniyetYili.setText("2023 - 2027");
        etGano.setText("3.45 / 4.00");
        etYabanciDil.setText("İngilizce (B2 - İleri Orta)");
        etReferanslar.setText("• Dr. Öğr. Üyesi Refik SAMET - Ankara Üniversitesi Bilgisayar Mühendisliği Bölümü\n• Talep edilmesi halinde ek kurumsal referanslar paylaşılacaktır.");
        cbKarekodGoster.setChecked(true);

        if (profilIndex == 1) {
            // Profil 2: Yapay Zeka & Veri Bilimi
            etUnvan.setText("Yapay Zeka & Makine Öğrenmesi Mühendis Adayı");
            etOzet.setText("Veri bilimi, derin öğrenme ve doğal dil işleme modellerinin geliştirilmesi üzerine odaklanan, Python ekosisteminde uçtan uca yapay zeka çözümleri üreten Bilgisayar Mühendisliği öğrencisi.");
            etDeneyimKurum.setText("Yapay Zeka Araştırma Laboratuvarı");
            etDeneyimPozisyon.setText("Ar-Ge Stajyeri");
            etDeneyimSure.setText("Temmuz 2026 - Eylül 2026");
            etDeneyimAciklama.setText("• Türkçe metin sınıflandırma ve veri ön işleme boru hatları (pipeline) geliştirildi.\n• Model doğruluk metrikleri %14 iyileştirilerek REST servis olarak sunuldu.");
            etProjeler.setText("• Akıllı Kampüs Veri Analizi ve Tahminleme Sistemi (Python, Pandas, Scikit-Learn)\n• İnteraktif CV & Özgeçmiş Kalite Skoru Algoritması");
            cbJava.setChecked(false);
            cbAndroid.setChecked(false);
            cbPython.setChecked(true);
            cbSqlGit.setChecked(true);
            etEkYetenekler.setText("PyTorch, TensorFlow, Veri Analizi, FastAPI, Docker");
            rgCalismaTipi.check(R.id.rbHibrit);
            spSablon.setSelection(1); // Modern Turkuaz
            spDuzen.setSelection(1); // Modern İki Sütun (Sidebar)
            spHedefPozisyon.setSelection(1); // Yapay Zeka & Veri Bilimi
            etOzelAnahtarKelimeler.setText("FastAPI, Docker");
        } else if (profilIndex == 2) {
            // Profil 3: Akademik / Staj Başvurusu
            etUnvan.setText("Bilgisayar Mühendisliği Lisans Öğrencisi");
            etOzet.setText("Ankara Üniversitesi Bilgisayar Mühendisliği bölümünde algoritma tasarımı, mobil sistemler ve yazılım mühendisliği temellerini güçlü akademik başarı ile sürdüren mühendis adayı.");
            etDeneyimKurum.setText("Ankara Üniversitesi Bilgisayar Topluluğu");
            etDeneyimPozisyon.setText("Proje Ekip Üyesi");
            etDeneyimSure.setText("2025 - 2026");
            etDeneyimAciklama.setText("• Öğrenci projeleri kapsamında mobil ve web tabanlı kampüs otomasyon araçları geliştirildi.\n• Teknik eğitim ve algoritma çalışma grupları koordine edildi.");
            etProjeler.setText("• BLM4551 İnteraktif CV Hazırlama Android Uygulaması (Java, Android SDK)\n• Kampüs Yemekhane Bildirim Botu (Python)");
            cbJava.setChecked(true);
            cbAndroid.setChecked(true);
            cbPython.setChecked(true);
            cbSqlGit.setChecked(true);
            etEkYetenekler.setText("Nesne Yönelimli Programlama, Veri Yapıları, Algoritmalar, LaTeX");
            rgCalismaTipi.check(R.id.rbStajyer);
            spSablon.setSelection(2); // Akademik Bordo
            spDuzen.setSelection(0); // Klasik Tek Sütun
            spHedefPozisyon.setSelection(3); // Genel Bilgisayar Mühendisliği
            etOzelAnahtarKelimeler.setText("LaTeX, Algoritma");
        } else {
            // Profil 1: Genel / Mobil Geliştirici
            etUnvan.setText("Bilgisayar Mühendisi Adayı & Mobil Geliştirici");
            etOzet.setText("Ankara Üniversitesi Bilgisayar Mühendisliği bölümünde öğrenim gören, Android mobil uygulama geliştirme, nesne yönelimli programlama ve yazılım mühendisliği alanlarında projeler geliştiren tutkulu mühendis adayı.");
            etDeneyimKurum.setText("Teknokent Yazılım A.Ş.");
            etDeneyimPozisyon.setText("Mobil Yazılım Stajyeri");
            etDeneyimSure.setText("Temmuz 2026 - Eylül 2026");
            etDeneyimAciklama.setText("• Android SDK ve Java kullanılarak kurumsal mobil uygulama ekranları geliştirildi.\n• Vektörel PDF raporlama, yerel veri yönetimi ve Git versiyon kontrol süreçlerinde aktif rol alındı.");
            etProjeler.setText("• İnteraktif CV & Özgeçmiş Hazırlama Android Uygulaması (Java, PdfDocument, Canvas)\n• Kampüs Yemekhane & Bildirim Otomasyon Sistemi (Mobil & Python)");
            cbJava.setChecked(true);
            cbAndroid.setChecked(true);
            cbPython.setChecked(true);
            cbSqlGit.setChecked(true);
            etEkYetenekler.setText("REST API, Material Design, Veri Yapıları ve Algoritmalar");
            rgCalismaTipi.check(R.id.rbTamZamanli);
            spSablon.setSelection(0); // Klasik Mavi
            spDuzen.setSelection(1); // Modern İki Sütun (Sidebar)
            spHedefPozisyon.setSelection(0); // Android / Mobil Geliştirici
            etOzelAnahtarKelimeler.setText("PdfDocument, Canvas");
        }
        guncelleProfilFotoGorunumu();
    }

    private void formuTemizle() {
        aktifFotoYolu = "";
        etAdSoyad.setText("");
        etUnvan.setText("");
        etEmail.setText("");
        etTelefon.setText("");
        etKonum.setText("");
        etLinkler.setText("");
        etOzet.setText("");
        spEgitimSeviyesi.setSelection(0);
        etOkul.setText("");
        etBolum.setText("");
        etMezuniyetYili.setText("");
        etGano.setText("");
        etDeneyimKurum.setText("");
        etDeneyimPozisyon.setText("");
        etDeneyimSure.setText("");
        etDeneyimAciklama.setText("");
        etProjeler.setText("");
        etReferanslar.setText("");
        cbJava.setChecked(false);
        cbAndroid.setChecked(false);
        cbPython.setChecked(false);
        cbSqlGit.setChecked(false);
        cbKarekodGoster.setChecked(true);
        tbCiktiDili.setChecked(false);
        etEkYetenekler.setText("");
        etYabanciDil.setText("");
        etOzelAnahtarKelimeler.setText("");
        rgCalismaTipi.check(R.id.rbTamZamanli);
        spSablon.setSelection(0);
        spDuzen.setSelection(0);
        spHedefPozisyon.setSelection(0);
        guncelleProfilFotoGorunumu();
    }

    private void taslakKaydet(int profilIndex) {
        SharedPreferences prefs = getSharedPreferences(PREFS_BASE_NAME + profilIndex, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("adSoyad", etAdSoyad.getText().toString());
        editor.putString("unvan", etUnvan.getText().toString());
        editor.putString("email", etEmail.getText().toString());
        editor.putString("telefon", etTelefon.getText().toString());
        editor.putString("konum", etKonum.getText().toString());
        editor.putString("linkler", etLinkler.getText().toString());
        editor.putString("ozet", etOzet.getText().toString());
        editor.putInt("egitimSeviyesi", spEgitimSeviyesi.getSelectedItemPosition());
        editor.putString("okul", etOkul.getText().toString());
        editor.putString("bolum", etBolum.getText().toString());
        editor.putString("mezuniyetYili", etMezuniyetYili.getText().toString());
        editor.putString("gano", etGano.getText().toString());
        editor.putString("deneyimKurum", etDeneyimKurum.getText().toString());
        editor.putString("deneyimPozisyon", etDeneyimPozisyon.getText().toString());
        editor.putString("deneyimSure", etDeneyimSure.getText().toString());
        editor.putString("deneyimAciklama", etDeneyimAciklama.getText().toString());
        editor.putString("projeler", etProjeler.getText().toString());
        editor.putString("referanslar", etReferanslar.getText().toString());
        editor.putBoolean("cbJava", cbJava.isChecked());
        editor.putBoolean("cbAndroid", cbAndroid.isChecked());
        editor.putBoolean("cbPython", cbPython.isChecked());
        editor.putBoolean("cbSqlGit", cbSqlGit.isChecked());
        editor.putBoolean("cbKarekodGoster", cbKarekodGoster.isChecked());
        editor.putBoolean("ingilizceCikti", tbCiktiDili.isChecked());
        editor.putString("ekYetenekler", etEkYetenekler.getText().toString());
        editor.putString("yabanciDil", etYabanciDil.getText().toString());
        editor.putString("ozelAnahtarKelimeler", etOzelAnahtarKelimeler.getText().toString());
        editor.putString("fotoYolu", aktifFotoYolu);
        editor.putInt("sablon", spSablon.getSelectedItemPosition());
        editor.putInt("duzen", spDuzen.getSelectedItemPosition());
        editor.putInt("hedefPozisyon", spHedefPozisyon.getSelectedItemPosition());
        editor.apply();
    }

    private void taslakYukle(int profilIndex) {
        profilDegisimiYukleniyor = true;
        SharedPreferences prefs = getSharedPreferences(PREFS_BASE_NAME + profilIndex, MODE_PRIVATE);

        // İlk sürümdeki tekli "CvTaslakPrefs" verisi varsa 0. profile otomatik taşı
        if (!prefs.contains("adSoyad") && profilIndex == 0) {
            SharedPreferences eskiPrefs = getSharedPreferences("CvTaslakPrefs", MODE_PRIVATE);
            if (eskiPrefs.contains("adSoyad")) {
                 prefs = eskiPrefs;
            }
        }

        if (!prefs.contains("adSoyad")) {
            formuTemizle();
            profilDegisimiYukleniyor = false;
            return;
        }

        etAdSoyad.setText(prefs.getString("adSoyad", ""));
        etUnvan.setText(prefs.getString("unvan", ""));
        etEmail.setText(prefs.getString("email", ""));
        etTelefon.setText(prefs.getString("telefon", ""));
        etKonum.setText(prefs.getString("konum", ""));
        etLinkler.setText(prefs.getString("linkler", ""));
        etOzet.setText(prefs.getString("ozet", ""));
        spEgitimSeviyesi.setSelection(prefs.getInt("egitimSeviyesi", 0));
        etOkul.setText(prefs.getString("okul", ""));
        etBolum.setText(prefs.getString("bolum", ""));
        etMezuniyetYili.setText(prefs.getString("mezuniyetYili", ""));
        etGano.setText(prefs.getString("gano", ""));
        etDeneyimKurum.setText(prefs.getString("deneyimKurum", ""));
        etDeneyimPozisyon.setText(prefs.getString("deneyimPozisyon", ""));
        etDeneyimSure.setText(prefs.getString("deneyimSure", ""));
        etDeneyimAciklama.setText(prefs.getString("deneyimAciklama", ""));
        etProjeler.setText(prefs.getString("projeler", ""));
        etReferanslar.setText(prefs.getString("referanslar", ""));
        cbJava.setChecked(prefs.getBoolean("cbJava", false));
        cbAndroid.setChecked(prefs.getBoolean("cbAndroid", false));
        cbPython.setChecked(prefs.getBoolean("cbPython", false));
        cbSqlGit.setChecked(prefs.getBoolean("cbSqlGit", false));
        cbKarekodGoster.setChecked(prefs.getBoolean("cbKarekodGoster", true));
        tbCiktiDili.setChecked(prefs.getBoolean("ingilizceCikti", false));
        etEkYetenekler.setText(prefs.getString("ekYetenekler", ""));
        etYabanciDil.setText(prefs.getString("yabanciDil", ""));
        etOzelAnahtarKelimeler.setText(prefs.getString("ozelAnahtarKelimeler", ""));
        aktifFotoYolu = prefs.getString("fotoYolu", "");
        spSablon.setSelection(prefs.getInt("sablon", 0));
        spDuzen.setSelection(prefs.getInt("duzen", 0));
        spHedefPozisyon.setSelection(prefs.getInt("hedefPozisyon", 0));

        guncelleProfilFotoGorunumu();
        profilDegisimiYukleniyor = false;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_ornek_doldur) {
            ornekVeriDoldur(aktifProfilIndex);
            taslakKaydet(aktifProfilIndex);
            Toast.makeText(this, "Örnek CV verileri dolduruldu!", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_pdf_gecmisi) {
            startActivity(new Intent(MainActivity.this, PdfHistoryActivity.class));
            return true;
        } else if (id == R.id.menu_hakkinda) {
            CvDatabaseHelper db = new CvDatabaseHelper(this);
            int kayitSayisi = db.toplamKayitSayisi();
            db.close();
            new AlertDialog.Builder(this)
                    .setTitle("CV Hazırlama Uygulaması")
                    .setMessage("Ankara Üniversitesi Mühendislik Fakültesi\n"
                            + "Bilgisayar Mühendisliği Bölümü\n"
                            + "BLM4551 Mobil Cihazlar için Android İşletim Sistemi\n\n"
                            + "SQLite Veritabanındaki Kayıtlı PDF Sayısı: " + kayitSayisi + "\n"
                            + "Aktif Aktivite Sayısı: 3 (Main, Preview, PdfHistory)")
                    .setPositiveButton("Tamam", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onPause() {
        super.onPause();
        taslakKaydet(aktifProfilIndex);
    }
}
