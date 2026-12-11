package com.pms.web.api.dto;

import com.pms.domain.Employee;

import java.time.LocalDate;

/**
 * API'den dönen personel özeti. Entity doğrudan dışarı verilmez; böylece
 * hassas alanlar (T.C. Kimlik No, maaş) API'de görünmez ve tembel (lazy) yükleme sorunları yaşanmaz.
 */
public record EmployeeResponse(
        Long id,
        String employeeNumber,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate hireDate,
        String department,
        String position,
        String status) {

    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getId(), e.getEmployeeNumber(), e.getFirstName(), e.getLastName(),
                e.getEmail(), e.getPhone(), e.getHireDate(), e.getDepartment().getName(),
                e.getPosition().getTitle(), e.getStatus().getLabel());
    }
}
