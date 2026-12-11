package com.pms.web.api.dto;

import com.pms.dto.DepartmentNode;

public record DepartmentResponse(Long id, String code, String name, Long parentId, String manager,
                                 int level, long activeEmployeeCount, boolean active) {

    public static DepartmentResponse from(DepartmentNode node) {
        var d = node.department();
        return new DepartmentResponse(d.getId(), d.getCode(), d.getName(),
                d.getParent() != null ? d.getParent().getId() : null,
                d.getManager() != null ? d.getManager().getFullName() : null,
                node.level(), node.employeeCount(), d.isActive());
    }
}
