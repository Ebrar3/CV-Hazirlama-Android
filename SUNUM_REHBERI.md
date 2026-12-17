# BLM4551 Vize Gösterimi (28.12.2026) — Sunum ve Soru-Cevap Rehberi

Bu rehber, **Dr. Refik SAMET** hocanın vize gösteriminde en sık sorduğu sorulara projemizdeki gerçek dosyalar üzerinden sıfırdan ve net cevap verebilmen için hazırlanmıştır.

---

## 1. "Uygulaman ne yapıyor, nasıl çalışıyor?" (30 Saniyelik Özet)

> "Hocam, uygulamamız **Java ve XML** ile geliştirilmiş interaktif bir **CV – Özgeçmiş Hazırlama ve A4 PDF Üretme** uygulaması. Kullanıcı 3 farklı profil için (Mobil, Yapay Zeka, Akademik) bilgilerini ve isterse galeriden fotoğrafını giriyor; renk şablonu, sayfa düzeni (tek sütun veya iki sütun sidebar) ve dilini (Türkçe/İngilizce) seçiyor. Önizleme ekranında kendi yazdığımız algoritmalarla **CV Kalite Skoru** ve **ATS Anahtar Kelime Uyumu** hesaplanıyor. Son olarak harici kütüphane kullanmadan Android'in kendi `PdfDocument` ve `Canvas` API'leriyle vektörel A4 PDF üretip hem telefonun İndirilenler klasörüne hem de **SQLite** geçmiş veritabanımıza kaydediyoruz."

---

## 2. "Kaç tane Aktivite (Activity) var? Aktivite nedir?"

- **Aktivite (Activity):** Android'de kullanıcının etkileşime girdiği **tek bir ekrandır**. Her aktivitenin bir **Java sınıfı** (mantık/kod) ve bir **XML layout dosyası** (görsel tasarım) vardır. `setContentView(R.layout.xxx)` satırı XML ekranını Java koduna bağlar.
- **Uygulamamızda tam 3 tane Aktivite vardır:**
  1. **`MainActivity`** (`activity_main.xml`): Ana başlangıç ekranı. Kullanıcının tüm CV bilgilerini, fotoğrafını, profilini, şablonunu ve dilini girdiği form ekranı.
  2. **`PreviewActivity`** (`activity_preview.xml`): Canlı A4 CV önizleme ekranı. CV Kalite Skoru, ATS Uyum Analizi gösterilir; `PDF Kaydet` ve `PDF Paylaş` işlemleri buradan yapılır.
  3. **`PdfHistoryActivity`** (`activity_pdf_history.xml`): Daha önce oluşturulan ve SQLite veritabanına kaydedilen CV PDF dosyalarını `ListView` ile listeleyen, açma/paylaşma/silme ekranı.

---

## 3. "Android'in 4 Temel Bileşeninden Hangilerini Kullandın?"

Android'de 4 temel bileşen vardır (2. hafta ders notu `2 Android_bilesenleri.pdf`):

1. **Activity (Aktivite):** Yukarıdaki 3 ekran (`MainActivity`, `PreviewActivity`, `PdfHistoryActivity`).
2. **ContentProvider (İçerik Sağlayıcı):** `AndroidManifest.xml` içinde **`FileProvider`** kullandık. Uygulamamızın kendi dahili klasöründe ürettiği PDF'leri WhatsApp, Gmail veya PDF okuyucu gibi başka uygulamalara güvenli `content://` adresiyle verebilmek için kullanılır.
3. **BroadcastReceiver (Yayın Alıcısı):** **`CvPdfBroadcastReceiver`** adında **Dinamik Yayın Alıcısı** (`registerReceiver` / `unregisterReceiver`) yazdık. `PreviewActivity` içinde PDF başarıyla kaydedildiğinde `ACTION_PDF_OLUSTURULDU` adında bir yayın gönderilir, alıcımız bunu yakalayıp kullanıcıya anlık geri bildirim verir.
4. **Service (Servis):** Arka planda uzun süren (müzik çalma, sürekli konum takibi gibi) bir işlemimiz olmadığı için Service kullanmaya gerek duymadık; PDF çizimi milisaniyeler içinde tamamlanıyor.

---

## 4. "Hangi Arayüz (Aktivite) Bileşenlerini Nerede Kullandın?"

Hocanın 3. hafta slaytlarında (`3 Aktiviteler_kullanıcı_arayüz_bileşenleri.pdf` ve Drive'daki `0–19` arası örneklerde) işlediği neredeyse tüm bileşenler uygulamamızda yer alıyor:

| Arayüz Bileşeni | Türkçesi | Uygulamamızda Nerede Kullanıldı? |
|---|---|---|
| **`LinearLayout`** | Doğrusal Yerleşim | Tüm ekranlarda elemanları dikey (`vertical`) ve yatay (`horizontal`) hizalamak için |
| **`ScrollView`** | Kaydırılabilir Ekran | Form (`activity_main.xml`) ve A4 Önizleme (`activity_preview.xml`) ekranlarının aşağı kayabilmesi için |
| **`TextView`** | Metin Kutusu | Başlıklar, bölüm etiketleri, CV önizleme metinleri, skor ve ATS açıklamaları |
| **`EditText`** | Düzenleme (Giriş) Kutusu | Ad Soyad, E-posta, Telefon, Okul, GANO, Deneyim, Projeler, Referanslar, Özel ATS kelimeleri |
| **`Button`** | Düğme | "Örnek Veri Doldur", "Formu Temizle", "Galeriden Seç", "CV Önizle ve PDF Oluştur", "PDF Kaydet", "PDF Paylaş", "Kayıtlı PDF Geçmişi" |
| **`Spinner`** | Açılır Liste | 4 yerde: 1) Aktif CV Profili seçimi, 2) Eğitim Derecesi seçimi, 3) Renk Şablonu seçimi, 4) Sayfa Düzeni ve Hedef Pozisyon seçimi |
| **`CheckBox`** | Onay Kutusu | Hızlı teknik yetenek seçimi (`Java/Kotlin`, `Android SDK`, `Python & AI`, `Git & SQL`) ve "Dijital Karekod Ekle" kutucuğu |
| **`RadioGroup` & `RadioButton`** | Seçenek Düğmesi | Çalışma Tercihi seçimi (*Tam Zamanlı*, *Stajyer*, *Hibrit/Uzaktan*) — aynı anda sadece biri seçilebilir |
| **`ToggleButton`** | Çift Durumlu Düğme | CV Çıktı Başlık Dili seçimi (`Türkçe (TR)` / `English (EN)`) |
| **`ImageView`** | Görsel Bileşeni | Profil fotoğrafı (veya otomatik baş harf avatarı) ve 21×21 Dijital Karekod görselini göstermek için |
| **`ProgressBar`** | İlerleme Çubuğu | `PreviewActivity`'de CV Tamamlanma ve Kalite Skorunu (%0–%100) görsel çubuk olarak göstermek için |
| **`ListView`** | Liste Görünümü | `PdfHistoryActivity`'de SQLite'tan çekilen kayıtlı CV PDF geçmişini listelemek için |
| **`OptionsMenu`** | Seçenekler Menüsü | `MainActivity` sağ üst üç nokta menüsü (`res/menu/menu_main.xml`): *Örnek Veri Doldur, Kayıtlı PDF Geçmişi, Uygulama Hakkında* |
| **`AlertDialog`** | Uyarı / Onay Penceresi | 3 yerde: 1) "Formu Temizle" onay penceresi, 2) "Uygulama Hakkında" bilgi penceresi, 3) `PdfHistoryActivity`'de bir PDF'e tıklayınca açılan *Görüntüle / Paylaş / Sil* menüsü |
| **`Toast`** | Kısa Bildirim Mesajı | Örnek veri dolduğunda, profil değiştiğinde, PDF kaydedildiğinde ekranda kısa süre görünen bilgi mesajları |

---

## 5. "Ekranlar Arası Geçişi Nasıl Yaptın? (Intent Nedir?)"

- **Intent (Niyet):** Android'de ekranlar (Activity) veya uygulamalar arasında iletişim ve geçiş sağlayan mesaj nesnesidir (9. hafta konusu).
- **Explicit Intent (Açık Intent):** Hedef sınıfın adını doğrudan yazdığımız ekran geçişleridir:
  - `MainActivity` → `PreviewActivity`: `new Intent(MainActivity.this, PreviewActivity.class)` ile geçerken `intent.putExtra("cv_data", cv)` diyerek `CvModel` nesnesini (`Serializable`) diğer ekrana taşıyoruz.
  - `MainActivity` → `PdfHistoryActivity`: Geçmiş ekranını açmak için kullanıyoruz.
- **Implicit Intent (Örtük Intent):** Hedef uygulamayı belirtmeden Android'e "bu işi yapabilen uygulamayı aç" dediğimiz durumlardır:
  - `Intent.ACTION_SEND` (`application/pdf`): Oluşturulan PDF'i WhatsApp, Gmail, Drive gibi uygulamalara paylaşmak için.
  - `Intent.ACTION_VIEW` (`application/pdf`): Kayıtlı PDF'i cihazdaki PDF görüntüleyici ile açmak için.

---

## 6. "Verileri Telefona Nasıl Kaydediyorsun? (Veri Saklama API'leri)"

Uygulamamızda ihtiyaca göre **3 farklı Android veri saklama yöntemi** kullandık:

1. **`SharedPreferences` (Anahtar-Değer Saklama):**
   - `MainActivity` içinde kullanıcının forma yazdığı taslakları 3 ayrı profil (`CvTaslakPrefs_Profil_0/1/2`) halinde kaydeder. Uygulama kapansa bile bilgiler silinmez.
2. **SQLite Veritabanı (`SQLiteOpenHelper` — `CvDatabaseHelper.java`):**
   - `cv_hazirlama.db` adlı yerel veritabanında `pdf_gecmisi` tablosu tutar. Her PDF kaydedildiğinde Ad Soyad, Ünvan, Şablon, CV Kalite Skoru, ATS Skoru, Dosya Adı, Dosya Yolu ve Tarih bilgisini `ContentValues` ile **INSERT** eder; `PdfHistoryActivity`'de `Cursor` ile **SELECT** edip listeler ve istenirse **DELETE** ile siler.
3. **Dosya Sistemi & `MediaStore` API + `PdfDocument` API:**
   - **PDF Üretimi:** Harici kütüphane kullanmadan Android'in kendi **`android.graphics.pdf.PdfDocument`** ve **`Canvas`** API'leri ile gerçek A4 (`595 × 842 pt`) PDF çiziyoruz.
   - **Downloads'a Kayıt:** Android 10 ve üzerinde **`MediaStore.Downloads`** (Scoped Storage) API'si ile doğrudan telefonun *İndirilenler* klasörüne yazıyoruz; ayrıca geçmiş ekranı için uygulamanın dahili `getFilesDir()/pdfs/` klasörüne kopyalıyoruz.
   - **İnternet Gereksinimi:** Uygulamamız tamamen çevrimdışı (offline) çalışır, bu yüzden `INTERNET` izni istemez (gereksiz izin istememek Android güvenlik prensibidir).

---

## 7. "AndroidManifest.xml Dosyasında Neler Yazdın, Ne İşe Yarıyor?"

`app/src/main/AndroidManifest.xml` dosyasını açıp hocaya şunları gösterebilirsin:
1. **`<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />`**: Android 9 ve eski cihazlarda depolamaya PDF yazabilmek için izin tanımı. Android 10+ cihazlarda `MediaStore` kullanıldığı için kullanıcıdan ekstra izin istemez.
2. **`<application>`**: Uygulamanın adı (`@string/app_name`), ikonu (`@drawable/ic_cv_logo`) ve teması (`@style/Theme.CVHazirlama`).
3. **3 adet `<activity>` tanımı**: Android'de her ekran manifest dosyasına kaydedilmek zorundadır.
   - `MainActivity` içindeki **`<intent-filter>`** (`MAIN` ve `LAUNCHER`), telefonun ana ekranından uygulamaya tıklandığında ilk hangi ekranın açılacağını belirler.
   - `PreviewActivity` ve `PdfHistoryActivity` için `android:parentActivityName=".MainActivity"` tanımlıdır; bu sayede üst çubuktaki geri okuna basınca ana ekrana dönülür.
4. **`<provider>` (`androidx.core.content.FileProvider`)**: PDF dosyasını diğer uygulamalara güvenli paylaşmak için `res/xml/file_paths.xml` dosyasını bağlayan içerik sağlayıcı tanımıdır.

---

## 8. "Kendi Katkın / Geliştirdiğin Algoritma Nedir?"

Ödev kağıdındaki **"a) Öğrenci kendi katkısıyla yeni uygulama için algoritma geliştirecek"** maddesi için 3 özgün algoritma geliştirdik:
1. **CV Kalite Skoru Algoritması (`CvModel.java`):** Her CV alanına ağırlık puanı verir (özet 40 karakterden uzunsa tam puan, e-posta `@` içeriyorsa geçerli sayılır vb.), 0–100 arası puan hesaplar ve eksik alanlara göre dinamik öneri üretir.
2. **ATS Anahtar Kelime Uyumluluk Algoritması (`AtsAnalyzer.java`):** Türkçe karakter normalizasyonu (`ı->i, ş->s, ğ->g...`) yaparak tüm CV metnini hedef pozisyonun ve kullanıcının girdiği özel anahtar kelimelerle eşleştirir; uyum yüzdesini ve eksik kelimeleri bulur.
3. **SHA-256 Dijital Karekod & Dairesel Avatar Algoritması (`CvBadgeGenerator.java`):** Kullanıcının ad-soyad, e-posta ve link bilgisini SHA-256 hash fonksiyonundan geçirip 3 köşe odaklama desenli 21×21 matris karekod çizer; fotoğraf seçilmediyse baş harflerden monogram avatar üretir.

---

## 9. Demo Günü (28.12.2026) 2 Dakikalık Canlı Gösterim Sırası

1. Uygulamayı aç → Üstten **Aktif Profil** değiştirip (örn. Mobil veya Yapay Zeka) **"Örnek Veri Doldur"** butonuna bas.
2. İstersen **"Galeriden Seç"** ile fotoğraf ekle.
3. Aşağı inip **Renk Şablonu** (*Modern Turkuaz*), **Sayfa Düzeni** (*Modern İki Sütun*), **Çıktı Dili (`ToggleButton`)** (*Türkçe/English*) seçeneklerini göster.
4. **"CV Önizle ve PDF Oluştur"** butonuna bas → Üstteki **CV Kalite Skoru** (`ProgressBar`), **ATS Uyum Yüzdesi**, sağ üstteki **Dijital Karekod** ve canlı A4 önizlemeyi göster.
5. **"PDF Kaydet"** butonuna bas → Hem `Downloads` hem SQLite kaydı + `BroadcastReceiver` Toast bildirimini göster.
6. **"PDF Paylaş"** ile veya ana ekrandaki **"Kayıtlı CV PDF Geçmişi"** (`ListView` + `SQLite`) ekranından kaydedilen A4 PDF'i açıp hocaya göster!
7. Sağ üstteki **3 nokta (`OptionsMenu`) -> Uygulama Hakkında (`AlertDialog`)** penceresini açarak SQLite kayıt sayısını ve 3 aktivite özetini göster.
