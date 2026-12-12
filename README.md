# AÖL Soru Bankası — Android

[![Android CI](https://github.com/hamzaozcan75-wq/aol-soru-bankasi-android/actions/workflows/android-ci.yml/badge.svg)](https://github.com/hamzaozcan75-wq/aol-soru-bankasi-android/actions/workflows/android-ci.yml)

Bu depo, **AÖL Soru Bankası** uygulamasının **Android** kaynaklarıdır. Açık Öğretim Lisesi çıkmış sınav sorularını çevrimdışı kullanan native Kotlin soru çözme uygulamasıdır.

- Paket kimliği: `com.hamzaozcan.aol`
- Sürüm: `1.1.0 (2)`, `minSdk 24` (Android 7.0+)
- Veri: 112 ders, 4.318 kullanılabilir soru (APK içindeki `assets/questions.json`)

## Köken

Ana `Projeler/AOL` projesinden ayrıştırılmıştır. `android/` uygulama kaynaklarını, `scripts/` ise soru bankası verisini üreten Python betiklerini içerir. Orijinal tam README `docs-README.md` dosyasındadır.

## Yapı

```
.
├─ .github/                  # CI/release iş akışları, issue ve PR şablonları
│  └─ workflows/
├─ android/                 # Gradle projesi (Kotlin, klasik View sistemi + ViewBinding)
│  └─ app/src/
│     ├─ main/java/com/hamzaozcan/aol/
│     │  ├─ MainActivity.kt       # Coroutines ile veri yükleme, geri gezinme dispatcher'ı
│     │  ├─ data/                 # Models, Repo, BankParser (saf, test edilebilir), CreditMath
│     │  └─ ui/                   # BaseFragment (ViewBinding tabanlı), ekranlar, adapter'lar
│     ├─ main/assets/questions.json  # Sıkıştırılmış soru bankası (~1.5 MB)
│     ├─ main/res/                   # Layout, drawable, değerler
│     └─ test/java/com/hamzaozcan/aol/data/  # BankParser & CreditMath birim testleri
├─ scripts/                 # extract_exams.py, fetch_data.py, validate_bank.py
├─ docs-README.md           # Orijinal ayrıntılı README
├─ CONTRIBUTING.md          # Katkı rehberi
├─ LICENSE                  # Kod için MIT (soru verisi kapsam dışıdır)
└─ .gitignore
```

## Derleme

Gereksinimler: JDK 17, Android SDK 34, Gradle 8.7 (wrapper ile gelir).

> Projeyi Android Studio'da açarken kök dizini değil `android/` klasörünü açın; CLI'da ise komutları `android/` dizininden verin.

```bash
cd android
./gradlew assembleDebug          # APK: android/app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # Birim testler (BankParser, CreditMath)
```

## Süreklilik (CI/CD)

- **android-ci.yml** — her push ve PR'da birim testleri çalıştırır, debug APK derler ve derleme çıktısı olarak yükler.
- **release.yml** — `v*` etiketi itildiğinde release APK derleyip GitHub Releases sayfasına otomatik yükler.

Veri üretimi/doğrulaması (isteğe bağlı): `py scripts/extract_exams.py`, `py scripts/validate_bank.py`.

## Katkıda Bulunma

Bkz. `CONTRIBUTING.md`. Hata bildirimleri ve özellik istekleri için issue şablonları kullanılır.

## Lisans / Telif

Proje kodu MIT lisansıyla sunulur (`LICENSE`). Sorular MEB Açık Öğretim Lisesi tarafından yayımlanan sınav kitapçıklarına aittir; proje eğitim amaçlıdır, resmî bir MEB uygulaması değildir. Ayrıntılar: `docs-README.md`.

© 2026 Hamza Özcan.
