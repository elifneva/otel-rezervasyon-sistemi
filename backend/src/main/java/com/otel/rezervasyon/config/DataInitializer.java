package com.otel.rezervasyon.config;

import com.otel.rezervasyon.entity.Kullanici;
import com.otel.rezervasyon.entity.Misafir;
import com.otel.rezervasyon.entity.Personel;
import com.otel.rezervasyon.repository.KullaniciRepository;
import com.otel.rezervasyon.repository.MisafirRepository;
import com.otel.rezervasyon.repository.PersonelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final KullaniciRepository kullaniciRepository;
    private final PersonelRepository personelRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(KullaniciRepository kullaniciRepository,
                           PersonelRepository personelRepository,
                           MisafirRepository misafirRepository,
                           PasswordEncoder passwordEncoder) {
        this.kullaniciRepository = kullaniciRepository;
        this.personelRepository = personelRepository;
        this.misafirRepository = misafirRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        olusturPersonelKullanici("admin", "admin123", "YONETICI", "yonetici");
        olusturPersonelKullanici("resepsiyon", "resepsiyon123", "RESEPSIYON", "resepsiyon");
        olusturMisafirKullanici("misafir", "misafir123", 1);
    }

    private void olusturPersonelKullanici(String kullaniciAdi, String sifre, String rol, String gorev) {
        if (kullaniciRepository.existsByKullaniciAdiIgnoreCase(kullaniciAdi)) {
            return;
        }
        Personel personel = personelRepository.findFirstByGorevOrderByIdAsc(gorev).orElse(null);
        if (personel == null) {
            log.warn("{} kullanicisi icin '{}' gorevinde personel bulunamadi, atlandi.", kullaniciAdi, gorev);
            return;
        }
        Kullanici k = new Kullanici();
        k.setKullaniciAdi(kullaniciAdi);
        k.setSifreHash(passwordEncoder.encode(sifre));
        k.setRol(rol);
        k.setPersonel(personel);
        k.setAktif(true);
        kullaniciRepository.save(k);
        log.info("Demo kullanici olusturuldu: {} ({})", kullaniciAdi, rol);
    }

    private void olusturMisafirKullanici(String kullaniciAdi, String sifre, Integer misafirId) {
        if (kullaniciRepository.existsByKullaniciAdiIgnoreCase(kullaniciAdi)) {
            return;
        }
        Misafir misafir = misafirRepository.findById(misafirId).orElse(null);
        if (misafir == null) {
            log.warn("{} kullanicisi icin misafir id={} bulunamadi, atlandi.", kullaniciAdi, misafirId);
            return;
        }
        Kullanici k = new Kullanici();
        k.setKullaniciAdi(kullaniciAdi);
        k.setSifreHash(passwordEncoder.encode(sifre));
        k.setRol("MISAFIR");
        k.setMisafir(misafir);
        k.setAktif(true);
        kullaniciRepository.save(k);
        log.info("Demo kullanici olusturuldu: {} (MISAFIR)", kullaniciAdi);
    }
}
