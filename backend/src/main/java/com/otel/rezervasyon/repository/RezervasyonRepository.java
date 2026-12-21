package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.Rezervasyon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Integer> {

    @Query("SELECT r FROM Rezervasyon r JOIN FETCH r.oda o JOIN FETCH o.odaTipi JOIN FETCH r.misafir " +
           "WHERE r.misafir.id = :misafirId ORDER BY r.girisTarihi DESC, r.id DESC")
    List<Rezervasyon> findByMisafirIdWithDetails(@Param("misafirId") Integer misafirId);

    @Query("SELECT r FROM Rezervasyon r JOIN FETCH r.oda o JOIN FETCH o.odaTipi JOIN FETCH r.misafir " +
           "WHERE (:durum IS NULL OR r.durum = :durum) ORDER BY r.girisTarihi DESC, r.id DESC")
    List<Rezervasyon> findAllByDurumWithDetails(@Param("durum") String durum);

    @Query("SELECT r FROM Rezervasyon r JOIN FETCH r.oda o JOIN FETCH o.odaTipi JOIN FETCH r.misafir WHERE r.id = :id")
    Optional<Rezervasyon> findByIdWithDetails(@Param("id") Integer id);
}
