# AÖL Soru Bankası — Android

Bu depo, **AÖL Soru Bankası** uygulamasının **Android** kaynaklarıdır. Açık Öğretim Lisesi çıkmış sınav sorularını çevrimdışı kullanan native Kotlin soru çözme uygulamasıdır.

- Paket kimliği: `com.hamzaozcan.aol`
- Sürüm: `1.0.0 (1)`, `minSdk 24` (Android 7.0+)
- Veri: 112 ders, 4.318 kullanılabilir soru (APK içindeki `assets/questions.json`)

## Köken

Ana `Projeler/AOL` projesinden ayrıştırılmıştır. `android/` uygulama kaynaklarını, `scripts/` ise soru bankası verisini üreten Python betiklerini içerir. Orijinal tam README `docs-README.md` dosyasındadır.

## Yapı

```
.
├─ android/                 # Gradle projesi (Kotlin, klasik View sistemi)
│  └─ app/src/main/
│     ├─ java/com/hamzaozcan/aol/   # MainActivity, data/, ui/
│     ├─ assets/questions.json      # Sıkıştırılmış soru bankası (~1.5 MB)
│     └─ res/                       # Layout, drawable, değerler
├─ scripts/                 # extract_exams.py, fetch_data.py, validate_bank.py
├─ docs-README.md           # Orijinal ayrıntılı README
└─ .gitignore
```

## Derleme

Gereksinimler: JDK 17, Android SDK 34, Gradle 8.7.

```bash
cd android
gradle assembleDebug
# APK: android/app/build/outputs/apk/debug/app-debug.apk
```

Veri üretimi/doğrulaması (isteğe bağlı): `py scripts/extract_exams.py`, `py scripts/validate_bank.py`.

## Lisans / Telif

Sorular MEB Açık Öğretim Lisesi tarafından yayımlanmış sınav kitapçıklarına aittir; proje eğitim amaçlıdır, resmî bir MEB uygulaması değildir. Ayrıntılar: `docs-README.md`.

© 2026 Hamza Özcan.
