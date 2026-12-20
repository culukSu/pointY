# PointY

Android cihazlar için harici mouse ve ekran kalemiyle kontrol edilen özel ekran işaretçisi.

## MVP özellikleri

- Uygulama içindeki etkileşim alanında harici mouse/stylus hareketlerini alma.
- Özelleştirilebilir pointer rengi, boyutu ve **250–5000 ms** arasında ayarlanabilen, yavaşça solan hareket çizgisi.
- Hareket çizgisi ve basınç halkası için ayrı aç/kapa anahtarları.
- Basılı durum göstergesi; destekleyen kalemlerde isteğe bağlı basınç halkası ve basınç değeri.
- Kotlin, Jetpack Compose ve Android 8.0 (API 26) veya üzeri.

## Deneysel overlay PoC

Android 14 (API 34) veya üzeri cihazlarda, ana ekrandaki **Deneysel sistem geneli modu** bağlantısı deneysel overlay ekranını açar.

- Özellik varsayılan olarak kapalıdır ve Accessibility servisinin etkinleştirilmesi takibi başlatmaz.
- Diğer uygulamalar üzerinde gösterme izni ve Accessibility servisi kullanıcı tarafından ayrıca etkinleştirilmelidir.
- Mouse absolute/relative ve stylus/Bluetooth kaynakları ayrı seçilebilir.
- Başlatma, ekranın sağ üstünde **52 dp’lik dairesel bir switch** gösterir. Normal modda el, Pointer modunda lazer, filtre nedeniyle engellendiğinde turuncu zemin üzerinde el ikonu görünür.
- Pointer moduna geçmek seçilen girdileri tüketebilir; Normal moda dönmek motion kaynaklarını sıfırlar ve normal girdiyi geri getirir. Pointer modunda seçilen mouse/stylus ile switch’e basıldığında event, switch sınırları içinde yakalanıp mod değiştirilir.
- **Uygulama filtresi:** Son ön plan uygulamasını veya manuel paket adını yerel allowlist’e ekleyebilirsin. Filtre açıkken seçili olmayan uygulamada pointer gizlenir ve motion kaynakları sıfırlanır. Liste boşken hiçbir uygulamada pointer gösterilmez.
- Paket listesi yalnızca cihazda `SharedPreferences` içinde saklanır. Yüklü uygulamalar taranmaz, pencere içeriği okunmaz ve liste cihaz dışına gönderilmez.
- Pointer rengi, boyutu, çizgi silinme süresi, hareket çizgisi ve basınç halkası ayarları cihazda saklanır; ana ekrandan değiştirildiğinde uygulama içi view ve overlay tarafından canlı uygulanır.
- **PoC’yi tamamen durdur** düğmesi her iki overlay’i kaldırır ve motion kaynaklarını sıfırlar.
- Yüzen switch’e basılı tutup sürükleyerek ekran içinde taşıyabilirsin. Kısa dokunuş modu değiştirir; sürüklemeyi bırakmak modu değiştirmez. Konum PoC oturumu boyunca korunur ve ekran döndüğünde görünür alan içine kıstırılır.

**Risk:** Public `setMotionEventSources` API’si seçilen kaynaklardaki motion event’leri diğer uygulamalara iletmeyebilir. Bu nedenle PoC yalnızca test cihazında ve uyarı onayından sonra kullanılmalıdır.

Hedef test cihazı: Honor MagicPad 2, Android 16 / MagicOS 10. PoC APK sürümü: `0.3.2`.

Ayrıntılı cihaz testi: [docs/experimental-overlay-test.md](docs/experimental-overlay-test.md).

## Derleme

JDK 17 ve Android SDK 35 gereklidir.

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Kullanım

Uygulamayı açın, harici mouse veya stylus ile geniş etkileşim alanına gelin ve işaretçiyi hareket ettirin. Alt paneldeki kontrollerle rengi, boyutu, çizgi silinme süresini, hareket çizgisini ve basınç halkasını değiştirin.

## Bilinen sınırlar

- Uygulama içi mod varsayılandır. Sistem geneli mod deneyseldir ve Pointer modunda seçilen girdileri tüketebilir.
- Sistem işaretçisini gizleme, overlay davranışı ve stylus basıncı cihaz üreticisine ve Android sürümüne göre değişebilir.
- Public Android API’si pasif ve sistem geneli mouse/stylus gözlemi garanti etmez; AOSP’deki pasif observation ayrımı hidden/TestApi’dir.
