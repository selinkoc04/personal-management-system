package com.pms.dto;

import com.pms.domain.EmploymentStatus;

/** Personel listesi filtreleri. Spring MVC, URL parametrelerini bu record'a otomatik bağlar. */
public record EmployeeSearchCriteria(String keyword, Long departmentId, Long positionId, EmploymentStatus status) {
}
