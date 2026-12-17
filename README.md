# CV - Özgeçmiş Hazırlama Android Uygulaması

**Ankara Üniversitesi Mühendislik Fakültesi - Bilgisayar Mühendisliği Bölümü**  
**Ders:** BLM4551 Mobil Cihazlar için ANDROID İşletim Sistemi (Güz 2026/2027)  
**Öğretim Üyesi:** Dr. Refik SAMET  
**Konu:** Kullanıcıdan interaktif olarak gerekli bilgileri alıp CV – Özgeçmiş hazırlayan ve PDF çıktısı üreten Android uygulaması.

---

## Kullanılan Android Temel Bileşenleri ve Mimarisi

Bu uygulama tamamen **Java + XML** kullanılarak ders müfredatındaki Android bileşenlerine uygun olarak geliştirilmiştir:

| Android Bileşeni | Uygulamadaki Yeri | Görevi |
|---|---|---|
| **Activity (3 Ekran)** | `MainActivity`, `PreviewActivity`, `PdfHistoryActivity` | Veri girişi, canlı önizleme/PDF oluşturma ve kayıtlı PDF geçmişi ekranları |
| **ContentProvider** | `androidx.core.content.FileProvider` (`AndroidManifest.xml`) | Oluşturulan PDF dosyalarını `content://` URI ile diğer uygulamalara güvenli biçimde paylaşma |
| **BroadcastReceiver** | `CvPdfBroadcastReceiver` (Dinamik Yayın Alıcısı) | PDF oluşturma tamamlandığında `ACTION_PDF_OLUSTURULDU` yayınını yakalayıp kullanıcıya bildirme |
| **Intent & Intent-Filter** | Explicit (`Main -> Preview`, `Main -> History`), Implicit (`ACTION_SEND`, `ACTION_VIEW`), Manifest (`MAIN`/`LAUNCHER`) | Ekranlar arası veri (`CvModel`) aktarımı ve cihazdaki PDF okuyucu / paylaşım uygulamalarını açma |
| **SQLite Veritabanı** | `CvDatabaseHelper` (`SQLiteOpenHelper` - `cv_hazirlama.db`) | Oluşturulan PDF kayıtlarının meta verilerini (Ad Soyad, Şablon, CV Skoru, ATS Skoru, Tarih, Dosya Yolu) saklama |
| **SharedPreferences** | `MainActivity` (3 ayrı profil taslağı) | Kullanıcının form verilerini uygulama kapansa bile cihazda kalıcı taslak olarak saklama |
| **Arayüz Bileşenleri (XML)** | `EditText`, `TextView`, `Button`, `Spinner`, `CheckBox`, `RadioGroup`/`RadioButton`, `ToggleButton`, `ImageView`, `ProgressBar`, `ListView`, `ScrollView`, `LinearLayout`, `OptionsMenu`, `AlertDialog`, `Toast` | Ders müfredatındaki temel kullanıcı etkileşim bileşenlerinin gerçek bir senaryoda kullanımı |

---

## Özgün Algoritmalar ve Özellikler

1. **CV Tamamlanma ve Kalite Skoru Algoritması (`CvModel`):** Girilen alanların önem ağırlıklarına ve içerik doygunluğuna göre **0 – 100** arası puan hesaplar ve eksik bölümler için akıllı öneriler üretir.
2. **ATS Anahtar Kelime Uyumluluk Analizi (`AtsAnalyzer`):** Hedef pozisyon (*Android/Mobil, Yapay Zeka, Backend, Genel*) ve özel anahtar kelimelere göre Türkçe karakter normalizasyonu ile CV'nin **ATS uyum yüzdesini**, eşleşen ve eksik kelimeleri raporlar.
3. **SHA-256 Dijital Doğrulama Karekodu & Dairesel Avatar Motoru (`CvBadgeGenerator`):** Harici kütüphane kullanmadan kullanıcının iletişim/GitHub bilgisini SHA-256 ile özetleyip **21×21** dijital karekod çizer; seçilen profil fotoğrafını dairesel kırpar veya baş harflerden monogram avatar üretir.
4. **Çift Düzenli ve Çift Dilli (TR/EN) A4 PDF Motoru (`PdfGenerator`):** Android'in yerleşik `PdfDocument`, `Canvas` ve `StaticLayout` API'leriyle **Klasik Tek Sütun** ve **Modern İki Sütun (Sidebar)** düzenlerinde, **3 renk şablonunda** ve **Türkçe / İngilizce** başlık seçenekleriyle gerçek A4 (`595 × 842 pt`) PDF üretir.

---

## Proje Klasör Yapısı

```text
CV-Hazirlama-Android/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml          # İzinler, 3 Activity, Intent-Filter ve FileProvider
│   │   ├── java/com/ebrar/cvhazirlama/
│   │   │   ├── MainActivity.java        # 1. Aktivite: Çoklu profil, form, OptionsMenu, ToggleButton
│   │   │   ├── PreviewActivity.java     # 2. Aktivite: Canlı A4 önizleme, skor, ATS, PDF & BroadcastReceiver
│   │   │   ├── PdfHistoryActivity.java  # 3. Aktivite: SQLite & ListView tabanlı kayıtlı PDF geçmişi
│   │   │   ├── CvDatabaseHelper.java    # SQLiteOpenHelper (cv_hazirlama.db CRUD işlemleri)
│   │   │   ├── CvPdfBroadcastReceiver.java # Dinamik Yayın Alıcısı (BroadcastReceiver)
│   │   │   ├── CvModel.java             # Veri modeli ve CV Kalite Skoru algoritması
│   │   │   ├── AtsAnalyzer.java         # ATS anahtar kelime uyumluluk analiz algoritması
│   │   │   ├── CvBadgeGenerator.java    # SHA-256 Dijital Karekod ve Dairesel Avatar motoru
│   │   │   └── PdfGenerator.java        # Tek & İki sütunlu, TR/EN A4 Canvas/PdfDocument PDF motoru
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml
│   │       │   ├── activity_preview.xml
│   │       │   └── activity_pdf_history.xml
│   │       ├── menu/
│   │       │   └── menu_main.xml        # OptionsMenu (Örnek Doldur, Geçmiş, Hakkında)
│   │       ├── values/
│   │       │   ├── colors.xml
│   │       │   ├── strings.xml
│   │       │   └── themes.xml
│   │       └── xml/
│   │           └── file_paths.xml       # FileProvider güvenli dosya paylaşım yolları
│   └── src/test/java/com/ebrar/cvhazirlama/
│       └── CvAlgorithmTest.java         # JUnit birim testleri
├── SUNUM_REHBERI.md                     # Vize gösterimi için soru-cevap ve ders terimleri rehberi
└── build.gradle.kts
```

## Çalıştırma ve Test

```powershell
# Birim testlerini çalıştır
./gradlew testDebugUnitTest

# Debug APK derle
./gradlew assembleDebug
```
