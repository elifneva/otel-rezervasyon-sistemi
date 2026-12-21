package com.otel.rezervasyon.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "temizlik_kaydi")
public class TemizlikKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_id", nullable = false)
    private Oda oda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "personel_id", nullable = false)
    private Personel personel;

    @Column(nullable = false)
    private LocalDateTime tarih = LocalDateTime.now();

    @Column(nullable = false, length = 20)
    private String durum;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Oda getOda() { return oda; }
    public void setOda(Oda oda) { this.oda = oda; }

    public Personel getPersonel() { return personel; }
    public void setPersonel(Personel personel) { this.personel = personel; }

    public LocalDateTime getTarih() { return tarih; }
    public void setTarih(LocalDateTime tarih) { this.tarih = tarih; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
}
