package com.pms.service.notification;

/**
 * Bildirim gönderme soyutlaması.
 *
 * <p>DI örneği - <b>Birden fazla implementasyon</b>:
 * <ul>
 *   <li>{@link LogNotificationService}: {@code @Primary}. Qualifier belirtilmeden
 *       {@code NotificationService} istenirse bu enjekte edilir.</li>
 *   <li>{@link FakeMailNotificationService}: {@code @Qualifier("mail")} + {@code @Profile("!prod")}.
 *       Geliştirme ortamında e-postayı göndermez, log'a yazar.</li>
 *   <li>{@link SmtpMailNotificationService}: {@code @Qualifier("mail")} + {@code @Profile("prod")}.
 *       Üretim ortamında gerçek SMTP sunucusu üzerinden e-posta gönderir.</li>
 * </ul>
 * Bu arayüzü kullanan sınıf (ör. NotificationEventListener) hangi implementasyonun
 * çalıştığını bilmez; hangi bean'in verileceğine container karar verir.
 */
public interface NotificationService {

    void send(String recipient, String subject, String message);

    /** Kanalın adı (log mesajlarında kullanılır). */
    String channelName();
}
