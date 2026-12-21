# Otel Rezervasyon ve Konaklama Yönetim Sistemi

Veritabanı Yönetim Sistemleri dersi projesi. **Spring Boot (Java 17)**, **MySQL 8.0** ve **Bootstrap 5 / Chart.js** kullanılarak geliştirilmiştir.

## Proje Yapısı

```
otel-rezervasyon-sistemi/
├── database/
│   ├── 00_hepsi.sql              # Tüm betikleri sırasıyla çalıştıran betik
│   ├── 01_schema.sql             # 13 tablo (3NF, InnoDB, utf8mb4, CHECK/FK)
│   ├── 02_triggers.sql           # Çakışma, oda durumu ve islem_log tetikleyicileri
│   ├── 03_procedures.sql         # Fonksiyon ve saklı prosedürler (+ transaction)
│   ├── 04_views.sql              # Görünümler (VIEW)
│   ├── 05_indexes.sql            # İndeksler
│   ├── 06_seed_data.sql          # Örnek veri (24 oda, 50 misafir, 200+ rezervasyon)
│   └── 07_index_performance.sql  # İndeksli vs indekssiz performans ölçüm betiği
├── backend/                      # Spring Boot REST API + statik frontend
└── docs/                         # ER diyagramı, proje raporu (PDF/Word/MD) ve Postman koleksiyonu
    ├── er_diyagrami.svg
    ├── proje_raporu.pdf
    ├── proje_raporu.docx
    ├── proje_raporu.md
    └── postman_collection.json
```

## Zorunlu Veritabanı Nesneleri

| Gereksinim | Nesne Adı | Dosya |
|---|---|---|
| Trigger (çakışma) | `trg_rezervasyon_cakisma_ins`, `trg_rezervasyon_cakisma_upd` | `database/02_triggers.sql` |
| Trigger (oda durumu) | `trg_konaklama_checkin`, `trg_konaklama_checkout` | `database/02_triggers.sql` |
| Trigger (işlem logu) | `trg_log_rezervasyon_{ins,upd,del}`, `trg_log_odeme_{ins,upd,del}` | `database/02_triggers.sql` |
| Function (sezon fiyatı) | `fn_rezervasyon_tutari` | `database/03_procedures.sql` |
| Stored Procedure (boş oda) | `sp_bos_odalar` | `database/03_procedures.sql` |
| Stored Procedure (tutar) | `sp_konaklama_tutari` | `database/03_procedures.sql` |
| Stored Procedure (aylık rapor) | `sp_aylik_rapor` | `database/03_procedures.sql` |
| Stored Procedure (check-in) | `sp_check_in` | `database/03_procedures.sql` |
| Transaction (check-out + ROLLBACK) | `sp_check_out` | `database/03_procedures.sql` |
| View (bugün giriş/çıkış) | `vw_bugun_giris_cikis` | `database/04_views.sql` |
| View (oda durumu & temizlik) | `vw_oda_durumu` | `database/04_views.sql` |
| İndeksler | `idx_rez_oda_tarih`, `idx_rez_giris`, `idx_rez_cikis`, `idx_rez_misafir_durum`, `idx_odeme_tarih`, `idx_sezon_tip_tarih` | `database/05_indexes.sql` |

## Kurulum ve Çalıştırma

### 1. Veritabanını Oluşturma (MySQL 8.0.16+)

`database/` klasörü içinde MySQL istemcisi ile betikleri sırasıyla çalıştırın:

```sql
SOURCE 01_schema.sql;
SOURCE 02_triggers.sql;
SOURCE 03_procedures.sql;
SOURCE 04_views.sql;
SOURCE 05_indexes.sql;
SOURCE 06_seed_data.sql;
```

(Alternatif olarak `database/` klasöründe `mysql -u root -p --default-character-set=utf8mb4 < 00_hepsi.sql` çalıştırabilirsiniz.)

### 2. Backend ve Frontend'i Çalıştırma

Ortam değişkenleriyle MySQL bağlantı bilgilerini verebilirsiniz (varsayılan: `root` / boş şifre):

```powershell
$env:DB_USER="root"
$env:DB_PASS="SIFRENIZ"
cd backend
mvn -DskipTests package
java -jar target\otel-rezervasyon-1.0.0.jar
```

> **Windows Notu:** Proje yolunda Türkçe karakter (`Masaüstü` vb.) varsa `mvn spring-boot:run` `ClassNotFoundException` verebilir. Bu nedenle yukarıdaki gibi `java -jar target\otel-rezervasyon-1.0.0.jar` ile çalıştırılması önerilir.
> Uygulama ilk açıldığında `DataInitializer` sınıfı BCrypt ile şifrelenmiş demo kullanıcıları otomatik oluşturur.

### 3. E-posta Bildirimi (Bonus - İsteğe Bağlı)

Misafir kaydında hoş geldiniz maili ve rezervasyon onayında onay maili gönderilir. Gmail SMTP ile gerçek e-posta göndermek için `backend/application-local.yml` dosyasını oluşturun (`.gitignore` tarafından hariç tutulur, GitHub'a gönderilmez):

```yaml
spring:
  mail:
    username: sizinadresiniz@gmail.com
    password: "16-haneli-uygulama-sifresi"
```

> Google hesabınızda 2 Adımlı Doğrulama açıkken https://myaccount.google.com/apppasswords adresinden 16 haneli bir Uygulama Şifresi oluşturup `password` alanına yazın. Dosya yoksa uygulama hatasız çalışır, yalnızca e-posta gönderimini atlayıp log yazar.

### 4. Erişim Adresleri

- **Web Arayüzü:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html

### Demo Kullanıcıları

| Rol | Kullanıcı Adı | Şifre |
|---|---|---|
| Yönetici | `admin` | `admin123` |
| Resepsiyon | `resepsiyon` | `resepsiyon123` |
| Misafir | `misafir` | `misafir123` |

## İndeks Performans Testi

`database/07_index_performance.sql` betiği ana tabloları etkilemeden 200.000 satırlık `rezervasyon_perf` ve 100.000 satırlık `misafir_perf` tablolarını oluşturarak `EXPLAIN ANALYZE` ile indeks öncesi/sonrası farkı gösterir.

## Teslim Belgeleri

- **Proje Raporu (PDF):** [docs/proje_raporu.pdf](docs/proje_raporu.pdf) *(teslime hazır, vektörel ER diyagramı gömülü)*
- **Proje Raporu (Word):** [docs/proje_raporu.docx](docs/proje_raporu.docx) *(düzenlenebilir, ER diyagramı gömülü)*
- **Proje Raporu (Markdown):** [docs/proje_raporu.md](docs/proje_raporu.md) *(kaynak dosya)*
- **ER Diyagramı:** [docs/er_diyagrami.svg](docs/er_diyagrami.svg)
- **Postman Koleksiyonu:** [docs/postman_collection.json](docs/postman_collection.json)

## Durum

- [x] ER diyagramı (3NF açıklaması ile)
- [x] İndeks performans raporu (gerçek `EXPLAIN ANALYZE` ölçümleri)
- [x] Postman koleksiyonu
- [x] E-posta bildirimi (bonus - kayıt ve rezervasyon onayı)
- [x] Aylık rapor grafikle gösterimi (bonus - Chart.js)
- [ ] Tanıtım videosu (YouTube)
