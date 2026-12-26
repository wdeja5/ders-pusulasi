# Ders Pusulası

Grup ödevlerinde kimin hangi işi yaptığını ve teslim tarihlerini takip etmek için yapılmış Android uygulaması. Mobil programlama dersi için grup projesi olarak hazırlandı.

| Görevler | Yeni görev |
|---|---|
| <img src="docs/images/ana-ekran.png" width="280"> | <img src="docs/images/gorev-ekle.png" width="280"> |

## Neden?

Grup ödevlerinde görevler mesajlaşma uygulamalarında kayboluyor. Ders Pusulası görevi, sorumlu kişiyi, teslim gününü, önceliği ve ilerlemeyi tek ekranda toplar ve önce hangi işe bakılması gerektiğini gösterir.

## Özellikler

- Görev ekleme, tamamlama ve silme
- Sorumlu kişiye göre filtreleme
- Toplam, bugünkü, riskli ve biten görev sayıları
- İlerleme yüzdesi
- Risk puanına göre sıralama
- Uygulama kapansa bile kalan kayıtlar

## Risk puanı nasıl hesaplanır?

Her görev 0 ile 100 arasında bir puan alır:

| Etken | Katkı |
|---|---|
| Teslim tarihi | Gününde veya gecikmişse 45, 1 gün 36, 3 güne kadar 28, 7 güne kadar 18, sonrası 8 |
| Öncelik (1-5) | Öncelik × 9 |
| İlerleme | (100 − ilerleme) ÷ 3 |

80 ve üstü "Kritik", 60 ve üstü "Risk" olarak gösterilir. Biten görevin puanı sıfırdır.

## Teknik yapı

- **Kotlin**, Android 6.0 ve üstü (minSdk 23), ek kütüphane yok
- Arayüz XML yerine kodla kuruldu
- Görevler `SharedPreferences` içinde JSON olarak saklanır
- `StudyTask.kt` görev modelini ve risk hesabını, `MainActivity.kt` ekranı içerir
- Tarih ve risk hesabı için 5 birim testi var

## Çalıştırma

Android Studio ile aç ve çalıştır, ya da:

```bash
./gradlew assembleDebug        # APK
./gradlew testDebugUnitTest    # testler
```

---

**English summary:** An Android app in Kotlin for tracking who does what in group assignments. It ranks tasks with a risk score based on deadline, priority and progress. Made as a group project for a mobile programming course.
