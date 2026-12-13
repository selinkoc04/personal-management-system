package com.pms.dto;

import com.pms.domain.AssignmentChangeType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Terfi, transfer, görev değişikliği veya maaş düzenlemesi formu. */
public class AssignmentChangeForm {

    @NotNull(message = "Değişiklik türünü seçiniz")
    @Schema(example = "PROMOTION")
    private AssignmentChangeType changeType;

    @NotNull(message = "Departman seçiniz")
    @Schema(example = "4")
    private Long departmentId;

    @NotNull(message = "Görev seçiniz")
    @Schema(example = "5")
    private Long positionId;

    @DecimalMin(value = "0.0", message = "Maaş negatif olamaz")
    @Schema(example = "80000")
    private BigDecimal salary;

    @NotNull(message = "Geçerlilik tarihi zorunludur")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(example = "2026-12-14")
    private LocalDate effectiveDate;

    @Size(max = 500)
    @Schema(example = "Terfi")
    private String note;

    public AssignmentChangeType getChangeType() {
        return changeType;
    }

    public void setChangeType(AssignmentChangeType changeType) {
        this.changeType = changeType;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public Long getPositionId() {
        return positionId;
    }

    public void setPositionId(Long positionId) {
        this.positionId = positionId;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
