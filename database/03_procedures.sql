-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- 03_procedures.sql - Fonksiyon ve sakli prosedurler
-- ============================================================================

USE otel_db;

DELIMITER $$

-- ----------------------------------------------------------------------------
-- Yardimci Fonksiyon: Sezon fiyatlarina gore rezervasyon toplam tutarini hesaplar
-- (giris dahil, cikis haric her gece icin o geceye ait sezon fiyati toplanir;
--  sezon fiyati tanimli olmayan gecelerde oda_tipi.temel_fiyat kullanilir)
-- ----------------------------------------------------------------------------
CREATE FUNCTION fn_rezervasyon_tutari(
    p_oda_id INT,
    p_giris DATE,
    p_cikis DATE
)
RETURNS DECIMAL(10, 2)
READS SQL DATA
BEGIN
    DECLARE v_oda_tipi_id INT;
    DECLARE v_temel_fiyat DECIMAL(10, 2);
    DECLARE v_tarih DATE;
    DECLARE v_gecelik DECIMAL(10, 2);
    DECLARE v_toplam DECIMAL(10, 2) DEFAULT 0.00;

    SELECT o.oda_tipi_id, ot.temel_fiyat
      INTO v_oda_tipi_id, v_temel_fiyat
    FROM oda o
    JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
    WHERE o.id = p_oda_id;

    IF v_oda_tipi_id IS NULL THEN
        RETURN 0.00;
    END IF;

    SET v_tarih = p_giris;
    WHILE v_tarih < p_cikis DO
        SET v_gecelik = NULL;

        SELECT sf.gecelik_fiyat
          INTO v_gecelik
        FROM sezon_fiyati sf
        WHERE sf.oda_tipi_id = v_oda_tipi_id
          AND v_tarih BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
        ORDER BY sf.baslangic_tarihi DESC, sf.id DESC
        LIMIT 1;

        SET v_toplam = v_toplam + COALESCE(v_gecelik, v_temel_fiyat);
        SET v_tarih = DATE_ADD(v_tarih, INTERVAL 1 DAY);
    END WHILE;

    RETURN v_toplam;
END$$

-- ----------------------------------------------------------------------------
-- 1. Verilen tarih araligi ve oda tipi icin bos odalari listeleyen prosedur
--    p_oda_tipi_id NULL gonderilirse tum oda tipleri aranir.
-- ----------------------------------------------------------------------------
CREATE PROCEDURE sp_bos_odalar(
    IN p_giris DATE,
    IN p_cikis DATE,
    IN p_oda_tipi_id INT
)
BEGIN
    IF p_giris IS NULL OR p_cikis IS NULL OR p_cikis <= p_giris THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Gecerli bir tarih araligi giriniz (cikis > giris)';
    END IF;

    SELECT
        o.id AS oda_id,
        o.oda_no,
        o.kat,
        ot.id AS oda_tipi_id,
        ot.ad AS oda_tipi,
        ot.kapasite,
        DATEDIFF(p_cikis, p_giris) AS gece_sayisi,
        fn_rezervasyon_tutari(o.id, p_giris, p_cikis) AS toplam_fiyat
    FROM oda o
    JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
    WHERE o.durum <> 'bakimda'
      AND (p_oda_tipi_id IS NULL OR o.oda_tipi_id = p_oda_tipi_id)
      AND NOT EXISTS (
          SELECT 1
          FROM rezervasyon r
          WHERE r.oda_id = o.id
            AND r.durum <> 'iptal'
            AND p_giris < r.cikis_tarihi
            AND p_cikis > r.giris_tarihi
      )
    ORDER BY ot.kapasite, o.kat, o.oda_no;
END$$

-- ----------------------------------------------------------------------------
-- 2. Bir konaklamanin toplam tutarini (sezon fiyatlari + ek hizmetler)
--    hesaplayan prosedur
-- ----------------------------------------------------------------------------
CREATE PROCEDURE sp_konaklama_tutari(
    IN p_konaklama_id INT
)
BEGIN
    DECLARE v_oda_id INT;
    DECLARE v_giris DATE;
    DECLARE v_cikis DATE;
    DECLARE v_oda_tutari DECIMAL(10, 2);
    DECLARE v_hizmet_tutari DECIMAL(10, 2);
    DECLARE v_odenen DECIMAL(10, 2);

    SELECT r.oda_id, r.giris_tarihi, r.cikis_tarihi
      INTO v_oda_id, v_giris, v_cikis
    FROM konaklama k
    JOIN rezervasyon r ON r.id = k.rezervasyon_id
    WHERE k.id = p_konaklama_id;

    IF v_oda_id IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Konaklama kaydi bulunamadi';
    END IF;

    SET v_oda_tutari = fn_rezervasyon_tutari(v_oda_id, v_giris, v_cikis);

    SELECT COALESCE(SUM(kh.adet * kh.birim_fiyat), 0.00)
      INTO v_hizmet_tutari
    FROM konaklama_hizmeti kh
    WHERE kh.konaklama_id = p_konaklama_id;

    SELECT COALESCE(SUM(od.tutar), 0.00)
      INTO v_odenen
    FROM odeme od
    WHERE od.konaklama_id = p_konaklama_id;

    SELECT
        p_konaklama_id AS konaklama_id,
        DATEDIFF(v_cikis, v_giris) AS gece_sayisi,
        v_oda_tutari AS oda_tutari,
        v_hizmet_tutari AS hizmet_tutari,
        (v_oda_tutari + v_hizmet_tutari) AS genel_toplam,
        v_odenen AS odenen,
        GREATEST(0.00, (v_oda_tutari + v_hizmet_tutari) - v_odenen) AS kalan;
END$$

-- ----------------------------------------------------------------------------
-- 3. Aylik doluluk orani ve gelir raporu ureten prosedur
--    Oda tipi bazinda satirlar + en altta GENEL TOPLAM satiri dondurur.
-- ----------------------------------------------------------------------------
CREATE PROCEDURE sp_aylik_rapor(
    IN p_yil INT,
    IN p_ay INT
)
BEGIN
    DECLARE v_ay_basi DATE;
    DECLARE v_ay_sonu_haric DATE;
    DECLARE v_gun_sayisi INT;

    IF p_ay IS NULL OR p_ay < 1 OR p_ay > 12 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ay degeri 1 ile 12 arasinda olmalidir';
    END IF;

    SET v_ay_basi = STR_TO_DATE(CONCAT(p_yil, '-', LPAD(p_ay, 2, '0'), '-01'), '%Y-%m-%d');
    SET v_ay_sonu_haric = DATE_ADD(v_ay_basi, INTERVAL 1 MONTH);
    SET v_gun_sayisi = DAY(LAST_DAY(v_ay_basi));

    SELECT
        oda_tipi,
        toplam_oda,
        satilan_gece,
        kapasite_gece,
        ROUND(IF(kapasite_gece > 0, satilan_gece * 100.0 / kapasite_gece, 0), 2) AS doluluk_orani,
        gelir
    FROM (
        SELECT
            ot.id AS sira_id,
            ot.ad AS oda_tipi,
            COALESCE(od_say.toplam_oda, 0) AS toplam_oda,
            COALESCE(rez_gece.satilan_gece, 0) AS satilan_gece,
            COALESCE(od_say.toplam_oda, 0) * v_gun_sayisi AS kapasite_gece,
            COALESCE(odm_gelir.gelir, 0.00) AS gelir
        FROM oda_tipi ot
        LEFT JOIN (
            SELECT oda_tipi_id, COUNT(*) AS toplam_oda
            FROM oda
            GROUP BY oda_tipi_id
        ) od_say ON od_say.oda_tipi_id = ot.id
        LEFT JOIN (
            SELECT
                o.oda_tipi_id,
                SUM(GREATEST(0, DATEDIFF(
                    LEAST(r.cikis_tarihi, v_ay_sonu_haric),
                    GREATEST(r.giris_tarihi, v_ay_basi)
                ))) AS satilan_gece
            FROM rezervasyon r
            JOIN oda o ON o.id = r.oda_id
            WHERE r.durum <> 'iptal'
              AND r.giris_tarihi < v_ay_sonu_haric
              AND r.cikis_tarihi > v_ay_basi
            GROUP BY o.oda_tipi_id
        ) rez_gece ON rez_gece.oda_tipi_id = ot.id
        LEFT JOIN (
            SELECT
                o.oda_tipi_id,
                SUM(odm.tutar) AS gelir
            FROM odeme odm
            JOIN konaklama k ON k.id = odm.konaklama_id
            JOIN rezervasyon r ON r.id = k.rezervasyon_id
            JOIN oda o ON o.id = r.oda_id
            WHERE odm.tarih >= v_ay_basi
              AND odm.tarih < v_ay_sonu_haric
            GROUP BY o.oda_tipi_id
        ) odm_gelir ON odm_gelir.oda_tipi_id = ot.id

        UNION ALL

        SELECT
            999999 AS sira_id,
            'GENEL TOPLAM' AS oda_tipi,
            (SELECT COUNT(*) FROM oda) AS toplam_oda,
            COALESCE((
                SELECT SUM(GREATEST(0, DATEDIFF(
                    LEAST(r.cikis_tarihi, v_ay_sonu_haric),
                    GREATEST(r.giris_tarihi, v_ay_basi)
                )))
                FROM rezervasyon r
                WHERE r.durum <> 'iptal'
                  AND r.giris_tarihi < v_ay_sonu_haric
                  AND r.cikis_tarihi > v_ay_basi
            ), 0) AS satilan_gece,
            (SELECT COUNT(*) FROM oda) * v_gun_sayisi AS kapasite_gece,
            COALESCE((
                SELECT SUM(odm.tutar)
                FROM odeme odm
                WHERE odm.tarih >= v_ay_basi
                  AND odm.tarih < v_ay_sonu_haric
            ), 0.00) AS gelir
    ) rapor
    ORDER BY sira_id;
END$$

-- ----------------------------------------------------------------------------
-- 4. Check-in proseduru
-- ----------------------------------------------------------------------------
CREATE PROCEDURE sp_check_in(
    IN p_rezervasyon_id INT,
    IN p_personel_id INT
)
BEGIN
    DECLARE v_durum VARCHAR(20);
    DECLARE v_giris DATE;
    DECLARE v_konaklama_var INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT durum, giris_tarihi
      INTO v_durum, v_giris
    FROM rezervasyon
    WHERE id = p_rezervasyon_id
    FOR UPDATE;

    IF v_durum IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Rezervasyon bulunamadi';
    END IF;

    IF v_durum NOT IN ('beklemede', 'onayli') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu durumdaki rezervasyon icin check-in yapilamaz';
    END IF;

    IF v_giris > CURDATE() THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Giris tarihi gelmeden check-in yapilamaz';
    END IF;

    SELECT COUNT(*)
      INTO v_konaklama_var
    FROM konaklama
    WHERE rezervasyon_id = p_rezervasyon_id;

    IF v_konaklama_var > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu rezervasyon icin zaten check-in yapilmis';
    END IF;

    INSERT INTO konaklama (rezervasyon_id, gercek_giris, gercek_cikis, personel_id)
    VALUES (p_rezervasyon_id, NOW(), NULL, p_personel_id);

    UPDATE rezervasyon
    SET durum = 'onayli'
    WHERE id = p_rezervasyon_id;

    COMMIT;
END$$

-- ----------------------------------------------------------------------------
-- 5. Transaction icinde check-out proseduru
--    Konaklama kapatilir, odeme kaydedilir, oda durumu guncellenir;
--    herhangi bir adim basarisiz olursa tum degisiklikler ROLLBACK edilir.
-- ----------------------------------------------------------------------------
CREATE PROCEDURE sp_check_out(
    IN p_konaklama_id INT,
    IN p_odeme_turu VARCHAR(10),
    IN p_tutar DECIMAL(10, 2)
)
BEGIN
    DECLARE v_oda_id INT;
    DECLARE v_giris DATE;
    DECLARE v_cikis DATE;
    DECLARE v_gercek_cikis DATETIME;
    DECLARE v_oda_tutari DECIMAL(10, 2);
    DECLARE v_hizmet_tutari DECIMAL(10, 2);
    DECLARE v_onceki_odeme DECIMAL(10, 2);
    DECLARE v_kalan DECIMAL(10, 2);
    DECLARE v_hata_mesaji VARCHAR(128);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT k.gercek_cikis, r.oda_id, r.giris_tarihi, r.cikis_tarihi
      INTO v_gercek_cikis, v_oda_id, v_giris, v_cikis
    FROM konaklama k
    JOIN rezervasyon r ON r.id = k.rezervasyon_id
    WHERE k.id = p_konaklama_id
    FOR UPDATE;

    IF v_oda_id IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Konaklama kaydi bulunamadi';
    END IF;

    IF v_gercek_cikis IS NOT NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu konaklama zaten kapatilmis';
    END IF;

    SET v_oda_tutari = fn_rezervasyon_tutari(v_oda_id, v_giris, v_cikis);

    SELECT COALESCE(SUM(kh.adet * kh.birim_fiyat), 0.00)
      INTO v_hizmet_tutari
    FROM konaklama_hizmeti kh
    WHERE kh.konaklama_id = p_konaklama_id;

    SELECT COALESCE(SUM(od.tutar), 0.00)
      INTO v_onceki_odeme
    FROM odeme od
    WHERE od.konaklama_id = p_konaklama_id;

    SET v_kalan = GREATEST(0.00, (v_oda_tutari + v_hizmet_tutari) - v_onceki_odeme);

    -- 1. Konaklamayi kapat (trigger oda durumunu 'temizlikte', rezervasyonu 'tamamlandi' yapar)
    UPDATE konaklama
    SET gercek_cikis = NOW()
    WHERE id = p_konaklama_id;

    -- 2. Odemeyi kaydet (tutar <= 0 veya gecersiz odeme_turu ise CHECK hatasi -> ROLLBACK)
    INSERT INTO odeme (konaklama_id, tutar, odeme_turu, tarih)
    VALUES (p_konaklama_id, p_tutar, p_odeme_turu, NOW());

    -- 3. Eksik odeme kontrolu (basarisizsa konaklama guncellemesi ve odeme ROLLBACK edilir)
    IF p_tutar < v_kalan THEN
        SET v_hata_mesaji = CONCAT('Odeme tutari eksik: kalan ', ROUND(v_kalan, 2));
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = v_hata_mesaji;
    END IF;

    -- 4. Oda durumunu acikca temizlikte yap
    UPDATE oda
    SET durum = 'temizlikte'
    WHERE id = v_oda_id;

    COMMIT;
END$$

DELIMITER ;
