package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dao.OtelProcedureDao;
import com.otel.rezervasyon.dto.HotelDtos.*;
import com.otel.rezervasyon.entity.Misafir;
import com.otel.rezervasyon.entity.Oda;
import com.otel.rezervasyon.entity.Rezervasyon;
import com.otel.rezervasyon.exception.ApiException;
import com.otel.rezervasyon.repository.MisafirRepository;
import com.otel.rezervasyon.repository.OdaRepository;
import com.otel.rezervasyon.repository.RezervasyonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class RezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final OdaRepository odaRepository;
    private final MisafirRepository misafirRepository;
    private final OtelProcedureDao procedureDao;
    private final EmailService emailService;

    public RezervasyonService(RezervasyonRepository rezervasyonRepository,
                              OdaRepository odaRepository,
                              MisafirRepository misafirRepository,
                              OtelProcedureDao procedureDao,
                              EmailService emailService) {
        this.rezervasyonRepository = rezervasyonRepository;
        this.odaRepository = odaRepository;
        this.misafirRepository = misafirRepository;
        this.procedureDao = procedureDao;
        this.emailService = emailService;
    }

    public List<BosOdaDto> bosOdalar(LocalDate giris, LocalDate cikis, Integer odaTipiId) {
        if (!cikis.isAfter(giris)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cikis tarihi giris tarihinden sonra olmalidir");
        }
        return procedureDao.bosOdalar(giris, cikis, odaTipiId);
    }

    public FiyatDto fiyatHesapla(Integer odaId, LocalDate giris, LocalDate cikis) {
        if (!cikis.isAfter(giris)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cikis tarihi giris tarihinden sonra olmalidir");
        }
        BigDecimal tutar = procedureDao.hesaplaRezervasyonTutari(odaId, giris, cikis);
        return new FiyatDto(odaId, giris, cikis, tutar);
    }

    @Transactional
    public RezervasyonDto olustur(Integer misafirId, RezervasyonRequest req) {
        if (misafirId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hesabiniza bagli misafir kaydi bulunamadi");
        }
        if (!req.cikis().isAfter(req.giris())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cikis tarihi giris tarihinden sonra olmalidir");
        }
        if (req.giris().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Gecmis bir tarihe rezervasyon yapilamaz");
        }

        Oda oda = odaRepository.findById(req.odaId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Oda bulunamadi"));

        if ("bakimda".equals(oda.getDurum())) {
            throw new ApiException(HttpStatus.CONFLICT, "Bu oda bakimdadir, rezerve edilemez");
        }
        if (req.kisiSayisi() > oda.getOdaTipi().getKapasite()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Kisi sayisi oda kapasitesini asiyor (maks: " + oda.getOdaTipi().getKapasite() + ")");
        }

        Misafir misafir = misafirRepository.findById(misafirId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Misafir bulunamadi"));

        // Cakisma kontrolu veritabani seviyesinde trg_rezervasyon_cakisma_ins tetikleyicisi ile yapilir.
        Rezervasyon rez = new Rezervasyon();
        rez.setMisafir(misafir);
        rez.setOda(oda);
        rez.setGirisTarihi(req.giris());
        rez.setCikisTarihi(req.cikis());
        rez.setKisiSayisi(req.kisiSayisi());
        rez.setDurum("beklemede");
        rez = rezervasyonRepository.saveAndFlush(rez);

        return toDto(rez);
    }

    @Transactional(readOnly = true)
    public List<RezervasyonDto> misafirRezervasyonlari(Integer misafirId) {
        if (misafirId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hesabiniza bagli misafir kaydi bulunamadi");
        }
        return rezervasyonRepository.findByMisafirIdWithDetails(misafirId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RezervasyonDto> tumRezervasyonlar(String durum) {
        String filtre = (durum == null || durum.isBlank()) ? null : durum.trim();
        return rezervasyonRepository.findAllByDurumWithDetails(filtre).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public RezervasyonDto iptalEt(Integer id, Integer misafirId) {
        Rezervasyon rez = rezervasyonRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadi"));

        if (!rez.getMisafir().getId().equals(misafirId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Yalnizca kendi rezervasyonunuzu iptal edebilirsiniz");
        }
        if (!"beklemede".equals(rez.getDurum()) && !"onayli".equals(rez.getDurum())) {
            throw new ApiException(HttpStatus.CONFLICT, "Bu durumdaki rezervasyon iptal edilemez");
        }
        if (!rez.getGirisTarihi().isAfter(LocalDate.now())) {
            throw new ApiException(HttpStatus.CONFLICT, "Giris tarihi gelmis veya gecmis rezervasyon iptal edilemez");
        }

        rez.setDurum("iptal");
        rez = rezervasyonRepository.saveAndFlush(rez);
        return toDto(rez);
    }

    @Transactional
    public RezervasyonDto onayla(Integer id) {
        Rezervasyon rez = rezervasyonRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadi"));
        if (!"beklemede".equals(rez.getDurum())) {
            throw new ApiException(HttpStatus.CONFLICT, "Yalnizca beklemedeki rezervasyonlar onaylanabilir");
        }
        rez.setDurum("onayli");
        rez = rezervasyonRepository.saveAndFlush(rez);
        RezervasyonDto dto = toDto(rez);
        emailService.rezervasyonOnayMailiGonder(
                rez.getMisafir().getEposta(),
                dto.misafirAdSoyad(),
                dto.id(),
                dto.odaNo(),
                dto.odaTipi(),
                dto.girisTarihi(),
                dto.cikisTarihi(),
                dto.toplamFiyat()
        );
        return dto;
    }

    private RezervasyonDto toDto(Rezervasyon r) {
        BigDecimal tutar = procedureDao.hesaplaRezervasyonTutari(
                r.getOda().getId(), r.getGirisTarihi(), r.getCikisTarihi());
        return new RezervasyonDto(
                r.getId(),
                r.getMisafir().getId(),
                r.getMisafir().getAd() + " " + r.getMisafir().getSoyad(),
                r.getOda().getId(),
                r.getOda().getOdaNo(),
                r.getOda().getOdaTipi().getAd(),
                r.getGirisTarihi(),
                r.getCikisTarihi(),
                r.getKisiSayisi(),
                r.getDurum(),
                tutar,
                r.getOlusturmaTarihi()
        );
    }
}
