package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dao.OtelProcedureDao;
import com.otel.rezervasyon.dto.HotelDtos.AylikRaporSatirDto;
import com.otel.rezervasyon.dto.HotelDtos.IslemLogDto;
import com.otel.rezervasyon.exception.ApiException;
import com.otel.rezervasyon.repository.IslemLogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RaporService {

    private final OtelProcedureDao procedureDao;
    private final IslemLogRepository islemLogRepository;

    public RaporService(OtelProcedureDao procedureDao, IslemLogRepository islemLogRepository) {
        this.procedureDao = procedureDao;
        this.islemLogRepository = islemLogRepository;
    }

    public List<AylikRaporSatirDto> aylikRapor(int yil, int ay) {
        if (ay < 1 || ay > 12) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ay degeri 1 ile 12 arasinda olmalidir");
        }
        return procedureDao.aylikRapor(yil, ay);
    }

    @Transactional(readOnly = true)
    public List<IslemLogDto> sonLoglar(int limit) {
        int guvenliLimit = Math.max(1, Math.min(limit, 500));
        return islemLogRepository.findAllByOrderByIslemZamaniDescIdDesc(PageRequest.of(0, guvenliLimit))
                .stream()
                .map(l -> new IslemLogDto(
                        l.getId(),
                        l.getTabloAdi(),
                        l.getIslemTuru(),
                        l.getKayitId(),
                        l.getDetay(),
                        l.getIslemZamani()
                ))
                .toList();
    }
}
