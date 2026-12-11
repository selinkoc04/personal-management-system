package com.pms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DepartmentForm {

    private Long id;

    @NotBlank(message = "Departman kodu zorunludur")
    @Size(max = 20, message = "Kod en fazla 20 karakter olabilir")
    @Pattern(regexp = "^[A-Za-z0-9_-]*$", message = "Kod sadece harf, rakam, '-' ve '_' içerebilir")
    private String code;

    @NotBlank(message = "Departman adı zorunludur")
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    private Long parentId;

    private Long managerId;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }
}
