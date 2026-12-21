package com.otel.rezervasyon.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "islem_log")
public class IslemLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tablo_adi", nullable = false, length = 50)
    private String tabloAdi;

    @Column(name = "islem_turu", nullable = false, length = 10)
    private String islemTuru;

    @Column(name = "kayit_id")
    private Integer kayitId;

    @Column(columnDefinition = "TEXT")
    private String detay;

    @Column(name = "islem_zamani", nullable = false, insertable = false, updatable = false)
    private LocalDateTime islemZamani;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTabloAdi() { return tabloAdi; }
    public void setTabloAdi(String tabloAdi) { this.tabloAdi = tabloAdi; }

    public String getIslemTuru() { return islemTuru; }
    public void setIslemTuru(String islemTuru) { this.islemTuru = islemTuru; }

    public Integer getKayitId() { return kayitId; }
    public void setKayitId(Integer kayitId) { this.kayitId = kayitId; }

    public String getDetay() { return detay; }
    public void setDetay(String detay) { this.detay = detay; }

    public LocalDateTime getIslemZamani() { return islemZamani; }
    public void setIslemZamani(LocalDateTime islemZamani) { this.islemZamani = islemZamani; }
}
