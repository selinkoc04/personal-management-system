package com.pms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class PositionForm {

    private Long id;

    @NotBlank(message = "Görev kodu zorunludur")
    @Size(max = 20, message = "Kod en fazla 20 karakter olabilir")
    @Pattern(regexp = "^[A-Za-z0-9_-]*$", message = "Kod sadece harf, rakam, '-' ve '_' içerebilir")
    private String code;

    @NotBlank(message = "Görev adı zorunludur")
    @Size(max = 100)
    private String title;

    @Size(max = 500)
    private String description;

    private Long departmentId;

    @DecimalMin(value = "0.0", message = "Maaş negatif olamaz")
    private BigDecimal minSalary;

    @DecimalMin(value = "0.0", message = "Maaş negatif olamaz")
    private BigDecimal maxSalary;

    public boolean isNew() {
        return id == null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public BigDecimal getMinSalary() {
        return minSalary;
    }

    public void setMinSalary(BigDecimal minSalary) {
        this.minSalary = minSalary;
    }

    public BigDecimal getMaxSalary() {
        return maxSalary;
    }

    public void setMaxSalary(BigDecimal maxSalary) {
        this.maxSalary = maxSalary;
    }
}
