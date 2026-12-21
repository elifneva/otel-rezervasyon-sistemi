package com.otel.rezervasyon.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "oda")
public class Oda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "oda_no", nullable = false, unique = true, length = 10)
    private String odaNo;

    @Column(nullable = false)
    private Integer kat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_tipi_id", nullable = false)
    private OdaTipi odaTipi;

    @Column(nullable = false, length = 20)
    private String durum = "bos";

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getOdaNo() { return odaNo; }
    public void setOdaNo(String odaNo) { this.odaNo = odaNo; }

    public Integer getKat() { return kat; }
    public void setKat(Integer kat) { this.kat = kat; }

    public OdaTipi getOdaTipi() { return odaTipi; }
    public void setOdaTipi(OdaTipi odaTipi) { this.odaTipi = odaTipi; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
}
