package com.ebrar.cvhazirlama;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "CvTaslakPrefs";

    private EditText etAdSoyad, etUnvan, etEmail, etTelefon, etKonum, etLinkler, etOzet;
    private Spinner spEgitimSeviyesi, spSablon;
    private EditText etOkul, etBolum, etMezuniyetYili, etGano;
    private EditText etDeneyimKurum, etDeneyimPozisyon, etDeneyimSure, etDeneyimAciklama, etProjeler;
    private CheckBox cbJava, cbAndroid, cbPython, cbSqlGit;
    private EditText etEkYetenekler, etYabanciDil;
    private RadioGroup rgCalismaTipi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bilesenleriBagla();
        spinnerlariHazirla();
        taslakYukle();

        Button btnOrnekDoldur = findViewById(R.id.btnOrnekDoldur);
        Button btnTemizle = findViewById(R.id.btnTemizle);
        Button btnOnizleVeOlustur = findViewById(R.id.btnOnizleVeOlustur);

        btnOrnekDoldur.setOnClickListener(v -> {
            ornekVeriDoldur();
            taslakKaydet();
            Toast.makeText(this, "Örnek CV verileri dolduruldu!", Toast.LENGTH_SHORT).show();
        });

        btnTemizle.setOnClickListener(v -> {
            formuTemizle();
            taslakKaydet();
            Toast.makeText(this, "Form temizlendi.", Toast.LENGTH_SHORT).show();
        });

        btnOnizleVeOlustur.setOnClickListener(v -> cvOnizlemeyeGec());
    }

    private void bilesenleriBagla() {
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

        cbJava = findViewById(R.id.cbJava);
        cbAndroid = findViewById(R.id.cbAndroid);
        cbPython = findViewById(R.id.cbPython);
        cbSqlGit = findViewById(R.id.cbSqlGit);
        etEkYetenekler = findViewById(R.id.etEkYetenekler);
        etYabanciDil = findViewById(R.id.etYabanciDil);
        rgCalismaTipi = findViewById(R.id.rgCalismaTipi);
        spSablon = findViewById(R.id.spSablon);
    }

    private void spinnerlariHazirla() {
        ArrayAdapter<CharSequence> egitimAdapter = ArrayAdapter.createFromResource(
                this, R.array.egitim_seviyeleri, android.R.layout.simple_spinner_item);
        egitimAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEgitimSeviyesi.setAdapter(egitimAdapter);

        ArrayAdapter<CharSequence> sablonAdapter = ArrayAdapter.createFromResource(
                this, R.array.sablon_listesi, android.R.layout.simple_spinner_item);
        sablonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSablon.setAdapter(sablonAdapter);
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

        taslakKaydet();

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

        cv.sablonIndex = spSablon.getSelectedItemPosition();
        return cv;
    }

    private void ornekVeriDoldur() {
        etAdSoyad.setText("Ebrar");
        etUnvan.setText("Bilgisayar Mühendisi Adayı & Mobil Geliştirici");
        etEmail.setText("ebrar@ankara.edu.tr");
        etTelefon.setText("+90 555 123 45 67");
        etKonum.setText("Ankara, Türkiye");
        etLinkler.setText("github.com/Ebrar3 | linkedin.com/in/ebrar");
        etOzet.setText("Ankara Üniversitesi Bilgisayar Mühendisliği bölümünde öğrenim gören, Android mobil uygulama geliştirme, nesne yönelimli programlama ve yazılım mühendisliği alanlarında projeler geliştiren tutkulu mühendis adayı.");

        spEgitimSeviyesi.setSelection(0); // Lisans
        etOkul.setText("Ankara Üniversitesi");
        etBolum.setText("Bilgisayar Mühendisliği");
        etMezuniyetYili.setText("2023 - 2027");
        etGano.setText("3.45 / 4.00");

        etDeneyimKurum.setText("Teknokent Yazılım A.Ş.");
        etDeneyimPozisyon.setText("Yazılım Stajyeri");
        etDeneyimSure.setText("Temmuz 2026 - Eylül 2026");
        etDeneyimAciklama.setText("• Android SDK ve Java kullanılarak kurumsal mobil uygulama ekranları geliştirildi.\n• REST API entegrasyonu, PDF raporlama ve Git versiyon kontrol süreçlerinde aktif rol alındı.");

        etProjeler.setText("• İnteraktif CV & Özgeçmiş Hazırlama Android Uygulaması (Java, PdfDocument, Canvas)\n• Kampüs Yemekhane & Bildirim Otomasyon Sistemi (Python, Mobil)");

        cbJava.setChecked(true);
        cbAndroid.setChecked(true);
        cbPython.setChecked(true);
        cbSqlGit.setChecked(true);
        etEkYetenekler.setText("REST API, Material Design, Veri Yapıları ve Algoritmalar");
        etYabanciDil.setText("İngilizce (B2 - İleri Orta)");
        rgCalismaTipi.check(R.id.rbTamZamanli);
    }

    private void formuTemizle() {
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
        cbJava.setChecked(false);
        cbAndroid.setChecked(false);
        cbPython.setChecked(false);
        cbSqlGit.setChecked(false);
        etEkYetenekler.setText("");
        etYabanciDil.setText("");
        rgCalismaTipi.check(R.id.rbTamZamanli);
        spSablon.setSelection(0);
    }

    private void taslakKaydet() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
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
        editor.putBoolean("cbJava", cbJava.isChecked());
        editor.putBoolean("cbAndroid", cbAndroid.isChecked());
        editor.putBoolean("cbPython", cbPython.isChecked());
        editor.putBoolean("cbSqlGit", cbSqlGit.isChecked());
        editor.putString("ekYetenekler", etEkYetenekler.getText().toString());
        editor.putString("yabanciDil", etYabanciDil.getText().toString());
        editor.putInt("sablon", spSablon.getSelectedItemPosition());
        editor.apply();
    }

    private void taslakYukle() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (!prefs.contains("adSoyad")) {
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
        cbJava.setChecked(prefs.getBoolean("cbJava", false));
        cbAndroid.setChecked(prefs.getBoolean("cbAndroid", false));
        cbPython.setChecked(prefs.getBoolean("cbPython", false));
        cbSqlGit.setChecked(prefs.getBoolean("cbSqlGit", false));
        etEkYetenekler.setText(prefs.getString("ekYetenekler", ""));
        etYabanciDil.setText(prefs.getString("yabanciDil", ""));
        spSablon.setSelection(prefs.getInt("sablon", 0));
    }

    @Override
    protected void onPause() {
        super.onPause();
        taslakKaydet();
    }
}
