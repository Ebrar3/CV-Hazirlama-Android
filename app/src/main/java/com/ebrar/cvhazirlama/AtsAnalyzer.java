package com.ebrar.cvhazirlama;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * ATS (Applicant Tracking System) Anahtar Kelime Uyumluluk Analiz Algoritması.
 * Kullanıcının hedeflediği pozisyona göre CV metnini (özet, deneyim, projeler, yetenekler, eğitim)
 * normalize ederek anahtar kelime eşleşme oranını, eşleşen ve eksik anahtar kelimeleri hesaplar.
 */
public class AtsAnalyzer {

    public static class AtsResult {
        public int uyumYuzdesi;
        public List<String> eslesenler = new ArrayList<>();
        public List<String> eksikler = new ArrayList<>();
        public String pozisyonAdi;
        public String ozetMesaj;
    }

    public static final String[] HEDEF_POZISYONLAR = {
            "Android / Mobil Geliştirici",
            "Yapay Zeka & Veri Bilimi",
            "Backend / Full-Stack Geliştirici",
            "Genel Bilgisayar Mühendisliği"
    };

    private static final List<List<String>> POZISYON_KELIMELERI = Arrays.asList(
            Arrays.asList("java", "kotlin", "android", "sdk", "xml", "material", "api", "git", "sql", "mobil"),
            Arrays.asList("python", "veri", "makine", "derin", "pytorch", "tensorflow", "pandas", "model", "algoritma", "git"),
            Arrays.asList("java", "python", "sql", "rest", "api", "docker", "git", "mikroservis", "veritabani", "web"),
            Arrays.asList("algoritma", "veri", "nesne", "java", "python", "git", "sql", "proje", "staj", "ingilizce")
    );

    /**
     * CV içeriğini hedef pozisyon anahtar kelimeleri ve varsa kullanıcının özel
     * anahtar kelimeleri ile karşılaştırır.
     */
    public static AtsResult analizEt(CvModel cv) {
        AtsResult sonuc = new AtsResult();
        int index = Math.max(0, Math.min(cv.hedefPozisyonIndex, HEDEF_POZISYONLAR.length - 1));
        sonuc.pozisyonAdi = HEDEF_POZISYONLAR[index];

        List<String> hedefKelimeler = new ArrayList<>(POZISYON_KELIMELERI.get(index));

        // Kullanıcının özel girdiği anahtar kelimeler varsa (virgülle ayrılmış) listeye ekle
        if (cv.ozelAnahtarKelimeler != null && !cv.ozelAnahtarKelimeler.trim().isEmpty()) {
            String[] ozelParcalar = cv.ozelAnahtarKelimeler.split(",");
            for (String parca : ozelParcalar) {
                String temiz = normalizeEt(parca);
                if (!temiz.isEmpty() && !hedefKelimeler.contains(temiz)) {
                    hedefKelimeler.add(temiz);
                }
            }
        }

        // Tüm CV metnini birleştirip normalize et
        String birlesikMetin = normalizeEt(
                cv.unvan + " " + cv.ozet + " " + cv.bolum + " " +
                cv.deneyimPozisyon + " " + cv.deneyimAciklama + " " +
                cv.projeler + " " + cv.yetenekler + " " + cv.yabanciDil
        );

        for (String kelime : hedefKelimeler) {
            if (birlesikMetin.contains(kelime)) {
                sonuc.eslesenler.add(kelime);
            } else {
                sonuc.eksikler.add(kelime);
            }
        }

        int toplam = hedefKelimeler.size();
        sonuc.uyumYuzdesi = (toplam == 0) ? 0 : Math.round((sonuc.eslesenler.size() * 100f) / toplam);

        if (sonuc.uyumYuzdesi >= 75) {
            sonuc.ozetMesaj = "ATS uyumu çok yüksek! CV'niz " + sonuc.pozisyonAdi + " ilanları için güçlü.";
        } else if (sonuc.uyumYuzdesi >= 45) {
            sonuc.ozetMesaj = "ATS uyumu orta düzeyde. Eksik anahtar kelimelerden birkaçını ekleyebilirsiniz.";
        } else {
            sonuc.ozetMesaj = "ATS uyumu düşük. Hedef pozisyona uygun teknik terimleri yetenek veya proje kısmına ekleyin.";
        }

        return sonuc;
    }

    /**
     * Türkçe karakterleri ve büyük/küçük harf farklarını standardize eder.
     */
    private static String normalizeEt(String metin) {
        if (metin == null) return "";
        return metin.toLowerCase(new Locale("tr", "TR"))
                .replace('ı', 'i')
                .replace('ğ', 'g')
                .replace('ü', 'u')
                .replace('ş', 's')
                .replace('ö', 'o')
                .replace('ç', 'c')
                .trim();
    }
}
