-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- 01_schema.sql - Veritabani ve tablo tanimlari (3NF, InnoDB, utf8mb4)
-- ============================================================================

DROP DATABASE IF EXISTS otel_db;
CREATE DATABASE otel_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE otel_db;

-- 1. Oda Tipi (standart, deluxe, suit)
CREATE TABLE oda_tipi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ad VARCHAR(50) NOT NULL UNIQUE,
    kapasite INT NOT NULL,
    aciklama VARCHAR(255),
    temel_fiyat DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_oda_tipi_kapasite CHECK (kapasite > 0),
    CONSTRAINT chk_oda_tipi_fiyat CHECK (temel_fiyat >= 0)
) ENGINE=InnoDB;

-- 2. Oda
CREATE TABLE oda (
    id INT AUTO_INCREMENT PRIMARY KEY,
    oda_no VARCHAR(10) NOT NULL UNIQUE,
    kat INT NOT NULL,
    oda_tipi_id INT NOT NULL,
    durum VARCHAR(20) NOT NULL DEFAULT 'bos',
    CONSTRAINT fk_oda_tipi FOREIGN KEY (oda_tipi_id) REFERENCES oda_tipi(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_oda_durum CHECK (durum IN ('bos', 'dolu', 'temizlikte', 'bakimda'))
) ENGINE=InnoDB;

-- 3. Sezon Fiyati
CREATE TABLE sezon_fiyati (
    id INT AUTO_INCREMENT PRIMARY KEY,
    oda_tipi_id INT NOT NULL,
    baslangic_tarihi DATE NOT NULL,
    bitis_tarihi DATE NOT NULL,
    gecelik_fiyat DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_sezon_oda_tipi FOREIGN KEY (oda_tipi_id) REFERENCES oda_tipi(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_sezon_tarih CHECK (bitis_tarihi >= baslangic_tarihi),
    CONSTRAINT chk_sezon_fiyat CHECK (gecelik_fiyat >= 0)
) ENGINE=InnoDB;

-- 4. Misafir
CREATE TABLE misafir (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ad VARCHAR(60) NOT NULL,
    soyad VARCHAR(60) NOT NULL,
    kimlik_no VARCHAR(20) NOT NULL UNIQUE,
    telefon VARCHAR(20) NOT NULL,
    eposta VARCHAR(100) NOT NULL UNIQUE,
    dogum_tarihi DATE
) ENGINE=InnoDB;

-- 5. Personel
CREATE TABLE personel (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ad VARCHAR(60) NOT NULL,
    soyad VARCHAR(60) NOT NULL,
    gorev VARCHAR(30) NOT NULL,
    ise_giris_tarihi DATE NOT NULL,
    CONSTRAINT chk_personel_gorev CHECK (gorev IN ('resepsiyon', 'kat_gorevlisi', 'yonetici'))
) ENGINE=InnoDB;

-- 6. Kullanici (giris bilgileri ve rol bazli yetkilendirme)
CREATE TABLE kullanici (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kullanici_adi VARCHAR(50) NOT NULL UNIQUE,
    sifre_hash VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    misafir_id INT NULL,
    personel_id INT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_kullanici_misafir FOREIGN KEY (misafir_id) REFERENCES misafir(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_kullanici_personel FOREIGN KEY (personel_id) REFERENCES personel(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT chk_kullanici_rol CHECK (rol IN ('MISAFIR', 'RESEPSIYON', 'YONETICI'))
) ENGINE=InnoDB;

-- 7. Rezervasyon
CREATE TABLE rezervasyon (
    id INT AUTO_INCREMENT PRIMARY KEY,
    misafir_id INT NOT NULL,
    oda_id INT NOT NULL,
    giris_tarihi DATE NOT NULL,
    cikis_tarihi DATE NOT NULL,
    kisi_sayisi INT NOT NULL,
    durum VARCHAR(20) NOT NULL DEFAULT 'beklemede',
    olusturma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rez_misafir FOREIGN KEY (misafir_id) REFERENCES misafir(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_rez_oda FOREIGN KEY (oda_id) REFERENCES oda(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_rez_tarih CHECK (cikis_tarihi > giris_tarihi),
    CONSTRAINT chk_rez_kisi CHECK (kisi_sayisi > 0),
    CONSTRAINT chk_rez_durum CHECK (durum IN ('beklemede', 'onayli', 'iptal', 'tamamlandi'))
) ENGINE=InnoDB;

-- 8. Konaklama (gerceklesen check-in / check-out)
CREATE TABLE konaklama (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rezervasyon_id INT NOT NULL UNIQUE,
    gercek_giris DATETIME NOT NULL,
    gercek_cikis DATETIME NULL,
    personel_id INT NOT NULL,
    CONSTRAINT fk_konaklama_rez FOREIGN KEY (rezervasyon_id) REFERENCES rezervasyon(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_konaklama_personel FOREIGN KEY (personel_id) REFERENCES personel(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 9. Ek Hizmet (kahvalti, spa, otopark vb.)
CREATE TABLE ek_hizmet (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ad VARCHAR(80) NOT NULL UNIQUE,
    birim_fiyat DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_ek_hizmet_fiyat CHECK (birim_fiyat >= 0)
) ENGINE=InnoDB;

-- 10. Konaklama Hizmeti
-- Not: birim_fiyat, hizmetin eklendigi andaki fiyatin kopyasidir.
--      ek_hizmet tablosundaki fiyat sonradan degisse bile gecmis faturalar korunur.
CREATE TABLE konaklama_hizmeti (
    id INT AUTO_INCREMENT PRIMARY KEY,
    konaklama_id INT NOT NULL,
    ek_hizmet_id INT NOT NULL,
    adet INT NOT NULL,
    birim_fiyat DECIMAL(10, 2) NOT NULL,
    tarih DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_kh_konaklama FOREIGN KEY (konaklama_id) REFERENCES konaklama(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_kh_hizmet FOREIGN KEY (ek_hizmet_id) REFERENCES ek_hizmet(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_kh_adet CHECK (adet > 0),
    CONSTRAINT chk_kh_fiyat CHECK (birim_fiyat >= 0)
) ENGINE=InnoDB;

-- 11. Odeme
CREATE TABLE odeme (
    id INT AUTO_INCREMENT PRIMARY KEY,
    konaklama_id INT NOT NULL,
    tutar DECIMAL(10, 2) NOT NULL,
    odeme_turu VARCHAR(10) NOT NULL,
    tarih DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_odeme_konaklama FOREIGN KEY (konaklama_id) REFERENCES konaklama(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_odeme_tutar CHECK (tutar > 0),
    CONSTRAINT chk_odeme_turu CHECK (odeme_turu IN ('nakit', 'kart'))
) ENGINE=InnoDB;

-- 12. Temizlik Kaydi
CREATE TABLE temizlik_kaydi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    oda_id INT NOT NULL,
    personel_id INT NOT NULL,
    tarih DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    durum VARCHAR(20) NOT NULL,
    CONSTRAINT fk_temizlik_oda FOREIGN KEY (oda_id) REFERENCES oda(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_temizlik_personel FOREIGN KEY (personel_id) REFERENCES personel(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_temizlik_durum CHECK (durum IN ('planlandi', 'tamamlandi'))
) ENGINE=InnoDB;

-- 13. Islem Log (trigger'lar tarafindan doldurulur)
CREATE TABLE islem_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tablo_adi VARCHAR(50) NOT NULL,
    islem_turu VARCHAR(10) NOT NULL,
    kayit_id INT,
    detay TEXT,
    islem_zamani DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_log_islem CHECK (islem_turu IN ('INSERT', 'UPDATE', 'DELETE'))
) ENGINE=InnoDB;
