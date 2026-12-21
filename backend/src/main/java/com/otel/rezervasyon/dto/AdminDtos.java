package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class AdminDtos {
    private AdminDtos() {}

    public record OdaTipiRequest(
        @NotBlank(message = "Ad bos olamaz") @Size(max = 50) String ad,
        @NotNull @Min(1) Integer kapasite,
        @Size(max = 255) String aciklama,
        @NotNull @DecimalMin("0.00") BigDecimal temelFiyat
    ) {}

    public record OdaTipiDto(
        Integer id,
        String ad,
        Integer kapasite,
        String aciklama,
        BigDecimal temelFiyat
    ) {}

    public record OdaRequest(
        @NotBlank(message = "Oda no bos olamaz") @Size(max = 10) String odaNo,
        @NotNull Integer kat,
        @NotNull Integer odaTipiId,
        @NotBlank @Pattern(regexp = "bos|dolu|temizlikte|bakimda", message = "Gecersiz oda durumu") String durum
    ) {}

    public record OdaDto(
        Integer id,
        String odaNo,
        Integer kat,
        Integer odaTipiId,
        String odaTipiAd,
        Integer kapasite,
        String durum
    ) {}

    public record SezonFiyatiRequest(
        @NotNull Integer odaTipiId,
        @NotNull LocalDate baslangicTarihi,
        @NotNull LocalDate bitisTarihi,
        @NotNull @DecimalMin("0.00") BigDecimal gecelikFiyat
    ) {}

    public record SezonFiyatiDto(
        Integer id,
        Integer odaTipiId,
        String odaTipiAd,
        LocalDate baslangicTarihi,
        LocalDate bitisTarihi,
        BigDecimal gecelikFiyat
    ) {}

    public record EkHizmetRequest(
        @NotBlank @Size(max = 80) String ad,
        @NotNull @DecimalMin("0.00") BigDecimal birimFiyat
    ) {}

    public record EkHizmetDto(
        Integer id,
        String ad,
        BigDecimal birimFiyat
    ) {}

    public record PersonelRequest(
        @NotBlank @Size(max = 60) String ad,
        @NotBlank @Size(max = 60) String soyad,
        @NotBlank @Pattern(regexp = "resepsiyon|kat_gorevlisi|yonetici", message = "Gecersiz gorev") String gorev,
        @NotNull LocalDate iseGirisTarihi
    ) {}

    public record PersonelDto(
        Integer id,
        String ad,
        String soyad,
        String gorev,
        LocalDate iseGirisTarihi
    ) {}
}
