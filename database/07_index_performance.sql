-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- 07_index_performance.sql - Indeksli vs indekssiz sorgu performans testi
--
-- Amac:
--   Rapor icin yaklasik 200.000 satirlik rezervasyon_perf ve 100.000 satirlik
--   misafir_perf tablolarinda EXPLAIN ANALYZE ile indeks oncesi ve sonrasi
--   sure karsilastirmasi yapmaktir.
--
-- Kullanim:
--   Bu betik ana otel_db tablolarini etkilemez. Isterseniz sonunda DROP
--   satirlarini calistirarak test tablolarini temizleyebilirsiniz.
-- ============================================================================

USE otel_db;

DROP TABLE IF EXISTS rezervasyon_perf;
DROP TABLE IF EXISTS misafir_perf;

-- Indekssiz ve trigger'siz test tablolari
CREATE TABLE rezervasyon_perf (
    id INT AUTO_INCREMENT PRIMARY KEY,
    misafir_id INT NOT NULL,
    oda_id INT NOT NULL,
    giris_tarihi DATE NOT NULL,
    cikis_tarihi DATE NOT NULL,
    kisi_sayisi INT NOT NULL,
    durum VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE misafir_perf (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ad VARCHAR(60) NOT NULL,
    soyad VARCHAR(60) NOT NULL,
    eposta VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- Yardimci sayi ureteci (200.000 satir icin)
SET @@cte_max_recursion_depth = 200000;

INSERT INTO rezervasyon_perf (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
WITH RECURSIVE seq AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 200000
)
SELECT
    1 + (n MOD 50000),
    1 + (n MOD 200),
    DATE_ADD('2022-01-01', INTERVAL (n MOD 1500) DAY),
    DATE_ADD('2022-01-01', INTERVAL (n MOD 1500) + 1 + (n MOD 5) DAY),
    1 + (n MOD 4),
    ELT(1 + (n MOD 4), 'beklemede', 'onayli', 'iptal', 'tamamlandi')
FROM seq;

INSERT INTO misafir_perf (ad, soyad, eposta)
WITH RECURSIVE seq AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 100000
)
SELECT
    CONCAT('Ad', n),
    CONCAT('Soyad', n),
    CONCAT('misafir', n, '@ornek.com')
FROM seq;

ANALYZE TABLE rezervasyon_perf, misafir_perf;

-- ============================================================================
-- 1. ASAMA: INDEKSSIZ SORGULAR (Full Table Scan)
-- ============================================================================
EXPLAIN ANALYZE
SELECT *
FROM rezervasyon_perf
WHERE oda_id = 42
  AND durum <> 'iptal'
  AND giris_tarihi < '2025-07-10'
  AND cikis_tarihi > '2025-07-05';

EXPLAIN ANALYZE
SELECT *
FROM misafir_perf
WHERE eposta = 'misafir87654@ornek.com';

-- ============================================================================
-- 2. ASAMA: INDEKSLERIN OLUSTURULMASI
-- ============================================================================
CREATE INDEX idx_perf_rez_oda_tarih ON rezervasyon_perf (oda_id, giris_tarihi, cikis_tarihi);
CREATE INDEX idx_perf_misafir_eposta ON misafir_perf (eposta);

ANALYZE TABLE rezervasyon_perf, misafir_perf;

-- ============================================================================
-- 3. ASAMA: INDEKSLI SORGULAR (Index Range / Lookup Scan)
-- ============================================================================
EXPLAIN ANALYZE
SELECT *
FROM rezervasyon_perf
WHERE oda_id = 42
  AND durum <> 'iptal'
  AND giris_tarihi < '2025-07-10'
  AND cikis_tarihi > '2025-07-05';

EXPLAIN ANALYZE
SELECT *
FROM misafir_perf
WHERE eposta = 'misafir87654@ornek.com';

-- Test sonrasi temizlik icin asagidaki satirlari calistirabilirsiniz:
-- DROP TABLE IF EXISTS rezervasyon_perf;
-- DROP TABLE IF EXISTS misafir_perf;
