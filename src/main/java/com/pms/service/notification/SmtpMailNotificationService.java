package com.pms.service.notification;

import com.pms.config.PmsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Üretim ortamında gerçek e-posta gönderen servis. Sadece "prod" profilinde oluşturulur.
 * {@link JavaMailSender}, Spring Boot tarafından {@code spring.mail.*} ayarlarına göre
 * otomatik oluşturulup buraya enjekte edilir.
 */
@Service
@Qualifier("mail")
@Profile("prod")
public class SmtpMailNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(SmtpMailNotificationService.class);

    private final JavaMailSender mailSender;
    private final PmsProperties properties;

    public SmtpMailNotificationService(JavaMailSender mailSender, PmsProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @Override
    public void send(String recipient, String subject, String message) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(properties.hrEmail());
        mail.setTo(recipient);
        mail.setSubject(subject);
        mail.setText(message);
        try {
            mailSender.send(mail);
        } catch (MailException ex) {
            // E-posta gönderilemese bile asıl işlem (ör. izin kaydı) geri alınmamalı
            log.warn("E-posta gönderilemedi ({}): {}", recipient, ex.getMessage());
        }
    }

    @Override
    public String channelName() {
        return "E-posta (SMTP)";
    }
}
