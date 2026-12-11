package com.pms.service;

import java.time.LocalDate;

/**
 * Sicil numarası üretme stratejisi. Numara formatı değişirse sadece yeni bir
 * implementasyon yazılır; EmployeeService etkilenmez.
 */
public interface EmployeeNumberGenerator {

    String nextNumber(LocalDate hireDate);
}
