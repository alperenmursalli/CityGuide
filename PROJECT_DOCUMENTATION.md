# Konum Tabanlı Şehir Rehberi Uygulaması - Proje Dokümantasyonu

## 1. Proje Hakkında
Bu uygulama, Ege Üniversitesi Mühendislik Fakültesi Bilgisayar Mühendisliği Bölümü Mobil Programlama dersi projesi gereksinimlerine tam uygun olarak geliştirilmiş **Konum Tabanlı Şehir Rehberi (City Guide)** mobil uygulamasıdır. Kullanıcıların çevrelerindeki mekanları, kafeleri, çalışma alanlarını, konserleri ve sergileri harita üzerinde görüntülemesine, kategorilere göre filtrelemesine, yeni mekan eklemesine, puan vermesine ve yorum yapmasına olanak tanır.

---

## 2. Kullanılan Teknolojiler ve Kütüphaneler
- **Programlama Dili:** Kotlin
- **Minimum SDK:** 24 (Android 7.0+)
- **Target / Compile SDK:** 37
- **Arayüz:** Material Design 3, XML Layouts, ConstraintLayout, CoordinatorLayout, RecyclerView.
- **Harita Motoru:** `osmdroid-android` (OpenStreetMap tabanlı, harici API anahtarı gerektirmeyen performanslı harita kütüphanesi).
- **Konum Servisleri:** `play-services-location`.
- **Veri Katmanı:** Singleton Mock Repository (`ArrayList` tabanlı bellek içi veri yönetimi, hazır örnek veriler).

---

## 3. Ekran Mimarisi ve Kullanım Kılavuzu (5 Temel Ekran)

### 1. Giriş / Kayıt Ekranı (`AuthActivity`)
- **İşlev:** Kullanıcıların sisteme giriş yapmasını veya yeni kullanıcı kaydı oluşturmasını sağlar.
- **Özellikler:** Kullanıcı adı ve şifre doğrulama, yeni hesap kaydı, hata yönetimi (`Toast` bildirimleri).

### 2. Keşfet - Harita Görünümü (`ExploreMapActivity`)
- **İşlev:** Uygulamanın ana ekranıdır. Ege Üniversitesi / İzmir merkezli GPS konumunu baz alır.
- **Özellikler:**
  - Kategori filtreleme çipleri (*Tümü, Kafe, Çalışma Alanı, Konser, Sergi*).
  - Arama çubuğu ile anlık mekan arama.
  - Harita üzerinde renkli pinler (Marker) ve tıklandığında açılan alt bilgi kartı.
  - Yeni mekan ekleme (`+` FAB) ve favoriler ekranına geçiş butonları.

### 3. Mekan / Etkinlik Detay Ekranı (`PlaceDetailActivity`)
- **İşlev:** Seçilen mekanın tüm detaylarını gösterir ve sosyal etkileşim sağlar.
- **Özellikler:**
  - Mekan adı, kategorisi, ortalama puanı, adresi ve çalışma saatleri.
  - **Implicit Intent (Yol Tarifi):** Harita uygulamasını (`geo:lat,lng`) tetikleyerek rota çizer.
  - **Implicit Intent (Paylaşım):** `ACTION_SEND` ile WhatsApp, e-posta vb. uygulamalar üzerinden mekan bilgilerini paylaşır.
  - Kullanıcıların 1-5 arası puan verebildiği ve yorum yazabildiği dinamik **RecyclerView** yorumlar listesi.

### 4. Yeni Mekan / Etkinlik Ekleme Ekranı (`AddPlaceActivity`)
- **İşlev:** Kullanıcıların haritaya yeni bir nokta veya etkinlik eklemesini sağlar.
- **Özellikler:** Ad, kategori, açıklama, adres ve koordinat giriş alanları, "Mevcut Konumumu Kullan" hızlı dolum butonu.

### 5. Favoriler ve Profil Ekranı (`SavedPlacesActivity`)
- **İşlev:** Kullanıcının favoriye aldığı veya sisteme eklediği mekanları listeler ve yönetir.

---

## 4. Güvenlik ve Mimari Kararlar
- **Bellek İçi Mock Veri:** Proje sunucusuz çalışabilecek şekilde tasarlanmış olup, anında test edilebilmesi için hazır mekan ve kullanıcılarla (`MockRepository`) donatılmıştır.
- **Implicit Intent Güvenliği:** Harici uygulamalarla veri alışverişinde güvenli Intent filtreleri ve paket yönlendirmeleri kullanılmıştır.
- **Ekran Döndürme Uyumluluğu:** Activity yaşam döngüleri ve state koruması sağlanmıştır.
