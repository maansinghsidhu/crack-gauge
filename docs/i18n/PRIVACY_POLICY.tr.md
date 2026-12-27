# Gizlilik Politikası — CrackGauge (`com.northfield.crackgauge`)

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, İngiltere  
**İletişim:** `maanindersinghsidhu@gmail.com`

## 1. Çevrimdışı Öncelikli Mimari
CrackGauge; çatlak genişliği karşılaştırması, kayma vektörü sınıflandırması, yapısal triyaj, oda oda kusur kaydı ve CSV/metin dışa aktarımları için %100 çevrimdışı çalışır. Temel denetim araçlarını kullanmak için herhangi bir hesap veya oturum açma gerekmez.

## 2. Kamera ve Yerel Fotoğraf Depolama
İsteğe bağlı `CAMERA` izni, el feneri kilitli makro artı kılavuz katmanını çalıştırır ve kusur fotoğraflarını yerel oda denetim günlüğünüze eklemenize olanak tanır. Fotoğraflar uygulamanın özel depolama alanında (`files/photos/`) saklanır ve asla otomatik olarak yüklenmez.

## 3. İsteğe bağlı Pro Özellikler (Yapay Zeka Triyajı, Faturalandırma ve Bulut Senkronizasyonu)
- **Google Play Faturalandırma:** Abonelikler ve ömür boyu kilit açma işlemleri doğrudan Google Play Billing (`billing-ktx`) tarafından işlenir. CrackGauge ödeme kartı detaylarını toplamaz veya saklamaz.
- **Gemini 2.5 Flash Yapay Zeka Triyajı (Pro, Opt-In):** Çevrimiçiyken açıkça **Yapay Zeka Fotoğraf Triyajı** öğesine dokunduğunuzda, seçilen çatlak fotoğrafı ve kalibre edilmiş geometri ölçümleri, yapılandırılmış triyaj rehberliği oluşturmak üzere Firebase AI Logic aracılığıyla gönderilir.
- **Çoklu Cihaz Bulut Senkronizasyonu (Pro, Opt-In):** Credential Manager aracılığıyla isteğe bağlı olarak Google ile oturum açarsanız; mülk kayıtlarınız, kusurlarınız, tercihleriniz ve yapay zeka triyaj geçmişiniz, özel kiracı kilitli Cloud Firestore yolunuzla (`fleet-02-maani` projesi altındaki `crack-gauge` veri tabanında `/users/{uid}/...`) senkronize edilir. İstediğiniz zaman oturumu kapatabilirsiniz.

## 4. Veri Saklama ve Silme
Tüm yerel denetim kayıtları uygulama içinden veya CrackGauge kaldırılarak silinebilir. İsteğe bağlı Cloud Firestore senkronizasyon kayıtlarının silinmesini istemek için `maanindersinghsidhu@gmail.com` adresine e-posta gönderin.

## 5. Bilgilendirme Sorumluluk Reddi
CrackGauge, ASHI/ACI 224R yönergelerine uygun bilgilendirici görsel triyaj sağlar ve lisanslı bir Profesyonel Mühendis (PE) yapısal denetiminin yerini tutmaz.
