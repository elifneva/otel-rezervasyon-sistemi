package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.KonaklamaHizmeti;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KonaklamaHizmetiRepository extends JpaRepository<KonaklamaHizmeti, Integer> {
}
