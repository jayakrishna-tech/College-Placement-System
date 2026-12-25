package com.college.placement.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "company_departments")
public class CompanyDepartment extends BaseEntity<CompanyDepartmentId> {

    @EmbeddedId
    private CompanyDepartmentId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("companyId")
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @MapsId("departmentId")
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    public CompanyDepartment() {
    }

    public CompanyDepartment(Company company, Department department) {
        this.company = company;
        this.department = department;
        this.id = new CompanyDepartmentId(company.getCompanyId(), department.getDepartmentId());
    }

    @Override
    public CompanyDepartmentId getId() {
        return id;
    }

    @Override
    public void setId(CompanyDepartmentId id) {
        this.id = id;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
