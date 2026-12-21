-- Tum veritabani betiklerini sirasiyla calistirmak icin yardimci betik.
-- Kullanim (database klasoru icindeyken):
--   mysql -u root -p --default-character-set=utf8mb4 < 00_hepsi.sql
-- Veya MySQL CLI icinde:
--   SOURCE 00_hepsi.sql;

SOURCE 01_schema.sql;
SOURCE 02_triggers.sql;
SOURCE 03_procedures.sql;
SOURCE 04_views.sql;
SOURCE 05_indexes.sql;
SOURCE 06_seed_data.sql;
