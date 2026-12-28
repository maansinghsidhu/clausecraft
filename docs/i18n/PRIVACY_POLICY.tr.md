# Gizlilik Politikası — ClauseCraft (Turkish)

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adres:** 89 Queens Head Road, Birmingham, UK  

## 1. Yerel Odaklı İşleme
ClauseCraft; sözleşmeleri, NDA\'ları ve iş beyanlarını çevrimdışı kural motoru ve yerel Room/DataStore depolama alanı kullanarak doğrudan cihazınızda analiz etmek üzere tasarlanmıştır. Temel tarama, 8 sütunlu risk ısı haritası ve kapsam genişlemesi oran simülatörü sıfır hesap oluşturma ve sıfır internet bağlantısı gerektirir.

## 2. İsteğe Bağlı Bulut Özellikleri (Pro ve Senkronizasyon)
- **Çok Modlu YZ Revizyon Analizi:** Yalnızca Pro Gemini 2.5 Flash YZ analizini açıkça başlattığınızda, seçilen sözleşme alıntısı, PDF veya ekran görüntüsü, revizyon üretimi için HTTPS üzerinden güvenli bir şekilde Google Firebase YZ Mantığına iletilir.
- **İsteğe Bağlı Google ile Oturum Açma ve Bulut Senkronizasyonu:** Google Kimlik Bilgisi Yöneticisi aracılığıyla oturum açmayı seçerseniz ClauseCraft, Kimlik Platformu kiracısına (`clausecraft-b1rp2`) karşı kimlik doğrulaması yapar ve senkronize edilen sözleşme meta verilerinizi Cloud Firestore\'da (`clausecraft`) kesinlikle özel kullanıcı yolunuz altında (`/users/{uid}/...`) saklar.
- **Google Play Faturalandırma:** Abonelikler ve ömür boyu erişimler Google Play tarafından işlenir; Northfield Software LTD hiçbir zaman ödeme kartı numaralarını almaz veya saklamaz.

## 3. İzinler ve Veri Kontrolü
ClauseCraft sıfır hassas çalışma zamanı izni ister (kamera, kişiler veya geniş depolama izinleri yoktur). Belge ve fotoğraf içe aktarımları, Android Depolama Erişim Çerçevesi\'ni (SAF) ve izinsiz Fotoğraf Seçici\'yi kullanır. Kasa içinde kaydedilen anlaşmaları silebilir veya [Northfield Gizlilik Portalı](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft) aracılığıyla hesap verilerinin silinmesini talep edebilirsiniz.
