# Deneysel overlay PoC test protokolü

## Amaç

Honor MagicPad 2 ve Android 16 / MagicOS 10 üzerinde yüzen mod anahtarını, uygulama allowlist’ini ve ayarlanabilir çizgi süresini doğrulamak.

## Risk

Pointer modunda public `setMotionEventSources` API’si seçilen kaynaklardaki event’leri diğer uygulamalara iletmeyebilir. Mouse veya stylus diğer uygulamalarda çalışmayı durdurabilir. Test yalnızca yedek bir test cihazında yapılmalıdır. Parmak dokunmatiği için `SOURCE_TOUCHSCREEN` seçilmemelidir.

## Önkoşullar

- Honor MagicPad 2, Android 16 / MagicOS 10.
- PointY `0.3.0` debug APK’sı.
- Test edilecek harici mouse ve/veya Magic-Pencil 3.
- Cihazda önemli veri veya hesap bulunmaması önerilir.

## İlk kurulum

1. PointY ana ekranında **Deneysel sistem geneli modu (PoC)** bağlantısını aç.
2. **Overlay iznini aç** düğmesiyle PointY için diğer uygulamalar üzerinde gösterme izni ver.
3. **Erişilebilirlik ayarlarını aç** ve **PointY Deneysel Pointer** servisini etkinleştir.
4. PointY’e dön ve **Servis bağlı. Takip kapalı.** mesajını doğrula.
5. Henüz yüzen switch’i başlatma. Mouse/stylus ile başka bir uygulamada normal girdi çalışmaya devam etmeli ve overlay görünmemeli.

## Test 1 — Yüzen switch ve mod geçişi

1. Yalnızca mouse veya yalnızca stylus kaynağını seç.
2. **Yüzen switch’i etkinleştir** düğmesine bas ve uyarıyı onayla.
3. Ekranın sağ üstünde **Normal** yazan yüzen kontrolün görünmesini doğrula. Bu aşamada girdi tüketilmemeli.
4. Başka bir uygulamaya geç ve yüzen kontrole dokunarak **Pointer** moduna geç.
5. Pointer overlay’inin görünmesini, event sayısının artmasını ve seçilen girdinin diğer uygulamadaki davranışını kaydet.
6. Yüzen kontrole tekrar dokunarak **Normal** moduna dön. Overlay kalkmalı ve normal girdi geri gelmeli.
7. Yüzen kontrolün MagicOS altında dokunmatik olarak çalışıp çalışmadığını özellikle kaydet.

## Test 2 — Çizgi silinme süresi

1. Ana ekranda çizgi süresini **250 ms**, **1000 ms** ve **5000 ms** olarak ayrı ayrı dene.
2. Hem uygulama içi pointer’da hem overlay pointer’da çizginin seçilen süreye yakın biçimde solduğunu gözlemle.
3. PointY’i kapatıp aç; seçilen sürenin korunduğunu doğrula.
4. Süreyi Pointer modu etkinken değiştir ve overlay’in yeni süreyi kullanıp kullanmadığını kontrol et.

## Test 3 — Uygulama allowlist’i

1. **Yalnızca seçili uygulamalarda göster** filtresini aç. Liste boşken Pointer modu istesen bile pointer hiçbir uygulamada görünmemeli ve girdi tüketilmemeli.
2. Allowlist’e eklemek istediğin uygulamayı aç, sonra PointY’e dön.
3. **Son uygulamayı allowlist’e ekle** düğmesini kullan. Alternatif olarak paket adını manuel gir.
4. Hedef uygulamaya dön ve yüzen switch ile Pointer moduna geç. Pointer ve event takibi yalnızca bu uygulamada çalışmalı.
5. Başka bir uygulamaya geç. Pointer gizlenmeli, motion kaynakları sıfırlanmalı ve normal girdi korunmalı. Yüzen kontrol **Filtreli** göstermeli.
6. Filtreli durumdayken yüzen kontrole dokun; Pointer isteği iptal edilmeli ve kontrol **Normal** moda dönmeli.
7. Listeden uygulamayı kaldır ve boş listenin yeniden her yeri engellediğini doğrula.
8. Filtreyi kapat; önceki global Pointer davranışının geri geldiğini doğrula.

## Test 4 — Parmak girdisi ve koordinat hizası

1. Pointer modu etkinken parmağınla başka bir uygulamada kaydırma ve dokunma dene. `SOURCE_TOUCHSCREEN` seçilmediği için parmak girdisi devam etmeli.
2. Pointer’ı ekranın dört köşesine ve status bar yakınına götür.
3. Event X/Y değerleriyle çizilen pointer arasında sabit bir offset varsa bunu kaydet.

## Test 5 — Durdurma ve izin kaldırma

1. **PoC’yi tamamen durdur** düğmesine bas. Her iki overlay kalkmalı ve seçilen girdi normale dönmeli.
2. PoC’yi yeniden başlat, ardından Accessibility servisini devre dışı bırak. Overlay’ler kalkmalı ve girdi normale dönmeli.
3. PoC’yi yeniden başlat, overlay iznini geri al ve PointY’e dön veya uygulama değiştir. PoC durmalı ve girdi normale dönmeli.

## Kayıt şablonu

- APK sürümü:
- MagicOS sürümü:
- Seçilen kaynak:
- Yüzen switch dokunmatiği çalıştı mı:
- Normal/Pointer geçişleri çalıştı mı:
- Event sayısı ve source hex:
- Action değerleri:
- X/Y örnekleri ve koordinat offset’i:
- Basınç değerleri:
- Çizgi süreleri:
- Allowlist’teki paketler:
- Seçili olmayan uygulamada pointer/girdi davranışı:
- Filtreli durumdan Normal moda dönüş:
- Parmak girdisi etkilendi mi:
- Durdurunca girdi normale döndü mü:
- Crash/ANR:

## Sonuç değerlendirme

- **Mod geçişleri ve allowlist çalışıyor, durdurunca her şey normale dönüyor:** PoC başarılı. Production için pasif girdi gözlemi hâlâ public API sınırlamasına tabi.
- **Event alınmıyor:** MagicOS kaynak raporlaması farklı olabilir. Mouse/stylus için diğer kaynak kombinasyonu ve cihazın input device raporu incelenmeli.
- **Yüzen switch dokunmatiği çalışmıyor:** MagicOS overlay touch kısıtı olabilir; alternatif accessibility overlay veya sistem destekli kontrol gerekebilir.
- **Overlay açılamıyor:** MagicOS overlay kısıtı olabilir. Accessibility overlay alternatifi ayrıca değerlendirilmeli.
- **Durdurunca girdi normale dönmüyor:** Hemen Accessibility servisini devre dışı bırak ve bunu kritik hata olarak raporla.

Koordinatlar ve event içerikleri uygulama tarafından kalıcı olarak kaydedilmez veya loglanmaz; yalnızca test sırasında ekranda gösterilir. Allowlist paket adları yalnızca cihazdaki SharedPreferences dosyasında saklanır.
