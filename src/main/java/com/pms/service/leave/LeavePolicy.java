package com.pms.service.leave;

import com.pms.domain.Employee;
import com.pms.domain.LeaveType;

import java.time.LocalDate;

/**
 * İzin türüne özgü kurallar (Strategy deseni).
 *
 * <p>DI örneği - <b>Koleksiyon enjeksiyonu</b>: Bu arayüzü uygulayan tüm bean'ler
 * {@link LeavePolicyRegistry}'ye {@code List<LeavePolicy>} olarak enjekte edilir.
 * Yeni bir izin türü eklemek için sadece yeni bir {@code @Component} sınıfı yazmak yeterlidir;
 * LeaveService'te hiçbir değişiklik (if/switch) gerekmez (Open/Closed prensibi).
 */
public interface LeavePolicy {

    /** Bu politikanın geçerli olduğu izin türü. */
    LeaveType leaveType();

    /** İzin süresini hesaplar (iş günü veya takvim günü, türe göre değişir). */
    int calculateDays(LocalDate startDate, LocalDate endDate);

    /**
     * Türe özgü kuralları kontrol eder. Kural ihlalinde {@link com.pms.exception.BusinessException} fırlatır.
     *
     * @param dayCount {@link #calculateDays} ile hesaplanmış gün sayısı
     */
    void validate(Employee employee, LocalDate startDate, LocalDate endDate, int dayCount);

    /** Formda kullanıcıya gösterilecek kısa kural açıklaması. */
    String ruleDescription();
}
