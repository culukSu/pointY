# PointY

Android cihazlar için harici mouse ve ekran kalemiyle kontrol edilen özel ekran işaretçisi.

## MVP özellikleri

- Uygulama içindeki etkileşim alanında harici mouse/stylus hareketlerini alma.
- Özelleştirilebilir pointer rengi, boyutu ve bir saniyede yavaşça solan hareket çizgisi.
- Hareket çizgisi ve basınç halkası için ayrı aç/kapa anahtarları.
- Basılı durum göstergesi; destekleyen kalemlerde isteğe bağlı basınç halkası ve basınç değeri.
- Kotlin, Jetpack Compose ve Android 8.0 (API 26) veya üzeri.

## Deneysel overlay PoC

Android 14 (API 34) veya üzeri cihazlarda, ana ekrandaki **Deneysel sistem geneli modu** bağlantısı deneysel overlay ekranını açar.

- Özellik varsayılan olarak kapalıdır ve Accessibility servisinin etkinleştirilmesi takibi başlatmaz.
- Diğer uygulamalar üzerinde gösterme izni ve Accessibility servisi kullanıcı tarafından ayrıca etkinleştirilmelidir.
- Mouse absolute/relative ve stylus/Bluetooth kaynakları ayrı seçilebilir.
- **Risk:** Public `setMotionEventSources` API’si seçilen kaynaklardaki motion event’leri diğer uygulamalara iletmeyebilir. Bu nedenle PoC yalnızca test cihazında ve uyarı onayından sonra başlatılmalıdır.
- Overlay varsayılan mavi pointer, solan çizgi ve basınç halkasıyla açılır; ana ekranın renk/boyut ayarlarını paylaşmaz.
- Test bittiğinde **Testi durdur** düğmesi kaynak maskesini sıfırlar ve overlay’i kaldırır.

Hedef test cihazı: Honor MagicPad 2, Android 16 / MagicOS 10. PoC APK sürümü: `0.2.0`.

Ayrıntılı cihaz testi: [docs/experimental-overlay-test.md](docs/experimental-overlay-test.md).

## Derleme

JDK 17 ve Android SDK 35 gereklidir.

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Kullanım

Uygulamayı açın, harici mouse veya stylus ile geniş etkileşim alanına gelin ve işaretçiyi hareket ettirin. Alt paneldeki kontrollerle rengi, boyutu, hareket çizgisini ve basınç halkasını değiştirin.

## Bilinen sınırlar

- Uygulama içi mod varsayılandır. Sistem geneli mod deneyseldir ve seçilen girdileri tüketebilir.
- Sistem işaretçisini gizleme, overlay davranışı ve stylus basıncı cihaz üreticisine ve Android sürümüne göre değişebilir.
- Public Android API’si pasif ve sistem geneli mouse/stylus gözlemi garanti etmez; AOSP’deki pasif observation ayrımı hidden/TestApi’dir.
