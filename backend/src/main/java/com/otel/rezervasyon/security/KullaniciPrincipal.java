package com.otel.rezervasyon.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class KullaniciPrincipal implements UserDetails {

    private final Integer id;
    private final String kullaniciAdi;
    private final String sifreHash;
    private final String rol;
    private final String adSoyad;
    private final Integer misafirId;
    private final Integer personelId;
    private final boolean aktif;

    public KullaniciPrincipal(Integer id, String kullaniciAdi, String sifreHash, String rol,
                              String adSoyad, Integer misafirId, Integer personelId, boolean aktif) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.sifreHash = sifreHash;
        this.rol = rol;
        this.adSoyad = adSoyad;
        this.misafirId = misafirId;
        this.personelId = personelId;
        this.aktif = aktif;
    }

    public Integer getId() { return id; }
    public String getRol() { return rol; }
    public String getAdSoyad() { return adSoyad; }
    public Integer getMisafirId() { return misafirId; }
    public Integer getPersonelId() { return personelId; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() { return sifreHash; }

    @Override
    public String getUsername() { return kullaniciAdi; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return aktif; }
}
