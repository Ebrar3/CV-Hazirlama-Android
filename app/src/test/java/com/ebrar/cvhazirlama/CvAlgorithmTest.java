package com.ebrar.cvhazirlama;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * CV Kalite Skoru (CvModel) ve ATS Anahtar Kelime Analiz (AtsAnalyzer)
 * algoritmalarının doğruluğunu doğrulayan JUnit birim testleri.
 */
public class CvAlgorithmTest {

    @Test
    public void bosCvSkoruSifirOlmalidir() {
        CvModel bosCv = new CvModel();
        assertEquals(0, bosCv.hesaplaCvSkoru());
        assertTrue(bosCv.getirSkorOnerisi().startsWith("Öneri:"));
    }

    @Test
    public void tamDoluCvSkoruYuzOlmalidir() {
        CvModel cv = new CvModel();
        cv.adSoyad = "Ebrar";
        cv.unvan = "Bilgisayar Mühendisi";
        cv.email = "ebrar@ankara.edu.tr";
        cv.telefon = "+90 555 123 45 67";
        cv.konum = "Ankara";
        cv.linkler = "github.com/Ebrar3";
        cv.ozet = "Ankara Üniversitesi Bilgisayar Mühendisliği öğrencisi ve Android mobil uygulama geliştiricisi.";
        cv.okul = "Ankara Üniversitesi";
        cv.bolum = "Bilgisayar Mühendisliği";
        cv.gano = "3.45 / 4.00";
        cv.deneyimKurum = "Teknokent A.Ş.";
        cv.deneyimAciklama = "Android SDK ve Java ile kurumsal uygulama geliştirme.";
        cv.projeler = "CV Hazırlama Android Uygulaması";
        cv.yetenekler = "Java, Android SDK, SQL, Git";
        cv.yabanciDil = "İngilizce B2";

        assertEquals(100, cv.hesaplaCvSkoru());
        assertTrue(cv.getirSkorOnerisi().startsWith("Mükemmel!"));
    }

    @Test
    public void atsAnaliziTurkceNormalizasyonVeOzelKelimeTesti() {
        CvModel cv = new CvModel();
        cv.hedefPozisyonIndex = 0; // Android / Mobil Geliştirici
        cv.unvan = "Mobil Geliştirici";
        cv.yetenekler = "Java, Android SDK, XML, Git, SQL";
        cv.projeler = "REST API ve Material Design tabanlı PdfDocument uygulaması";
        cv.ozelAnahtarKelimeler = "PdfDocument, Firebase";

        AtsAnalyzer.AtsResult sonuc = AtsAnalyzer.analizEt(cv);

        assertTrue("ATS uyumu %50'den yüksek olmalı", sonuc.uyumYuzdesi > 50);
        assertTrue(sonuc.eslesenler.contains("java"));
        assertTrue(sonuc.eslesenler.contains("android"));
        assertTrue(sonuc.eslesenler.contains("pdfdocument"));
        assertTrue(sonuc.eksikler.contains("firebase"));
        assertFalse(sonuc.eksikler.contains("mobil"));
    }
}
