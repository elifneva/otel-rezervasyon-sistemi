package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dao.OtelProcedureDao;
import com.otel.rezervasyon.dto.HotelDtos.*;
import com.otel.rezervasyon.entity.*;
import com.otel.rezervasyon.exception.ApiException;
import com.otel.rezervasyon.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KonaklamaService {

    private final KonaklamaRepository konaklamaRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final KonaklamaHizmetiRepository konaklamaHizmetiRepository;
    private final OdaRepository odaRepository;
    private final PersonelRepository personelRepository;
    private final TemizlikKaydiRepository temizlikKaydiRepository;
    private final OtelProcedureDao procedureDao;

    public KonaklamaService(KonaklamaRepository konaklamaRepository,
                            EkHizmetRepository ekHizmetRepository,
                            KonaklamaHizmetiRepository konaklamaHizmetiRepository,
                            OdaRepository odaRepository,
                            PersonelRepository personelRepository,
                            TemizlikKaydiRepository temizlikKaydiRepository,
                            OtelProcedureDao procedureDao) {
        this.konaklamaRepository = konaklamaRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.konaklamaHizmetiRepository = konaklamaHizmetiRepository;
        this.odaRepository = odaRepository;
        this.personelRepository = personelRepository;
        this.temizlikKaydiRepository = temizlikKaydiRepository;
        this.procedureDao = procedureDao;
    }

    public List<BugunGirisCikisDto> bugunGirisCikis() {
        return procedureDao.bugunGirisCikis();
    }

    public List<OdaDurumViewDto> odaDurumu() {
        return procedureDao.odaDurumu();
    }

    @Transactional(readOnly = true)
    public List<KonaklamaDto> aktifKonaklamalar() {
        return konaklamaRepository.findAktifWithDetails().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<KonaklamaDto> misafirGecmisKonaklamalari(Integer misafirId) {
        if (misafirId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hesabiniza bagli misafir kaydi bulunamadi");
        }
        return konaklamaRepository.findByMisafirIdWithDetails(misafirId).stream().map(this::toDto).toList();
    }

    public void checkIn(Integer rezervasyonId, Integer personelId) {
        if (personelId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hesabiniza bagli personel kaydi bulunamadi");
        }
        procedureDao.checkIn(rezervasyonId, personelId);
    }

    @Transactional
    public void hizmetEkle(Integer konaklamaId, HizmetEkleRequest req) {
        Konaklama konaklama = konaklamaRepository.findById(konaklamaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Konaklama bulunamadi"));
        if (konaklama.getGercekCikis() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Kapatilmis konaklamaya ek hizmet eklenemez");
        }
        EkHizmet hizmet = ekHizmetRepository.findById(req.ekHizmetId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ek hizmet bulunamadi"));

        KonaklamaHizmeti kh = new KonaklamaHizmeti();
        kh.setKonaklama(konaklama);
        kh.setEkHizmet(hizmet);
        kh.setAdet(req.adet());
        // Gecmis faturalarin korunmasi icin hizmetin o anki fiyati kopyalanir
        kh.setBirimFiyat(hizmet.getBirimFiyat());
        kh.setTarih(LocalDateTime.now());
        konaklamaHizmetiRepository.save(kh);
    }

    public KonaklamaTutariDto tutarHesapla(Integer konaklamaId) {
        return procedureDao.konaklamaTutari(konaklamaId);
    }

    @Transactional
    public void checkOut(Integer konaklamaId, CheckoutRequest req) {
        procedureDao.checkOut(konaklamaId, req.odemeTuru(), req.tutar());
    }

    @Transactional
    public void temizlikTamamla(Integer odaId, Integer personelId) {
        if (personelId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hesabiniza bagli personel kaydi bulunamadi");
        }
        Oda oda = odaRepository.findById(odaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Oda bulunamadi"));
        Personel personel = personelRepository.findById(personelId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Personel bulunamadi"));

        TemizlikKaydi kayit = new TemizlikKaydi();
        kayit.setOda(oda);
        kayit.setPersonel(personel);
        kayit.setTarih(LocalDateTime.now());
        kayit.setDurum("tamamlandi");
        temizlikKaydiRepository.save(kayit);

        if ("temizlikte".equals(oda.getDurum())) {
            oda.setDurum("bos");
            odaRepository.save(oda);
        }
    }

    private KonaklamaDto toDto(Konaklama k) {
        Rezervasyon r = k.getRezervasyon();
        return new KonaklamaDto(
                k.getId(),
                r.getId(),
                r.getMisafir().getAd() + " " + r.getMisafir().getSoyad(),
                r.getOda().getOdaNo(),
                r.getOda().getOdaTipi().getAd(),
                r.getGirisTarihi(),
                r.getCikisTarihi(),
                k.getGercekGiris(),
                k.getGercekCikis(),
                k.getPersonel().getAd() + " " + k.getPersonel().getSoyad()
        );
    }
}
