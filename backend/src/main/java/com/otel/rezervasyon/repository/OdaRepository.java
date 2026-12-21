package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.Oda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OdaRepository extends JpaRepository<Oda, Integer> {
    @Query("SELECT o FROM Oda o JOIN FETCH o.odaTipi ORDER BY o.kat, o.odaNo")
    List<Oda> findAllWithTip();
}
