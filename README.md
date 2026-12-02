# CV - Özgeçmiş Hazırlama Android Uygulaması

**Ankara Üniversitesi Mühendislik Fakültesi - Bilgisayar Mühendisliği Bölümü**  
**Ders:** BLM4551 Mobil Cihazlar için ANDROID İşletim Sistemi (Güz 2026/2027)  
**Öğretim Üyesi:** Dr. Refik SAMET  
**Konu:** Kullanıcıdan interaktif olarak gerekli bilgileri alıp CV – Özgeçmiş hazırlayan ve PDF çıktısı üreten Android uygulaması.

---

## Öne Çıkan Özellikler ve Özgün Katkılar

1. **Çoklu CV Profili ve İnteraktif Veri Giriş Formu (`MainActivity`):**
   - **3 Ayrı CV Profili Yönetimi:** *Genel / Mobil Geliştirici CV*, *Yapay Zeka & Veri Bilimi CV* ve *Akademik / Staj Başvurusu CV* profilleri arasında geçiş yaparak her pozisyon için ayrı CV taslağı saklayabilme.
   - **Profil Fotoğrafı & Otomatik Baş Harf Monogramı:** Galeriden fotoğraf seçip dairesel kırpma (`Circular Crop`) ile CV'ye ekleme veya fotoğraf seçilmediğinde ad-soyad baş harflerinden otomatik vektörel avatar üretme.
   - **Kapsamlı CV Bölümleri:** Kişisel bilgiler, eğitim (`Spinner`), iş/staj deneyimi, projeler/sertifikalar, referanslar, hızlı teknik yetenek seçimi (`CheckBox`), çalışma tercihi (`RadioGroup`) ve yabancı dil bilgisi.
   - **Örnek Veri Doldur:** Seçili profile özel hazır örnek CV verilerini tek tıkla doldurma.

2. **Özgün Algoritmalar (`CvModel`, `AtsAnalyzer`, `CvBadgeGenerator`):**
   - **CV Kalite Skoru Algoritması:** Girilen alanların ağırlıklarına ve içerik doygunluğuna göre **0 - 100** arasında dinamik CV Kalite Skoru hesaplar ve eksik bölümler için akıllı öneriler sunar.
   - **ATS (Applicant Tracking System) Anahtar Kelime Uyumu Analizi (`AtsAnalyzer`):** Seçilen hedef pozisyon (*Android/Mobil, Yapay Zeka, Backend, Genel*) ve kullanıcının isteğe bağlı girdiği özel anahtar kelimelerle CV metnini normalize ederek karşılaştırır; **ATS uyum yüzdesini**, eşleşen kelimeleri ve eksik önerilen kelimeleri raporlar.
   - **SHA-256 Tabanlı Dijital Doğrulama Karekodu (Matrix Badge):** Kullanıcının iletişim ve GitHub/LinkedIn bilgisini SHA-256 ile özetleyerek 21x21 boyutunda (3 köşe odaklama desenli) dijital doğrulama karekodunu harici kütüphane kullanmadan üretir.

3. **Çift Sayfa Düzenli Vektörel A4 PDF Motoru (`PdfGenerator`):**
   - Harici kütüphane gerektirmeden Android'in yerleşik `android.graphics.pdf.PdfDocument` ve `Canvas` API'leri ile gerçek A4 boyutunda (`595 x 842 pt`) PDF üretir.
   - **2 Farklı Sayfa Düzeni:**
     - *Klasik Tek Sütun (Kurumsal)*
     - *Modern İki Sütun (Renkli Sidebar + Sağ Ana İçerik)*
   - **3 Farklı Profesyonel Renk Şablonu:** *Klasik Mavi*, *Modern Turkuaz* ve *Akademik Bordo*.

4. **PDF Kaydetme, Paylaşma ve Uygulama İçi Geçmiş (`PreviewActivity` & `PdfHistoryActivity`):**
   - **PDF Kaydet:** Cihazın `Downloads` (İndirilenler) klasörüne doğrudan kaydeder ve uygulama içi geçmişe arşivler.
   - **PDF Paylaş:** `FileProvider` aracılığıyla oluşturulan PDF'i WhatsApp, E-posta, Google Drive veya PDF görüntüleyicilere gönderir.
   - **Kayıtlı CV PDF Geçmişi (`PdfHistoryActivity`):** Daha önce oluşturulan tüm PDF dosyalarını tarih ve boyut bilgisiyle listeler; tek tıkla görüntüleme, paylaşma ve silme imkanı sunar.

---

## Proje Klasör Yapısı

```text
CV-Hazirlama-Android/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/ebrar/cvhazirlama/
│   │   │   ├── MainActivity.java       # Çoklu profil, fotoğraf seçimi ve form yönetimi
│   │   │   ├── PreviewActivity.java    # Canlı A4 CV önizleme, skor, ATS analizi ve PDF aksiyonları
│   │   │   ├── PdfHistoryActivity.java # Kayıtlı CV PDF geçmişi (aç / paylaş / sil)
│   │   │   ├── CvModel.java            # Veri modeli ve CV Kalite Skoru algoritması
│   │   │   ├── AtsAnalyzer.java        # ATS anahtar kelime uyumluluk analiz algoritması
│   │   │   ├── CvBadgeGenerator.java   # SHA-256 Dijital Karekod ve Dairesel Avatar motoru
│   │   │   └── PdfGenerator.java       # Tek & İki sütunlu A4 Canvas/PdfDocument PDF motoru
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml        # Form arayüzü
│   │       │   ├── activity_preview.xml     # Önizleme, skor ve ATS arayüzü
│   │       │   └── activity_pdf_history.xml # Kayıtlı PDF geçmişi ekranı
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
