package com.pms.service.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * Uygulama içi bildirimleri log'a yazan varsayılan implementasyon.
 * {@code @Primary} olduğu için, qualifier belirtilmeyen tüm enjeksiyon noktalarında bu kullanılır.
 */
@Service
@Primary
public class LogNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationService.class);

    @Override
    public void send(String recipient, String subject, String message) {
        log.info("[BİLDİRİM] Alıcı: {} | Konu: {} | {}", recipient, subject, message);
    }

    @Override
    public String channelName() {
        return "Log";
    }
}
