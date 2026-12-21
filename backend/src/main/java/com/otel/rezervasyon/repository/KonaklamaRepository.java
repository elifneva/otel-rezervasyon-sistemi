package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface KonaklamaRepository extends JpaRepository<Konaklama, Integer> {

    @Query("SELECT k FROM Konaklama k JOIN FETCH k.rezervasyon r JOIN FETCH r.oda o JOIN FETCH o.odaTipi " +
           "JOIN FETCH r.misafir JOIN FETCH k.personel WHERE k.gercekCikis IS NULL ORDER BY r.cikisTarihi ASC, o.odaNo ASC")
    List<Konaklama> findAktifWithDetails();

    @Query("SELECT k FROM Konaklama k JOIN FETCH k.rezervasyon r JOIN FETCH r.oda o JOIN FETCH o.odaTipi " +
           "JOIN FETCH r.misafir JOIN FETCH k.personel WHERE r.misafir.id = :misafirId ORDER BY k.gercekGiris DESC")
    List<Konaklama> findByMisafirIdWithDetails(@Param("misafirId") Integer misafirId);
}
