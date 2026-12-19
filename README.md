# PointY

Android cihazlar için harici mouse ve ekran kalemiyle kontrol edilen özel ekran işaretçisi.

## MVP özellikleri

- Uygulama içindeki etkileşim alanında harici mouse/stylus hareketlerini alma.
- Özelleştirilebilir pointer rengi, boyutu ve hareket izi.
- Basılı durum göstergesi ve destekleyen kalemlerde basınca göre büyüyen halka ile basınç değeri.
- Kotlin, Jetpack Compose ve Android 8.0 (API 26) veya üzeri.

## Derleme

JDK 17 ve Android SDK 35 gereklidir.

```bash
./gradlew testDebugUnitTest assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Kullanım

Uygulamayı açın, harici mouse veya stylus ile geniş etkileşim alanına gelin ve işaretçiyi hareket ettirin. Alt paneldeki kontrollerle rengi, boyutu ve hareket izini değiştirin.

## Bilinen sınırlar

- Bu MVP yalnızca uygulama içinde çalışır; sistem geneli overlay içermez.
- Sistem işaretçisini gizleme ve stylus basınç davranışı cihaz üreticisine ve Android sürümüne göre değişebilir.
