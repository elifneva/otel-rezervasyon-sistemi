package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
        @NotBlank(message = "Kullanici adi bos olamaz") String kullaniciAdi,
        @NotBlank(message = "Sifre bos olamaz") String sifre
    ) {}

    public record RegisterRequest(
        @NotBlank(message = "Kullanici adi bos olamaz") @Size(min = 3, max = 50) String kullaniciAdi,
        @NotBlank(message = "Sifre bos olamaz") @Size(min = 6, max = 100) String sifre,
        @NotBlank(message = "Ad bos olamaz") @Size(max = 60) String ad,
        @NotBlank(message = "Soyad bos olamaz") @Size(max = 60) String soyad,
        @NotBlank(message = "Kimlik/pasaport no bos olamaz") @Size(max = 20) String kimlikNo,
        @NotBlank(message = "Telefon bos olamaz") @Size(max = 20) String telefon,
        @NotBlank(message = "E-posta bos olamaz") @Email(message = "Gecerli bir e-posta giriniz") String eposta,
        LocalDate dogumTarihi
    ) {}

    public record AuthResponse(
        String token,
        String rol,
        String adSoyad,
        String kullaniciAdi
    ) {}
}
