-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- 05_indexes.sql - Sik sorgulanan sutunlar icin indeksler
-- ============================================================================

USE otel_db;

-- Rezervasyon tarih araligi ve oda cakisma sorgulari icin bilesik indeks
CREATE INDEX idx_rez_oda_tarih ON rezervasyon (oda_id, giris_tarihi, cikis_tarihi);

-- Gunluk giris / cikis listeleri ve aylik rapor sorgulari icin indeksler
CREATE INDEX idx_rez_giris ON rezervasyon (giris_tarihi);
CREATE INDEX idx_rez_cikis ON rezervasyon (cikis_tarihi);

-- Misafirin kendi rezervasyonlarini durumuna gore sorgulamasi icin bilesik indeks
CREATE INDEX idx_rez_misafir_durum ON rezervasyon (misafir_id, durum);

-- Aylik gelir raporu icin odeme tarihi indeksi
CREATE INDEX idx_odeme_tarih ON odeme (tarih);

-- Sezon fiyati aramalari icin bilesik indeks
CREATE INDEX idx_sezon_tip_tarih ON sezon_fiyati (oda_tipi_id, baslangic_tarihi, bitis_tarihi);

-- Not: oda.oda_no ve misafir.eposta sutunlari UNIQUE kisitina sahip oldugu icin
--      MySQL tarafindan otomatik olarak B-Tree indeks olusturulmustur.
