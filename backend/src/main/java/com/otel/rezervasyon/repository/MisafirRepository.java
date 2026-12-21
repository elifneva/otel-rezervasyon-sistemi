package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.Misafir;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MisafirRepository extends JpaRepository<Misafir, Integer> {
    boolean existsByEpostaIgnoreCase(String eposta);
    boolean existsByKimlikNo(String kimlikNo);
}
