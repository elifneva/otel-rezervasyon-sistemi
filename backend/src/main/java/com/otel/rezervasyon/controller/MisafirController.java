package com.otel.rezervasyon.controller;

import com.otel.rezervasyon.dto.HotelDtos.*;
import com.otel.rezervasyon.security.KullaniciPrincipal;
import com.otel.rezervasyon.service.KonaklamaService;
import com.otel.rezervasyon.service.RezervasyonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('MISAFIR')")
@Tag(name = "Misafir Islemleri")
public class MisafirController {

    private final RezervasyonService rezervasyonService;
    private final KonaklamaService konaklamaService;

    public MisafirController(RezervasyonService rezervasyonService, KonaklamaService konaklamaService) {
        this.rezervasyonService = rezervasyonService;
        this.konaklamaService = konaklamaService;
    }

    @GetMapping("/rezervasyonlar/fiyat")
    @Operation(summary = "Oda ve tarih araligi icin sezon fiyati toplami (fn_rezervasyon_tutari)")
    public FiyatDto fiyatHesapla(
            @RequestParam Integer odaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate giris,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikis) {
        return rezervasyonService.fiyatHesapla(odaId, giris, cikis);
    }

    @PostMapping("/rezervasyonlar")
    @Operation(summary = "Yeni rezervasyon olustur (cakisma kontrolu DB trigger ile yapilir)")
    public ResponseEntity<RezervasyonDto> rezervasyonOlustur(
            @AuthenticationPrincipal KullaniciPrincipal principal,
            @Valid @RequestBody RezervasyonRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rezervasyonService.olustur(principal.getMisafirId(), req));
    }

    @GetMapping("/rezervasyonlar/benim")
    @Operation(summary = "Oturum acmis misafirin rezervasyonlari")
    public List<RezervasyonDto> benimRezervasyonlarim(@AuthenticationPrincipal KullaniciPrincipal principal) {
        return rezervasyonService.misafirRezervasyonlari(principal.getMisafirId());
    }

    @PutMapping("/rezervasyonlar/{id}/iptal")
    @Operation(summary = "Misafirin kendi rezervasyonunu iptal etmesi")
    public RezervasyonDto iptalEt(
            @PathVariable Integer id,
            @AuthenticationPrincipal KullaniciPrincipal principal) {
        return rezervasyonService.iptalEt(id, principal.getMisafirId());
    }

    @GetMapping("/konaklamalar/gecmis")
    @Operation(summary = "Misafirin gecmis ve aktif konaklamalari")
    public List<KonaklamaDto> gecmisKonaklamalar(@AuthenticationPrincipal KullaniciPrincipal principal) {
        return konaklamaService.misafirGecmisKonaklamalari(principal.getMisafirId());
    }
}
