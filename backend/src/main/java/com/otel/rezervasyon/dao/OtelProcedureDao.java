package com.otel.rezervasyon.dao;

import com.otel.rezervasyon.dto.HotelDtos.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public class OtelProcedureDao {

    private final JdbcTemplate jdbcTemplate;

    public OtelProcedureDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BigDecimal hesaplaRezervasyonTutari(Integer odaId, LocalDate giris, LocalDate cikis) {
        BigDecimal tutar = jdbcTemplate.queryForObject(
                "SELECT fn_rezervasyon_tutari(?, ?, ?)",
                BigDecimal.class,
                odaId, Date.valueOf(giris), Date.valueOf(cikis)
        );
        return tutar != null ? tutar : BigDecimal.ZERO;
    }

    public List<BosOdaDto> bosOdalar(LocalDate giris, LocalDate cikis, Integer odaTipiId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "CALL sp_bos_odalar(?, ?, ?)",
                Date.valueOf(giris), Date.valueOf(cikis), odaTipiId
        );
        return rows.stream().map(r -> new BosOdaDto(
                toInt(r.get("oda_id")),
                (String) r.get("oda_no"),
                toInt(r.get("kat")),
                toInt(r.get("oda_tipi_id")),
                (String) r.get("oda_tipi"),
                toInt(r.get("kapasite")),
                toLong(r.get("gece_sayisi")),
                toBigDecimal(r.get("toplam_fiyat"))
        )).toList();
    }

    public KonaklamaTutariDto konaklamaTutari(Integer konaklamaId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "CALL sp_konaklama_tutari(?)",
                konaklamaId
        );
        Map<String, Object> r = rows.get(0);
        return new KonaklamaTutariDto(
                toInt(r.get("konaklama_id")),
                toLong(r.get("gece_sayisi")),
                toBigDecimal(r.get("oda_tutari")),
                toBigDecimal(r.get("hizmet_tutari")),
                toBigDecimal(r.get("genel_toplam")),
                toBigDecimal(r.get("odenen")),
                toBigDecimal(r.get("kalan"))
        );
    }

    public List<AylikRaporSatirDto> aylikRapor(int yil, int ay) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "CALL sp_aylik_rapor(?, ?)",
                yil, ay
        );
        return rows.stream().map(r -> new AylikRaporSatirDto(
                (String) r.get("oda_tipi"),
                toLong(r.get("toplam_oda")),
                toLong(r.get("satilan_gece")),
                toLong(r.get("kapasite_gece")),
                toBigDecimal(r.get("doluluk_orani")),
                toBigDecimal(r.get("gelir"))
        )).toList();
    }

    public void checkIn(Integer rezervasyonId, Integer personelId) {
        jdbcTemplate.update("CALL sp_check_in(?, ?)", rezervasyonId, personelId);
    }

    public void checkOut(Integer konaklamaId, String odemeTuru, BigDecimal tutar) {
        jdbcTemplate.update("CALL sp_check_out(?, ?, ?)", konaklamaId, odemeTuru, tutar);
    }

    public List<BugunGirisCikisDto> bugunGirisCikis() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM vw_bugun_giris_cikis");
        return rows.stream().map(r -> new BugunGirisCikisDto(
                (String) r.get("hareket_turu"),
                toInt(r.get("rezervasyon_id")),
                toInt(r.get("konaklama_id")),
                (String) r.get("misafir_ad_soyad"),
                (String) r.get("telefon"),
                (String) r.get("oda_no"),
                toLocalDate(r.get("giris_tarihi")),
                toLocalDate(r.get("cikis_tarihi")),
                toInt(r.get("kisi_sayisi"))
        )).toList();
    }

    public List<OdaDurumViewDto> odaDurumu() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM vw_oda_durumu");
        return rows.stream().map(r -> new OdaDurumViewDto(
                toInt(r.get("oda_id")),
                (String) r.get("oda_no"),
                toInt(r.get("kat")),
                (String) r.get("oda_tipi"),
                (String) r.get("durum"),
                toLocalDateTime(r.get("son_temizlik_tarihi")),
                (String) r.get("aktif_misafir")
        )).toList();
    }

    private Integer toInt(Object val) {
        if (val == null) return null;
        return ((Number) val).intValue();
    }

    private Long toLong(Object val) {
        if (val == null) return 0L;
        return ((Number) val).longValue();
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal bd) return bd;
        return BigDecimal.valueOf(((Number) val).doubleValue());
    }

    private LocalDate toLocalDate(Object val) {
        if (val == null) return null;
        if (val instanceof Date d) return d.toLocalDate();
        if (val instanceof LocalDate ld) return ld;
        return LocalDate.parse(val.toString());
    }

    private LocalDateTime toLocalDateTime(Object val) {
        if (val == null) return null;
        if (val instanceof Timestamp ts) return ts.toLocalDateTime();
        if (val instanceof LocalDateTime ldt) return ldt;
        return LocalDateTime.parse(val.toString());
    }
}
