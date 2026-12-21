# Veritabanı Yönetim Sistemleri Dersi — Proje Raporu

| Bilgi | Değer |
|---|---|
| **Proje Adı** | Otel Rezervasyon ve Konaklama Yönetim Sistemi |
| **Öğrenci** | Elif Öztürk |
| **GitHub Deposu** | https://github.com/elifneva/otel-rezervasyon-sistemi |
| **Backend / API** | Spring Boot 3.3.5 (Java 17), Spring Security + JWT, Spring Data JPA, `JdbcTemplate`, Swagger/OpenAPI |
| **Veritabanı** | MySQL Server 8.0.45 (`InnoDB`, `utf8mb4_unicode_ci`) |
| **Frontend** | HTML5, CSS3, JavaScript, Bootstrap 5, Chart.js |
| **Bonus Özellikler** | Gerçek E-posta Bildirimi (Gmail SMTP) + Aylık Doluluk/Gelir Grafik Raporu (Chart.js) |

---

## 1. Proje Özeti ve Mimari

Bu proje; bir otelde oda, oda tipi, sezon fiyatı, misafir, personel, rezervasyon, konaklama, ek hizmet, ödeme, temizlik ve işlem geçmişi süreçlerini uçtan uca yöneten ilişkisel veritabanı tabanlı bir otomasyon sistemidir.

En kritik iş kuralı olan **“aynı odanın çakışan tarihlerde iki kez rezerve edilememesi”** yalnızca uygulama kodunda değil, doğrudan **veritabanı seviyesinde `BEFORE INSERT` / `BEFORE UPDATE` tetikleyicileri (`TRIGGER`)** ile güvence altına alınmıştır.

### Katmanlı Mimari

- **`entity`**: 13 veritabanı tablosuna karşılık gelen JPA varlık sınıfları.
- **`repository`**: Standart CRUD ve `JOIN FETCH` sorguları için Spring Data JPA arayüzleri.
- **`dao` (`OtelProcedureDao`)**: Saklı prosedür (`CALL sp_*`), fonksiyon (`SELECT fn_*`) ve görünümlerin (`SELECT * FROM vw_*`) `JdbcTemplate` ile doğrudan çağrıldığı veri erişim katmanı.
- **`service`**: İş mantığı (`AuthService`, `RezervasyonService`, `KonaklamaService`, `RaporService`, `AdminService`, `EmailService`).
- **`controller`**: REST API uç noktaları (`AuthController`, `GenelController`, `MisafirController`, `ResepsiyonController`, `AdminController`).
- **`security`**: Stateless JWT doğrulaması, `BCrypt` parola özetleme ve rol bazlı yetkilendirme (`@EnableMethodSecurity`).
- **`dto`**: Entity'lerin doğrudan dışarı açılmasını önleyen Java `record` veri transfer nesneleri.
- **`exception`**: `GlobalExceptionHandler` (`SQLSTATE 45000` trigger/prosedür hatalarını anlamlı mesajla `HTTP 409 Conflict` olarak döndürür).

### Rol ve Yetki Matrisi

| Rol | Erişebildiği İşlemler |
|---|---|
| **Herkese Açık** | Kayıt, giriş, oda tipleri listesi, tarih aralığına göre boş oda arama (`sp_bos_odalar`), Swagger UI |
| **`MISAFIR`** | Sezon fiyatı hesaplama, rezervasyon oluşturma, kendi rezervasyonlarını görüntüleme/iptal etme, geçmiş konaklamalar |
| **`RESEPSIYON`** | Bugünkü giriş/çıkış (`vw_bugun_giris_cikis`), bekleyen rezervasyon onayı (+e-posta), check-in, aktif konaklamalar, ek hizmet ekleme, tutar hesaplama, check-out (`sp_check_out`), oda durumları (`vw_oda_durumu`), temizlik tamamlama |
| **`YONETICI`** | Tüm resepsiyon yetkileri + oda tipi, oda, sezon fiyatı, ek hizmet ve personel CRUD işlemleri; aylık doluluk/gelir raporu (`sp_aylik_rapor` + Chart.js) ve `islem_log` inceleme |

---

## 2. Veritabanı Tasarımı ve ER Diyagramı

Veritabanı betikleri `database/` klasöründe sıralı olarak tutulmuştur: `01_schema.sql`, `02_triggers.sql`, `03_procedures.sql`, `04_views.sql`, `05_indexes.sql`, `06_seed_data.sql`, `07_index_performance.sql` (hepsini sırayla çalıştırmak için `00_hepsi.sql`).

Bağımsız, yüksek çözünürlüklü vektörel ER diyagramı: [`docs/er_diyagrami.svg`](./er_diyagrami.svg)

### Tablo Özeti (13 Tablo)

| # | Tablo | Önemli Sütunlar ve Kısıtlar | Güncel Satır Sayısı |
|---|---|---|---|
| 1 | `oda_tipi` | `id` (PK), `ad` (UNIQUE), `kapasite` (`>0`), `aciklama`, `temel_fiyat` (`>=0`) | 3 |
| 2 | `oda` | `id` (PK), `oda_no` (UNIQUE), `kat`, `oda_tipi_id` (FK), `durum` (`bos`/`dolu`/`temizlikte`/`bakimda`) | 24 |
| 3 | `sezon_fiyati` | `id` (PK), `oda_tipi_id` (FK), `baslangic_tarihi`, `bitis_tarihi` (`>=baslangic`), `gecelik_fiyat` (`>=0`) | 18 |
| 4 | `misafir` | `id` (PK), `ad`, `soyad`, `kimlik_no` (UNIQUE), `telefon`, `eposta` (UNIQUE), `dogum_tarihi` | 51 |
| 5 | `personel` | `id` (PK), `ad`, `soyad`, `gorev` (`resepsiyon`/`kat_gorevlisi`/`yonetici`), `ise_giris_tarihi` | 8 |
| 6 | `kullanici` | `id` (PK), `kullanici_adi` (UNIQUE), `sifre_hash`, `rol` (`MISAFIR`/`RESEPSIYON`/`YONETICI`), `misafir_id` (FK NULL), `personel_id` (FK NULL), `aktif` | 4 |
| 7 | `rezervasyon` | `id` (PK), `misafir_id` (FK), `oda_id` (FK), `giris_tarihi`, `cikis_tarihi` (`>giris`), `kisi_sayisi` (`>0`), `durum` (`beklemede`/`onayli`/`iptal`/`tamamlandi`), `olusturma_tarihi` | 509 |
| 8 | `konaklama` | `id` (PK), `rezervasyon_id` (FK UNIQUE), `gercek_giris`, `gercek_cikis` (NULL), `personel_id` (FK) | 359 |
| 9 | `ek_hizmet` | `id` (PK), `ad` (UNIQUE), `birim_fiyat` (`>=0`) | 6 |
| 10 | `konaklama_hizmeti` | `id` (PK), `konaklama_id` (FK), `ek_hizmet_id` (FK), `adet` (`>0`), `birim_fiyat` (`>=0`, snapshot), `tarih` | 358 |
| 11 | `odeme` | `id` (PK), `konaklama_id` (FK), `tutar` (`>0`), `odeme_turu` (`nakit`/`kart`), `tarih` | 355 |
| 12 | `temizlik_kaydi` | `id` (PK), `oda_id` (FK), `personel_id` (FK), `tarih`, `durum` (`planlandi`/`tamamlandi`) | 23 |
| 13 | `islem_log` | `id` (PK), `tablo_adi`, `islem_turu` (`INSERT`/`UPDATE`/`DELETE`), `kayit_id`, `detay`, `islem_zamani` | 866 |

> **Örnek veri şartı kontrolü:** En az 20 oda (**24**), 50 misafir (**51**) ve 200 rezervasyon (**509**) şartı fazlasıyla sağlanmıştır.

### Mermaid ER Diyagramı

```mermaid
erDiagram
    oda_tipi ||--o{ oda : "siniflandirir"
    oda_tipi ||--o{ sezon_fiyati : "fiyatlandirir"
    oda ||--o{ rezervasyon : "rezerve_edilir"
    oda ||--o{ temizlik_kaydi : "temizlenir"
    misafir ||--o{ rezervasyon : "olusturur"
    misafir ||--o| kullanici : "hesabi_var"
    personel ||--o| kullanici : "hesabi_var"
    personel ||--o{ konaklama : "islem_yapar"
    personel ||--o{ temizlik_kaydi : "yapar"
    rezervasyon ||--o| konaklama : "gerceklesir"
    konaklama ||--o{ konaklama_hizmeti : "icerir"
    ek_hizmet ||--o{ konaklama_hizmeti : "kullanilir"
    konaklama ||--o{ odeme : "odeme_alir"

    oda_tipi {
        int id PK
        varchar ad UK
        int kapasite
        varchar aciklama
        decimal temel_fiyat
    }
    oda {
        int id PK
        varchar oda_no UK
        int kat
        int oda_tipi_id FK
        varchar durum
    }
    sezon_fiyati {
        int id PK
        int oda_tipi_id FK
        date baslangic_tarihi
        date bitis_tarihi
        decimal gecelik_fiyat
    }
    misafir {
        int id PK
        varchar ad
        varchar soyad
        varchar kimlik_no UK
        varchar telefon
        varchar eposta UK
        date dogum_tarihi
    }
    personel {
        int id PK
        varchar ad
        varchar soyad
        varchar gorev
        date ise_giris_tarihi
    }
    kullanici {
        int id PK
        varchar kullanici_adi UK
        varchar sifre_hash
        varchar rol
        int misafir_id FK
        int personel_id FK
        tinyint aktif
    }
    rezervasyon {
        int id PK
        int misafir_id FK
        int oda_id FK
        date giris_tarihi
        date cikis_tarihi
        int kisi_sayisi
        varchar durum
        datetime olusturma_tarihi
    }
    konaklama {
        int id PK
        int rezervasyon_id FK
        datetime gercek_giris
        datetime gercek_cikis
        int personel_id FK
    }
    ek_hizmet {
        int id PK
        varchar ad UK
        decimal birim_fiyat
    }
    konaklama_hizmeti {
        int id PK
        int konaklama_id FK
        int ek_hizmet_id FK
        int adet
        decimal birim_fiyat
        datetime tarih
    }
    odeme {
        int id PK
        int konaklama_id FK
        decimal tutar
        varchar odeme_turu
        datetime tarih
    }
    temizlik_kaydi {
        int id PK
        int oda_id FK
        int personel_id FK
        datetime tarih
        varchar durum
    }
    islem_log {
        int id PK
        varchar tablo_adi
        varchar islem_turu
        int kayit_id
        text detay
        datetime islem_zamani
    }
```

---

## 3. Normalizasyon Analizi (1NF → 2NF → 3NF)

- **1. Normal Form (1NF):**
  - Tüm tablolarda her sütun atomik (tekil) değerler içerir; virgülle ayrılmış liste veya tekrarlayan sütun grubu (ör. `hizmet_1`, `hizmet_2`, `odeme_1`) yoktur.
  - Her tablonun benzersiz bir birincil anahtarı (`id INT AUTO_INCREMENT`) vardır.
- **2. Normal Form (2NF):**
  - Tüm tablolar tek sütunlu birincil anahtara (surrogate key) sahip olduğu için **kısmi fonksiyonel bağımlılık** (bileşik anahtarın bir parçasına bağımlılık) oluşamaz.
  - Çoka-çok ilişkiler (`konaklama` ↔ `ek_hizmet`) ayrı bir ara tablo olan `konaklama_hizmeti` ile çözülmüştür.
- **3. Normal Form (3NF):**
  - Anahtar olmayan alanlar arasında **geçişli bağımlılık** bulunmaz:
    - Oda kapasitesi, açıklama ve temel fiyat `oda` tablosunda değil, ayrı `oda_tipi` tablosunda tutulur.
    - Sezonluk fiyat değişimleri ayrı `sezon_fiyati` tablosundadır.
    - Misafir ve personel özlük bilgileri giriş/kimlik doğrulama verilerinden (`kullanici`) ayrılmıştır.
    - Rezervasyonun toplam tutarı tablo sütununda saklanıp veri tutarsızlığı yaratmak yerine `fn_rezervasyon_tutari` ile dinamik hesaplanır.
- **Bilinçli Tarihsel Snapshot Notu (`konaklama_hizmeti.birim_fiyat`):**
  - Bu alan geçişli bağımlılık veya gereksiz tekrar değildir. `ek_hizmet.birim_fiyat` gelecekte güncellendiğinde (ör. kahvaltı ücreti zamlandığında) **geçmiş konaklamalara ait fatura ve gelir tutarlarının değişmemesi** için hizmetin eklendiği andaki fiyat anlık görüntüsü (price snapshot) olarak saklanır.

---

## 4. Zorunlu Veritabanı Nesneleri

### 4.1. Tetikleyiciler (`02_triggers.sql` — 10 Adet)

| Tetikleyici | Olay | İşlev |
|---|---|---|
| `trg_rezervasyon_cakisma_ins` | `BEFORE INSERT ON rezervasyon` | `cikis <= giris` veya aynı odada iptal edilmemiş çakışan tarih aralığı varsa `SQLSTATE '45000'` hatası fırlatır. |
| `trg_rezervasyon_cakisma_upd` | `BEFORE UPDATE ON rezervasyon` | Güncellemede kendi satırı (`r.id <> NEW.id`) hariç tarih çakışmasını engeller. |
| `trg_konaklama_checkin` | `AFTER INSERT ON konaklama` | Check-in yapıldığında ilgili odanın durumunu otomatik `'dolu'` yapar. |
| `trg_konaklama_checkout` | `AFTER UPDATE ON konaklama` | `gercek_cikis` `NULL` → dolu değere geçtiğinde odayı `'temizlikte'`, rezervasyonu `'tamamlandi'` yapar. |
| `trg_log_rezervasyon_{ins,upd,del}` | `AFTER INSERT/UPDATE/DELETE ON rezervasyon` | Değişikliğin eski/yeni detaylarını `islem_log` tablosuna yazar. |
| `trg_log_odeme_{ins,upd,del}` | `AFTER INSERT/UPDATE/DELETE ON odeme` | Ödeme ekleme, güncelleme ve silme kayıtlarını `islem_log` tablosuna yazar. |

### 4.2. Fonksiyon ve Saklı Prosedürler (`03_procedures.sql`)

| Nesne | Tür | Açıklama |
|---|---|---|
| `fn_rezervasyon_tutari(p_oda_id, p_giris, p_cikis)` | Function | Giriş (dahil) – çıkış (hariç) arasındaki her gece için ilgili `sezon_fiyati` (yoksa `oda_tipi.temel_fiyat`) değerini toplar. |
| `sp_bos_odalar(p_giris, p_cikis, p_oda_tipi_id)` | Procedure | Bakımda olmayan ve seçilen aralıkta çakışan rezervasyonu bulunmayan odaları sezon toplam fiyatıyla birlikte listeler. |
| `sp_konaklama_tutari(p_konaklama_id)` | Procedure | Oda tutarı + ek hizmetler + daha önceki ödemeler + kalan tutar özetini döndürür. |
| `sp_aylik_rapor(p_yil, p_ay)` | Procedure | Oda tipi bazında ve `GENEL TOPLAM` satırında `toplam_oda`, `satilan_gece`, `kapasite_gece`, `doluluk_orani (%)` ve `gelir` üretir. |
| `sp_check_in(p_rezervasyon_id, p_personel_id)` | Procedure | Tarih ve durum kontrolünden sonra transaction içinde `konaklama` oluşturur ve rezervasyonu `'onayli'` yapar. |
| `sp_check_out(p_konaklama_id, p_odeme_turu, p_tutar)` | Procedure | Transaction içinde konaklamayı kapatır, ödemeyi ekler, eksik tutar kontrolü yapar ve odayı `'temizlikte'` durumuna alır. |

### 4.3. Görünümler (`04_views.sql`)

- **`vw_bugun_giris_cikis`**: `UNION ALL` ile bugün giriş yapacak (`GIRIS`) ve bugün çıkış yapacak açık konaklamaları (`CIKIS`) listeler.
- **`vw_oda_durumu`**: Oda bazında güncel durum, son tamamlanan temizlik tarihi ve aktif konaklayan misafir adını getirir.

### 4.4. Transaction ve `ROLLBACK` Mekanizması (`sp_check_out`)

`sp_check_out` içinde `DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;` tanımlıdır:
1. `START TRANSACTION` ile işlem başlatılır ve konaklama satırı `FOR UPDATE` ile kilitlenir.
2. `konaklama.gercek_cikis = NOW()` güncellenir (tetikleyici odayı `'temizlikte'`, rezervasyonu `'tamamlandi'` yapar).
3. `odeme` tablosuna ödeme kaydı eklenir (`tutar <= 0` veya geçersiz ödeme türünde `CHECK` kısıtı hatası oluşur).
4. `p_tutar < v_kalan` ise `SQLSTATE '45000'` (`Odeme tutari eksik: kalan X`) fırlatılır.
5. `EXIT HANDLER` devreye girer; hem `konaklama` güncellemesi, hem tetikleyici etkileri hem de `odeme` ekleme işlemi **tamamen geri alınır (`ROLLBACK`)**.

---

## 5. İndeksleme ve Performans Karşılaştırması

### 5.1. Tanımlı İndeksler (`05_indexes.sql`)

| Tablo | İndeks Adı | Sütunlar | Kullanım Amacı |
|---|---|---|---|
| `rezervasyon` | `idx_rez_oda_tarih` | `(oda_id, giris_tarihi, cikis_tarihi)` | Çakışma kontrolü ve boş oda sorguları |
| `rezervasyon` | `idx_rez_giris` | `(giris_tarihi)` | Günlük giriş listesi ve aylık rapor |
| `rezervasyon` | `idx_rez_cikis` | `(cikis_tarihi)` | Günlük çıkış listesi ve aylık rapor |
| `rezervasyon` | `idx_rez_misafir_durum` | `(misafir_id, durum)` | Misafirin rezervasyon geçmişi sorguları |
| `odeme` | `idx_odeme_tarih` | `(tarih)` | Aylık gelir raporu |
| `sezon_fiyati` | `idx_sezon_tip_tarih` | `(oda_tipi_id, baslangic_tarihi, bitis_tarihi)` | Gece bazlı sezon fiyatı araması |
| `oda` | *(UNIQUE otomatik)* | `(oda_no)` | Oda numarasına göre hızlı erişim |
| `misafir` | *(UNIQUE otomatik)* | `(eposta)` | E-posta ile misafir arama ve benzersizlik kontrolü |

### 5.2. Gerçek `EXPLAIN ANALYZE` Ölçümü (`07_index_performance.sql`)

Ölçüm ortamı: **MySQL Server 8.0.45**, Windows. Ana tablolar etkilenmeden **200.000** satırlık `rezervasyon_perf` ve **100.000** satırlık `misafir_perf` tabloları oluşturulmuş, `ANALYZE TABLE` sonrası indeks öncesi ve sonrası çalıştırılmıştır.

#### Özet Karşılaştırma Tablosu

| Test Sorgusu | Veri Boyutu | İndekssiz Erişim | İndeksli Erişim | İndekssiz Süre | İndeksli Süre | Maliyet (Cost) | Hızlanma |
|---|---|---|---|---|---|---|---|
| **Sorgu 1:** Oda + tarih aralığı + durum filtresi | 200.000 satır | `Table scan` | `Index range scan` (`idx_perf_rez_oda_tarih`) | **119 ms** | **0,45 ms** | `20130` → `390` | **~264 kat** (%99,62 azalma) |
| **Sorgu 2:** E-posta ile misafir arama | 100.000 satır | `Table scan` | `Index lookup` (`idx_perf_misafir_eposta`) | **118 ms** | **0,0376 ms** | `9676` → `0.35` | **~3.138 kat** (%99,97 azalma) |

#### Birebir `EXPLAIN ANALYZE` Çıktıları

**Sorgu 1 — İndekssiz:**
```text
-> Filter: ((rezervasyon_perf.oda_id = 42) and (rezervasyon_perf.durum <> 'iptal') and (rezervasyon_perf.giris_tarihi < DATE'2025-07-10') and (rezervasyon_perf.cikis_tarihi > DATE'2025-07-05'))  (cost=20130 rows=1996) (actual time=119..119 rows=0 loops=1)
    -> Table scan on rezervasyon_perf  (cost=20130 rows=199614) (actual time=0.207..105 rows=200000 loops=1)
```

**Sorgu 1 — İndeksli (`idx_perf_rez_oda_tarih`):**
```text
-> Filter: (rezervasyon_perf.durum <> 'iptal')  (cost=390 rows=260) (actual time=0.45..0.45 rows=0 loops=1)
    -> Index range scan on rezervasyon_perf using idx_perf_rez_oda_tarih over (oda_id = 42 AND giris_tarihi < '2025-07-10'), with index condition: ((rezervasyon_perf.oda_id = 42) and (rezervasyon_perf.giris_tarihi < DATE'2025-07-10') and (rezervasyon_perf.cikis_tarihi > DATE'2025-07-05'))  (cost=390 rows=867) (actual time=0.198..0.198 rows=0 loops=1)
```

**Sorgu 2 — İndekssiz:**
```text
-> Filter: (misafir_perf.eposta = 'misafir87654@ornek.com')  (cost=9676 rows=9556) (actual time=103..118 rows=1 loops=1)
    -> Table scan on misafir_perf  (cost=9676 rows=95555) (actual time=0.11..85.1 rows=100000 loops=1)
```

**Sorgu 2 — İndeksli (`idx_perf_misafir_eposta`):**
```text
-> Index lookup on misafir_perf using idx_perf_misafir_eposta (eposta='misafir87654@ornek.com')  (cost=0.35 rows=1) (actual time=0.0356..0.0376 rows=1 loops=1)
```

---

## 6. Test Senaryoları ve Doğrulanan Sonuçlar

Tüm REST API testleri Postman koleksiyonu ([`docs/postman_collection.json`](./postman_collection.json)) ve canlı PowerShell/MySQL doğrulama koşularıyla test edilmiştir.

| # | Senaryo | İstek / İşlem | Beklenen Sonuç | Gerçekleşen Sonuç |
|---|---|---|---|---|
| 1 | Misafir kaydı + hoş geldin e-postası | `POST /api/auth/register` | `201 Created`, JWT token + e-posta gönderimi | Başarılı; Gmail gelen kutusuna hoş geldin maili ulaştı |
| 2 | JWT giriş ve rol kontrolü | `POST /api/auth/login` + `GET /api/admin/rapor/aylik` (misafir token) | Giriş `200`, yetkisiz erişim `403 Forbidden` | Başarılı (`admin=200`, `misafir=403`) |
| 3 | Sezon fiyatlı boş oda arama (`sp_bos_odalar`) | `GET /api/odalar/bos?giris=...&cikis=...` | Yılbaşı sezon fiyatlarıyla boş odalar listelenir | Başarılı (standart 3 gece `7.200,00 TL`, deluxe `11.700,00 TL`) |
| 4 | Çakışan rezervasyon engeli (`TRIGGER`) | Aynı oda ve tarih aralığına ikinci `POST /api/rezervasyonlar` | DB `SQLSTATE 45000` → HTTP `409 Conflict` | Başarılı (`"Bu oda secilen tarihlerde zaten rezerve edilmis"`) |
| 5 | Rezervasyon onayı + onay e-postası (Bonus) | `PUT /api/resepsiyon/rezervasyonlar/{id}/onayla` | Durum `onayli`, `islem_log` kaydı + onay maili | Başarılı; onay maili Gmail gelen kutusuna ulaştı |
| 6 | Check-in (`sp_check_in` + `TRIGGER`) | `POST /api/resepsiyon/checkin/{rezervasyonId}` | `konaklama` eklenir, trigger odayı `'dolu'` yapar | Başarılı |
| 7 | Eksik ödemeyle check-out (`ROLLBACK`) | `POST /api/resepsiyon/konaklamalar/358/checkout` (`tutar=1`) | `409 Conflict`, tüm işlem `ROLLBACK` edilir | Başarılı (`"Odeme tutari eksik: kalan 4600.00"`; aktif sayısı `5` kaldı, `1 TL` ödeme kaydedilmedi) |
| 8 | Tam ödemeyle check-out + log | `POST /api/resepsiyon/konaklamalar/358/checkout` (`tutar=4600`) | `200 OK`, oda `'temizlikte'`, rez `'tamamlandi'`, `islem_log` kaydı | Başarılı (`odeme` tablosunda tek satır: `4600.00 TL kart`) |
| 9 | Aylık doluluk/gelir raporu (`sp_aylik_rapor`) | `GET /api/admin/rapor/aylik?yil=2026&ay=12` | 3 oda tipi + `GENEL TOPLAM` ve Chart.js grafikleri | Başarılı (`24 oda, 141/744 gece, %18,95, 294.750,00 TL`) |

---

## 7. Bonus Özellikler (+10 Puan)

1. **Gerçek E-posta Bildirimi:** `spring-boot-starter-mail` ve asenkron `@Async` çalışan `EmailService` ile hem misafir kaydında hem de rezervasyon onayında Gmail SMTP üzerinden gerçek e-posta gönderilir. SMTP kimlik bilgileri `.gitignore` kapsamındaki `backend/application-local.yml` dosyasında tutulur; GitHub'a gönderilmez.
2. **Raporların Grafikle Gösterimi:** Yönetici panelindeki aylık rapor verileri **Chart.js** kullanılarak oda tipi bazında **Doluluk Oranı (%)** ve **Gelir Dağılımı (TL)** çubuk grafikleri halinde görselleştirilir.
