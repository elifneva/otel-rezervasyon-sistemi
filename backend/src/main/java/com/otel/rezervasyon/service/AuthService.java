package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.AuthDtos.*;
import com.otel.rezervasyon.entity.Kullanici;
import com.otel.rezervasyon.entity.Misafir;
import com.otel.rezervasyon.exception.ApiException;
import com.otel.rezervasyon.repository.KullaniciRepository;
import com.otel.rezervasyon.repository.MisafirRepository;
import com.otel.rezervasyon.security.JwtUtil;
import com.otel.rezervasyon.security.KullaniciPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil,
                       KullaniciRepository kullaniciRepository,
                       MisafirRepository misafirRepository,
                       PasswordEncoder passwordEncoder,
                       EmailService emailService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.kullaniciRepository = kullaniciRepository;
        this.misafirRepository = misafirRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public AuthResponse login(LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.kullaniciAdi(), req.sifre())
        );
        KullaniciPrincipal principal = (KullaniciPrincipal) auth.getPrincipal();
        String token = jwtUtil.tokenUret(principal);
        return new AuthResponse(token, principal.getRol(), principal.getAdSoyad(), principal.getUsername());
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (kullaniciRepository.existsByKullaniciAdiIgnoreCase(req.kullaniciAdi())) {
            throw new ApiException(HttpStatus.CONFLICT, "Bu kullanici adi zaten kullaniliyor");
        }
        if (misafirRepository.existsByEpostaIgnoreCase(req.eposta())) {
            throw new ApiException(HttpStatus.CONFLICT, "Bu e-posta adresi zaten kayitli");
        }
        if (misafirRepository.existsByKimlikNo(req.kimlikNo())) {
            throw new ApiException(HttpStatus.CONFLICT, "Bu kimlik/pasaport numarasi zaten kayitli");
        }

        Misafir misafir = new Misafir();
        misafir.setAd(req.ad().trim());
        misafir.setSoyad(req.soyad().trim());
        misafir.setKimlikNo(req.kimlikNo().trim());
        misafir.setTelefon(req.telefon().trim());
        misafir.setEposta(req.eposta().trim().toLowerCase());
        misafir.setDogumTarihi(req.dogumTarihi());
        misafir = misafirRepository.save(misafir);

        Kullanici kullanici = new Kullanici();
        kullanici.setKullaniciAdi(req.kullaniciAdi().trim());
        kullanici.setSifreHash(passwordEncoder.encode(req.sifre()));
        kullanici.setRol("MISAFIR");
        kullanici.setMisafir(misafir);
        kullanici.setAktif(true);
        kullanici = kullaniciRepository.save(kullanici);

        String adSoyad = misafir.getAd() + " " + misafir.getSoyad();
        emailService.hosgeldinMailiGonder(misafir.getEposta(), adSoyad, kullanici.getKullaniciAdi());
        KullaniciPrincipal principal = new KullaniciPrincipal(
                kullanici.getId(), kullanici.getKullaniciAdi(), kullanici.getSifreHash(),
                "MISAFIR", adSoyad, misafir.getId(), null, true
        );
        String token = jwtUtil.tokenUret(principal);
        return new AuthResponse(token, "MISAFIR", adSoyad, kullanici.getKullaniciAdi());
    }
}
