package com.pms.service;

import com.pms.domain.Department;
import com.pms.dto.DepartmentForm;
import com.pms.dto.DepartmentNode;

import java.util.List;

public interface DepartmentService {

    /** Departmanları hiyerarşik sırada (üst departman, ardından alt departmanları) döndürür. */
    List<DepartmentNode> getTree();

    List<Department> findActive();

    Department getById(Long id);

    DepartmentForm toForm(Long id);

    Department save(DepartmentForm form);

    void toggleActive(Long id);

    void delete(Long id);
}
