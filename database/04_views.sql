-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- 04_views.sql - Gorunumler (VIEW)
-- ============================================================================

USE otel_db;

-- 1. Bugun giris ve cikis yapacak misafirler listesi
CREATE OR REPLACE VIEW vw_bugun_giris_cikis AS
SELECT
    'GIRIS' AS hareket_turu,
    r.id AS rezervasyon_id,
    NULL AS konaklama_id,
    CONCAT(m.ad, ' ', m.soyad) AS misafir_ad_soyad,
    m.telefon,
    o.oda_no,
    r.giris_tarihi,
    r.cikis_tarihi,
    r.kisi_sayisi
FROM rezervasyon r
JOIN misafir m ON m.id = r.misafir_id
JOIN oda o ON o.id = r.oda_id
LEFT JOIN konaklama k ON k.rezervasyon_id = r.id
WHERE r.giris_tarihi = CURDATE()
  AND r.durum IN ('beklemede', 'onayli')
  AND k.id IS NULL

UNION ALL

SELECT
    'CIKIS' AS hareket_turu,
    r.id AS rezervasyon_id,
    k.id AS konaklama_id,
    CONCAT(m.ad, ' ', m.soyad) AS misafir_ad_soyad,
    m.telefon,
    o.oda_no,
    r.giris_tarihi,
    r.cikis_tarihi,
    r.kisi_sayisi
FROM konaklama k
JOIN rezervasyon r ON r.id = k.rezervasyon_id
JOIN misafir m ON m.id = r.misafir_id
JOIN oda o ON o.id = r.oda_id
WHERE r.cikis_tarihi = CURDATE()
  AND k.gercek_cikis IS NULL;

-- 2. Oda bazinda guncel durum, son temizlik tarihi ve aktif misafir
CREATE OR REPLACE VIEW vw_oda_durumu AS
SELECT
    o.id AS oda_id,
    o.oda_no,
    o.kat,
    ot.ad AS oda_tipi,
    o.durum,
    tk.son_temizlik_tarihi,
    ak.aktif_misafir
FROM oda o
JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
LEFT JOIN (
    SELECT oda_id, MAX(tarih) AS son_temizlik_tarihi
    FROM temizlik_kaydi
    WHERE durum = 'tamamlandi'
    GROUP BY oda_id
) tk ON tk.oda_id = o.id
LEFT JOIN (
    SELECT
        r.oda_id,
        CONCAT(m.ad, ' ', m.soyad) AS aktif_misafir
    FROM konaklama k
    JOIN rezervasyon r ON r.id = k.rezervasyon_id
    JOIN misafir m ON m.id = r.misafir_id
    WHERE k.gercek_cikis IS NULL
) ak ON ak.oda_id = o.id
ORDER BY o.kat, o.oda_no;
