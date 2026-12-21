package com.otel.rezervasyon.controller;

import com.otel.rezervasyon.dto.AdminDtos.EkHizmetDto;
import com.otel.rezervasyon.dto.AdminDtos.OdaTipiDto;
import com.otel.rezervasyon.dto.HotelDtos.BosOdaDto;
import com.otel.rezervasyon.service.AdminService;
import com.otel.rezervasyon.service.RezervasyonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Genel")
public class GenelController {

    private final AdminService adminService;
    private final RezervasyonService rezervasyonService;

    public GenelController(AdminService adminService, RezervasyonService rezervasyonService) {
        this.adminService = adminService;
        this.rezervasyonService = rezervasyonService;
    }

    @GetMapping("/oda-tipleri")
    @Operation(summary = "Tum oda tiplerini listele (herkese acik)")
    public List<OdaTipiDto> odaTipleri() {
        return adminService.odaTipleriListele();
    }

    @GetMapping("/odalar/bos")
    @Operation(summary = "Secilen tarih araligi ve oda tipi icin bos odalar (sp_bos_odalar)")
    public List<BosOdaDto> bosOdalar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate giris,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikis,
            @RequestParam(required = false) Integer odaTipiId) {
        return rezervasyonService.bosOdalar(giris, cikis, odaTipiId);
    }

    @GetMapping("/ek-hizmetler")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    @Operation(summary = "Ek hizmet listesi (resepsiyon/yonetici)")
    public List<EkHizmetDto> ekHizmetler() {
        return adminService.ekHizmetlerListele();
    }
}
