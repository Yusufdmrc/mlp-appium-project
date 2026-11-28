# Android locator doğrulaması — 28 Kasım 2026

Bağlı fiziksel Redmi M2101K6G cihazındaki `tr.sisal.millipiyango.test`, sürüm **1.9.9 (390)** incelendi. Kontroller Appium UiAutomator2 üzerinden, native context içinde yapıldı. iPhone çevrimdışıydı; mevcut iOS locatorları korunmuştur, yeni iOS locatorları tahmin edilmemiştir.

## Güncellenen alanlar

| Page Object | İlgili cihaz ekranında tekil eşleşen locator alanı | Kapsam |
| --- | ---: | --- |
| PasswordRetrievalPage | 7 | Şifremi unuttum bağlantısı, kimlik/doğum tarihi/iletişim alanları, devam, OTP ve onay |
| PasswordUpdatePage | 3 | Yeni şifre, tekrar ve kaydet |
| TicketInquiryPage | 7 | Kontrolör, elle giriş, seri numarası, sorgula ve üç sonuç durumu |
| LotteryGamesPage | 27 | Ana sayfa oyunları, oyun kontrolleri, mevcut biletin başlığı ve detay değerleri |
| HomePage | 4 | Dört oyunun gerçek accessibility ID'leri |
| DrawResultsPage | 8 | Çekilişler navigasyonu ve yedi oyun filtresi |
| GamingHistoryPage | 25 | Oyun/durum filtreleri, tarih menüsü, bilet listesi ve detay alanları |
| **Toplam** | **81** | Her alan, ait olduğu cihaz ekranının kaydedilmiş hiyerarşisinde tam bir öğeyle eşleşti |

`ticketDetailButtons` bir listedir; doğrulama ekranında bir görünür Detay düğmesi vardı. Liste sayısının her hesapta bir olması beklenmez.

## Locatorla birlikte gereken gezinme düzeltmeleri

- Ana sayfadaki oyun sekmesi banner'ı değiştiriyor. `HomePage` ve `LotteryGamesPage` artık ilgili banner'a da tıklıyor.
- Ekran dışındaki sekmeler `AndroidActions.scrollHorizontallyToElement` ile ilgili şerit üzerinde kaydırılarak bulunuyor. Locator doğrudan hedefi seçiyor. WebView içinde `UiScrollable.scrollIntoView` bazen kapsayıcıyı döndürdüğü için bu dönüş değeri tıklama hedefi olarak kullanılmıyor.
- Çekiliş filtresi seçildiği anda uygulanıyor; ayrı bir uygulama düğmesi bulunmadığı için boş `filterButton` çağrısı kaldırıldı. Feature dosyasındaki ASCII oyun adları da kabul ediliyor.
- Geçmişteki tarih seçicisi sabit `Tarih Aralığı` etiketinin yanındaki alanla bulunuyor. Seçilen güne/aya bağlı olarak değişen accessibility ID'ye bağlı kalmıyor.
- Bilet sorgulama, `Kontrolör` → `Enter code manually` yolunu kullanıyor. İlk kamera izin penceresi cihaz hazırlığı sırasında ele alınmalıdır.
- Makbuz değerleri sabit hesap/tarih/tutarla seçilmiyor; `Oyun kodu`, `Tarih`, `Seri numarası`, `Hesap Bilgisi`, `Oyun No`, `Kolon sayısı` etiketlerini izleyen değerler seçiliyor. Mevcut bir biletin Detaylar bölümü açılarak incelendi. Satın alma sonrası aynı yapının kullanıldığı ayrıca kanıtlanmış değildir.

## Doğrulama sınırları

`mvn clean test-compile` başarılıdır. Locator sayıları derlenmiş sınıfların `@AndroidFindBy` annotation'ları kullanılarak, ilgili gerçek cihaz hiyerarşileri üzerinde kontrol edildi. Bu kontrol uçtan uca Cucumber senaryolarının geçtiği anlamına gelmez.

Derlenmiş Page Object'ler ve PageFactory kullanılarak mevcut Appium oturumuna bağlanan geçici Java kontrollerinde:

- `DrawResultsPage.filterByGame` ile altı oyun ve Tüm Oyunlar seçimi, hedef locatorların tekilliği ve görünürlüğü geçti. Sonuç kartlarının iş kuralları kontrol edilmedi.
- `HomePage` ile On Numara, Sayısal Loto ve Süper Loto'ya geçildi; bu oyunlarda Sen Seç, Sistem Oyunu, Rastgele ve SATIN AL kontrolleri bulundu. SATIN AL düğmesine basılmadı.
- `LotteryGamesPage.navigateToLotteryGame` üzerinden Sayısal Loto'ya geçiş ayrıca geçti.
- `GamingHistoryPage` içindeki yedi oyun, beş durum ve yedi tarih seçeneği PageFactory ile bulundu. Tarih seçicisi hem Son 3 ay hem Bugün durumunda ve sayfa yeniden açıldıktan sonra doğrulandı. Geçmiş biletlerin filtre sonucuna uygunluğu kontrol edilmedi.

Şifre kurtarma ve test OTP onayıyla şifre güncelleme formu açıldı. Şifre kaydedilmedi ve yeni bilet alınmadı. Bilet sorgulamada kazanan, kaybeden ve geçersiz sonuçlar gerçekten açıldı.

Şans Topu oyun ekranı canlı kontrolde `Error initializing` ve `Site şu anda kullanılamıyor` mesajlarını gösterdi. Ana sayfa sekmesi/banner geçişi yapıldı; bu oyunun iç kontrolleri doğrulanamadı.

UiAutomator2'nin OTP alanına native `sendKeys` çağrısı `ACTION_SET_PROGRESS` hatası verdi; test OTP cihaz klavye girdisiyle girildi. OTP locatorı doğrulandı, mevcut `enterAndSubmitOtp` metodunun tamamı geçmiş sayılmaz. Doğum tarihi takvimi açıkken DEVAM düğmesini örtebildiği için cihaz incelemesinde tarih takvimden seçilip kapatıldı.

`GamingHistorySteps` içindeki mevcut boş adımlar ve parametre sayısı sorunları ile `DrawResultsPage.verifyResultsBelongToGame` içindeki boş doğrulama bu locator çalışmasında uygulanmadı.

## Hâlâ cihazda doğrulanması gereken eski locatorlar

Bu sekiz alanın eski yer tutucuları korunup ilgili bölümler TODO ile işaretlendi:

- `PasswordUpdatePage`: `navigateLoginButton`, `passwordUpdateSuccessLabel` — şifre kaydı sonrası başarı ekranı açılmadı.
- `LotteryGamesPage`: `confirmButton` — satın alma onayı açılmadı.
- `LotteryGamesPage`: `receiptWaitingForDrawTitle`, `receiptDrawNoTitle`, `receiptHourTitle`, `receiptMinuteTitle`, `receiptDateTitle` — yeni satın alma sonrası geri sayım bloğu açılmadı.

Bu ekranlar açıldığında locatorlar yeniden cihazdan alınmalıdır. iOS'un tamamı ayrıca bağlı bir cihazla doğrulanmalıdır.
