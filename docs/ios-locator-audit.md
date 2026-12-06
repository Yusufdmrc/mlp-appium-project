# iOS locator incelemesi — 6 Aralık 2026

## Cihaz ve Appium bağlantısı

- iPhone 13 kabloyla bağlı, eşleşmiş; Developer Mode açık.
- Milli Piyango test uygulaması: 1.9.9 (456), iOS 27.0.1.
- Xcode 26.4, iOS SDK 26.4; Appium 3.4.2, XCUITest 11.17.4.
- İlk oturum WDA imzalama hatasıyla açılmadı. Yerel yapılandırmadaki takım
  kimliği sertifikanın gerçek takımıyla eşleştirildi. Sertifika adının sonundaki
  parantezli kimlik Team ID değildi.
- Mevcut Xcode hesabıyla yeni WDA profili oluşturuldu. WDA, minimum iOS 17.0
  hedefiyle derlendi ve yüklendi. Kullanıcı telefondan geliştiriciye güven verdi.
- Ardından gerçek Appium oturumu açıldı; UI ağacı ve ekran görüntüsü alındı.
- Yerel yapılandırma `iosUsePrebuiltWDA=true` kullanıyor. İmzalı ürünler kalıcı
  DerivedData klasöründe; yeniden üretme komutu: `python3 scripts/build-ios-wda.py`.
- Oluşturulan profilin gözlenen son tarihi: **13 Aralık 2026**. Süre dolduğunda
  WDA yeniden derlenmeli. Kişisel hesap ve cihaz değerleri özel config dosyasında.

## Düzeltilen locatorlar ve davranışlar

Tanımlar bağlı iPhone'un UI ağacından alındı; Android'den çevrilmedi.

| Sayfa | Değişiklik |
| --- | --- |
| DrawResultsPage | 7 eksik iOS filtre tanımı eklendi; çekiliş navigasyonu düzeltildi. |
| GamingHistoryPage | Navigasyon, 7 oyun filtresi, 4 durum filtresi, tarih menüsü ve 7 tarih seçeneği için 20 iOS tanımı eklendi. |
| HomePage | 4 kategori locatorı düzeltildi; kategori sonrasında ilgili `*_play_button` ile oyun formu açılıyor. |
| LotteryGamesPage | 4 kategori, Sen Seç, Sistem Oyunu, Rastgele ve SATIN AL olmak üzere 8 tanım düzeltildi. |
| PasswordRetrievalPage | Şifre hatırlatma bağlantısı, formdaki 4 alan/düğme ve OTP alanı/onay düğmesi düzeltildi. |
| TicketInquiryPage | Navigasyon, elle kod girişi, kod alanı, sorgulama ve 3 sonuç tanımı düzeltildi. Klavyenin Return düğmesi için ek iOS tanımı eklendi. |

- iOS, ekran dışındaki yatay filtreleri `visible=true` döndürebiliyor. Filtrenin
  merkezi ile içteki kaydırma alanının sınırları karşılaştırılıyor. Kaydırma
  `IOSActions` içinde sınırlı sayıda kontrollü sürüklemeyle yapılıyor.
- Çekiliş doğrulaması iOS'ta Android'in `checked` niteliği yerine listelenen
  çekilişlerin gerçek logo etiketlerini kontrol ediyor.
- iOS girişinde Face ID önerisi zaten kapalıysa zorunlu kapatma tıklaması yapılmıyor.
- Bilet sorgulamada klavye Return/Geç ile kapatılıyor; klavye açıkken SORGULA
  düğmesine tıklama etkisiz kalıyordu.
- `-Dplatform=ios` artık TestNG XML'deki Android varsayılanını geçersiz kılıyor;
  platform adı büyük/küçük harfe duyarlı değil.

## Doğrulama

- WDA: `build-for-testing` başarılı; gerçek cihazda Appium oturumu başarılı.
- Test hesabıyla giriş ve `balance_label`: cihazda görüldü.
- Ana sayfanın dört kategori ID'si ve ilgili oyun açma düğmeleri cihazda görüldü;
  On Numara oyun formu açıldı. Satın alma yapılmadı.
- Şifre hatırlatma başlangıç formu cihazda açıldı; kimlik/doğum tarihi/iletişim
  alanları ve DEVAM düğmesi incelendi. Şifre değiştirilmedi.
- `PasswordUpdateSuccess` OTP adımındaki zaman aşımı gerçek cihazda yeniden
  üretildi: `otp_input` bulunamıyordu. Gerçek iOS alanı `Enter your otp code`,
  onay düğmesi `ONAYLA` olarak düzeltildi. Mevcut yerel yapılandırmadaki kod
  girilip onaylandıktan sonra **“Tek kullanımlık kodun onaylandı, şimdi yeni
  şifreni oluşturabilirsin.”** mesajı ve iki şifre alanı cihazda doğrulandı.
  Sonraki kontrolde yeni şifre alanları dolduruldu, kaydetme işlemi yapıldı ve
  “Yeni Şifre Başarıyla Oluşturuldu” ekranı cihazda görüldü. Adsız iki iOS şifre
  alanı form sırasıyla ele alınıyor; ilk alan sonrası Bitti ile doğrulama
  tetikleniyor ve ikinci alanın etkinleşmesi bekleniyor. KAYDET, başarı mesajı
  ve GİRİŞ YAP locatorları cihaz kanıtına göre güncellendi.
  Tekrar girişte düz `tcId` yerine `<tcId>` örnek parametresi kullanılıyor;
  giriş formuna döndükten sonra yeniden Üye Girişi düğmesi aranmıyor.
  **Tam uçtan uca doğrulama tamamlanmadı:** son Cucumber çalışması OTP onayı
  aşamasında ilerleyemedi. Kullanıcı OTP sınırına ulaşıldığını bildirdi ve
  devam eden otomatik tekrarlar durduruldu. Yeni şifreyle tekrar giriş henüz
  doğrulanmadı; limit kalkınca `@PasswordUpdateSuccess` yeniden çalıştırılmalı.
  Temiz derleme başarılı. Özel yerel config içindeki `correct.password`,
  cihazda başarı mesajı alınan son şifre örneğiyle eşleştirildi. Bu şifreyle
  tekrar girişin ayrıca doğrulanması gerekiyor.
- Bilet sorgulamadaki mevcut üç fixture ile kazanan, kaybeden ve veri bulunamayan
  sonuçları cihazda görüldü.
- Biletlerim oyun/durum filtreleri ve yedi tarih seçeneği cihazda görüldü.
- `mvn clean test-compile`: başarılı (son kaynak değişiklikleri dahil).
- `mvn test -Dplatform=ios -Dcucumber.filter.tags=@TicketInquiry`: **başarılı**.
  Gerçek iPhone'da 3 senaryo / 9 adım geçti; TestNG: 3 test, 0 hata, 0 başarısız.
  Otomatik tekrar çalıştırıcısında tekrar gerektiren senaryo yok. Allure raporu
  Maven tarafından üretildi; rapor arayüzü bu çalışmada ayrıca incelenmedi.
- Gerçek cihazda Page Object metotlarıyla **21 duman kontrolü başarılı**:
  giriş/bakiye, 7 oyun filtresine tıklama, seçili durumun UI adına yansıdığı
  4 durum seçimi, seçili tarih etiketinin kontrol edildiği 7 tarih seçimi ve
  HomePage/LotteryGamesPage üzerinden 2 oyun formuna gezinme. Oyun filtrelerine
  tıklama kontrolleri boş liste üzerinde sonuçların oyuna ait olduğunu kanıtlamaz.
- Süper Loto çekiliş Cucumber senaryosu: filtreye erişim, kaydırma ve tıklama
  başarılı; sonuç ekranı **“Üzgünüz, sonuç bulunamadı.”** döndüğü için iş sonucu
  doğrulaması başarısız. Aynı senaryonun otomatik tekrarı da başarısız. Bu test
  başarılı olarak raporlanmadı; boş listeyi başarı sayacak değişiklik yapılmadı.

Son Cucumber HTML ve doğrulama özeti yerel `target/ios-validation/` klasöründedir.
Allure çıktısı `target/site/allure-maven-plugin/` altındadır. Önceden izlenen
`Reports/CucumberReport/` dosyaları bu değişikliğe dahil edilmedi.

## Veri veya uygulama desteği bekleyenler

Bu alanlar tamamlanmış/çalışıyor olarak kabul edilmemeli.

| Alan | Kalan iş ve gözlenen engel |
| --- | --- |
| GamingHistoryPage — 4 detay alanı | `ticketDetailButtons`, `ticketDetailTitle`, `losingTicketStatus`, `ticketDetailsSection`: mevcut hesapta son üç ayda kayıt yok. Biletli test hesabıyla açılıp toplanmalı. |
| GamingHistoryPage — Tümü durum eylemi | İncelenen iOS şeridi dört ayrı durum sunuyor; Android'deki Tümü kontrolünün eşdeğeri görülmedi. Varsayılan şerit `state_filter_Tümü` adını taşıyor; bu bir sıfırlama düğmesi değil. |
| GamingHistoryPage — seçili oyun doğrulaması | iOS kategori öğelerinde semantik selected/checked bilgisi yok. Sonuç verisi veya uygulamaya seçili durum accessibility bilgisi eklenmesi gerekiyor. Yalnız tıklamayı başarı kabul etmemek için açık hata veriliyor. |
| LotteryGamesPage — makbuz ve işlem sonrası alanlar | Mevcut 25 tanım henüz cihazda doğrulanmadı. Satın alma onayı, yeni makbuz ve tekrar oynama alanları veri/ayrı işlem gerektiriyor. |
| PasswordUpdateSuccess — tekrar giriş | Şifre kaydetme ve başarı ekranı görüldü; tam senaryonun yeni şifreyle giriş sonucu OTP sınırı nedeniyle doğrulanamadı. |
| LoginPage — hata metinleri | İki `error_message` tanımı bu çalışmada görülmedi; başarısız giriş ekranında ayrıca toplanmalı. |
| WithdrawalPage | Menü ve withdrawal navigasyonu doğrulandı. Açılan test ekranı bilgi/video içeriği gösterdi; IBAN ve para çekme formu görünmedi. Kalan 12 tanım doğrulanmadı; para transferi/IBAN değişikliği yapılmadı. |

## Kaynaklar

- [Appium: otomatik WDA imzalama](https://github.com/appium/appium-xcuitest-driver/blob/master/docs/getting-started/provisioning-profile/auto-config.md)
- [Appium: cihaz hazırlığı](https://github.com/appium/appium-xcuitest-driver/blob/master/docs/getting-started/device-setup.md)
