package com.otel.rezervasyon.controller;

import com.otel.rezervasyon.dto.HotelDtos.*;
import com.otel.rezervasyon.security.KullaniciPrincipal;
import com.otel.rezervasyon.service.KonaklamaService;
import com.otel.rezervasyon.service.RezervasyonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resepsiyon")
@PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
@Tag(name = "Resepsiyon Islemleri")
public class ResepsiyonController {

    private final KonaklamaService konaklamaService;
    private final RezervasyonService rezervasyonService;

    public ResepsiyonController(KonaklamaService konaklamaService, RezervasyonService rezervasyonService) {
        this.konaklamaService = konaklamaService;
        this.rezervasyonService = rezervasyonService;
    }

    @GetMapping("/bugun")
    @Operation(summary = "Bugun giris ve cikis yapacak misafirler (vw_bugun_giris_cikis)")
    public List<BugunGirisCikisDto> bugun() {
        return konaklamaService.bugunGirisCikis();
    }

    @GetMapping("/rezervasyonlar")
    @Operation(summary = "Rezervasyonlari durum filtresi ile listele")
    public List<RezervasyonDto> rezervasyonlar(@RequestParam(required = false) String durum) {
        return rezervasyonService.tumRezervasyonlar(durum);
    }

    @PutMapping("/rezervasyonlar/{id}/onayla")
    @Operation(summary = "Beklemedeki rezervasyonu onayla")
    public RezervasyonDto onayla(@PathVariable Integer id) {
        return rezervasyonService.onayla(id);
    }

    @PostMapping("/checkin/{rezervasyonId}")
    @Operation(summary = "Check-in yap (sp_check_in + trigger oda durumunu 'dolu' yapar)")
    public ResponseEntity<Map<String, String>> checkIn(
            @PathVariable Integer rezervasyonId,
            @AuthenticationPrincipal KullaniciPrincipal principal) {
        konaklamaService.checkIn(rezervasyonId, principal.getPersonelId());
        return ResponseEntity.ok(Map.of("mesaj", "Check-in basariyla tamamlandi"));
    }

    @GetMapping("/konaklamalar/aktif")
    @Operation(summary = "Aktif (acik) konaklamalari listele")
    public List<KonaklamaDto> aktifKonaklamalar() {
        return konaklamaService.aktifKonaklamalar();
    }

    @PostMapping("/konaklamalar/{id}/hizmetler")
    @Operation(summary = "Konaklamaya ek hizmet ekle")
    public ResponseEntity<Map<String, String>> hizmetEkle(
            @PathVariable Integer id,
            @Valid @RequestBody HizmetEkleRequest req) {
        konaklamaService.hizmetEkle(id, req);
        return ResponseEntity.ok(Map.of("mesaj", "Ek hizmet hesaba eklendi"));
    }

    @GetMapping("/konaklamalar/{id}/tutar")
    @Operation(summary = "Konaklama toplam tutarini hesapla (sp_konaklama_tutari)")
    public KonaklamaTutariDto tutar(@PathVariable Integer id) {
        return konaklamaService.tutarHesapla(id);
    }

    @PostMapping("/konaklamalar/{id}/checkout")
    @Operation(summary = "Check-out yap (sp_check_out transaction; hata durumunda ROLLBACK)")
    public ResponseEntity<Map<String, String>> checkOut(
            @PathVariable Integer id,
            @Valid @RequestBody CheckoutRequest req) {
        konaklamaService.checkOut(id, req);
        return ResponseEntity.ok(Map.of("mesaj", "Check-out ve odeme basariyla tamamlandi"));
    }

    @GetMapping("/odalar/durum")
    @Operation(summary = "Oda bazinda guncel durum ve son temizlik tarihi (vw_oda_durumu)")
    public List<OdaDurumViewDto> odaDurumu() {
        return konaklamaService.odaDurumu();
    }

    @PostMapping("/temizlik/{odaId}")
    @Operation(summary = "Oda temizligini tamamla ve oda durumunu 'bos' yap")
    public ResponseEntity<Map<String, String>> temizlikTamamla(
            @PathVariable Integer odaId,
            @AuthenticationPrincipal KullaniciPrincipal principal) {
        konaklamaService.temizlikTamamla(odaId, principal.getPersonelId());
        return ResponseEntity.ok(Map.of("mesaj", "Temizlik kaydi eklendi, oda durumu guncellendi"));
    }
}
