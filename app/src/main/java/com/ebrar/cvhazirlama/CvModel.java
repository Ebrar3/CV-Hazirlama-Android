package com.ebrar.cvhazirlama;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Kullanıcının girdiği CV bilgilerini tutan ve CV Tamamlanma/Kalite Skorunu
 * hesaplayan veri modeli ve algoritma sınıfı.
 */
public class CvModel implements Serializable {
    public String adSoyad = "";
    public String unvan = "";
    public String email = "";
    public String telefon = "";
    public String konum = "";
    public String linkler = "";
    public String ozet = "";

    public String egitimSeviyesi = "";
    public String okul = "";
    public String bolum = "";
    public String mezuniyetYili = "";
    public String gano = "";

    public String deneyimKurum = "";
    public String deneyimPozisyon = "";
    public String deneyimSure = "";
    public String deneyimAciklama = "";

    public String projeler = "";
    public String yetenekler = "";
    public String yabanciDil = "";
    public String referanslar = "";
    public String calismaTipi = "";

    public String fotoYolu = ""; // Dahili hafızaya kaydedilen profil fotoğrafı dosya yolu
    public boolean karekodGoster = true; // PDF ve önizlemede Dijital Karekod Rozeti gösterilsin mi?
    public boolean ingilizceCikti = false; // ToggleButton: false = Türkçe CV, true = English CV
    public int sablonIndex = 0; // 0: Klasik Mavi, 1: Modern Turkuaz, 2: Akademik Bordo
    public int duzenIndex = 0; // 0: Klasik Tek Sütun, 1: Modern İki Sütun (Sidebar)
    public int hedefPozisyonIndex = 0; // ATS Analizi için hedef pozisyon
    public String ozelAnahtarKelimeler = ""; // Kullanıcının isteğe bağlı girdiği hedef kelimeler

    /**
     * CV Doluluk ve Kalite Skoru Algoritması (0 - 100 puan)
     * Girilen alanların ağırlıklarına ve içerik uzunluğuna göre puan hesaplar.
     */
    public int hesaplaCvSkoru() {
        int skor = 0;

        if (!bosMu(adSoyad)) skor += 10;
        if (!bosMu(unvan)) skor += 8;
        if (!bosMu(email) && email.contains("@")) skor += 8;
        if (!bosMu(telefon)) skor += 6;
        if (!bosMu(konum)) skor += 4;
        if (!bosMu(linkler)) skor += 6;

        if (!bosMu(ozet)) {
            skor += (ozet.trim().length() >= 40) ? 12 : 6;
        }

        if (!bosMu(okul)) skor += 10;
        if (!bosMu(bolum)) skor += 6;
        if (!bosMu(gano)) skor += 4;

        if (!bosMu(deneyimKurum)) skor += 8;
        if (!bosMu(deneyimAciklama)) skor += 5;

        if (!bosMu(projeler)) skor += 5;
        if (!bosMu(yetenekler)) skor += 5;
        if (!bosMu(yabanciDil)) skor += 3;

        return Math.min(skor, 100);
    }

    /**
     * CV'deki eksik veya güçlendirilebilecek alanları analiz ederek kullanıcıya öneri üretir.
     */
    public String getirSkorOnerisi() {
        List<String> eksikler = new ArrayList<>();
        if (bosMu(ozet) || ozet.trim().length() < 40) {
            eksikler.add("profesyonel özetinizi biraz daha detaylandırabilir");
        }
        if (bosMu(linkler)) {
            eksikler.add("GitHub/LinkedIn bağlantısı ekleyebilir");
        }
        if (bosMu(deneyimKurum)) {
            eksikler.add("staj veya iş deneyimi girebilir");
        }
        if (bosMu(projeler)) {
            eksikler.add("akademik/kişisel projelerinizi ekleyebilir");
        }
        if (bosMu(yabanciDil)) {
            eksikler.add("yabancı dil seviyenizi belirtebilir");
        }

        if (eksikler.isEmpty()) {
            return "Mükemmel! CV'niz tüm kritik bölümleri içeriyor ve PDF çıktısına hazır.";
        }
        return "Öneri: CV gücünü artırmak için " + eksikler.get(0) + "siniz.";
    }

    /**
     * Dijital karekod (QR/Matrix Badge) içerisine kodlanacak özet vCard/bağlantı metnini üretir.
     */
    public String getirKarekodVerisi() {
        StringBuilder sb = new StringBuilder();
        if (!bosMu(adSoyad)) sb.append(adSoyad).append("|");
        if (!bosMu(email)) sb.append(email).append("|");
        if (!bosMu(linkler)) sb.append(linkler);
        return sb.length() > 0 ? sb.toString() : "CV-Hazirlama-Android";
    }

    private boolean bosMu(String metin) {
        return metin == null || metin.trim().isEmpty();
    }
}
