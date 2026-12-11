package com.pms.service.impl;

import com.pms.repository.EmployeeRepository;
import com.pms.service.EmployeeNumberGenerator;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** "P2026-0001" biçiminde, işe giriş yılına göre artan sicil numarası üretir. */
@Component
public class YearlySequenceEmployeeNumberGenerator implements EmployeeNumberGenerator {

    private final EmployeeRepository employeeRepository;

    public YearlySequenceEmployeeNumberGenerator(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public String nextNumber(LocalDate hireDate) {
        String prefix = "P" + hireDate.getYear() + "-";
        int next = employeeRepository.findTopByEmployeeNumberStartingWithOrderByEmployeeNumberDesc(prefix)
                .map(e -> Integer.parseInt(e.getEmployeeNumber().substring(prefix.length())) + 1)
                .orElse(1);
        return prefix + String.format("%04d", next);
    }
}
