package com.otel.rezervasyon.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "oda_tipi")
public class OdaTipi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String ad;

    @Column(nullable = false)
    private Integer kapasite;

    @Column(length = 255)
    private String aciklama;

    @Column(name = "temel_fiyat", nullable = false, precision = 10, scale = 2)
    private BigDecimal temelFiyat;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public Integer getKapasite() { return kapasite; }
    public void setKapasite(Integer kapasite) { this.kapasite = kapasite; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public BigDecimal getTemelFiyat() { return temelFiyat; }
    public void setTemelFiyat(BigDecimal temelFiyat) { this.temelFiyat = temelFiyat; }
}
