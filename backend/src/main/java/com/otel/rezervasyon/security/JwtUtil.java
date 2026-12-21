package com.otel.rezervasyon.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expirationMs;

    public JwtUtil(
            @Value("${jwt.secret}") String base64Secret,
            @Value("${jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.expirationMs = expirationMs;
    }

    public String tokenUret(KullaniciPrincipal principal) {
        Date simdi = new Date();
        Date bitis = new Date(simdi.getTime() + expirationMs);

        return Jwts.builder()
                .subject(principal.getUsername())
                .claim("rol", principal.getRol())
                .claim("adSoyad", principal.getAdSoyad())
                .issuedAt(simdi)
                .expiration(bitis)
                .signWith(key)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String kullaniciAdiAl(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean gecerliMi(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
