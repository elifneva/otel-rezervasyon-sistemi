package com.otel.rezervasyon.controller;

import com.otel.rezervasyon.dto.AdminDtos.*;
import com.otel.rezervasyon.dto.HotelDtos.AylikRaporSatirDto;
import com.otel.rezervasyon.dto.HotelDtos.IslemLogDto;
import com.otel.rezervasyon.service.AdminService;
import com.otel.rezervasyon.service.RaporService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('YONETICI')")
@Tag(name = "Yonetici Islemleri")
public class AdminController {

    private final AdminService adminService;
    private final RaporService raporService;

    public AdminController(AdminService adminService, RaporService raporService) {
        this.adminService = adminService;
        this.raporService = raporService;
    }

    // --- Oda Tipleri ---
    @GetMapping("/oda-tipleri")
    public List<OdaTipiDto> odaTipleri() { return adminService.odaTipleriListele(); }

    @GetMapping("/oda-tipleri/{id}")
    public OdaTipiDto odaTipi(@PathVariable Integer id) { return adminService.odaTipiGetir(id); }

    @PostMapping("/oda-tipleri")
    public ResponseEntity<OdaTipiDto> odaTipiEkle(@Valid @RequestBody OdaTipiRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.odaTipiEkle(req));
    }

    @PutMapping("/oda-tipleri/{id}")
    public OdaTipiDto odaTipiGuncelle(@PathVariable Integer id, @Valid @RequestBody OdaTipiRequest req) {
        return adminService.odaTipiGuncelle(id, req);
    }

    @DeleteMapping("/oda-tipleri/{id}")
    public ResponseEntity<Void> odaTipiSil(@PathVariable Integer id) {
        adminService.odaTipiSil(id);
        return ResponseEntity.noContent().build();
    }

    // --- Odalar ---
    @GetMapping("/odalar")
    public List<OdaDto> odalar() { return adminService.odalarListele(); }

    @GetMapping("/odalar/{id}")
    public OdaDto oda(@PathVariable Integer id) { return adminService.odaGetir(id); }

    @PostMapping("/odalar")
    public ResponseEntity<OdaDto> odaEkle(@Valid @RequestBody OdaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.odaEkle(req));
    }

    @PutMapping("/odalar/{id}")
    public OdaDto odaGuncelle(@PathVariable Integer id, @Valid @RequestBody OdaRequest req) {
        return adminService.odaGuncelle(id, req);
    }

    @DeleteMapping("/odalar/{id}")
    public ResponseEntity<Void> odaSil(@PathVariable Integer id) {
        adminService.odaSil(id);
        return ResponseEntity.noContent().build();
    }

    // --- Sezon Fiyatlari ---
    @GetMapping("/sezon-fiyatlari")
    public List<SezonFiyatiDto> sezonFiyatlari() { return adminService.sezonFiyatlariListele(); }

    @GetMapping("/sezon-fiyatlari/{id}")
    public SezonFiyatiDto sezonFiyati(@PathVariable Integer id) { return adminService.sezonFiyatiGetir(id); }

    @PostMapping("/sezon-fiyatlari")
    public ResponseEntity<SezonFiyatiDto> sezonFiyatiEkle(@Valid @RequestBody SezonFiyatiRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.sezonFiyatiEkle(req));
    }

    @PutMapping("/sezon-fiyatlari/{id}")
    public SezonFiyatiDto sezonFiyatiGuncelle(@PathVariable Integer id, @Valid @RequestBody SezonFiyatiRequest req) {
        return adminService.sezonFiyatiGuncelle(id, req);
    }

    @DeleteMapping("/sezon-fiyatlari/{id}")
    public ResponseEntity<Void> sezonFiyatiSil(@PathVariable Integer id) {
        adminService.sezonFiyatiSil(id);
        return ResponseEntity.noContent().build();
    }

    // --- Ek Hizmetler ---
    @GetMapping("/ek-hizmetler")
    public List<EkHizmetDto> ekHizmetler() { return adminService.ekHizmetlerListele(); }

    @GetMapping("/ek-hizmetler/{id}")
    public EkHizmetDto ekHizmet(@PathVariable Integer id) { return adminService.ekHizmetGetir(id); }

    @PostMapping("/ek-hizmetler")
    public ResponseEntity<EkHizmetDto> ekHizmetEkle(@Valid @RequestBody EkHizmetRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.ekHizmetEkle(req));
    }

    @PutMapping("/ek-hizmetler/{id}")
    public EkHizmetDto ekHizmetGuncelle(@PathVariable Integer id, @Valid @RequestBody EkHizmetRequest req) {
        return adminService.ekHizmetGuncelle(id, req);
    }

    @DeleteMapping("/ek-hizmetler/{id}")
    public ResponseEntity<Void> ekHizmetSil(@PathVariable Integer id) {
        adminService.ekHizmetSil(id);
        return ResponseEntity.noContent().build();
    }

    // --- Personel ---
    @GetMapping("/personel")
    public List<PersonelDto> personel() { return adminService.personelListele(); }

    @GetMapping("/personel/{id}")
    public PersonelDto personelGetir(@PathVariable Integer id) { return adminService.personelGetir(id); }

    @PostMapping("/personel")
    public ResponseEntity<PersonelDto> personelEkle(@Valid @RequestBody PersonelRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.personelEkle(req));
    }

    @PutMapping("/personel/{id}")
    public PersonelDto personelGuncelle(@PathVariable Integer id, @Valid @RequestBody PersonelRequest req) {
        return adminService.personelGuncelle(id, req);
    }

    @DeleteMapping("/personel/{id}")
    public ResponseEntity<Void> personelSil(@PathVariable Integer id) {
        adminService.personelSil(id);
        return ResponseEntity.noContent().build();
    }

    // --- Raporlar ve Loglar ---
    @GetMapping("/rapor/aylik")
    @Operation(summary = "Aylik doluluk orani ve gelir raporu (sp_aylik_rapor)")
    public List<AylikRaporSatirDto> aylikRapor(@RequestParam int yil, @RequestParam int ay) {
        return raporService.aylikRapor(yil, ay);
    }

    @GetMapping("/loglar")
    @Operation(summary = "Tetikleyiciler tarafindan uretilen son islem loglari")
    public List<IslemLogDto> loglar(@RequestParam(defaultValue = "100") int limit) {
        return raporService.sonLoglar(limit);
    }
}
