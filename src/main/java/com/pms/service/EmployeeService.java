package com.pms.service;

import com.pms.domain.AssignmentHistory;
import com.pms.domain.Employee;
import com.pms.dto.AssignmentChangeForm;
import com.pms.dto.EmployeeForm;
import com.pms.dto.EmployeeSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {

    Page<Employee> search(EmployeeSearchCriteria criteria, Pageable pageable);

    Employee getById(Long id);

    List<Employee> findActiveEmployees();

    EmployeeForm toForm(Long id);

    Employee create(EmployeeForm form);

    Employee update(Long id, EmployeeForm form);

    void changeAssignment(Long id, AssignmentChangeForm form);

    List<AssignmentHistory> getAssignmentHistory(Long id);

    /** Soft delete: kayıt veritabanından silinmez, listelerden gizlenir. */
    void delete(Long id);
}
