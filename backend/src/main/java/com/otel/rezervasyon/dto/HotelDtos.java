package com.otel.rezervasyon.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class HotelDtos {
    private HotelDtos() {}

    public record BosOdaDto(
        Integer odaId,
        String odaNo,
        Integer kat,
        Integer odaTipiId,
        String odaTipi,
        Integer kapasite,
        Long geceSayisi,
        BigDecimal toplamFiyat
    ) {}

    public record FiyatDto(
        Integer odaId,
        LocalDate giris,
        LocalDate cikis,
        BigDecimal toplamFiyat
    ) {}

    public record RezervasyonRequest(
        @NotNull(message = "Oda secilmelidir") Integer odaId,
        @NotNull(message = "Giris tarihi bos olamaz") LocalDate giris,
        @NotNull(message = "Cikis tarihi bos olamaz") LocalDate cikis,
        @NotNull(message = "Kisi sayisi bos olamaz") @Min(1) Integer kisiSayisi
    ) {}

    public record RezervasyonDto(
        Integer id,
        Integer misafirId,
        String misafirAdSoyad,
        Integer odaId,
        String odaNo,
        String odaTipi,
        LocalDate girisTarihi,
        LocalDate cikisTarihi,
        Integer kisiSayisi,
        String durum,
        BigDecimal toplamFiyat,
        LocalDateTime olusturmaTarihi
    ) {}

    public record KonaklamaDto(
        Integer id,
        Integer rezervasyonId,
        String misafirAdSoyad,
        String odaNo,
        String odaTipi,
        LocalDate girisTarihi,
        LocalDate cikisTarihi,
        LocalDateTime gercekGiris,
        LocalDateTime gercekCikis,
        String personelAdSoyad
    ) {}

    public record HizmetEkleRequest(
        @NotNull(message = "Ek hizmet secilmelidir") Integer ekHizmetId,
        @NotNull(message = "Adet bos olamaz") @Min(1) Integer adet
    ) {}

    public record KonaklamaTutariDto(
        Integer konaklamaId,
        Long geceSayisi,
        BigDecimal odaTutari,
        BigDecimal hizmetTutari,
        BigDecimal genelToplam,
        BigDecimal odenen,
        BigDecimal kalan
    ) {}

    public record CheckoutRequest(
        @NotBlank(message = "Odeme turu secilmelidir")
        @Pattern(regexp = "nakit|kart", message = "Odeme turu 'nakit' veya 'kart' olmalidir")
        String odemeTuru,
        @NotNull(message = "Tutar bos olamaz")
        @DecimalMin(value = "0.01", message = "Tutar sifirdan buyuk olmalidir")
        BigDecimal tutar
    ) {}

    public record BugunGirisCikisDto(
        String hareketTuru,
        Integer rezervasyonId,
        Integer konaklamaId,
        String misafirAdSoyad,
        String telefon,
        String odaNo,
        LocalDate girisTarihi,
        LocalDate cikisTarihi,
        Integer kisiSayisi
    ) {}

    public record OdaDurumViewDto(
        Integer odaId,
        String odaNo,
        Integer kat,
        String odaTipi,
        String durum,
        LocalDateTime sonTemizlikTarihi,
        String aktifMisafir
    ) {}

    public record AylikRaporSatirDto(
        String odaTipi,
        Long toplamOda,
        Long satilanGece,
        Long kapasiteGece,
        BigDecimal dolulukOrani,
        BigDecimal gelir
    ) {}

    public record IslemLogDto(
        Integer id,
        String tabloAdi,
        String islemTuru,
        Integer kayitId,
        String detay,
        LocalDateTime islemZamani
    ) {}
}
