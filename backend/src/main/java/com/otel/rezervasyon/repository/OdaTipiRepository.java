package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.OdaTipi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OdaTipiRepository extends JpaRepository<OdaTipi, Integer> {
    boolean existsByAdIgnoreCase(String ad);
}
