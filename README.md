# Anıt Rehberi (Android)

Türkiye'deki tarihi anıtları fotoğraftan tanıyan Android uygulaması. Kotlin ile yazıldı. Tanıma tamamen telefonda, OpenCV ORB öznitelik eşleştirmesiyle yapılıyor, internet bağlantısı gerekmiyor.

Mobil Programlama dersi projesidir. Aynı konunun görüntü işleme tarafı (ORB, SIFT ve MobileNetV2 karşılaştırması) ayrı bir repoda: [turkish-landmark-recognition](https://github.com/buseesimsek29/turkish-landmark-recognition)


## Özellikler

- Kameradan fotoğraf çekme ya da galeriden seçme
- OpenCV ORB ile cihaz üzerinde anıt tanıma ve eşleşme puanı
- Anıt bulunamayan fotoğraflar için ipuçlu "tanınamadı" ekranı
- Her anıt için genel bakış, tarihçe zaman çizelgesi ve mimari sekmeleri
- Türkçe sesli okuma (TextToSpeech)
- Anıtı haritada açma
- Room veritabanıyla inceleme geçmişi: kayda dokunarak anıtı açma, tek tek ya da toplu silme
- Açılış ekranı: uygulama açılırken referans fotoğraflar arka planda hazırlanır

## Tanınabilen anıtlar

Anıtkabir, Aspendos Antik Tiyatrosu, Ayasofya, Celsus Kütüphanesi, Dolmabahçe Sarayı, Galata Kulesi, Kız Kulesi, Mevlana Türbesi, Nemrut Dağı, Selimiye Camii, Sultanahmet Camii, Sümela Manastırı

## Nasıl çalışır

1. Fotoğraf, en uzun kenarı 1024 piksel olacak şekilde küçültülür ve griye çevrilir.
2. CLAHE ile kontrast dengelenir, bilateral filtreyle gürültü azaltılır.
3. ORB ile en fazla 2000 anahtar nokta ve ikili tanımlayıcı çıkarılır.
4.12 anıtın referans fotoğraflarıyla Hamming mesafesine göre eşleştirilir, Lowe oran testi (0,75) uygulanır.
5. Kalan eşleşmelerle RANSAC homografisi hesaplanır ve geometrik olarak tutarlı eşleşmeler (inlier) sayılır.
6. En çok inlier alan anıt seçilir. Puan 10'un altındaysa fotoğraf "tanınamadı" olarak işaretlenir.

## Sınırlamalar

ORB, referanslara benzer açıdan çekilmiş fotoğraflarda çok yüksek puan verir (aynı fotoğrafta 1000'in üzerinde eşleşme). Bakış açısı ve ışık çok değiştiğinde ise zorlanır. Örneğin havadan çekilmiş bir Anıtkabir fotoğrafı eşiğin altında kalır. Görüntü işleme projesinde aynı test setinde ORB %41, MobileNetV2 %88 doğruluk verdi.

Mobil tarafta ORB'nin seçilme nedeni, model gerektirmemesi ve yeni bir anıtın yalnızca fotoğraf eklenerek tanıtılabilmesidir.

## Yeni anıt ekleme

Kod değişikliği gerekmez:

1. `app/src/main/assets/referans/<anit_kodu>/` klasörüne anıtın fotoğraflarını koy.
2. `app/src/main/assets/anitlar.json` dosyasına aynı kodla anıtın bilgilerini ekle.

## Teknolojiler

Kotlin · XML Views ve ViewBinding · Material 3 · OpenCV 4.13 · Room 2.8 ve KSP · Coroutines ve Flow · SplashScreen API · minSdk 26, targetSdk 37

## Proje yapısı

```
app/src/main/
├── assets/
│   ├── anitlar.json
│   └── referans/              12 anıtın referans fotoğrafları
├── java/com/buse/anitrehberi/
│   ├── MainActivity.kt        ana ekran, kamera ve galeri
│   ├── DetayActivity.kt       tanıma sonucu ve anıt detayı
│   ├── GecmisActivity.kt      inceleme geçmişi
│   ├── tanima/Tanima.kt       ORB ve RANSAC ile tanıma
│   └── veri/                  anıt verisi ve Room veritabanı
└── res/
```

## Çalıştırma

1. Repoyu klonla ve Android Studio ile aç.
2. Gradle senkronizasyonunu bekle. OpenCV ilk seferde indirilir.
3. Android 8.0 (API 26) ya da üstü bir cihazda veya emülatörde çalıştır.


<img width="500" height="1000" alt="Screenshot_20261214_203803" src="https://github.com/user-attachments/assets/c7be0a65-072c-4ee9-af1c-d9f31bf042ba" />

<img width="500" height="1000" alt="Screenshot_20261214_203838" src="https://github.com/user-attachments/assets/ed9676a6-76e8-4252-a845-8e4c6d64b486" />

<img width="500" height="1000" alt="Screenshot_20261214_203822" src="https://github.com/user-attachments/assets/81a7d817-c720-4239-9356-13e335f67e2a" />




