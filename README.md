# CV Hazırlama Android Uygulaması

**Ankara Üniversitesi Mühendislik Fakültesi - Bilgisayar Mühendisliği Bölümü**  
**Ders:** BLM4551 Mobil Cihazlar için Android İşletim Sistemi  
**Öğretim Üyesi:** Dr. Refik SAMET

Kullanıcıdan temel kişisel, eğitim, deneyim, proje ve yetenek bilgilerini alarak A4 boyutunda PDF CV oluşturan Android (Java + XML) uygulaması.

## Özellikler

- **3 Ekran (Activity):**
  - `MainActivity`: Veri giriş formu, profil seçimi, fotoğraf seçimi, şablon/düzen/dil ayarları.
  - `PreviewActivity`: Canlı CV önizleme, CV doluluk skoru, anahtar kelime uyumu, PDF kaydetme ve paylaşma.
  - `PdfHistoryActivity`: SQLite veritabanına kaydedilen önceki PDF dosyalarını listeleme, açma, paylaşma ve silme.
- **Veri Saklama:** Form taslakları için `SharedPreferences`, PDF geçmiş kayıtları için `SQLite` (`CvDatabaseHelper`), PDF çıktısı için Android `PdfDocument` + `MediaStore`.
- **Android Bileşenleri:** `Activity`, `ContentProvider` (`FileProvider`), `BroadcastReceiver` (`CvPdfBroadcastReceiver`), Explicit/Implicit `Intent`, `Spinner`, `CheckBox`, `RadioGroup`, `ToggleButton`, `ListView`, `ProgressBar`, `OptionsMenu`, `AlertDialog`, `Toast`.

## Derleme

Android Studio ile `CV-Hazirlama-Android` klasörünü açıp Run (`Shift + F10`) ile emülatörde veya gerçek cihazda çalıştırabilirsiniz.
