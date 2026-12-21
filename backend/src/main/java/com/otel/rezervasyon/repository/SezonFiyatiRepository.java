package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SezonFiyatiRepository extends JpaRepository<SezonFiyati, Integer> {
    @Query("SELECT sf FROM SezonFiyati sf JOIN FETCH sf.odaTipi ORDER BY sf.baslangicTarihi DESC, sf.odaTipi.id")
    List<SezonFiyati> findAllWithTip();
}
