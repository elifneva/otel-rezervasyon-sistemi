package com.otel.rezervasyon.security;

import com.otel.rezervasyon.entity.Kullanici;
import com.otel.rezervasyon.repository.KullaniciRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final KullaniciRepository kullaniciRepository;

    public UserDetailsServiceImpl(KullaniciRepository kullaniciRepository) {
        this.kullaniciRepository = kullaniciRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Kullanici k = kullaniciRepository.findByKullaniciAdiWithDetails(username)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanici bulunamadi: " + username));

        String adSoyad = k.getKullaniciAdi();
        if (k.getMisafir() != null) {
            adSoyad = k.getMisafir().getAd() + " " + k.getMisafir().getSoyad();
        } else if (k.getPersonel() != null) {
            adSoyad = k.getPersonel().getAd() + " " + k.getPersonel().getSoyad();
        }

        return new KullaniciPrincipal(
                k.getId(),
                k.getKullaniciAdi(),
                k.getSifreHash(),
                k.getRol(),
                adSoyad,
                k.getMisafir() != null ? k.getMisafir().getId() : null,
                k.getPersonel() != null ? k.getPersonel().getId() : null,
                Boolean.TRUE.equals(k.getAktif())
        );
    }
}
