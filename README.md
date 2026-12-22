# 📍 CityGuide - Konum Tabanlı Şehir Rehberi

Ege Üniversitesi Mühendislik Fakültesi Bilgisayar Mühendisliği Bölümü **Mobil Programlama** dersi kapsamında geliştirilmiş, konum tabanlı bir şehir ve etkinlik rehberi mobil uygulamasıdır.

Kullanıcılar çevrelerindeki kafeleri, çalışma alanlarını, konserleri ve sergileri harita üzerinde görüntüleyebilir, arama ve filtreleme yapabilir, yeni mekan ekleyip puan ve yorum bırakabilirler.

---

## 🚀 Özellikler (5 Temel Ekran)

1. **🔑 Giriş / Kayıt Ekranı (`AuthActivity`)**
   - Kullanıcı adı ve şifre ile giriş yapma.
   - Yeni kullanıcı kaydı oluşturma.

2. **🗺️ Keşfet - Harita Görünümü (`ExploreMapActivity`)**
   - GPS konumu merkezli harita (`osmdroid` / OpenStreetMap).
   - Kategori filtreleme çipleri (*Tümü, Kafe, Çalışma Alanı, Konser, Sergi*).
   - Anlık mekan arama çubuğu ve pin seçildiğinde açılan alt özet kartı.

3. **📍 Mekan / Etkinlik Detay Ekranı (`PlaceDetailActivity`)**
   - Mekan bilgileri, ortalama puan, adres ve çalışma saatleri.
   - **Örtülü Intent (Implicit Intent):** Google Maps ile "Yol Tarifi Al" yönlendirmesi.
   - **Örtülü Intent (Implicit Intent):** Mekan bilgilerini WhatsApp, E-posta vb. üzerinden "Paylaş".
   - 1–5 yıldız puanlama ve RecyclerView tabanlı dinamik yorum listesi.

4. **➕ Yeni Mekan / Etkinlik Ekleme Ekranı (`AddPlaceActivity`)**
   - "Mevcut Konumumu Kullan" hızlı dolum butonu.
   - Yeni mekan adı, kategori, adres, açıklama ve koordinat ekleme.

5. **⭐ Kaydedilenler ve Profil (`SavedPlacesActivity`)**
   - Favoriye alınan mekanları ve kullanıcının eklediği noktaları çevrimdışı listeleme.

---

## 🛠️ Teknolojiler ve Kütüphaneler

- **Dil:** Kotlin
- **Minimum SDK:** 24 (Android 7.0+) | **Target SDK:** 37
- **Harita Motoru:** `osmdroid-android` (OpenStreetMap)
- **Konum Servisleri:** `play-services-location`
- **Arayüz:** Material Design 3, XML Layouts, ConstraintLayout, CoordinatorLayout, RecyclerView
- **Veri Katmanı:** Singleton `MockRepository` (Bellek içi hazır test verileri)

---

## 👥 Geliştiriciler & Emeği Geçenler

- **Alperen Mürsallı**
- **Özgür Say**
