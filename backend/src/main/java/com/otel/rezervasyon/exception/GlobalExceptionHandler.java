package com.otel.rezervasyon.exception;

import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, String>> handleApi(ApiException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(Map.of("hata", ex.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("hata", "Kullanici adi veya sifre hatali"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("hata", "Bu islem icin yetkiniz yok"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("hata", msg.isBlank() ? "Gecersiz istek verisi" : msg));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleIntegrity(DataIntegrityViolationException ex) {
        Throwable root = NestedExceptionUtils.getMostSpecificCause(ex);
        if (root instanceof SQLException sqlEx && "45000".equals(sqlEx.getSQLState())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("hata", sqlEx.getMessage()));
        }
        if (root instanceof SQLException sqlEx) {
            int code = sqlEx.getErrorCode();
            if (code == 1451) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("hata", "Kayit kullanimda oldugu icin silinemez"));
            }
            if (code == 1062) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("hata", "Bu deger zaten kayitli (benzersiz alan ihlali)"));
            }
            if (code == 3819) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("hata", "Veri kisiti ihlali: " + sqlEx.getMessage()));
            }
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("hata", "Veritabani butunluk hatasi: " + root.getMessage()));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> handleDataAccess(DataAccessException ex) {
        Throwable root = NestedExceptionUtils.getMostSpecificCause(ex);
        if (root instanceof SQLException sqlEx) {
            if ("45000".equals(sqlEx.getSQLState())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("hata", sqlEx.getMessage()));
            }
            if (sqlEx.getErrorCode() == 3819) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("hata", "Veri kisiti ihlali: " + sqlEx.getMessage()));
            }
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("hata", "Veritabani islemi basarisiz: " + root.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArg(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("hata", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleOther(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("hata", "Beklenmeyen hata: " + ex.getMessage()));
    }
}
