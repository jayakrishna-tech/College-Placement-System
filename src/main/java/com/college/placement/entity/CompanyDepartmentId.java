package com.college.placement.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CompanyDepartmentId implements Serializable {

    private Integer companyId;
    private Integer departmentId;

    public CompanyDepartmentId() {
    }

    public CompanyDepartmentId(Integer companyId, Integer departmentId) {
        this.companyId = companyId;
        this.departmentId = departmentId;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompanyDepartmentId that)) {
            return false;
        }
        return Objects.equals(companyId, that.companyId)
                && Objects.equals(departmentId, that.departmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(companyId, departmentId);
    }
}
