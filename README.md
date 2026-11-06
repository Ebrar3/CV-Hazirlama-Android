# CV - Özgeçmiş Hazırlama Android Uygulaması

**Ankara Üniversitesi Mühendislik Fakültesi - Bilgisayar Mühendisliği Bölümü**  
**Ders:** BLM4551 Mobil Cihazlar için ANDROID İşletim Sistemi (Güz 2026/2027)  
**Öğretim Üyesi:** Dr. Refik SAMET  
**Konu:** Kullanıcıdan interaktif olarak gerekli bilgileri alıp CV – Özgeçmiş hazırlayan ve PDF çıktısı üreten Android uygulaması.

---

## Öne Çıkan Özellikler ve Özgün Katkılar

1. **İnteraktif Veri Giriş Formu (`MainActivity`):**
   - Kişisel ve iletişim bilgileri (Ad Soyad, Ünvan, E-posta, Telefon, Konum, GitHub/LinkedIn, Kariyer Özeti)
   - Eğitim bilgileri (`Spinner` ile eğitim derecesi seçimi, üniversite, bölüm, yıl, GANO)
   - İş/Staj deneyimi ve Projeler/Sertifikalar
   - Hızlı teknik yetenek seçimi (`CheckBox`), çalışma tercihi (`RadioGroup`) ve yabancı dil bilgisi
   - **Örnek Veri Doldur** butonu ile sunum/demo esnasında tek tıkla hazır CV oluşturabilme
   - **Otomatik Taslak Kaydı (`SharedPreferences`):** Uygulama kapansa bile girilen bilgilerin kaybolmaması

2. **CV Tamamlanma ve Kalite Skoru Algoritması (`CvModel`):**
   - Kullanıcının girdiği alanların ağırlıklarına ve içerik doygunluğuna göre **0 - 100** arasında dinamik CV Kalite Skoru hesaplar.
   - Eksik veya geliştirilmesi gereken bölümleri tespit ederek kullanıcıya akıllı öneriler sunar.

3. **Canlı CV Önizleme ve Çoklu Tema/Şablon Seçimi (`PreviewActivity`):**
   - PDF oluşturmadan önce CV'yi A4 kağıt düzeninde canlı olarak önizleme imkanı.
   - 3 farklı profesyonel renk/tasarım şablonu:
     - *Klasik Mavi (Kurumsal)*
     - *Modern Turkuaz (Teknoloji)*
     - *Akademik Bordo (Minimal)*

4. **Vektörel A4 PDF Üretimi ve Paylaşım (`PdfGenerator`):**
   - Harici kütüphane gerektirmeden Android'in yerleşik `android.graphics.pdf.PdfDocument` ve `Canvas` API'leri ile gerçek A4 boyutunda (`595 x 842 pt`) PDF üretir.
   - **PDF Kaydet:** Cihazın `Downloads` (İndirilenler) klasörüne doğrudan kaydeder.
   - **PDF Paylaş:** `FileProvider` aracılığıyla oluşturulan PDF'i WhatsApp, E-posta, Google Drive veya PDF görüntüleyicilere gönderir.

---

## Proje Klasör Yapısı

```text
CV-Hazirlama-Android/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/ebrar/cvhazirlama/
│   │   │   ├── MainActivity.java       # İnteraktif bilgi girişi ve taslak yönetimi
│   │   │   ├── PreviewActivity.java    # Canlı CV önizleme, skor gösterimi ve PDF aksiyonları
│   │   │   ├── CvModel.java            # Veri modeli ve CV Kalite Skoru algoritması
│   │   │   └── PdfGenerator.java       # A4 Canvas/PdfDocument tabanlı PDF motoru
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml   # Form arayüzü
│   │       │   └── activity_preview.xml# Önizleme ve skor arayüzü
│   │       ├── values/
│   │       │   ├── colors.xml
│   │       │   ├── strings.xml
│   │       │   └── themes.xml
│   │       └── xml/
│   │           └── file_paths.xml      # FileProvider güvenli dosya paylaşım yolları
└── build.gradle.kts
```

## Çalıştırma (Sanal Makine & Gerçek Cihaz)

1. Projeyi **Android Studio** ile açın (`CV-Hazirlama-Android` klasörünü seçin).
2. Gradle senkronizasyonunun tamamlanmasını bekleyin.
3. Android Emulator (AVD) veya USB hata ayıklaması açık gerçek bir Android cihaz seçerek **Run (`Shift + F10`)** tuşuna basın.
4. Komut satırından derlemek için:
   ```powershell
   ./gradlew assembleDebug
   ```
