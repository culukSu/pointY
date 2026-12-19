# Deneysel overlay PoC test protokolü

## Amaç

Honor MagicPad 2 ve Android 16 / MagicOS 10 üzerinde şu soruları yanıtlamak:

1. AccessibilityService seçilen mouse/stylus kaynaklarından `onMotionEvent` alıyor mu?
2. `TYPE_APPLICATION_OVERLAY` ile pointer diğer uygulamalar üzerinde çizilebiliyor mu?
3. Event koordinatları overlay üzerinde doğru hizalanıyor mu?
4. Seçilen girdiler diğer uygulamalarda gerçekten tüketiliyor mu?
5. Testi durdurunca overlay kalkıyor ve normal girdi geri geliyor mu?

## Risk

Public `setMotionEventSources` API’si seçilen kaynaklardaki event’leri diğer uygulamalara iletmeyebilir. Mouse veya stylus diğer uygulamalarda çalışmayı durdurabilir. Test yalnızca yedek bir test cihazında yapılmalıdır. Parmak dokunmatiği için `SOURCE_TOUCHSCREEN` seçilmemelidir.

## Önkoşullar

- Honor MagicPad 2, Android 16 / MagicOS 10.
- PointY `0.2.0` debug APK’sı.
- Test edilecek harici mouse ve/veya Magic-Pencil 3.
- Cihazda önemli veri veya hesap bulunmaması önerilir.

## İlk kurulum

1. PointY ana ekranında **Deneysel sistem geneli modu (PoC)** bağlantısını aç.
2. **Overlay iznini aç** düğmesiyle PointY için diğer uygulamalar üzerinde gösterme izni ver.
3. **Erişilebilirlik ayarlarını aç** düğmesiyle sistem ayarlarına git.
4. **PointY Deneysel Pointer** servisini etkinleştir ve uyarıyı okuyup onayla.
5. PointY’e dön. Ekranda **Servis bağlı. Takip kapalı.** mesajını doğrula.
6. Henüz test başlatma; mouse/stylus ile başka bir uygulamada normal girdi çalışmaya devam etmeli ve overlay görünmemeli.

## Test 1 — Mouse kaynakları

1. Yalnızca **Mouse kaynaklarını dinle** anahtarını aç.
2. **Riskli testi başlat** düğmesine bas ve girdi kaybı uyarısını onayla.
3. Not uygulaması veya tarayıcı gibi başka bir uygulamaya geç.
4. Mouse’u hareket ettir, hover ve tıklama dene.
5. PointY’e dön; event sayısı, kaynak hex değeri, action, X/Y ve basınç alanlarını kaydet.
6. Overlay’in pointer hareketini izleyip izlemediğini ve diğer uygulamadaki mouse davranışını kaydet.
7. **Testi durdur** düğmesine bas ve aynı uygulamada mouse’un normale dönüp dönmediğini doğrula.

## Test 2 — Stylus kaynakları

1. Mouse seçimini kapat, yalnızca **Stylus kaynaklarını dinle** anahtarını aç.
2. Testi başlat ve başka bir uygulamaya geç.
3. Magic-Pencil 3 ile hover, ekran teması, çizim ve basınç dene.
4. PointY’deki event kaynağını özellikle kaydet: normal stylus ve Bluetooth stylus farklı değerler üretebilir.
5. Overlay çizgisini, basınç halkasını ve diğer uygulamadaki kalem davranışını kaydet.
6. Testi durdur ve kalemin normale dönüp dönmediğini doğrula.

## Test 3 — Parmak girdisi ve koordinat hizası

1. Mouse veya stylus testi etkinken parmağınla başka bir uygulamada kaydırma ve dokunma dene. `SOURCE_TOUCHSCREEN` seçilmediği için parmak girdisi devam etmeli.
2. Pointer’ı ekranın dört köşesine ve status bar yakınına götür.
3. Event X/Y değerleriyle çizilen pointer arasında sabit bir offset varsa bunu kaydet.

## Test 4 — Durdurma ve servis kaldırma

1. Test etkinken **Testi durdur** düğmesine bas. Overlay kalkmalı ve seçilen girdi normale dönmeli.
2. Testi yeniden başlat, ardından sistem ayarlarından Accessibility servisini devre dışı bırak. Overlay kalkmalı ve girdi normale dönmeli.
3. Testi yeniden başlat, overlay iznini sistem ayarlarından geri al ve PointY’e dön. Overlay ve kaynak kullanımı sona ermeli.

## Kayıt şablonu

- APK sürümü:
- MagicOS sürümü:
- Seçilen kaynak:
- Event sayısı:
- Event source hex:
- Action değerleri:
- X/Y örnekleri:
- Basınç değerleri:
- Overlay görünür mü:
- Koordinat offset’i:
- Diğer uygulamadaki mouse/stylus davranışı:
- Parmak girdisi etkilendi mi:
- Durdurunca girdi normale döndü mü:
- Crash/ANR:

## Sonuç değerlendirme

- **Event alınıyor ve durdurunca her şey normale dönüyor:** Teknik PoC başarılı. Ancak public API girdiyi tükettiği için pasif production overlay hâlâ ayrıca çözülmesi gereken bir sorun.
- **Event alınmıyor:** MagicOS kaynak raporlaması farklı olabilir. Mouse/stylus için diğer kaynak kombinasyonu ve cihazın input device raporu incelenmeli.
- **Overlay açılamıyor:** MagicOS overlay kısıtı olabilir. Accessibility overlay alternatifi ayrıca değerlendirilmeli.
- **Durdurunca girdi normale dönmüyor:** Hemen Accessibility servisini devre dışı bırak ve bunu kritik hata olarak raporla.

Koordinatlar ve event içerikleri uygulama tarafından kalıcı olarak kaydedilmez veya loglanmaz; yalnızca test sırasında ekranda gösterilir.
