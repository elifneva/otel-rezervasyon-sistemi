package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.AdminDtos.*;
import com.otel.rezervasyon.entity.*;
import com.otel.rezervasyon.exception.ApiException;
import com.otel.rezervasyon.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final OdaTipiRepository odaTipiRepository;
    private final OdaRepository odaRepository;
    private final SezonFiyatiRepository sezonFiyatiRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final PersonelRepository personelRepository;

    public AdminService(OdaTipiRepository odaTipiRepository,
                        OdaRepository odaRepository,
                        SezonFiyatiRepository sezonFiyatiRepository,
                        EkHizmetRepository ekHizmetRepository,
                        PersonelRepository personelRepository) {
        this.odaTipiRepository = odaTipiRepository;
        this.odaRepository = odaRepository;
        this.sezonFiyatiRepository = sezonFiyatiRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.personelRepository = personelRepository;
    }

    // --- Oda Tipi ---
    public List<OdaTipiDto> odaTipleriListele() {
        return odaTipiRepository.findAll().stream().map(this::toDto).toList();
    }

    public OdaTipiDto odaTipiGetir(Integer id) {
        return toDto(bulOdaTipi(id));
    }

    @Transactional
    public OdaTipiDto odaTipiEkle(OdaTipiRequest req) {
        OdaTipi ot = new OdaTipi();
        ot.setAd(req.ad().trim());
        ot.setKapasite(req.kapasite());
        ot.setAciklama(req.aciklama());
        ot.setTemelFiyat(req.temelFiyat());
        return toDto(odaTipiRepository.save(ot));
    }

    @Transactional
    public OdaTipiDto odaTipiGuncelle(Integer id, OdaTipiRequest req) {
        OdaTipi ot = bulOdaTipi(id);
        ot.setAd(req.ad().trim());
        ot.setKapasite(req.kapasite());
        ot.setAciklama(req.aciklama());
        ot.setTemelFiyat(req.temelFiyat());
        return toDto(odaTipiRepository.save(ot));
    }

    @Transactional
    public void odaTipiSil(Integer id) {
        OdaTipi ot = bulOdaTipi(id);
        odaTipiRepository.delete(ot);
        odaTipiRepository.flush();
    }

    // --- Oda ---
    @Transactional(readOnly = true)
    public List<OdaDto> odalarListele() {
        return odaRepository.findAllWithTip().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public OdaDto odaGetir(Integer id) {
        return toDto(bulOda(id));
    }

    @Transactional
    public OdaDto odaEkle(OdaRequest req) {
        Oda o = new Oda();
        o.setOdaNo(req.odaNo().trim());
        o.setKat(req.kat());
        o.setOdaTipi(bulOdaTipi(req.odaTipiId()));
        o.setDurum(req.durum());
        return toDto(odaRepository.save(o));
    }

    @Transactional
    public OdaDto odaGuncelle(Integer id, OdaRequest req) {
        Oda o = bulOda(id);
        o.setOdaNo(req.odaNo().trim());
        o.setKat(req.kat());
        o.setOdaTipi(bulOdaTipi(req.odaTipiId()));
        o.setDurum(req.durum());
        return toDto(odaRepository.save(o));
    }

    @Transactional
    public void odaSil(Integer id) {
        Oda o = bulOda(id);
        odaRepository.delete(o);
        odaRepository.flush();
    }

    // --- Sezon Fiyati ---
    @Transactional(readOnly = true)
    public List<SezonFiyatiDto> sezonFiyatlariListele() {
        return sezonFiyatiRepository.findAllWithTip().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SezonFiyatiDto sezonFiyatiGetir(Integer id) {
        return toDto(bulSezon(id));
    }

    @Transactional
    public SezonFiyatiDto sezonFiyatiEkle(SezonFiyatiRequest req) {
        if (req.bitisTarihi().isBefore(req.baslangicTarihi())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Bitis tarihi baslangic tarihinden once olamaz");
        }
        SezonFiyati sf = new SezonFiyati();
        sf.setOdaTipi(bulOdaTipi(req.odaTipiId()));
        sf.setBaslangicTarihi(req.baslangicTarihi());
        sf.setBitisTarihi(req.bitisTarihi());
        sf.setGecelikFiyat(req.gecelikFiyat());
        return toDto(sezonFiyatiRepository.save(sf));
    }

    @Transactional
    public SezonFiyatiDto sezonFiyatiGuncelle(Integer id, SezonFiyatiRequest req) {
        if (req.bitisTarihi().isBefore(req.baslangicTarihi())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Bitis tarihi baslangic tarihinden once olamaz");
        }
        SezonFiyati sf = bulSezon(id);
        sf.setOdaTipi(bulOdaTipi(req.odaTipiId()));
        sf.setBaslangicTarihi(req.baslangicTarihi());
        sf.setBitisTarihi(req.bitisTarihi());
        sf.setGecelikFiyat(req.gecelikFiyat());
        return toDto(sezonFiyatiRepository.save(sf));
    }

    @Transactional
    public void sezonFiyatiSil(Integer id) {
        SezonFiyati sf = bulSezon(id);
        sezonFiyatiRepository.delete(sf);
        sezonFiyatiRepository.flush();
    }

    // --- Ek Hizmet ---
    public List<EkHizmetDto> ekHizmetlerListele() {
        return ekHizmetRepository.findAll().stream().map(this::toDto).toList();
    }

    public EkHizmetDto ekHizmetGetir(Integer id) {
        return toDto(bulEkHizmet(id));
    }

    @Transactional
    public EkHizmetDto ekHizmetEkle(EkHizmetRequest req) {
        EkHizmet h = new EkHizmet();
        h.setAd(req.ad().trim());
        h.setBirimFiyat(req.birimFiyat());
        return toDto(ekHizmetRepository.save(h));
    }

    @Transactional
    public EkHizmetDto ekHizmetGuncelle(Integer id, EkHizmetRequest req) {
        EkHizmet h = bulEkHizmet(id);
        h.setAd(req.ad().trim());
        h.setBirimFiyat(req.birimFiyat());
        return toDto(ekHizmetRepository.save(h));
    }

    @Transactional
    public void ekHizmetSil(Integer id) {
        EkHizmet h = bulEkHizmet(id);
        ekHizmetRepository.delete(h);
        ekHizmetRepository.flush();
    }

    // --- Personel ---
    public List<PersonelDto> personelListele() {
        return personelRepository.findAll().stream().map(this::toDto).toList();
    }

    public PersonelDto personelGetir(Integer id) {
        return toDto(bulPersonel(id));
    }

    @Transactional
    public PersonelDto personelEkle(PersonelRequest req) {
        Personel p = new Personel();
        p.setAd(req.ad().trim());
        p.setSoyad(req.soyad().trim());
        p.setGorev(req.gorev());
        p.setIseGirisTarihi(req.iseGirisTarihi());
        return toDto(personelRepository.save(p));
    }

    @Transactional
    public PersonelDto personelGuncelle(Integer id, PersonelRequest req) {
        Personel p = bulPersonel(id);
        p.setAd(req.ad().trim());
        p.setSoyad(req.soyad().trim());
        p.setGorev(req.gorev());
        p.setIseGirisTarihi(req.iseGirisTarihi());
        return toDto(personelRepository.save(p));
    }

    @Transactional
    public void personelSil(Integer id) {
        Personel p = bulPersonel(id);
        personelRepository.delete(p);
        personelRepository.flush();
    }

    // --- Yardimci ---
    private OdaTipi bulOdaTipi(Integer id) {
        return odaTipiRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Oda tipi bulunamadi"));
    }

    private Oda bulOda(Integer id) {
        return odaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Oda bulunamadi"));
    }

    private SezonFiyati bulSezon(Integer id) {
        return sezonFiyatiRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sezon fiyati bulunamadi"));
    }

    private EkHizmet bulEkHizmet(Integer id) {
        return ekHizmetRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ek hizmet bulunamadi"));
    }

    private Personel bulPersonel(Integer id) {
        return personelRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Personel bulunamadi"));
    }

    private OdaTipiDto toDto(OdaTipi ot) {
        return new OdaTipiDto(ot.getId(), ot.getAd(), ot.getKapasite(), ot.getAciklama(), ot.getTemelFiyat());
    }

    private OdaDto toDto(Oda o) {
        return new OdaDto(o.getId(), o.getOdaNo(), o.getKat(),
                o.getOdaTipi().getId(), o.getOdaTipi().getAd(), o.getOdaTipi().getKapasite(), o.getDurum());
    }

    private SezonFiyatiDto toDto(SezonFiyati sf) {
        return new SezonFiyatiDto(sf.getId(), sf.getOdaTipi().getId(), sf.getOdaTipi().getAd(),
                sf.getBaslangicTarihi(), sf.getBitisTarihi(), sf.getGecelikFiyat());
    }

    private EkHizmetDto toDto(EkHizmet h) {
        return new EkHizmetDto(h.getId(), h.getAd(), h.getBirimFiyat());
    }

    private PersonelDto toDto(Personel p) {
        return new PersonelDto(p.getId(), p.getAd(), p.getSoyad(), p.getGorev(), p.getIseGirisTarihi());
    }
}
