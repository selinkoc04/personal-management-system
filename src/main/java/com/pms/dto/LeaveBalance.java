package com.pms.dto;

/**
 * Bir personelin belirli bir yıldaki yıllık izin durumu.
 *
 * @param seniorityYears tamamlanmış kıdem yılı
 * @param entitlement    kıdeme göre hak edilen gün
 * @param used           o yıl kullanılan yıllık izin günü
 */
public record LeaveBalance(int year, int seniorityYears, int entitlement, int used) {

    public int remaining() {
        return Math.max(entitlement - used, 0);
    }

    /** İlerleme çubuğu için kullanım yüzdesi. */
    public int usagePercent() {
        return entitlement == 0 ? 0 : Math.min(100, used * 100 / entitlement);
    }
}
