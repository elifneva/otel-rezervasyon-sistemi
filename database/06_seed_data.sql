-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- 06_seed_data.sql - Ornek veriler (24 oda, 50 misafir, 200+ rezervasyon)
-- Not: Kullanici hesaplari BCrypt hash gerektirdigi icin backend tarafindaki
--      DataInitializer sinifi tarafindan olusturulur.
-- ============================================================================

USE otel_db;

-- 1. Oda Tipleri (3 tip)
INSERT INTO oda_tipi (ad, kapasite, aciklama, temel_fiyat) VALUES
('standart', 2, 'Cift kisilik veya iki tek kisilik yatak, klima, Wi-Fi, TV', 1500.00),
('deluxe', 3, 'Genis sehir manzarali oda, oturma alani, minibar, balkon', 2500.00),
('suit', 4, 'Ayri oturma odali luks suit, jakuzi, panoramik manzara', 4000.00);

-- 2. Odalar (3 kat x 8 oda = 24 oda)
INSERT INTO oda (oda_no, kat, oda_tipi_id, durum) VALUES
-- 1. Kat
('101', 1, 1, 'bos'), ('102', 1, 1, 'bos'), ('103', 1, 1, 'bos'), ('104', 1, 1, 'bos'),
('105', 1, 1, 'bos'), ('106', 1, 1, 'bos'), ('107', 1, 2, 'bos'), ('108', 1, 2, 'bos'),
-- 2. Kat
('201', 2, 1, 'bos'), ('202', 2, 1, 'bos'), ('203', 2, 2, 'bos'), ('204', 2, 2, 'bos'),
('205', 2, 2, 'bos'), ('206', 2, 2, 'bos'), ('207', 2, 3, 'bos'), ('208', 2, 3, 'bos'),
-- 3. Kat
('301', 3, 2, 'bos'), ('302', 3, 2, 'bos'), ('303', 3, 2, 'bos'), ('304', 3, 3, 'bos'),
('305', 3, 3, 'bos'), ('306', 3, 3, 'bos'), ('307', 3, 3, 'bos'), ('308', 3, 1, 'bakimda');

-- 3. Sezon Fiyatlari (onceki, mevcut ve gelecek yil)
SET @yil = YEAR(CURDATE());

INSERT INTO sezon_fiyati (oda_tipi_id, baslangic_tarihi, bitis_tarihi, gecelik_fiyat) VALUES
-- Mevcut yil - ilkbahar
(1, MAKEDATE(@yil, 1) + INTERVAL 2 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 5 MONTH - INTERVAL 1 DAY, 1650.00),
(2, MAKEDATE(@yil, 1) + INTERVAL 2 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 5 MONTH - INTERVAL 1 DAY, 2750.00),
(3, MAKEDATE(@yil, 1) + INTERVAL 2 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 5 MONTH - INTERVAL 1 DAY, 4400.00),
-- Mevcut yil - yaz yuksek sezon (Haziran - Agustos)
(1, MAKEDATE(@yil, 1) + INTERVAL 5 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 8 MONTH - INTERVAL 1 DAY, 2200.00),
(2, MAKEDATE(@yil, 1) + INTERVAL 5 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 8 MONTH - INTERVAL 1 DAY, 3600.00),
(3, MAKEDATE(@yil, 1) + INTERVAL 5 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 8 MONTH - INTERVAL 1 DAY, 5800.00),
-- Mevcut yil - sonbahar (Eylul - Kasim)
(1, MAKEDATE(@yil, 1) + INTERVAL 8 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 11 MONTH - INTERVAL 1 DAY, 1800.00),
(2, MAKEDATE(@yil, 1) + INTERVAL 8 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 11 MONTH - INTERVAL 1 DAY, 2950.00),
(3, MAKEDATE(@yil, 1) + INTERVAL 8 MONTH,  MAKEDATE(@yil, 1) + INTERVAL 11 MONTH - INTERVAL 1 DAY, 4700.00),
-- Mevcut yil - yilbasi yuksek sezon (20 Aralik - 31 Aralik)
(1, STR_TO_DATE(CONCAT(@yil, '-12-20'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil, '-12-31'), '%Y-%m-%d'), 2400.00),
(2, STR_TO_DATE(CONCAT(@yil, '-12-20'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil, '-12-31'), '%Y-%m-%d'), 3900.00),
(3, STR_TO_DATE(CONCAT(@yil, '-12-20'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil, '-12-31'), '%Y-%m-%d'), 6200.00),
-- Gelecek yil - kis / bahar
(1, STR_TO_DATE(CONCAT(@yil + 1, '-01-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil + 1, '-01-05'), '%Y-%m-%d'), 2400.00),
(2, STR_TO_DATE(CONCAT(@yil + 1, '-01-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil + 1, '-01-05'), '%Y-%m-%d'), 3900.00),
(3, STR_TO_DATE(CONCAT(@yil + 1, '-01-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil + 1, '-01-05'), '%Y-%m-%d'), 6200.00),
(1, STR_TO_DATE(CONCAT(@yil + 1, '-06-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil + 1, '-08-31'), '%Y-%m-%d'), 2450.00),
(2, STR_TO_DATE(CONCAT(@yil + 1, '-06-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil + 1, '-08-31'), '%Y-%m-%d'), 3950.00),
(3, STR_TO_DATE(CONCAT(@yil + 1, '-06-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(@yil + 1, '-08-31'), '%Y-%m-%d'), 6400.00);

-- 4. Ek Hizmetler (6 adet)
INSERT INTO ek_hizmet (ad, birim_fiyat) VALUES
('Acik Bufe Kahvalti', 350.00),
('Spa ve Sauna Girisi', 900.00),
('Kapali Otopark (Gunluk)', 200.00),
('Oda Servisi', 450.00),
('Minibar Paketi', 300.00),
('Camasirhane Hizmeti', 250.00);

-- 5. Personel (8 kisi)
INSERT INTO personel (ad, soyad, gorev, ise_giris_tarihi) VALUES
('Ahmet', 'Yilmaz', 'yonetici', '2021-03-15'),
('Elif', 'Demir', 'resepsiyon', '2022-06-01'),
('Mehmet', 'Kaya', 'resepsiyon', '2023-01-10'),
('Zeynep', 'Celik', 'resepsiyon', '2023-09-20'),
('Fatma', 'Sahin', 'kat_gorevlisi', '2021-11-05'),
('Ali', 'Ozturk', 'kat_gorevlisi', '2022-04-12'),
('Ayse', 'Aydin', 'kat_gorevlisi', '2023-02-28'),
('Mustafa', 'Arslan', 'kat_gorevlisi', '2024-01-08');

-- 6. Misafirler (50 kisi)
INSERT INTO misafir (ad, soyad, kimlik_no, telefon, eposta, dogum_tarihi) VALUES
('Kerem', 'Aksoy', '10000000001', '05321000001', 'kerem.aksoy@ornek.com', '1990-05-12'),
('Defne', 'Yildiz', '10000000002', '05321000002', 'defne.yildiz@ornek.com', '1992-08-23'),
('Burak', 'Koc', '10000000003', '05321000003', 'burak.koc@ornek.com', '1988-02-14'),
('Selin', 'Ozdemir', '10000000004', '05321000004', 'selin.ozdemir@ornek.com', '1995-11-03'),
('Emre', 'Erdogan', '10000000005', '05321000005', 'emre.erdogan@ornek.com', '1985-07-19'),
('Ece', 'Kilic', '10000000006', '05321000006', 'ece.kilic@ornek.com', '1993-03-27'),
('Can', 'Aslan', '10000000007', '05321000007', 'can.aslan@ornek.com', '1991-09-09'),
('Derya', 'Cetin', '10000000008', '05321000008', 'derya.cetin@ornek.com', '1987-12-15'),
('Onur', 'Kara', '10000000009', '05321000009', 'onur.kara@ornek.com', '1994-04-02'),
('Melis', 'Korkmaz', '10000000010', '05321000010', 'melis.korkmaz@ornek.com', '1996-06-21'),
('Mert', 'Ozer', '10000000011', '05321000011', 'mert.ozer@ornek.com', '1989-10-11'),
('Irem', 'Sari', '10000000012', '05321000012', 'irem.sari@ornek.com', '1997-01-30'),
('Oguz', 'Bulut', '10000000013', '05321000013', 'oguz.bulut@ornek.com', '1984-08-05'),
('Gamze', 'Keskin', '10000000014', '05321000014', 'gamze.keskin@ornek.com', '1991-02-17'),
('Kaan', 'Avci', '10000000015', '05321000015', 'kaan.avci@ornek.com', '1990-11-28'),
('Deniz', 'Turan', '10000000016', '05321000016', 'deniz.turan@ornek.com', '1993-07-04'),
('Cem', 'Polat', '10000000017', '05321000017', 'cem.polat@ornek.com', '1986-03-13'),
('Seda', 'Kurt', '10000000018', '05321000018', 'seda.kurt@ornek.com', '1992-05-25'),
('Tolga', 'Ozcan', '10000000019', '05321000019', 'tolga.ozcan@ornek.com', '1988-09-16'),
('Basak', 'Gunes', '10000000020', '05321000020', 'basak.gunes@ornek.com', '1995-04-08'),
('Arda', 'Yalcin', '10000000021', '05321000021', 'arda.yalcin@ornek.com', '1998-01-22'),
('Nazli', 'Acar', '10000000022', '05321000022', 'nazli.acar@ornek.com', '1991-12-06'),
('Serkan', 'Taskin', '10000000023', '05321000023', 'serkan.taskin@ornek.com', '1983-06-14'),
('Pinar', 'Dogan', '10000000024', '05321000024', 'pinar.dogan@ornek.com', '1989-02-27'),
('Volkan', 'Ucar', '10000000025', '05321000025', 'volkan.ucar@ornek.com', '1987-10-19'),
('Cansu', 'Akin', '10000000026', '05321000026', 'cansu.akin@ornek.com', '1994-08-11'),
('Hakan', 'Yavuz', '10000000027', '05321000027', 'hakan.yavuz@ornek.com', '1982-05-03'),
('Tugba', 'Tekin', '10000000028', '05321000028', 'tugba.tekin@ornek.com', '1990-07-29'),
('Sinan', 'Cakir', '10000000029', '05321000029', 'sinan.cakir@ornek.com', '1986-11-12'),
('Gizem', 'Erdem', '10000000030', '05321000030', 'gizem.erdem@ornek.com', '1996-03-04'),
('Umut', 'Sen', '10000000031', '05321000031', 'umut.sen@ornek.com', '1993-09-25'),
('Leyla', 'Bozkurt', '10000000032', '05321000032', 'leyla.bozkurt@ornek.com', '1985-01-17'),
('Murat', 'Yildirim', '10000000033', '05321000033', 'murat.yildirim@ornek.com', '1981-04-23'),
('Asli', 'Guler', '10000000034', '05321000034', 'asli.guler@ornek.com', '1992-10-08'),
('Berk', 'Tuncer', '10000000035', '05321000035', 'berk.tuncer@ornek.com', '1997-06-15'),
('Simge', 'Demirtas', '10000000036', '05321000036', 'simge.demirtas@ornek.com', '1994-12-01'),
('Yusuf', 'Altun', '10000000037', '05321000037', 'yusuf.altun@ornek.com', '1989-08-18'),
('Merve', 'Isik', '10000000038', '05321000038', 'merve.isik@ornek.com', '1995-02-09'),
('Furkan', 'Kaplan', '10000000039', '05321000039', 'furkan.kaplan@ornek.com', '1991-05-26'),
('Buse', 'Sahin', '10000000040', '05321000040', 'buse.sahin@ornek.com', '1998-09-14'),
('Erkan', 'Akgun', '10000000041', '05321000041', 'erkan.akgun@ornek.com', '1980-07-02'),
('Nihan', 'Caliskan', '10000000042', '05321000042', 'nihan.caliskan@ornek.com', '1993-11-19'),
('Alper', 'Karaca', '10000000043', '05321000043', 'alper.karaca@ornek.com', '1987-03-31'),
('Sinem', 'Orhan', '10000000044', '05321000044', 'sinem.orhan@ornek.com', '1996-08-22'),
('Tarik', 'Durmaz', '10000000045', '05321000045', 'tarik.durmaz@ornek.com', '1984-12-10'),
('Zehra', 'Peker', '10000000046', '05321000046', 'zehra.peker@ornek.com', '1990-04-16'),
('Ilker', 'Balci', '10000000047', '05321000047', 'ilker.balci@ornek.com', '1988-06-28'),
('Hande', 'Ozgur', '10000000048', '05321000048', 'hande.ozgur@ornek.com', '1994-10-05'),
('Baris', 'Mutlu', '10000000049', '05321000049', 'baris.mutlu@ornek.com', '1992-01-11'),
('Sibel', 'Kaya', '10000000050', '05321000050', 'sibel.kaya@ornek.com', '1986-07-07');

-- 7. Rezervasyon, Konaklama, Ek Hizmet ve Odemeleri ureten gecici prosedur
DELIMITER $$

CREATE PROCEDURE sp_seed_rezervasyon()
BEGIN
    DECLARE v_oda_id INT;
    DECLARE v_oda_tipi_id INT;
    DECLARE v_kapasite INT;
    DECLARE v_oda_index INT DEFAULT 0;
    DECLARE v_giris DATE;
    DECLARE v_cikis DATE;
    DECLARE v_bitis_sinir DATE;
    DECLARE v_gece INT;
    DECLARE v_bosluk INT;
    DECLARE v_misafir_id INT;
    DECLARE v_kisi INT;
    DECLARE v_personel_id INT;
    DECLARE v_rez_id INT;
    DECLARE v_kon_id INT;
    DECLARE v_oda_tutari DECIMAL(10, 2);
    DECLARE v_hizmet_tutari DECIMAL(10, 2);
    DECLARE v_hizmet_id INT;
    DECLARE v_hizmet_fiyat DECIMAL(10, 2);
    DECLARE v_hizmet_sayisi INT;
    DECLARE v_hi INT;
    DECLARE v_adet INT;
    DECLARE v_durum VARCHAR(20);
    DECLARE v_sayac INT DEFAULT 0;
    DECLARE v_done INT DEFAULT 0;

    DECLARE cur_oda CURSOR FOR
        SELECT o.id, o.oda_tipi_id, ot.kapasite
        FROM oda o
        JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
        WHERE o.durum <> 'bakimda'
        ORDER BY o.id;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    SET v_bitis_sinir = DATE_ADD(CURDATE(), INTERVAL 60 DAY);

    OPEN cur_oda;

    oda_loop: LOOP
        FETCH cur_oda INTO v_oda_id, v_oda_tipi_id, v_kapasite;
        IF v_done = 1 THEN
            LEAVE oda_loop;
        END IF;

        SET v_oda_index = v_oda_index + 1;
        SET v_giris = DATE_SUB(CURDATE(), INTERVAL (180 - (v_oda_index MOD 5)) DAY);

        tarih_loop: WHILE v_giris < v_bitis_sinir DO
            SET v_sayac = v_sayac + 1;
            SET v_gece = 1 + ((v_sayac * 3 + v_oda_index) MOD 4); -- 1..4 gece
            SET v_cikis = DATE_ADD(v_giris, INTERVAL v_gece DAY);

            -- Ilk 2 oda: bugun giris yapacak garantili rezervasyon icin bugun araligini ayir
            IF v_oda_index IN (1, 2) AND v_giris <= CURDATE() AND v_cikis > CURDATE() THEN
                LEAVE tarih_loop;
            END IF;
            IF v_oda_index IN (1, 2) AND v_giris > DATE_SUB(CURDATE(), INTERVAL 2 DAY) AND v_giris < CURDATE() THEN
                SET v_giris = DATE_ADD(CURDATE(), INTERVAL 4 DAY);
                ITERATE tarih_loop;
            END IF;

            -- 3. ve 4. oda: bugun cikis yapacak acik konaklama icin son 2 gunu ayir
            IF v_oda_index IN (3, 4) AND v_giris >= DATE_SUB(CURDATE(), INTERVAL 5 DAY) AND v_giris <= CURDATE() THEN
                LEAVE tarih_loop;
            END IF;

            SET v_misafir_id = 1 + ((v_sayac * 7 + v_oda_index * 3) MOD 50);
            SET v_kisi = 1 + (v_sayac MOD v_kapasite);
            SET v_personel_id = 2 + (v_sayac MOD 3); -- resepsiyon personeli (id 2,3,4)

            IF v_cikis < CURDATE() THEN
                -- Gecmis rezervasyonlarin yaklasik %10'u iptal, geri kalani tamamlandi
                IF (v_sayac MOD 10) = 0 THEN
                    INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
                    VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, v_kisi, 'iptal', DATE_SUB(v_giris, INTERVAL 10 DAY));
                ELSE
                    INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
                    VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, v_kisi, 'tamamlandi', DATE_SUB(v_giris, INTERVAL 7 DAY));
                    SET v_rez_id = LAST_INSERT_ID();

                    INSERT INTO konaklama (rezervasyon_id, gercek_giris, gercek_cikis, personel_id)
                    VALUES (
                        v_rez_id,
                        TIMESTAMP(v_giris, '14:00:00'),
                        TIMESTAMP(v_cikis, '11:00:00'),
                        v_personel_id
                    );
                    SET v_kon_id = LAST_INSERT_ID();

                    -- 1..2 adet ek hizmet
                    SET v_hizmet_tutari = 0.00;
                    SET v_hizmet_sayisi = (v_sayac MOD 3); -- 0, 1 veya 2
                    SET v_hi = 0;
                    WHILE v_hi < v_hizmet_sayisi DO
                        SET v_hizmet_id = 1 + ((v_sayac + v_hi * 2) MOD 6);
                        SET v_adet = 1 + (v_hi MOD 2);
                        SELECT birim_fiyat INTO v_hizmet_fiyat FROM ek_hizmet WHERE id = v_hizmet_id;

                        INSERT INTO konaklama_hizmeti (konaklama_id, ek_hizmet_id, adet, birim_fiyat, tarih)
                        VALUES (v_kon_id, v_hizmet_id, v_adet, v_hizmet_fiyat, TIMESTAMP(v_giris, '18:00:00'));

                        SET v_hizmet_tutari = v_hizmet_tutari + (v_adet * v_hizmet_fiyat);
                        SET v_hi = v_hi + 1;
                    END WHILE;

                    -- Tam tutarli odeme kaydi
                    SET v_oda_tutari = fn_rezervasyon_tutari(v_oda_id, v_giris, v_cikis);
                    INSERT INTO odeme (konaklama_id, tutar, odeme_turu, tarih)
                    VALUES (
                        v_kon_id,
                        v_oda_tutari + v_hizmet_tutari,
                        IF((v_sayac MOD 2) = 0, 'kart', 'nakit'),
                        TIMESTAMP(v_cikis, '11:05:00')
                    );
                END IF;
            ELSEIF v_giris < CURDATE() AND v_cikis > CURDATE() THEN
                -- Bugunu kapsayan aktif (acik) konaklama
                INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
                VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, v_kisi, 'onayli', DATE_SUB(v_giris, INTERVAL 5 DAY));
                SET v_rez_id = LAST_INSERT_ID();

                INSERT INTO konaklama (rezervasyon_id, gercek_giris, gercek_cikis, personel_id)
                VALUES (v_rez_id, TIMESTAMP(v_giris, '14:30:00'), NULL, v_personel_id);
                SET v_kon_id = LAST_INSERT_ID();

                SELECT birim_fiyat INTO v_hizmet_fiyat FROM ek_hizmet WHERE id = 1;
                INSERT INTO konaklama_hizmeti (konaklama_id, ek_hizmet_id, adet, birim_fiyat, tarih)
                VALUES (v_kon_id, 1, v_kisi, v_hizmet_fiyat, NOW());
            ELSEIF v_giris > CURDATE() THEN
                -- Gelecek rezervasyon
                SET v_durum = IF((v_sayac MOD 3) = 0, 'beklemede', 'onayli');
                INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
                VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, v_kisi, v_durum, NOW());
            END IF;

            SET v_bosluk = 5 + ((v_sayac * 5 + v_oda_index) MOD 7); -- 5..11 gun bosluk
            SET v_giris = DATE_ADD(v_cikis, INTERVAL v_bosluk DAY);
        END WHILE tarih_loop;
    END LOOP oda_loop;

    CLOSE cur_oda;

    -- Demo gunu icin garantili 2 GIRIS (oda 101 ve 102)
    INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
    VALUES
    (1, 1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 2, 'onayli', DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (2, 2, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 3 DAY), 1, 'beklemede', DATE_SUB(NOW(), INTERVAL 2 DAY));

    -- Demo gunu icin garantili 2 CIKIS (acik konaklama: oda 103 ve 104)
    INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
    VALUES (3, 3, DATE_SUB(CURDATE(), INTERVAL 2 DAY), CURDATE(), 2, 'onayli', DATE_SUB(NOW(), INTERVAL 8 DAY));
    SET v_rez_id = LAST_INSERT_ID();
    INSERT INTO konaklama (rezervasyon_id, gercek_giris, gercek_cikis, personel_id)
    VALUES (v_rez_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '14:00:00'), NULL, 2);
    SET v_kon_id = LAST_INSERT_ID();
    INSERT INTO konaklama_hizmeti (konaklama_id, ek_hizmet_id, adet, birim_fiyat, tarih)
    VALUES (v_kon_id, 1, 2, 350.00, DATE_SUB(NOW(), INTERVAL 1 DAY));

    INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
    VALUES (4, 4, DATE_SUB(CURDATE(), INTERVAL 3 DAY), CURDATE(), 2, 'onayli', DATE_SUB(NOW(), INTERVAL 9 DAY));
    SET v_rez_id = LAST_INSERT_ID();
    INSERT INTO konaklama (rezervasyon_id, gercek_giris, gercek_cikis, personel_id)
    VALUES (v_rez_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '15:00:00'), NULL, 3);
    SET v_kon_id = LAST_INSERT_ID();
    INSERT INTO konaklama_hizmeti (konaklama_id, ek_hizmet_id, adet, birim_fiyat, tarih)
    VALUES (v_kon_id, 2, 1, 900.00, DATE_SUB(NOW(), INTERVAL 1 DAY));
END$$

DELIMITER ;

CALL sp_seed_rezervasyon();
DROP PROCEDURE sp_seed_rezervasyon;

-- 8. Oda durumlarini tutarli hale getir
UPDATE oda SET durum = 'bos' WHERE durum <> 'bakimda';

UPDATE oda o
JOIN rezervasyon r ON r.oda_id = o.id
JOIN konaklama k ON k.rezervasyon_id = r.id
SET o.durum = 'dolu'
WHERE k.gercek_cikis IS NULL;

-- 9. Ornek temizlik kayitlari
INSERT INTO temizlik_kaydi (oda_id, personel_id, tarih, durum)
SELECT
    o.id,
    5 + (o.id MOD 4), -- kat gorevlileri (id 5,6,7,8)
    DATE_SUB(NOW(), INTERVAL (1 + (o.id MOD 5)) DAY),
    'tamamlandi'
FROM oda o
WHERE o.durum <> 'bakimda';

-- 10. Ozet kontrol
SELECT
    (SELECT COUNT(*) FROM oda) AS oda_sayisi,
    (SELECT COUNT(*) FROM misafir) AS misafir_sayisi,
    (SELECT COUNT(*) FROM rezervasyon) AS rezervasyon_sayisi,
    (SELECT COUNT(*) FROM konaklama) AS konaklama_sayisi,
    (SELECT COUNT(*) FROM konaklama WHERE gercek_cikis IS NULL) AS aktif_konaklama,
    (SELECT COUNT(*) FROM odeme) AS odeme_sayisi,
    (SELECT COUNT(*) FROM islem_log) AS log_sayisi;
