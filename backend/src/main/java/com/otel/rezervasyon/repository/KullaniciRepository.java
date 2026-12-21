package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Integer> {
    boolean existsByKullaniciAdiIgnoreCase(String kullaniciAdi);

    @Query("SELECT k FROM Kullanici k LEFT JOIN FETCH k.misafir LEFT JOIN FETCH k.personel WHERE k.kullaniciAdi = :kullaniciAdi")
    Optional<Kullanici> findByKullaniciAdiWithDetails(@Param("kullaniciAdi") String kullaniciAdi);
}
