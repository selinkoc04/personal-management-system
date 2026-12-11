package com.pms.event;

import com.pms.config.PmsProperties;
import com.pms.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.format.DateTimeFormatter;

/**
 * İş olaylarına göre bildirim gönderir.
 *
 * <p>DI örneği - <b>{@code @Qualifier} ve {@code @Primary}</b>: Aynı arayüzden
 * ({@link NotificationService}) iki farklı bean enjekte ediliyor:
 * <ul>
 *   <li>{@code systemNotifier}: qualifier yok, bu yüzden {@code @Primary} olan LogNotificationService gelir,</li>
 *   <li>{@code mailNotifier}: {@code @Qualifier("mail")} ile işaretli bean gelir. Aktif profile göre bu
 *       FakeMailNotificationService veya SmtpMailNotificationService olur.</li>
 * </ul>
 *
 * <p>{@code @TransactionalEventListener}: bildirim, ana işlem veritabanına başarıyla kaydedildikten
 * (commit) SONRA gönderilir. İşlem geri alınırsa bildirim gitmez.
 */
@Component
public class NotificationEventListener {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final NotificationService systemNotifier;
    private final NotificationService mailNotifier;
    private final PmsProperties properties;

    public NotificationEventListener(NotificationService systemNotifier,
                                     @Qualifier("mail") NotificationService mailNotifier,
                                     PmsProperties properties) {
        this.systemNotifier = systemNotifier;
        this.mailNotifier = mailNotifier;
        this.properties = properties;
    }

    @TransactionalEventListener
    public void onEmployeeHired(EmployeeHiredEvent event) {
        mailNotifier.send(event.email(), properties.companyName() + " ailesine hoş geldiniz",
                "Sayın " + event.fullName() + ", " + event.hireDate().format(DATE)
                        + " tarihinden itibaren aramızda olmanızdan mutluluk duyuyoruz.");
        systemNotifier.send(properties.hrEmail(), "Yeni personel", event.fullName() + " işe başladı.");
    }

    @TransactionalEventListener
    public void onLeaveRecorded(LeaveRecordedEvent event) {
        mailNotifier.send(event.email(), "İzin kaydınız oluşturuldu",
                "Sayın " + event.fullName() + ", " + event.startDate().format(DATE) + " - "
                        + event.endDate().format(DATE) + " tarihleri arasında " + event.dayCount()
                        + " gün " + event.leaveType().getLabel() + " kaydınız oluşturulmuştur.");
    }

    @TransactionalEventListener
    public void onEmployeeTerminated(EmployeeTerminatedEvent event) {
        systemNotifier.send(properties.hrEmail(), "İşten ayrılış",
                event.fullName() + " personelinin " + event.terminationDate().format(DATE)
                        + " tarihli ayrılışı kaydedildi. Neden: " + event.reason().getLabel());
        mailNotifier.send(properties.hrEmail(), "Ayrılış işlemleri - " + event.fullName(),
                "Zimmet iadesi, SGK çıkış bildirgesi ve son maaş hesaplaması işlemlerini başlatınız.");
    }
}
