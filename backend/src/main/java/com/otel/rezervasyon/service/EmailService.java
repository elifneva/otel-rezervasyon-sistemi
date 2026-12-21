package com.otel.rezervasyon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String mailUsername;
    private final String mailPassword;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.username:}") String mailUsername,
                        @Value("${spring.mail.password:}") String mailPassword) {
        this.mailSender = mailSender;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
    }

    private boolean yapilandirilmisMi() {
        return mailUsername != null && !mailUsername.isBlank()
                && mailPassword != null && !mailPassword.isBlank();
    }

    @Async
    public void hosgeldinMailiGonder(String eposta, String adSoyad, String kullaniciAdi) {
        if (!yapilandirilmisMi()) {
            log.info("E-posta yapilandirilmadigi icin hos geldin maili atlandi: {}", eposta);
            return;
        }
        try {
            SimpleMailMessage mesaj = new SimpleMailMessage();
            mesaj.setFrom(mailUsername);
            mesaj.setTo(eposta);
            mesaj.setSubject("Otel Rezervasyon Sistemi - Kaydınız Oluşturuldu");
            mesaj.setText(
                    "Merhaba " + adSoyad + ",\n\n"
                    + "Otel Rezervasyon ve Konaklama Yönetim Sistemine kaydınız başarıyla oluşturuldu.\n"
                    + "Kullanıcı adınız: " + kullaniciAdi + "\n\n"
                    + "İyi günler dileriz."
            );
            mailSender.send(mesaj);
            log.info("Hos geldin maili gonderildi: {}", eposta);
        } catch (Exception ex) {
            log.warn("Hos geldin maili gonderilemedi ({}): {}", eposta, ex.getMessage());
        }
    }

    @Async
    public void rezervasyonOnayMailiGonder(String eposta,
                                            String adSoyad,
                                            Integer rezervasyonId,
                                            String odaNo,
                                            String odaTipi,
                                            LocalDate giris,
                                            LocalDate cikis,
                                            BigDecimal toplamFiyat) {
        if (!yapilandirilmisMi()) {
            log.info("E-posta yapilandirilmadigi icin rezervasyon onay maili atlandi: {}", eposta);
            return;
        }
        try {
            SimpleMailMessage mesaj = new SimpleMailMessage();
            mesaj.setFrom(mailUsername);
            mesaj.setTo(eposta);
            mesaj.setSubject("Rezervasyonunuz Onaylandı (#" + rezervasyonId + ")");
            mesaj.setText(
                    "Merhaba " + adSoyad + ",\n\n"
                    + "#" + rezervasyonId + " numaralı rezervasyonunuz onaylanmıştır.\n\n"
                    + "Oda No: " + odaNo + "\n"
                    + "Oda Tipi: " + odaTipi + "\n"
                    + "Giriş Tarihi: " + giris + "\n"
                    + "Çıkış Tarihi: " + cikis + "\n"
                    + "Toplam Tutar: " + toplamFiyat + " TL\n\n"
                    + "Bizi tercih ettiğiniz için teşekkür ederiz."
            );
            mailSender.send(mesaj);
            log.info("Rezervasyon onay maili gonderildi: {} (#{})", eposta, rezervasyonId);
        } catch (Exception ex) {
            log.warn("Rezervasyon onay maili gonderilemedi ({}, #{}): {}", eposta, rezervasyonId, ex.getMessage());
        }
    }
}
