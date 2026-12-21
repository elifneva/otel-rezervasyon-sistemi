-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- 02_triggers.sql - Tetikleyiciler (cakisma kontrolu, oda durumu, loglama)
-- ============================================================================

USE otel_db;

DELIMITER $$

-- ----------------------------------------------------------------------------
-- 1. Cakisan tarihli rezervasyonu engelleyen tetikleyiciler (INSERT / UPDATE)
-- ----------------------------------------------------------------------------
CREATE TRIGGER trg_rezervasyon_cakisma_ins
BEFORE INSERT ON rezervasyon
FOR EACH ROW
BEGIN
    IF NEW.cikis_tarihi <= NEW.giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cikis tarihi giris tarihinden sonra olmalidir';
    END IF;

    IF NEW.durum <> 'iptal' AND EXISTS (
        SELECT 1
        FROM rezervasyon r
        WHERE r.oda_id = NEW.oda_id
          AND r.durum <> 'iptal'
          AND NEW.giris_tarihi < r.cikis_tarihi
          AND NEW.cikis_tarihi > r.giris_tarihi
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu oda secilen tarihlerde zaten rezerve edilmis';
    END IF;
END$$

CREATE TRIGGER trg_rezervasyon_cakisma_upd
BEFORE UPDATE ON rezervasyon
FOR EACH ROW
BEGIN
    IF NEW.cikis_tarihi <= NEW.giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cikis tarihi giris tarihinden sonra olmalidir';
    END IF;

    IF NEW.durum <> 'iptal' AND EXISTS (
        SELECT 1
        FROM rezervasyon r
        WHERE r.oda_id = NEW.oda_id
          AND r.id <> NEW.id
          AND r.durum <> 'iptal'
          AND NEW.giris_tarihi < r.cikis_tarihi
          AND NEW.cikis_tarihi > r.giris_tarihi
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu oda secilen tarihlerde zaten rezerve edilmis';
    END IF;
END$$

-- ----------------------------------------------------------------------------
-- 2. Check-in ve check-out sirasinda oda (ve rezervasyon) durumunu guncelleyen
--    tetikleyiciler
-- ----------------------------------------------------------------------------
CREATE TRIGGER trg_konaklama_checkin
AFTER INSERT ON konaklama
FOR EACH ROW
BEGIN
    UPDATE oda o
    JOIN rezervasyon r ON r.oda_id = o.id
    SET o.durum = 'dolu'
    WHERE r.id = NEW.rezervasyon_id;
END$$

CREATE TRIGGER trg_konaklama_checkout
AFTER UPDATE ON konaklama
FOR EACH ROW
BEGIN
    IF OLD.gercek_cikis IS NULL AND NEW.gercek_cikis IS NOT NULL THEN
        UPDATE oda o
        JOIN rezervasyon r ON r.oda_id = o.id
        SET o.durum = 'temizlikte'
        WHERE r.id = NEW.rezervasyon_id;

        UPDATE rezervasyon
        SET durum = 'tamamlandi'
        WHERE id = NEW.rezervasyon_id;
    END IF;
END$$

-- ----------------------------------------------------------------------------
-- 3. Rezervasyon ve odeme tablolarindaki degisiklikleri islem_log tablosuna
--    yazan tetikleyiciler (6 adet)
-- ----------------------------------------------------------------------------
CREATE TRIGGER trg_log_rezervasyon_ins
AFTER INSERT ON rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (tablo_adi, islem_turu, kayit_id, detay)
    VALUES (
        'rezervasyon',
        'INSERT',
        NEW.id,
        CONCAT('oda_id=', NEW.oda_id, ', misafir_id=', NEW.misafir_id,
               ', tarih=', NEW.giris_tarihi, '..', NEW.cikis_tarihi,
               ', durum=', NEW.durum)
    );
END$$

CREATE TRIGGER trg_log_rezervasyon_upd
AFTER UPDATE ON rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (tablo_adi, islem_turu, kayit_id, detay)
    VALUES (
        'rezervasyon',
        'UPDATE',
        NEW.id,
        CONCAT('durum: ', OLD.durum, ' -> ', NEW.durum,
               ', tarih: ', OLD.giris_tarihi, '..', OLD.cikis_tarihi,
               ' -> ', NEW.giris_tarihi, '..', NEW.cikis_tarihi,
               ', oda_id: ', OLD.oda_id, ' -> ', NEW.oda_id)
    );
END$$

CREATE TRIGGER trg_log_rezervasyon_del
AFTER DELETE ON rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (tablo_adi, islem_turu, kayit_id, detay)
    VALUES (
        'rezervasyon',
        'DELETE',
        OLD.id,
        CONCAT('silinen oda_id=', OLD.oda_id, ', misafir_id=', OLD.misafir_id,
               ', tarih=', OLD.giris_tarihi, '..', OLD.cikis_tarihi,
               ', durum=', OLD.durum)
    );
END$$

CREATE TRIGGER trg_log_odeme_ins
AFTER INSERT ON odeme
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (tablo_adi, islem_turu, kayit_id, detay)
    VALUES (
        'odeme',
        'INSERT',
        NEW.id,
        CONCAT('konaklama_id=', NEW.konaklama_id,
               ', tutar=', NEW.tutar,
               ', tur=', NEW.odeme_turu)
    );
END$$

CREATE TRIGGER trg_log_odeme_upd
AFTER UPDATE ON odeme
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (tablo_adi, islem_turu, kayit_id, detay)
    VALUES (
        'odeme',
        'UPDATE',
        NEW.id,
        CONCAT('tutar: ', OLD.tutar, ' -> ', NEW.tutar,
               ', tur: ', OLD.odeme_turu, ' -> ', NEW.odeme_turu)
    );
END$$

CREATE TRIGGER trg_log_odeme_del
AFTER DELETE ON odeme
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (tablo_adi, islem_turu, kayit_id, detay)
    VALUES (
        'odeme',
        'DELETE',
        OLD.id,
        CONCAT('silinen konaklama_id=', OLD.konaklama_id,
               ', tutar=', OLD.tutar,
               ', tur=', OLD.odeme_turu)
    );
END$$

DELIMITER ;
