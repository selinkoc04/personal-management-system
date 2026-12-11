package com.pms.dto;

import com.pms.domain.Department;

/** Departman ağacını düz liste olarak göstermek için: departman + derinlik + personel sayısı. */
public record DepartmentNode(Department department, int level, long employeeCount) {
}
