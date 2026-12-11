package com.pms.web.api.dto;

import com.pms.domain.Position;

import java.math.BigDecimal;

public record PositionResponse(Long id, String code, String title, String department,
                               BigDecimal minSalary, BigDecimal maxSalary, boolean active) {

    public static PositionResponse from(Position p) {
        return new PositionResponse(p.getId(), p.getCode(), p.getTitle(),
                p.getDepartment() != null ? p.getDepartment().getName() : null,
                p.getMinSalary(), p.getMaxSalary(), p.isActive());
    }
}
