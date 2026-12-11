package com.pms.service.mapper;

import com.pms.domain.Employee;
import com.pms.dto.EmployeeForm;
import org.springframework.stereotype.Component;

/**
 * Form ve entity arasında veri aktarımı. {@code @Component} olduğu için
 * EmployeeServiceImpl'e enjekte edilir; dönüşüm kodu servisten ayrılmış olur.
 */
@Component
public class EmployeeMapper {

    /** Formdaki kişisel (özlük) bilgileri entity'ye kopyalar. İşe giriş tarihi, görev, departman ve maaş
     * kopyalanmaz; bunlar sadece yeni kayıtta veya görev değişikliği formuyla belirlenir. */
    public void copyPersonalInfo(EmployeeForm form, Employee employee) {
        employee.setFirstName(form.getFirstName().trim());
        employee.setLastName(form.getLastName().trim());
        employee.setNationalId(form.getNationalId().trim());
        employee.setBirthDate(form.getBirthDate());
        employee.setBirthPlace(blankToNull(form.getBirthPlace()));
        employee.setGender(form.getGender());
        employee.setMaritalStatus(form.getMaritalStatus());
        employee.setEmail(form.getEmail().trim().toLowerCase());
        employee.setPhone(blankToNull(form.getPhone()));
        employee.setAddress(blankToNull(form.getAddress()));
        employee.setCity(blankToNull(form.getCity()));
        employee.setEducationLevel(form.getEducationLevel());
        employee.setSchool(blankToNull(form.getSchool()));
        employee.setEmergencyContactName(blankToNull(form.getEmergencyContactName()));
        employee.setEmergencyContactPhone(blankToNull(form.getEmergencyContactPhone()));
    }

    public EmployeeForm toForm(Employee employee) {
        EmployeeForm form = new EmployeeForm();
        form.setId(employee.getId());
        form.setFirstName(employee.getFirstName());
        form.setLastName(employee.getLastName());
        form.setNationalId(employee.getNationalId());
        form.setBirthDate(employee.getBirthDate());
        form.setBirthPlace(employee.getBirthPlace());
        form.setGender(employee.getGender());
        form.setMaritalStatus(employee.getMaritalStatus());
        form.setEmail(employee.getEmail());
        form.setPhone(employee.getPhone());
        form.setAddress(employee.getAddress());
        form.setCity(employee.getCity());
        form.setEducationLevel(employee.getEducationLevel());
        form.setSchool(employee.getSchool());
        form.setEmergencyContactName(employee.getEmergencyContactName());
        form.setEmergencyContactPhone(employee.getEmergencyContactPhone());
        form.setHireDate(employee.getHireDate());
        form.setDepartmentId(employee.getDepartment().getId());
        form.setPositionId(employee.getPosition().getId());
        form.setSalary(employee.getSalary());
        return form;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
