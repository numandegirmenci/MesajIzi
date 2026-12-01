# Mesaj İzi

**SMS'lerinizi düzenleyin, önemli bildirimleri kaçırmayın.**

[![APK derlemesi](https://github.com/numandegirmenci/MesajIzi/actions/workflows/mesaj-izi-preview.yml/badge.svg)](https://github.com/numandegirmenci/MesajIzi/actions/workflows/mesaj-izi-preview.yml)
[![Sürümler](https://img.shields.io/github/v/release/numandegirmenci/MesajIzi?include_prereleases&label=Sürüm)](https://github.com/numandegirmenci/MesajIzi/releases)
[![İndirmeler](https://img.shields.io/github/downloads/numandegirmenci/MesajIzi/total?label=İndirme)](https://github.com/numandegirmenci/MesajIzi/releases)
[![SMS kuralları](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2Fnumandegirmenci%2FMesajIzi%2Fmain%2Fapp%2Fsrc%2Fmain%2Fassets%2Fdefault_rules.json&query=%24.rules.length&label=SMS%20kuralları&color=teal)](rules/)
[![Lisans](https://img.shields.io/badge/Lisans-Apache%202.0-blue)](LICENSE)

Mesaj İzi, Android için açık kaynaklı, çevrimdışı çalışan bir SMS yönetim uygulamasıdır. Gelen mesajları otomatik sınıflandırır; banka işlemlerini, faturaları, ödeme tarihlerini ve doğrulama kodlarını tek bir uygulamada düzenler.

Proje, [Clear SMS](https://github.com/itsluminous/ClearSMS) temel alınarak Türkiye'deki SMS biçimlerine uyarlanmıştır. Amaç, mevcut sade arayüzü koruyarak özellikle fatura, abonelik ve kritik kurum bildirimlerinin daha doğru algılanmasını sağlamaktır.

## APK indir ve kur

**[Mesaj İzi sürümleri ve APK indirme](https://github.com/numandegirmenci/MesajIzi/releases)**

1. Sürümler sayfasından en yeni önizleme sürümünü açın.
2. Eklenen dosyalar bölümündeki `MesajIzi-...apk` dosyasını indirin.
3. Android gerekli görürse ilgili kaynaktan uygulama yükleme iznini verin.
4. Mesaj İzi'ni açın ve varsayılan SMS uygulaması olarak seçin.
5. Mevcut mesajların içe aktarılması ve sınıflandırılması tamamlandıktan sonra Gelen kutusu, Finans ve Hatırlatmalar bölümlerini kullanın.

**Sistem gereksinimi:** Android 6.0 ve üzeri. Uygulama kimliği: `app.mesajizi`.

Önizleme APK'ları test amaçlıdır ve hata içerebilir. Test imzası değiştiğinde doğrudan güncelleme mümkün olmayabilir. Kaldırma işlemi yapmadan önce uygulama verilerinizi yedekleyin. Mesaj İzi henüz Google Play veya F-Droid üzerinden yayımlanmış bir ürün değildir.

## Ekran görüntüleri

Aşağıdaki ekran görüntüleri kaynak Clear SMS projesine aittir. Mesaj İzi mevcut ekran düzenini temel alır; görseller güncel Türkçe arayüzü birebir temsil etmez.

| Gelen kutusu | Finans | Hatırlatmalar |
| :---: | :---: | :---: |
| ![Gelen kutusu](docs/screenshots/inbox.png) | ![Finans özeti](docs/screenshots/finance.png) | ![Hatırlatmalar](docs/screenshots/alerts.png) |

| Hesap ayrıntıları | Ayarlar | Arama |
| :---: | :---: | :---: |
| ![Hesap ayrıntıları](docs/screenshots/account-detail.png) | ![Ayarlar](docs/screenshots/settings.png) | ![Arama](docs/screenshots/search.png) |

| İşlem bildirimleri | Doğrulama kodu | Bakiye kilidi | Koyu tema |
| :---: | :---: | :---: | :---: |
| ![İşlem bildirimleri](docs/screenshots/notifications.png) | ![Doğrulama kodu bildirimi](docs/screenshots/otp-notification.png) | ![Bakiye kilidi](docs/screenshots/balance-lock.png) | ![Koyu tema](docs/screenshots/dark-inbox.png) |

## Türkiye'ye özel geliştirmeler

| Mesaj türü | Algılanması hedeflenen bilgiler |
| --- | --- |
| Elektrik, su ve doğal gaz faturaları | Tutar, son ödeme tarihi ve abonelik numarası |
| Gecikmiş borç ve kesme ihbarları | Kritik ödeme uyarıları |
| Güç aşımı | Sözleşme gücü ve güç artırımı bildirimleri |
| Güvence bedeli | Bedel ve iade bildirimleri |
| Abonelik işlemleri | Başvuru, açılış, sonlandırma ve sayaç bilgileri |
| Kesinti ve arıza | Planlı kesinti, arıza ve enerjinin yeniden verilmesi |
| Belediye ve oda mesajları | Başvuru, ruhsat, ödeme ve kurum duyuruları |
| Banka mesajları | Kart harcaması, para transferi ve işlem bilgileri |
| Doğrulama kodları | Türkçe onay ve güvenlik kodları |

Türkçe kurallar; BEDAŞ, ASAT, BASKİ, KOSKİ, MASKİ, MEPAŞ, DEDAŞ, GDZ Elektrik, İZSU, İSKİ ve diğer kurumların çeşitli mesaj biçimlerine uyarlanmıştır.

Türk lirası tutarlarının farklı yazımları (`323.20 TL`, `1.234,50 TL`) ve noktalı tarihler (`15.12.2026`) için ayrıştırma geliştirilmiştir. Bugün ve yarın ifadeleri, mesajın kendi tarihine göre değerlendirilir. Farklı aboneliklere ait faturaların birbirine karışmasını önlemek amacıyla abonelik numarası bazlı ayrım eklenmiştir.

v0.4 ile doğrulama kodlarında iki nokta, belediye vergi bildirimlerinde Türkçe ay adları ve mağaza kampanyaları için tanıma kapsamı genişletildi. Bu özellikler önizleme aşamasındadır. Her kurumun bütün SMS biçimlerinin tanındığı veya tüm hatırlatmaların hatasız oluşturulduğu garanti edilmez.

## Temel özellikler

- **Akıllı gelen kutusu:** Önemli, tanıtım, kişisel, bilinmeyen, doğrulama kodu ve istenmeyen mesaj kategorileri.
- **Finans:** Banka hareketlerinden hesap, kart ve harcama özetleri; farklı para birimleri birbirine eklenmez.
- **Fatura ve hatırlatmalar:** Son ödeme tarihleri, yaklaşan ödemeler ve geçmiş hatırlatmalar.
- **Doğrulama kodları:** Kolay kopyalama, isteğe bağlı otomatik kopyalama ve otomatik silme.
- **SMS ve MMS:** Mesaj gönderme, alma, çift SIM, planlı gönderim ve resimli mesaj desteği. MMS işlemleri operatör desteğine bağlıdır.
- **Dolandırıcılık uyarıları:** Şüpheli mesajların kurallara göre işaretlenmesi; kesin güvenlik garantisi değildir.
- **Görünüm:** Açık, koyu ve sistem temaları; Android 12 ve üzeri cihazlarda dinamik renkler.
- **Kişiselleştirme:** Filtre sırası, görünür sekmeler, bildirimler, sabitlenen konuşmalar ve özel sınıflandırma kuralları.

## Ayrıntılı özellik listesi

### Mesajlaşma

- [x] Varsayılan SMS uygulaması olarak mesaj alma ve gönderme; önceki mesajları içe aktarma.
- [x] MMS alma, görüntüleme ve gönderme; fotoğraf seçme, kamera ve dosya ekleme. Görseller cihazda operatör boyut sınırına göre sıkıştırılır.
- [x] Operatör MMS'i kapatmışsa desteklenmeyen ek seçeneklerini gizleme; MMS göndermeyi ayarlardan kapatma.
- [x] Rehberdeki kişiyi düz metin olarak mesaja ekleme.
- [x] Çift SIM desteği, alıcıya göre SIM tercihi ve SIM göstergeleri.
- [x] SMS gönderimini planlama; yeniden başlatmadan sonra planı koruma.
- [x] Gönderim öncesi isteğe bağlı bekleme ve iptal.
- [x] Diğer uygulamalardaki SMS ve MMS bağlantılarını açma.
- [x] Konuşma bazlı taslaklar, uzun mesajlar için genişletilebilir yazma alanı.
- [x] Gönderiliyor, gönderildi, gerçek teslim raporuna göre teslim edildi ve gönderilemedi durumları; hata açıklaması ve yeniden deneme.
- [x] Mesaj kopyalama, iletme, paylaşma, seçme ve ayrıntıları görüntüleme.
- [x] Sayısal kısa kodlara yanıt, bağlantı ve telefon numaralarını açma.
- [x] Silme ve arşivleme işlemlerini geri alma.
- [x] Gönderim sırasında isteğe bağlı aksan kaldırma.
- [x] Kaydırma hareketleri ve hassasiyet alanı ayarları.
- [x] Geri dönüşüm kutusu, 30 günlük saklama, geri yükleme ve kalıcı silme.
- [x] Konuşmadan rehbere veya arama ekranına geçiş; isteğe bağlı doğrudan arama.
- [x] Konuşmaları sabitleme ve gönderim ya da alınma zamanına göre sıralama.
- [x] Gönderen veya kelime engelleme; bildirimleri sessize alma.
- [x] Uygulama simgesi kısayolları ve Android paylaşım menüsünden konuşma seçimi.
- [x] Android 11 ve üzeri konuşma bildirimleri.
- [ ] Engellenenler listesinde rehber isimleri.
- [ ] Yüzen konuşma baloncukları ve grup MMS arayüzü.
- [ ] MMS teslim raporları, ekli mesaj taslakları ve ekli mesaj planlama.
- [ ] MMS metinlerine kelime engelleme ve MMS video sıkıştırma.

### Akıllı gelen kutusu

- [x] Otomatik mesaj sınıflandırma ve uygulama güncellemesinde kuralları yeniden uygulama.
- [x] Mesajdan özel kural oluşturma, kuralları arama, düzenleme, etkinleştirme ve devre dışı bırakma.
- [x] Kategori filtrelerini seçme, sıralama ve kullanılmayan sekmeleri gizleme.
- [x] Uzun listelerde başa dönme, metin ve gönderen arama, kategori ve tarih filtreleri.
- [x] Arama sonucundaki mesaja doğrudan gitme ve vurgulama.
- [x] Şüpheli mesaj uyarıları ve rehberden alıcı önerileri.
- [ ] Rehberde alfabetik hızlı kaydırma.

### Finans ve hatırlatmalar

- [x] Hesap, kart ve cüzdan hareketlerini ayıklama; harcama grafikleri.
- [x] Bakiye takibi ve cihaz ekran kilidiyle bakiye koruması.
- [x] Para birimi algılama, SIM ve cihaz bölgesine göre varsayılan para birimi ve ayarlardan seçim.
- [x] Fatura, otomatik ödeme, sigorta ve kredi kartı son ödeme hatırlatmaları.
- [x] Seyahat ve teslimat bildirimleri; geçmiş hatırlatmaları arşivleme ve geri yükleme.
- [x] Kaynak projedeki UPI işlem tekrarlarını birleştirme ve emeklilik katkılarını kaydetme.
- [ ] Gönderene özel ayrıntı ekranı ve özel konuşma bildirimleri.

### Bildirimler ve doğrulama kodları

- [x] Ayıklanan banka işlemlerini bildirimlerde gösterme.
- [x] Doğrulama kodlarını büyük ve kopyalanabilir biçimde sunma.
- [x] Otomatik kopyalama, otomatik silme ve eski doğrulama kodlarını temizleme.
- [x] Mesaj okunduğunda bildirimi temizleme.
- [x] Sinyal kaybı veya varsayılan uygulama değişiminden sonra kaçırılan mesaj bildirimleri.
- [x] Tanınmayan gönderenler için ayrı bildirim kategorisi.
- [x] Android bildirim ayarlarına uygulama içinden erişim.
- [ ] Uygulamanın tamamı için biyometrik veya PIN kilidi (mevcut kilit yalnızca finans bakiyelerini kapsar).

### Veri ve gizlilik

- [x] İnternet izni olmadan cihaz üzerinde SMS analizi.
- [x] İsteğe bağlı doğrudan arama izni.
- [x] Mesaj ve ayarların yerel dosyalara yedeklenmesi, geri yüklenmesi ve planlı yedekleme.
- [x] Kullanıcı kurallarını ayar yedeğine dahil etme; güvenlik açısından hassas ayarları hariç tutma.
- [x] Mesaj metni ve doğrulama kodlarını içermeyen, paylaşmadan önce incelenebilen tanılama kayıtları.
- [x] Bölümlere ayrılmış, aranabilir ayarlar.
- [ ] Şifreli yedekleme.

## Gizlilik ilkeleri

Mesaj İzi, SMS analizini cihazın kendisinde gerçekleştirir. Uygulama kendi internet bağlantısını kurmaz; sunucu, reklam izleme veya analitik hizmeti kullanmaz. MMS gönderimi ve alınması ise Android'in sistem MMS hizmeti üzerinden operatör ağına bağlıdır.

Varsayılan SMS uygulamasının ihtiyaç duyduğu izinler kullanılır. Doğrudan arama izni yalnızca bu özellik kullanıcı tarafından açıldığında istenir. Bu özellik kapalıyken arama düğmesi telefonun arama ekranını açar.

Yedekler kullanıcının seçtiği yerel dosyalarda saklanır. Şifrelenmemiş yedeklere erişebilen kişiler içeriklerini okuyabilir. Firebase veya Google Play Hizmetleri zorunlu değildir. Sınıflandırma kuralları açık ve incelenebilir JSON dosyalarıdır.

## Geliştirme ve derleme

Kaynak kodunu indirmek ve test APK'sı oluşturmak için:

```bash
git clone https://github.com/numandegirmenci/MesajIzi.git
cd MesajIzi
./gradlew assembleDebug
```

Windows'ta `gradlew.bat assembleDebug` komutu kullanılabilir. Proje Java 17 ve Android SDK 35 ile yapılandırılmıştır.

Kalite kontrolleri:

```bash
./gradlew ktlintCheck lintDebug testDebugUnitTest
```

- [Derleme rehberi](docs/building.md)
- [APK imzalama rehberi](docs/release-signing.md)
- [Otomatik derleme durumu](https://github.com/numandegirmenci/MesajIzi/actions)

Geliştirme belgelerinin bir kısmı kaynak projeden devralınmıştır ve İngilizcedir. Otomatik önizleme derlemesi ile kararlı sürüm kalite kontrolleri ayrı iş akışlarıdır.

## SMS kurallarına katkı

Sınıflandırma kuralları [rules](rules/) klasöründe JSON biçiminde bulunur. Türkiye'ye özel kurallar [Türkçe kurum mesajları](rules/turkey/utilities/subscriptions.json) dosyasında, uygulamaya paketlenen bütün kurallar ise [varsayılan kural dosyasında](app/src/main/assets/default_rules.json) yer alır.

Yanlış sınıflandırılan bir mesaj için [sorun bildirimi](https://github.com/numandegirmenci/MesajIzi/issues) açabilir veya yeni bir kural önerebilirsiniz. Gerçek kişisel bilgileri, telefon ve abonelik numaralarını, doğrulama kodlarını ve ödeme bağlantılarını paylaşmayın. Örnek mesajların kişisel verilerden arındırılması gerekir.

- [Kural ekleme rehberi](docs/adding-rules.md)
- [Kurallara katkı rehberi](docs/contributing-rules.md)
- [Katkı kuralları ve JSON yapısı](CONTRIBUTING.md)

## Dil desteği

Mesaj İzi'nin öncelikli dili Türkçedir. Türkçe çeviri geliştirme aşamasındadır; henüz çevrilmemiş alanlarda kaynak İngilizce metinler gösterilir. Diğer dillerin desteği korunur.

<!-- translation-status:start -->
<!-- scripts/translation_status.py ile otomatik oluşturulur; elle düzenlemeyin. -->
| Dil | Kod | Çevrilen | Kapsam |
| --- | --- | ---: | ---: |
| Hintçe (Latin yazısı) | `b+hi+Latn` | 823 / 847 | 97% |
| Almanca | `de` | 823 / 847 | 97% |
| İspanyolca | `es` | 823 / 847 | 97% |
| Hintçe | `hi` | 823 / 847 | 97% |
| Lehçe | `pl` | 823 / 847 | 97% |
| Rusça | `ru` | 823 / 847 | 97% |
| Türkçe | `tr` | 847 / 847 | 100% |

Kapsam, İngilizce kaynaklardaki 847 çevrilebilir öğeden kaçının çevirisinin bulunduğunu gösterir (çoğullar bir kez sayılır); çeviri kalitesini ölçmez. Güncellemek için `python3 scripts/translation_status.py` çalıştırın.
<!-- translation-status:end -->

[Çeviri katkı rehberi](docs/translating.md)

## Finans dönemi

Finans ekranında aylık başlangıç günü (1–31), önceki dönem, tüm geçmiş veya özel tarih aralığı seçilebilir. Özet ve işlem listesi aynı dönemi kullanır. Kısa aylarda başlangıç günü ayın son gününe çekilir.

## Geliştirme öncelikleri

- Türkçe mesaj algılama doğruluğunu artırmak.
- Fatura tutarı ve son ödeme tarihlerini güvenilir biçimde ayıklamak.
- Kritik borç, güç aşımı ve kesme uyarılarını doğru sınıflandırmak.
- Abonelik bazlı hatırlatma ayrımını iyileştirmek.
- Türkçe çeviriyi tamamlamak ve kararlılık testlerini güçlendirmek.

## Lisans ve kaynak proje

Mesaj İzi, [Apache Lisansı 2.0](LICENSE) altında yayımlanan [Clear SMS](https://github.com/itsluminous/ClearSMS) projesinin Türkiye odaklı uyarlamasıdır. Orijinal geliştiricilerin ve katkıda bulunanların telif hakları korunur. Kaynak proje ve üçüncü taraf bileşenlerin lisans bildirimleri [NOTICE](NOTICE) dosyasında yer alır.

**Kaynak kod:** [numandegirmenci/MesajIzi](https://github.com/numandegirmenci/MesajIzi)
