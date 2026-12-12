# AÖL Soru Bankası

Açık Öğretim Lisesi (AÖL) çıkmış sınav sorularını açık kaynaklardan derleyen bir arşiv ve bu arşivi çevrimdışı kullanan bir Android soru çözme uygulaması.

Uygulama; ders seçimi, alıştırma, gerçek sınav koşullarında simülasyon, yanlış/favori takibi, puanlama ve kredi–mezuniyet hesaplayıcısını tek pakette sunar.

## Özet

| | |
|---|---|
| Kapsam | 2021-2022 eğitim öğretim yılı 2. ve 3. dönem |
| Ders | 112 |
| Toplam soru | 4.480 (dönem başına 2.240) |
| Uygulamada kullanılabilir soru | 4.318 (%96,4) |
| Kaynak | MEB Açık Öğretim Lisesi – Batı Avrupa Programı |
| Kaynak sayfa | <https://aokyurtdisi.meb.gov.tr/www/bati-avrupa-programi-cikmis-sinav-sorulari/icerik/3> |

Her ders kitapçığı 20 soru ve 20 cevaplık cevap anahtarı içerir. Uygulama, metne dönüştürülemeyen (görsel, grafik veya formül ağırlıklı) soruları `usable: false` olarak işaretler ve soru havuzuna almaz.

### 2021 verisi neden yok?

2021-2022 1. dönem sınavı Aralık 2021'de online yapıldı ve soru kitapçığı yayımlanmadı. Arşiv kaynağında 2021 takvim yılına ait yayımlanmış AÖL kitapçığı bulunmadığı için 2021 verisi eklenmedi. Arşiv, yayımlanmış kitapçıkların bulunduğu 2021-2022 **2. dönem (Nisan 2022)** ve **3. dönem (Temmuz 2022)** verisini içerir.

> Not: Kaynak, Batı Avrupa Programı arşividir. Sorular Türkiye AÖL müfredatıyla büyük ölçüde örtüşür; ancak birebir aynı kitapçık değildir.

## Android uygulaması

### Özellikler

- **Ders seçimi:** 112 ders arasında arama ve kategori filtresi; seçim cihazda saklanır. Dersler zorunlu/seçmeli diye ayrılmaz, kullanıcı kendi derslerini seçer.
- **Dönem filtresi:** Alıştırma ve sınavda "Tümü", "2022 II. Dönem" veya "2022 III. Dönem" seçilebilir.
- **Alıştırma:** 10, 20 veya tüm sorular; her cevaptan sonra anında doğru/yanlış geri bildirimi ve doğru cevap.
- **Sınav simülasyonu:** 20 soru, 25 dakika geri sayım, 45 puan barajı, her doğru 5 puan, yanlış doğruyu götürmez.
- **Sonuç ekranı:** Puan, doğru/yanlış/boş sayısı, soru bazlı cevap dökümü, yanlışları tekrar çözme.
- **Yanlışlarım / Favorilerim:** Kalıcı listeler, tek tek veya toplu tekrar çözme, listeyi temizleme.
- **Kredi hesaplayıcı:** 192 kredi, en az 8 dönem ve dönem başına en fazla 35 kredi kuralına göre kalan kredi ve tahmini dönem.
- **İstatistik:** Çözülen soru, doğru oranı ve yanlış sayısı ana ekranda.
- **Çevrimdışı:** Tüm sorular APK içindeki `assets/questions.json` dosyasındadır; internet gerekmez.

### Derleme

Gereksinimler:

- JDK 17
- Android SDK 34 (platform `android-34`, build-tools `34.0.0`)
- Gradle 8.7

```powershell
cd android
gradle assembleDebug
```

Gradle kurulu değilse:

```powershell
gradle wrapper --gradle-version 8.7
.\gradlew.bat assembleDebug
```

APK çıktısı:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

Hazır derlenmiş APK: `dist/AOL-Soru-Bankasi-1.0.0.apk`

Uygulama Android 7.0 (API 24) ve üzerinde çalışır. `release` derlemesi, kurulumu kolaylaştırmak için debug anahtarıyla imzalanır.

### Mimari

- `android/app/src/main/java/com/hamzaozcan/aol/`
  - `MainActivity.kt` – fragment yığını ve veri yükleme
  - `data/Models.kt` – `Course`, `Question`, `TermInfo`, `Meta`
  - `data/Repo.kt` – `assets/questions.json` yükleme ve sorgular
  - `data/Store.kt` – SharedPreferences: seçili dersler, favoriler, yanlışlar, istatistik
  - `ui/` – ekranlar ve RecyclerView adaptörleri (Home, Courses, Practice, Exam, Question, Result, Collection, Credit, About)
- `android/app/src/main/assets/questions.json` – sıkıştırılmış soru bankası (yaklaşık 1,5 MB)

## Veri üretimi

Betik, kitapçık ZIP'lerini indirir/açar, `pypdf` ile metni çıkarır, soru–seçenek–cevap anahtarını ayrıştırır ve JSON üretir.

```powershell
py scripts/extract_exams.py                # ZIP'leri indirir ve çıkarır
py scripts/extract_exams.py --no-download  # Mevcut ZIP'lerden yeniden üretir
```

Üretilen dosyalar:

- `data/exams/questions_2021_2022.json` – tam veri (meta + dersler + sorular)
- `data/exams/summary.json` – dönem/kategori özeti ve atlanan kitapçıklar
- `android/app/src/main/assets/questions.json` – uygulama varlığı (sıkışık)

Üretilen veriyi doğrulamak için:

```powershell
py scripts/validate_bank.py
```

Betik; ders/soru sayılarını, seçenek ve cevap indekslerini, `usable` tutarlılığını ve Türkçe karakter bozulmasını (UTF-8'in yanlış kod sayfasıyla çözülmesinden kalan çift kodlanmış harfler ve `U+FFFD`) denetler. Tüm dosyalar UTF-8 olarak saklanır.

### JSON şeması (kısaltılmış)

```json
{
  "meta": {
    "source": "MEB Açık Öğretim Lisesi - Batı Avrupa Programı",
    "scoring": { "questionsPerExam": 20, "minutesPerExam": 25, "pointsPerQuestion": 5, "passScore": 45 },
    "terms": [{ "id": "2021-2022-2", "short": "2022 II. Dönem" }],
    "totals": { "courses": 112, "questions": 4480, "usableQuestions": 4318 }
  },
  "courses": [
    { "id": "151", "name": "COĞRAFYA 1", "category": "Coğrafya", "level": 1, "selective": false,
      "terms": ["2021-2022-2", "2021-2022-3"], "questionCount": 40, "usableCount": 40 }
  ],
  "questions": [
    { "id": "2021-2022-2-111-1", "courseId": "111", "term": "2021-2022-2", "number": 1,
      "stem": "Pozitivizm bilim anlayışının savunduğu görüşe göre bilginin elde edilme yolu aşağıdakilerden hangisidir?",
      "options": ["Sezgi", "Gözlem", "İlham", "Deney"], "answer": 3, "usable": true }
  ]
}
```

## Klasör yapısı

```
.
├── android/                  # Android uygulaması (Kotlin, klasik View sistemi)
├── data/
│   ├── by_year/              # Yıl bazlı metadata (2008-2026, 2022 dahil)
│   ├── by_course/            # Ders bazlı sınıflandırma
│   ├── exams/                # Üretilen soru bankası ve özet
│   ├── processed/            # İşlenmiş ara çıktılar
│   └── raw/exams/            # Ham ZIP arşivleri (git'e eklenmez)
├── scripts/
│   ├── extract_exams.py      # Ana indirme/çıkarma betiği
│   └── fetch_data.py         # Eski metadata toplayıcı
└── README.md
```

## Veri kalitesi ve sınırlamalar

- **Kullanılabilirlik:** 4.318 / 4.480 soru (%96,4). Görsel, grafik veya formül içerdiği için metne dönüştürülemeyen sorular uygulamaya alınmaz.
- **Matematik:** 140 / 240 (%58). Formül ve şekil yoğunluğu nedeniyle en düşük kullanılabilirlik bu gruptadır.
- **Fen Bilimleri:** 688 / 720 (%96). Diğer kategoriler yaklaşık %100'dür.
- **Cevap dağılımı:** Kullanılabilir sorularda A 1.086, B 1.079, C 1.076, D 1.077 (dengeli).
- **Kategoriler:** Ders adına göre otomatik atanır (`Coğrafya`, `Din Kültürü`, `Felsefe Grubu`, `Fen Bilimleri`, `Matematik`, `Sanat`, `Sağlık`, `Sosyal Bilimler`, `Tarih`, `Türk Dili ve Edebiyatı`, `Yabancı Dil`).
- **Cevap anahtarı:** Her kitapçığın son sayfasındaki 20 cevaplık anahtar kullanılır.

## Puanlama

- Her ders sınavı 20 soru ve 25 dakikadır.
- Her doğru cevap 5 puandır; yanlış cevap doğruyu götürmez.
- Puan = `doğru / soru sayısı × 100`.
- Ders geçme puanı 45'tir (2024/1 döneminden itibaren 50).

## Kaynak ve sorumluluk

Sorular MEB Açık Öğretim Lisesi tarafından yayımlanmış sınav kitapçıklarına aittir. Bu proje eğitim amaçlıdır, resmî bir MEB uygulaması değildir. Ticari kullanım için ilgili mevzuat ve kaynak şartlarına uyulmalıdır.
