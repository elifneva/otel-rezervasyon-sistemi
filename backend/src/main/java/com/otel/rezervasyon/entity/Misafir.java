package com.otel.rezervasyon.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "misafir")
public class Misafir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 60)
    private String ad;

    @Column(nullable = false, length = 60)
    private String soyad;

    @Column(name = "kimlik_no", nullable = false, unique = true, length = 20)
    private String kimlikNo;

    @Column(nullable = false, length = 20)
    private String telefon;

    @Column(nullable = false, unique = true, length = 100)
    private String eposta;

    @Column(name = "dogum_tarihi")
    private LocalDate dogumTarihi;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getKimlikNo() { return kimlikNo; }
    public void setKimlikNo(String kimlikNo) { this.kimlikNo = kimlikNo; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEposta() { return eposta; }
    public void setEposta(String eposta) { this.eposta = eposta; }

    public LocalDate getDogumTarihi() { return dogumTarihi; }
    public void setDogumTarihi(LocalDate dogumTarihi) { this.dogumTarihi = dogumTarihi; }
}
