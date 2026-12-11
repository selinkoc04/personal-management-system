package com.pms.service.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * Geliştirme ortamı için sahte e-posta servisi. E-posta sunucusu gerektirmez,
 * gönderilecek e-postayı konsola yazar. "prod" profili dışındaki tüm profillerde aktiftir.
 */
@Service
@Qualifier("mail")
@Profile("!prod")
public class FakeMailNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(FakeMailNotificationService.class);

    @Override
    public void send(String recipient, String subject, String message) {
        log.info("""

                ======== [SAHTE E-POSTA] ========
                Kime : {}
                Konu : {}
                {}
                =================================""", recipient, subject, message);
    }

    @Override
    public String channelName() {
        return "E-posta (sahte)";
    }
}
