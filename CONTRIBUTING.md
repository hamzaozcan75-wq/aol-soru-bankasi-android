# Katkıda Bulunma

AÖL Soru Bankası'na katkıda bulunmayı düşündüğün için teşekkürler! Aşağıdaki kısa rehber, süreci herkes için tutarlı kılar.

## Geliştirme Ortamı

- JDK 17 (Temurin önerilir)
- Android SDK 34
- Gradle 8.7 (repo içindeki `gradlew` wrapper'ını kullan)

Derleme ve test:

```bash
cd android
./gradlew assembleDebug          # Debug APK
./gradlew testDebugUnitTest      # Birim testler
```

> Depo kökünde değil, `android/` klasöründe çalışılır. Gradle komutlarını her zaman `android/` dizininden ver.

## İş Akışı

1. Depoyu fork'la veya bir feature dalı aç (örn. `feat/arama-filtresi`).
2. Değişikliğini küçük ve odaklı tut; tek PR tek konu.
3. `./gradlew testDebugUnitTest` ve `./gradlew assembleDebug` komutlarının geçtiğinden emin ol. CI her push ve PR'da bunları otomatik çalıştırır.
4. Açıklayıcı bir PR başlığı ve açıklaması yaz; ekran görüntüsü veya video eklemek incelemeyi hızlandırır.

## Dal ve Commit Adlandırma

- Dallar: `feat/...`, `fix/...`, `docs/...`, `chore/...`
- Commit'ler kısa emil kipi ile: `feat: soru metni araması ekle`

## Sürümlendirme

Sürüm etiketleri `v<ana><alt><yama>` biçimindedir (örn. `v1.1.0`). Bir etiket itildiğinde GitHub Actions release APK'yı otomatik derleyip GitHub Releases sayfasına yükler.

## Hata Bildirimi

Hata bildirimlerinde [hata raporu şablonunu](.github/ISSUE_TEMPLATE/bug_report.yml) kullan; sürüm, cihaz ve yeniden üretim adımları sorunu hızla çözer.

## Davranış Kuralları

Sayılı, yapıcı ve konuya odaklı kal. Soru içerikleriyle ilgili telif konularında hassas ol: veri MEB'in yayımladığı kitapçıklardan türetilir.
